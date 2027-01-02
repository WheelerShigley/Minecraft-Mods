package www.wheelershigley.me.tradesmaxxing.mixins;

import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(
    value = MerchantOffer.class,
    priority = 800
)
public class DemandSuppressorMixin {
    /**
     * @author Wheeler-Shigley
     * @reason Tradesmaxxing, remove Use-based price changes
     */
    @Overwrite
    public void increaseUses() {
        //this.uses = 0;
    }

    @Shadow private int demand;
    /**
     * @author Wheeler-Shigley
     * @reason Tradesmaxxing, remove Demand-based price changes
     */
    @Overwrite
    public void updateDemand() {
        this.demand = 0;
    }
}
