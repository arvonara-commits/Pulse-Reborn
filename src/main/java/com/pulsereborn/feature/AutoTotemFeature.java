package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.client.multiplayer.ClientLevel;
import java.util.UUID;

/** Moves a carried totem into the offhand when health becomes critical. */
public final class AutoTotemFeature {
    private static int healthThreshold = 10;
    private static long lastAttemptTick = Long.MIN_VALUE;
    private static long lastMissingNoticeTick = Long.MIN_VALUE;
    private static long lastEquipTick = Long.MIN_VALUE;
    private static boolean awaitingEquippedTotem = false;
    private static boolean equippedTotemConfirmed = false;
    private static ClientLevel lastLevel;
    private static UUID lastPlayerId;

    private AutoTotemFeature() {}

    public static void tick(boolean enabled) {
        Minecraft client = Minecraft.getInstance();
        Player player = client.player;
        if (!enabled || player == null || client.level == null) {
            // Do not carry an emergency cooldown across disconnects or module disable.
            reset();
            return;
        }
        if (player.isDeadOrDying() || player.isSpectator()) {
            // A death/respawn or spectator transition starts a fresh protection window,
            // even when the server keeps the same player UUID and world instance.
            lastAttemptTick = Long.MIN_VALUE;
            lastMissingNoticeTick = Long.MIN_VALUE;
            lastEquipTick = Long.MIN_VALUE;
            awaitingEquippedTotem = false;
            equippedTotemConfirmed = false;
            return;
        }
        if (client.gameMode == null || client.screen != null) return;

        UUID playerId = player.getUUID();
        if (client.level != lastLevel || !playerId.equals(lastPlayerId)) {
            // Cooldowns belong to a player/world session, not to the previous server or dimension.
            lastLevel = client.level;
            lastPlayerId = playerId;
            lastAttemptTick = Long.MIN_VALUE;
            lastMissingNoticeTick = Long.MIN_VALUE;
            lastEquipTick = Long.MIN_VALUE;
            awaitingEquippedTotem = false;
            equippedTotemConfirmed = false;
        }

        // A recovered player starts a fresh emergency window. Do not let a previous
        // low-health episode delay protection if health becomes critical again soon.
        if (player.getHealth() + player.getAbsorptionAmount() > healthThreshold) {
            lastAttemptTick = Long.MIN_VALUE;
            lastMissingNoticeTick = Long.MIN_VALUE;
            awaitingEquippedTotem = false;
            equippedTotemConfirmed = false;
            lastEquipTick = Long.MIN_VALUE;
            return;
        }

        long now = client.level.getGameTime();
        if (isTotem(player.getOffhandItem())) {
            if (awaitingEquippedTotem) equippedTotemConfirmed = true;
            return;
        }
        // Re-arm immediately only after the client has observed our totem in the offhand.
        // If the server rejected the click, keep the normal retry cooldown instead of
        // repeatedly issuing the same swap every two ticks.
        if (awaitingEquippedTotem && lastEquipTick != Long.MIN_VALUE
                && now >= lastEquipTick && now - lastEquipTick >= 2L) {
            awaitingEquippedTotem = false;
            if (equippedTotemConfirmed) lastAttemptTick = Long.MIN_VALUE;
            equippedTotemConfirmed = false;
        }
        if (lastAttemptTick != Long.MIN_VALUE && now >= lastAttemptTick && now - lastAttemptTick < 40L) return;
        int totemSlot = findTotemSlot(player);
        if (totemSlot < 0) {
            // Keep checking inventory every tick so a newly acquired totem is equipped
            // immediately; throttle only the informational message, not the emergency scan.
            if (lastMissingNoticeTick == Long.MIN_VALUE || now < lastMissingNoticeTick
                    || now - lastMissingNoticeTick >= 40L) {
                lastMissingNoticeTick = now;
                player.displayClientMessage(Component.literal("Auto Totem: no totem found in inventory"), true);
            }
            return;
        }

        // A different inventory module may own this tick. Do not start the 40-tick
        // cooldown until the swap is actually allowed, so the emergency action retries promptly.
        if (!InventoryActionGate.tryAcquire(client)) return;
        lastAttemptTick = now;
        lastEquipTick = now;
        awaitingEquippedTotem = true;
        equippedTotemConfirmed = false;
        client.gameMode.handleInventoryMouseClick(
                player.inventoryMenu.containerId, totemSlot, 40, ClickType.SWAP, player);
        player.displayClientMessage(Component.literal("Auto Totem: equipped in offhand"), true);
    }

    private static int findTotemSlot(Player player) {
        // Prefer the hotbar so an emergency swap uses an immediately accessible slot.
        for (int slot = 36; slot <= 44; slot++) {
            if (isTotem(player.inventoryMenu.getSlot(slot).getItem())) return slot;
        }
        // Fall back to the main inventory.
        for (int slot = 9; slot <= 35; slot++) {
            if (isTotem(player.inventoryMenu.getSlot(slot).getItem())) return slot;
        }
        return -1;
    }

    public static int healthThreshold() {
        return healthThreshold;
    }

    public static void setHealthThreshold(int value) {
        healthThreshold = Math.max(2, Math.min(20, value));
        com.pulsereborn.config.ConfigManager.save();
    }

    public static void reset() {
        lastAttemptTick = Long.MIN_VALUE;
        lastMissingNoticeTick = Long.MIN_VALUE;
        lastEquipTick = Long.MIN_VALUE;
        awaitingEquippedTotem = false;
        equippedTotemConfirmed = false;
        lastLevel = null;
        lastPlayerId = null;
    }

    private static boolean isTotem(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(Items.TOTEM_OF_UNDYING);
    }
}
