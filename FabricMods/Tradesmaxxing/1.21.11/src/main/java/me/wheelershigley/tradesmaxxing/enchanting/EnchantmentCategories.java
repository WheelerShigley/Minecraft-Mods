package me.wheelershigley.tradesmaxxing.enchanting;

import net.minecraft.text.Text;
import net.minecraft.text.object.AtlasTextObjectContents;
import net.minecraft.util.Atlases;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

import java.util.UUID;

public enum EnchantmentCategories {
    Any("nether_star"),
    Pickaxe("iron_pickaxe"),
    Shovel("iron_shovel"),
    Hoe("iron_hoe"),
    Axe("iron_axe"),
    Rod("fishing_rod"),
    Armor("iron_chestplate"),
    Helmet("iron_helmet"),
    Chestplate("iron_chestplate"),
    Leggings("iron_leggings"),
    Boots("iron_boots"),
    Sword("iron_sword"),
    Trident("trident"),
    Spear("iron_spear"),
    Mace("mace"),
    Bow("bow"),
    Crossbow("crossbow_standby");

    private final Text SPRITE;

    EnchantmentCategories(String path) {
        SPRITE = Text.object(
            new AtlasTextObjectContents(
                Atlases.ITEMS,
                Identifier.ofVanilla("item/" + path)
            )
        ).styled(
            style -> style.withColor(0xFFFFFF)
        );
    }

    public final Text getSprite() {
        return SPRITE;
    }
}
