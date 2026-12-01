package me.wheeler_shigley.www.dandelion_auctions.configuration;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.time.Instant;
import java.util.*;

public class AuctionHouseItem {
    //TODO: expiry

    private final ItemStack stack;
    private final UUID owner;
    private final Instant creationTime;

    public AuctionHouseItem(UUID owner, ItemStack itemStack) {
        this.owner = owner;
        this.stack = itemStack;
        this.creationTime = Instant.now();
    }

    public final ItemStack getStack() {
        return this.stack;
    }
    public final UUID getOwner() {
        return this.owner;
    }
    public final Instant getCreationTime() {
        return this.creationTime;
    }

    private static final Style PRIMARY_STYLE   = Style.EMPTY.withColor(TextColor.WHITE).withItalic(false);
    private static final Style SECONDARY_STYLE = Style.EMPTY.withColor(TextColor.GRAY ).withItalic(false);
    public final ItemStack toSanitizedItemStack(MinecraftServer server) {
        ItemStack result = new ItemStack(Items.PAPER);

        result.set(
            DataComponents.ITEM_MODEL,
            BuiltInRegistries.ITEM.getKey( stack.getItem() )
        );
        result.set(
            DataComponents.CUSTOM_NAME,
            this.stack.getOrDefault(
                DataComponents.CUSTOM_NAME,
                Component.translatable( this.stack.getItem().getDescriptionId() ).withStyle(PRIMARY_STYLE)
            )
        );
        result.setCount( stack.getCount() );

        result.set(
            DataComponents.LORE,
            getDescription(server)
        );

        return result;
    }
    private final ItemLore getDescription(MinecraftServer server) {
        List<Component> lore = new LinkedList<>();

        lore.add(
            Component
                .translatable("dandelion_auctions.ah.seperator")
                .withStyle( SECONDARY_STYLE.withStrikethrough(true) )
        );
        lore.add(
            Component.translatable(
                "dandelion_auctions.ah.price",
                1 //TODO
            ).withStyle(SECONDARY_STYLE)
        );
        lore.add( getPlayerName(server) );
        //TODO: expiry count-down

        return new ItemLore(lore);
    }
    private final Component getPlayerName(final MinecraftServer server) {
        Component unknownPlayer = Component
            .translatable("dandelion_auctions.ah.unknown_profile")
            .withStyle(SECONDARY_STYLE)
        ;
        if(server == null) {
            return unknownPlayer;
        }

        ServerPlayer player = server.getPlayerList().getPlayer( this.owner );
        if(player != null) {
            return player.getName();
        }

        Optional<GameProfile> profile = server.services().profileResolver().fetchById( this.owner );
        if( profile.isPresent() ) {
            return Component
                .literal( profile.get().name() )
                .withStyle(SECONDARY_STYLE)
            ;
        } else {
            return unknownPlayer;
        }
    }

}