package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;

/** Replaces low, stackable hotbar stacks with matching larger stacks from the main inventory. */
public final class AutoRefillFeature {
    private static int lowStackThreshold = 8;
    private static long lastRefillTick = Long.MIN_VALUE;
    private static final ItemStack[] LAST_HOTBAR_STACKS = new ItemStack[9];
    private static java.util.UUID lastPlayerId;
    private static net.minecraft.client.multiplayer.ClientLevel lastLevel;

    private AutoRefillFeature() {}

    public static void tick(boolean enabled) {
        Minecraft client = Minecraft.getInstance();
        Player player = client.player;
        if (!enabled || player == null || client.level == null || client.gameMode == null
                || player.isDeadOrDying() || player.isSpectator()) {
            // Never carry hotbar snapshots across a disabled, dead, disconnected or spectator state.
            reset();
            return;
        }

        // Inventory edits are intentional while a screen is open; discard stale snapshots
        // so an emptied hotbar slot is not immediately refilled against the player's choice.
        if (client.screen != null) {
            java.util.Arrays.fill(LAST_HOTBAR_STACKS, null);
            return;
        }

        if (!player.getUUID().equals(lastPlayerId) || client.level != lastLevel) {
            reset();
            lastPlayerId = player.getUUID();
            lastLevel = client.level;
        }

        long now = client.level.getGameTime();
        if (lastRefillTick != Long.MIN_VALUE && now >= lastRefillTick && now - lastRefillTick < 10L) return;

        for (int hotbar = 0; hotbar < 9; hotbar++) {
            ItemStack current = player.getInventory().getItem(hotbar);
            if (!current.isEmpty()) LAST_HOTBAR_STACKS[hotbar] = current.copy();

            ItemStack reference = current.isEmpty() ? LAST_HOTBAR_STACKS[hotbar] : current;
            if (reference == null || !reference.isStackable()
                    || (!current.isEmpty() && current.getCount() > lowStackThreshold)) continue;

            int replacement = findMatchingStack(player, reference, current.isEmpty());
            if (replacement < 0) continue;

            // SWAP button 0-8 targets the corresponding hotbar slot.
            if (!InventoryActionGate.tryAcquire(client)) return;
            client.gameMode.handleInventoryMouseClick(
                    player.inventoryMenu.containerId, replacement, hotbar, ClickType.SWAP, player);
            lastRefillTick = now;
            return;
        }
    }

    private static int findMatchingStack(Player player, ItemStack hotbarStack, boolean emptyHotbarSlot) {
        int bestSlot = -1;
        int bestCount = Integer.MAX_VALUE;
        // Prefer the smallest stack that can replace the current one, preserving larger reserves.
        for (int menuSlot = 9; menuSlot <= 35; menuSlot++) {
            ItemStack candidate = player.inventoryMenu.getSlot(menuSlot).getItem();
            if (candidate.isEmpty() || !candidate.isStackable()) continue;
            if (candidate.getItem() == hotbarStack.getItem()
                    && candidate.getComponents().equals(hotbarStack.getComponents())
                    && (emptyHotbarSlot || candidate.getCount() > hotbarStack.getCount())
                    && candidate.getCount() < bestCount) {
                bestSlot = menuSlot;
                bestCount = candidate.getCount();
            }
        }
        return bestSlot;
    }

    public static int lowStackThreshold() {
        return lowStackThreshold;
    }

    public static void setLowStackThreshold(int value) {
        lowStackThreshold = Math.max(1, Math.min(63, value));
        com.pulsereborn.config.ConfigManager.save();
    }

    public static void reset() {
        lastRefillTick = Long.MIN_VALUE;
        java.util.Arrays.fill(LAST_HOTBAR_STACKS, null);
        lastPlayerId = null;
        lastLevel = null;
    }
}
