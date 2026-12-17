package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayDeque;
import java.util.Iterator;

/** Animated client-side notifications for module state changes. */
public final class NotificationFeature {
    private static final long LIFETIME_MS = 2800L;
    private static final long ENTER_MS = 180L;
    private static final long FADE_MS = 420L;
    private static final ArrayDeque<Entry> ENTRIES = new ArrayDeque<>();

    private NotificationFeature() {}

    public static void moduleChanged(String name, boolean enabled) {
        ENTRIES.addFirst(new Entry(name, enabled, System.currentTimeMillis()));
        while (ENTRIES.size() > 4) ENTRIES.removeLast();
    }

    public static void render(Minecraft client, GuiGraphics graphics) {
        render(client, graphics, graphics.guiWidth() - 8, 24, true);
    }

    public static void render(Minecraft client, GuiGraphics graphics, int right, int startY) {
        render(client, graphics, right, startY, true);
    }

    public static void render(Minecraft client, GuiGraphics graphics, int right, int startY, boolean backgrounds) {
        long now = System.currentTimeMillis();
        Iterator<Entry> iterator = ENTRIES.iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next().createdAt() >= LIFETIME_MS) iterator.remove();
        }

        int y = startY;
        for (Entry entry : ENTRIES) {
            long age = now - entry.createdAt();
            float enter = Math.min(1.0F, age / (float) ENTER_MS);
            float fade = Math.min(1.0F, (LIFETIME_MS - age) / (float) FADE_MS);
            float visibility = Math.max(0.0F, Math.min(enter, fade));
            int alpha = Math.round(visibility * 235.0F);
            int slide = Math.round((1.0F - enter) * 18.0F);
            String message = entry.name() + (entry.enabled() ? " enabled" : " disabled");
            int textWidth = client.font.width(message);
            int left = right - textWidth - 24;

            int animatedLeft = left + slide;
            int animatedRight = right + slide;
            int accent = entry.enabled() ? HudLayout.color("Notifications", 0xFFB36BFF) : 0xFF8A8495;
            if (backgrounds) graphics.fill(animatedLeft, y, animatedRight, y + 22, withAlpha(0xA9161420, alpha));
            graphics.fill(animatedLeft, y, animatedLeft + 3, y + 22,
                    withAlpha(accent, alpha));
            graphics.drawString(client.font, message, animatedLeft + 9, y + 5,
                    withAlpha(0x00F4F0FA, alpha), true);
            int progressWidth = Math.max(0, Math.round((textWidth + 24) * (1.0F - age / (float) LIFETIME_MS)));
            graphics.fill(animatedLeft, y + 20, animatedLeft + progressWidth, y + 22,
                    withAlpha(accent, alpha));
            y += 27;
        }
    }

    private static int withAlpha(int rgb, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0x00FFFFFF);
    }

    private record Entry(String name, boolean enabled, long createdAt) {}
}
