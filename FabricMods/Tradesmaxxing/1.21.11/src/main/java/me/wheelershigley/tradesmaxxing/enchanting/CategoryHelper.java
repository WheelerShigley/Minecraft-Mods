package me.wheelershigley.tradesmaxxing.enchanting;

import net.minecraft.util.math.random.Random;

import java.util.UUID;

public class CategoryHelper {
    public static EnchantmentCategory getCategory(UUID seed) {
        EnchantmentCategory[] categories = EnchantmentCategory.values();
        Random random = Random.create(
                seed.getMostSignificantBits() ^ seed.getLeastSignificantBits()
        );
        return categories[ random.nextInt(categories.length) ];
    }
}
