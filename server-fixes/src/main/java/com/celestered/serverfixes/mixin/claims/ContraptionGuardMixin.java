package com.celestered.serverfixes.mixin.claims;

import com.celestered.serverfixes.claims.ClaimGuard;
import com.celestered.serverfixes.claims.ContraptionOrigin;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.contraptions.Contraption;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Contraptions can't pick blocks up out of someone else's claim, and drop as items instead of turning back into blocks there. */
@Mixin(value = Contraption.class, remap = false)
public abstract class ContraptionGuardMixin implements ContraptionOrigin {
    @Unique private BlockPos celeste$origin;

    @Override public BlockPos celeste$origin() { return celeste$origin; }

    @Override public void celeste$origin(BlockPos pos) { celeste$origin = pos == null ? null : pos.immutable(); }

    @Inject(method = "movementAllowed", at = @At("HEAD"), cancellable = true)
    private void celeste$pickUp(BlockState state, Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (ClaimGuard.contraption((Contraption) (Object) this, level, pos)) cir.setReturnValue(false);
    }

    /** Hardness -1 (bedrock) is Create's own case for "can't place here, drop it". */
    @WrapOperation(method = "addBlocksToWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getDestroySpeed(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F"))
    private float celeste$putDown(BlockState state, BlockGetter getter, BlockPos pos, Operation<Float> original) {
        if (getter instanceof Level level && ClaimGuard.contraption((Contraption) (Object) this, level, pos)) return -1.0F;
        return original.call(state, getter, pos);
    }

    @WrapOperation(method = "addBlocksToWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean celeste$glue(Level level, Entity glue, Operation<Boolean> original) {
        if (ClaimGuard.contraption((Contraption) (Object) this, level, BlockPos.containing(glue.getBoundingBox().getCenter()))) return false;
        return original.call(level, glue);
    }

    @Inject(method = "writeNBT", at = @At("RETURN"))
    private void celeste$save(HolderLookup.Provider registries, boolean spawnPacket, CallbackInfoReturnable<CompoundTag> cir) {
        if (celeste$origin != null && !spawnPacket) cir.getReturnValue().putLong("CelesteOrigin", celeste$origin.asLong());
    }

    @Inject(method = "readNBT", at = @At("RETURN"))
    private void celeste$load(Level level, CompoundTag nbt, boolean spawnData, CallbackInfo ci) {
        if (nbt.contains("CelesteOrigin")) celeste$origin = BlockPos.of(nbt.getLong("CelesteOrigin"));
    }
}
