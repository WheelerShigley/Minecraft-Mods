package me.wheelershigley.www.window.mixins;

import me.wheelershigley.www.window.WindowConfig;
import me.wheelershigley.www.window.api.PortalDefinition;
import me.wheelershigley.www.window.portal.CustomPortal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.Set;

@Mixin(Level.class)
public abstract class IgnitionAttemptMixin {
    @Shadow
    @Final
    private ResourceKey<Level> dimension;

    @Shadow
    public abstract BlockState getBlockState(BlockPos pos);

    @Inject(
        method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
        at = @At("RETURN"),
        cancellable = true
    )
    public void setBlock(
        BlockPos pos, BlockState blockState,
        int updateFlags, int updateLimit,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if( !cir.getReturnValue() ) {
            return;
        }

        Set<PortalDefinition> validDefinitions = new HashSet<>();
        for(PortalDefinition definition : WindowConfig.INSTANCE.definitions) {
            if(
                definition.ignitionMaterial().equals( blockState.getBlock() )
                && (
                    this.dimension == definition.fromDimension()
                    || this.dimension == definition.toDimension()
                )
                && definition.isValidFrom(this.dimension)
            ) {
                validDefinitions.add(definition);
            }
        }

        // Attempt Ignition
        for(PortalDefinition definition : validDefinitions) {
            /* Go to an edge, then attempt */
            BlockPos position;
            int accumulator;
            for( Direction direction : Direction.values() ) {
                accumulator = 0;
                position = pos;
                Block nextBlock = this.getBlockState(pos).getBlock();
                while(
                    accumulator++ <= PortalShape.MAX_WIDTH && (
                        nextBlock == Blocks.AIR
                        || nextBlock == definition.ignitionMaterial()
                    )
                ) {
                    position = position.relative(direction);
                    nextBlock = this.getBlockState(position).getBlock();
                }
                if( nextBlock == definition.frameMaterial() ) {
                    position = position.relative( direction.getOpposite() );
                } else {
                    continue;
                }

                boolean worked = CustomPortal.attemptPortal(
                    (Level)(Object)this, position,
                    definition.frameMaterial(), definition.ignitionMaterial(),
                    definition.color()
                );
                if(worked) {
                    cir.setReturnValue(true);
                    return;
                }
            }
        }
    }
}
