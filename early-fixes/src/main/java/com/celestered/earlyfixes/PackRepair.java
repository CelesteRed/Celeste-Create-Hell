package com.celestered.earlyfixes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Makes unsup put back pack files that it thinks are installed but that are missing from disk.
 * <p>
 * unsup only downloads files whose hash changed between pack versions; it never checks that the files it
 * installed earlier are still there. Updating the instance in the Modrinth App (for example from the full
 * .mrpack to the Modrinth-listed one) deletes every file the old .mrpack brought as an override, including
 * the self-hosted jars Lumen Rigs, Neon Glowsticks and Living Wind. unsup's state still lists them, so they
 * never came back and the server refused the player with a mod mismatch.
 * <p>
 * Here we drop the missing files from {@code .unsup-state.json} and clear its index hash. unsup, which runs
 * in the restarted game right after this, then sees an update, treats those files as new and downloads them
 * again in the same launch. Runs only in the first process (before unsup), and nothing here can throw.
 */
final class PackRepair {
    private static final String STATE_FILE = ".unsup-state.json";
    /** Any value that is not a real index hash makes unsup compare the whole pack again. */
    private static final String FORCE_CHECK = "celeste-early-fixes:repair";

    private PackRepair() {
    }

    static void apply() {
        try {
            run(Settings.gameDir());
        } catch (Throwable t) {
            Log.warn("Pack file check failed: " + t);
        }
    }

