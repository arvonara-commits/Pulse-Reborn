package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;

/** Moves a carried shield into an empty offhand without replacing other offhand items. */
public final class AutoShieldFeature {
    private static long lastEquipTick = Long.MIN_VALUE;
    private static net.minecraft.client.multiplayer.ClientLevel lastLevel;
    private static java.util.UUID lastPlayerId;

    private AutoShieldFeature() {}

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
        if (client.gameMode == null || client.screen != null || !player.getOffhandItem().isEmpty()) return;

        // Do not race Auto Totem when health is critical and a totem is available.
        if (player.getHealth() + player.getAbsorptionAmount() <= AutoTotemFeature.healthThreshold() && hasTotem(player)) return;

        if (client.level != lastLevel || !player.getUUID().equals(lastPlayerId)) {
            lastLevel = client.level;
            lastPlayerId = player.getUUID();
            lastEquipTick = Long.MIN_VALUE;
        }
        long now = client.level.getGameTime();
        if (lastEquipTick != Long.MIN_VALUE && now >= lastEquipTick && now - lastEquipTick < 40L) return;

        int bestSlot = -1;
        float bestDurability = -1.0F;
        // Search main inventory and hotbar; prefer the most durable shield.
        for (int slot = 9; slot <= 44; slot++) {
            var stack = player.inventoryMenu.getSlot(slot).getItem();
            if (stack.isEmpty() || !stack.is(Items.SHIELD)
                    || (stack.isDamageableItem() && stack.getDamageValue() >= stack.getMaxDamage())) continue;
            float durability = stack.isDamageableItem()
                    ? (stack.getMaxDamage() - stack.getDamageValue()) * 100.0F / stack.getMaxDamage()
                    : 100.0F;
            // On equal durability, prefer the hotbar for quicker access during combat.
            boolean hotbar = slot >= 36;
            boolean bestIsHotbar = bestSlot >= 36;
            if (durability > bestDurability || (durability == bestDurability && hotbar && !bestIsHotbar)) {
                bestDurability = durability;
                bestSlot = slot;
            }
        }
        if (bestSlot >= 0) {
            if (!InventoryActionGate.tryAcquire(client)) return;
            client.gameMode.handleInventoryMouseClick(
                    player.inventoryMenu.containerId, bestSlot, 40, ClickType.SWAP, player);
            lastEquipTick = now;
            player.displayClientMessage(Component.literal("Auto Shield: equipped in offhand"), true);
        }
    }

    private static boolean hasTotem(Player player) {
        for (int slot = 9; slot <= 44; slot++) {
            if (player.inventoryMenu.getSlot(slot).getItem().is(Items.TOTEM_OF_UNDYING)) return true;
        }
        return false;
    }

    public static void reset() {
        lastEquipTick = Long.MIN_VALUE;
        lastLevel = null;
        lastPlayerId = null;
    }
}
