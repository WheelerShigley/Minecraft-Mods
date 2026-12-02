package me.wheeler_shigley.www.dandelion_auctions.auction_house;

import com.mojang.authlib.GameProfile;
import me.wheeler_shigley.www.dandelion_auctions.api.Translation;
import me.wheeler_shigley.www.dandelion_auctions.menu.MenuItemBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.time.Duration;
import java.time.Instant;
import java.time.Period;
import java.time.temporal.TemporalAmount;
import java.util.*;

public class AuctionHouseItem {
    private static final Style PRICE_STYLE, NAME_STYLE;
    private static final TemporalAmount ACTIVE_PERIOD;

    private final ItemStack stack;
    private final UUID owner;
    private final Instant expiryTime;

    public AuctionHouseItem(UUID owner, ItemStack itemStack) {
        this.owner = owner;
        this.stack = itemStack;
        //TODO: Luckperms expiry
        this.expiryTime = Instant.now().plus(ACTIVE_PERIOD);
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

    public ItemStack toSanitizedItemStack(final MinecraftServer server) {
        final List<Translation> description; {
            final String DURATION = durationToReadableString(
                Duration.between( Instant.now(), this.expiryTime )
            );

            description = new LinkedList<>();
            description.add(
                new Translation(
                    "dandelion_auctions.ah.price",
                    "1" //TODO
                ).withStyle(PRICE_STYLE)
            );
            description.add(
                new Translation(
                    "dandelion_auctions.ah.expiry",
                    Component.literal(DURATION)
                )
            );
            description.add(
                new Translation(
                    "dandelion_auctions.ah.owner",
                    getPlayerName(server)
                )
            );
        }

        return new MenuItemBuilder(this.stack).lore(description, true).build();
    }

    private Component getPlayerName(final MinecraftServer server) {
        Component unknownPlayer = Component
            .translatable("dandelion_auctions.ah.unknown_profile")
            .withStyle(NAME_STYLE)
        ;
        if(server == null) {
            return unknownPlayer;
        }

        ServerPlayer player = server.getPlayerList().getPlayer( this.owner );
        if(player != null) {
            return player.getDisplayName().copy().withStyle(NAME_STYLE);
        }

        Optional<GameProfile> profile = server.services().profileResolver().fetchById( this.owner );
        if( profile.isPresent() ) {
            return Component.literal( profile.get().name() ).withStyle(NAME_STYLE);
        } else {
            return unknownPlayer;
        }
    }
    private String durationToReadableString(Duration duration) {
        return String.format(
            "%02d:%02d:%02d:%02d",
            duration.toDaysPart(),
            duration.toHoursPart(),
            duration.toMinutesPart(),
            duration.toSecondsPart()
        );
    }

    static {
        PRICE_STYLE = Style.EMPTY.withColor(0xFFF5BB00).withItalic(false);
        NAME_STYLE  = Style.EMPTY.withColor(TextColor.WHITE).withItalic(true);
        ACTIVE_PERIOD = Period.of(0, 0, 7);
    }
}
