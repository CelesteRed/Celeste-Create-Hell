package com.celestered.serverfixes.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tide's Voidseeker teleports the eater to their respawn point. Make it plain food instead. */
@Pseudo
@Mixin(targets = "com.li64.tide.registries.items.VoidseekerItem", remap = false)
public abstract class TideVoidseekerMixin {
    @Inject(method = "finishUsingItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void celeste$noRecall(ItemStack stack, Level level, LivingEntity entity, CallbackInfoReturnable<ItemStack> cir) {
        cir.setReturnValue(entity.eat(level, stack));
    }
}