    /** Returns the files that were missing (for tests). */
    @SuppressWarnings("unchecked")
    static List<String> run(Path gameDir) throws IOException {
        List<String> missing = new ArrayList<>();
        Path stateFile = gameDir.resolve(STATE_FILE);
        if (!Files.isRegularFile(stateFile)) return missing; // first install: unsup downloads everything anyway

        Object root = Json.parse(Files.readString(stateFile, StandardCharsets.UTF_8));
        if (!(root instanceof Map<?, ?> rootMap) || !(rootMap.get("packwiz") instanceof Map<?, ?> pwRaw)) return missing;
        Map<String, Object> packwiz = (Map<String, Object>) pwRaw;
        if (!(packwiz.get("lastState") instanceof Map<?, ?> lastRaw)) return missing;
        Map<String, Object> lastState = (Map<String, Object>) lastRaw;

        Path base = gameDir.toAbsolutePath().normalize();
        for (Iterator<Map.Entry<String, Object>> it = lastState.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<String, Object> e = it.next();
            if (!(e.getValue() instanceof String hash) || hash.isBlank()) continue; // not an installed file
            Path file = base.resolve(e.getKey()).normalize();
            if (!file.startsWith(base) || Files.exists(file)) continue;
            missing.add(e.getKey());
            it.remove();
        }
        if (missing.isEmpty()) return missing;

        // Files that come from a .pw.toml (Modrinth/CurseForge downloads): forget the metafile too, so unsup
        // resolves it again instead of assuming the jar it points to is already in place.
        if (packwiz.get("metafileFiles") instanceof Map<?, ?> filesRaw) {
            Map<String, Object> metafileFiles = (Map<String, Object>) filesRaw;
            Map<String, Object> metafileState = packwiz.get("metafileState") instanceof Map<?, ?> m
                    ? (Map<String, Object>) m : new LinkedHashMap<>();
            for (Iterator<Map.Entry<String, Object>> it = metafileFiles.entrySet().iterator(); it.hasNext(); ) {
                Map.Entry<String, Object> e = it.next();
                if (missing.contains(String.valueOf(e.getValue()))) {
                    metafileState.remove(e.getKey());
                    it.remove();
                }
            }
        }
        packwiz.put("lastIndexHash", FORCE_CHECK);

        Path tmp = stateFile.resolveSibling(STATE_FILE + ".tmp");
        Files.copy(stateFile, stateFile.resolveSibling(STATE_FILE + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        Files.writeString(tmp, Json.write(root), StandardCharsets.UTF_8);
        Files.move(tmp, stateFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        Log.info("Missing pack files, unsup will download them again now: " + String.join(", ", missing));
        return missing;
    }

    /** Just enough JSON for unsup's state file: objects keep their order, numbers are kept as written. */
    static final class Json {
        private final String s;
        private int i;

        private Json(String s) {
            this.s = s;
        }

        static Object parse(String text) {
            Json p = new Json(text);
            Object v = p.value();
            p.ws();
            if (p.i != p.s.length()) throw p.error("trailing data");
            return v;
        }

        static String write(Object v) {
            StringBuilder sb = new StringBuilder();
            write(sb, v);
            return sb.toString();
        }

        private Object value() {
            ws();
            if (i >= s.length()) throw error("unexpected end");
            char c = s.charAt(i);
            switch (c) {
                case '{': {
                    i++;
                    Map<String, Object> m = new LinkedHashMap<>();
                    ws();
                    if (peek('}')) return m;
                    do {
                        ws();
                        String k = string();
                        ws();
                        expect(':');
                        m.put(k, value());
                        ws();
                    } while (peek(','));
                    expect('}');
                    return m;
                }
                case '[': {
                    i++;
                    List<Object> l = new ArrayList<>();
                    ws();
                    if (peek(']')) return l;
                    do {
                        l.add(value());
                        ws();
                    } while (peek(','));
                    expect(']');
                    return l;
                }
                case '"':
                    return string();
                default: {
                    int start = i;
                    while (i < s.length() && "{}[],: \t\r\n\"".indexOf(s.charAt(i)) < 0) i++;
                    if (start == i) throw error("unexpected '" + c + "'");
                    return new Raw(s.substring(start, i)); // number, true, false or null
                }
            }
        }

        private String string() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (true) {
                if (i >= s.length()) throw error("unterminated string");
                char c = s.charAt(i++);
                if (c == '"') return sb.toString();
                if (c != '\\') {
                    sb.append(c);
                    continue;
                }
                char e = s.charAt(i++);
                switch (e) {
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> {
                        sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                        i += 4;
                    }
                    default -> sb.append(e); // \" \\ \/
                }
            }
        }

        private void ws() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
        }

        private boolean peek(char c) {
            if (i < s.length() && s.charAt(i) == c) {
                i++;
                return true;
            }
            return false;
        }

        private void expect(char c) {
            if (!peek(c)) throw error("expected '" + c + "'");
        }

        private IllegalArgumentException error(String what) {
            return new IllegalArgumentException("bad JSON at " + i + ": " + what);
        }

        private static void write(StringBuilder sb, Object v) {
            if (v instanceof Map<?, ?> m) {
                sb.append('{');
                boolean first = true;
                for (Map.Entry<?, ?> e : m.entrySet()) {
                    if (!first) sb.append(',');
                    first = false;
                    quote(sb, String.valueOf(e.getKey()));
                    sb.append(':');
                    write(sb, e.getValue());
                }
                sb.append('}');
            } else if (v instanceof List<?> l) {
                sb.append('[');
                for (int k = 0; k < l.size(); k++) {
                    if (k > 0) sb.append(',');
                    write(sb, l.get(k));
                }
                sb.append(']');
            } else if (v instanceof Raw r) {
                sb.append(r.text);
            } else {
                quote(sb, String.valueOf(v));
            }
        }

        private static void quote(StringBuilder sb, String str) {
            sb.append('"');
            for (int k = 0; k < str.length(); k++) {
                char c = str.charAt(k);
                switch (c) {
                    case '"' -> sb.append("\\\"");
                    case '\\' -> sb.append("\\\\");
                    case '\n' -> sb.append("\\n");
                    case '\r' -> sb.append("\\r");
                    case '\t' -> sb.append("\\t");
                    default -> {
                        if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                        else sb.append(c);
                    }
                }
            }
            sb.append('"');
        }

        private record Raw(String text) {
        }
    }
}
