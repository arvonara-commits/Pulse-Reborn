package com.pulsereborn.gui;

import com.pulsereborn.module.ModuleCategory;
import com.pulsereborn.module.ModuleEntry;
import com.pulsereborn.module.ModuleManager;
import com.pulsereborn.client.PulseRebornClient;
import com.pulsereborn.feature.ZoomFeature;
import com.pulsereborn.feature.FullBrightFeature;
import com.pulsereborn.feature.AutoTotemFeature;
import com.pulsereborn.feature.AutoRefillFeature;
import com.pulsereborn.feature.AutoEatFeature;
import com.pulsereborn.feature.DurabilityWarningFeature;
import com.pulsereborn.feature.EntityCounterFeature;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Main Pulse Reborn click GUI. All controls in this screen are client-side UI toggles. */
public final class ClickGuiScreen extends Screen {
    private static final int PURPLE = 0xFF9B5CFF;
    private static final int PURPLE_DARK = 0xFF54218A;
    private static final int PANEL = 0xF014141D;
    private static final int SIDEBAR = 0xE91D1B29;
    private static final int ROW = 0xE9252432;
    private static final int ROW_HOVER = 0xFF30283D;
    private static final int TEXT = 0xFFF2EFF8;
    private static final int MUTED = 0xFFAAA4B7;

    private ModuleCategory selected = ModuleCategory.VISUALS;
    private int scroll;
    private boolean enabledOnly;
    private String searchQuery = "";
    private boolean searchFocused;
    private ModuleEntry bindingModule;
    private boolean reservedKeyWarning;

    public ClickGuiScreen() {
        super(Component.literal("Pulse Reborn"));
    }

