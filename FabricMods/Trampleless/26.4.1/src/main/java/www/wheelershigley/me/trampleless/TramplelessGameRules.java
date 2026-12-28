package www.wheelershigley.me.trampleless;

import eu.pb4.polymer.core.api.other.PolymerGameRule;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

public class TramplelessGameRules {
    public static GameRule<Boolean>
        FARMLAND_TRAMPLING,
        FEATHER_FALLING_TRAMPLING
    ;

    public static void registerGameRules() {
        FARMLAND_TRAMPLING = PolymerGameRule.registerOverlay(
            GameRuleBuilder
                .forBoolean(true)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(
                    Trampleless.id("farmland_trampling")
                )
        );
        FEATHER_FALLING_TRAMPLING = PolymerGameRule.registerOverlay(
            GameRuleBuilder
                .forBoolean(false)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(
                    Trampleless.id("feather_falling_trampling")
                )
        );
    }
}
