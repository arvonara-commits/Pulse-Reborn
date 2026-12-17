package com.pulsereborn.module;

public final class ModuleEntry {
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private boolean enabled;

    public ModuleEntry(String name, String description, ModuleCategory category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public String name() { return name; }
    public String description() { return description; }
    public ModuleCategory category() { return category; }
    public boolean enabled() { return enabled; }
    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if ("FullBright".equals(name)) {
            com.pulsereborn.feature.FullBrightFeature.setEnabled(enabled);
        }
        if ("No View Bobbing".equals(name)) {
            com.pulsereborn.feature.ViewBobbingFeature.setEnabled(enabled);
        }
        com.pulsereborn.feature.NotificationFeature.moduleChanged(name, enabled);
        com.pulsereborn.config.ConfigManager.save();
    }
}
