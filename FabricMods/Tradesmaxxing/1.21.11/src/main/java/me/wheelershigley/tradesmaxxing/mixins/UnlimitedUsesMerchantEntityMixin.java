package me.wheelershigley.tradesmaxxing.mixins;

import me.wheelershigley.tradesmaxxing.registrations.GameRules;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.village.TradeOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MerchantEntity.class)
public class UnlimitedUsesMerchantEntityMixin {
    @Redirect(
        method = "trade(Lnet/minecraft/village/TradeOffer;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/village/TradeOffer;use()V"
        )
    )
    public void use(TradeOffer offer) {
        MerchantEntity merchant = (MerchantEntity)(Object)this;
        if( !(merchant.getEntityWorld() instanceof ServerWorld world) ) {
            offer.use();
            return;
        }

        boolean isUnlimited = world.getGameRules().getValue(GameRules.UNLIMITED_USES);
        if(!isUnlimited) {
            offer.use();
        }
    }
}
