package com.celestered.serverfixes.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Alex's Caves sulfur buds and uranium rods keep their water or acid in their own "liquid_logged" property. Their code
 * for taking it out still has the 1.20 signature (no player), so in 1.21 nothing calls it and vanilla's version runs,
 * which reads the "waterlogged" property they don't have and throws. That crashed the server whenever Flowing Fluids
 * evaporated a bud's water, and a dispenser with a bucket would do the same. Route the 1.21 call to the block's own code.
 */
@Mixin(targets = {
        "com.github.alexmodguy.alexscaves.server.block.SulfurBudBlock",
        "com.github.alexmodguy.alexscaves.server.block.UraniumRodBlock"
}, remap = false)
public abstract class AlexsCavesLiquidPickupMixin {
    @Shadow(remap = false)
    public abstract ItemStack pickupBlock(LevelAccessor level, BlockPos pos, BlockState state);

    /** Dropped by Mixin if Alex's Caves ever adds it itself. */
    @Unique
    public ItemStack pickupBlock(Player player, LevelAccessor level, BlockPos pos, BlockState state) {
        return pickupBlock(level, pos, state);
    }
}
