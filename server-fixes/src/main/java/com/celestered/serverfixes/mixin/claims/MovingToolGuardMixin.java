package com.celestered.serverfixes.mixin.claims;

import com.celestered.serverfixes.claims.ClaimGuard;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterMovementBehaviour;
import com.simibubi.create.content.contraptions.actors.plough.PloughMovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.kinetics.base.BlockBreakingMovementBehaviour;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Drills, saws, harvesters and ploughs on a contraption do nothing while they pass through someone else's claim. */
@Mixin(value = {BlockBreakingMovementBehaviour.class, HarvesterMovementBehaviour.class, PloughMovementBehaviour.class}, remap = false)
public abstract class MovingToolGuardMixin {
    @Inject(method = "visitNewPosition", at = @At("HEAD"), cancellable = true)
    private void celeste$claims(MovementContext context, BlockPos pos, CallbackInfo ci) {
        if (ClaimGuard.contraption(context, pos)) ci.cancel();
    }
}
