package com.celestered.serverfixes.claims;

import net.minecraft.core.BlockPos;

/** Where the machine that assembled a contraption stood. Create only keeps the first block it picked up. */
public interface ContraptionOrigin {
    BlockPos celeste$origin();

    void celeste$origin(BlockPos pos);
}
