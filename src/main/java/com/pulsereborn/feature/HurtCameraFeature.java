package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;

/** Disables the vanilla damage camera tilt locally and restores the user's setting. */
public final class HurtCameraFeature {
    private static Double previousStrength;

    private HurtCameraFeature() {}

    public static void setEnabled(boolean enabled) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.options == null) return;
        if (enabled) {
            if (previousStrength == null) previousStrength = client.options.damageTiltStrength().get();
            client.options.damageTiltStrength().set(0.0D);
        } else {
            restore();
        }
    }

    public static void restore() {
        Minecraft client = Minecraft.getInstance();
        if (client != null && client.options != null && previousStrength != null) {
            client.options.damageTiltStrength().set(previousStrength);
        }
        previousStrength = null;
    }
}
