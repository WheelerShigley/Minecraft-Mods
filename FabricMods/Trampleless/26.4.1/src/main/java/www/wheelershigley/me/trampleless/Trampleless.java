package www.wheelershigley.me.trampleless;

import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

import static www.wheelershigley.me.trampleless.TramplelessGameRules.registerGameRules;

public class Trampleless implements ModInitializer {
    public static final String MOD_ID = "trampleless";

    @Override
    public void onInitialize() {
        registerGameRules();

        PolymerResourcePackUtils.addModAssets(MOD_ID);
        PolymerResourcePackUtils.markAsRequired();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
