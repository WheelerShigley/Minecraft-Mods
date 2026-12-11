package me.wheeler_shigley.www.dandelion_auctions.api.helper;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.jetbrains.annotations.NotNull;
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
            .translatable("menu_item.dandelion_auctions.listing.unknown_profile")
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

    public static void sendSound(
        @Nullable ServerPlayer player,
        @NotNull SoundEvent soundEvent
    ) {
        if(player == null) {
            return;
        }

        player.connection.send(
            new ClientboundSoundPacket(
                Holder.direct(soundEvent),
                SoundSource.PLAYERS,
                player.getX(),
                player.getY(),
                player.getZ(),
                1.0f,
                1.0f,
                player.getRandom().nextLong()
            )
        );
    }
}
