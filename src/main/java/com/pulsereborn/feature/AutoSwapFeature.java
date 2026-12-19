package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.ClickType;

import java.util.Locale;
import java.util.UUID;
import net.minecraft.client.multiplayer.ClientLevel;

public final class AutoSwapFeature {
    private static boolean pendingSwap;
    private static UUID pendingPlayerId;
    private static ClientLevel pendingLevel;

    private AutoSwapFeature() {}

    public static void swap(Minecraft client) {
        if (client == null || client.player == null || client.level == null) return;
        pendingSwap = true;
        pendingPlayerId = client.player.getUUID();
        pendingLevel = client.level;
        attemptSwap(client);
    }

    /** Retries a user-requested swap on the next tick if another module used the inventory first. */
    public static void tickPending(Minecraft client) {
        if (pendingSwap) attemptSwap(client);
    }

    private static void attemptSwap(Minecraft client) {
        if (client == null || client.player == null || client.level == null || client.gameMode == null || client.screen != null
                || client.player.isDeadOrDying() || client.player.isSpectator()
                || pendingLevel != client.level || pendingPlayerId == null
                || !pendingPlayerId.equals(client.player.getUUID())) {
            reset();
            return;
        }
        Player player = client.player;
        ItemStack offhand = player.getOffhandItem();
        boolean holdingTotem = isTotem(offhand);
        boolean holdingSwapItem = isSphereOrTalisman(offhand);

        // Never let a queued manual swap remove the emergency totem Auto Totem
        // just equipped while the player is still below the critical-health threshold.
        if (holdingTotem && player.getHealth() + player.getAbsorptionAmount()
                <= AutoTotemFeature.healthThreshold()) {
            reset();
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Auto Swap: keeping emergency totem equipped"), true);
            return;
        }

        if (!holdingTotem && !holdingSwapItem) {
            reset();
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Auto Swap: put a totem, sphere or talisman in your offhand first"), true);
            return;
        }

        // Prioritize inventory slot directly below the offhand slot in the player inventory screen.
        int targetSlot = findTargetSlot(player, holdingTotem, 13, 13);
        if (targetSlot < 0) targetSlot = findTargetSlot(player, holdingTotem, 9, 35);
        if (targetSlot < 0) targetSlot = findTargetSlot(player, holdingTotem, 36, 44);

        if (targetSlot < 0) {
            reset();
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    holdingTotem ? "Auto Swap: sphere/talisman not found" : "Auto Swap: totem not found"), true);
            return;
        }

        if (!InventoryActionGate.tryAcquire(client)) return;
        reset();
        String targetName = player.inventoryMenu.getSlot(targetSlot).getItem().getHoverName().getString();
        client.gameMode.handleInventoryMouseClick(
                player.inventoryMenu.containerId, targetSlot, 40, ClickType.SWAP, player);
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                "Auto Swap: " + targetName), true);
    }

    public static void reset() {
        pendingSwap = false;
        pendingPlayerId = null;
        pendingLevel = null;
    }

    private static int findTargetSlot(Player player, boolean holdingTotem, int first, int last) {
        for (int slot = first; slot <= last; slot++) {
            ItemStack stack = player.inventoryMenu.getSlot(slot).getItem();
            if (stack.isEmpty()) continue;
            if (holdingTotem ? isSphereOrTalisman(stack) : isTotem(stack)) return slot;
        }
        return -1;
    }

    private static boolean isTotem(ItemStack stack) {
        return stack != null && !stack.isEmpty()
                && (stack.is(Items.TOTEM_OF_UNDYING) || containsAny(stack, "тотем", "totem"));
    }

    private static boolean isSphereOrTalisman(ItemStack stack) {
        return containsAny(stack, "сфер", "sphere", "orb", "талисман", "talisman");
    }

    private static boolean containsAny(ItemStack stack, String... words) {
        if (stack == null || stack.isEmpty()) return false;
        String name = stack.getHoverName().getString().toLowerCase(Locale.ROOT);
        for (String word : words) {
            if (name.contains(word)) return true;
        }
        return false;
    }
}
