package www.wheelershigley.me.tradesmaxxing.mixins;

import net.minecraft.server.level.ServerLevel;
import www.wheelershigley.me.tradesmaxxing.enchanting.EnchantmentCategories;
import www.wheelershigley.me.tradesmaxxing.enchanting.EnchantmentCategoryMaps;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import www.wheelershigley.me.tradesmaxxing.registrations.GameRules;

@Mixin(Villager.class)
public abstract class VillagerDisplayRenameMixin extends AbstractVillager {

    public VillagerDisplayRenameMixin(EntityType<? extends AbstractVillager> entityType, Level world) {
        super(entityType, world);
    }

    @Shadow
    public abstract VillagerData getVillagerData();

    @ModifyArg(
        method = "startTrading(Lnet/minecraft/world/entity/player/Player;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/npc/villager/Villager;openTradingScreen(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/network/chat/Component;I)V"
        ),
        index = 1
    )
    private Component changeName(Component name) {
        Component newName = getTradesmaxxName();
        if(newName == null) {
            return name;
        }
        return getTradesmaxxName();
    }

    @Unique
    private @Nullable Component getTradesmaxxName() {
        if( !(this.level() instanceof ServerLevel serverLevel) ) {
            return null;
        }
        boolean isEnabled = serverLevel.getGameRules().get(GameRules.LIBRARIAN_CATEGORIZATION);
        if(!isEnabled) {
            return null;
        }

        Holder<VillagerProfession> profession = getVillagerData().profession();
        boolean isLibrarian = profession.is(VillagerProfession.LIBRARIAN);
        if(!isLibrarian) {
            return null;
        }

        final EnchantmentCategories category = EnchantmentCategoryMaps.getCategory( this.getUUID() );
        if(category == null) {
            return null;
        }
        return profession.value().name().copy()
            .append( Component.literal(", ") )
            .append( category.getSprite() )
        ;
    }
}
