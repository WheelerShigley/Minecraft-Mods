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
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;

public class AuctionHouseItem {
    private static final Style PRICE_STYLE, NAME_STYLE;
    private static final Duration ACTIVE_DURATION;

    private final ItemStack stack;
    private final UUID owner;
    private final Instant expiryTime;

    public AuctionHouseItem(UUID owner, ItemStack itemStack) {
        this.owner = owner;
        this.stack = itemStack;
        //TODO: Luckperms expiry
        this.expiryTime = Instant.now().plus(ACTIVE_DURATION);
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
            final Component DURATION = durationToReadableComponent(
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
                    DURATION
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
    private Component durationToReadableComponent(Duration duration) {
        String value = String.format(
            "%02d:%02d:%02d:%02d",
            duration.toDaysPart(),
            duration.toHoursPart(),
            duration.toMinutesPart(),
            duration.toSecondsPart()
        );

        // linearly-interpolate between red/yellow/green as the time goes down
        double percentage = (
            ( (double)duration.toSeconds() )
            / ( (double) ACTIVE_DURATION.toSeconds() )
        );
        int color = interpolateColors(TextColor.GREEN.getValue(), TextColor.RED.getValue(), percentage);

        return Component.literal(value).withColor(color);
    }
    private int interpolateColors(int first_color, int second_color, double percentage) {
        percentage = Math.clamp(percentage, 0.0, 1.0);

        int alpha = (int) (
                     percentage  * ( (first_color  >> 24) & 0xFF )
            + (1.0 - percentage) * ( (second_color >> 24) & 0xFF )
        );
        int red = (int) (
                     percentage  * ( (first_color  >> 16) & 0xFF )
            + (1.0 - percentage) * ( (second_color >> 16) & 0xFF )
        );
        int green = (int) (
                     percentage  * ( (first_color  >> 8) & 0xFF )
            + (1.0 - percentage) * ( (second_color >> 8) & 0xFF )
        );
        int blue = (int) (
                     percentage  * (first_color  & 0xFF)
            + (1.0 - percentage) * (second_color & 0xFF)
        );

        return (alpha << 24) | (red << 16) | (green << 8) | (blue);
    }

    static {
        PRICE_STYLE = Style.EMPTY.withColor(0xFFF5BB00).withItalic(false);
        NAME_STYLE  = Style.EMPTY.withColor(TextColor.WHITE).withItalic(true);
        ACTIVE_DURATION = Duration.of(7, ChronoUnit.DAYS);
    }
}
