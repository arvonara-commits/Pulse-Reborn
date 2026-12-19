package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;

import java.util.UUID;

/**
 * Serializes automated inventory clicks so independent modules cannot issue
 * conflicting container actions during the same client game tick.
 */
public final class InventoryActionGate {
    private static long lastActionTick = Long.MIN_VALUE;
    private static net.minecraft.client.multiplayer.ClientLevel lastLevel;
    private static UUID lastPlayerId;

    private InventoryActionGate() {}

    public static boolean tryAcquire(Minecraft client) {
        if (client == null || client.player == null || client.level == null || client.gameMode == null) {
            reset();
            return false;
        }
        if (client.screen != null) return false;
        if (client.player.isDeadOrDying() || client.player.isSpectator()) {
            reset();
            return false;
        }

        UUID playerId = client.player.getUUID();
        if (client.level != lastLevel || !playerId.equals(lastPlayerId)) {
            lastLevel = client.level;
            lastPlayerId = playerId;
            lastActionTick = Long.MIN_VALUE;
        }

        long tick = client.level.getGameTime();
        if (tick == lastActionTick) return false;
        lastActionTick = tick;
        return true;
    }

    public static void reset() {
        lastActionTick = Long.MIN_VALUE;
        lastLevel = null;
        lastPlayerId = null;
    }
}
