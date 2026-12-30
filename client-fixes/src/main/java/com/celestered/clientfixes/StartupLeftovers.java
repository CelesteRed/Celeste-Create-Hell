package com.celestered.clientfixes;

import com.celestered.clientfixes.mixin.ModelBakeryAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.model.ModelBakery;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.ModFileScanData;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Frees data that is only needed while the game loads but stays referenced for the whole session.
 * <ul>
 * <li><b>Athena</b> (bundled in The Bumblezone) keeps every parsed block state JSON reachable through a static
 *     getter until the next resource reload. AllTheLeaks fixes this only for versions before 4.0.6, the one we ship.</li>
 * <li><b>ModelBakery</b>: NeoForge keeps the last one in {@code ModelManager}, with every unbaked model still in it. The
 *     baked models the game draws live in other maps, which are left alone.</li>
 * <li><b>Mod scan data</b>: FML keeps every annotation of every mod class. Mods look up their own plugin annotations in
 *     it, so only compiler and Mixin annotations go, which nothing looks up. NeoForge walks the same sets on a network
 *     thread while a world or server is being joined, so this never runs during a join.</li>
 * </ul>
 */
final class StartupLeftovers {
    /** Ticks without a loading screen before the bakery is emptied, so late model listeners are done with it. */
    private static final int SETTLE_TICKS = 100;

    private static final List<String> UNUSED_ANNOTATIONS = List.of(
        "Lorg/spongepowered/asm/", "Lcom/llamalad7/mixinextras/", "Lorg/jetbrains/", "Lorg/intellij/", "Lkotlin/",
        "Ljavax/annotation/", "Lorg/checkerframework/", "Lcom/google/errorprone/", "Lorg/jspecify/", "Ljava/lang/");

    private final ClientFixesConfig config;
    private ModelBakery finished;
    private int settled;
    private boolean scanDataDone;

    StartupLeftovers(ClientFixesConfig config) {
        this.config = config;
        this.scanDataDone = !config.trimScanData();
    }

    /** End of a resource reload, on the render thread. Athena reads its JSON while models load, so it's done by now. */
    void modelsBaked(ModelBakery bakery) {
        if (config.clearAthenaJson() && ModList.get().isLoaded("athena")) clearAthena();
        if (config.clearModelWorkspace()) finished = bakery;
        settled = 0;
    }

    void tick() {
        if (finished == null && scanDataDone) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getOverlay() != null) {
            settled = 0;
            return;
        }
        settled++;
        if (!scanDataDone && notJoining(minecraft)) {
            scanDataDone = true;
            trimScanData();
        }
        if (settled < SETTLE_TICKS) return;
        if (finished != null) {
            ModelBakery bakery = finished;
            finished = null;
            clearBakery(bakery);
        }
    }

    /** Joins start on this thread and leave the title screen first, so on the title screen none can be under way. */
    private boolean notJoining(Minecraft minecraft) {
        if (minecraft.level != null) return settled >= SETTLE_TICKS;
        return minecraft.screen instanceof TitleScreen && minecraft.getSingleplayerServer() == null;
    }

    /** {@code setGetter(null)} puts back Athena's own empty default; the next reload sets the getter before it's read. */
    private static void clearAthena() {
        try {
            Class.forName("earth.terrarium.athena.impl.loading.AthenaResourceLoader")
                .getMethod("setGetter", Function.class).invoke(null, (Object) null);
            ClientFixesMod.LOG.info("Freed the block state JSON Athena kept after loading");
        } catch (Throwable t) {
            ClientFixesMod.LOG.warn("Couldn't clear Athena's block state JSON", t);
        }
    }

    private static void clearBakery(ModelBakery bakery) {
        try {
            ModelBakeryAccessor maps = (ModelBakeryAccessor) bakery;
            int unbaked = maps.celeste$unbakedCache().size();
            int baked = maps.celeste$bakedCache().size();
            maps.celeste$unbakedCache().clear();
            maps.celeste$bakedCache().clear();
            maps.celeste$topLevelModels().clear();
            maps.celeste$setModelResources(Map.of());
            ClientFixesMod.LOG.info("Freed the model loading workspace ({} unbaked models, {} bake cache entries)", unbaked, baked);
        } catch (Throwable t) {
            ClientFixesMod.LOG.warn("Couldn't clear the model loading workspace", t);
        }
    }

    private static void trimScanData() {
        try {
            // Its static initializer reads the scan data once and keeps the result. Failing there breaks every join until
            // the game is restarted, so it goes first; if another thread is in it already, this waits for that thread.
            Class.forName("net.neoforged.neoforge.network.configuration.CheckExtensibleEnums");
            int before = 0;
            int removed = 0;
            for (ModFileScanData scan : ModList.get().getAllScanData()) {
                int size = scan.getAnnotations().size();
                scan.getAnnotations().removeIf(a -> unused(a.annotationType().getDescriptor()));
                before += size;
                removed += size - scan.getAnnotations().size();
            }
            ClientFixesMod.LOG.info("Freed {} of {} mod annotation records", removed, before);
        } catch (Throwable t) {
            ClientFixesMod.LOG.warn("Couldn't trim the mod scan data", t);
        }
    }

    private static boolean unused(String descriptor) {
        for (String prefix : UNUSED_ANNOTATIONS) {
            if (descriptor.startsWith(prefix)) return true;
        }
        return false;
    }
}
