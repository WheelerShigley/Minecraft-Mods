package www.wheelershigley.me.tradesmaxxing.mixins;

import www.wheelershigley.me.tradesmaxxing.accessors.TradeOfferAccessor;
import www.wheelershigley.me.tradesmaxxing.registrations.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerPlayer.class)
public class UnlimitedUsesServerPlayerEntityMixin {
    @ModifyVariable(
        method = "sendMerchantOffers(ILnet/minecraft/world/item/trading/MerchantOffers;IIZZ)V",
        at = @At("HEAD"),
        argsOnly = true
    )
    public MerchantOffers sendTradeOffers(MerchantOffers offers) {
        if( !isEnabled() ) {
            return offers;
        }

        MerchantOffers modifiedOffers = new MerchantOffers();
        for(MerchantOffer offer : offers) {
            offer.resetUses();

            MerchantOffer copy = offer.copy();
            ( (TradeOfferAccessor)copy ).setMaxUses(Integer.MAX_VALUE);
            modifiedOffers.add(copy);
        }
        return modifiedOffers;
    }

    @Unique
    private boolean isEnabled() {
        ServerPlayer player = (ServerPlayer)(Object)this;
        if( !(player.level() instanceof ServerLevel world ) ) {
            return false;
        }
        return world.getGameRules().get(GameRules.UNLIMITED_USES);
    }
}
