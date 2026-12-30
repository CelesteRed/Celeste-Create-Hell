package com.celestered.serverfixes.mixin;

import com.celestered.serverfixes.ServerFixesConfig;
import dev.leo.sableplayerragdoll.api.DespawnCondition;
import dev.leo.sableplayerragdoll.api.RagdollLaunchOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;

/**
 * Players who ragdoll themselves with the key stay down until they get up (Shift), die or leave. Everyone else (knocked
 * over by a creeper, a fall...) still gets up after the mod's own safety timeout, which is there because a new player
 * who doesn't know how to get up would otherwise be stuck. Only the key goes through this launch method.
 */
@Mixin(targets = "dev.leo.sableplayerragdoll.RagdollKeybindExample", remap = false)
public abstract class RagdollKeyStaysDownMixin {
    @ModifyArg(
            method = "launch(Lnet/minecraft/server/level/ServerPlayer;Ldev/leo/sableplayerragdoll/api/RagdollPoseSnapshot;)Ldev/leo/sableplayerragdoll/api/RagdollSession;",
            at = @At(value = "INVOKE", target = "Ldev/leo/sableplayerragdoll/api/RagdollAPI;launch(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/phys/Vec3;Ldev/leo/sableplayerragdoll/api/RagdollLaunchOptions;Ldev/leo/sableplayerragdoll/api/RagdollPoseSnapshot;)Ldev/leo/sableplayerragdoll/api/RagdollSession;"),
            index = 2)
    private static RagdollLaunchOptions celeste$stayDown(RagdollLaunchOptions o) {
        if (!ServerFixesConfig.ragdollKeyStaysDown) return o;
        return new RagdollLaunchOptions(o.autoSeat(), List.of(DespawnCondition.never()), o.limbs(), o.lockDismount(), o.wailing());
    }
}
