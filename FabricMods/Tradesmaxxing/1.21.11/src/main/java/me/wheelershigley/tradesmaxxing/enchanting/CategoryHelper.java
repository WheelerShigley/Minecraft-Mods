package me.wheelershigley.tradesmaxxing.enchanting;

import me.wheelershigley.tradesmaxxing.Tradesmaxxing;
import net.minecraft.util.math.random.Random;

import java.util.UUID;

public class CategoryHelper {
    public static EnchantmentCategories getCategory(UUID seed) {
        EnchantmentCategories[] categories = EnchantmentCategories.values();
        Random random = Random.create(
            seed.getMostSignificantBits() ^ seed.getLeastSignificantBits()
        );
        return categories[ random.nextInt(categories.length) ];
    }

    public static String getCategoryTranslationKey(EnchantmentCategories category) {
        return "category." + Tradesmaxxing.MOD_ID + "." + category.toString().toLowerCase();
    }
}
