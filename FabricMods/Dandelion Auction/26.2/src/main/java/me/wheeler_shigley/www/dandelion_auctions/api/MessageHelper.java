package me.wheeler_shigley.www.dandelion_auctions.api;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MessageHelper {
    private static final Style SUCCESS_STYLE, INFO_STYLE, ERROR_STYLE;

    public static boolean sendSuccessMessage(
        @Nullable ServerPlayer player,
        @NotNull String translationKey,
        String... arguments
    ) {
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
