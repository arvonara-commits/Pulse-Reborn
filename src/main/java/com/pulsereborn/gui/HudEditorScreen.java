package com.pulsereborn.gui;

import com.pulsereborn.module.ModuleCategory;
import com.pulsereborn.module.ModuleEntry;
import com.pulsereborn.module.ModuleManager;
import com.pulsereborn.feature.HudLayout;
import com.pulsereborn.config.ConfigManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/** HUD editor with independently draggable widget anchors. */
public final class HudEditorScreen extends Screen {
    private static final int PURPLE = 0xFF9B5CFF;
    private static final int PANEL = 0xF014141D;
    private static final int ROW = 0xE9252432;
    private static final int TEXT = 0xFFF2EFF8;
    private static final int MUTED = 0xFFAAA4B7;
    private String draggingWidget;
    private double dragOffsetX;
    private double dragOffsetY;
    private int listScroll;

    public HudEditorScreen() {
        super(Component.literal("Pulse Reborn HUD Editor"));
    }

    private int left() { return Math.max(12, (width - 330) / 2); }
    private int top() { return Math.max(12, (height - 300) / 2); }
    private int right() { return Math.min(width - 12, left() + 330); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x99000000);
        int x = left(), y = top(), r = right();
        g.fill(x, y, r, y + 300, PANEL);
        g.fill(x, y, r, y + 3, PURPLE);
        g.drawString(font, "HUD Editor", x + 14, y + 13, PURPLE, false);
        g.drawString(font, "Click a widget to toggle it", x + 14, y + 29, MUTED, false);
        g.fill(r - 111, y + 10, r - 12, y + 31, 0xFF30283D);
        g.drawString(font, "Reset positions", r - 104, y + 17, PURPLE, false);

        List<ModuleEntry> widgets = ModuleManager.byCategory(ModuleCategory.HUD);
        int rowY = y + 54;
        g.enableScissor(x + 12, rowY, r - 12, y + 263);
        for (int i = 0; i < widgets.size(); i++) {
            ModuleEntry module = widgets.get(i);
            int topRow = rowY + i * 27 - listScroll;
            boolean hovered = mouseX >= x + 12 && mouseX <= r - 12
                    && mouseY >= topRow && mouseY < topRow + 23;
            g.fill(x + 12, topRow, r - 12, topRow + 23, hovered ? 0xFF30283D : ROW);
            g.drawString(font, module.name(), x + 20, topRow + 7, TEXT, false);
            g.drawString(font, module.enabled() ? "ON" : "OFF", r - 43, topRow + 7,
                    module.enabled() ? PURPLE : MUTED, false);
        }
        g.disableScissor();
        int listHeight = 209;
        int contentHeight = widgets.size() * 27;
        if (contentHeight > listHeight) {
            int trackX = r - 8;
            int trackY = y + 54;
            g.fill(trackX, trackY, trackX + 2, trackY + listHeight, 0xFF393342);
            int thumbHeight = Math.max(18, listHeight * listHeight / contentHeight);
            int thumbY = trackY + (listHeight - thumbHeight) * listScroll / (contentHeight - listHeight);
            g.fill(trackX, thumbY, trackX + 2, thumbY + thumbHeight, PURPLE);
        }

        g.drawString(font, "Drag: move  |  Right: color  |  Middle: scale text", x + 14, y + 278, MUTED, false);
        g.drawString(font, "H / Esc — close", x + 14, y + 289, MUTED, false);

        for (ModuleEntry module : widgets) {
            int anchorX = HudLayout.x(module.name());
            int wy = previewY(module.name());
            String preview = module.name();
            boolean rightAnchored = isRightAnchored(module.name());
            int wx = rightAnchored && !HudLayout.hasCustomX(module.name()) ? width - 7 : anchorX;
            int previewLeft = rightAnchored ? wx - font.width(preview) - 6 : wx;
            int previewWidth = font.width(preview) + 10;
            boolean selected = module.name().equals(draggingWidget);
            int bg = selected ? 0xF04A2868 : 0xD9161420;
            float previewScale = supportsTextScale(module.name()) ? HudLayout.scale(module.name()) / 100.0F : 1.0F;
            g.pose().pushMatrix();
            g.pose().translate((float) previewLeft, (float) wy);
            g.pose().scale(previewScale, previewScale);
            g.fill(-4, -3, previewWidth, 14, bg);
            g.fill(-4, -3, -2, 14, module.enabled() ? PURPLE : 0xFF77717F);
            g.drawString(font, preview, 2, 1, module.enabled() ? HudLayout.color(module.name(), PURPLE) : MUTED, true);
            g.pose().popMatrix();
        }
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (click.button() == 2) {
            for (ModuleEntry module : ModuleManager.byCategory(ModuleCategory.HUD)) {
                int anchorX = HudLayout.x(module.name());
                int wy = previewY(module.name());
                boolean rightAnchored = isRightAnchored(module.name());
                int wx = rightAnchored && !HudLayout.hasCustomX(module.name()) ? width - 7 : anchorX;
                int previewLeft = rightAnchored ? wx - font.width(module.name()) - 6 : wx;
                if (click.x() >= previewLeft - 4 && click.x() <= previewLeft + font.width(module.name()) + 6
                        && click.y() >= wy - 3 && click.y() <= wy + 14) {
                    if (supportsTextScale(module.name())) {
                        HudLayout.cycleScale(module.name());
                        ConfigManager.save();
                    }
                    return true;
                }
            }
            return super.mouseClicked(click, doubleClick);
        }
        if (click.button() == 1) {
            for (ModuleEntry module : ModuleManager.byCategory(ModuleCategory.HUD)) {
                int anchorX = HudLayout.x(module.name());
                int wy = previewY(module.name());
                boolean rightAnchored = isRightAnchored(module.name());
                int wx = rightAnchored && !HudLayout.hasCustomX(module.name()) ? width - 7 : anchorX;
                int previewLeft = rightAnchored ? wx - font.width(module.name()) - 6 : wx;
                if (click.x() >= previewLeft - 4 && click.x() <= previewLeft + font.width(module.name()) + 6
                        && click.y() >= wy - 3 && click.y() <= wy + 14) {
                    HudLayout.cycleColor(module.name());
                    ConfigManager.save();
                    return true;
                }
            }
            return super.mouseClicked(click, doubleClick);
        }
        if (click.button() != 0) return super.mouseClicked(click, doubleClick);

