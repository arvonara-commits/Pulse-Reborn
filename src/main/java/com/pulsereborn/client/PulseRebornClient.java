package com.pulsereborn.client;

import com.pulsereborn.gui.ClickGuiScreen;
import com.pulsereborn.gui.HudEditorScreen;
import com.pulsereborn.gui.FriendsMarkersScreen;
import com.pulsereborn.config.ConfigManager;
import com.pulsereborn.feature.FullBrightFeature;
import com.pulsereborn.feature.HudFeature;
import com.pulsereborn.feature.QuickMarkerFeature;
import com.pulsereborn.feature.FriendManager;
import com.pulsereborn.feature.MarkerManager;
import com.pulsereborn.feature.ZoomFeature;
import com.pulsereborn.feature.ViewBobbingFeature;
import com.pulsereborn.feature.AutoToolFeature;
import com.pulsereborn.feature.AutoSwapFeature;
import com.pulsereborn.feature.AutoEatFeature;
import com.pulsereborn.feature.AutoTotemFeature;
import com.pulsereborn.feature.AutoArmorFeature;
import com.pulsereborn.feature.AutoRefillFeature;
import com.pulsereborn.feature.AutoShieldFeature;
import com.pulsereborn.feature.EntityCounterFeature;
import com.pulsereborn.feature.SessionStatsFeature;
import com.pulsereborn.module.ModuleManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class PulseRebornClient implements ClientModInitializer {
    private boolean wasPressed;
    private boolean hudEditorWasPressed;
    private boolean quickMarkerWasPressed;
    private boolean waypointWasPressed;
    private boolean friendWasPressed;
    private boolean removeFriendWasPressed;
    private boolean removeWaypointWasPressed;
    private boolean managerWasPressed;
    private boolean copyCoordinatesWasPressed;
    private boolean zoomInWasPressed;
    private boolean zoomOutWasPressed;
    private final java.util.Map<Integer, Boolean> keybindStates = new java.util.HashMap<>();

    @Override
    public void onInitializeClient() {
        HudFeature.register();
        SessionStatsFeature.start();
        ConfigManager.load();
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> { FullBrightFeature.restore(); ZoomFeature.restore(); ViewBobbingFeature.restore(); com.pulsereborn.feature.HurtCameraFeature.restore(); com.pulsereborn.feature.InventoryActionGate.reset(); });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && isEnabled("Toggle Sprint")) {
                boolean movingForward = client.options.keyUp.isDown();
                boolean crouching = client.options.keyShift.isDown();
                boolean canAutoSprint = movingForward && !crouching && !client.player.isPassenger()
                        && !client.player.isFallFlying();
                client.player.setSprinting(canAutoSprint);
            }

            if (client.getWindow() != null) {
                boolean physicalForward = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_W) == GLFW.GLFW_PRESS;
                boolean autoWalk = client.player != null && client.screen == null && isEnabled("Auto Walk");
                client.options.keyUp.setDown(physicalForward || autoWalk);
            }

            if (client.getWindow() != null) {
                boolean physicalJump = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_SPACE) == GLFW.GLFW_PRESS;
                boolean autoJump = client.player != null && client.screen == null
                        && isEnabled("Auto Jump") && client.options.keyUp.isDown();
                client.options.keyJump.setDown(physicalJump || autoJump);
            }

            // Emergency totem protection gets first access to the shared inventory-action gate.
            // A queued manual Auto Swap must never starve Auto Totem while health is critical.
            AutoTotemFeature.tick(isEnabled("Auto Totem"));
            AutoSwapFeature.tickPending(client);
            AutoToolFeature.tick(isEnabled("Auto Tool"));
            AutoEatFeature.tick(isEnabled("Auto Eat"));
            AutoArmorFeature.tick(isEnabled("Auto Armor"));
            AutoRefillFeature.tick(isEnabled("Auto Refill"));
            AutoShieldFeature.tick(isEnabled("Auto Shield"));
            EntityCounterFeature.tick(client, isEnabled("Entity Counter"));
            SessionStatsFeature.tick(client);
            if (client.getWindow() == null) return;
            for (com.pulsereborn.module.ModuleEntry module : ModuleManager.all()) {
                int key = module.keybind();
                if (key < 0 || isReservedKey(key)) continue;
                boolean down = GLFW.glfwGetKey(client.getWindow().handle(), key) == GLFW.GLFW_PRESS;
                boolean wasDown = keybindStates.getOrDefault(key, false);
                if (down && !wasDown && client.screen == null) {
                    if ("Auto Swap".equals(module.name()) && module.enabled()) AutoSwapFeature.swap(client);
                    else module.toggle();
                }
                keybindStates.put(key, down);
            }
            boolean zoomHeld = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_C) == GLFW.GLFW_PRESS;
            boolean zoomActive = isEnabled("Zoom") && zoomHeld && client.screen == null;
            ZoomFeature.update(zoomActive);
            boolean zoomInPressed = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_EQUAL) == GLFW.GLFW_PRESS
                    || GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_KP_ADD) == GLFW.GLFW_PRESS;
            boolean zoomOutPressed = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_MINUS) == GLFW.GLFW_PRESS
                    || GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_KP_SUBTRACT) == GLFW.GLFW_PRESS;
            if (zoomActive && client.player != null && zoomInPressed && !zoomInWasPressed) {
                ZoomFeature.setZoomFov(ZoomFeature.zoomFov() - 5);
                client.player.displayClientMessage(Component.literal("Zoom FOV: " + ZoomFeature.zoomFov()), true);
            }
            if (zoomActive && client.player != null && zoomOutPressed && !zoomOutWasPressed) {
                ZoomFeature.setZoomFov(ZoomFeature.zoomFov() + 5);
                client.player.displayClientMessage(Component.literal("Zoom FOV: " + ZoomFeature.zoomFov()), true);
            }
            zoomInWasPressed = zoomInPressed;
            zoomOutWasPressed = zoomOutPressed;

            boolean copyCoordinatesPressed = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_B) == GLFW.GLFW_PRESS;
            if (isEnabled("Copy Coordinates") && copyCoordinatesPressed && !copyCoordinatesWasPressed && client.screen == null && client.player != null) {
                String coordinates = String.format(java.util.Locale.ROOT, "%.1f %.1f %.1f",
                        client.player.getX(), client.player.getY(), client.player.getZ());
                client.keyboardHandler.setClipboard(coordinates);
                client.player.displayClientMessage(Component.literal("Coordinates copied: " + coordinates), true);
            }
            copyCoordinatesWasPressed = copyCoordinatesPressed;
            boolean quickMarkerPressed = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_G) == GLFW.GLFW_PRESS;
            if (quickMarkerPressed && !quickMarkerWasPressed && client.screen == null) {
                QuickMarkerFeature.place(client);
            }
            quickMarkerWasPressed = quickMarkerPressed;

            boolean waypointPressed = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_M) == GLFW.GLFW_PRESS;
            if (waypointPressed && !waypointWasPressed && client.screen == null && client.player != null) {
                MarkerManager.addCurrent(client);
                ConfigManager.save();
            }
            waypointWasPressed = waypointPressed;

            boolean friendPressed = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_F6) == GLFW.GLFW_PRESS;
            if (friendPressed && !friendWasPressed && client.screen == null && client.crosshairPickEntity instanceof Player target) {
                if (FriendManager.add(target)) ConfigManager.save();
            }
            friendWasPressed = friendPressed;

            boolean removeFriendPressed = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_F7) == GLFW.GLFW_PRESS;
            if (removeFriendPressed && !removeFriendWasPressed && client.screen == null && client.crosshairPickEntity instanceof Player target) {
                if (FriendManager.remove(target)) ConfigManager.save();
            }
            removeFriendWasPressed = removeFriendPressed;

            boolean removeWaypointPressed = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_N) == GLFW.GLFW_PRESS;
            if (removeWaypointPressed && !removeWaypointWasPressed && client.screen == null) {
                if (MarkerManager.removeLast()) ConfigManager.save();
            }
            removeWaypointWasPressed = removeWaypointPressed;
            boolean managerPressed = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_F8) == GLFW.GLFW_PRESS;
            if (managerPressed && !managerWasPressed && client.screen == null) {
                client.setScreen(new FriendsMarkersScreen());
            }
            managerWasPressed = managerPressed;

            boolean pressed = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (pressed && !wasPressed && client.screen == null) {
                client.setScreen(new ClickGuiScreen());
            }
            wasPressed = pressed;

            boolean hudEditorPressed = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_H) == GLFW.GLFW_PRESS;
            if (hudEditorPressed && !hudEditorWasPressed && client.screen == null) {
                client.setScreen(new HudEditorScreen());
            }
            hudEditorWasPressed = hudEditorPressed;
        });
    }

    public static boolean isReservedKey(int key) {
        return key == GLFW.GLFW_KEY_RIGHT_SHIFT || key == GLFW.GLFW_KEY_H
                || key == GLFW.GLFW_KEY_G || key == GLFW.GLFW_KEY_M
                || key == GLFW.GLFW_KEY_N || key == GLFW.GLFW_KEY_F6
                || key == GLFW.GLFW_KEY_F7 || key == GLFW.GLFW_KEY_F8
                || key == GLFW.GLFW_KEY_B || key == GLFW.GLFW_KEY_C
                || key == GLFW.GLFW_KEY_EQUAL || key == GLFW.GLFW_KEY_MINUS
                || key == GLFW.GLFW_KEY_KP_ADD || key == GLFW.GLFW_KEY_KP_SUBTRACT;
    }

    private static boolean isEnabled(String name) {
        return ModuleManager.all().stream().anyMatch(module -> module.name().equals(name) && module.enabled());
    }
}
