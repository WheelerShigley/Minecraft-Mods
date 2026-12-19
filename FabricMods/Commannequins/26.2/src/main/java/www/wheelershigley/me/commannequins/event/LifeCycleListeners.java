package www.wheelershigley.me.commannequins.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import www.wheelershigley.me.commannequins.data.DefinitionsSave;

public class LifeCycleListeners {
    public static void register() {
        ServerLifecycleEvents.SERVER_STARTING.register(LifeCycleListeners::initialize);

        ServerLifecycleEvents.AFTER_SAVE.register(LifeCycleListeners::save);
        ServerLifecycleEvents.SERVER_STOPPING.register(LifeCycleListeners::save);

        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register(LifeCycleListeners::reload);
    }

    private static void initialize(MinecraftServer server) {
        DefinitionsSave.initialize();
    }

    private static void save(MinecraftServer server, boolean flush, boolean force) {
        save(server);
    }
    private static void save(MinecraftServer server) {
        DefinitionsSave.INSTANCE.save();
    }

    private static void reload(MinecraftServer server, CloseableResourceManager manager, boolean success) {
        if(!success) {
            return;
        }
        DefinitionsSave.INSTANCE.reload();
    }
}
