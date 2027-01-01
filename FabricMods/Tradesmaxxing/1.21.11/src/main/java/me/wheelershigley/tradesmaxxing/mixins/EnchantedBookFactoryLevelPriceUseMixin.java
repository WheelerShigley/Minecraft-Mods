package me.wheelershigley.tradesmaxxing.mixins;

import me.wheelershigley.tradesmaxxing.enchanting.EnchantmentCategories;
import me.wheelershigley.tradesmaxxing.enchanting.EnchantmentCategoryMaps;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.EnchantmentTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOffers;
import net.minecraft.village.TradedItem;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Mixin(
    value = TradeOffers.EnchantBookFactory.class,
    priority = 800
)
public class EnchantedBookFactoryLevelPriceUseMixin {
    @Unique private final int MAX_USES = 12;
    @Shadow @Final private int experience;

    @Inject(
        method = "create",
        at = @At("RETURN"),
        cancellable = true
    )
    public void create(
        ServerWorld world,
        Entity entity,
        Random random,
        CallbackInfoReturnable<TradeOffer> cir
    ) {
        TradeOffer originalResult = cir.getReturnValue();
        Set< RegistryEntry<Enchantment> > validEnchantments = getEnchantments(world, entity, random, originalResult);

        int minimum_cost = 0;
        ItemStack maximumLevelEnchantedBook = new ItemStack(Items.ENCHANTED_BOOK); {
            ItemEnchantmentsComponent.Builder maximumEnchantmentComponentBuilder = new ItemEnchantmentsComponent.Builder(ItemEnchantmentsComponent.DEFAULT);

            int level = 0;
            for(RegistryEntry<Enchantment> enchantmentEntry : validEnchantments) {
                level = enchantmentEntry.value().getMaxLevel();
                maximumEnchantmentComponentBuilder.add(enchantmentEntry, level);

                //Minimum Cost of Enchantment, by Level
                int cost = 3*level+2;
                if( enchantmentEntry.isIn(EnchantmentTags.DOUBLE_TRADE_PRICE) ) {
                    cost *= 2;
                }
                minimum_cost += cost;
            }

            maximumLevelEnchantedBook.set(
                DataComponentTypes.STORED_ENCHANTMENTS,
                maximumEnchantmentComponentBuilder.build()
            );
        }

        TradeOffer modifiedResult = new TradeOffer(
            new TradedItem(Items.EMERALD, minimum_cost),
            Optional.of( new TradedItem(Items.BOOK) ),
            maximumLevelEnchantedBook,
            MAX_USES,
            this.experience,
            0.2F
        );
        cir.setReturnValue(modifiedResult);
    }

    private static Set< RegistryEntry<Enchantment> > getEnchantments(
        World world,
        Entity entity,
        Random random,
        TradeOffer defaultOffer
    ) {
        Set< RegistryEntry<Enchantment> > result = new HashSet<>();

        RegistryKey<Enchantment> randomEnchantment; {
            if(entity instanceof MerchantEntity merchantEntity) {
                randomEnchantment = EnchantmentCategoryMaps.getRandomOfLeast(merchantEntity, random);
            } else {
                EnchantmentCategories category = EnchantmentCategoryMaps.getCategory( entity.getUuid() );
                if(category == null) {
                    return result;
                }
                randomEnchantment = EnchantmentCategoryMaps.getRandom(category, random);
            }
        }
        Registry<Enchantment> enchantmentRegistry = world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
        RegistryEntry<Enchantment> entry = enchantmentRegistry.getEntry( randomEnchantment.getValue() ).orElse(null);
        if(entry != null) {
            result.add(entry);
            return result;
        }

        // shouldn't happen, but this will handle it if it does
        ItemStack randomLevelEnchantedBook = defaultOffer.getSellItem();
        ItemEnchantmentsComponent randomEnchantmentComponent = randomLevelEnchantedBook.get(DataComponentTypes.STORED_ENCHANTMENTS);
        if( randomEnchantmentComponent != null && !randomEnchantmentComponent.isEmpty() ) {
            result.addAll( randomEnchantmentComponent.getEnchantments() );
            return result;
        }

        // empty-set handling
        final Identifier FALLBACK_IDENTIFIER = Enchantments.UNBREAKING.getValue();
        entry = enchantmentRegistry.getEntry( Enchantments.UNBREAKING.getValue() ).orElse(null);
        if(entry == null) {
            throw new IllegalStateException("Could not find enchantment \"" + FALLBACK_IDENTIFIER.toString() + "\".");
        }

        result.add(entry);
        return result;
    }
}
