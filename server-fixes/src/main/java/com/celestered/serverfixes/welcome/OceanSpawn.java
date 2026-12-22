package com.celestered.serverfixes.welcome;

import com.celestered.serverfixes.ServerFixesConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Merlings suffocate outside water, so they can't start on dry land. When a roll turns a player into one, or one
 * respawns without a bed, they're moved to the nearest open, deep ocean to the world spawn instead.
 *
 * Origins' own modify_player_spawn power can't do this here: it takes the nearest ocean biome voxel, and biomes
 * are 3D in this world, so the nearest hit can be a sealed cave under dry land. This looks at the real surface.
 */
public final class OceanSpawn {
    /** Salty Sea's water isn't in minecraft:water (it only patches the water checks), so accept its tag too. */
    private static final TagKey<Fluid> SALT_WATER = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "salt_water"));
    private static final int STEP = 32;
    /** Chunks we're willing to generate/load while looking, so a world with no ocean can't stall the server. */
    private static final int MAX_CHUNK_LOADS = 64;
    /** Water blocks needed straight down from the surface (the player stands in the top two). */
    private static final int DEPTH = 3;

    private OceanSpawn() {}

    private static void log(String msg) { System.out.println("[celeste_server_fixes] " + msg); }

    /** Called after an origin was set by a roll/reroll. */
    static void afterOrigin(ServerPlayer p, String originId) {
        if (ServerFixesConfig.oceanSpawnEnabled && ServerFixesConfig.oceanSpawnOrigins.contains(originId)) send(p, "rolled " + originId);
    }

    /** Respawning with no bed or respawn anchor drops you at the world spawn, which is on land. */
    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (!ServerFixesConfig.oceanSpawnEnabled || e.isEndConquered() || !(e.getEntity() instanceof ServerPlayer p)) return;
        if (p.getRespawnPosition() != null || p.level().dimension() == Welcome.WELCOME) return;
        if (!ServerFixesConfig.oceanSpawnOrigins.contains(OriginRolls.current(p, ServerFixesConfig.originLayer))) return;
        send(p, "respawned without a bed");
    }

    /** Moves the player into open ocean; false (and nothing changes) if they're already swimming or none was found. */
    public static boolean send(ServerPlayer p, String why) {
        MinecraftServer server = p.getServer();
        if (server == null) return false;
        ServerLevel world = server.overworld();
        if (p.level() == world && p.isEyeInFluid(FluidTags.WATER)) return false;
        BlockPos spot = find(world);
        if (spot == null) {
            log("no open ocean within " + ServerFixesConfig.oceanSpawnRadius + " blocks of the world spawn for " + p.getScoreboardName() + " (" + why + ")");
            return false;
        }
        p.fallDistance = 0;
        p.setDeltaMovement(Vec3.ZERO);
        p.teleportTo(world, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, p.getYRot(), 0f);
        p.setAirSupply(p.getMaxAirSupply());
        log("moved " + p.getScoreboardName() + " to the ocean at " + spot.toShortString() + " (" + why + ")");
        return true;
    }

    /** Nearest open ocean to the world spawn, or null. Scans square rings outward in {@link #STEP}-block steps. */
    static BlockPos find(ServerLevel w) {
        BlockPos c = w.getSharedSpawnPos();
        int radius = Math.max(STEP, ServerFixesConfig.oceanSpawnRadius);
        int sea = w.getSeaLevel();
        int loads = 0;
        for (int r = 0; r <= radius; r += STEP) {
            for (int dx = -r; dx <= r; dx += STEP) {
                for (int dz = -r; dz <= r; dz += STEP) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int x = c.getX() + dx, z = c.getZ() + dz;
                    if (!w.getWorldBorder().isWithinBounds(x, z)) continue;
                    // a cheap biome lookup (works for chunks that don't exist yet) before loading anything
                    if (!w.getBiome(new BlockPos(x, sea - 2, z)).is(BiomeTags.IS_OCEAN)) continue;
                    if (++loads > MAX_CHUNK_LOADS) return null;
                    w.getChunk(x >> 4, z >> 4);
                    BlockPos spot = openWater(w, x, z);
                    if (spot != null) return spot;
                }
            }
        }
        return null;
    }

    /** Feet position one block under the surface of a column that is {@link #DEPTH}+ blocks of source water, or null. */
    private static BlockPos openWater(ServerLevel w, int x, int z) {
        BlockPos surface = new BlockPos(x, w.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
        for (int i = 0; i < DEPTH; i++) {
            FluidState f = w.getFluidState(surface.below(i));
            if (!f.isSource() || !(f.is(FluidTags.WATER) || f.is(SALT_WATER))) return null;
        }
        return surface.below();
    }
}
