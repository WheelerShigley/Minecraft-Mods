package me.wheelershigley.www.window.portal;

import me.wheelershigley.www.window.Window;
import me.wheelershigley.www.window.registrations.WindowBlocks;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.fabricmc.fabric.api.event.registry.RegistryAttributeHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class CustomPortalPOI {
    public static final Map< DyeColor, ResourceKey<PoiType> > portalPOIs;

    public static void staticInitialize() {}

    public static void register() {
        RegistryAttributeHolder
            .get(BuiltInRegistries.POINT_OF_INTEREST_TYPE)
            .addAttribute(RegistryAttribute.OPTIONAL)
        ;
        for( DyeColor color : DyeColor.values() ) {
            ResourceKey<PoiType> key = portalPOIs.get(color);
            PoiTypes.register(
                key,
                matchingStatesFor(color),
                0,
                1
            );
        }
    }

    private static Set<BlockState> matchingStatesFor(DyeColor color) {
        return new HashSet<>(
            WindowBlocks.coloredPortals
                .get(color)
                .getStateDefinition()
                .getPossibleStates()
        );
    }

    static {
        portalPOIs = new HashMap<>();
        for( DyeColor color : DyeColor.values() ) {
            portalPOIs.put(
                color,
                ResourceKey.create(
                    Registries.POINT_OF_INTEREST_TYPE,
                    Window.getWindowIdentifier(color.getName() + "_portal")
                )
            );
        }

        register();
    }
}
