package com.pulsereborn.gui;

import com.pulsereborn.config.ConfigManager;
import com.pulsereborn.feature.FriendManager;
import com.pulsereborn.feature.MarkerManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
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
    private int selectedMarker = -1;
    private String renameBuffer = "";
    private boolean renameEditing;
    private boolean renameRejected;

    private record Row(String label, String detail, UUID friendId, int markerIndex, boolean online) {}

    public FriendsMarkersScreen() { super(Component.literal("Pulse Reborn Friends & Markers")); }

    private List<Row> rows() {
        List<Row> result = new ArrayList<>();
        Minecraft client = Minecraft.getInstance();
        Map<UUID, String> onlineNames = client.level == null ? Map.of()
                : client.level.players().stream().collect(java.util.stream.Collectors.toMap(
                        player -> player.getUUID(), player -> player.getName().getString(), (first, second) -> first));
        java.util.Set<UUID> onlineIds = onlineNames.keySet();
        List<Map.Entry<UUID, String>> friends = new ArrayList<>(FriendManager.all().entrySet());
        friends.sort(java.util.Comparator
                .<Map.Entry<UUID, String>, Boolean>comparing(friend -> onlineIds.contains(friend.getKey()))
                .reversed()
                .thenComparing(Map.Entry::getValue, String.CASE_INSENSITIVE_ORDER));
        for (Map.Entry<UUID, String> friend : friends) {
            boolean online = onlineIds.contains(friend.getKey());
            String displayName = onlineNames.getOrDefault(friend.getKey(), friend.getValue());
            result.add(new Row("Friend  •  " + displayName,
                    (online ? "ONLINE" : "OFFLINE") + "  |  Saved: " + friend.getValue(),
                    friend.getKey(), -1, online));
        }
        int index = 0;
        for (MarkerManager.Marker marker : MarkerManager.all()) {
            boolean sameDimension = client.level != null
                    && marker.dimension().equals(client.level.dimension().identifier().toString());
            String distance = "";
            if (sameDimension && client.player != null) {
                double dx = marker.x() - client.player.getX();
                double dy = marker.y() - client.player.getY();
                double dz = marker.z() - client.player.getZ();
                distance = String.format(java.util.Locale.ROOT, "  |  %.0fm away",
                        Math.sqrt(dx * dx + dy * dy + dz * dz));
            }
            String detail = (sameDimension ? "HERE" : "OTHER DIM") + distance + "  |  "
                    + String.format(java.util.Locale.ROOT, "%.1f, %.1f, %.1f",
                            marker.x(), marker.y(), marker.z());
            result.add(new Row("Waypoint  •  " + marker.name(), detail, null, index++, false));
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
        long friendCount = FriendManager.all().size();
        int waypointCount = MarkerManager.all().size();
        g.drawString(font, "Friends & Waypoints  (" + friendCount + " / " + waypointCount + ")",
                x + 15, y + 14, PURPLE, false);
        g.drawString(font, "Select waypoint to rename  •  Click friend to remove  •  Esc", x + 15, y + 32, MUTED, false);
        g.fill(x + 12, listTop() - 7, r - 12, listBottom(), 0xFF1D1B29);
        List<Row> rows = rows();
        g.enableScissor(x + 12, listTop(), r - 12, listBottom());
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int ry = listTop() + i * 42 - scroll;
            if (ry + 38 < listTop() || ry > listBottom()) continue;
            boolean hover = mouseX >= x + 12 && mouseX <= r - 12 && mouseY >= ry && mouseY <= ry + 38;
            g.fill(x + 16, ry, r - 16, ry + 36, row.markerIndex() >= 0 && row.markerIndex() == selectedMarker ? 0xFF49305F : (hover ? 0xFF30283D : ROW));
            g.drawString(font, row.label(), x + 24, ry + 6, TEXT, false);
            g.drawString(font, row.detail(), x + 24, ry + 21,
                    row.friendId() != null ? (row.online() ? 0xFF79DFA5 : MUTED) : MUTED, false);
            g.drawString(font, row.friendId() != null ? "×" : (row.markerIndex() >= 0 && row.markerIndex() == selectedMarker ? ">" : "✎"), r - 31, ry + 11, PURPLE, false);
        }
        g.disableScissor();
        if (rows.isEmpty()) g.drawString(font, "No saved friends or waypoints yet.", x + 24, listTop() + 12, MUTED, false);
        g.drawString(font, "Selected name: " + (renameBuffer.isEmpty() ? "(click a waypoint)" : renameBuffer),
                x + 15, y + 299, renameRejected ? 0xFFFF7777 : TEXT, false);
        if (renameRejected) g.drawString(font, "Name is empty or already used. Edit and try again.",
                x + 15, y + 286, 0xFFFF7777, false);
        g.drawString(font, "Type to rename • Enter save • Delete remove • F6/F7 friends • M/N waypoints",
                x + 15, y + 314, MUTED, false);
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
            if (row.friendId() != null) {
                if (FriendManager.removeById(row.friendId())) ConfigManager.save();
                selectedMarker = -1;
                renameBuffer = "";
                renameEditing = false;
                renameRejected = false;
            } else {
                selectedMarker = row.markerIndex();
                renameBuffer = MarkerManager.all().get(selectedMarker).name();
                renameEditing = false;
                renameRejected = false;
            }
            return true;
        }
        return super.mouseClicked(click, doubleClick);
    }


    @Override
    public boolean charTyped(CharacterEvent event) {
        int codePoint = event.codepoint();
        if (selectedMarker >= 0 && Character.isValidCodePoint(codePoint)
                && !Character.isISOControl(codePoint)) {
            if (!renameEditing) {
                renameBuffer = "";
                renameEditing = true;
            }
            if (renameBuffer.length() < 24) renameBuffer += Character.toString(codePoint);
            renameRejected = false;
            return true;
        }
        return super.charTyped(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (selectedMarker >= 0) {
            if (keyCode == 259) {
                renameEditing = true;
                renameRejected = false;
                if (!renameBuffer.isEmpty()) renameBuffer = renameBuffer.substring(0, renameBuffer.length() - 1);
                return true;
            }
            if (keyCode == 257 || keyCode == 335) {
                if (MarkerManager.rename(selectedMarker, renameBuffer)) {
                    ConfigManager.save();
                    selectedMarker = -1;
                    renameBuffer = "";
                    renameEditing = false;
                    renameRejected = false;
                } else {
                    renameRejected = true;
                }
                return true;
            }
            if (keyCode == 261) {
                if (MarkerManager.removeAt(selectedMarker)) ConfigManager.save();
                selectedMarker = -1;
                renameBuffer = "";
                renameEditing = false;
                renameRejected = false;
                return true;
            }
        }
        return super.keyPressed(event);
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
