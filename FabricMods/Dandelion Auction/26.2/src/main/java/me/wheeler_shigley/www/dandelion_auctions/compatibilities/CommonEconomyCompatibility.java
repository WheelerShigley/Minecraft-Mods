package me.wheeler_shigley.www.dandelion_auctions.compatibilities;

import net.fabricmc.loader.api.FabricLoader;

public class CommonEconomyCompatibility extends Compatibility {
    @Override
    public boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded("common-economy-api");
    }
}
