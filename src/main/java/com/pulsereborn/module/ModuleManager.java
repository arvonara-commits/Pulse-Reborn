package com.pulsereborn.module;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<ModuleEntry> MODULES = new ArrayList<>();
    static {
        add("FullBright", "Increase client-side gamma and restore the previous setting", ModuleCategory.VISUALS);
        add("Zoom", "Hold C to zoom the local camera", ModuleCategory.VISUALS);
        add("No View Bobbing", "Disable camera bobbing and restore the previous option when turned off", ModuleCategory.VISUALS);
        add("No Hurt Camera", "Disable the camera tilt caused by taking damage", ModuleCategory.VISUALS);
        add("Crosshair Dot", "Draw a small purple dot at the screen center", ModuleCategory.VISUALS);
        

        add("Array List", "Show enabled module names", ModuleCategory.HUD);
        add("Target HUD", "Show the targeted living entity health and distance", ModuleCategory.HUD);
        add("Attack Indicator", "Display the current attack cooldown and readiness", ModuleCategory.HUD);
        add("Keystrokes", "Display live WASD, jump and sneak key states", ModuleCategory.HUD);
        add("Status Effects", "Display active potion effects, amplifier and remaining duration", ModuleCategory.HUD);
        add("Entity Counter", "Count nearby players, hostile mobs and passive mobs", ModuleCategory.HUD);
        add("Watermark", "Show Pulse Reborn branding", ModuleCategory.HUD);
        add("Coordinates", "Display player coordinates", ModuleCategory.HUD);
        add("FPS Counter", "Display frames per second", ModuleCategory.HUD);
        add("Clock", "Display local play-session clock", ModuleCategory.HUD);
        add("Direction", "Display the direction you are facing", ModuleCategory.HUD);
        add("Biome", "Display the current biome name", ModuleCategory.HUD);
        add("Day Counter", "Display the current in-game day number", ModuleCategory.HUD);
        add("Chunk Coordinates", "Display current chunk X and Z", ModuleCategory.HUD);
        add("Portal Coordinates", "Convert coordinates between Overworld and Nether", ModuleCategory.HUD);
        add("Dimension", "Display the current dimension identifier", ModuleCategory.HUD);
        add("Light Level", "Display local block light level", ModuleCategory.HUD);
        add("World Time", "Display the current in-game world time", ModuleCategory.HUD);
        add("Totem Counter", "Count totems in inventory and offhand", ModuleCategory.HUD);
        add("Totem Warning", "Warn when health is critical and no totem is equipped", ModuleCategory.HUD);
        add("Held Item", "Display held item name, stack count and durability", ModuleCategory.HUD);
        add("Offhand Item", "Display offhand item name, stack count and durability", ModuleCategory.HUD);
        add("Arrow Counter", "Count arrows in the inventory", ModuleCategory.HUD);
        add("Rocket Counter", "Count firework rockets in the inventory", ModuleCategory.HUD);
        add("Health", "Display current health and absorption", ModuleCategory.HUD);
        add("Food Level", "Display hunger and saturation", ModuleCategory.HUD);
        add("XP Level", "Display experience level and progress", ModuleCategory.HUD);
        add("Ping", "Display server connection latency", ModuleCategory.HUD);
        add("Armor Status", "Display remaining durability of equipped armor", ModuleCategory.HUD);
        add("Durability Warning", "Warn when equipped armor reaches the configured durability threshold", ModuleCategory.HUD);
        add("Armor Warning", "Show which armor slots are empty", ModuleCategory.HUD);
        add("Speedometer", "Display horizontal movement speed in km/h", ModuleCategory.HUD);
        add("Low Health Alert", "Show a warning when effective health is critical", ModuleCategory.HUD);
        add("Food Warning", "Warn when hunger is critically low", ModuleCategory.HUD);
        add("Elytra Warning", "Warn when equipped elytra durability is low", ModuleCategory.HUD);
        add("Held Item Warning", "Warn when the held damageable item is nearly broken", ModuleCategory.HUD);
        add("CPS Counter", "Track left and right clicks per second", ModuleCategory.HUD);
        add("Session Timer", "Display elapsed time since the client started", ModuleCategory.HUD);

        add("Toggle Sprint", "Auto-sprint while moving forward", ModuleCategory.MOVEMENT);
        add("Auto Walk", "Hold forward while enabled; physical forward input still works", ModuleCategory.MOVEMENT);
        add("Auto Jump", "Automatically jump while moving forward", ModuleCategory.MOVEMENT);
        add("Motion View", "Display movement information", ModuleCategory.MOVEMENT);


        add("Copy Coordinates", "Copy your current XYZ coordinates to the clipboard", ModuleCategory.MISC);
        add("Auto Tool", "Select the fastest hotbar tool while mining blocks", ModuleCategory.MISC);
        add("Auto Eat", "Eat from the hotbar when hunger reaches the configured level", ModuleCategory.MISC);
        add("Auto Refill", "Replace hotbar stacks at or below the configured count", ModuleCategory.MISC);
        add("Auto Swap", "Swap offhand totem with a named sphere or talisman using its keybind", ModuleCategory.MISC);
        add("Auto Totem", "Equip a carried totem in the offhand at the configured health threshold", ModuleCategory.COMBAT);
        add("Auto Armor", "Equip armor from inventory into empty armor slots", ModuleCategory.COMBAT);
        add("Auto Shield", "Equip the most durable carried shield into an empty offhand", ModuleCategory.COMBAT);
        add("Notifications", "Show animated client notifications", ModuleCategory.HUD);
        add("HUD Backgrounds", "Show subtle panels behind HUD widgets", ModuleCategory.HUD);
        add("HUD Bars", "Show progress bars for health, hunger and experience", ModuleCategory.HUD);
        add("Quick Marker Display", "Show temporary G-key marker with distance and countdown", ModuleCategory.HUD);
        add("Friends HUD", "Show online friends in the HUD", ModuleCategory.HUD);
        add("Waypoint HUD", "Show the nearest saved marker and distance", ModuleCategory.HUD);

        add("Compact Mode", "Use a more compact module list", ModuleCategory.SETTINGS);
    }

    private ModuleManager() {}
    private static void add(String name, String description, ModuleCategory category) {
        MODULES.add(new ModuleEntry(name, description, category));
    }
    public static List<ModuleEntry> all() { return List.copyOf(MODULES); }
    public static List<ModuleEntry> byCategory(ModuleCategory category) {
        return MODULES.stream().filter(m -> m.category() == category).toList();
    }
}
