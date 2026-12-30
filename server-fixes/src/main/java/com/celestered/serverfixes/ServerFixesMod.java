package com.celestered.serverfixes;

import com.celestered.serverfixes.claims.ClaimEvents;
import com.celestered.serverfixes.welcome.OceanSpawn;
import com.celestered.serverfixes.welcome.OriginRolls;
import com.celestered.serverfixes.welcome.Welcome;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

/** Entry point. The mixins need no setup; the welcome island and origin rolls are event handlers. */
@Mod(ServerFixesMod.MODID)
public final class ServerFixesMod {
    public static final String MODID = "celeste_server_fixes";

    public ServerFixesMod(IEventBus modBus) {
        ServerFixesConfig.init();
        NeoForge.EVENT_BUS.register(Welcome.class);
        NeoForge.EVENT_BUS.register(OriginRolls.class);
        NeoForge.EVENT_BUS.register(OceanSpawn.class);
        NeoForge.EVENT_BUS.register(ImprovedMobsTagFix.class);
        NeoForge.EVENT_BUS.register(ClaimEvents.class);
    }
}
