package com.pulsereborn.feature;

import com.pulsereborn.config.ConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

/** Cached nearby-entity counts for the HUD; scans at most twice per second. */
public final class EntityCounterFeature {
    private static ClientLevel lastLevel;
    private static long lastUpdate = Long.MIN_VALUE;
    private static int players;
    private static int hostiles;
    private static int mobs;
    private static int radius = 32;

    private EntityCounterFeature() {}

    public static void tick(Minecraft client, boolean enabled) {
        if (!enabled || client == null || client.player == null || client.level == null) {
            reset();
            return;
        }

        if (lastLevel != client.level) {
            lastLevel = client.level;
            lastUpdate = Long.MIN_VALUE;
            players = 0;
            hostiles = 0;
            mobs = 0;
        }

        long gameTime = client.level.getGameTime();
        if (lastUpdate != Long.MIN_VALUE && gameTime >= lastUpdate && gameTime - lastUpdate < 10L) return;
        lastUpdate = gameTime;

        players = 0;
        hostiles = 0;
        mobs = 0;
        double radiusSquared = (double) radius * radius;
        for (LivingEntity entity : client.level.getEntitiesOfClass(
                LivingEntity.class,
                client.player.getBoundingBox().inflate(radius),
                entity -> entity != client.player && entity.isAlive()
                        && entity.distanceToSqr(client.player) <= radiusSquared
                        && (!(entity instanceof Player other) || !other.isSpectator()))) {
            if (entity instanceof Player) {
                players++;
            } else if (entity instanceof Enemy) {
                hostiles++;
            } else if (entity instanceof Mob) {
                mobs++;
            }
        }
    }

    public static String displayText() {
        return "Nearby (" + radius + "m): P " + players + "  H " + hostiles + "  M " + mobs;
    }

    public static int radius() { return radius; }

    public static void setRadius(int value) {
        radius = Math.max(8, Math.min(64, value));
        lastUpdate = Long.MIN_VALUE;
        ConfigManager.save();
    }

    public static void loadRadius(int value) {
        radius = Math.max(8, Math.min(64, value));
        lastUpdate = Long.MIN_VALUE;
    }

    public static void reset() {
        lastLevel = null;
        lastUpdate = Long.MIN_VALUE;
        players = 0;
        hostiles = 0;
        mobs = 0;
    }
}
