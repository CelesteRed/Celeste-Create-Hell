package com.celestered.earlyfixes;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;

/**
 * Too little memory is the most common cause of low FPS and stutter in a pack this size: the
 * garbage collector runs all the time. The pack can't set memory (the Modrinth App owns -Xmx and
 * its value always wins), and a warning in the log is never read, so on Windows we show a small
 * native message box that says how to fix it.
 * <p>
 * The box is a separate PowerShell process, started and forgotten: it never blocks or delays the
 * launch, and nothing here can throw. It shows only when raising the slider would actually help
 * (the PC has the RAM for it), and at most once a week per memory setting.
 */
final class MemoryWarning {
    private static final long GIB = 1024L * 1024L * 1024L;
    /** Below this heap the pack stutters (it needs about 8 GB). */
    private static final long MIN_HEAP = 6L * GIB;
    /** Only nag when the PC could give 8 GB and still leave Windows enough. */
    private static final long MIN_RAM = 12L * GIB;
    private static final Duration REPEAT = Duration.ofDays(7);
    private static final String MARKER = "memory-warning.txt";

    private MemoryWarning() {
    }

    static void maybeShow(long heap, long ram) {
        try {
            if (heap <= 0 || heap >= MIN_HEAP || ram < MIN_RAM) return;
            if (!System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) return;

            Path marker = Settings.dataDir().resolve(MARKER);
            String key = Long.toString(heap / (64L * 1024L * 1024L));
            if (Files.isRegularFile(marker)) {
                String last = new String(Files.readAllBytes(marker), StandardCharsets.UTF_8).trim();
                Instant shown = Files.getLastModifiedTime(marker).toInstant();
                if (last.equals(key) && shown.plus(REPEAT).isAfter(Instant.now())) return;
            }

            String gb = String.format(Locale.ROOT, "%.1f", heap / (double) GIB);
            String text = "Minecraft only has " + gb + " GB of memory. Celeste Create Hell needs about 8 GB, "
                + "and too little memory causes low FPS and stutter.`n`n"
                + "To fix it in the Modrinth App: open this instance, click the three dots (or Settings), "
                + "go to Java and memory, set Memory to 8192 MB, and start the game again.`n`n"
                + "(This message shows at most once a week. Turn it off with memoryWarning=false in "
                + "config/celeste-early-fixes.properties.)";
            // DefaultDesktopOnly keeps the box in front of the game's loading window.
            String script = "Add-Type -AssemblyName PresentationFramework; "
                + "[void][System.Windows.MessageBox]::Show(\"" + text + "\", 'Celeste Create Hell: not enough memory', "
                + "'OK', 'Warning', 'OK', 'DefaultDesktopOnly')";
            // -EncodedCommand (UTF-16LE base64) avoids Windows command-line quoting entirely.
            String encoded = Base64.getEncoder().encodeToString(script.getBytes(StandardCharsets.UTF_16LE));
            new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-WindowStyle", "Hidden",
                "-EncodedCommand", encoded)
                .redirectErrorStream(true)
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .start();

            Files.createDirectories(marker.getParent());
            Files.write(marker, key.getBytes(StandardCharsets.UTF_8));
            Log.info("Showed the low-memory message (" + gb + " GB heap)");
        } catch (Throwable t) {
            Log.warn("Could not show the low-memory message: " + t);
        }
    }
}
