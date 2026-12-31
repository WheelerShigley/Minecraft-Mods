package me.wheelershigley.tradesmaxxing.events;

import me.wheelershigley.tradesmaxxing.enchanting.EnchantmentCategoryMaps;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public class ServerLifeCycleEventListeners {
    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(
            (server) -> {
                EnchantmentCategoryMaps.initialize( server.getRegistryManager() );
            }
        );
    }
}
