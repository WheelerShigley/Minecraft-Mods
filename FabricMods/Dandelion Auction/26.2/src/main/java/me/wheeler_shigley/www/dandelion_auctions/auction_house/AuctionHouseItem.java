package me.wheeler_shigley.www.dandelion_auctions.auction_house;

import me.wheeler_shigley.www.dandelion_auctions.api.Translation;
import me.wheeler_shigley.www.dandelion_auctions.api.helper.PermissionHelper;
import me.wheeler_shigley.www.dandelion_auctions.api.helper.PlayerHelper;
import me.wheeler_shigley.www.dandelion_auctions.menu.MenuItemBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;

public class AuctionHouseItem {
    private static final Style PRICE_STYLE, NAME_STYLE;

    private final ItemStack stack;
    private final UUID owner;
    private final Instant expiryTime;

    public AuctionHouseItem(UUID owner, ItemStack itemStack) {
        this.owner = owner;
        this.stack = itemStack;
        this.expiryTime = Instant.now().plus(
            PermissionHelper.getExpiryDuration(owner)
        );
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
            final Component DURATION = durationToReadableComponent();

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
                    PlayerHelper.getPlayerName(this.owner, server, NAME_STYLE)
                )
            );
        }

        return new MenuItemBuilder(this.stack).lore(description, true).build();
    }
    private Component durationToReadableComponent() {
        Duration duration = Duration.between(Instant.now(), this.expiryTime);
        String value = String.format(
            "%02d:%02d:%02d:%02d",
            duration.toDaysPart(),
            duration.toHoursPart(),
            duration.toMinutesPart(),
            duration.toSecondsPart()
        );

        // linearly-interpolate between red/yellow/green as the time goes down
        Duration expiryLength = PermissionHelper.getExpiryDuration(this.owner);
        double percentage = (
              ( (double)duration.toSeconds()     )
            / ( (double)expiryLength.toSeconds() )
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
    }
}
