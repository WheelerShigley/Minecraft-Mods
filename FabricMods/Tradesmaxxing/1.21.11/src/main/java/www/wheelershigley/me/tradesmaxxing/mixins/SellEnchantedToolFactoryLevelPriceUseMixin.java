package www.wheelershigley.me.tradesmaxxing.mixins;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import www.wheelershigley.me.tradesmaxxing.enchanting.EnchantmentsHelper;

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
        ItemStack modifiedResult = EnchantmentsHelper.getEnchantedItemWithMaximumLevels(
            originalResult.getResult()
        );

        /*
         * Enchanted-tool's/armor's costs do not include the price of enchantments
         * EnchantmentsHelper.getMinimumMaximumCost(modifiedResult);
         *
         * VillagerTrades.EnchantedItemForEmeralds::getOffer
         * shows the minimum as (this.baseEmeraldCost + 5 + 0)
         */
        ItemCost modifiedTradedItem = new ItemCost(
            Items.EMERALD,
            this.baseEmeraldCost + 5
        );

        MerchantOffer modifiedOffer = new MerchantOffer(
            modifiedTradedItem,
            modifiedResult,
            this.maxUses,
            this.villagerXp,
            this.priceMultiplier
        );
        cir.setReturnValue(modifiedOffer);
    }
}
