package com.celestered.clientfixes;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client-only memory fixes for Celeste Create Hell. See {@link StartupLeftovers} and the mixins. */
@Mod(value = ClientFixesMod.ID, dist = Dist.CLIENT)
public final class ClientFixesMod {
    public static final String ID = "celeste_client_fixes";
    static final Logger LOG = LoggerFactory.getLogger("Celeste Client Fixes");

    public ClientFixesMod(IEventBus modBus) {
        ClientFixesConfig config = ClientFixesConfig.load();
        StartupLeftovers leftovers = new StartupLeftovers(config);
        modBus.addListener((ModelEvent.BakingCompleted event) -> leftovers.modelsBaked(event.getModelBakery()));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> leftovers.tick());
    }
}
