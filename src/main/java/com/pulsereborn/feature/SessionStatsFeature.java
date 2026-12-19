package com.pulsereborn.feature;

import net.minecraft.client.Minecraft;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;

/** Client-only click-rate and session-time statistics. */
public final class SessionStatsFeature {
    private static final long WINDOW_MS = 1_000L;
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static boolean wasLeftDown;
    private static boolean wasRightDown;
    private static long sessionStartedAt;

    private SessionStatsFeature() {}

    public static void start() {
        sessionStartedAt = System.currentTimeMillis();
        LEFT_CLICKS.clear();
        RIGHT_CLICKS.clear();
        wasLeftDown = false;
        wasRightDown = false;
    }

    public static void tick(Minecraft client) {
        if (client == null || client.getWindow() == null) return;
        long handle = client.getWindow().handle();
        boolean leftDown = org.lwjgl.glfw.GLFW.glfwGetMouseButton(
                handle, org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
        boolean rightDown = org.lwjgl.glfw.GLFW.glfwGetMouseButton(
                handle, org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_RIGHT) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (client.player != null && client.screen == null) {
            if (leftDown && !wasLeftDown) LEFT_CLICKS.addLast(now);
            if (rightDown && !wasRightDown) RIGHT_CLICKS.addLast(now);
        }
        wasLeftDown = leftDown;
        wasRightDown = rightDown;
        prune(LEFT_CLICKS, now);
        prune(RIGHT_CLICKS, now);
    }

    private static void prune(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() >= WINDOW_MS) clicks.removeFirst();
    }

    public static String cpsText() {
        long now = System.currentTimeMillis();
        prune(LEFT_CLICKS, now);
        prune(RIGHT_CLICKS, now);
        return "CPS: L " + LEFT_CLICKS.size() + "  |  R " + RIGHT_CLICKS.size();
    }

    public static String sessionText() {
        if (sessionStartedAt <= 0L) start();
        long seconds = Math.max(0L, (System.currentTimeMillis() - sessionStartedAt) / 1_000L);
        long hours = seconds / 3600L;
        long minutes = (seconds % 3600L) / 60L;
        long remainder = seconds % 60L;
        return String.format(Locale.ROOT, "Session: %02d:%02d:%02d", hours, minutes, remainder);
    }
}
