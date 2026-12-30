package com.celestered.serverfixes.mixin.claims;

import com.celestered.serverfixes.claims.ClaimGuard;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.base.BlockBreakingKineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Drills and saws next to someone's claim can't break blocks inside it. */
@Mixin(value = BlockBreakingKineticBlockEntity.class, remap = false)
public abstract class BreakerGuardMixin {
    @Shadow(remap = false) protected BlockPos breakingPos;

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/kinetics/base/BlockBreakingKineticBlockEntity;canBreak(Lnet/minecraft/world/level/block/state/BlockState;F)Z"))
    private boolean celeste$claims(BlockBreakingKineticBlockEntity self, BlockState state, float hardness, Operation<Boolean> original) {
        BlockEntity be = (BlockEntity) (Object) this;
        return original.call(self, state, hardness) && !ClaimGuard.machine(be.getLevel(), be.getBlockPos(), breakingPos);
    }
}
