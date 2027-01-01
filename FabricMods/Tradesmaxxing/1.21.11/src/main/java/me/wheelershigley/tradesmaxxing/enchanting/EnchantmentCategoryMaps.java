package me.wheelershigley.tradesmaxxing.enchanting;

import me.wheelershigley.tradesmaxxing.Tradesmaxxing;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.registry.tag.EnchantmentTags;
import net.minecraft.util.math.random.Random;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.village.TradeOffer;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;

public class EnchantmentCategoryMaps {
    private static final Map<EnchantmentCategories, EnchantmentsSet> MAP;
    private static final Map<EnchantmentCategories, Predicate<Item> > CATEGORY_PREDICATES;
    private static final RegistryKey<Enchantment> DEFAULT_KEY;

    private static final Map< EnchantmentCategories, List<EnchantmentCategories> > SUB_CATEGORIES;

    public static void initialize(DynamicRegistryManager.Immutable registryManager) {
        if( !MAP.isEmpty() ) {
            return;
        }
        Map<EnchantmentCategories, EnchantmentsSet> localMap = new HashMap<>();

        /*
         * Enchantment-Entry -> Items -> Categories
         * Categories -> Enchantment-Key
         */
        Registry<Enchantment> enchantments = registryManager.getOrThrow(RegistryKeys.ENCHANTMENT);
        for( RegistryEntry<Enchantment> entry : enchantments.getIndexedEntries() ) {
            if( !entry.isIn(EnchantmentTags.TRADEABLE) ) {
                continue;
            }

            RegistryKey<Enchantment> key = entry.getKey().orElseThrow();
            Enchantment enchantment = entry.value();
            RegistryEntryList<Item> supportedItems = enchantment.definition().supportedItems();

            Set<EnchantmentCategories> categories = categorize(supportedItems);
            for(EnchantmentCategories category : categories) {
                EnchantmentsSet set = localMap.getOrDefault( category, new EnchantmentsSet() );
                set.add(key);
                localMap.put(category, set);
            }
        }

        // Special-case(s) initialization
        for( Map.Entry< EnchantmentCategories, List<EnchantmentCategories> > subCategory : SUB_CATEGORIES.entrySet() ) {
            List<EnchantmentsSet> sets = new ArrayList<>();
            for( EnchantmentCategories category : subCategory.getValue() ) {
                sets.add(
                    localMap.getOrDefault( category, new EnchantmentsSet() )
                );
            }

            localMap.put(
                subCategory.getKey(),
                EnchantmentsSet.overlap(sets)
            );
        }

        // Special-case: full-coverage
        EnchantmentsSet ANY = EnchantmentsSet.overlap( localMap.values() );
        for(Map.Entry<EnchantmentCategories, EnchantmentsSet> entry : localMap.entrySet() ) {
            EnchantmentsSet set = entry.getValue();
            set.removeAll(ANY);
            if( !set.isEmpty() ) {
                MAP.put(entry.getKey(), set);
            }
        }
        if( !ANY.isEmpty() ) {
            MAP.put(EnchantmentCategories.Any, ANY);
        }

        // Special-case(s) decluttering
        for( Map.Entry< EnchantmentCategories, List<EnchantmentCategories> > subCategory : SUB_CATEGORIES.entrySet() ) {
            EnchantmentsSet overlap = MAP.get( subCategory.getKey() );

            for( EnchantmentCategories category : subCategory.getValue() ) {
                EnchantmentsSet subset = MAP.getOrDefault(category, new EnchantmentsSet() );
                subset.removeAll(overlap);
                if( subset.isEmpty() ) {
                    MAP.remove(category);
                } else {
                    MAP.replace(category, subset);
                }
            }
        }


        // edge-case that should never functionally happen
        if( !MAP.isEmpty() ) {
            return;
        }
        Tradesmaxxing.LOGGER.warn("Enchants-Map initialized empty: something must be wrong.");

        // Default Map
        ANY.add(Enchantments.UNBREAKING);
        ANY.add(Enchantments.MENDING);
        ANY.add(Enchantments.VANISHING_CURSE);
        MAP.put(EnchantmentCategories.Any, ANY);
    }

    public static @Nullable EnchantmentCategories getCategory(UUID seed) {
        Set<EnchantmentCategories> categories = MAP.keySet();
        if( categories.isEmpty() ) {
            return null;
        }

        Random random = Random.create(
            seed.getMostSignificantBits() ^ seed.getLeastSignificantBits()
        );
        Optional<EnchantmentCategories> selection = categories.stream().skip(
            random.nextInt( categories.size() )
        ).findFirst();
        return selection.orElse(null);
    }

