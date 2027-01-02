package www.wheelershigley.me.tradesmaxxing.enchanting;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public class EnchantmentsHelper {
    private static final int MAXIMUM_MAXIMUM = Items.EMERALD.getDefaultMaxStackSize();

    public static int getCost(
        @NotNull  Set< Holder<Enchantment> > enchantments,
                  boolean forceMinimumMaximum
    ) {
        int minimum_cost = 0;
        int maximum_cost = 0;
        for(Holder<Enchantment> enchantmentEntry : enchantments) {
            int level = enchantmentEntry.value().getMaxLevel();

            int _minimum =  3*level+2;
            int _maximum = 13*level+6;
            if( enchantmentEntry.is(EnchantmentTags.DOUBLE_TRADE_PRICE) ) {
                _minimum *= 2;
                _maximum *= 2;
            }
            minimum_cost += _minimum;
            maximum_cost += _maximum;
        }
        minimum_cost = Math.clamp(minimum_cost, 1, MAXIMUM_MAXIMUM);
        if(forceMinimumMaximum) {
            return minimum_cost;
        }

        maximum_cost = Math.clamp(maximum_cost, 1, MAXIMUM_MAXIMUM);
        int random = minimum_cost + (int)(
            Math.random() * (maximum_cost - minimum_cost + 1)
        );
        return random;
    }

    public static int getCost(ItemStack stack, boolean forceMinimumMaximum) {
        return getCost(
            getEnchantments(stack),
            forceMinimumMaximum
        );
    }

    public static Set< Holder<Enchantment> > getEnchantments(ItemStack stack) {
        ItemEnchantments enchantmentsComponent; {
            DataComponentType<ItemEnchantments> enchantmentComponentType = EnchantmentHelper.getComponentType(stack);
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
        DataComponentType<ItemEnchantments> enchantmentComponentType = EnchantmentHelper.getComponentType(result);
        result.set(
            enchantmentComponentType,
            maximumEnchantmentComponentBuilder.toImmutable()
        );
        return result;
    }
}
