package com.celestered.serverfixes.mixin.claims;

import com.celestered.serverfixes.claims.ClaimGuard;
import com.simibubi.create.content.fluids.OpenEndedPipe;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Open pipe ends don't drain or spill liquid across a claim border. */
@Mixin(value = OpenEndedPipe.class, remap = false)
public abstract class PipeGuardMixin {
    @Inject(method = "removeFluidFromSpace", at = @At("HEAD"), cancellable = true)
    private void celeste$drain(boolean simulate, CallbackInfoReturnable<FluidStack> cir) {
        OpenEndedPipe pipe = (OpenEndedPipe) (Object) this;
        if (ClaimGuard.machine(pipe.getWorld(), pipe.getPos(), pipe.getOutputPos())) cir.setReturnValue(FluidStack.EMPTY);
    }

    @Inject(method = "provideFluidToSpace", at = @At("HEAD"), cancellable = true)
    private void celeste$spill(FluidStack fluid, boolean simulate, CallbackInfoReturnable<Boolean> cir) {
        OpenEndedPipe pipe = (OpenEndedPipe) (Object) this;
        if (ClaimGuard.machine(pipe.getWorld(), pipe.getPos(), pipe.getOutputPos())) cir.setReturnValue(false);
    }
}
