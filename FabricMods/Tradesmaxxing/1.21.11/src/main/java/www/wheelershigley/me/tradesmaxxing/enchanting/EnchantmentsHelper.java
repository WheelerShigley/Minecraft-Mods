package www.wheelershigley.me.tradesmaxxing.enchanting;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.Set;

public class EnchantmentsHelper {
    public static int getMinimumMaximumCost(Set< Holder<Enchantment> > enchantments) {
        int minimum_cost = 0;
        for(Holder<Enchantment> enchantmentEntry : enchantments) {
            int level = enchantmentEntry.value().getMaxLevel();

            //Minimum Cost of Enchantment, by Level
            int cost = 3*level+2;
            if( enchantmentEntry.is(EnchantmentTags.DOUBLE_TRADE_PRICE) ) {
                cost *= 2;
            }
            minimum_cost += cost;
        }
        return Math.clamp(
            minimum_cost,
            1,
            Items.EMERALD.getDefaultMaxStackSize()
        );
    }

    public static int getMinimumMaximumCost(ItemStack stack) {
        return getMinimumMaximumCost(
            getEnchantments(stack)
        );
    }

    public static Set< Holder<Enchantment> > getEnchantments(ItemStack stack) {
        ItemEnchantments enchantmentsComponent; {
            DataComponentType<ItemEnchantments> enchantmentComponentType = getEnchantmentComponentType(stack);
            enchantmentsComponent = stack.get(enchantmentComponentType);
        }

        if(
            enchantmentsComponent == null
            || enchantmentsComponent.isEmpty()
        ) {
            return Set.of();
        }
        return enchantmentsComponent.keySet();
    }

    public static ItemStack getEnchantedItemWithMaximumLevels(ItemStack enchantedItem) {
        Set< Holder<Enchantment> > enchantments = EnchantmentsHelper.getEnchantments(enchantedItem);

        //Get Maximum Levels Component
        ItemEnchantments.Mutable maximumEnchantmentComponentBuilder = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for(Holder<Enchantment> enchantmentEntry : enchantments) {
            maximumEnchantmentComponentBuilder.upgrade(
                enchantmentEntry,
                enchantmentEntry.value().getMaxLevel()
            );
        }

        //Set Component and return
        ItemStack result = enchantedItem.copy();
        DataComponentType<ItemEnchantments> enchantmentComponentType = getEnchantmentComponentType(result);
        result.set(
            enchantmentComponentType,
            maximumEnchantmentComponentBuilder.toImmutable()
        );
        return result;
    }

    private static DataComponentType<ItemEnchantments> getEnchantmentComponentType(ItemStack stack) {
        if( stack.getItem().equals(Items.ENCHANTED_BOOK) ) {
            return DataComponents.STORED_ENCHANTMENTS;
        } else {
            return DataComponents.ENCHANTMENTS;
        }
    }
}
