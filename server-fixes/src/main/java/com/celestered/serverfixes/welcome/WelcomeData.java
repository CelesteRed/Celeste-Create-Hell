package com.celestered.serverfixes.welcome;

import com.celestered.serverfixes.ServerFixesConfig;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Per-player welcome / origin-roll state, saved in world/data/celeste_welcome.dat (survives deaths and relogs). */
public final class WelcomeData extends SavedData {
    public static final class Entry {
        /** Epoch millis of the first join; 0 for players who were here before the welcome island existed. */
        public long firstJoin;
        /** Has jumped off the welcome island (or never needed to). */
        public boolean landed;
        /** /reroll uses left. */
        public int rerolls;
        /** Origin from the last roll. */
        public String origin = "";
        /** Every origin this player has rolled, so /reroll origin never gives one of them again. */
        public List<String> rolled = new ArrayList<>();
        /** /reroll class uses left. */
        public int classRerolls;
        /** /reroll class opened the class picker; announce the result once they've picked. */
        public boolean awaitingClass;
        /** "Your reroll window has closed" was shown. */
        public boolean closedNotice;
    }

    private final Map<UUID, Entry> players = new HashMap<>();
    private boolean islandPlaced;

    public static WelcomeData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(WelcomeData::new, WelcomeData::load, null), "celeste_welcome");
    }

    public Entry entry(UUID id) { return players.get(id); }

    public Entry create(UUID id) {
        Entry e = new Entry();
        players.put(id, e);
        setDirty();
        return e;
    }

    public boolean islandPlaced() { return islandPlaced; }

    public void markIslandPlaced() { islandPlaced = true; setDirty(); }

    private static WelcomeData load(CompoundTag tag, HolderLookup.Provider lookup) {
        WelcomeData d = new WelcomeData();
        d.islandPlaced = tag.getBoolean("islandPlaced");
        CompoundTag p = tag.getCompound("players");
        for (String key : p.getAllKeys()) {
            CompoundTag t = p.getCompound(key);
            Entry e = new Entry();
            e.firstJoin = t.getLong("firstJoin");
            e.landed = t.getBoolean("landed");
            e.rerolls = t.getInt("rerolls");
            e.origin = t.getString("origin");
            e.closedNotice = t.getBoolean("closedNotice");
            // Saves from before class rerolls existed: new players (with a reroll window) get them too.
            e.classRerolls = t.contains("classRerolls") ? t.getInt("classRerolls")
                    : (e.firstJoin > 0 ? ServerFixesConfig.classRerolls : 0);
            e.awaitingClass = t.getBoolean("awaitingClass");
            for (Tag r : t.getList("rolled", Tag.TAG_STRING)) e.rolled.add(r.getAsString());
            if (e.rolled.isEmpty() && !e.origin.isEmpty()) e.rolled.add(e.origin);
            try {
                d.players.put(UUID.fromString(key), e);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
        tag.putBoolean("islandPlaced", islandPlaced);
        CompoundTag p = new CompoundTag();
        players.forEach((id, e) -> {
            CompoundTag t = new CompoundTag();
            t.putLong("firstJoin", e.firstJoin);
            t.putBoolean("landed", e.landed);
            t.putInt("rerolls", e.rerolls);
            t.putString("origin", e.origin);
            t.putBoolean("closedNotice", e.closedNotice);
            t.putInt("classRerolls", e.classRerolls);
            t.putBoolean("awaitingClass", e.awaitingClass);
            ListTag rolled = new ListTag();
            e.rolled.forEach(r -> rolled.add(StringTag.valueOf(r)));
            t.put("rolled", rolled);
            p.put(id.toString(), t);
        });
        tag.put("players", p);
        return tag;
    }
}
