package com.celestered.serverfixes.welcome;

import com.celestered.serverfixes.ServerFixesConfig;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Random origins. A new player gets a random origin when they land from the welcome island, then has
 * {@code originRerolls} uses of /reroll within {@code rerollHours} of their first join.
 */
public final class OriginRolls {
    private OriginRolls() {}

    private static void warn(String msg) {
        System.err.println("[celeste_server_fixes] " + msg);
    }

    /**
     * Sets an origin through Origins' own /origin set (validated, powers swapped, synced to the client).
     * Returns false if Origins refused or the command failed; the reason is logged.
     * <p>
     * The target is the player's name: /origin set takes a players-only selector, and a UUID there is
     * rejected ("the provided selector includes entities"), which silently broke every roll in 1.7.0.
     */
    static boolean setOrigin(ServerPlayer p, String originId) {
        MinecraftServer server = p.getServer();
        if (server == null) return false;
        StringBuilder feedback = new StringBuilder();
        CommandSource capture = new CommandSource() {
            @Override public void sendSystemMessage(Component c) { feedback.append(c.getString()).append(' '); }
            @Override public boolean acceptsSuccess() { return false; }
            @Override public boolean acceptsFailure() { return true; }
            @Override public boolean shouldInformAdmins() { return false; }
        };
        CommandSourceStack src = server.createCommandSourceStack().withSource(capture).withPermission(4);
        String cmd = "origin set " + p.getScoreboardName() + " " + ServerFixesConfig.originLayer + " " + originId;
        int applied;
        try {
            applied = server.getCommands().getDispatcher().execute(cmd, src);
        } catch (Exception ex) {
            warn("'" + cmd + "' failed: " + ex.getMessage());
            return false;
        }
        if (applied <= 0) {
            warn("'" + cmd + "' changed nothing: " + feedback.toString().trim());
            return false;
        }
        return true;
    }

    /** Random origin from originChoices, never originBlacklist, never the current one (if there's a choice). */
    static String pick(ServerPlayer p, String exclude) {
        List<String> pool = new ArrayList<>(ServerFixesConfig.originChoices);
        pool.removeAll(ServerFixesConfig.originBlacklist);
        if (pool.isEmpty()) return ServerFixesConfig.joinOrigin;
        if (pool.size() > 1) pool.remove(exclude);
        return pool.get(p.getRandom().nextInt(pool.size()));
    }

    private static Component rollFailed() {
        return Component.literal("Something went wrong setting your origin, so nothing changed (no reroll used). Please tell a staff member.")
                .withStyle(ChatFormatting.RED);
    }

    static MutableComponent originName(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        if (rl == null) return Component.literal(id);
        String path = rl.getPath();
        String pretty = path.isEmpty() ? id : Character.toUpperCase(path.charAt(0)) + path.substring(1).replace('_', ' ');
        return Component.translatableWithFallback("origin." + rl.getNamespace() + "." + path + ".name", pretty);
    }

    static long windowEnd(WelcomeData.Entry e) {
        return e.firstJoin + ServerFixesConfig.rerollHours * 3_600_000L;
    }

    static String timeLeft(WelcomeData.Entry e) {
        long ms = Math.max(0, windowEnd(e) - System.currentTimeMillis());
        long h = ms / 3_600_000L, m = (ms / 60_000L) % 60;
        return h > 0 ? h + "h " + m + "m" : m + "m";
    }

    static boolean windowOpen(WelcomeData.Entry e) {
        return e.firstJoin > 0 && System.currentTimeMillis() < windowEnd(e);
    }

