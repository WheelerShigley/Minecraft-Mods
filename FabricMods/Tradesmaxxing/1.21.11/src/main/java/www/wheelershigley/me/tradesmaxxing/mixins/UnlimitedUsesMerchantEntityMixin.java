package www.wheelershigley.me.tradesmaxxing.mixins;

import www.wheelershigley.me.tradesmaxxing.registrations.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractVillager.class)
public class UnlimitedUsesMerchantEntityMixin {
    @Redirect(
        method = "notifyTrade(Lnet/minecraft/world/item/trading/MerchantOffer;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/trading/MerchantOffer;increaseUses()V"
        )
    )
    public void use(MerchantOffer offer) {
        AbstractVillager merchant = (AbstractVillager)(Object)this;
        if( !(merchant.level() instanceof ServerLevel world) ) {
            offer.increaseUses();
            return;
        }

        boolean isUnlimited = world.getGameRules().get(GameRules.UNLIMITED_USES);
        if(!isUnlimited) {
            offer.increaseUses();
        }
    }
}
