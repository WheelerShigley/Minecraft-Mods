package me.wheelershigley.tradesmaxxing.mixins;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import me.wheelershigley.tradesmaxxing.registrations.GameRules;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerConfigEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.NameToIdCache;
import net.minecraft.village.VillagerGossipType;
import net.minecraft.village.VillagerGossips;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.*;

@Mixin(VillagerEntity.class)
public abstract class SharedReputationMixin extends MerchantEntity {
    @Shadow @Final
    private VillagerGossips gossip;

    public SharedReputationMixin(EntityType<? extends MerchantEntity> entityType, World world) {
        super(entityType, world);
    }

    @Inject(
        method = "getReputation(Lnet/minecraft/entity/player/PlayerEntity;)I",
        at = @At("RETURN"),
        cancellable = true
    )
    public void getReputation(
        PlayerEntity player,
        CallbackInfoReturnable<Integer> cir
    ) {
        if( !isEnabled() ) {
            return;
        }

        int reputation = getReputation(
            this.gossip.getEntityReputationAssociatedGossips().values()
        );
        cir.setReturnValue(reputation);
    }

    @Unique
    private boolean isEnabled() {
        World world = this.getEntityWorld();
        if(world == null) {
            return false;
        }
        if( !(world instanceof ServerWorld serverWorld) ) {
            return false;
        }

        return serverWorld.getGameRules().getValue(GameRules.SHARED_REPUTATION);
    }

    @Unique
    private int getReputation(Collection< Object2IntMap<VillagerGossipType> > maps) {
        // Filter map for player-entities *only*
        List< Object2IntMap<VillagerGossipType> > playersMaps = this.gossip.getEntityReputationAssociatedGossips()
            .entrySet().stream()
            .filter(
                (entry) -> {
                    MinecraftServer server = this.getEntityWorld().getServer();
                    if(server == null) {
                        return false;
                    }

                    NameToIdCache nameToIdCache = server.getApiServices().nameToIdCache();
                    Optional<PlayerConfigEntry> optional = nameToIdCache.getByUuid( entry.getKey() );
                    return optional.isPresent();
                }
            )
            .map(Map.Entry::getValue)
            .toList()
        ;

        return getReputation( maximizeIntMap(playersMaps) );
    }

    @Unique
    private int getReputation(Map<VillagerGossipType, Integer> reputations) {
        int accumulator = 0;
        for( Map.Entry<VillagerGossipType, Integer> entry : reputations.entrySet() ) {
            accumulator += entry.getKey().multiplier * entry.getValue();
        }
        return accumulator;
    }

    // Based on VillagerGossips.Reputation::clamp
    @Deprecated
    @Unique
    private Map<VillagerGossipType, Integer> normalizeReputation(
        Map<VillagerGossipType, Integer> reputations
    ) {
        Map<VillagerGossipType, Integer> normalizedReputation = new HashMap<>();

        for( Map.Entry<VillagerGossipType, Integer> entry : reputations.entrySet() ) {
            VillagerGossipType key = entry.getKey();
            int value = entry.getValue() + normalizedReputation.getOrDefault(key, 0);

            normalizedReputation.put(
                key,
                Math.min(key.maxValue, value)
            );
        }

        return normalizedReputation;
    }

    @Deprecated
    @Unique
    private <T> Map<T, Integer> combineIntMaps( Collection< Object2IntMap<T> > set ) {
        Map<T, Integer> sum = new HashMap<>();
        for(Object2IntMap<T> map : set) {
            map.forEach(
                (key, value) -> {
                    sum.put(
                        key,
                        sum.getOrDefault(key, 0) + value
                    );
                }
            );
        }
        return sum;
    }

    @Unique
    private <T> Map<T, Integer> maximizeIntMap( Collection< Object2IntMap<T> > set ) {
        Map<T, Integer> maximums = new HashMap<>();
        for(Object2IntMap<T> map : set) {
            map.forEach(
                (key, value) -> {
                    int maximum = Math.max(
                        value,
                        maximums.getOrDefault(key, 0)
                    );
                    maximums.put(key, maximum);
                }
            );
        }
        return maximums;
    }
}
