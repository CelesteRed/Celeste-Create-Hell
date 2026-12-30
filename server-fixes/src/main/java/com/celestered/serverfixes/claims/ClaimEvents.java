package com.celestered.serverfixes.claims;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** What lives in a claim: hostile mobs can't grief there, and strangers and explosions can't hurt animals, villagers and displays. */
public final class ClaimEvents {
    private ClaimEvents() {}

    private static boolean hostile(Entity e) {
        return e instanceof Enemy || e.getType().getCategory() == MobCategory.MONSTER;
    }

    @SubscribeEvent
    public static void onMobGriefing(EntityMobGriefingEvent event) {
        Entity mob = event.getEntity();
        if (mob == null || mob.level().isClientSide || !hostile(mob) || !ClaimGuard.on()) return;
        if (FtbClaims.mobGriefingBlocked(mob.level(), mob.blockPosition())) event.setCanGrief(false);
    }

    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim instanceof Player || hostile(victim)) return;
        if (event.getSource().getEntity() instanceof ServerPlayer attacker && ClaimGuard.entity(attacker, victim.blockPosition(), victim)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide || !ClaimGuard.on()) return;
        event.getAffectedEntities().removeIf(e -> (e instanceof HangingEntity || e instanceof ArmorStand || e instanceof LivingEntity && !(e instanceof Player) && !hostile(e))
                && FtbClaims.explosionsBlocked(event.getLevel(), e.blockPosition()));
    }
}
