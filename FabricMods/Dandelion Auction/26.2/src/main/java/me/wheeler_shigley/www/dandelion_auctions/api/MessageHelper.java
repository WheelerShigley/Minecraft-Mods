package me.wheeler_shigley.www.dandelion_auctions.api;

import me.wheeler_shigley.www.dandelion_auctions.DandelionAuctions;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseItem;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionInteraction;
import me.wheeler_shigley.www.dandelion_auctions.configuration.ConfigurationSave;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static me.wheeler_shigley.www.dandelion_auctions.api.helper.PlayerHelper.sendSound;

public class MessageHelper {
    private static final Style SUCCESS_STYLE, INFO_STYLE, ERROR_STYLE;

    public static boolean logNewListing(
        final @NotNull ServerPlayer player,
        final @NotNull AuctionHouseItem listing,
        final @NotNull MinecraftServer server
    ) {
        if( isLoggingEnabled() ) {
            DandelionAuctions.LOGGER.info(
                "{} listed ({}).",
                player.getName().getString(),
                listing.toString(server)
            );
        }
       return sendSuccessMessage(player, "message.dandelion_auctions.listing_success");
    }
    public static boolean logPurchase(
        final @NotNull ServerPlayer player,
        final @NotNull AuctionHouseItem listing,
        final @NotNull MinecraftServer server
    ) {
        if( isLoggingEnabled() ) {
            DandelionAuctions.LOGGER.info(
                "{} purchased ({}).",
                player.getName().getString(),
                listing.toString(server)
            );
        }
        return sendSuccessMessage(player, "message.dandelion_auctions.purchased_item");
    }

    public static boolean logDelisting(
        final @NotNull ServerPlayer player,
        final @NotNull AuctionHouseItem listing,
        final @NotNull ItemStack resolution,
        final @NotNull MinecraftServer server
    ) {
        if( isLoggingEnabled() ) {
            DandelionAuctions.LOGGER.info(
                "{} delisted ({}).",
                player.getName().getString(),
                listing.toString(server)
            );
        }
        sendSound(player, SoundEvents.VAULT_DEACTIVATE);
        return sendInfoMessage(
            player,
            "message.dandelion_auctions.delist",
            resolution.getDisplayName().getString()
        );
    }

    public static boolean sendSuccessMessage(
        @Nullable ServerPlayer player,
        @NotNull String translationKey,
        String... arguments
    ) {
        sendSound(player, SoundEvents.VAULT_INSERT_ITEM);
        return sendMessage(
            player,
            ( new Translation(translationKey, arguments) ).toComponent(),
            SUCCESS_STYLE
        );
    }
    public static boolean sendInfoMessage(
        @Nullable ServerPlayer player,
        @NotNull String translationKey,
        String... arguments
    ) {
        return sendMessage(
            player,
            ( new Translation(translationKey, arguments) ).toComponent(),
            INFO_STYLE
        );
    }
    public static boolean sendErrorMessage(
        @Nullable ServerPlayer player,
        @NotNull String translationKey,
        String... arguments
    ) {
        return sendMessage(
            player,
            ( new Translation(translationKey, arguments) ).toComponent(),
            ERROR_STYLE
        );
    }

    private static boolean isLoggingEnabled() {
        return ConfigurationSave.INSTANCE.getInstanceData().getData().LOGGING_ENABLED();
    }

    private static boolean sendMessage(
        @Nullable ServerPlayer player,
        @NotNull  Component message,
        @NotNull  Style style
    ) {
        if(player == null) {
            return false;
        }
        player.sendSystemMessage( message.copy().withStyle(style) );
        return true;
    }

    static {
        SUCCESS_STYLE = Style.EMPTY.withColor(ChatFormatting.GREEN);
        INFO_STYLE = Style.EMPTY.withColor(ChatFormatting.YELLOW);
        ERROR_STYLE = Style.EMPTY.withColor(ChatFormatting.RED);
    }
}
