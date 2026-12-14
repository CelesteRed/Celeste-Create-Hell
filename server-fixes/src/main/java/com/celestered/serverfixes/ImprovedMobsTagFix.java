package com.celestered.serverfixes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * Improved Mobs sorts every mob into #improvedmobs:hostile_mobs / non_hostile_mobs by test-spawning it
 * while tags load. On the first load at startup that fails for every mob (some mod reads a server config
 * that isn't loaded yet), so the tags come out empty and our "only scale hostile mobs" rule matches
 * nothing. A data reload once the server has started builds them correctly, so do that one reload
 * (the same as /reload) when the tag is empty.
 */
public final class ImprovedMobsTagFix {
    private static final TagKey<EntityType<?>> NON_HOSTILE = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath("improvedmobs", "non_hostile_mobs"));

    private ImprovedMobsTagFix() {}

    private static void log(String msg) { System.out.println("[celeste_server_fixes] " + msg); }

    private static int nonHostileCount() {
        return BuiltInRegistries.ENTITY_TYPE.getTag(NON_HOSTILE).map(t -> t.size()).orElse(0);
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent e) {
        if (!ModList.get().isLoaded("improvedmobs")) return;
        int before = nonHostileCount();
        if (before > 0) return;
        MinecraftServer server = e.getServer();
        log("#improvedmobs:non_hostile_mobs is empty after startup; reloading data so Improved Mobs can sort mobs");
        server.reloadResources(server.getPackRepository().getSelectedIds())
                .thenRun(() -> log("data reload done; #improvedmobs:non_hostile_mobs now has " + nonHostileCount() + " mob types"))
                .exceptionally(t -> { log("data reload for Improved Mobs failed: " + t); return null; });
    }
}
