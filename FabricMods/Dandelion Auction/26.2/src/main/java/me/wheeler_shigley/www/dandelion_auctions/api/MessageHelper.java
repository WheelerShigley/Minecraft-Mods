package me.wheeler_shigley.www.dandelion_auctions.api;

import me.wheeler_shigley.www.dandelion_auctions.DandelionAuctions;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseItem;
import me.wheeler_shigley.www.dandelion_auctions.configuration.ConfigurationSave;
import me.wheeler_shigley.www.dandelion_auctions.configuration.NotificationType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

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
       return sendSuccessMessage(player, false, "message.dandelion_auctions.listing_success");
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
        return sendSuccessMessage(player, false, "message.dandelion_auctions.purchased_item");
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
            false,
            "message.dandelion_auctions.delist",
            resolution.getDisplayName().getString()
        );
    }

    public static void sendAllSuccessMessage(
        @NotNull List<ServerPlayer> players,
        @NotNull String translationKey,
        String... arguments
    ) {
        NotificationType type = ConfigurationSave.INSTANCE.getInstanceData().getData().LISTING_NOTIFICATIONS();
        if( type.equals(NotificationType.None) ) {
            return;
        }

        boolean overlay = type.equals(NotificationType.ActionBar);
        for(ServerPlayer player : players) {
            sendSuccessMessage(player, overlay, translationKey, arguments);
        }
    }
    public static boolean sendSuccessMessage(
        @Nullable ServerPlayer player,
                  boolean overlay,
        @NotNull  String translationKey,
                  String... arguments
    ) {
        sendSound(player, SoundEvents.VAULT_INSERT_ITEM);
        return sendMessage(
            player,
            ( new Translation(translationKey, arguments) ).toComponent(),
            SUCCESS_STYLE,
            overlay
        );
    }

    public static void sendAllInfoMessage(
        @NotNull List<ServerPlayer> players,
        @NotNull String translationKey,
        String... arguments
    ) {
        NotificationType type = ConfigurationSave.INSTANCE.getInstanceData().getData().LISTING_NOTIFICATIONS();
        if( type.equals(NotificationType.None) ) {
            return;
        }

        boolean overlay = type.equals(NotificationType.ActionBar);
        for(ServerPlayer player : players) {
            sendInfoMessage(player, overlay, translationKey, arguments);
        }
    }
    public static boolean sendInfoMessage(
        @Nullable ServerPlayer player,
                  boolean overlay,
        @NotNull  String translationKey,
                  String... arguments
    ) {
        return sendMessage(
            player,
            ( new Translation(translationKey, arguments) ).toComponent(),
            INFO_STYLE,
            overlay
        );
    }

    public static void sendAllErrorMessage(
        @NotNull List<ServerPlayer> players,
        @NotNull String translationKey,
        String... arguments
    ) {
        NotificationType type = ConfigurationSave.INSTANCE.getInstanceData().getData().LISTING_NOTIFICATIONS();
        if( type.equals(NotificationType.None) ) {
            return;
        }

        boolean overlay = type.equals(NotificationType.ActionBar);
        for(ServerPlayer player : players) {
            sendErrorMessage(player, overlay, translationKey, arguments);
        }
    }
    public static boolean sendErrorMessage(
        @Nullable ServerPlayer player,
                  boolean overlay,
        @NotNull  String translationKey,
                  String... arguments
    ) {
        return sendMessage(
            player,
            ( new Translation(translationKey, arguments) ).toComponent(),
            ERROR_STYLE,
            overlay
        );
    }

    private static boolean isLoggingEnabled() {
        return ConfigurationSave.INSTANCE.getInstanceData().getData().LOGGING_ENABLED();
    }

    private static boolean sendMessage(
        @Nullable ServerPlayer player,
        @NotNull  Component message,
        @NotNull  Style style,
                  boolean overlay
    ) {
        if(player == null) {
            return false;
        }
        player.sendSystemMessage( message.copy().withStyle(style), overlay );
        return true;
    }

    static {
        SUCCESS_STYLE = Style.EMPTY.withColor(ChatFormatting.GREEN);
        INFO_STYLE = Style.EMPTY.withColor(ChatFormatting.YELLOW);
        ERROR_STYLE = Style.EMPTY.withColor(ChatFormatting.RED);
    }
}
