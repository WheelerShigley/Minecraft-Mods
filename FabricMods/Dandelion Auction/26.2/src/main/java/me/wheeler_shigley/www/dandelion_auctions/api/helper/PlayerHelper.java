package me.wheeler_shigley.www.dandelion_auctions.api.helper;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class PlayerHelper {
    public static @Nullable ServerPlayer getServerPlayer(
        final UUID playerUUID,
        final MinecraftServer server
    ) {
        if(server == null) {
            return null;
        }
        return server.getPlayerList().getPlayer(playerUUID);
    }

    public static @Nullable GameProfile getGameProfile(
        final UUID playerUUID,
        final MinecraftServer server
    ) {
        if(server == null) {
            return null;
        }

        ServerPlayer player = server.getPlayerList().getPlayer(playerUUID);
        if(player != null) {
            return player.getGameProfile();
        }

        Optional<GameProfile> profile = server.services().profileResolver().fetchById(playerUUID);
        return profile.orElse(null);
    }

    public static Component getPlayerNameComponent(
        final UUID playerUUID,
        final MinecraftServer server,
        final Style NAME_STYLE
    ) {
        Component unknownPlayer = Component
            .translatable("dandelion_auctions.ah.unknown_profile")
            .withStyle(NAME_STYLE)
        ;
        String name = getPlayerName(playerUUID, server);
        if(name == null) {
            return unknownPlayer;
        }
        return Component.literal(name).withStyle(NAME_STYLE);
    }
    public static @Nullable String getPlayerName(
        final UUID playerUUID,
        final MinecraftServer server
    ) {
        GameProfile profile = getGameProfile(playerUUID, server);
        if(profile == null) {
            return null;
        }
        return profile.name();
    }
}
