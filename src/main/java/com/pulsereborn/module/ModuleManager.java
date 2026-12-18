package com.pulsereborn.module;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<ModuleEntry> MODULES = new ArrayList<>();
    static {
        add("Fog", "Planned: fog display option (not implemented)", ModuleCategory.VISUALS);
        add("World Color", "Planned: world color effect (not implemented)", ModuleCategory.VISUALS);
        add("FullBright", "Increase client-side gamma and restore the previous setting", ModuleCategory.VISUALS);
        add("Zoom", "Hold C to zoom the local camera", ModuleCategory.VISUALS);
        add("No View Bobbing", "Disable camera bobbing and restore the previous option when turned off", ModuleCategory.VISUALS);
        add("Custom Sky", "Planned: sky customization (not implemented)", ModuleCategory.VISUALS);
        add("China Hat", "Planned: player cosmetic (not implemented)", ModuleCategory.VISUALS);
        add("Target Spheres", "Planned: target effect (not implemented)", ModuleCategory.VISUALS);
        
        add("Trails", "Planned: movement trails (not implemented)", ModuleCategory.VISUALS);
        add("Particles", "Planned: particle controls (not implemented)", ModuleCategory.VISUALS);
        add("HitParticles", "Planned: hit effects (not implemented)", ModuleCategory.VISUALS);
        add("Damage Color", "Planned: damage tint (not implemented)", ModuleCategory.VISUALS);
        add("Tracers", "Planned: entity lines (not implemented)", ModuleCategory.VISUALS);
        add("2D ESP", "Planned: entity boxes (not implemented)", ModuleCategory.VISUALS);
        add("NameTags", "Planned: name tags (not implemented)", ModuleCategory.VISUALS);
        add("Item ESP", "Planned: item highlight (not implemented)", ModuleCategory.VISUALS);
        add("NoRender", "Planned: hide effects (not implemented)", ModuleCategory.VISUALS);

        add("Array List", "Show enabled module names", ModuleCategory.HUD);
        add("Target HUD", "Show the targeted living entity health and distance", ModuleCategory.HUD);
        add("Keystrokes", "Display live WASD, jump and sneak key states", ModuleCategory.HUD);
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
        add("Held Item", "Display held item name, stack count and durability", ModuleCategory.HUD);
        add("Offhand Item", "Display offhand item name, stack count and durability", ModuleCategory.HUD);
        add("Arrow Counter", "Count arrows in the inventory", ModuleCategory.HUD);
        add("Rocket Counter", "Count firework rockets in the inventory", ModuleCategory.HUD);
        add("Health", "Display current health and absorption", ModuleCategory.HUD);
        add("Food Level", "Display hunger and saturation", ModuleCategory.HUD);
        add("XP Level", "Display experience level and progress", ModuleCategory.HUD);
        add("Ping", "Display server connection latency", ModuleCategory.HUD);
        add("Armor Status", "Display remaining durability of equipped armor", ModuleCategory.HUD);

        add("Toggle Sprint", "Auto-sprint while moving forward", ModuleCategory.MOVEMENT);
        add("Auto Walk", "Hold forward while enabled; physical forward input still works", ModuleCategory.MOVEMENT);
        add("Auto Jump", "Automatically jump while moving forward", ModuleCategory.MOVEMENT);
        add("Motion View", "Display movement information", ModuleCategory.MOVEMENT);

        add("Block Outline", "Planned: custom block outline (not implemented)", ModuleCategory.RENDER);
        add("Item Overlay", "Planned: held-item overlay options (not implemented)", ModuleCategory.RENDER);

        add("Sound Settings", "Planned: client sound preferences (not implemented)", ModuleCategory.MISC);
        add("Copy Coordinates", "Copy your current XYZ coordinates to the clipboard", ModuleCategory.MISC);
        add("Auto Tool", "Select the fastest hotbar tool while mining blocks", ModuleCategory.MISC);
        add("Auto Eat", "Automatically eat food from the hotbar when hungry", ModuleCategory.MISC);
        add("Auto Swap", "Swap offhand totem with a named sphere or talisman using its keybind", ModuleCategory.MISC);
        add("Auto Totem", "Equip a carried totem in the offhand at critical health", ModuleCategory.COMBAT);
        add("Auto Armor", "Equip armor from inventory into empty armor slots", ModuleCategory.COMBAT);
        add("Notifications", "Show animated client notifications", ModuleCategory.HUD);
        add("HUD Backgrounds", "Show subtle panels behind HUD widgets", ModuleCategory.HUD);
        add("HUD Bars", "Show progress bars for health, hunger and experience", ModuleCategory.HUD);
        add("Quick Marker Display", "Show temporary G-key marker with distance and countdown", ModuleCategory.HUD);
        add("Friends HUD", "Show online friends in the HUD", ModuleCategory.HUD);
        add("Waypoint HUD", "Show the nearest saved marker and distance", ModuleCategory.HUD);

        add("Menu Animation", "Planned: ClickGUI panel animation (not implemented)", ModuleCategory.SETTINGS);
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
