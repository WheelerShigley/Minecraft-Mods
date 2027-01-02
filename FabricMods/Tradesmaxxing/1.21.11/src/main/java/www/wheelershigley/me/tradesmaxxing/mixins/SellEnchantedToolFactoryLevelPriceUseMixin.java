package www.wheelershigley.me.tradesmaxxing.mixins;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
    value = VillagerTrades.EnchantedItemForEmeralds.class,
    priority = 800
)
public class SellEnchantedToolFactoryLevelPriceUseMixin {
    @Shadow @Final private int baseEmeraldCost;
    @Shadow @Final private int maxUses;
    @Shadow @Final private int villagerXp;
    @Shadow @Final private float priceMultiplier;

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

        ItemCost modifiedTradedItem = new ItemCost(Items.EMERALD, this.baseEmeraldCost);
        MerchantOffer modifiedResult = new MerchantOffer(
            modifiedTradedItem,
            getEnchantedItemWithMaximumLevels( originalResult.getResult() ),
            this.maxUses,
            this.villagerXp,
            this.priceMultiplier
        );
        cir.setReturnValue(modifiedResult);
    }

    @Unique
    private ItemStack getEnchantedItemWithMaximumLevels(ItemStack enchantedItem) {
        //Get Maximum Levels Component
        ItemEnchantments.Mutable maximumEnchantmentComponentBuilder = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        ItemEnchantments randomEnchantmentComponent = enchantedItem.get(DataComponents.ENCHANTMENTS);
        if(
            randomEnchantmentComponent == null
            || randomEnchantmentComponent.isEmpty()
        ) {
            return enchantedItem;
        }
        for( Holder<Enchantment> enchantmentEntry : randomEnchantmentComponent.keySet() ) {
            maximumEnchantmentComponentBuilder.upgrade(
                enchantmentEntry,
                enchantmentEntry.value().getMaxLevel()
            );
        }

        //Set Component and return
        ItemStack result = enchantedItem.copy();
        result.set(
            DataComponents.ENCHANTMENTS,
            maximumEnchantmentComponentBuilder.toImmutable()
        );
        return result;
    }
}
