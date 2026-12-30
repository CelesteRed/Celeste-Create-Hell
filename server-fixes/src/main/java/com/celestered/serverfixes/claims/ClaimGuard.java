package com.celestered.serverfixes.claims;

import com.celestered.serverfixes.ServerFixesConfig;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;
import com.simibubi.create.content.contraptions.glue.SuperGlueRemovalPacket;
import com.simibubi.create.content.contraptions.glue.SuperGlueSelectionPacket;
import com.simibubi.create.content.contraptions.sync.ContraptionInteractionPacket;
import com.simibubi.create.content.contraptions.wrench.RadialWrenchMenuSubmitPacket;
import com.simibubi.create.content.equipment.toolbox.ToolboxDisposeAllPacket;
import com.simibubi.create.content.equipment.toolbox.ToolboxEquipPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

/**
 * FTB Chunks protects claims from players, pistons and explosions, but not from Create machines, Create's own packets,
 * fire that burns a block directly, hostile mobs or strangers hitting animals. This fills those in, with FTB Chunks' own
 * rule for pistons: a machine may only change a claim if it stands in a claim of the same team, or if the team lets
 * everyone edit blocks. Does nothing without FTB Chunks. Only {@link FtbClaims} touches FTB classes.
 */
public final class ClaimGuard {
    private static final boolean INSTALLED = ModList.get().isLoaded("ftbchunks");

    private ClaimGuard() {}

    public static boolean on() {
        return INSTALLED && ServerFixesConfig.claimGuard;
    }

    /** True if something standing at {@code from} may not change the block at {@code to}. */
    public static boolean machine(Level level, BlockPos from, BlockPos to) {
        if (level == null || level.isClientSide || !on()) return false;
        if (from != null && from.getX() >> 4 == to.getX() >> 4 && from.getZ() >> 4 == to.getZ() >> 4) return false;
        return FtbClaims.machineBlocked(level, from, to);
    }

    /** Same for a moving contraption: it counts as standing where the machine that assembled it stood. */
    public static boolean contraption(Contraption c, Level level, BlockPos to) {
        BlockPos origin = ((ContraptionOrigin) c).celeste$origin();
        return machine(level, origin != null ? origin : c.anchor, to);
    }

    public static boolean contraption(MovementContext context, BlockPos to) {
        return context.contraption != null && contraption(context.contraption, context.world, to);
    }

    /** True if this player may not use blocks at {@code pos}. Tells them so, like FTB Chunks does. */
    public static boolean block(ServerPlayer player, BlockPos pos) {
        return player != null && pos != null && on() && FtbClaims.blockUseBlocked(player, pos);
    }

    /** True if this player may not interact with this entity. */
    public static boolean entity(ServerPlayer player, BlockPos pos, Entity target) {
        return player != null && on() && FtbClaims.entityUseBlocked(player, pos, target);
    }

    /** Create packets that change something at a position without a normal click the server could check. */
    public static boolean packet(Object packet, ServerPlayer player) {
        if (player == null || !on()) return false;
        if (packet instanceof ToolboxEquipPacket p) return block(player, p.toolboxPos());
        if (packet instanceof ToolboxDisposeAllPacket p) return block(player, p.toolboxPos());
        if (packet instanceof RadialWrenchMenuSubmitPacket p) return block(player, p.blockPos());
        if (packet instanceof SuperGlueSelectionPacket p) return block(player, p.from()) || block(player, p.to());
        if (packet instanceof SuperGlueRemovalPacket p)
            return player.level().getEntity(p.entityId()) instanceof SuperGlueEntity glue && block(player, BlockPos.containing(glue.getBoundingBox().getCenter()));
        if (packet instanceof ContraptionInteractionPacket p && player.level().getEntity(p.target()) instanceof AbstractContraptionEntity e)
            return player.getRootVehicle() != e.getRootVehicle() && entity(player, BlockPos.containing(e.toGlobalVector(Vec3.atCenterOf(p.localPos()), 1)), e);
        return false;
    }

    public static boolean fire(Level level, BlockPos from, BlockPos to) {
        return on() && FtbClaims.fireProtected() && machine(level, from, to);
    }
}
