package me.wheeler_shigley.www.dandelion_auctions.events;

import me.wheeler_shigley.www.dandelion_auctions.configuration.AuctionHouseSave;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

public class ServerLifeCycleListeners {
    public static void register() {
        ServerLifecycleEvents.AFTER_SAVE.register(ServerLifeCycleListeners::save);
        ServerLifecycleEvents.SERVER_STOPPING.register(ServerLifeCycleListeners::save);

        ServerTickEvents.END_SERVER_TICK.register(
            (_) -> {
                AuctionHouseSave.INSTANCE.getInstanceData().getData().tick();
            }
        );
    }

    private static void save(MinecraftServer server, boolean flush, boolean force) {
        save(server);
    }
    private static void save(MinecraftServer server) {
        AuctionHouseSave.INSTANCE.save();
    }
}
