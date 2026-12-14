package com.celestered.serverfixes;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** config/celeste_server_fixes.json, written with defaults on first start. Restart to apply changes. */
public final class ServerFixesConfig {
    /** Seconds of fan airflow it takes to evaporate one full block of water (or turn a water catalyst back to empty). 0 = never. */
    public static int fanWaterLifetimeSeconds = 300;
    /** Water-holding fan catalyst blocks and what they turn into once their water has evaporated. */
    public static Map<String, String> evaporatesInto = new LinkedHashMap<>();
    /** Dripstone filling a cauldron uses up the water/lava source above it (water: 1 in 3 drips on average = 1 source per full cauldron). */
    public static boolean dripstoneConsumesSource = true;

    /** New players start on the welcome island (dimension celeste:welcome) and enter the world by jumping off. */
    public static boolean welcomeEnabled = true;
    /** Where new players appear on the island. */
    public static double welcomeX = 0.5, welcomeY = -100.0, welcomeZ = 0.5;
    public static float welcomeYaw = 0.0f;
    /** Falling below this y in the welcome dimension drops the player into the world. */
    public static int welcomeTriggerY = -125;
    /** Origin layer that is randomized, and the origins the roll picks from. New players join as joinOrigin. */
    public static String originLayer = "origins:origin";
    public static String joinOrigin = "origins:human";
    public static List<String> originChoices = new ArrayList<>(List.of(
            "origins:arachnid", "origins:avian", "origins:buzzborne", "origins:elytrian",
            "origins:feline", "origins:merling", "origins:slimekin"));
    /** Never rolled, even if listed in originChoices (an older config file may still list them). */
    public static List<String> originBlacklist = new ArrayList<>(List.of("origins:shulk", "origins:blazeborn"));
    /** /reroll uses after the first (free) roll, and how long after the first join they can be used. */
    public static int originRerolls = 3;
    public static int rerollHours = 72;
    /** Class layer: /reroll class opens its picker again, classRerolls times within the same window. */
    public static String classLayer = "origins-classes:class";
    public static int classRerolls = 3;

    static {
        evaporatesInto.put("create_connected:fan_splashing_catalyst", "create_connected:empty_fan_catalyst");
        evaporatesInto.put("dndesires:splashing_sail", "create:sail_frame");
        load();
    }

    private ServerFixesConfig() {}

    public static void init() {}

    private static void load() {
        Path file = Paths.get("config", "celeste_server_fixes.json");
        Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
        try {
            if (Files.exists(file)) {
                JsonObject o = gson.fromJson(Files.readString(file), JsonObject.class);
                if (o.has("fanWaterLifetimeSeconds")) fanWaterLifetimeSeconds = Math.max(0, o.get("fanWaterLifetimeSeconds").getAsInt());
                if (o.has("dripstoneConsumesSource")) dripstoneConsumesSource = o.get("dripstoneConsumesSource").getAsBoolean();
                if (o.has("welcomeEnabled")) welcomeEnabled = o.get("welcomeEnabled").getAsBoolean();
                if (o.has("welcomeSpawn")) {
                    JsonObject s = o.getAsJsonObject("welcomeSpawn");
                    welcomeX = s.get("x").getAsDouble(); welcomeY = s.get("y").getAsDouble(); welcomeZ = s.get("z").getAsDouble();
                    if (s.has("yaw")) welcomeYaw = s.get("yaw").getAsFloat();
                }
                if (o.has("welcomeTriggerY")) welcomeTriggerY = o.get("welcomeTriggerY").getAsInt();
                if (o.has("originLayer")) originLayer = o.get("originLayer").getAsString();
                if (o.has("joinOrigin")) joinOrigin = o.get("joinOrigin").getAsString();
                if (o.has("originChoices")) {
                    List<String> l = new ArrayList<>();
                    o.getAsJsonArray("originChoices").forEach(e -> l.add(e.getAsString()));
                    if (!l.isEmpty()) originChoices = l;
                }
                if (o.has("originBlacklist")) {
                    List<String> l = new ArrayList<>();
                    o.getAsJsonArray("originBlacklist").forEach(e -> l.add(e.getAsString()));
                    originBlacklist = l;
                }
                originChoices.removeAll(originBlacklist);
                if (o.has("originRerolls")) originRerolls = Math.max(0, o.get("originRerolls").getAsInt());
                if (o.has("rerollHours")) rerollHours = Math.max(0, o.get("rerollHours").getAsInt());
                if (o.has("classLayer")) classLayer = o.get("classLayer").getAsString();
                if (o.has("classRerolls")) classRerolls = Math.max(0, o.get("classRerolls").getAsInt());
                if (o.has("evaporatesInto")) {
                    Map<String, String> m = new LinkedHashMap<>();
                    o.getAsJsonObject("evaporatesInto").entrySet().forEach(e -> m.put(e.getKey(), e.getValue().getAsString()));
                    evaporatesInto = m;
                }
            }
            JsonObject out = new JsonObject();
            out.addProperty("_comment", "Celeste Server Fixes. fanWaterLifetimeSeconds: fan airflow time to evaporate one full water block (0 = off). evaporatesInto: water fan catalysts -> block they become when dry. dripstoneConsumesSource: dripstone cauldron filling uses up the source above.");
            out.addProperty("fanWaterLifetimeSeconds", fanWaterLifetimeSeconds);
            JsonObject m = new JsonObject();
            evaporatesInto.forEach(m::addProperty);
            out.add("evaporatesInto", m);
            out.addProperty("dripstoneConsumesSource", dripstoneConsumesSource);
            out.addProperty("_comment_welcome", "welcomeEnabled: new players start on the welcome island (celeste:welcome) and enter the world by jumping off. They join as joinOrigin (no species screen, the class screen still opens), get a random origin from originChoices (never one in originBlacklist) when they land, and within rerollHours of their first join can /reroll origin originRerolls times (never an origin they already rolled) and /reroll class classRerolls times (opens the classLayer picker).");
            out.addProperty("welcomeEnabled", welcomeEnabled);
            JsonObject s = new JsonObject();
            s.addProperty("x", welcomeX); s.addProperty("y", welcomeY); s.addProperty("z", welcomeZ); s.addProperty("yaw", welcomeYaw);
            out.add("welcomeSpawn", s);
            out.addProperty("welcomeTriggerY", welcomeTriggerY);
            out.addProperty("originLayer", originLayer);
            out.addProperty("joinOrigin", joinOrigin);
            com.google.gson.JsonArray ch = new com.google.gson.JsonArray();
            originChoices.forEach(ch::add);
            out.add("originChoices", ch);
            com.google.gson.JsonArray bl = new com.google.gson.JsonArray();
            originBlacklist.forEach(bl::add);
            out.add("originBlacklist", bl);
            out.addProperty("originRerolls", originRerolls);
            out.addProperty("rerollHours", rerollHours);
            out.addProperty("classLayer", classLayer);
            out.addProperty("classRerolls", classRerolls);
            Files.createDirectories(file.getParent());
            Files.writeString(file, gson.toJson(out));
        } catch (IOException | RuntimeException e) {
            System.err.println("[celeste_server_fixes] could not read/write " + file + ": " + e);
        }
    }
}
