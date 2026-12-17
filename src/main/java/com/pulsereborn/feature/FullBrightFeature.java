package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;

/** Client-side brightness helper. Uses an elevated client-side gamma value and restores its prior value. */
public final class FullBrightFeature {
    private static Double previousGamma;
    private static boolean enabled;

    private FullBrightFeature() {}

    public static void setEnabled(boolean value) {
        if (enabled == value) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.options == null) return;

        if (value) {
            previousGamma = minecraft.options.gamma().get();
            // High gamma affects only local rendering; the previous setting is restored when disabled.
            minecraft.options.gamma().set(100.0);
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
