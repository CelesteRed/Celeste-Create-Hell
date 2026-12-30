package com.celestered.serverfixes.mixin.claims;

import com.celestered.serverfixes.claims.ClaimGuard;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pressure plates and tripwires in a claim ignore strangers, and what strangers throw or shoot at them. */
@Mixin(value = {BasePressurePlateBlock.class, TripWireBlock.class}, remap = false)
public abstract class PlateGuardMixin {
    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void celeste$claims(BlockState state, Level level, BlockPos pos, Entity entity, CallbackInfo ci) {
        if (level.isClientSide) return;
        Entity who = entity instanceof TraceableEntity t && t.getOwner() != null ? t.getOwner() : entity;
        if (who instanceof ServerPlayer player && ClaimGuard.block(player, pos)) ci.cancel();
    }
}
