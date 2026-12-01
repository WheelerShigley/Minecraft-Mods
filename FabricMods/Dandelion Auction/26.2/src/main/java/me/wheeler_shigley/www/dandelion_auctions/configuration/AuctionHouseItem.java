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

import java.time.Duration;
import java.time.Instant;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAmount;
import java.util.*;

public class AuctionHouseItem {
    private static final TemporalAmount activePeriod = Period.of(0, 0, 7);

    private final ItemStack stack;
    private final UUID owner;
    private final Instant expiryTime;

    public AuctionHouseItem(UUID owner, ItemStack itemStack) {
        this.owner = owner;
        this.stack = itemStack;
        //TODO: Luckperms expiry
        this.expiryTime = Instant.now().plus(activePeriod);
    }

    public final ItemStack getStack() {
        return this.stack;
    }
    public final UUID getOwner() {
        return this.owner;
    }
    public final Instant getExpiryTime() {
        return this.expiryTime;
    }

    private static final Style PRIMARY_STYLE   = Style.EMPTY.withColor(TextColor.WHITE).withItalic(false);
    private static final Style SECONDARY_STYLE = Style.EMPTY.withColor(TextColor.GRAY ).withItalic(false);
    public ItemStack toSanitizedItemStack(MinecraftServer server) {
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
    private ItemLore getDescription(MinecraftServer server) {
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
            ).withStyle( Style.EMPTY.withColor(0xFFF5BB00).withItalic(false) )
        );
        final String DURATION = durationToReadableString(
            Duration.between( Instant.now(), this.expiryTime )
        );
        lore.add(
            Component.translatable(
                "dandelion_auctions.ah.expiry",
                Component.literal(DURATION).withStyle(SECONDARY_STYLE)
            ).withStyle(PRIMARY_STYLE)
        );
        lore.add(
            Component.translatable(
                "dandelion_auctions.ah.owner",
                getPlayerName(server)
            ).withStyle(PRIMARY_STYLE)
        );

        return new ItemLore(lore);
    }
    private Component getPlayerName(final MinecraftServer server) {
        Component unknownPlayer = Component
            .translatable("dandelion_auctions.ah.unknown_profile")
            .withStyle(SECONDARY_STYLE)
        ;
        if(server == null) {
            return unknownPlayer;
        }

        ServerPlayer player = server.getPlayerList().getPlayer( this.owner );
        if(player != null) {
            return player.getDisplayName().copy().withStyle(SECONDARY_STYLE);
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
    private String durationToReadableString(Duration duration) {
        long seconds = duration.get(ChronoUnit.SECONDS);
        long days = seconds / (24*60*60);
        seconds  -=    days * (24*60*60);
        long hours = seconds / (60*60);
        seconds   -=   hours * (60*60);
        long minutes = seconds / (60);
        seconds     -= minutes * (60);

        StringBuilder durationBuilder = new StringBuilder();
        if(days < 10L) {
            durationBuilder.append("0");
        }
        durationBuilder.append(days).append(':');
        if(hours < 10L) {
            durationBuilder.append("0");
        }
        durationBuilder.append(hours).append(':');
        if(minutes < 10L) {
            durationBuilder.append("0");
        }
        durationBuilder.append(minutes).append(':');
        if(seconds < 10L) {
            durationBuilder.append("0");
        }
        durationBuilder.append(seconds);

        return durationBuilder.toString();
    }

}