package www.wheelershigley.me.tradesmaxxing.mixins;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
    value = VillagerTrades.ItemsAndEmeraldsToItems.class,
    priority = 800
)
public class ProcessItemFactoryUseMixin {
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
        if(originalResult == null) {
            return;
        }

        MerchantOffer modifiedResult = new MerchantOffer(
            originalResult.getItemCostA(),
            originalResult.getItemCostB(),
            originalResult.getResult(),
            0,
            this.maxUses,
            this.villagerXp,
            this.priceMultiplier
        );
        cir.setReturnValue(modifiedResult);
    }
}
