package com.celestered.serverfixes.mixin.claims;

import com.celestered.serverfixes.claims.ClaimGuard;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dispensers that face into someone else's claim don't fire (water, lava, fire, TNT). Droppers still drop items. */
@Mixin(value = DispenserBlock.class, remap = false)
public abstract class DispenserGuardMixin {
    @Inject(method = "dispenseFrom", at = @At("HEAD"), cancellable = true)
    private void celeste$claims(ServerLevel level, BlockState state, BlockPos pos, CallbackInfo ci) {
        if (ClaimGuard.machine(level, pos, pos.relative(state.getValue(DispenserBlock.FACING)))) ci.cancel();
    }
}
