package www.wheelershigley.me.tradesmaxxing;

import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import net.fabricmc.loader.api.FabricLoader;
import www.wheelershigley.me.tradesmaxxing.events.ServerLifeCycleEventListeners;
import www.wheelershigley.me.tradesmaxxing.registrations.GameRules;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Tradesmaxxing implements ModInitializer {
    public static final String MOD_ID = "tradesmaxxing";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /* TODO
     * Bug?: when first setting unlimited-trades, one may need to restock to be successfully trade
     * Make all trades minimum-cost
     * Make minimum-cost a GameRule?
     * Make categories a GameRule?
     *
     * 1.21.11 new alpha release
     * 26.1 - 26.4, 26.4.1
     */

    @Override
    public void onInitialize() {
        ServerLifeCycleEventListeners.register();
        GameRules.initialize();

        loadPolymer();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    private static void loadPolymer() {
        boolean isLoaded = FabricLoader.getInstance().isModLoaded("polymer-resource-pack");
        if(!isLoaded) {
            return;
        }

        PolymerResourcePackUtils.addModAssets(MOD_ID);
        PolymerResourcePackUtils.markAsRequired();
    }
}
