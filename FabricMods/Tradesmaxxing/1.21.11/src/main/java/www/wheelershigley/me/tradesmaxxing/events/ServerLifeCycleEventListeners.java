package www.wheelershigley.me.tradesmaxxing.events;

import www.wheelershigley.me.tradesmaxxing.enchanting.EnchantmentCategoryMaps;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public class ServerLifeCycleEventListeners {
    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(
            (server) -> {
                EnchantmentCategoryMaps.initialize( server.registryAccess() );
            }
        );
    }
}
