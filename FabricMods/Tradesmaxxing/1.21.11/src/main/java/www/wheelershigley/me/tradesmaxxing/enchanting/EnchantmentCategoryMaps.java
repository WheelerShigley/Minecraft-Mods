package www.wheelershigley.me.tradesmaxxing.enchanting;

import www.wheelershigley.me.tradesmaxxing.Tradesmaxxing;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.trading.MerchantOffer;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;

public class EnchantmentCategoryMaps {
    private static final Map<EnchantmentCategories, EnchantmentsSet> MAP;
    private static final Map<EnchantmentCategories, Predicate<Item> > CATEGORY_PREDICATES;
    private static final ResourceKey<Enchantment> DEFAULT_KEY;

    private static final Map< EnchantmentCategories, List<EnchantmentCategories> > SUB_CATEGORIES;

    public static void initialize(RegistryAccess.Frozen registryManager) {
        if( !MAP.isEmpty() ) {
            return;
        }
        Map<EnchantmentCategories, EnchantmentsSet> localMap = new HashMap<>();

        /*
         * Enchantment-Entry -> Items -> Categories
         * Categories -> Enchantment-Key
         */
        Registry<Enchantment> enchantments = registryManager.lookupOrThrow(Registries.ENCHANTMENT);
        for( Holder<Enchantment> entry : enchantments.asHolderIdMap() ) {
            if( !entry.is(EnchantmentTags.TRADEABLE) ) {
                continue;
            }

            ResourceKey<Enchantment> key = entry.unwrapKey().orElseThrow();
            Enchantment enchantment = entry.value();
            HolderSet<Item> supportedItems = enchantment.definition().supportedItems();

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
        List<EnchantmentCategories> categories = new ArrayList<>( MAP.keySet() );
        if( categories.isEmpty() ) {
            return null;
        }
        categories.sort( Comparator.naturalOrder() );

        RandomSource random = RandomSource.create(
            seed.getMostSignificantBits() ^ seed.getLeastSignificantBits()
        );
        Optional<EnchantmentCategories> selection = categories.stream().skip(
            random.nextInt( categories.size() )
        ).findFirst();
        return selection.orElse(null);
    }

    public static ResourceKey<Enchantment> getRandom(
        EnchantmentCategories category,
        RandomSource randomSource
    ) {
        return MAP.get(category).getRandomEnchantment(randomSource);
    }
    public static ResourceKey<Enchantment> getRandomOfLeast(
        AbstractVillager entity,
        RandomSource randomSource
    ) {
        EnchantmentCategories category = EnchantmentCategoryMaps.getCategory( entity.getUUID() );
        if(category == null) {
            return DEFAULT_KEY;
        }
        EnchantmentsSet validEnchantments = EnchantmentCategoryMaps.MAP.get(category);

        Map< ResourceKey<Enchantment>, Integer > counts = new HashMap<>();
        for(MerchantOffer offer : entity.getOffers() ) {
            ItemStack sellItem = offer.getResult();
            if( !sellItem.getItem().equals(Items.ENCHANTED_BOOK) ) {
                continue;
            }

            ItemEnchantments enchantmentsComponent = sellItem.get(DataComponents.STORED_ENCHANTMENTS);
            if(enchantmentsComponent == null) {
                continue;
            }

            for(Holder<Enchantment> enchantment : enchantmentsComponent.keySet() ) {
                Optional< ResourceKey<Enchantment> > optionalKey = enchantment.unwrapKey();
                if( optionalKey.isEmpty() ) {
                    continue;
                }

                ResourceKey<Enchantment> key = optionalKey.get();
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
        for( ResourceKey<Enchantment> validEnchantment : EnchantmentCategoryMaps.MAP.get(category).getEnchantments() ) {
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

        List< ResourceKey<Enchantment> > keys = new ArrayList<>( counts.keySet() );
        ResourceKey<Enchantment> randomKey = keys.get(  randomSource.nextInt( keys.size() )  );
        if(randomKey == null) {
            return DEFAULT_KEY;
        }
        return randomKey;
    }

    private static Set<EnchantmentCategories> categorize(HolderSet<Item> list) {
        Set<EnchantmentCategories> categories = EnumSet.noneOf(EnchantmentCategories.class);

        for(Holder<Item> entry : list) {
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
                Equippable equippable = new ItemStack(item).get(DataComponents.EQUIPPABLE);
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
                Equippable equippable = new ItemStack(item).get(DataComponents.EQUIPPABLE);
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
                Equippable equippable = new ItemStack(item).get(DataComponents.EQUIPPABLE);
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
                Equippable equippable = new ItemStack(item).get(DataComponents.EQUIPPABLE);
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
                return BuiltInRegistries.ITEM.wrapAsHolder(item).is(ItemTags.PICKAXES);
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
                return BuiltInRegistries.ITEM.wrapAsHolder(item).is(ItemTags.SPEARS);
            }
        );
        CATEGORY_PREDICATES.put(
            EnchantmentCategories.Sword,
            (item) -> {
                return BuiltInRegistries.ITEM.wrapAsHolder(item).is(ItemTags.SWORDS);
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
