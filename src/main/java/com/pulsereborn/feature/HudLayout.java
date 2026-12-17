package com.pulsereborn.feature;

import com.pulsereborn.module.ModuleCategory;
import com.pulsereborn.module.ModuleEntry;
import com.pulsereborn.module.ModuleManager;

import java.util.HashMap;
import java.util.Map;

/** Persistent, independent positions for HUD widgets. */
public final class HudLayout {
    private static int x = 7;
    private static int y = 7;
    private static final Map<String, Integer> POSITIONS_X = new HashMap<>();
    private static final Map<String, Integer> POSITIONS_Y = new HashMap<>();
    private static final Map<String, Integer> COLORS = new HashMap<>();
    private static final Map<String, Integer> SCALES = new HashMap<>();
    private static final int[] SCALE_STEPS = {75, 90, 100, 110, 125, 150};
    private static final int[] PALETTE = {0xFFB36BFF, 0xFF6BCBFF, 0xFFFF79B0, 0xFF79DFA5, 0xFFFFC45C, 0xFFF4F0FA};

    private HudLayout() {}

    public static int x() { return x; }
    public static int y() { return y; }

    public static int x(String name) { return POSITIONS_X.getOrDefault(name, x); }
    public static boolean hasCustomX(String name) { return POSITIONS_X.containsKey(name); }
    public static boolean hasCustomY(String name) { return POSITIONS_Y.containsKey(name); }
    public static int y(String name) {
        if (POSITIONS_Y.containsKey(name)) return POSITIONS_Y.get(name);
        int index = 0;
        for (ModuleEntry module : ModuleManager.byCategory(ModuleCategory.HUD)) {
            if (module.name().equals(name)) break;
            index++;
        }
        return y + index * 16;
    }

    public static int color(String name, int fallback) { return COLORS.getOrDefault(name, fallback); }
    public static boolean hasCustomColor(String name) { return COLORS.containsKey(name); }
    public static int scale(String name) { return SCALES.getOrDefault(name, 100); }
    public static boolean hasCustomScale(String name) { return SCALES.containsKey(name); }
    public static void setScale(String name, int percent) {
        int clamped = Math.max(50, Math.min(200, percent));
        SCALES.put(name, clamped);
    }
    public static void loadScale(String name, int percent) { setScale(name, percent); }
    public static void cycleScale(String name) {
        int current = scale(name);
        int index = 0;
        for (int i = 0; i < SCALE_STEPS.length; i++) if (SCALE_STEPS[i] == current) { index = i; break; }
        SCALES.put(name, SCALE_STEPS[(index + 1) % SCALE_STEPS.length]);
    }
    public static void setColor(String name, int color) { COLORS.put(name, color | 0xFF000000); }
    public static void loadColor(String name, int color) { setColor(name, color); }
    public static void cycleColor(String name) {
        int current = COLORS.getOrDefault(name, PALETTE[0]);
        int index = 0;
        for (int i = 0; i < PALETTE.length; i++) if (PALETTE[i] == current) { index = i; break; }
        COLORS.put(name, PALETTE[(index + 1) % PALETTE.length]);
    }

    public static void setPosition(int nextX, int nextY) {
        x = Math.max(0, nextX);
        y = Math.max(0, nextY);
    }

    public static void setPosition(String name, int nextX, int nextY) {
        POSITIONS_X.put(name, Math.max(0, nextX));
        POSITIONS_Y.put(name, Math.max(0, nextY));
    }

    public static void loadPosition(int nextX, int nextY) {
        setPosition(nextX, nextY);
    }

    public static void loadPosition(String name, int nextX, int nextY) {
        setPosition(name, nextX, nextY);
    }

    /** Restores automatic widget anchors without changing custom colors. */
    public static void resetPositions() {
        POSITIONS_X.clear();
        POSITIONS_Y.clear();
        x = 7;
        y = 7;
    }
}
