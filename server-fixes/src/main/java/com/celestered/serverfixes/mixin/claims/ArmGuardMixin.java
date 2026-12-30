package com.celestered.serverfixes.mixin.claims;

import com.celestered.serverfixes.claims.ClaimGuard;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Mechanical Arms don't take from or put into someone else's claim. */
@Mixin(value = ArmBlockEntity.class, remap = false)
public abstract class ArmGuardMixin {
    @WrapOperation(method = {"searchForItem", "searchForDestination", "collectItem", "depositItem"}, at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/kinetics/mechanicalArm/ArmInteractionPoint;isValid()Z"))
    private boolean celeste$claims(ArmInteractionPoint point, Operation<Boolean> original) {
        BlockEntity be = (BlockEntity) (Object) this;
        return original.call(point) && !ClaimGuard.machine(be.getLevel(), be.getBlockPos(), point.getPos());
    }
}
