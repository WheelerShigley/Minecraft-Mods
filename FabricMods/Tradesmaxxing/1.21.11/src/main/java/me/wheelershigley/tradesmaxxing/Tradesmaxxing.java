package me.wheelershigley.tradesmaxxing;

import me.wheelershigley.tradesmaxxing.events.ServerLifeCycleEventListeners;
import me.wheelershigley.tradesmaxxing.registrations.GameRules;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Tradesmaxxing implements ModInitializer {
    public static final String MOD_ID = "tradesmaxxing";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /* TODO
     * Bug: swift-sneak (treasure-only) enchant in pool
     *     This also means not including *any* empty sets (minor bug)
     * Category Naming (EnchantmentCategory, from EnchantedBookFactoryLevelPriceUseMixin::getCategory)
     * 
     * Shared Discounts
     * Book-Grouping(s)
     * Loop-fixes
     */

    @Override public void onInitialize() {
        ServerLifeCycleEventListeners.register();
        GameRules.initialize();
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
