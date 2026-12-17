package com.pulsereborn.module;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<ModuleEntry> MODULES = new ArrayList<>();
    static {
        add("Fog", "Client-side fog display option", ModuleCategory.VISUALS);
        add("World Color", "Adjust world color presentation", ModuleCategory.VISUALS);
        add("FullBright", "Brighter client-side world view", ModuleCategory.VISUALS);
        add("Custom Sky", "Customize the sky appearance", ModuleCategory.VISUALS);
        add("China Hat", "Decorative player cosmetic", ModuleCategory.VISUALS);
        add("Target Spheres", "Decorative target particles", ModuleCategory.VISUALS);
        add("Target HUD", "Display target information", ModuleCategory.VISUALS);
        add("Trails", "Decorative movement trails", ModuleCategory.VISUALS);
        add("Particles", "Customize ambient particles", ModuleCategory.VISUALS);
        add("HitParticles", "Customize hit particle visuals", ModuleCategory.VISUALS);
        add("Damage Color", "Change damage overlay color", ModuleCategory.VISUALS);
        add("Tracers", "Visual lines to entities", ModuleCategory.VISUALS);
        add("2D ESP", "2D entity outlines", ModuleCategory.VISUALS);
        add("NameTags", "Customize name tag display", ModuleCategory.VISUALS);
        add("Item ESP", "Highlight dropped items", ModuleCategory.VISUALS);
        add("NoRender", "Hide selected visual effects", ModuleCategory.VISUALS);

        add("Array List", "Show enabled module names", ModuleCategory.HUD);
        add("Watermark", "Show Pulse Reborn branding", ModuleCategory.HUD);
        add("Coordinates", "Display player coordinates", ModuleCategory.HUD);
        add("FPS Counter", "Display frames per second", ModuleCategory.HUD);
        add("Clock", "Display local play-session clock", ModuleCategory.HUD);
        add("Ping", "Display server connection latency", ModuleCategory.HUD);

        add("Toggle Sprint", "Remember sprint key state", ModuleCategory.MOVEMENT);
        add("Motion View", "Display movement information", ModuleCategory.MOVEMENT);

        add("Block Outline", "Customize block selection outline", ModuleCategory.RENDER);
        add("Item Overlay", "Customize held-item overlay", ModuleCategory.RENDER);

        add("Sound Settings", "Client sound preferences", ModuleCategory.MISC);
        add("Notifications", "Show client notifications", ModuleCategory.MISC);

        add("Menu Animation", "Animate the ClickGUI panels", ModuleCategory.SETTINGS);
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