    public static RegistryKey<Enchantment> getRandom(
        EnchantmentCategories category,
        Random randomSource
    ) {
        return MAP.get(category).getRandomEnchantment(randomSource);
    }
    public static RegistryKey<Enchantment> getRandomOfLeast(
        MerchantEntity entity,
        Random randomSource
    ) {
        EnchantmentCategories category = EnchantmentCategoryMaps.getCategory( entity.getUuid() );
        if(category == null) {
            return DEFAULT_KEY;
        }
        EnchantmentsSet validEnchantments = EnchantmentCategoryMaps.MAP.get(category);

        Map< RegistryKey<Enchantment>, Integer > counts = new HashMap<>();
        for(TradeOffer offer : entity.getOffers() ) {
            ItemStack sellItem = offer.getSellItem();
            if( !sellItem.getItem().equals(Items.ENCHANTED_BOOK) ) {
                continue;
            }

            ItemEnchantmentsComponent enchantmentsComponent = sellItem.get(DataComponentTypes.STORED_ENCHANTMENTS);
            if(enchantmentsComponent == null) {
                continue;
            }

            for(RegistryEntry<Enchantment> enchantment : enchantmentsComponent.getEnchantments() ) {
                Optional< RegistryKey<Enchantment> > optionalKey = enchantment.getKey();
                if( optionalKey.isEmpty() ) {
                    continue;
                }

                RegistryKey<Enchantment> key = optionalKey.get();
                if( !validEnchantments.contains(key) ) {
                    continue;
                }

                counts.put(
                    key,
                    counts.getOrDefault(key, 0) + 1
                );
            }
        }

        // Put in zeros so zeros count towards the minimum
        for( RegistryKey<Enchantment> validEnchantment : EnchantmentCategoryMaps.MAP.get(category).getEnchantments() ) {
            if( !counts.containsKey(validEnchantment) ) {
                counts.put(validEnchantment, 0);
            }
        }

        // Get only entries with the minimum occurrences
        if( !counts.isEmpty() ) {
            int min = Collections.min( counts.values() );
            counts.entrySet().removeIf(
                (e) -> {
                    return e.getValue() != min;
                }
            );
        }

        // Should not happen, but handled here
        if( counts.isEmpty() ) {
            return DEFAULT_KEY;
        }

        List< RegistryKey<Enchantment> > keys = new ArrayList<>( counts.keySet() );
        RegistryKey<Enchantment> randomKey = keys.get(  randomSource.nextInt( keys.size() )  );
        if(randomKey == null) {
            return DEFAULT_KEY;
        }
        return randomKey;
    }

    private static Set<EnchantmentCategories> categorize(RegistryEntryList<Item> list) {
        Set<EnchantmentCategories> categories = EnumSet.noneOf(EnchantmentCategories.class);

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
            categories.add(EnchantmentCategories.Any);
        }
        return categories;
    }

    static {
        MAP = new HashMap<>();

        CATEGORY_PREDICATES = new HashMap<>();
        CATEGORY_PREDICATES.put(
            EnchantmentCategories.Axe,
            (item) -> {
                return item instanceof AxeItem;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategories.Boots,
            (item) -> {
                EquippableComponent equippable = new ItemStack(item).get(DataComponentTypes.EQUIPPABLE);
                return equippable != null && equippable.slot() == EquipmentSlot.FEET;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategories.Bow,
            (item) -> {
                return item instanceof BowItem;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategories.Chestplate,
            (item) -> {
                EquippableComponent equippable = new ItemStack(item).get(DataComponentTypes.EQUIPPABLE);
                return equippable != null && equippable.slot() == EquipmentSlot.CHEST;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategories.Crossbow,
            (item) -> {
                return item instanceof CrossbowItem;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategories.Helmet,
            (item) -> {
                EquippableComponent equippable = new ItemStack(item).get(DataComponentTypes.EQUIPPABLE);
                return equippable != null && equippable.slot() == EquipmentSlot.HEAD;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategories.Hoe,
            (item) -> {
                return item instanceof HoeItem;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategories.Leggings,
            (item) -> {
                EquippableComponent equippable = new ItemStack(item).get(DataComponentTypes.EQUIPPABLE);
                return equippable != null && equippable.slot() == EquipmentSlot.LEGS;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategories.Mace,
            (item) -> {
                return item instanceof MaceItem;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategories.Pickaxe,
            (item) -> {
                return Registries.ITEM.getEntry(item).isIn(ItemTags.PICKAXES);
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategories.Rod,
            (item) -> {
                return item instanceof FishingRodItem;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategories.Shovel,
            (item) -> {
                return item instanceof ShovelItem;
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategories.Spear,
            (item) -> {
                return Registries.ITEM.getEntry(item).isIn(ItemTags.SPEARS);
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategories.Sword,
            (item) -> {
                return Registries.ITEM.getEntry(item).isIn(ItemTags.SWORDS);
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategories.Trident,
            (item) -> {
                return item instanceof TridentItem;
            }
        );

        DEFAULT_KEY = Enchantments.UNBREAKING;

        SUB_CATEGORIES = new HashMap<>();
        SUB_CATEGORIES.put(
            EnchantmentCategories.Armor,
            List.of(
                EnchantmentCategories.Helmet,
                EnchantmentCategories.Chestplate,
                EnchantmentCategories.Leggings,
                EnchantmentCategories.Boots
            )
        );
    }
}
