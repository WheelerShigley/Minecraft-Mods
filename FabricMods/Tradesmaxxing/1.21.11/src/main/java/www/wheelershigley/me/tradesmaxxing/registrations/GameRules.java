package www.wheelershigley.me.tradesmaxxing.registrations;

import www.wheelershigley.me.tradesmaxxing.Tradesmaxxing;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

public class GameRules {
    public static final GameRule<Boolean> LIBRARIAN_CATEGORIZATION = GameRuleBuilder
        .forBoolean(true)
        .category(GameRuleCategory.MOBS)
        .buildAndRegister(
            Tradesmaxxing.id("librarian_categorization")
        )
    ;
    public static final GameRule<Boolean> MINIMUM_PRICING = GameRuleBuilder
        .forBoolean(true)
        .category(GameRuleCategory.MOBS)
        .buildAndRegister(
            Tradesmaxxing.id("minimum_pricing")
        )
    ;
    public static final GameRule<Boolean> SHARED_REPUTATION = GameRuleBuilder
        .forBoolean(false)
        .category(GameRuleCategory.MOBS)
        .buildAndRegister(
            Tradesmaxxing.id("shared_reputation")
        )
    ;
    public static final GameRule<Boolean> UNLIMITED_USES = GameRuleBuilder
        .forBoolean(false)
        .category(GameRuleCategory.MOBS)
        .buildAndRegister(
            Tradesmaxxing.id("unlimited_uses")
        )
    ;

    public static void initialize() {}
}
