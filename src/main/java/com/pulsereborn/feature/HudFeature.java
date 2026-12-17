package com.pulsereborn.feature;

import com.pulsereborn.module.ModuleEntry;
import com.pulsereborn.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Lightweight client-only HUD widgets. No packets or server-side interaction. */
public final class HudFeature {
    private static final int PURPLE = 0xFFB36BFF;
    private static final int TEXT = 0xFFF4F0FA;
    private static final int PANEL = 0xA9161420;

    private HudFeature() {}

    public static void register() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("pulse_reborn", "client_hud"),
                HudFeature::render
        );
    }

    private static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.player == null || client.options.hideGui) return;

        int x = HudLayout.x();
        int y = HudLayout.y();
        if (enabled("Watermark")) {
            String label = "Pulse Reborn 0.4.0";
            graphics.fill(x - 4, y - 3, x + client.font.width(label) + 5, y + 12, PANEL);
            graphics.fill(x - 4, y - 3, x - 2, y + 12, PURPLE);
            graphics.drawString(client.font, label, x, y, PURPLE, true);
            y += 19;
        }
        if (enabled("FPS Counter")) {
            graphics.drawString(client.font, "FPS: " + client.getFps(), x, y, TEXT, true);
            y += 10;
        }
        if (enabled("Coordinates")) {
            String coords = String.format(java.util.Locale.ROOT, "XYZ: %.1f / %.1f / %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ());
            graphics.drawString(client.font, coords, x, y, TEXT, true);
            y += 10;
        }
        if (enabled("Clock")) {
            String clock = "Time: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            graphics.drawString(client.font, clock, x, y, TEXT, true);
            y += 10;
        }
        if (enabled("Ping") && client.getConnection() != null) {
            var playerInfo = client.getConnection().getPlayerInfo(client.player.getUUID());
            if (playerInfo != null) {
                graphics.drawString(client.font, "Ping: " + playerInfo.getLatency() + " ms", x, y, TEXT, true);
                y += 10;
            }
        }
        if (enabled("Motion View")) {
            var velocity = client.player.getDeltaMovement();
            double horizontalSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z) * 20.0;
            graphics.drawString(client.font,
                    String.format(java.util.Locale.ROOT, "Speed: %.2f m/s  Y: %.2f", horizontalSpeed, velocity.y * 20.0),
                    x, y, TEXT, true);
            y += 10;
        }
        if (enabled("Armor Status")) {
            int armorY = graphics.guiHeight() - 12;
            int slot = 0;
            for (var stack : List.of(
                    client.player.getItemBySlot(EquipmentSlot.HEAD),
                    client.player.getItemBySlot(EquipmentSlot.CHEST),
                    client.player.getItemBySlot(EquipmentSlot.LEGS),
                    client.player.getItemBySlot(EquipmentSlot.FEET))) {
                if (!stack.isEmpty() && stack.getMaxDamage() > 0) {
                    int remaining = Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
                    int percent = Math.round(remaining * 100.0F / stack.getMaxDamage());
                    String label = "Armor " + (slot + 1) + ": " + percent + "%";
                    int color = percent <= 20 ? 0xFFFF5555 : percent <= 50 ? 0xFFFFC45C : TEXT;
                    int width = client.font.width(label);
                    graphics.fill(3, armorY - 2, width + 11, armorY + 10, PANEL);
                    graphics.fill(3, armorY - 2, 5, armorY + 10, PURPLE);
                    graphics.drawString(client.font, label, 8, armorY, color, true);
                    armorY -= 14;
                }
                slot++;
            }
        }
        if (enabled("Array List")) {
            List<String> active = new ArrayList<>();
            for (ModuleEntry module : ModuleManager.all()) {
                if (module.enabled()
                        && module.category() != com.pulsereborn.module.ModuleCategory.HUD
                        && module.category() != com.pulsereborn.module.ModuleCategory.SETTINGS) {
                    active.add(module.name());
                }
            }
            int right = graphics.guiWidth() - 7;
            int lineY = 7;
            for (String name : active) {
                int width = client.font.width(name);
                graphics.fill(right - width - 7, lineY - 2, right + 3, lineY + 10, PANEL);
                graphics.fill(right + 1, lineY - 2, right + 3, lineY + 10, PURPLE);
                graphics.drawString(client.font, name, right - width - 3, lineY, TEXT, true);
                lineY += 13;
            }
        }
        if (enabled("Notifications")) {
            NotificationFeature.render(client, graphics);
        }
    }

    private static boolean enabled(String name) {
        return ModuleManager.all().stream().anyMatch(module -> module.name().equals(name) && module.enabled());
    }
}
