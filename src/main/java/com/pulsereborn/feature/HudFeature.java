package com.pulsereborn.feature;

import com.pulsereborn.module.ModuleEntry;
import com.pulsereborn.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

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

    private static void render(GuiGraphics g, net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.player == null || client.options.hideGui) return;

        if (enabled("Crosshair Dot")) {
            int centerX = g.guiWidth() / 2;
            int centerY = g.guiHeight() / 2;
            g.fill(centerX - 2, centerY - 2, centerX + 3, centerY + 3, 0xCC0A0810);
            int dotColor = client.crosshairPickEntity instanceof LivingEntity target && target.isAlive()
                    ? 0xFFFF626F : HudLayout.color("Crosshair Dot", PURPLE);
            g.fill(centerX - 1, centerY - 1, centerX + 2, centerY + 2, dotColor);
        }

        drawText(client, g, "Watermark", "Pulse Reborn 0.4.0", PURPLE, true);
        if (enabled("Friends HUD")) {
            String friendsText = FriendManager.onlineSummary(client);
            if (!friendsText.isEmpty()) drawText(client, g, "Friends HUD", friendsText, 0xFF79DFA5, false);
        }
        if (enabled("Waypoint HUD")) {
            String waypointText = MarkerManager.nearestText(client);
            if (!waypointText.isEmpty()) drawText(client, g, "Waypoint HUD", waypointText, PURPLE, false);
        }
        if (enabled("Target HUD") && client.crosshairPickEntity instanceof LivingEntity target
                && target != client.player && target.isAlive()) {
            double distance = client.player.distanceTo(target);
            String targetText = String.format(java.util.Locale.ROOT, "%s  |  %.1f HP  |  %.1fm",
                    target.getName().getString(), target.getHealth(), distance);
            int targetColor = target.getHealth() <= 6.0F ? 0xFFFF7777 : PURPLE;
            drawText(client, g, "Target HUD", targetText, targetColor, false);
            if (enabled("HUD Bars")) drawBar(g, "Target HUD", HudLayout.x("Target HUD"),
                    HudLayout.y("Target HUD") + 11, target.getHealth() / Math.max(1.0F, target.getMaxHealth()), targetColor);
        }
        if (enabled("Keystrokes")) {
            int keyX = HudLayout.x("Keystrokes");
            int keyY = HudLayout.y("Keystrokes");
            int accent = HudLayout.color("Keystrokes", PURPLE);
            drawKey(g, client, "W", keyX + 20, keyY, client.options.keyUp.isDown(), accent);
            drawKey(g, client, "A", keyX, keyY + 19, client.options.keyLeft.isDown(), accent);
            drawKey(g, client, "S", keyX + 20, keyY + 19, client.options.keyDown.isDown(), accent);
            drawKey(g, client, "D", keyX + 40, keyY + 19, client.options.keyRight.isDown(), accent);
            drawKey(g, client, "SHIFT", keyX, keyY + 38, client.options.keyShift.isDown(), accent, 38);
            drawKey(g, client, "SPACE", keyX + 40, keyY + 38, client.options.keyJump.isDown(), accent, 38);
        }

        if (enabled("Quick Marker Display") && QuickMarkerFeature.isActive()) {
            String markerText = QuickMarkerFeature.displayText(client);
            int markerX = HudLayout.x("Quick Marker Display");
            int markerY = HudLayout.hasCustomY("Quick Marker Display")
                    ? HudLayout.y("Quick Marker Display") : g.guiHeight() - 24;
            int markerAccent = HudLayout.color("Quick Marker Display", PURPLE);
            g.fill(markerX - 4, markerY - 3, markerX + client.font.width(markerText) + 5, markerY + 12, PANEL);
            g.fill(markerX - 4, markerY - 3, markerX - 2, markerY + 12, markerAccent);
            g.drawString(client.font, markerText, markerX, markerY, TEXT, true);
        }
        drawText(client, g, "FPS Counter", "FPS: " + client.getFps(), TEXT, false);
        drawText(client, g, "Coordinates",
                String.format(java.util.Locale.ROOT, "XYZ: %.1f / %.1f / %.1f",
                        client.player.getX(), client.player.getY(), client.player.getZ()), TEXT, false);
        drawText(client, g, "Clock", "Time: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")), TEXT, false);
        if (enabled("CPS Counter")) drawText(client, g, "CPS Counter", SessionStatsFeature.cpsText(), TEXT, false);
        if (enabled("Session Timer")) drawText(client, g, "Session Timer", SessionStatsFeature.sessionText(), TEXT, false);
        if (enabled("World Time") && client.level != null) {
            long ticks = Math.floorMod(client.level.getDayTime() + 6000L, 24000L);
            int hours = (int) (ticks / 1000L);
            int minutes = (int) ((ticks % 1000L) * 60L / 1000L);
            drawText(client, g, "World Time",
                    String.format(java.util.Locale.ROOT, "World Time: %02d:%02d", hours, minutes), TEXT, false);
        }

        if (enabled("Biome") && client.level != null) {
            String biome = client.level.getBiome(client.player.blockPosition()).unwrapKey()
                    .map(key -> key.identifier().toString()).orElse("unknown");
            int separator = biome.indexOf(':');
            if (separator >= 0) biome = biome.substring(separator + 1);
            drawText(client, g, "Biome", "Biome: " + biome, TEXT, false);
        }

        if (enabled("Day Counter") && client.level != null) {
            long day = Math.floorDiv(client.level.getDayTime(), 24000L) + 1L;
            drawText(client, g, "Day Counter", "Day: " + day, TEXT, false);
        }

        if (enabled("Dimension") && client.level != null) {
            String dimension = client.level.dimension().identifier().toString();
            int separator = dimension.indexOf(':');
            if (separator >= 0) dimension = dimension.substring(separator + 1);
            drawText(client, g, "Dimension", "Dimension: " + dimension, TEXT, false);
        }

        if (enabled("Light Level") && client.level != null) {
            int light = client.level.getMaxLocalRawBrightness(client.player.blockPosition());
            int lightColor = light <= 7 ? 0xFFFFC45C : TEXT;
            drawText(client, g, "Light Level", "Light: " + light + "/15", lightColor, false);
        }

        if (enabled("Portal Coordinates") && client.level != null) {
            double scale = client.level.dimension().equals(Level.OVERWORLD) ? 0.125D
                    : client.level.dimension().equals(Level.NETHER) ? 8.0D : 0.0D;
            if (scale > 0.0D) {
                int portalX = (int) Math.floor(client.player.getX() * scale);
                int portalZ = (int) Math.floor(client.player.getZ() * scale);
                String destination = scale < 1.0D ? "Nether" : "Overworld";
                drawText(client, g, "Portal Coordinates",
                        destination + ": " + portalX + " / " + portalZ, TEXT, false);
            }
        }

        if (enabled("Chunk Coordinates")) {
            int chunkX = client.player.blockPosition().getX() >> 4;
            int chunkZ = client.player.blockPosition().getZ() >> 4;
            drawText(client, g, "Chunk Coordinates",
                    "Chunk: " + chunkX + " / " + chunkZ, TEXT, false);
        }

        if (enabled("Direction")) {
            String[] directions = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
            int directionIndex = Math.floorMod((int) Math.floor((client.player.getYRot() + 22.5F) / 45.0F), 8);
            int yaw = Math.floorMod(Math.round(client.player.getYRot()), 360);
            drawText(client, g, "Direction", "Facing: " + directions[directionIndex] + " (" + yaw + "°)", TEXT, false);
        }

        if (enabled("Speedometer")) {
            var velocity = client.player.getDeltaMovement();
            double kmh = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z) * 20.0D * 3.6D;
            int speedColor = kmh >= 36.0D ? 0xFFFF7777 : kmh >= 18.0D ? 0xFFFFC45C : TEXT;
            drawText(client, g, "Speedometer", String.format(java.util.Locale.ROOT, "Speed: %.1f km/h", kmh), speedColor, false);
            if (enabled("HUD Bars")) drawBar(g, "Speedometer", HudLayout.x("Speedometer"), HudLayout.y("Speedometer") + 11,
                    (float) (kmh / 36.0D), HudLayout.color("Speedometer", speedColor));
        }

        if (enabled("Attack Indicator")) {
            float attackStrength = Math.max(0.0F, Math.min(1.0F, client.player.getAttackStrengthScale(0.0F)));
            int attackColor = attackStrength >= 0.99F ? 0xFF79DFA5
                    : attackStrength >= 0.8F ? 0xFFFFC45C : HudLayout.color("Attack Indicator", PURPLE);
            String attackText = attackStrength >= 0.99F ? "Attack: READY"
                    : String.format(java.util.Locale.ROOT, "Attack: %.0f%%", attackStrength * 100.0F);
            drawText(client, g, "Attack Indicator", attackText, attackColor, false);
            if (enabled("HUD Bars")) drawBar(g, "Attack Indicator",
                    HudLayout.x("Attack Indicator"), HudLayout.y("Attack Indicator") + 11,
                    attackStrength, HudLayout.color("Attack Indicator", attackColor));
        }

        if (enabled("Low Health Alert") && client.player.getHealth() + client.player.getAbsorptionAmount() <= 6.0F) {
            drawText(client, g, "Low Health Alert", "LOW HEALTH — " + String.format(java.util.Locale.ROOT, "%.1f HP",
                    client.player.getHealth() + client.player.getAbsorptionAmount()), 0xFFFF5555, true);
        }

        if (enabled("Food Warning") && client.player.getFoodData().getFoodLevel() <= 6) {
            drawText(client, g, "Food Warning", "LOW FOOD — " + client.player.getFoodData().getFoodLevel() + "/20",
                    0xFFFFC45C, true);
        }

        if (enabled("Elytra Warning")) {
            var elytra = client.player.getItemBySlot(EquipmentSlot.CHEST);
            if (elytra.is(Items.ELYTRA) && elytra.getMaxDamage() > 0) {
                int remaining = Math.max(0, elytra.getMaxDamage() - elytra.getDamageValue());
                int percent = Math.round(remaining * 100.0F / elytra.getMaxDamage());
                if (percent <= 25) {
                    drawText(client, g, "Elytra Warning", "ELYTRA LOW — " + percent + "%", 
                            percent <= 10 ? 0xFFFF5555 : 0xFFFFC45C, true);
                }
            }
        }

        if (enabled("Held Item Warning")) {
            var heldWarningStack = client.player.getMainHandItem();
            if (!heldWarningStack.isEmpty() && heldWarningStack.isDamageableItem()) {
                int remaining = Math.max(0, heldWarningStack.getMaxDamage() - heldWarningStack.getDamageValue());
                int percent = Math.round(remaining * 100.0F / heldWarningStack.getMaxDamage());
                if (percent <= 15) {
                    drawText(client, g, "Held Item Warning",
                            "ITEM BREAKING — " + percent + "%", 
                            percent <= 5 ? 0xFFFF5555 : 0xFFFFC45C, true);
                }
            }
        }

        if (enabled("Health")) {
            float health = client.player.getHealth();
            float absorption = client.player.getAbsorptionAmount();
            String healthText = String.format(java.util.Locale.ROOT, "Health: %.1f", health);
            if (absorption > 0.0F) healthText += String.format(java.util.Locale.ROOT, " (+%.1f)", absorption);
            drawText(client, g, "Health", healthText, TEXT, false);
            if (enabled("HUD Bars")) drawBar(g, "Health", HudLayout.x("Health"), HudLayout.y("Health") + 11,
                    client.player.getHealth() / Math.max(1.0F, client.player.getMaxHealth()), 0xFFFF5555);
        }

        if (enabled("XP Level")) {
            int level = client.player.experienceLevel;
            float progress = client.player.experienceProgress;
            drawText(client, g, "XP Level",
                    String.format(java.util.Locale.ROOT, "Level: %d  Progress: %.0f%%", level, progress * 100.0F),
                    TEXT, false);
            if (enabled("HUD Bars")) drawBar(g, "XP Level", HudLayout.x("XP Level"), HudLayout.y("XP Level") + 11,
                    progress, HudLayout.color("XP Level", PURPLE));
        }

        if (enabled("Status Effects")) {
            var activeEffects = client.player.getActiveEffects();
            if (activeEffects.isEmpty()) {
                drawText(client, g, "Status Effects", "Effects: none", TEXT, false);
            } else {
                StringBuilder effectsText = new StringBuilder("Effects: ");
                int shown = 0;
                for (var effect : activeEffects) {
                    if (shown >= 3) break;
                    if (shown > 0) effectsText.append("  |  ");
                    String effectName = effect.getEffect().value().getDisplayName().getString();
                    effectsText.append(effectName);
                    if (effect.getAmplifier() > 0) effectsText.append(" ").append(effect.getAmplifier() + 1);
                    int ticks = effect.getDuration();
                    String duration = ticks < 0 ? "∞"
                            : String.format(java.util.Locale.ROOT, "%d:%02d", ticks / 1200, (ticks / 20) % 60);
                    effectsText.append(" ").append(duration);
                    shown++;
                }
                int remaining = activeEffects.size() - shown;
                if (remaining > 0) effectsText.append("  +").append(remaining);
                drawText(client, g, "Status Effects", effectsText.toString(), TEXT, false);
            }
        }

        if (enabled("Entity Counter")) {
            drawText(client, g, "Entity Counter", EntityCounterFeature.displayText(), TEXT, false);
        }

        if (enabled("Food Level")) {
            var foodData = client.player.getFoodData();
            int foodLevel = foodData.getFoodLevel();
            float saturation = foodData.getSaturationLevel();
            int foodColor = foodLevel <= 6 ? 0xFFFF5555 : foodLevel <= 12 ? 0xFFFFC45C : TEXT;
            drawText(client, g, "Food Level",
                    String.format(java.util.Locale.ROOT, "Food: %d/20  Sat: %.1f", foodLevel, saturation),
                    foodColor, false);
            if (enabled("HUD Bars")) drawBar(g, "Food Level", HudLayout.x("Food Level"), HudLayout.y("Food Level") + 11,
                    foodLevel / 20.0F, 0xFFFFC45C);
        }

        if (enabled("Held Item")) {
            var held = client.player.getMainHandItem();
            if (!held.isEmpty()) {
                String heldText = held.getHoverName().getString() + " x" + held.getCount();
                if (held.isDamageableItem()) {
                    int remaining = Math.max(0, held.getMaxDamage() - held.getDamageValue());
                    int percent = Math.round(remaining * 100.0F / held.getMaxDamage());
                    heldText += String.format(java.util.Locale.ROOT, " (%d%%)", percent);
                }
                drawText(client, g, "Held Item", heldText, TEXT, false);
            }
        }

        if (enabled("Offhand Item")) {
            var offhandStack = client.player.getOffhandItem();
            if (!offhandStack.isEmpty()) {
                String offhandText = offhandStack.getHoverName().getString() + " x" + offhandStack.getCount();
                if (offhandStack.isDamageableItem()) {
                    int remaining = Math.max(0, offhandStack.getMaxDamage() - offhandStack.getDamageValue());
                    int percent = Math.round(remaining * 100.0F / offhandStack.getMaxDamage());
                    offhandText += String.format(java.util.Locale.ROOT, " (%d%%)", percent);
                }
                drawText(client, g, "Offhand Item", "Offhand: " + offhandText, TEXT, false);
            }
        }

        if (enabled("Arrow Counter")) {
            int arrows = 0;
            var inventory = client.player.getInventory();
            for (int slot = 0; slot < 36; slot++) {
                var stack = inventory.getItem(slot);
                if (stack.is(Items.ARROW) || stack.is(Items.SPECTRAL_ARROW) || stack.is(Items.TIPPED_ARROW)) {
                    arrows += stack.getCount();
                }
            }
            drawText(client, g, "Arrow Counter", "Arrows: " + arrows, TEXT, false);
        }

        if (enabled("Rocket Counter")) {
            int rockets = 0;
            var inventory = client.player.getInventory();
            for (int slot = 0; slot < 36; slot++) {
                var stack = inventory.getItem(slot);
                if (stack.is(Items.FIREWORK_ROCKET)) rockets += stack.getCount();
            }
            drawText(client, g, "Rocket Counter", "Rockets: " + rockets, TEXT, false);
        }

        if (enabled("Totem Counter")) {
            int totems = 0;
            var inventory = client.player.getInventory();
            for (int slot = 0; slot < 36; slot++) {
                var stack = inventory.getItem(slot);
                if (stack.is(Items.TOTEM_OF_UNDYING)) totems += stack.getCount();
            }
            var offhand = inventory.getItem(40);
            if (offhand.is(Items.TOTEM_OF_UNDYING)) totems += offhand.getCount();
            drawText(client, g, "Totem Counter", "Totems: " + totems, TEXT, false);
        }

        if (enabled("Totem Warning") && client.player.getHealth() + client.player.getAbsorptionAmount() <= AutoTotemFeature.healthThreshold()
                && !client.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
            boolean hasTotem = false;
            var inventory = client.player.getInventory();
            for (int slot = 0; slot < 36; slot++) {
                if (inventory.getItem(slot).is(Items.TOTEM_OF_UNDYING)) {
                    hasTotem = true;
                    break;
                }
            }
            drawText(client, g, "Totem Warning",
                    hasTotem ? "TOTEM NOT EQUIPPED" : "NO TOTEM AVAILABLE",
                    hasTotem ? 0xFFFFC45C : 0xFFFF5555, true);
        }

        if (enabled("Ping") && client.getConnection() != null) {
            var info = client.getConnection().getPlayerInfo(client.player.getUUID());
            if (info != null) drawText(client, g, "Ping", "Ping: " + info.getLatency() + " ms", TEXT, false);
        }

        if (enabled("Motion View")) {
            var velocity = client.player.getDeltaMovement();
            double speed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z) * 20.0;
            drawText(client, g, "Motion View",
                    String.format(java.util.Locale.ROOT, "Speed: %.2f m/s  Y: %.2f", speed, velocity.y * 20.0), TEXT, false);
        }

        if (enabled("Durability Warning")) {
            String weakestPiece = null;
            int weakestPercent = 101;
            String[] armorNames = {"Helmet", "Chestplate", "Leggings", "Boots"};
            EquipmentSlot[] armorSlots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; i < armorSlots.length; i++) {
                var stack = client.player.getItemBySlot(armorSlots[i]);
                if (stack.isEmpty() || stack.getMaxDamage() <= 0) continue;
                int remaining = Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
                int percent = Math.round(remaining * 100.0F / stack.getMaxDamage());
                if (percent < weakestPercent) {
                    weakestPercent = percent;
                    weakestPiece = armorNames[i];
                }
            }
            if (weakestPiece != null && weakestPercent <= DurabilityWarningFeature.threshold()) {
                drawText(client, g, "Durability Warning",
                        weakestPiece + " durability: " + weakestPercent + "%", 0xFFFF5555, true);
            }
        }

        if (enabled("Armor Warning")) {
            StringBuilder missing = new StringBuilder();
            EquipmentSlot[] requiredSlots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            String[] requiredNames = {"Helmet", "Chestplate", "Leggings", "Boots"};
            for (int i = 0; i < requiredSlots.length; i++) {
                if (client.player.getItemBySlot(requiredSlots[i]).isEmpty()) {
                    if (!missing.isEmpty()) missing.append(", ");
                    missing.append(requiredNames[i]);
                }
            }
            if (!missing.isEmpty()) {
                drawText(client, g, "Armor Warning", "Missing armor: " + missing, 0xFFFF7777, true);
            }
        }

        if (enabled("Armor Status")) {
            int x = HudLayout.x("Armor Status");
            int y = HudLayout.y("Armor Status");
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
                    if (enabled("HUD Backgrounds")) g.fill(x - 4, y - 2, x + client.font.width(label) + 5, y + 13, PANEL);
                    g.drawString(client.font, label, x, y, HudLayout.color("Armor Status", color), true);
                    int barWidth = 38;
                    int barY = y + 10;
                    g.fill(x, barY, x + barWidth, barY + 3, 0xFF393342);
                    int fillWidth = Math.round(barWidth * percent / 100.0F);
                    int barColor = percent <= 20 ? 0xFFFF5555 : percent <= 50 ? 0xFFFFC45C : HudLayout.color("Armor Status", PURPLE);
                    if (fillWidth > 0) g.fill(x, barY, x + fillWidth, barY + 3, barColor);
                    y += 19;
                }
                slot++;
            }
        }

        if (enabled("Array List")) {
            int right = HudLayout.hasCustomX("Array List") ? HudLayout.x("Array List") : g.guiWidth() - 7;
            int y = HudLayout.y("Array List");
            for (ModuleEntry module : ModuleManager.all()) {
                if (module.enabled()
                        && module.category() != com.pulsereborn.module.ModuleCategory.HUD
                        && module.category() != com.pulsereborn.module.ModuleCategory.SETTINGS) {
                    int w = client.font.width(module.name());
                    if (enabled("HUD Backgrounds")) g.fill(right - w - 7, y - 2, right + 3, y + 10, PANEL);
                    int accent = HudLayout.color("Array List", PURPLE);
                    g.fill(right + 1, y - 2, right + 3, y + 10, accent);
                    g.drawString(client.font, module.name(), right - w - 3, y, HudLayout.color("Array List", TEXT), true);
                    y += 13;
                }
            }
        }
        if (enabled("Notifications")) {
            int notificationRight = HudLayout.hasCustomX("Notifications") ? HudLayout.x("Notifications") : g.guiWidth() - 8;
            NotificationFeature.render(client, g, notificationRight, HudLayout.y("Notifications"), enabled("HUD Backgrounds"));
        }
    }

    private static void drawKey(GuiGraphics g, Minecraft client, String label, int x, int y,
                                boolean pressed, int accent) {
        drawKey(g, client, label, x, y, pressed, accent, 18);
    }

    private static void drawKey(GuiGraphics g, Minecraft client, String label, int x, int y,
                                boolean pressed, int accent, int width) {
        int background = pressed ? accent : 0xCC161420;
        int textColor = pressed ? 0xFF17121F : TEXT;
        g.fill(x, y, x + width, y + 16, background);
        g.fill(x, y, x + width, y + 1, pressed ? 0xFFFFFFFF : 0xFF51485D);
        int textX = x + (width - client.font.width(label)) / 2;
        g.drawString(client.font, label, textX, y + 4, textColor, false);
    }
    private static void drawBar(GuiGraphics g, String module, int x, int y, float progress, int color) {
        int width = 72;
        float clamped = Math.max(0.0F, Math.min(1.0F, progress));
        g.fill(x, y, x + width, y + 4, 0xFF393342);
        int filled = Math.round(width * clamped);
        if (filled > 0) g.fill(x, y, x + filled, y + 4, color);
    }

    private static void drawText(Minecraft client, GuiGraphics g, String module, String value, int color, boolean panel) {
        if (!enabled(module)) return;
        int x = HudLayout.x(module);
        int y = HudLayout.y(module);
        float scale = HudLayout.scale(module) / 100.0F;
        int accent = HudLayout.color(module, PURPLE);
        g.pose().pushMatrix();
        g.pose().translate((float) x, (float) y);
        g.pose().scale(scale, scale);
        if (panel || enabled("HUD Backgrounds")) {
            g.fill(-4, -3, client.font.width(value) + 5, 12, PANEL);
            g.fill(-4, -3, -2, 12, accent);
        }
        g.drawString(client.font, value, 0, 0, HudLayout.color(module, color), true);
        g.pose().popMatrix();
    }

    private static boolean enabled(String name) {
        return ModuleManager.all().stream().anyMatch(module -> module.name().equals(name) && module.enabled());
    }
}
