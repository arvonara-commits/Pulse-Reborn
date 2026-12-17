package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;

/** Temporarily disables vanilla view bobbing while preserving the user's setting. */
public final class ViewBobbingFeature {
    private static Boolean previousValue;

    private ViewBobbingFeature() {}

    public static void setEnabled(boolean enabled) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.options == null) return;
        if (enabled) {
            if (previousValue == null) previousValue = client.options.bobView().get();
            client.options.bobView().set(false);
        } else {
            restore();
        }
    }

    public static void restore() {
        Minecraft client = Minecraft.getInstance();
        if (client != null && client.options != null && previousValue != null) {
            client.options.bobView().set(previousValue);
        }
        previousValue = null;
    }
}