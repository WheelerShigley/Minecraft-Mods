package www.wheelershigley.me.tradesmaxxing.mixins;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import www.wheelershigley.me.tradesmaxxing.registrations.GameRules;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserNameToIdResolver;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.gossip.GossipContainer;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.*;

@Mixin(Villager.class)
public abstract class SharedReputationMixin extends AbstractVillager {
    @Shadow @Final
    private GossipContainer gossips;

    public SharedReputationMixin(EntityType<? extends AbstractVillager> entityType, Level world) {
        super(entityType, world);
    }

    @Inject(
        method = "getPlayerReputation(Lnet/minecraft/world/entity/player/Player;)I",
        at = @At("RETURN"),
        cancellable = true
    )
    public void getReputation(
        Player player,
        CallbackInfoReturnable<Integer> cir
    ) {
        if( !isEnabled() ) {
            return;
        }

        int reputation = getReputation(
            this.gossips.getGossipEntries().values()
        );
        cir.setReturnValue(reputation);
    }

    @Unique
    private boolean isEnabled() {
        Level world = this.level();
        if(world == null) {
            return false;
        }
        if( !(world instanceof ServerLevel serverWorld) ) {
            return false;
        }

        return serverWorld.getGameRules().get(GameRules.SHARED_REPUTATION);
    }

    @Unique
    private int getReputation(Collection< Object2IntMap<GossipType> > maps) {
        // Filter map for player-entities *only*
        List< Object2IntMap<GossipType> > playersMaps = this.gossips.getGossipEntries()
            .entrySet().stream()
            .filter(
                (entry) -> {
                    MinecraftServer server = this.level().getServer();
                    if(server == null) {
                        return false;
                    }

                    UserNameToIdResolver nameToIdCache = server.services().nameToIdCache();
                    Optional<NameAndId> optional = nameToIdCache.get( entry.getKey() );
                    return optional.isPresent();
                }
            )
            .map(Map.Entry::getValue)
            .toList()
        ;

        return getReputation( maximizeIntMap(playersMaps) );
    }

    @Unique
    private int getReputation(Map<GossipType, Integer> reputations) {
        int accumulator = 0;
        for( Map.Entry<GossipType, Integer> entry : reputations.entrySet() ) {
            accumulator += entry.getKey().weight * entry.getValue();
        }
        return accumulator;
    }

    // Based on VillagerGossips.Reputation::clamp
    @Deprecated
    @Unique
    private Map<GossipType, Integer> normalizeReputation(
        Map<GossipType, Integer> reputations
    ) {
        Map<GossipType, Integer> normalizedReputation = new HashMap<>();

        for( Map.Entry<GossipType, Integer> entry : reputations.entrySet() ) {
            GossipType key = entry.getKey();
            int value = entry.getValue() + normalizedReputation.getOrDefault(key, 0);

            normalizedReputation.put(
                key,
                Math.min(key.max, value)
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
