package com.celestered.clientfixes.mixin;

import com.simibubi.create.content.schematics.SchematicPrinter;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Create 6.0.10 appends the Schematicannon's whole "deferred blocks" list to the client's copy on every sync packet and
 * never empties it, so a large print fills the heap (Creators-of-Create/Create#10907). Start from an empty list instead.
 */
@Mixin(value = SchematicPrinter.class, remap = false)
public abstract class SchematicPrinterLeakMixin {
    @Shadow
    private List<BlockPos> deferredBlocks;

    @Inject(method = "fromTag", at = @At("HEAD"))
    private void celeste$startFromEmptyList(CallbackInfo ci) {
        if (deferredBlocks != null) deferredBlocks.clear();
    }
}
