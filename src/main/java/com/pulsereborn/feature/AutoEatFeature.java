package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BlockItem;
import net.minecraft.core.component.DataComponents;
import org.lwjgl.glfw.GLFW;

/** Automatically eats food from the hotbar when the hunger bar is not full. */
public final class AutoEatFeature {
    private static int hungerThreshold = 18;
    private static int originalSlot = -1;
    private static int autoSlot = -1;
    private static boolean startedUsingFood;
    private static boolean ownsUseKey;
    private static boolean manualOverride;
    private static Player lastPlayer;
    private static net.minecraft.client.multiplayer.ClientLevel lastLevel;

    private AutoEatFeature() {}

    public static void tick(boolean enabled) {
        Minecraft client = Minecraft.getInstance();
        Player player = client.player;
        if (player != null && client.level != null
                && (player != lastPlayer || client.level != lastLevel)) {
            // Never restore a previous session's hotbar slot onto a respawned/new player.
            releaseUseKey(client);
            clearState(client, false);
            manualOverride = false;
            lastPlayer = player;
            lastLevel = client.level;
        }
        if (!enabled || player == null || client.level == null || client.gameMode == null || client.screen != null
                || player.isDeadOrDying() || player.isSpectator() || !player.getFoodData().needsFood()
                || player.getFoodData().getFoodLevel() > hungerThreshold) {
            stop(client);
            return;
        }

        if (manualOverride) return;

        int selected = player.getInventory().getSelectedSlot();
        if (autoSlot >= 0 && selected != autoSlot) {
            // Respect a manual hotbar change instead of fighting the player.
            releaseUseKey(client);
            manualOverride = true;
            clearState(client, false);
            return;
        }

        if (player.isUsingItem() && !startedUsingFood) {
            stop(client);
            return;
        }

        if (autoSlot < 0 || player.getInventory().getItem(autoSlot).isEmpty()
                || !player.getInventory().getItem(autoSlot).has(DataComponents.FOOD)) {
            int foodSlot = findFood(player);
            if (foodSlot < 0) {
                stop(client);
                return;
            }
            if (originalSlot < 0) originalSlot = selected;
            autoSlot = foodSlot;
            player.getInventory().setSelectedSlot(foodSlot);
        }

        client.options.keyUse.setDown(true);
        ownsUseKey = true;
        startedUsingFood = true;
    }

    private static int findFood(Player player) {
        int bestSlot = -1;
        int bestNutrition = -1;
        float bestSaturation = -1.0F;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty() || stack.getItem() instanceof BlockItem) continue;
            var food = stack.get(DataComponents.FOOD);
            if (food == null) continue;
            int nutrition = food.nutrition();
            float saturation = food.saturation();
            if (nutrition > bestNutrition || (nutrition == bestNutrition && saturation > bestSaturation)) {
                bestNutrition = nutrition;
                bestSaturation = saturation;
                bestSlot = slot;
            }
        }
        return bestSlot;
    }

    private static void stop(Minecraft client) {
        releaseUseKey(client);
        manualOverride = false;
        clearState(client, true);
        lastPlayer = null;
        lastLevel = null;
    }


    private static void releaseUseKey(Minecraft client) {
        if (client == null || client.options == null) {
            ownsUseKey = false;
            return;
        }
        boolean physicalUse = client.getWindow() != null
                && GLFW.glfwGetMouseButton(client.getWindow().handle(), GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (ownsUseKey && !physicalUse) client.options.keyUse.setDown(false);
        else if (physicalUse) client.options.keyUse.setDown(true);
        ownsUseKey = false;
    }

    private static void clearState(Minecraft client, boolean restore) {
        if (restore && client != null && client.player != null && originalSlot >= 0
                && client.player.getInventory().getSelectedSlot() == autoSlot) {
            client.player.getInventory().setSelectedSlot(originalSlot);
        }
        originalSlot = -1;
        autoSlot = -1;
        startedUsingFood = false;
        ownsUseKey = false;
    }

    public static int hungerThreshold() {
        return hungerThreshold;
    }

    public static void setHungerThreshold(int value) {
        hungerThreshold = Math.max(1, Math.min(20, value));
        com.pulsereborn.config.ConfigManager.save();
    }

    public static void reset() {
        stop(Minecraft.getInstance());
    }
}
