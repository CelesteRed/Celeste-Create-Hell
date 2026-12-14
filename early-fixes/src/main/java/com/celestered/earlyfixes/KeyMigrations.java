package com.celestered.earlyfixes;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One-time key binding changes for existing players. Key bindings live in the player's own
 * options.txt, which pack updates never touch, and Default Options only changes keys a player has
 * never had saved. So we edit options.txt here, before Minecraft reads it.
 * <p>
 * Each change runs at most once per instance (ids are remembered in config/celeste-early-fixes/
 * key-migrations.txt), and only when the key is still on the old value, so a player who binds it
 * again later keeps their choice. Nothing here can throw.
 * <p>
 * A preset replaces every key binding it lists with the pack's choice, also once per instance: later
 * pack updates never touch the player's keys again (a new preset needs a new id).
 */
final class KeyMigrations {
    private record Migration(String id, String keyName, String from, String to, String why) {}

    /** {@code resource} holds options.txt key lines ("key_key.jump:key.keyboard.space[:MODIFIERS]"). */
    private record Preset(String id, String resource, String why) {}

    private static final List<Preset> PRESETS = List.of(
        // CelesteRed's key bindings (December 2026), the pack's defaults from 8.5.6 on.
        new Preset("cch-keybinds-2026-12", "/celeste-early-fixes/keybinds-2026-12.txt",
            "Applied the Celeste Create Hell key bindings (one time only)"));

    private static final List<Migration> MIGRATIONS = List.of(
        // Simple Voice Chat's "Hide icons" sat on H, the same key as Sable Ragdolls' ragdoll.
        new Migration("svc-hide-icons-off-h", "key.hide_icons", "key.keyboard.h", "key.keyboard.unknown",
            "Voice Chat's Hide Icons no longer uses H (H is Ragdoll)"));

    private static final String DONE_FILE = "key-migrations.txt";

    private KeyMigrations() {
    }

    static void apply() {
        try {
            Path options = Settings.gameDir().resolve("options.txt");
            Path doneFile = Settings.dataDir().resolve(DONE_FILE);
            Set<String> done = new LinkedHashSet<>();
            if (Files.isRegularFile(doneFile)) {
                for (String l : Files.readAllLines(doneFile, StandardCharsets.UTF_8)) {
                    if (!l.isBlank()) done.add(l.trim());
                }
            }
            List<Migration> todo = new ArrayList<>();
            for (Migration m : MIGRATIONS) {
                if (!done.contains(m.id())) todo.add(m);
            }
            List<Preset> presets = new ArrayList<>();
            for (Preset p : PRESETS) {
                if (!done.contains(p.id())) presets.add(p);
            }
            if (todo.isEmpty() && presets.isEmpty()) return;
            if (!Files.isRegularFile(options)) {
                // New install: Default Options' keybindings.txt sets these keys; nothing to migrate.
                for (Migration m : todo) done.add(m.id());
                for (Preset p : presets) done.add(p.id());
                writeDone(doneFile, done);
                return;
            }

            String text = new String(Files.readAllBytes(options), StandardCharsets.UTF_8);
            String nl = text.contains("\r\n") ? "\r\n" : "\n";
            String[] lines = text.split("\r?\n", -1);
            boolean changed = false;
            for (Migration m : todo) {
                String prefix = "key_" + m.keyName() + ":";
                for (int i = 0; i < lines.length; i++) {
                    if (!lines[i].startsWith(prefix)) continue;
                    String rest = lines[i].substring(prefix.length());
                    int colon = rest.indexOf(':');
                    String key = colon < 0 ? rest : rest.substring(0, colon);
                    String modifiers = colon < 0 ? "" : rest.substring(colon);
                    if (key.equals(m.from())) {
                        lines[i] = prefix + m.to() + modifiers;
                        changed = true;
                        Log.info(m.why());
                    }
                }
                done.add(m.id());
            }
            for (Preset p : presets) {
                String[] updated = applyPreset(lines, p);
                if (updated != null) {
                    lines = updated;
                    changed = true;
                    Log.info(p.why());
                }
                done.add(p.id());
            }
            if (changed) {
                Files.write(options, String.join(nl, lines).getBytes(StandardCharsets.UTF_8));
            }
            writeDone(doneFile, done);
        } catch (Throwable t) {
            Log.warn("Key binding update failed, leaving options.txt alone: " + t);
        }
    }

    /** Returns the new options.txt lines, or null if the preset is missing or changes nothing. */
    private static String[] applyPreset(String[] lines, Preset p) throws java.io.IOException {
        Map<String, String> keys = new LinkedHashMap<>();
        try (InputStream in = KeyMigrations.class.getResourceAsStream(p.resource())) {
            if (in == null) {
                Log.warn("Key binding preset " + p.resource() + " is missing from the jar");
                return null;
            }
            for (String l : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\r?\n")) {
                String name = keyName(l.trim());
                if (name != null) keys.put(name, l.trim());
            }
        }
        if (keys.isEmpty()) return null;
        List<String> out = new ArrayList<>(Arrays.asList(lines));
        boolean changed = false;
        for (int i = 0; i < out.size(); i++) {
            String name = keyName(out.get(i));
            if (name == null || !keys.containsKey(name)) continue;
            String wanted = keys.remove(name);
            if (!out.get(i).equals(wanted)) {
                out.set(i, wanted);
                changed = true;
            }
        }
        if (!keys.isEmpty()) {
            // keys the player's options.txt doesn't have yet: add them before the trailing empty line
            int at = !out.isEmpty() && out.get(out.size() - 1).isEmpty() ? out.size() - 1 : out.size();
            out.addAll(at, keys.values());
            changed = true;
        }
        return changed ? out.toArray(new String[0]) : null;
    }

    /** "key_key.jump:key.keyboard.space" -> "key.jump"; null for any other line. */
    private static String keyName(String line) {
        if (!line.startsWith("key_")) return null;
        int colon = line.indexOf(':', 4);
        return colon <= 4 ? null : line.substring(4, colon);
    }

    private static void writeDone(Path doneFile, Set<String> done) throws java.io.IOException {
        Files.createDirectories(doneFile.getParent());
        Files.write(doneFile, (String.join("\n", done) + "\n").getBytes(StandardCharsets.UTF_8));
    }
}
