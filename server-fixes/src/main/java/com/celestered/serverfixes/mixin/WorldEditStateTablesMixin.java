package com.celestered.serverfixes.mixin;

import com.sk89q.worldedit.registry.state.Property;
import com.sk89q.worldedit.world.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

/**
 * WorldEdit gives every block state its own table of all the states one property change away. This pack has about
 * 780,000 block states, and those tables take around 2.5 GB. The same answers are already in the map all states of a
 * block share, so keep a reference to that map and look the neighbour up when WorldEdit asks for it.
 */
@Pseudo
@Mixin(targets = "com.sk89q.worldedit.world.block.BlockState", remap = false)
public abstract class WorldEditStateTablesMixin {
    @Unique
    private Map<Map<Property<?>, Object>, BlockState> celeste$siblings;

    @Shadow
    private <V> Map<Property<?>, Object> withValue(Property<V> property, V value) {
        throw new AssertionError();
    }

    @Inject(method = "populate", at = @At("HEAD"), cancellable = true)
    private void celeste$keepSharedMap(Map<Map<Property<?>, Object>, BlockState> stateMap, CallbackInfo ci) {
        celeste$siblings = stateMap;
        ci.cancel();
    }

    /** Same result as the table: the neighbouring state, or this state if there is none. */
    @Inject(method = "with(Lcom/sk89q/worldedit/registry/state/Property;Ljava/lang/Object;)Lcom/sk89q/worldedit/world/block/BlockState;",
        at = @At("HEAD"), cancellable = true)
    private <V> void celeste$lookUpNeighbour(Property<V> property, V value, CallbackInfoReturnable<BlockState> cir) {
        if (celeste$siblings == null) return;
        BlockState neighbour = celeste$siblings.get(withValue(property, value));
        cir.setReturnValue(neighbour != null ? neighbour : (BlockState) (Object) this);
    }
}
