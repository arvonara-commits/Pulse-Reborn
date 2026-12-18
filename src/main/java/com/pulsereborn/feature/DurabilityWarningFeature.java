package com.pulsereborn.feature;

/** Shared threshold for the armor durability warning HUD widget. */
public final class DurabilityWarningFeature {
    private static int threshold = 20;

    private DurabilityWarningFeature() {}

    public static int threshold() {
        return threshold;
    }

    public static void setThreshold(int value) {
        threshold = Math.max(1, Math.min(100, value));
        com.pulsereborn.config.ConfigManager.save();
    }
}
