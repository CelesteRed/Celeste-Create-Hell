package com.celestered.serverfixes.welcome;

import com.celestered.serverfixes.ServerFixesConfig;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Optional;

/**
 * Welcome island: new players spawn in the celeste:welcome dimension (always noon, no mobs, nobody gets hurt or
 * hungry) and enter the world by jumping off. Players who were on the server before this existed are left alone.
 */
public final class Welcome {
    public static final ResourceKey<Level> WELCOME = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("celeste", "welcome"));
    private static final ResourceLocation ISLAND = ResourceLocation.fromNamespaceAndPath("celeste", "welcome_island");
    /** Lowest corner of the island structure; it keeps the coordinates it had on the Hardcore server. */
    private static final BlockPos ISLAND_ORIGIN = new BlockPos(-26, -111, -14);

    private Welcome() {}

    private static void log(String msg) { System.out.println("[celeste_server_fixes] " + msg); }

    // ---------------------------------------------------------------- island

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent e) {
        MinecraftServer server = e.getServer();
        ServerLevel level = server.getLevel(WELCOME);
        if (level == null) {
            log("welcome dimension celeste:welcome is not loaded; the welcome island is off");
            return;
        }
        WelcomeData data = WelcomeData.get(server);
        if (!data.islandPlaced()) {
            int n = placeIsland(level);
            if (n > 0) data.markIslandPlaced();
        }
    }

    /** Places the island; returns the number of blocks in the template (0 = failed). */
    static int placeIsland(ServerLevel level) {
        Optional<StructureTemplate> t = level.getStructureManager().get(ISLAND);
        if (t.isEmpty()) {
            log("structure celeste:welcome_island is missing");
            return 0;
        }
        var size = t.get().getSize();
        for (int cx = (ISLAND_ORIGIN.getX() >> 4) - 1; cx <= ((ISLAND_ORIGIN.getX() + size.getX()) >> 4) + 1; cx++)
            for (int cz = (ISLAND_ORIGIN.getZ() >> 4) - 1; cz <= ((ISLAND_ORIGIN.getZ() + size.getZ()) >> 4) + 1; cz++)
                level.getChunk(cx, cz); // load the island's chunks and a ring around them first
        boolean ok;
        try {
            ok = t.get().placeInWorld(level, ISLAND_ORIGIN, ISLAND_ORIGIN, new StructurePlaceSettings(), level.random, Block.UPDATE_CLIENTS);
        } catch (RuntimeException ex) {
            log("placing the welcome island failed: " + ex);
            return 0;
        }
        log("welcome island placed at " + ISLAND_ORIGIN.toShortString() + " (" + (ok ? "ok" : "failed") + ")");
        return ok ? Math.max(1, t.get().getSize().getX()) : 0;
    }

    // ---------------------------------------------------------------- join / leave

    /** Runs before Origins' own login handler, so the origin layer is already set and only the class screen opens. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (!ServerFixesConfig.welcomeEnabled || !(e.getEntity() instanceof ServerPlayer p)) return;
        MinecraftServer server = p.getServer();
        if (server == null) return;
        WelcomeData data = WelcomeData.get(server);
        WelcomeData.Entry entry = data.entry(p.getUUID());
        if (entry == null) {
            entry = data.create(p.getUUID());
            if (p.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)) > 0 || p.getStats().getValue(Stats.CUSTOM.get(Stats.LEAVE_GAME)) > 0) {
                // played here before the welcome island existed (has play time on this world): keep their origin, no rolls
                entry.landed = true;
                entry.closedNotice = true;
                data.setDirty();
                return;
            }
            entry.firstJoin = System.currentTimeMillis();
            entry.rerolls = ServerFixesConfig.originRerolls;
            entry.classRerolls = ServerFixesConfig.classRerolls;
            data.setDirty();
            OriginRolls.setOrigin(p, ServerFixesConfig.joinOrigin);
            sendToIsland(p);
            p.sendSystemMessage(Component.literal("Welcome to Celeste Create Hell! ").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
                    .append(Component.literal("Pick your class, look around, then jump off the island to enter the world. You'll get a random origin when you land.").withStyle(ChatFormatting.WHITE).withStyle(s -> s.withBold(false))));
            return;
        }
        if (!entry.landed) {
            if (p.level().dimension() != WELCOME) sendToIsland(p);
            p.sendSystemMessage(Component.literal("Jump off the island to enter the world.").withStyle(ChatFormatting.AQUA));
            return;
        }
        OriginRolls.loginNotice(p, entry, data);
    }

    static void sendToIsland(ServerPlayer p) {
        ServerLevel level = p.getServer().getLevel(WELCOME);
        if (level == null) return;
        p.teleportTo(level, ServerFixesConfig.welcomeX, ServerFixesConfig.welcomeY, ServerFixesConfig.welcomeZ, ServerFixesConfig.welcomeYaw, 0f);
        if (p.gameMode.getGameModeForPlayer() == GameType.SURVIVAL) p.setGameMode(GameType.ADVENTURE);
        title(p, Component.literal("WELCOME").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
                Component.literal("Jump off the island when you're ready").withStyle(ChatFormatting.WHITE));
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.level().dimension() != WELCOME) return;
        p.getFoodData().setFoodLevel(20);
        if (p.getY() < ServerFixesConfig.welcomeTriggerY) land(p);
    }

    /** Leaving the island any other way (an admin teleport) counts as landing too. */
    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getFrom() != WELCOME || e.getTo() == WELCOME || !(e.getEntity() instanceof ServerPlayer p)) return;
        if (p.gameMode.getGameModeForPlayer() == GameType.ADVENTURE) p.setGameMode(GameType.SURVIVAL);
        WelcomeData data = WelcomeData.get(p.getServer());
        WelcomeData.Entry entry = data.entry(p.getUUID());
        if (entry != null && !entry.landed) finishLanding(p, entry, data);
    }

    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent e) {
        if (e.getEntity().level().dimension() == WELCOME) e.setCanceled(true);
    }

    static void land(ServerPlayer p) {
        MinecraftServer server = p.getServer();
        ServerLevel world = server.overworld();
        BlockPos spot = safeSpot(world);
        p.fallDistance = 0;
        p.setDeltaMovement(0, 0, 0);
        p.teleportTo(world, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, p.getYRot(), 0f);
        // onChangeDimension restores survival and does the first roll
    }

    static void finishLanding(ServerPlayer p, WelcomeData.Entry entry, WelcomeData data) {
        entry.landed = true;
        data.setDirty();
        title(p, Component.literal("Celeste Create Hell").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD),
                Component.literal("Good luck out there").withStyle(ChatFormatting.WHITE));
        OriginRolls.firstRoll(p, entry, data);
    }

    /** A dry, solid, open-sky block at or near the world spawn. */
    static BlockPos safeSpot(ServerLevel world) {
        BlockPos s = world.getSharedSpawnPos();
        for (int r = 0; r <= 128; r += 4) {
            for (int dx = -r; dx <= r; dx += 4) {
                for (int dz = -r; dz <= r; dz += 4) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int x = s.getX() + dx, z = s.getZ() + dz;
                    world.getChunk(x >> 4, z >> 4);
                    int y = world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                    BlockPos ground = new BlockPos(x, y - 1, z);
                    if (safeGround(world, ground)) return ground.above();
                }
            }
        }
        return s.above();
    }

    private static boolean safeGround(ServerLevel w, BlockPos ground) {
        BlockState g = w.getBlockState(ground);
        if (!g.getFluidState().isEmpty() || !g.isFaceSturdy(w, ground, Direction.UP)) return false;
        if (g.is(BlockTags.LEAVES) || g.is(Blocks.MAGMA_BLOCK) || g.is(Blocks.CACTUS) || g.is(Blocks.POWDER_SNOW)
                || g.is(BlockTags.CAMPFIRES) || g.is(Blocks.SWEET_BERRY_BUSH)) return false;
        for (int i = 1; i <= 2; i++) {
            BlockState a = w.getBlockState(ground.above(i));
            if (!a.getCollisionShape(w, ground.above(i)).isEmpty() || !a.getFluidState().isEmpty()) return false;
        }
        return w.canSeeSky(ground.above());
    }

    static void title(ServerPlayer p, Component title, Component subtitle) {
        p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
        p.connection.send(new ClientboundSetTitleTextPacket(title));
        p.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
    }

    // ---------------------------------------------------------------- admin commands

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent e) {
        CommandDispatcher<CommandSourceStack> d = e.getDispatcher();
        d.register(Commands.literal("welcome").requires(s -> s.hasPermission(2))
                .then(Commands.literal("goto").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    ServerLevel level = p.getServer().getLevel(WELCOME);
                    if (level == null) return 0;
                    p.teleportTo(level, ServerFixesConfig.welcomeX, ServerFixesConfig.welcomeY, ServerFixesConfig.welcomeZ, ServerFixesConfig.welcomeYaw, 0f);
                    return 1;
                }))
                .then(Commands.literal("rebuild").executes(c -> {
                    ServerLevel level = c.getSource().getServer().getLevel(WELCOME);
                    if (level == null) return 0;
                    int n = placeIsland(level);
                    if (n > 0) WelcomeData.get(c.getSource().getServer()).markIslandPlaced();
                    c.getSource().sendSuccess(() -> Component.literal(n > 0 ? "Welcome island rebuilt." : "Couldn't place the welcome island, see the log."), true);
                    return n > 0 ? 1 : 0;
                }))
                .then(Commands.literal("restart").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    // start the welcome flow again for a player, as if they had just joined (testing / support)
                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                    WelcomeData data = WelcomeData.get(c.getSource().getServer());
                    WelcomeData.Entry entry = data.create(p.getUUID());
                    entry.firstJoin = System.currentTimeMillis();
                    entry.rerolls = ServerFixesConfig.originRerolls;
                    entry.classRerolls = ServerFixesConfig.classRerolls;
                    data.setDirty();
                    OriginRolls.setOrigin(p, ServerFixesConfig.joinOrigin);
                    sendToIsland(p);
                    c.getSource().sendSuccess(() -> Component.literal("Sent " + p.getScoreboardName() + " to the welcome island as a new player."), true);
                    return 1;
                }))));
    }
}
