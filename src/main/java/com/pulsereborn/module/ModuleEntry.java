package com.pulsereborn.module;

public final class ModuleEntry {
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private boolean enabled;
    private int keybind = -1;

    public ModuleEntry(String name, String description, ModuleCategory category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public String name() { return name; }
    public String description() { return description; }
    public ModuleCategory category() { return category; }
    public boolean enabled() { return enabled; }
    public int keybind() { return keybind; }
    public void setKeybind(int value) {
        if (keybind == value) return;
        keybind = value < 0 ? -1 : value;
        com.pulsereborn.config.ConfigManager.save();
    }
    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if ("FullBright".equals(name)) {
            com.pulsereborn.feature.FullBrightFeature.setEnabled(enabled);
        }
        if ("Auto Swap".equals(name) && !enabled) {
            com.pulsereborn.feature.AutoSwapFeature.reset();
        }
        if ("Auto Tool".equals(name) && !enabled) {
            com.pulsereborn.feature.AutoToolFeature.reset();
        }
        if ("Auto Eat".equals(name) && !enabled) {
            com.pulsereborn.feature.AutoEatFeature.reset();
        }
        if ("Auto Refill".equals(name) && !enabled) {
            com.pulsereborn.feature.AutoRefillFeature.reset();
        }
        if ("Auto Armor".equals(name) && !enabled) {
            com.pulsereborn.feature.AutoArmorFeature.reset();
        }
        if ("Auto Totem".equals(name) && !enabled) {
            com.pulsereborn.feature.AutoTotemFeature.reset();
        }
        if ("Auto Shield".equals(name) && !enabled) {
            com.pulsereborn.feature.AutoShieldFeature.reset();
        }
        if ("No View Bobbing".equals(name)) {
            com.pulsereborn.feature.ViewBobbingFeature.setEnabled(enabled);
        }
        if ("No Hurt Camera".equals(name)) {
            com.pulsereborn.feature.HurtCameraFeature.setEnabled(enabled);
        }
        com.pulsereborn.feature.NotificationFeature.moduleChanged(name, enabled);
        com.pulsereborn.config.ConfigManager.save();
    }
}
