package com.celestered.serverfixes.mixin.claims;

import com.celestered.serverfixes.claims.ClaimGuard;
import com.simibubi.create.content.contraptions.glue.SuperGlueRemovalPacket;
import com.simibubi.create.content.contraptions.glue.SuperGlueSelectionPacket;
import com.simibubi.create.content.contraptions.sync.ContraptionInteractionPacket;
import com.simibubi.create.content.contraptions.wrench.RadialWrenchMenuSubmitPacket;
import com.simibubi.create.content.equipment.toolbox.ToolboxDisposeAllPacket;
import com.simibubi.create.content.equipment.toolbox.ToolboxEquipPacket;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Toolboxes, wrench menu, super glue and chests on contraptions: Create handles these clicks itself, so nothing else checks the claim. */
@Mixin(value = {ToolboxEquipPacket.class, ToolboxDisposeAllPacket.class, RadialWrenchMenuSubmitPacket.class, SuperGlueSelectionPacket.class,
        SuperGlueRemovalPacket.class, ContraptionInteractionPacket.class}, remap = false)
public abstract class ClickPacketGuardMixin {
    @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
    private void celeste$claims(ServerPlayer player, CallbackInfo ci) {
        if (ClaimGuard.packet(this, player)) ci.cancel();
    }
}