    private int panelWidth() { return Math.min(560, Math.max(300, width - 32)); }
    private int panelHeight() { return Math.min(370, Math.max(240, height - 32)); }
    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }
    private int sidebarWidth() { return Math.min(150, panelWidth() / 3); }
    private int listTop() { return top() + 104; }
    private int listBottom() { return top() + panelHeight() - 42; }
    private int rowHeight() { return isEnabled("Compact Mode") ? 32 : 43; }

    private List<ModuleEntry> visibleModules() {
        String query = searchQuery.trim().toLowerCase(java.util.Locale.ROOT);
        return ModuleManager.byCategory(selected).stream()
                .filter(module -> !enabledOnly || module.enabled())
                .filter(module -> query.isEmpty()
                        || module.name().toLowerCase(java.util.Locale.ROOT).contains(query)
                        || module.description().toLowerCase(java.util.Locale.ROOT).contains(query))
                .toList();
    }

    private static String keyName(int key) {
        if (key < 0) return "RMB bind";
        String name = GLFW.glfwGetKeyName(key, 0);
        return name == null ? "KEY " + key : name.toUpperCase(java.util.Locale.ROOT);
    }
    private static boolean isEnabled(String name) {
        return ModuleManager.all().stream().anyMatch(module -> module.name().equals(name) && module.enabled());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // Avoid Minecraft 1.21.11's once-per-frame background blur restriction.
        // A simple dim overlay keeps the GUI readable without triggering a second blur.
        g.fill(0, 0, width, height, 0x99000000);
        int x = left(), y = top(), w = panelWidth(), h = panelHeight();
        int side = sidebarWidth();

        g.fill(x, y, x + w, y + h, PANEL);
        g.fill(x, y, x + w, y + 3, PURPLE);
        g.fill(x, y + 3, x + side, y + h - 1, SIDEBAR);
        g.fill(x + side, y + 3, x + side + 1, y + h - 1, 0xFF373142);

        g.drawString(font, "Pulse Reborn", x + 17, y + 15, PURPLE, false);
        g.drawString(font, "v0.4.0  •  CLIENT", x + 17, y + 30, MUTED, false);
        g.drawString(font, "×", x + w - 24, y + 14, PURPLE, false);
        g.drawString(font, "Rise. Play. Create.", x + 17, y + 43, MUTED, false);

        int categoryY = y + 58;
        for (ModuleCategory category : ModuleCategory.values()) {
            int cy = categoryY + category.ordinal() * 37;
            boolean active = selected == category;
            if (active) {
                g.fill(x + 9, cy - 5, x + side - 9, cy + 25, PURPLE_DARK);
                g.fill(x + 9, cy - 5, x + 12, cy + 25, PURPLE);
            }
            long activeCount = ModuleManager.byCategory(category).stream().filter(ModuleEntry::enabled).count();
            String count = activeCount + "/" + ModuleManager.byCategory(category).size();
            g.drawString(font, category.title(), x + 22, cy + 5, active ? TEXT : MUTED, false);
            g.drawString(font, count, x + side - 35 - font.width(count), cy + 5, active ? PURPLE : MUTED, false);
        }

        int contentX = x + side + 17;
        int contentRight = x + w - 17;
        g.drawString(font, selected.title(), contentX, y + 59, TEXT, false);
        String filterLabel = enabledOnly ? "Enabled: ON" : "Enabled: OFF";
        int filterWidth = font.width(filterLabel) + 12;
        int filterX = contentRight - filterWidth;
        g.fill(filterX, y + 51, contentRight, y + 71, enabledOnly ? PURPLE_DARK : ROW);
        g.drawString(font, filterLabel, filterX + 6, y + 57, enabledOnly ? TEXT : MUTED, false);
        g.fill(contentX, y + 77, contentRight, y + 79, 0xFF383342);
        g.fill(contentX, y + 77, contentX + 58, y + 79, PURPLE);
        g.fill(contentX, y + 83, contentRight, y + 99, 0xFF24212E);
        g.fill(contentX, y + 83, contentRight, y + 84, searchFocused ? PURPLE : 0xFF494451);
        String searchLabel = searchQuery.isEmpty() ? "Search modules..." : searchQuery;
        int searchColor = searchQuery.isEmpty() ? MUTED : TEXT;
        g.drawString(font, searchLabel, contentX + 6, y + 87, searchColor, false);
        if (searchFocused) {
            int caretX = contentX + 6 + font.width(searchQuery);
            g.fill(caretX, y + 86, caretX + 1, y + 97, PURPLE);
        }

        List<ModuleEntry> modules = visibleModules();
        int row = rowHeight();
        g.enableScissor(contentX, listTop(), contentRight, listBottom());
        for (int i = 0; i < modules.size(); i++) {
            ModuleEntry module = modules.get(i);
            int ry = listTop() + i * row - scroll;
            if (ry + row - 4 < listTop() || ry > listBottom()) continue;
            boolean hovered = mouseX >= contentX && mouseX <= contentRight
                    && mouseY >= ry && mouseY <= ry + row - 4;
            g.fill(contentX, ry, contentRight, ry + row - 4, hovered ? ROW_HOVER : ROW);
            g.drawString(font, module.name(), contentX + 11, ry + 6, TEXT, false);
            if ("Zoom".equals(module.name()) || "FullBright".equals(module.name())
                    || "Auto Totem".equals(module.name()) || "Auto Refill".equals(module.name()) || "Auto Eat".equals(module.name()) || "Durability Warning".equals(module.name()) || "Entity Counter".equals(module.name())) {
                String setting = "Zoom".equals(module.name()) ? "FOV: " + ZoomFeature.zoomFov()
                        : "FullBright".equals(module.name()) ? "Gamma: " + FullBrightFeature.gammaPercent() + "%"
                        : "Auto Totem".equals(module.name()) ? "Trigger: " + AutoTotemFeature.healthThreshold() + " HP"
                        : "Auto Refill".equals(module.name()) ? "Refill at: " + AutoRefillFeature.lowStackThreshold()
                        : "Auto Eat".equals(module.name()) ? "Eat at: " + AutoEatFeature.hungerThreshold() + " food"
                        : "Entity Counter".equals(module.name()) ? "Range: " + EntityCounterFeature.radius() + " blocks"
                        : "Warn at: " + DurabilityWarningFeature.threshold() + "%";
                g.drawString(font, setting, contentX + 11, ry + 20, MUTED, false);
                int minusX = contentX + 83;
                int plusX = contentX + 108;
                int controlY = ry + (rowHeight() == 32 ? 14 : 17);
                g.fill(minusX, controlY, minusX + 20, controlY + 15, 0xFF393342);
                g.fill(plusX, controlY, plusX + 20, controlY + 15, PURPLE_DARK);
                g.drawString(font, "-", minusX + 7, controlY + 4, TEXT, false);
                g.drawString(font, "+", plusX + 6, controlY + 4, TEXT, false);
            } else {
                g.drawString(font, module.description(), contentX + 11, ry + 20, MUTED, false);
            }

            int toggleRight = contentRight - 10;
            int toggleLeft = toggleRight - 31;
            String bindLabel = bindingModule == module ? "PRESS KEY" : keyName(module.keybind());
            g.drawString(font, bindLabel, toggleLeft - font.width(bindLabel) - 8, ry + 6,
                    bindingModule == module ? PURPLE : MUTED, false);
            int toggleY = ry + 13;
            g.fill(toggleLeft, toggleY, toggleRight, toggleY + 15,
                    module.enabled() ? PURPLE : 0xFF55515F);
            int knobX = module.enabled() ? toggleRight - 12 : toggleLeft + 2;
            g.fill(knobX, toggleY + 2, knobX + 11, toggleY + 13, 0xFFFFFFFF);
        }
        if (modules.isEmpty()) {
            String emptyText = enabledOnly ? "No enabled modules in this category" : "No modules in this category";
            int emptyX = contentX + (contentRight - contentX - font.width(emptyText)) / 2;
            int emptyY = listTop() + (listBottom() - listTop()) / 2;
            g.drawString(font, emptyText, emptyX, emptyY, MUTED, false);
        }
        g.disableScissor();
        int visibleHeight = Math.max(1, listBottom() - listTop());
        int contentHeight = modules.size() * row;
        if (contentHeight > visibleHeight) {
            int trackX = contentRight - 4;
            g.fill(trackX, listTop(), trackX + 3, listBottom(), 0xFF393342);
            int thumbHeight = Math.max(18, visibleHeight * visibleHeight / contentHeight);
            int thumbTravel = visibleHeight - thumbHeight;
            int maxScroll = contentHeight - visibleHeight;
            int thumbY = listTop() + (maxScroll == 0 ? 0 : thumbTravel * scroll / maxScroll);
            g.fill(trackX, thumbY, trackX + 3, thumbY + thumbHeight, PURPLE);
        }

        g.fill(x + 12, y + h - 34, x + w - 12, y + h - 33, 0xFF373142);
        g.drawString(font, "Pulse Reborn 0.4.0  |  Fabric", x + 17, y + h - 23, MUTED, false);
        g.drawString(font, reservedKeyWarning ? "Reserved key — choose another" : "Right Shift  •  Esc",
                reservedKeyWarning ? x + 17 : x + w - 112, y + h - 23,
                reservedKeyWarning ? 0xFFFF8A8A : PURPLE, false);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        int x = left(), y = top(), side = sidebarWidth();
        if (button == 1) {
            int contentX = x + side + 17;
            int contentRight = x + panelWidth() - 17;
            if (mouseX >= contentX && mouseX <= contentRight
                    && mouseY >= listTop() && mouseY <= listBottom()) {
                int index = (int) ((mouseY - listTop() + scroll) / rowHeight());
                List<ModuleEntry> modules = visibleModules();
                if (index >= 0 && index < modules.size()) {
                    bindingModule = modules.get(index);
                    reservedKeyWarning = false;
                    searchFocused = false;
                    return true;
                }
            }
            return super.mouseClicked(click, doubleClick);
        }
        if (button != 0) return super.mouseClicked(click, doubleClick);
        int w = panelWidth();
        if (mouseX >= x + w - 38 && mouseX <= x + w - 8 && mouseY >= y + 6 && mouseY <= y + 34) {
            onClose();
            return true;
        }
        int categoryY = y + 58;
        for (ModuleCategory category : ModuleCategory.values()) {
            int cy = categoryY + category.ordinal() * 37;
            if (mouseX >= x + 9 && mouseX <= x + side - 9
                    && mouseY >= cy - 5 && mouseY <= cy + 25) {
                selected = category;
                scroll = 0;
                return true;
            }
        }

        int contentX = x + side + 17;
        int contentRight = x + panelWidth() - 17;
        if (mouseX >= contentX && mouseX <= contentRight && mouseY >= y + 83 && mouseY <= y + 99) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;
        String filterLabel = enabledOnly ? "Enabled: ON" : "Enabled: OFF";
        int filterWidth = font.width(filterLabel) + 12;
        int filterX = contentRight - filterWidth;
        if (mouseX >= filterX && mouseX <= contentRight && mouseY >= y + 51 && mouseY <= y + 71) {
            enabledOnly = !enabledOnly;
            scroll = 0;
            return true;
        }
        if (mouseX >= contentX && mouseX <= contentRight
                && mouseY >= listTop() && mouseY <= listBottom()) {
            int index = (int) ((mouseY - listTop() + scroll) / rowHeight());
            List<ModuleEntry> modules = visibleModules();
            if (index >= 0 && index < modules.size()) {
                ModuleEntry clicked = modules.get(index);
                int rowY = listTop() + index * rowHeight() - scroll;
                int controlY = rowY + (rowHeight() == 32 ? 14 : 17);
                if (("Zoom".equals(clicked.name()) || "FullBright".equals(clicked.name())
                        || "Auto Totem".equals(clicked.name()) || "Auto Refill".equals(clicked.name()) || "Auto Eat".equals(clicked.name()) || "Durability Warning".equals(clicked.name()) || "Entity Counter".equals(clicked.name()))
                        && mouseY >= controlY && mouseY <= controlY + 15) {
                    if (mouseX >= contentX + 83 && mouseX <= contentX + 103) {
                        if ("Zoom".equals(clicked.name())) ZoomFeature.setZoomFov(ZoomFeature.zoomFov() - 5);
                        else if ("FullBright".equals(clicked.name())) FullBrightFeature.setGammaPercent(FullBrightFeature.gammaPercent() - 5);
                        else if ("Auto Totem".equals(clicked.name())) AutoTotemFeature.setHealthThreshold(AutoTotemFeature.healthThreshold() - 1);
                        else if ("Auto Refill".equals(clicked.name())) AutoRefillFeature.setLowStackThreshold(AutoRefillFeature.lowStackThreshold() - 1);
                        else if ("Auto Eat".equals(clicked.name())) AutoEatFeature.setHungerThreshold(AutoEatFeature.hungerThreshold() - 1);
                        else if ("Entity Counter".equals(clicked.name())) EntityCounterFeature.setRadius(EntityCounterFeature.radius() - 4);
                        else DurabilityWarningFeature.setThreshold(DurabilityWarningFeature.threshold() - 1);
                        return true;
                    }
                    if (mouseX >= contentX + 108 && mouseX <= contentX + 128) {
                        if ("Zoom".equals(clicked.name())) ZoomFeature.setZoomFov(ZoomFeature.zoomFov() + 5);
                        else if ("FullBright".equals(clicked.name())) FullBrightFeature.setGammaPercent(FullBrightFeature.gammaPercent() + 5);
                        else if ("Auto Totem".equals(clicked.name())) AutoTotemFeature.setHealthThreshold(AutoTotemFeature.healthThreshold() + 1);
                        else if ("Auto Refill".equals(clicked.name())) AutoRefillFeature.setLowStackThreshold(AutoRefillFeature.lowStackThreshold() + 1);
                        else if ("Auto Eat".equals(clicked.name())) AutoEatFeature.setHungerThreshold(AutoEatFeature.hungerThreshold() + 1);
                        else if ("Entity Counter".equals(clicked.name())) EntityCounterFeature.setRadius(EntityCounterFeature.radius() + 4);
                        else DurabilityWarningFeature.setThreshold(DurabilityWarningFeature.threshold() + 1);
                        return true;
                    }
                }
                clicked.toggle();
                return true;
            }
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX < left() + sidebarWidth() || mouseX > left() + panelWidth() - 10
                || mouseY < listTop() || mouseY > listBottom()) return false;
        int visibleHeight = Math.max(0, listBottom() - listTop());
        int contentHeight = visibleModules().size() * rowHeight();
        int maxScroll = Math.max(0, contentHeight - visibleHeight);
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (verticalAmount * rowHeight())));
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (!searchFocused) return super.charTyped(event);
        int codePoint = event.codepoint();
        if (Character.isISOControl(codePoint) || searchQuery.length() >= 48) return true;
        searchQuery += new String(Character.toChars(codePoint));
        scroll = 0;
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (bindingModule != null) {
            int key = event.key();
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                bindingModule = null;
                return true;
            }
            if (key == GLFW.GLFW_KEY_BACKSPACE) {
                bindingModule.setKeybind(-1);
                bindingModule = null;
                return true;
            }
            if (key > 0) {
                if (PulseRebornClient.isReservedKey(key)) {
                    reservedKeyWarning = true;
                    return true;
                }
                reservedKeyWarning = false;
                for (ModuleEntry module : ModuleManager.all()) {
                    if (module != bindingModule && module.keybind() == key) module.setKeybind(-1);
                }
                bindingModule.setKeybind(key);
                bindingModule = null;
                return true;
            }
            return true;
        }
        if (searchFocused && event.key() == GLFW.GLFW_KEY_BACKSPACE) {
            if (!searchQuery.isEmpty()) {
                int end = searchQuery.offsetByCodePoints(searchQuery.length(), -1);
                searchQuery = searchQuery.substring(0, end);
                scroll = 0;
            }
            return true;
        }
        if (searchFocused && event.key() == GLFW.GLFW_KEY_ESCAPE) {
            searchFocused = false;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
