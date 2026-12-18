package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;

/** Moves a carried shield into an empty offhand without replacing other offhand items. */
public final class AutoShieldFeature {
    private static long lastEquipTick = Long.MIN_VALUE;

    private AutoShieldFeature() {}

    public static void tick(boolean enabled) {
        Minecraft client = Minecraft.getInstance();
        Player player = client.player;
        if (!enabled || player == null || client.level == null || client.gameMode == null
                || client.screen != null || player.isDeadOrDying() || !player.getOffhandItem().isEmpty()) return;

        long now = client.level.getGameTime();
        if (lastEquipTick != Long.MIN_VALUE && now >= lastEquipTick && now - lastEquipTick < 40L) return;

        for (int slot = 9; slot <= 44; slot++) {
            if (!player.inventoryMenu.getSlot(slot).getItem().is(Items.SHIELD)) continue;
            client.gameMode.handleInventoryMouseClick(
                    player.inventoryMenu.containerId, slot, 40, ClickType.SWAP, player);
            lastEquipTick = now;
            player.displayClientMessage(Component.literal("Auto Shield: equipped in offhand"), true);
            return;
        }
    }

    public static void reset() {
        lastEquipTick = Long.MIN_VALUE;
    }
}
