package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;

/** Client-side brightness helper. Uses the vanilla gamma option and restores its prior value. */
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
            // Vanilla's supported maximum. This does not bypass server rules or alter gameplay.
            minecraft.options.gamma().set(1.0);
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
