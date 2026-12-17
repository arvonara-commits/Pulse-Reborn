package com.pulsereborn.gui;

import com.pulsereborn.module.ModuleCategory;
import com.pulsereborn.module.ModuleEntry;
import com.pulsereborn.module.ModuleManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Simple HUD editor for enabling and disabling live HUD widgets. */
public final class HudEditorScreen extends Screen {
    private static final int PURPLE = 0xFF9B5CFF;
    private static final int PANEL = 0xF014141D;
    private static final int ROW = 0xE9252432;
    private static final int TEXT = 0xFFF2EFF8;
    private static final int MUTED = 0xFFAAA4B7;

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
        g.drawString(font, "Click a widget to enable or disable it", x + 14, y + 29, MUTED, false);

        List<ModuleEntry> widgets = ModuleManager.byCategory(ModuleCategory.HUD);
        int rowY = y + 54;
        for (int i = 0; i < widgets.size(); i++) {
            ModuleEntry module = widgets.get(i);
            int topRow = rowY + i * 27;
            boolean hovered = mouseX >= x + 12 && mouseX <= r - 12
                    && mouseY >= topRow && mouseY < topRow + 23;
            g.fill(x + 12, topRow, r - 12, topRow + 23, hovered ? 0xFF30283D : ROW);
            g.drawString(font, module.name(), x + 20, topRow + 7, TEXT, false);
            String state = module.enabled() ? "ON" : "OFF";
            int stateColor = module.enabled() ? PURPLE : MUTED;
            g.drawString(font, state, r - 43, topRow + 7, stateColor, false);
        }
        g.drawString(font, "H / Esc — close", x + 14, y + 278, MUTED, false);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (click.button() != 0) return super.mouseClicked(click, doubleClick);
        int x = left(), y = top();
        int rowY = y + 54;
        int index = (int) ((click.y() - rowY) / 27.0);
        List<ModuleEntry> widgets = ModuleManager.byCategory(ModuleCategory.HUD);
        if (click.x() >= x + 12 && click.x() <= right() - 12
                && click.y() >= rowY && index >= 0 && index < widgets.size()
                && click.y() < rowY + widgets.size() * 27) {
            widgets.get(index).toggle();
            return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
