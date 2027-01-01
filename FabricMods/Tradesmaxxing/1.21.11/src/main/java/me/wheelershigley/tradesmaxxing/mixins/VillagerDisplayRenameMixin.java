package me.wheelershigley.tradesmaxxing.mixins;

import me.wheelershigley.tradesmaxxing.enchanting.EnchantmentCategories;
import me.wheelershigley.tradesmaxxing.enchanting.EnchantmentCategoryMaps;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.village.VillagerData;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.World;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(VillagerEntity.class)
public abstract class VillagerDisplayRenameMixin extends MerchantEntity {

    public VillagerDisplayRenameMixin(EntityType<? extends MerchantEntity> entityType, World world) {
        super(entityType, world);
    }

    @Shadow
    public abstract VillagerData getVillagerData();

    @ModifyArg(
        method = "beginTradeWith(Lnet/minecraft/entity/player/PlayerEntity;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/passive/VillagerEntity;sendOffers(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/text/Text;I)V"
        ),
        index = 1
    )
    private Text changeName(Text name) {
        Text newName = getTradesmaxxName();
        if(newName == null) {
            return name;
        }
        return getTradesmaxxName();
    }

    @Unique
    private @Nullable Text getTradesmaxxName() {
        RegistryEntry<VillagerProfession> profession = getVillagerData().profession();
        boolean isLibrarian = profession.matchesKey(VillagerProfession.LIBRARIAN);
        if(!isLibrarian) {
            return null;
        }

        final EnchantmentCategories category = EnchantmentCategoryMaps.getCategory( this.getUuid() );
        if(category == null) {
            return null;
        }
        return profession.value().id().copy()
            .append( Text.literal(", ") )
            .append( category.getSprite() )
        ;
    }
}
