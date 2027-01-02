package www.wheelershigley.me.tradesmaxxing.mixins;

import www.wheelershigley.me.tradesmaxxing.enchanting.EnchantmentCategories;
import www.wheelershigley.me.tradesmaxxing.enchanting.EnchantmentCategoryMaps;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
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
    value = VillagerTrades.EnchantBookForEmeralds.class,
    priority = 800
)
public class EnchantedBookFactoryLevelPriceUseMixin {
    @Unique private final int MAX_USES = 12;
    @Shadow @Final private int villagerXp;

    @Inject(
        method = "getOffer",
        at = @At("RETURN"),
        cancellable = true
    )
    public void create(
        ServerLevel world,
        Entity entity,
        RandomSource random,
        CallbackInfoReturnable<MerchantOffer> cir
    ) {
        MerchantOffer originalResult = cir.getReturnValue();
        Set< Holder<Enchantment> > validEnchantments = getEnchantments(world, entity, random, originalResult);

        int minimum_cost = 0;
        ItemStack maximumLevelEnchantedBook = new ItemStack(Items.ENCHANTED_BOOK); {
            ItemEnchantments.Mutable maximumEnchantmentComponentBuilder = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);

            int level = 0;
            for(Holder<Enchantment> enchantmentEntry : validEnchantments) {
                level = enchantmentEntry.value().getMaxLevel();
                maximumEnchantmentComponentBuilder.upgrade(enchantmentEntry, level);

                //Minimum Cost of Enchantment, by Level
                int cost = 3*level+2;
                if( enchantmentEntry.is(EnchantmentTags.DOUBLE_TRADE_PRICE) ) {
                    cost *= 2;
                }
                minimum_cost += cost;
            }

            maximumLevelEnchantedBook.set(
                DataComponents.STORED_ENCHANTMENTS,
                maximumEnchantmentComponentBuilder.toImmutable()
            );
        }

        MerchantOffer modifiedResult = new MerchantOffer(
            new ItemCost(Items.EMERALD, minimum_cost),
            Optional.of( new ItemCost(Items.BOOK) ),
            maximumLevelEnchantedBook,
            MAX_USES,
            this.villagerXp,
            0.2F
        );
        cir.setReturnValue(modifiedResult);
    }

    private static Set< Holder<Enchantment> > getEnchantments(
        Level world,
        Entity entity,
        RandomSource random,
        MerchantOffer defaultOffer
    ) {
        Set< Holder<Enchantment> > result = new HashSet<>();

        ResourceKey<Enchantment> randomEnchantment; {
            if(entity instanceof AbstractVillager merchantEntity) {
                randomEnchantment = EnchantmentCategoryMaps.getRandomOfLeast(merchantEntity, random);
            } else {
                EnchantmentCategories category = EnchantmentCategoryMaps.getCategory( entity.getUUID() );
                if(category == null) {
                    return result;
                }
                randomEnchantment = EnchantmentCategoryMaps.getRandom(category, random);
            }
        }
        Registry<Enchantment> enchantmentRegistry = world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        Holder<Enchantment> entry = enchantmentRegistry.get( randomEnchantment.identifier() ).orElse(null);
        if(entry != null) {
            result.add(entry);
            return result;
        }

        // shouldn't happen, but this will handle it if it does
        ItemStack randomLevelEnchantedBook = defaultOffer.getResult();
        ItemEnchantments randomEnchantmentComponent = randomLevelEnchantedBook.get(DataComponents.STORED_ENCHANTMENTS);
        if( randomEnchantmentComponent != null && !randomEnchantmentComponent.isEmpty() ) {
            result.addAll( randomEnchantmentComponent.keySet() );
            return result;
        }

        // empty-set handling
        final Identifier FALLBACK_IDENTIFIER = Enchantments.UNBREAKING.identifier();
        entry = enchantmentRegistry.get( Enchantments.UNBREAKING.identifier() ).orElse(null);
        if(entry == null) {
            throw new IllegalStateException("Could not find enchantment \"" + FALLBACK_IDENTIFIER.toString() + "\".");
        }

        result.add(entry);
        return result;
    }
}
