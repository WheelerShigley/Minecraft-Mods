package www.wheelershigley.me.tradesmaxxing.mixins;

import www.wheelershigley.me.tradesmaxxing.accessors.TradeOfferAccessor;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.*;

@Mixin(MerchantOffer.class)
public abstract class TradeOfferAccessorMixin implements TradeOfferAccessor {

    @Final
    @Shadow
    @Mutable
    private int maxUses;

    @Override
    public void setMaxUses(int maxUses) {
        this.maxUses = maxUses;
    }
}
