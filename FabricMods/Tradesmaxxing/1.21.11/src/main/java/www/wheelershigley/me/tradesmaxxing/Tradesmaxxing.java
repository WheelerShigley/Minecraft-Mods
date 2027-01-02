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
     * Multi-version Code-base
     * 26.1 - 26.4, 26.4.1
     *
     * Modrinth.md
     *     overview
     *     game-rules
     *         librarian-categorization: categories + duplicate-avoidance
     *         minimum-pricing: enchanted tools/armor/books -> minimum cost
     *             does not alter existing trades
     *         shared-reputation:
     *             explain maximum-overlap and decay
     *         unlimited-trades
     *             loop disclosure
     *             item-quantity/speed disclosure (many items, fast)
     *     advanced usage: enchantments-shuffle may change automatic-categorization, therefore changing the category of individual, existing librarians.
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