    private static MutableComponent rerollButton() {
        return Component.literal("/reroll").withStyle(s -> s.withColor(ChatFormatting.YELLOW).withUnderlined(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/reroll"))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Roll a new random origin"))));
    }

    private static Component rerollInfo(WelcomeData.Entry e) {
        if (e.rerolls <= 0) return Component.literal("You have no rerolls left. This is your origin for good.").withStyle(ChatFormatting.GRAY);
        return Component.literal("Don't like it? Type ").withStyle(ChatFormatting.GRAY)
                .append(rerollButton())
                .append(Component.literal(" to roll again. You have ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(e.rerolls + (e.rerolls == 1 ? " reroll" : " rerolls")).withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD))
                .append(Component.literal(", and they only work for ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(timeLeft(e)).withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD))
                .append(Component.literal(" more (" + ServerFixesConfig.rerollHours + " hours from your first join).").withStyle(ChatFormatting.GRAY));
    }

    /** The free roll when a new player lands. */
    static void firstRoll(ServerPlayer p, WelcomeData.Entry e, WelcomeData data) {
        String o = pick(p, "");
        if (!setOrigin(p, o)) {
            p.sendSystemMessage(rollFailed());
            return;
        }
        e.origin = o;
        data.setDirty();
        p.sendSystemMessage(Component.literal("Your origin: ").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD)
                .append(originName(o).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
        p.sendSystemMessage(rerollInfo(e));
    }

    /** Reminder on every login while rerolls can still be used; one notice when the window has closed. */
    static void loginNotice(ServerPlayer p, WelcomeData.Entry e, WelcomeData data) {
        if (e.firstJoin <= 0) return;
        if (windowOpen(e)) {
            if (e.rerolls > 0) {
                p.sendSystemMessage(Component.literal("Origin rerolls: ").withStyle(ChatFormatting.LIGHT_PURPLE)
                        .append(Component.literal(e.rerolls + " left, " + timeLeft(e) + " to use them. ").withStyle(ChatFormatting.WHITE))
                        .append(rerollButton()));
            }
        } else if (!e.closedNotice) {
            e.closedNotice = true;
            data.setDirty();
            if (e.rerolls > 0) {
                p.sendSystemMessage(Component.literal("Your origin reroll window has closed. ").withStyle(ChatFormatting.LIGHT_PURPLE)
                        .append(Component.literal("You're a ").withStyle(ChatFormatting.GRAY))
                        .append(originName(e.origin).withStyle(ChatFormatting.GOLD))
                        .append(Component.literal(" for good.").withStyle(ChatFormatting.GRAY)));
            }
        }
    }

    private static int reroll(ServerPlayer p) {
        WelcomeData data = WelcomeData.get(p.getServer());
        WelcomeData.Entry e = data.entry(p.getUUID());
        if (e == null || e.firstJoin <= 0) {
            p.sendSystemMessage(Component.literal("Origin rerolls are only for players who joined after the welcome island was added.").withStyle(ChatFormatting.RED));
            return 0;
        }
        if (!e.landed) {
            p.sendSystemMessage(Component.literal("Jump off the welcome island first; you get your first origin when you land.").withStyle(ChatFormatting.RED));
            return 0;
        }
        if (!windowOpen(e)) {
            p.sendSystemMessage(Component.literal("Your reroll window has closed. Rerolls only work in the first " + ServerFixesConfig.rerollHours + " hours after you join.").withStyle(ChatFormatting.RED));
            return 0;
        }
        if (e.rerolls <= 0) {
            p.sendSystemMessage(Component.literal("You have no rerolls left.").withStyle(ChatFormatting.RED));
            return 0;
        }
        String o = pick(p, e.origin);
        if (!setOrigin(p, o)) {
            p.sendSystemMessage(rollFailed());
            return 0;
        }
        e.origin = o;
        e.rerolls--;
        data.setDirty();
        p.sendSystemMessage(Component.literal("You rolled: ").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD)
                .append(originName(o).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
        p.sendSystemMessage(rerollInfo(e));
        return 1;
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent ev) {
        ev.getDispatcher().register(Commands.literal("reroll")
                .executes(c -> reroll(c.getSource().getPlayerOrException()))
                .then(Commands.literal("give").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("count", IntegerArgumentType.integer(1, 100)).executes(c -> {
                                    int n = IntegerArgumentType.getInteger(c, "count");
                                    WelcomeData data = WelcomeData.get(c.getSource().getServer());
                                    int done = 0;
                                    for (ServerPlayer p : EntityArgument.getPlayers(c, "targets")) {
                                        WelcomeData.Entry e = data.entry(p.getUUID());
                                        if (e == null) e = data.create(p.getUUID());
                                        e.landed = true;
                                        e.rerolls += n;
                                        if (!windowOpen(e)) e.firstJoin = System.currentTimeMillis(); // reopen the window
                                        e.closedNotice = false;
                                        data.setDirty();
                                        p.sendSystemMessage(Component.literal("You got " + n + " origin reroll" + (n == 1 ? "" : "s") + ". ").withStyle(ChatFormatting.LIGHT_PURPLE)
                                                .append(rerollInfo(e)));
                                        done++;
                                    }
                                    int d2 = done;
                                    c.getSource().sendSuccess(() -> Component.literal("Gave " + n + " reroll(s) to " + d2 + " player(s)."), true);
                                    return done;
                                })))));
    }
}
