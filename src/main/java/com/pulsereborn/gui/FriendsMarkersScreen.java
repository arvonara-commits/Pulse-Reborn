package com.pulsereborn.gui;

import com.pulsereborn.config.ConfigManager;
import com.pulsereborn.feature.FriendManager;
import com.pulsereborn.feature.MarkerManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** In-game manager for locally stored friends and permanent waypoints. */
public final class FriendsMarkersScreen extends Screen {
    private static final int PURPLE = 0xFF9B5CFF;
    private static final int PANEL = 0xF014141D;
    private static final int ROW = 0xE9252432;
    private static final int TEXT = 0xFFF2EFF8;
    private static final int MUTED = 0xFFAAA4B7;
    private int scroll;

    private record Row(String label, String detail, UUID friendId, int markerIndex) {}

    public FriendsMarkersScreen() { super(Component.literal("Pulse Reborn Friends & Markers")); }

    private List<Row> rows() {
        List<Row> result = new ArrayList<>();
        for (Map.Entry<UUID, String> friend : FriendManager.all().entrySet()) {
            result.add(new Row("Friend  •  " + friend.getValue(), friend.getKey().toString(), friend.getKey(), -1));
        }
        int index = 0;
        for (MarkerManager.Marker marker : MarkerManager.all()) {
            String detail = marker.dimension() + "  |  " + String.format(java.util.Locale.ROOT,
                    "%.1f, %.1f, %.1f", marker.x(), marker.y(), marker.z());
            result.add(new Row("Waypoint  •  " + marker.name(), detail, null, index++));
        }
        return result;
    }

    private int left() { return Math.max(12, (width - 430) / 2); }
    private int top() { return Math.max(12, (height - 330) / 2); }
    private int right() { return Math.min(width - 12, left() + 430); }
    private int listTop() { return top() + 58; }
    private int listBottom() { return top() + 292; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x99000000);
        int x = left(), y = top(), r = right();
        g.fill(x, y, r, y + 330, PANEL);
        g.fill(x, y, r, y + 3, PURPLE);
        g.drawString(font, "Friends & Waypoints", x + 15, y + 14, PURPLE, false);
        g.drawString(font, "Click an entry to remove it  •  F8 / Esc", x + 15, y + 32, MUTED, false);
        g.fill(x + 12, listTop() - 7, r - 12, listBottom(), 0xFF1D1B29);
        List<Row> rows = rows();
        g.enableScissor(x + 12, listTop(), r - 12, listBottom());
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int ry = listTop() + i * 42 - scroll;
            if (ry + 38 < listTop() || ry > listBottom()) continue;
            boolean hover = mouseX >= x + 12 && mouseX <= r - 12 && mouseY >= ry && mouseY <= ry + 38;
            g.fill(x + 16, ry, r - 16, ry + 36, hover ? 0xFF30283D : ROW);
            g.drawString(font, row.label(), x + 24, ry + 6, TEXT, false);
            g.drawString(font, row.detail(), x + 24, ry + 21, MUTED, false);
            g.drawString(font, "×", r - 31, ry + 11, PURPLE, false);
        }
        g.disableScissor();
        if (rows.isEmpty()) g.drawString(font, "No saved friends or waypoints yet.", x + 24, listTop() + 12, MUTED, false);
        g.drawString(font, "F6 add friend  •  F7 remove targeted friend  •  M save waypoint  •  N remove last",
                x + 15, y + 307, MUTED, false);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (click.button() != 0) return super.mouseClicked(click, doubleClick);
        List<Row> rows = rows();
        int index = (int) ((click.y() - listTop() + scroll) / 42.0);
        if (click.x() >= left() + 12 && click.x() <= right() - 12
                && click.y() >= listTop() && click.y() < listBottom()
                && index >= 0 && index < rows.size()) {
            Row row = rows.get(index);
            boolean changed = row.friendId() != null
                    ? FriendManager.removeById(row.friendId())
                    : MarkerManager.removeAt(row.markerIndex());
            if (changed) ConfigManager.save();
            return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int max = Math.max(0, rows().size() * 42 - (listBottom() - listTop()));
        scroll = Math.max(0, Math.min(max, scroll - (int) (verticalAmount * 42)));
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
