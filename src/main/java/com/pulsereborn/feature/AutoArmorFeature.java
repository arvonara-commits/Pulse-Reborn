package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.core.component.DataComponents;

/** Fills empty armor slots from the player's inventory. */
public final class AutoArmorFeature {
    private static long lastEquipTick = Long.MIN_VALUE;
    private static net.minecraft.client.multiplayer.ClientLevel lastLevel;
    private static java.util.UUID lastPlayerId;

    private AutoArmorFeature() {}

    public static void tick(boolean enabled) {
        Minecraft client = Minecraft.getInstance();
        Player player = client.player;
        if (!enabled || player == null || client.level == null) {
            reset();
            return;
        }
        if (player.isDeadOrDying() || player.isSpectator()) {
            lastEquipTick = Long.MIN_VALUE;
            return;
        }
        if (client.gameMode == null || client.screen != null) return;

        if (client.level != lastLevel || !player.getUUID().equals(lastPlayerId)) {
            lastLevel = client.level;
            lastPlayerId = player.getUUID();
            lastEquipTick = Long.MIN_VALUE;
        }
        long now = client.level.getGameTime();
        if (lastEquipTick != Long.MIN_VALUE && now >= lastEquipTick && now - lastEquipTick < 10L) return;
        for (EquipmentSlot armorSlot : new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!player.getItemBySlot(armorSlot).isEmpty()) continue;
            int candidate = findArmorSlot(player, armorSlot);
            if (candidate < 0) continue;
            if (!InventoryActionGate.tryAcquire(client)) return;
            client.gameMode.handleInventoryMouseClick(
                    player.inventoryMenu.containerId, candidate, 0, ClickType.QUICK_MOVE, player);
            lastEquipTick = now;
            return;
        }
    }

    private static int findArmorSlot(Player player, EquipmentSlot target) {
        // Prefer the best-preserved matching piece instead of whichever slot is scanned first.
        int bestSlot = -1;
        float bestDurability = -1.0F;
        // Player inventory menu slots 9-35 are the main inventory; 36-44 are the hotbar.
        for (int slot = 9; slot <= 44; slot++) {
            var stack = player.inventoryMenu.getSlot(slot).getItem();
            if (stack.isEmpty() || (stack.isDamageableItem() && stack.getDamageValue() >= stack.getMaxDamage())) continue;
            Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
            if (equippable == null || equippable.slot() != target) continue;

            float durability = stack.isDamageableItem()
                    ? (stack.getMaxDamage() - stack.getDamageValue()) * 100.0F / stack.getMaxDamage()
                    : 100.0F;
            boolean hotbar = slot >= 36;
            boolean bestIsHotbar = bestSlot >= 36;
            // Prefer a hotbar piece when durability is equal, leaving main-inventory space available.
            if (durability > bestDurability || (durability == bestDurability && hotbar && !bestIsHotbar)) {
                bestDurability = durability;
                bestSlot = slot;
            }
        }
        return bestSlot;
    }

    public static void reset() {
        lastEquipTick = Long.MIN_VALUE;
        lastLevel = null;
        lastPlayerId = null;
    }
}
