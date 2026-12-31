package me.wheelershigley.tradesmaxxing.mixins;

import me.wheelershigley.tradesmaxxing.accessors.TradeOfferAccessor;
import net.minecraft.village.TradeOffer;
import org.spongepowered.asm.mixin.*;

@Mixin(TradeOffer.class)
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
