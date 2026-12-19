package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.state.BlockState;

/** Selects the best hotbar tool while the player is actively mining a block. */
public final class AutoToolFeature {
    private static int originalSlot = -1;
    private static int lastAutoSlot = -1;
    private static boolean manualOverride;
    private static net.minecraft.world.entity.player.Player lastPlayer;
    private static net.minecraft.client.multiplayer.ClientLevel lastLevel;

    private AutoToolFeature() {}

    public static void tick(boolean enabled) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null && client.level != null
                && (client.player != lastPlayer || client.level != lastLevel)) {
            // Do not apply a previous player's saved hotbar slot to a respawn/new session.
            originalSlot = -1;
            lastAutoSlot = -1;
            manualOverride = false;
            lastPlayer = client.player;
            lastLevel = client.level;
        }
        if (!enabled || client.player == null || client.level == null || client.screen != null
                || client.player.isDeadOrDying() || client.player.isSpectator()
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

        // Start with no candidate so an empty or broken currently selected stack
        // cannot win merely because it occupied the hotbar before mining began.
        int bestSlot = -1;
        float bestSpeed = -1.0F;
        float bestDurability = -1.0F;
        // Examine the current slot first: equal candidates should not cause needless slot flicker.
        for (int offset = 0; offset < 9; offset++) {
            int slot = (selected + offset) % 9;
            var candidate = client.player.getInventory().getItem(slot);
            if (candidate.isEmpty() || (candidate.isDamageableItem()
                    && candidate.getDamageValue() >= candidate.getMaxDamage())) continue;
            float speed = candidate.getDestroySpeed(state);
            // A stack with the default hand speed is not a useful mining tool.
            // Avoid switching to swords, blocks or food when no effective tool is present.
            if (speed <= 1.0F) continue;
            float durability = durabilityPercent(candidate);
            if (speed > bestSpeed || (Float.compare(speed, bestSpeed) == 0 && durability > bestDurability)) {
                bestSpeed = speed;
                bestDurability = durability;
                bestSlot = slot;
            }
        }
        if (bestSlot < 0) {
            restore(client);
            return;
        }
        client.player.getInventory().setSelectedSlot(bestSlot);
        lastAutoSlot = bestSlot;
    }

    private static float durabilityPercent(net.minecraft.world.item.ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem() || stack.getMaxDamage() <= 0) return 100.0F;
        return Math.max(0, stack.getMaxDamage() - stack.getDamageValue()) * 100.0F / stack.getMaxDamage();
    }

    private static void restore(Minecraft client) {
        if (client.player != null && originalSlot >= 0
                && client.player.getInventory().getSelectedSlot() == lastAutoSlot) {
            client.player.getInventory().setSelectedSlot(originalSlot);
        }
        originalSlot = -1;
        lastAutoSlot = -1;
        manualOverride = false;
        lastPlayer = null;
        lastLevel = null;
    }

    public static void reset() {
        restore(Minecraft.getInstance());
    }
}
