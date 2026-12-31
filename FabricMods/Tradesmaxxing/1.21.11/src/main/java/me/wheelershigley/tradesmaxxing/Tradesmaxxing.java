package me.wheelershigley.tradesmaxxing;

import me.wheelershigley.tradesmaxxing.registrations.GameRules;
import net.fabricmc.api.ModInitializer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Tradesmaxxing implements ModInitializer {
    public static final String MOD_ID = "tradesmaxxing";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override public void onInitialize() {
        GameRules.initialize();
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
