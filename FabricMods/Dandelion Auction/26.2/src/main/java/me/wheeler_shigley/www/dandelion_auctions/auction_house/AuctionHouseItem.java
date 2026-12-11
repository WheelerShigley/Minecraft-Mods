package me.wheeler_shigley.www.dandelion_auctions.auction_house;

import me.wheeler_shigley.www.dandelion_auctions.api.EconomyValue;
import me.wheeler_shigley.www.dandelion_auctions.api.Translation;
import me.wheeler_shigley.www.dandelion_auctions.api.helper.PermissionHelper;
import me.wheeler_shigley.www.dandelion_auctions.api.helper.PlayerHelper;
import me.wheeler_shigley.www.dandelion_auctions.menu.MenuItemBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.List;

import static me.wheeler_shigley.www.dandelion_auctions.DandelionAuctions.PRICE_STYLE;
import static me.wheeler_shigley.www.dandelion_auctions.DandelionAuctions.NAME_STYLE;

public class AuctionHouseItem {
    private final ItemStack stack;
    private final UUID owner;
    private final Instant expiryTime;

    private final EconomyValue value;

    public AuctionHouseItem(
        @NotNull UUID owner,
        @NotNull ItemStack itemStack,
        @NotNull EconomyValue value
    ) {
        this.owner = owner;
        this.stack = itemStack;
        this.value = value;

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
    public final EconomyValue getValue() {
        return this.value;
    }
    public final Instant getExpiryTime() {
        return this.expiryTime;
    }

    public ItemStack toSanitizedItemStack(final MinecraftServer server) {
        final List<Component> description; {
            final Component DURATION = durationToReadableComponent();

            description = new LinkedList<>();
            description.add(
                Component.literal( this.value.toString(server) ).withStyle(PRICE_STYLE)
            );
            description.add(
                new Translation(
                    "menu_item.dandelion_auctions.listing.expiry",
                    DURATION
                ).toComponent()
            );
            description.add(
                new Translation(
                    "menu_item.dandelion_auctions.listing.owner",
                    PlayerHelper.getPlayerNameComponent(this.owner, server, NAME_STYLE)
                ).toComponent()
            );
        }

        return new MenuItemBuilder(this.stack).componentsLore(description, true).build();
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

    public String toString(MinecraftServer server) {
        String name = PlayerHelper.getPlayerName(owner, server);
        if(name == null) {
            name = owner.toString();
        }

        boolean isStandard = stack.getComponentsPatch().isEmpty();
        return
            stack.toString() + (isStandard ? "" : '*') +
            " for " +
            value.toString(server) +
            " by \"" +
            name +
            "\""
        ;
    }
}
