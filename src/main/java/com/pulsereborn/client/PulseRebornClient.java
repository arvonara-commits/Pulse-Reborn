package com.pulsereborn.client;

import com.pulsereborn.gui.ClickGuiScreen;
import com.pulsereborn.config.ConfigManager;
import com.pulsereborn.feature.FullBrightFeature;
import com.pulsereborn.feature.HudFeature;
import com.pulsereborn.module.ModuleManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class PulseRebornClient implements ClientModInitializer {
    private boolean wasPressed;

    @Override
    public void onInitializeClient() {
        HudFeature.register();
        ConfigManager.load();
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> FullBrightFeature.restore());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && isEnabled("Toggle Sprint")) {
                boolean movingForward = client.options.keyUp.isDown() || client.options.keyDown.isDown();
                boolean crouching = client.options.keyShift.isDown();
                if (movingForward && !crouching && !client.player.isPassenger()
                        && !client.player.isFallFlying()) {
                    client.player.setSprinting(true);
                }
            }

            if (client.getWindow() == null) return;
            boolean pressed = GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (pressed && !wasPressed && client.screen == null) {
                client.setScreen(new ClickGuiScreen());
            }
            wasPressed = pressed;
        });
    }

    private static boolean isEnabled(String name) {
        return ModuleManager.all().stream().anyMatch(module -> module.name().equals(name) && module.enabled());
    }
}
