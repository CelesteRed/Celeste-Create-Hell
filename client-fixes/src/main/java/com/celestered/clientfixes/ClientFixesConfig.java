package com.celestered.clientfixes;

import net.neoforged.fml.loading.FMLPaths;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** {@code config/celeste-client-fixes.properties}: one switch per cleanup, all on by default. */
record ClientFixesConfig(boolean clearAthenaJson, boolean clearModelWorkspace, boolean trimScanData) {

    static ClientFixesConfig load() {
        Path file = FMLPaths.CONFIGDIR.get().resolve("celeste-client-fixes.properties");
        Properties saved = new Properties();
        try {
            if (Files.exists(file)) {
                try (Reader in = Files.newBufferedReader(file)) {
                    saved.load(in);
                }
            } else {
                Properties defaults = new Properties();
                defaults.setProperty("clearAthenaJson", "true");
                defaults.setProperty("clearModelWorkspace", "true");
                defaults.setProperty("trimScanData", "true");
                try (Writer out = Files.newBufferedWriter(file)) {
                    defaults.store(out, "Celeste Client Fixes: frees memory the game only needs while loading. Set to false to turn one off.");
                }
            }
        } catch (Exception e) {
            ClientFixesMod.LOG.warn("Couldn't read {}, using the defaults", file, e);
        }
        return new ClientFixesConfig(on(saved, "clearAthenaJson"), on(saved, "clearModelWorkspace"), on(saved, "trimScanData"));
    }

    private static boolean on(Properties p, String key) {
        return !"false".equalsIgnoreCase(p.getProperty(key, "true").trim());
    }
}
