package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;

/** Automatically eats food from the hotbar when the hunger bar is not full. */
public final class AutoEatFeature {
    private static int originalSlot = -1;
    private static int autoSlot = -1;
    private static boolean startedUsingFood;
    private static boolean manualOverride;

    private AutoEatFeature() {}

    public static void tick(boolean enabled) {
        Minecraft client = Minecraft.getInstance();
        Player player = client.player;
        if (!enabled || player == null || client.level == null || client.screen != null
                || player.isDeadOrDying() || !player.getFoodData().needsFood()) {
            stop(client);
            return;
        }

        if (manualOverride) return;

        int selected = player.getInventory().getSelectedSlot();
        if (autoSlot >= 0 && selected != autoSlot) {
            // Respect a manual hotbar change instead of fighting the player.
            client.options.keyUse.setDown(false);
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
        startedUsingFood = true;
    }

    private static int findFood(Player player) {
        int bestSlot = -1;
        int bestNutrition = -1;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty()) continue;
            var food = stack.get(DataComponents.FOOD);
            if (food == null) continue;
            int nutrition = food.nutrition();
            if (nutrition > bestNutrition) {
                bestNutrition = nutrition;
                bestSlot = slot;
            }
        }
        return bestSlot;
    }

    private static void stop(Minecraft client) {
        if (client != null) client.options.keyUse.setDown(false);
        manualOverride = false;
        clearState(client, true);
    }

    private static void clearState(Minecraft client, boolean restore) {
        if (restore && client != null && client.player != null && originalSlot >= 0
                && client.player.getInventory().getSelectedSlot() == autoSlot) {
            client.player.getInventory().setSelectedSlot(originalSlot);
        }
        originalSlot = -1;
        autoSlot = -1;
        startedUsingFood = false;
    }

    public static void reset() {
        stop(Minecraft.getInstance());
    }
}