        int panelRight = right();
        int panelTop = top();
        if (click.x() >= panelRight - 111 && click.x() <= panelRight - 12
                && click.y() >= panelTop + 10 && click.y() <= panelTop + 31) {
            HudLayout.resetPositions();
            ConfigManager.save();
            return true;
        }

        List<ModuleEntry> widgets = ModuleManager.byCategory(ModuleCategory.HUD);
        for (ModuleEntry module : widgets) {
            int anchorX = HudLayout.x(module.name());
            int wy = previewY(module.name());
            boolean rightAnchored = isRightAnchored(module.name());
            int wx = rightAnchored && !HudLayout.hasCustomX(module.name()) ? width - 7 : anchorX;
            int previewLeft = rightAnchored ? wx - font.width(module.name()) - 6 : wx;
            int previewRight = previewLeft + font.width(module.name()) + 6;
            if (click.x() >= previewLeft - 4 && click.x() <= previewRight
                    && click.y() >= wy - 3 && click.y() <= wy + 14) {
                draggingWidget = module.name();
                dragOffsetX = click.x() - wx;
                dragOffsetY = click.y() - wy;
                return true;
            }
        }

        int x = left(), y = top();
        int rowY = y + 54;
        int index = (int) ((click.y() - rowY + listScroll) / 27.0);
        if (click.x() >= x + 12 && click.x() <= right() - 12
                && click.y() >= rowY && index >= 0 && index < widgets.size()
                && click.y() < y + 263) {
            widgets.get(index).toggle();
            return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int listTop = top() + 54;
        int listBottom = top() + 263;
        if (mouseX < left() + 12 || mouseX > right() - 12 || mouseY < listTop || mouseY > listBottom) return false;
        int visibleHeight = listBottom - listTop;
        int contentHeight = ModuleManager.byCategory(ModuleCategory.HUD).size() * 27;
        int maxScroll = Math.max(0, contentHeight - visibleHeight);
        listScroll = Math.max(0, Math.min(maxScroll, listScroll - (int) (verticalAmount * 27)));
        return true;
    }
    @Override
    public boolean mouseDragged(MouseButtonEvent click, double dragX, double dragY) {
        if (draggingWidget != null && click.button() == 0) {
            int nextX = (int) (click.x() - dragOffsetX);
            int nextY = (int) (click.y() - dragOffsetY);
            int minX = isRightAnchored(draggingWidget) ? font.width(draggingWidget) + 8 : 4;
            nextX = Math.max(minX, Math.min(width - 4, nextX));
            nextY = Math.max(4, Math.min(height - 18, nextY));
            HudLayout.setPosition(draggingWidget, nextX, nextY);
            return true;
        }
        return super.mouseDragged(click, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        if (click.button() == 0 && draggingWidget != null) {
            draggingWidget = null;
            ConfigManager.save();
            return true;
        }
        return super.mouseReleased(click);
    }

    private int previewY(String name) {
        if ("Quick Marker Display".equals(name) && !HudLayout.hasCustomY(name)) return height - 24;
        return HudLayout.y(name);
    }

    private static boolean isRightAnchored(String name) {
        return "Array List".equals(name) || "Notifications".equals(name);
    }


    private static boolean supportsTextScale(String name) {
        return switch (name) {
            case "Watermark", "Friends HUD", "Waypoint HUD", "Target HUD", "FPS Counter",
                    "Coordinates", "Clock", "World Time", "Biome", "Day Counter", "Dimension",
                    "Light Level", "Portal Coordinates", "Chunk Coordinates", "Direction",
                    "Health", "XP Level", "Food Level", "Held Item", "Offhand Item",
                    "Arrow Counter", "Rocket Counter", "Totem Counter", "Totem Warning",
                    "Ping", "Motion View", "Durability Warning", "Armor Warning" -> true;
            default -> false;
        };
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
