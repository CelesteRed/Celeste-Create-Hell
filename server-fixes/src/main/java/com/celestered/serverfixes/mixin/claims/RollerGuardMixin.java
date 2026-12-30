package com.celestered.serverfixes.mixin.claims;

import com.celestered.serverfixes.claims.ClaimGuard;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.contraptions.actors.roller.RollerMovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mechanical Rollers don't clear or pave someone else's claim. */
@Mixin(value = RollerMovementBehaviour.class, remap = false)
public abstract class RollerGuardMixin {
    @Inject(method = "testBreakerTarget", at = @At("HEAD"), cancellable = true)
    private void celeste$claims(MovementContext context, BlockPos target, int columnY, CallbackInfoReturnable<Boolean> cir) {
        if (ClaimGuard.contraption(context, target)) cir.setReturnValue(false);
    }

    /** An unloaded target is tryFill's own way of failing before it takes an item. */
    @WrapOperation(method = "tryFill", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isLoaded(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean celeste$claimsPave(Level level, BlockPos target, Operation<Boolean> original, MovementContext context, BlockPos pos, BlockState toPlace) {
        return original.call(level, target) && !ClaimGuard.contraption(context, target);
    }
}
