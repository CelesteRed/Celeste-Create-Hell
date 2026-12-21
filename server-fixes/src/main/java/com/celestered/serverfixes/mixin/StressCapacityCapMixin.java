package com.celestered.serverfixes.mixin;

import com.celestered.serverfixes.ServerFixesConfig;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Create asks {@code BlockStressValues.getCapacity(block)} for how much stress (SU per RPM) a generator provides.
 * Create's own config only lists Create's blocks, so add-ons that register a number in code can't be tuned.
 * Create Nuclear's reactor output registers 64000 per RPM, which makes even the smallest reactor 64,000 SU and a 5x5
 * reactor 512,000 SU, against 4,096 for the best diesel engine in this pack.
 *
 * <p>This only ever lowers a block's capacity to the ceiling in {@code stressCapacityCap}; it never raises one.
 */
@Mixin(targets = "com.simibubi.create.api.stress.BlockStressValues", remap = false)
public abstract class StressCapacityCapMixin {
    @Inject(method = "getCapacity", at = @At("RETURN"), cancellable = true, require = 1)
    private static void celeste$capCapacity(Block block, CallbackInfoReturnable<Double> cir) {
        Double cap = ServerFixesConfig.capacityCap(block);
        if (cap != null && cir.getReturnValueD() > cap) {
            cir.setReturnValue(cap);
        }
    }
}
