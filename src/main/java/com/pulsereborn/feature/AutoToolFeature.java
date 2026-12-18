package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.state.BlockState;

/** Selects the best hotbar tool while the player is actively mining a block. */
public final class AutoToolFeature {
    private static int originalSlot = -1;
    private static int lastAutoSlot = -1;
    private static boolean manualOverride;

    private AutoToolFeature() {}

    public static void tick(boolean enabled) {
        Minecraft client = Minecraft.getInstance();
        if (!enabled || client.player == null || client.level == null || client.screen != null
                || client.hitResult == null || !client.options.keyAttack.isDown()
                || !(client.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit)) {
            restore(client);
            return;
        }

        if (manualOverride) return;

        BlockState state = client.level.getBlockState(hit.getBlockPos());
        if (state.isAir()) {
            restore(client);
            return;
        }

        int selected = client.player.getInventory().getSelectedSlot();
        if (lastAutoSlot >= 0 && selected != lastAutoSlot) {
            // A manual slot change takes priority until this mining action ends.
            originalSlot = -1;
            lastAutoSlot = -1;
            manualOverride = true;
            return;
        }
        if (originalSlot < 0) originalSlot = selected;

        int bestSlot = selected;
        float bestSpeed = client.player.getInventory().getItem(selected).getDestroySpeed(state);
        for (int slot = 0; slot < 9; slot++) {
            float speed = client.player.getInventory().getItem(slot).getDestroySpeed(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = slot;
            }
        }
        client.player.getInventory().setSelectedSlot(bestSlot);
        lastAutoSlot = bestSlot;
    }

    private static void restore(Minecraft client) {
        if (client.player != null && originalSlot >= 0
                && client.player.getInventory().getSelectedSlot() == lastAutoSlot) {
            client.player.getInventory().setSelectedSlot(originalSlot);
        }
        originalSlot = -1;
        lastAutoSlot = -1;
        manualOverride = false;
    }

    public static void reset() {
        restore(Minecraft.getInstance());
    }
}
