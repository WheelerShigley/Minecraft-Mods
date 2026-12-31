package me.wheelershigley.tradesmaxxing.enchanting;

import me.wheelershigley.tradesmaxxing.Tradesmaxxing;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.util.math.random.Random;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.ItemTags;

import java.util.*;
import java.util.function.Predicate;

public class EnchantmentCategoryMaps {
    private static final Map<EnchantmentCategory, EnchantmentsSet> MAP;
    private static final Map< EnchantmentCategory, Predicate<Item> > CATEGORY_PREDICATES;

    public static void initialize(DynamicRegistryManager.Immutable registryManager) {
        if( !MAP.isEmpty() ) {
            return;
        }
        Map<EnchantmentCategory, EnchantmentsSet> localMap = new HashMap<>();

        /*
         * Enchantment-Entry -> Items -> Categories
         * Categories -> Enchantment-Key
         */
        Registry<Enchantment> enchantments = registryManager.getOrThrow(RegistryKeys.ENCHANTMENT);
        for( RegistryEntry<Enchantment> entry : enchantments.getIndexedEntries() ) {
            RegistryKey<Enchantment> key = entry.getKey().orElseThrow();

            Enchantment enchantment = entry.value();
            RegistryEntryList<Item> supportedItems = enchantment.definition().supportedItems();

            Set<EnchantmentCategory> categories = categorize(supportedItems);
            for(EnchantmentCategory category : categories) {
                EnchantmentsSet set = localMap.getOrDefault( category, new EnchantmentsSet() );
                set.add(key);
                localMap.put(category, set);
            }
        }

        EnchantmentsSet ANY = EnchantmentsSet.overlap( localMap.values() );
        for(Map.Entry<EnchantmentCategory, EnchantmentsSet> entry : localMap.entrySet() ) {
            EnchantmentsSet set = entry.getValue();
            set.removeAll(ANY);
            if( !set.isEmpty() ) {
                MAP.put(entry.getKey(), set);
            }
        }
        if( !ANY.isEmpty() ) {
            MAP.put(EnchantmentCategory.Any, ANY);
        }

        // edge-case that should never functionally happen
        if( !MAP.isEmpty() ) {
            return;
        }
        Tradesmaxxing.LOGGER.warn("Enchants-Map initialized empty: something must be wrong.");

        ANY.add(Enchantments.UNBREAKING);
        ANY.add(Enchantments.MENDING);
        ANY.add(Enchantments.VANISHING_CURSE);
        MAP.put(EnchantmentCategory.Any, ANY);
    }

    public static RegistryKey<Enchantment> getRandom(
        EnchantmentCategory category,
        Random randomSource
    ) {
        return MAP.get(category).getRandomEnchantment(randomSource);
    }

    private static Set<EnchantmentCategory> categorize(RegistryEntryList<Item> list) {
        Set<EnchantmentCategory> categories = EnumSet.noneOf(EnchantmentCategory.class);

        for(RegistryEntry<Item> entry : list) {
            CATEGORY_PREDICATES.forEach(
                (category, predicate) -> {
                    if(  predicate.test( entry.value() )  ) {
                        categories.add(category);
                    }
                }
            );
        }

        if( categories.isEmpty() ) {
            categories.add(EnchantmentCategory.Any);
        }
        return categories;
    }

    static {
        MAP = new HashMap<>();

        CATEGORY_PREDICATES = new HashMap<>();
        CATEGORY_PREDICATES.put(
            EnchantmentCategory.Axe,
            (item) -> {
                return item instanceof AxeItem;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategory.Boots,
            (item) -> {
                EquippableComponent equippable = new ItemStack(item).get(DataComponentTypes.EQUIPPABLE);
                return equippable != null && equippable.slot() == EquipmentSlot.FEET;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategory.Bow,
            (item) -> {
                return item instanceof BowItem;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategory.Chestplate,
            (item) -> {
                EquippableComponent equippable = new ItemStack(item).get(DataComponentTypes.EQUIPPABLE);
                return equippable != null && equippable.slot() == EquipmentSlot.CHEST;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategory.Crossbow,
            (item) -> {
                return item instanceof CrossbowItem;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategory.Helmet,
            (item) -> {
                EquippableComponent equippable = new ItemStack(item).get(DataComponentTypes.EQUIPPABLE);
                return equippable != null && equippable.slot() == EquipmentSlot.HEAD;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategory.Hoe,
            (item) -> {
                return item instanceof HoeItem;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategory.Leggings,
            (item) -> {
                EquippableComponent equippable = new ItemStack(item).get(DataComponentTypes.EQUIPPABLE);
                return equippable != null && equippable.slot() == EquipmentSlot.LEGS;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategory.Mace,
            (item) -> {
                return item instanceof MaceItem;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategory.Pickaxe,
            (item) -> {
                return Registries.ITEM.getEntry(item).isIn(ItemTags.PICKAXES);
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategory.Rod,
            (item) -> {
                return item instanceof FishingRodItem;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategory.Shovel,
            (item) -> {
                return item instanceof ShovelItem;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategory.Spear,
            (item) -> {
                return Registries.ITEM.getEntry(item).isIn(ItemTags.SPEARS);
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategory.Sword,
            (item) -> {
                return Registries.ITEM.getEntry(item).isIn(ItemTags.SWORDS);
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategory.Trident,
            (item) -> {
                return item instanceof TridentItem;
            }
        );
    }
}
