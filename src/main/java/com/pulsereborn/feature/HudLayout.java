package com.pulsereborn.feature;

/** Persistent anchor for the main HUD stack. */
public final class HudLayout {
    private static int x = 7;
    private static int y = 7;

    private HudLayout() {}

    public static int x() { return x; }
    public static int y() { return y; }

    public static void setPosition(int nextX, int nextY) {
        x = Math.max(0, nextX);
        y = Math.max(0, nextY);
    }

    public static void loadPosition(int nextX, int nextY) {
        setPosition(nextX, nextY);
    }
}
