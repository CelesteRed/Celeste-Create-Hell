package com.celestered.serverfixes.claims;

import dev.ftb.mods.ftbchunks.FTBChunksWorldConfig;
import dev.ftb.mods.ftbchunks.api.ClaimedChunk;
import dev.ftb.mods.ftbchunks.api.FTBChunksAPI;
import dev.ftb.mods.ftbchunks.api.FTBChunksProperties;
import dev.ftb.mods.ftbchunks.api.Protection;
import dev.ftb.mods.ftblibrary.math.ChunkDimPos;
import dev.ftb.mods.ftbteams.api.Team;
import dev.ftb.mods.ftbteams.api.property.PrivacyMode;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** The calls into FTB Chunks. Loaded only when it is installed. */
final class FtbClaims {
    private FtbClaims() {}

    private static ClaimedChunk claim(Level level, BlockPos pos) {
        if (pos == null || !FTBChunksAPI.api().isManagerLoaded() || FTBChunksWorldConfig.DISABLE_PROTECTION.get()) return null;
        return FTBChunksAPI.api().getManager().getChunk(new ChunkDimPos(level, pos));
    }

    static boolean machineBlocked(Level level, BlockPos from, BlockPos to) {
        ClaimedChunk target = claim(level, to);
        if (target == null) return false;
        Team owner = target.getTeamData().getTeam();
        if (owner.getProperty(FTBChunksProperties.BLOCK_EDIT_MODE) == PrivacyMode.PUBLIC) return false;
        ClaimedChunk source = claim(level, from);
        return source == null || !source.getTeamData().getTeam().getTeamId().equals(owner.getTeamId());
    }

    static boolean blockUseBlocked(ServerPlayer player, BlockPos pos) {
        return claim(player.level(), pos) != null
                && FTBChunksAPI.api().getManager().shouldPreventInteraction(player, InteractionHand.MAIN_HAND, pos, Protection.INTERACT_BLOCK, null);
    }

    static boolean entityUseBlocked(ServerPlayer player, BlockPos pos, Entity target) {
        return claim(player.level(), pos) != null
                && FTBChunksAPI.api().getManager().shouldPreventInteraction(player, InteractionHand.MAIN_HAND, pos, Protection.INTERACT_ENTITY, target);
    }

    static boolean fireProtected() {
        return FTBChunksWorldConfig.FIRE_SPREAD_PROTECTION.get();
    }

    static boolean mobGriefingBlocked(Level level, BlockPos pos) {
        ClaimedChunk claim = claim(level, pos);
        return claim != null && !claim.getTeamData().allowMobGriefing();
    }

    static boolean explosionsBlocked(Level level, BlockPos pos) {
        ClaimedChunk claim = claim(level, pos);
        return claim != null && !claim.getTeamData().canExplosionsDamageTerrain();
    }
}
