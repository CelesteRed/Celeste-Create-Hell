package com.celestered.serverfixes.mixin.claims;

import com.celestered.serverfixes.claims.ClaimGuard;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Strangers can't change filters, speeds, stations and other settings of Create blocks in a claim. */
@Mixin(value = BlockEntityConfigurationPacket.class, remap = false)
public abstract class SettingsPacketGuardMixin {
    @Shadow(remap = false) @Final protected BlockPos pos;

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
    private void celeste$claims(ServerPlayer player, CallbackInfo ci) {
        if (ClaimGuard.block(player, pos)) ci.cancel();
    }
}
