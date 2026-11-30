package me.wheeler_shigley.www.dandelion_auctions.events;

import me.wheeler_shigley.www.dandelion_auctions.configuration.AuctionHouseSave;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;

public class ServerLifeCycleListeners {
    public static void register() {
        ServerLifecycleEvents.AFTER_SAVE.register(ServerLifeCycleListeners::save);
        ServerLifecycleEvents.SERVER_STOPPING.register(ServerLifeCycleListeners::save);
    }

    private static void save(MinecraftServer server, boolean flush, boolean force) {
        save(server);
    }
    private static void save(MinecraftServer server) {
        AuctionHouseSave.INSTANCE.save();
    }
}
