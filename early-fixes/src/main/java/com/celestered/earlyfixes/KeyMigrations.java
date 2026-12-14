package com.celestered.earlyfixes;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * One-time key binding changes for existing players. Key bindings live in the player's own
 * options.txt, which pack updates never touch, and Default Options only changes keys a player has
 * never had saved. So we edit options.txt here, before Minecraft reads it.
 * <p>
 * Each change runs at most once per instance (ids are remembered in config/celeste-early-fixes/
 * key-migrations.txt), and only when the key is still on the old value, so a player who binds it
 * again later keeps their choice. Nothing here can throw.
 */
final class KeyMigrations {
    private record Migration(String id, String keyName, String from, String to, String why) {}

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
            if (todo.isEmpty()) return;
            if (!Files.isRegularFile(options)) {
                // New install: Default Options' keybindings.txt sets these keys; nothing to migrate.
                for (Migration m : todo) done.add(m.id());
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
            if (changed) {
                Files.write(options, String.join(nl, lines).getBytes(StandardCharsets.UTF_8));
            }
            writeDone(doneFile, done);
        } catch (Throwable t) {
            Log.warn("Key binding update failed, leaving options.txt alone: " + t);
        }
    }

    private static void writeDone(Path doneFile, Set<String> done) throws java.io.IOException {
        Files.createDirectories(doneFile.getParent());
        Files.write(doneFile, (String.join("\n", done) + "\n").getBytes(StandardCharsets.UTF_8));
    }
}
