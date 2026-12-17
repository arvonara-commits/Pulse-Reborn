package com.pulsereborn.module;

public enum ModuleCategory {
    VISUALS("Visuals"), HUD("HUD"), MOVEMENT("Movement"),
    RENDER("Render"), MISC("Misc"), SETTINGS("Settings");

    private final String title;
    ModuleCategory(String title) { this.title = title; }
    public String title() { return title; }
}
