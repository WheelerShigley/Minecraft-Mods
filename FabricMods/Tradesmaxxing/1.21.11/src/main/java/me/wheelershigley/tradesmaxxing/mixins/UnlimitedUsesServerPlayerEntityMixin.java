package me.wheelershigley.tradesmaxxing.mixins;

import me.wheelershigley.tradesmaxxing.accessors.TradeOfferAccessor;
import me.wheelershigley.tradesmaxxing.registrations.GameRules;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerPlayerEntity.class)
public class UnlimitedUsesServerPlayerEntityMixin {
    @ModifyVariable(
        method = "sendTradeOffers(ILnet/minecraft/village/TradeOfferList;IIZZ)V",
        at = @At("HEAD"),
        argsOnly = true
    )
    public TradeOfferList sendTradeOffers(TradeOfferList offers) {
        if( !isEnabled() ) {
            return offers;
        }

        TradeOfferList modifiedOffers = new TradeOfferList();
        for(TradeOffer offer : offers) {
            TradeOffer copy = offer.copy();
            ( (TradeOfferAccessor)copy ).setMaxUses(Integer.MAX_VALUE);
            modifiedOffers.add(copy);
        }
        return modifiedOffers;
    }

    @Unique
    private boolean isEnabled() {
        ServerPlayerEntity player = (ServerPlayerEntity)(Object)this;
        if( !(player.getEntityWorld() instanceof ServerWorld world ) ) {
            return false;
        }
        return world.getGameRules().getValue(GameRules.UNLIMITED_USES);
    }
}
