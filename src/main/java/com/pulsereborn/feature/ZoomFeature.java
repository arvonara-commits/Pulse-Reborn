package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;

/** Hold-to-zoom effect that temporarily changes only the local camera FOV. */
public final class ZoomFeature {
    private static Integer previousFov;
    private static boolean active;
    private static int zoomFov = 30;

    private ZoomFeature() {}

    public static int zoomFov() { return zoomFov; }

    public static void setZoomFov(int value) {
        zoomFov = Math.max(10, Math.min(70, value));
        if (active) {
            Minecraft client = Minecraft.getInstance();
            if (client != null && client.options != null) client.options.fov().set(zoomFov);
        }
        com.pulsereborn.config.ConfigManager.save();
    }

    public static void update(boolean shouldZoom) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.options == null) return;
        if (shouldZoom && !active) {
            previousFov = client.options.fov().get();
            client.options.fov().set(zoomFov);
            active = true;
        } else if (!shouldZoom && active) {
            restore();
        }
    }

    public static void restore() {
        Minecraft client = Minecraft.getInstance();
        if (client != null && client.options != null && previousFov != null) {
            client.options.fov().set(previousFov);
        }
        previousFov = null;
        active = false;
    }
}
