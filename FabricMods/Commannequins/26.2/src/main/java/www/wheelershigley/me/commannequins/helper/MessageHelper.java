package www.wheelershigley.me.commannequins.helper;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MessageHelper {
    private static final Style STYLE, ERROR_STYLE;

    public static boolean sendMessage(
        @Nullable final ServerPlayer player,
        @NotNull  final String translationKey,
                  final String... arguments
    ) {
        return sendMessage(player, translationKey, STYLE, arguments);
    }

    public static boolean sendErrorMessage(
        @Nullable final ServerPlayer player,
        @NotNull  final String translationKey,
                  final String... arguments
    ) {
        return sendMessage(player, translationKey, ERROR_STYLE, arguments);
    }

    private static boolean sendMessage(
        @Nullable final ServerPlayer player,
        @NotNull  final String translationKey,
        @NotNull  final Style style,
                  final Object[] arguments
    ) {
        if(player == null) {
            return false;
        }

        player.sendSystemMessage(
            Component.translatable(translationKey, arguments).withStyle(style)
        );
        return true;
    }

    static {
        STYLE       = Style.EMPTY.withColor(TextColor.WHITE).withItalic(false);
        ERROR_STYLE = Style.EMPTY.withColor(TextColor.RED  ).withItalic(false);
    }
}
