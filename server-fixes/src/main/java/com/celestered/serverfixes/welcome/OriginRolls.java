package com.celestered.serverfixes.welcome;

import com.celestered.serverfixes.ServerFixesConfig;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.overgrown.origins.component.PlayerOriginsAttachment;
import dev.overgrown.origins.component.PlayerOriginsImpl;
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
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Random origins and class rerolls. A new player picks a class on the welcome island and gets a random origin
 * when they land. Within {@code rerollHours} of their first join they can:
 * <ul>
 *   <li>{@code /reroll origin} ({@code originRerolls} times): a new random origin, never one they rolled before;</li>
 *   <li>{@code /reroll class} ({@code classRerolls} times): the class picker opens again and they choose.</li>
 * </ul>
 * {@code /reroll} on its own asks which one. After every change chat says "You are a {Class} {Origin}".
 */
public final class OriginRolls {
    private OriginRolls() {}

    private static void warn(String msg) {
        System.err.println("[celeste_server_fixes] " + msg);
    }

    // ---------------------------------------------------------------- Origins

    /** Runs an Origins command as the server; returns false (and logs why) if it failed or changed nothing. */
    private static boolean runOrigins(ServerPlayer p, String cmd) {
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

    /**
     * Sets an origin through Origins' own /origin set (validated, powers swapped, synced to the client).
     * The target is the player's name: /origin set takes a players-only selector and rejects a UUID.
     */
    static boolean setOrigin(ServerPlayer p, String originId) {
        boolean ok = runOrigins(p, "origin set " + p.getScoreboardName() + " " + ServerFixesConfig.originLayer + " " + originId);
        if (ok) OceanSpawn.afterOrigin(p, originId);
        return ok;
    }

    /** Opens the class picker (/origin gui on the class layer); the player's pick replaces their class. */
    private static boolean openClassPicker(ServerPlayer p) {
        return runOrigins(p, "origin gui " + p.getScoreboardName() + " " + ServerFixesConfig.classLayer);
    }

    /** The player's current origin on a layer, or "" if none. */
    static String current(ServerPlayer p, String layer) {
        try {
            ResourceLocation id = ResourceLocation.tryParse(layer);
            PlayerOriginsImpl origins = PlayerOriginsAttachment.get(p);
            if (id == null || origins == null) return "";
            ResourceLocation o = origins.getOrigin(id);
            return o == null || "empty".equals(o.getPath()) ? "" : o.toString();
        } catch (Throwable t) {
            warn("could not read " + p.getScoreboardName() + "'s " + layer + ": " + t);
            return "";
        }
    }

    private static boolean isPicking(ServerPlayer p) {
        try {
            PlayerOriginsImpl origins = PlayerOriginsAttachment.get(p);
            return origins != null && origins.isSelectingOrigin();
        } catch (Throwable t) {
            return false;
        }
    }

    /** Random origin from originChoices, never originBlacklist, never one in {@code exclude} (unless that empties the pool). */
    static String pick(ServerPlayer p, List<String> exclude, String current) {
        List<String> pool = new ArrayList<>(ServerFixesConfig.originChoices);
        pool.removeAll(ServerFixesConfig.originBlacklist);
        if (pool.isEmpty()) return ServerFixesConfig.joinOrigin;
        List<String> fresh = new ArrayList<>(pool);
        fresh.removeAll(exclude);
        fresh.remove(current);
        if (fresh.isEmpty()) {
            // rolled every origin already (only possible with a short originChoices list): anything but the current one
            fresh = pool;
            if (fresh.size() > 1) fresh.remove(current);
        }
        return fresh.get(p.getRandom().nextInt(fresh.size()));
    }

    // ---------------------------------------------------------------- names and messages

    private static String fallbackName(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        String path = rl == null ? id : rl.getPath();
        if (path.isEmpty()) return id;
        StringBuilder sb = new StringBuilder();
        for (String w : path.split("_")) {
            if (w.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        }
        return sb.toString();
    }

    /** The origin's (or class's) display name, translated on the player's client. */
    static MutableComponent originName(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        if (rl == null) return Component.literal(id);
        return Component.translatableWithFallback("origin." + rl.getNamespace() + "." + rl.getPath() + ".name", fallbackName(id));
    }

    /** "You are a Cook Arachnid" (or "an Archer Avian"; just the origin if there's no class yet). */
    static Component identity(ServerPlayer p) {
        String cls = current(p, ServerFixesConfig.classLayer);
        String origin = current(p, ServerFixesConfig.originLayer);
        String first = fallbackName(cls.isEmpty() ? origin : cls).toLowerCase(Locale.ROOT);
        String article = !first.isEmpty() && "aeiou".indexOf(first.charAt(0)) >= 0 ? "an " : "a ";
        MutableComponent who = Component.empty();
        if (!cls.isEmpty()) who.append(originName(cls)).append(" ");
        who.append(origin.isEmpty() ? Component.literal("Human") : originName(origin));
        return Component.literal("You are " + article).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD)
                .append(who.withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
    }

    private static Component failed(String what) {
        return Component.literal("Something went wrong " + what + ", so nothing changed (no reroll used). Please tell a staff member.")
                .withStyle(ChatFormatting.RED);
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

    private static String plural(int n, String word) {
        return n + " " + word + (n == 1 ? "" : "s");
    }

    private static MutableComponent button(String command, String hover) {
        return Component.literal(command).withStyle(s -> s.withColor(ChatFormatting.YELLOW).withUnderlined(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(hover))));
    }

    private static MutableComponent originButton() {
        return button("/reroll origin", "Roll a new random origin (never one you've had)");
    }

    private static MutableComponent classButton() {
        return button("/reroll class", "Open the class picker and choose again");
    }

    /** "Rerolls left: 2 origin, 3 class. They only work for 71h 5m more (72 hours from your first join)." */
    private static Component rerollInfo(WelcomeData.Entry e) {
        if (e.rerolls <= 0 && e.classRerolls <= 0) {
            return Component.literal("You have no rerolls left. This is who you are for good.").withStyle(ChatFormatting.GRAY);
        }
        MutableComponent c = Component.literal("Don't like it? ").withStyle(ChatFormatting.GRAY);
        if (e.rerolls > 0) {
            c.append(originButton()).append(Component.literal(" (" + plural(e.rerolls, "reroll") + " left)").withStyle(ChatFormatting.WHITE));
        }
        if (e.rerolls > 0 && e.classRerolls > 0) c.append(Component.literal(" or ").withStyle(ChatFormatting.GRAY));
        if (e.classRerolls > 0) {
            c.append(classButton()).append(Component.literal(" (" + plural(e.classRerolls, "reroll") + " left)").withStyle(ChatFormatting.WHITE));
        }
        return c.append(Component.literal(". Rerolls only work for ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(timeLeft(e)).withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD))
                .append(Component.literal(" more (" + ServerFixesConfig.rerollHours + " hours from your first join).").withStyle(ChatFormatting.GRAY));
    }

    // ---------------------------------------------------------------- rolls

    /** The free origin roll when a new player lands. */
    static void firstRoll(ServerPlayer p, WelcomeData.Entry e, WelcomeData data) {
        String o = pick(p, e.rolled, current(p, ServerFixesConfig.originLayer));
        if (!setOrigin(p, o)) {
            p.sendSystemMessage(failed("setting your origin"));
            return;
        }
        e.origin = o;
        if (!e.rolled.contains(o)) e.rolled.add(o);
        data.setDirty();
        p.sendSystemMessage(Component.literal("Your origin: ").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD)
                .append(originName(o).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
        p.sendSystemMessage(identity(p));
        p.sendSystemMessage(rerollInfo(e));
    }

    /** Reminder on every login while rerolls can still be used; one notice when the window has closed. */
    static void loginNotice(ServerPlayer p, WelcomeData.Entry e, WelcomeData data) {
        if (e.firstJoin <= 0) return;
        if (windowOpen(e)) {
            if (e.rerolls > 0 || e.classRerolls > 0) {
                p.sendSystemMessage(Component.literal("Rerolls left: ").withStyle(ChatFormatting.LIGHT_PURPLE)
                        .append(Component.literal(e.rerolls + " origin, " + e.classRerolls + " class, " + timeLeft(e) + " to use them. ").withStyle(ChatFormatting.WHITE))
                        .append(button("/reroll", "Reroll your origin or your class")));
            }
        } else if (!e.closedNotice) {
            e.closedNotice = true;
            data.setDirty();
            if (e.rerolls > 0 || e.classRerolls > 0) {
                p.sendSystemMessage(Component.literal("Your reroll window has closed. ").withStyle(ChatFormatting.LIGHT_PURPLE)
                        .append(Component.literal("This is who you are for good:").withStyle(ChatFormatting.GRAY)));
                p.sendSystemMessage(identity(p));
            }
        }
    }

    /** Shared checks for /reroll; returns the entry, or null after telling the player why not. */
    private static WelcomeData.Entry usable(ServerPlayer p, WelcomeData data) {
        WelcomeData.Entry e = data.entry(p.getUUID());
        if (e == null || e.firstJoin <= 0) {
            p.sendSystemMessage(Component.literal("Rerolls are only for players who joined after the welcome island was added.").withStyle(ChatFormatting.RED));
            return null;
        }
        if (!windowOpen(e)) {
            p.sendSystemMessage(Component.literal("Your reroll window has closed. Rerolls only work in the first " + ServerFixesConfig.rerollHours + " hours after you join.").withStyle(ChatFormatting.RED));
            return null;
        }
        return e;
    }

    /** /reroll on its own: ask which one. */
    private static int menu(ServerPlayer p) {
        WelcomeData.Entry e = usable(p, WelcomeData.get(p.getServer()));
        if (e == null) return 0;
        p.sendSystemMessage(Component.literal("What do you want to reroll?").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
        p.sendSystemMessage(Component.literal("  ").append(originButton())
                .append(Component.literal(" a new random origin (" + plural(e.rerolls, "reroll") + " left)").withStyle(e.rerolls > 0 ? ChatFormatting.WHITE : ChatFormatting.DARK_GRAY)));
        p.sendSystemMessage(Component.literal("  ").append(classButton())
                .append(Component.literal(" pick your class again (" + plural(e.classRerolls, "reroll") + " left)").withStyle(e.classRerolls > 0 ? ChatFormatting.WHITE : ChatFormatting.DARK_GRAY)));
        p.sendSystemMessage(Component.literal("Rerolls only work for " + timeLeft(e) + " more.").withStyle(ChatFormatting.GRAY));
        return 1;
    }

    private static int rerollOrigin(ServerPlayer p) {
        WelcomeData data = WelcomeData.get(p.getServer());
        WelcomeData.Entry e = usable(p, data);
        if (e == null) return 0;
        if (!e.landed) {
            p.sendSystemMessage(Component.literal("Jump off the welcome island first; you get your first origin when you land.").withStyle(ChatFormatting.RED));
            return 0;
        }
        if (e.rerolls <= 0) {
            p.sendSystemMessage(Component.literal("You have no origin rerolls left.").withStyle(ChatFormatting.RED));
            return 0;
        }
        String o = pick(p, e.rolled, current(p, ServerFixesConfig.originLayer));
        if (!setOrigin(p, o)) {
            p.sendSystemMessage(failed("setting your origin"));
            return 0;
        }
        e.origin = o;
        if (!e.rolled.contains(o)) e.rolled.add(o);
        e.rerolls--;
        data.setDirty();
        p.sendSystemMessage(Component.literal("You rolled: ").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD)
                .append(originName(o).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
        p.sendSystemMessage(identity(p));
        p.sendSystemMessage(rerollInfo(e));
        return 1;
    }

    private static int rerollClass(ServerPlayer p) {
        WelcomeData data = WelcomeData.get(p.getServer());
        WelcomeData.Entry e = usable(p, data);
        if (e == null) return 0;
        if (e.classRerolls <= 0) {
            p.sendSystemMessage(Component.literal("You have no class rerolls left.").withStyle(ChatFormatting.RED));
            return 0;
        }
        if (e.awaitingClass && isPicking(p)) {
            p.sendSystemMessage(Component.literal("The class picker is already open.").withStyle(ChatFormatting.RED));
            return 0;
        }
        if (!openClassPicker(p)) {
            p.sendSystemMessage(failed("opening the class picker"));
            return 0;
        }
        e.classRerolls--;
        e.awaitingClass = true;
        data.setDirty();
        p.sendSystemMessage(Component.literal("Pick your new class. ").withStyle(ChatFormatting.LIGHT_PURPLE)
                .append(Component.literal("(" + plural(e.classRerolls, "class reroll") + " left)").withStyle(ChatFormatting.GRAY)));
        return 1;
    }

    /** Once the class picker that /reroll class opened is done, say who they are now. */
    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post ev) {
        if (!(ev.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 0 || p.getServer() == null) return;
        WelcomeData data = WelcomeData.get(p.getServer());
        WelcomeData.Entry e = data.entry(p.getUUID());
        if (e == null || !e.awaitingClass || isPicking(p)) return;
        e.awaitingClass = false;
        data.setDirty();
        p.sendSystemMessage(identity(p));
        p.sendSystemMessage(rerollInfo(e));
    }

    // ---------------------------------------------------------------- commands

    private static int give(CommandContext<CommandSourceStack> c, boolean classes) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        int n = IntegerArgumentType.getInteger(c, "count");
        WelcomeData data = WelcomeData.get(c.getSource().getServer());
        int done = 0;
        for (ServerPlayer p : EntityArgument.getPlayers(c, "targets")) {
            WelcomeData.Entry e = data.entry(p.getUUID());
            if (e == null) e = data.create(p.getUUID());
            e.landed = true;
            if (classes) e.classRerolls += n;
            else e.rerolls += n;
            if (!windowOpen(e)) e.firstJoin = System.currentTimeMillis(); // reopen the window
            e.closedNotice = false;
            data.setDirty();
            p.sendSystemMessage(Component.literal("You got " + plural(n, classes ? "class reroll" : "origin reroll") + ". ").withStyle(ChatFormatting.LIGHT_PURPLE)
                    .append(rerollInfo(e)));
            done++;
        }
        int d2 = done;
        c.getSource().sendSuccess(() -> Component.literal("Gave " + n + (classes ? " class" : " origin") + " reroll(s) to " + d2 + " player(s)."), true);
        return done;
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent ev) {
        ev.getDispatcher().register(Commands.literal("reroll")
                .executes(c -> menu(c.getSource().getPlayerOrException()))
                .then(Commands.literal("origin").executes(c -> rerollOrigin(c.getSource().getPlayerOrException())))
                .then(Commands.literal("class").executes(c -> rerollClass(c.getSource().getPlayerOrException())))
                .then(Commands.literal("give").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("count", IntegerArgumentType.integer(1, 100))
                                        .executes(c -> give(c, false))
                                        .then(Commands.literal("origin").executes(c -> give(c, false)))
                                        .then(Commands.literal("class").executes(c -> give(c, true)))))));
    }
}
