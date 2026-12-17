package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;

/** A local ping marker that expires automatically after 30 seconds. */
public final class QuickMarkerFeature {
    private static double x;
    private static double y;
    private static double z;
    private static long expiresAt;
    private static boolean active;

    private QuickMarkerFeature() {}

    public static void place(Minecraft client) {
        if (client == null || client.player == null) return;
        x = client.player.getX();
        y = client.player.getY();
        z = client.player.getZ();
        expiresAt = System.currentTimeMillis() + 30_000L;
        active = true;
    }

    public static boolean isActive() {
        if (active && System.currentTimeMillis() >= expiresAt) active = false;
        return active;
    }

    public static int secondsLeft() {
        if (!isActive()) return 0;
        return (int) Math.max(0L, (expiresAt - System.currentTimeMillis() + 999L) / 1000L);
    }

    public static String displayText(Minecraft client) {
        if (!isActive() || client == null || client.player == null) return "";
        double dx = x - client.player.getX();
        double dy = y - client.player.getY();
        double dz = z - client.player.getZ();
        int distance = (int) Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz));
        return String.format(java.util.Locale.ROOT,
                "Quick Marker  %dm  [%d:%02d]  XYZ %.0f %.0f %.0f",
                distance, secondsLeft() / 60, secondsLeft() % 60, x, y, z);
    }
}
