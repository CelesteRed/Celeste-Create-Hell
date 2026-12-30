package com.celestered.serverfixes.mixin.claims;

import com.celestered.serverfixes.claims.ClaimGuard;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Schematicannons skip the parts of a schematic that lie in someone else's claim. */
@Mixin(value = SchematicannonBlockEntity.class, remap = false)
public abstract class CannonGuardMixin {
    @Inject(method = "shouldPlace", at = @At("HEAD"), cancellable = true)
    private void celeste$claims(BlockPos pos, BlockState state, BlockEntity be, BlockState toReplace, BlockState toReplaceOther, boolean normalCube, CallbackInfoReturnable<Boolean> cir) {
        BlockEntity cannon = (BlockEntity) (Object) this;
        if (ClaimGuard.machine(cannon.getLevel(), cannon.getBlockPos(), pos)) cir.setReturnValue(false);
    }

    @Inject(method = "launchEntity", at = @At("HEAD"), cancellable = true)
    private void celeste$claimsEntity(BlockPos target, ItemStack stack, Entity entity, CallbackInfo ci) {
        BlockEntity cannon = (BlockEntity) (Object) this;
        if (ClaimGuard.machine(cannon.getLevel(), cannon.getBlockPos(), target)) ci.cancel();
    }
}
