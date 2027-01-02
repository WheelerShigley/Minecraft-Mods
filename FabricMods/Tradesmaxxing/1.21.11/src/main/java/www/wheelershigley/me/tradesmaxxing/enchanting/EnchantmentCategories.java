package www.wheelershigley.me.tradesmaxxing.enchanting;

import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;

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

    private final Component SPRITE;

    EnchantmentCategories(String path) {
        SPRITE = Component.object(
            new AtlasSprite(
                AtlasIds.ITEMS,
                Identifier.withDefaultNamespace("item/" + path)
            )
        ).withStyle(
            style -> style.withColor(0xFFFFFF)
        );
    }

    public final Component getSprite() {
        return SPRITE;
    }
}
