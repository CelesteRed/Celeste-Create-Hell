package com.celestered.serverfixes.mixin.claims;

import com.celestered.serverfixes.claims.ContraptionOrigin;
import com.simibubi.create.content.contraptions.bearing.BearingContraption;
import com.simibubi.create.content.contraptions.bearing.ClockworkContraption;
import com.simibubi.create.content.contraptions.bearing.StabilizedContraption;
import com.simibubi.create.content.contraptions.elevator.ElevatorContraption;
import com.simibubi.create.content.contraptions.gantry.GantryContraption;
import com.simibubi.create.content.contraptions.mounted.MountedContraption;
import com.simibubi.create.content.contraptions.piston.PistonContraption;
import com.simibubi.create.content.contraptions.pulley.PulleyContraption;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Remembers the bearing, piston, pulley, ... itself. Its first block can already be across the border. */
@Mixin(value = {BearingContraption.class, ClockworkContraption.class, StabilizedContraption.class, ElevatorContraption.class, GantryContraption.class,
        MountedContraption.class, PistonContraption.class, PulleyContraption.class, CarriageContraption.class}, remap = false)
public abstract class ContraptionOriginMixin {
    @Inject(method = "assemble", at = @At("HEAD"))
    private void celeste$remember(Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        ((ContraptionOrigin) this).celeste$origin(pos);
    }
}
