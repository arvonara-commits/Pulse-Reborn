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

    private HudLayout() {}

    public static int x() { return x; }
    public static int y() { return y; }

    public static int x(String name) { return POSITIONS_X.getOrDefault(name, x); }
    public static boolean hasCustomX(String name) { return POSITIONS_X.containsKey(name); }
    public static int y(String name) {
        if (POSITIONS_Y.containsKey(name)) return POSITIONS_Y.get(name);
        int index = 0;
        for (ModuleEntry module : ModuleManager.byCategory(ModuleCategory.HUD)) {
            if (module.name().equals(name)) break;
            index++;
        }
        return y + index * 16;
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
}
