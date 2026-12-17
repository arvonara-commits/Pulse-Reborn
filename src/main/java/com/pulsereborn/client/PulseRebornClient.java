package com.pulsereborn.client;

import com.pulsereborn.gui.ClickGuiScreen;
import com.pulsereborn.gui.HudEditorScreen;
import com.pulsereborn.config.ConfigManager;
import com.pulsereborn.feature.FullBrightFeature;
import com.pulsereborn.feature.HudFeature;
import com.pulsereborn.feature.QuickMarkerFeature;
import com.pulsereborn.feature.FriendManager;
import com.pulsereborn.feature.MarkerManager;
import com.pulsereborn.module.ModuleManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

public final class PulseRebornClient implements ClientModInitializer {
    private boolean wasPressed;
    private boolean hudEditorWasPressed;
    private boolean quickMarkerWasPressed;\n    private boolean waypointWasPressed;\n    private boolean friendWasPressed;

    @Override
    public void onInitializeClient() {
        HudFeature.register();
        ConfigManager.load();
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> FullBrightFeature.restore());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && isEnabled("Toggle Sprint")) {
                boolean movingForward = client.options.keyUp.isDown();
                boolean crouching = client.options.keyShift.isDown();
                boolean canAutoSprint = movingForward && !crouching && !client.player.isPassenger()
                        && !client.player.isFallFlying();
                client.player.setSprinting(canAutoSprint);
            }

            if (client.getWindow() == null) return;
            boolean quickMarkerPressed = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_G) == GLFW.GLFW_PRESS;
            if (quickMarkerPressed && !quickMarkerWasPressed && client.screen == null) {
                QuickMarkerFeature.place(client);
            }
            quickMarkerWasPressed = quickMarkerPressed;\n\n            boolean waypointPressed = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_M) == GLFW.GLFW_PRESS;\n            if (waypointPressed && !waypointWasPressed && client.screen == null && client.player != null) {\n                MarkerManager.addCurrent(client);\n                ConfigManager.save();\n            }\n            waypointWasPressed = waypointPressed;\n\n            boolean friendPressed = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_F6) == GLFW.GLFW_PRESS;\n            if (friendPressed && !friendWasPressed && client.screen == null && client.crosshairPickEntity instanceof Player target) {\n                if (FriendManager.add(target)) ConfigManager.save();\n            }\n            friendWasPressed = friendPressed;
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

    private static boolean isEnabled(String name) {
        return ModuleManager.all().stream().anyMatch(module -> module.name().equals(name) && module.enabled());
    }
}
