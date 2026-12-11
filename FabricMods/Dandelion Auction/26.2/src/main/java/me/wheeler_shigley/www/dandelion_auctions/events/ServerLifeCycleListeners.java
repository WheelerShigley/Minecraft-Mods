package me.wheeler_shigley.www.dandelion_auctions.events;

import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseData;
import me.wheeler_shigley.www.dandelion_auctions.auction_house.AuctionHouseSave;
import me.wheeler_shigley.www.dandelion_auctions.configuration.ConfigurationSave;
import me.wheeler_shigley.www.dandelion_auctions.history.HistorySave;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

public class ServerLifeCycleListeners {
    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(AuctionHouseSave::initialize);
        ServerLifecycleEvents.SERVER_STARTED.register(AuctionHouseData::initialize);

        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register(
            (_, _, success) -> {
                if(!success) {
                    return;
                }
                ConfigurationSave.reload();
            }
        );

        ServerLifecycleEvents.AFTER_SAVE.register(ServerLifeCycleListeners::save);
        ServerLifecycleEvents.SERVER_STOPPING.register(ServerLifeCycleListeners::save);

        ServerTickEvents.END_SERVER_TICK.register(
            (server) -> {
                AuctionHouseSave.INSTANCE.getInstanceData().tick(server);
            }
        );
    }

    private static void save(MinecraftServer server, boolean flush, boolean force) {
        save(server);
    }
    private static void save(MinecraftServer server) {
        AuctionHouseSave .INSTANCE.save( server.registryAccess() );
        ConfigurationSave.INSTANCE.save(null);
        HistorySave      .INSTANCE.save(null);
    }
}
