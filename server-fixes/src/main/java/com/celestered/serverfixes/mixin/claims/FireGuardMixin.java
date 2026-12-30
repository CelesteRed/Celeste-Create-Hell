package com.celestered.serverfixes.mixin.claims;

import com.celestered.serverfixes.claims.ClaimGuard;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** FTB Chunks' fire_spread_protection only stops fire jumping to air. Fire also burns the block it touches, which this covers. */
@Mixin(value = FireBlock.class, remap = false)
public abstract class FireGuardMixin {
    @Inject(method = "checkBurnOut", at = @At("HEAD"), cancellable = true)
    private void celeste$claims(Level level, BlockPos pos, int chance, RandomSource random, int age, Direction face, CallbackInfo ci) {
        if (ClaimGuard.fire(level, pos.relative(face), pos)) ci.cancel();
    }
}
