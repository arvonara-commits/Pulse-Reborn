package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayDeque;
import java.util.Iterator;

/** Small client-side notifications for module state changes. */
public final class NotificationFeature {
    private static final long LIFETIME_MS = 2600L;
    private static final ArrayDeque<Entry> ENTRIES = new ArrayDeque<>();

    private NotificationFeature() {}

    public static void moduleChanged(String name, boolean enabled) {
        ENTRIES.addFirst(new Entry(name + (enabled ? " enabled" : " disabled"), System.currentTimeMillis()));
        while (ENTRIES.size() > 4) ENTRIES.removeLast();
    }

    public static void render(Minecraft client, GuiGraphics graphics) {
        long now = System.currentTimeMillis();
        Iterator<Entry> iterator = ENTRIES.iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next().createdAt() > LIFETIME_MS) iterator.remove();
        }

        int right = graphics.guiWidth() - 8;
        int y = 24;
        for (Entry entry : ENTRIES) {
            int textWidth = client.font.width(entry.message());
            int left = right - textWidth - 24;
            graphics.fill(left, y, right, y + 20, 0xE9161420);
            graphics.fill(left, y, left + 3, y + 20, 0xFFB36BFF);
            graphics.drawString(client.font, entry.message(), left + 9, y + 6, 0xFFF4F0FA, true);
            y += 25;
        }
    }

    private record Entry(String message, long createdAt) {}
}
