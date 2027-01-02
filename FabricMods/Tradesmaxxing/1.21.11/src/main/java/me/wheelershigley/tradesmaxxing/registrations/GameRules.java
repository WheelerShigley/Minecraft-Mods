package me.wheelershigley.tradesmaxxing.registrations;

import me.wheelershigley.tradesmaxxing.Tradesmaxxing;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.world.rule.GameRule;
import net.minecraft.world.rule.GameRuleCategory;

public class GameRules {
    public static final GameRule<Boolean> UNLIMITED_USES = GameRuleBuilder
        .forBoolean(false)
        .category(GameRuleCategory.MOBS)
        .buildAndRegister(
            Tradesmaxxing.id("unlimited_uses")
        )
    ;
    public static final GameRule<Boolean> SHARED_REPUTATION = GameRuleBuilder
        .forBoolean(false)
        .category(GameRuleCategory.MOBS)
        .buildAndRegister(
            Tradesmaxxing.id("shared_reputation")
        )
    ;

    public static void initialize() {}
}
