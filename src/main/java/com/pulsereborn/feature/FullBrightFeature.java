package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;

/** Client-side brightness helper. Uses an elevated client-side gamma value and restores its prior value. */
public final class FullBrightFeature {
    private static Double previousGamma;
    private static boolean enabled;
    private static double gamma = 100.0;

    private FullBrightFeature() {}

    public static int gammaPercent() { return (int) Math.round(gamma); }

    public static void setGammaPercent(int value) {
        gamma = Math.max(10, Math.min(100, value));
        if (enabled) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft != null && minecraft.options != null) minecraft.options.gamma().set(gamma);
        }
        com.pulsereborn.config.ConfigManager.save();
    }

    public static void setEnabled(boolean value) {
        if (enabled == value) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.options == null) return;

        if (value) {
            previousGamma = minecraft.options.gamma().get();
            // High gamma affects only local rendering; the previous setting is restored when disabled.
            minecraft.options.gamma().set(gamma);
        } else if (previousGamma != null) {
            minecraft.options.gamma().set(previousGamma);
            previousGamma = null;
        }
        enabled = value;
    }

    public static void restore() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && minecraft.options != null && previousGamma != null) {
            minecraft.options.gamma().set(previousGamma);
        }
        previousGamma = null;
        enabled = false;
    }

    public static boolean isEnabled() {
        return enabled;
    }
}
