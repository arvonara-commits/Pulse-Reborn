package com.pulsereborn.config;

import com.pulsereborn.module.ModuleEntry;
import com.pulsereborn.module.ModuleManager;
import com.pulsereborn.feature.HudLayout;
import com.pulsereborn.feature.FriendManager;
import com.pulsereborn.feature.MarkerManager;
import com.pulsereborn.feature.ZoomFeature;
import com.pulsereborn.feature.FullBrightFeature;
import com.pulsereborn.feature.AutoTotemFeature;
import com.pulsereborn.feature.AutoRefillFeature;
import com.pulsereborn.feature.AutoEatFeature;
import com.pulsereborn.feature.DurabilityWarningFeature;
import com.pulsereborn.feature.EntityCounterFeature;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.Properties;

/** Persists client module states in config/pulse-reborn.properties. */
public final class ConfigManager {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pulse-reborn.properties");
    private static boolean loading;
    private ConfigManager() {}

    public static void load() {
        if (!Files.isRegularFile(FILE)) return;
        Properties properties = new Properties();
        loading = true;
        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);
            ZoomFeature.setZoomFov(parseInt(properties.getProperty("zoom.fov"), 30));
            FullBrightFeature.setGammaPercent(parseInt(properties.getProperty("fullbright.gamma"), 100));
            AutoTotemFeature.setHealthThreshold(parseInt(properties.getProperty("autototem.threshold"), 10));
            AutoRefillFeature.setLowStackThreshold(parseInt(properties.getProperty("autorefill.threshold"), 8));
            AutoEatFeature.setHungerThreshold(parseInt(properties.getProperty("autoeat.threshold"), 18));
            DurabilityWarningFeature.setThreshold(parseInt(properties.getProperty("durabilitywarning.threshold"), 20));
            EntityCounterFeature.loadRadius(parseInt(properties.getProperty("entitycounter.radius"), 32));
            FriendManager.load(properties.getProperty("friends.list"));
            MarkerManager.load(MarkerManager.parse(properties.getProperty("markers.list")));
            HudLayout.loadPosition(
                    parseInt(properties.getProperty("hud.x"), 7),
                    parseInt(properties.getProperty("hud.y"), 7));
            java.util.Set<Integer> loadedKeybinds = new java.util.HashSet<>();
            for (ModuleEntry module : ModuleManager.all()) {
                String value = properties.getProperty("module." + module.name());
                if (value != null) module.setEnabled(Boolean.parseBoolean(value));
                String keybind = properties.getProperty("keybind." + module.name());
                if (keybind != null) {
                    int parsedKey = parseInt(keybind, -1);
                    if (parsedKey >= 0 && (com.pulsereborn.client.PulseRebornClient.isReservedKey(parsedKey)
                            || !loadedKeybinds.add(parsedKey))) parsedKey = -1;
                    module.setKeybind(parsedKey);
                }
                if (module.category() == com.pulsereborn.module.ModuleCategory.HUD) {
                    String hudX = properties.getProperty("hud." + module.name() + ".x");
                    String hudY = properties.getProperty("hud." + module.name() + ".y");
                    if (hudX != null || hudY != null) {
                        int savedX = parseInt(hudX, HudLayout.x(module.name()));
                        int savedY = parseInt(hudY, HudLayout.y(module.name()));
                        // Older builds wrote every widget's automatic anchor as if it were custom.
                        // Treat an exact default match as automatic so right-anchored widgets stay anchored.
                        boolean matchesAutomaticAnchor = savedX == HudLayout.x(module.name())
                                && savedY == HudLayout.y(module.name());
                        boolean looksLikeLegacyDefaultGrid = savedX == 7 && savedY >= 7
                                && (savedY - 7) % 16 == 0 && savedY <= 7 + 48 * 16;
                        if (!matchesAutomaticAnchor && !looksLikeLegacyDefaultGrid) {
                            HudLayout.loadPosition(module.name(), savedX, savedY);
                        }
                    }
                    String scale = properties.getProperty("hud." + module.name() + ".scale");
                    if (scale != null) HudLayout.loadScale(module.name(), parseInt(scale, 100));
                    String color = properties.getProperty("hud." + module.name() + ".color");
                    if (color != null) {
                        try { HudLayout.loadColor(module.name(), (int) Long.parseLong(color, 16)); }
                        catch (NumberFormatException ignored) { /* Ignore malformed custom colors. */ }
                    }
                }
            }
        } catch (IOException exception) {
            System.err.println("[Pulse Reborn] Could not load config: " + exception.getMessage());
        } finally {
            loading = false;
        }
    }

    private static int parseInt(String value, int fallback) {
        try { return value == null ? fallback : Integer.parseInt(value); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    public static void save() {
        if (loading) return;
        Properties properties = new Properties();
        for (ModuleEntry module : ModuleManager.all()) {
            properties.setProperty("module." + module.name(), Boolean.toString(module.enabled()));
            properties.setProperty("keybind." + module.name(), Integer.toString(module.keybind()));
        }
        properties.setProperty("zoom.fov", Integer.toString(ZoomFeature.zoomFov()));
        properties.setProperty("fullbright.gamma", Integer.toString(FullBrightFeature.gammaPercent()));
        properties.setProperty("autototem.threshold", Integer.toString(AutoTotemFeature.healthThreshold()));
        properties.setProperty("autorefill.threshold", Integer.toString(AutoRefillFeature.lowStackThreshold()));
        properties.setProperty("autoeat.threshold", Integer.toString(AutoEatFeature.hungerThreshold()));
        properties.setProperty("durabilitywarning.threshold", Integer.toString(DurabilityWarningFeature.threshold()));
        properties.setProperty("entitycounter.radius", Integer.toString(EntityCounterFeature.radius()));
        properties.setProperty("friends.list", FriendManager.serialize());
        properties.setProperty("markers.list", MarkerManager.serialize());
        properties.setProperty("hud.x", Integer.toString(HudLayout.x()));
        properties.setProperty("hud.y", Integer.toString(HudLayout.y()));
        for (ModuleEntry module : ModuleManager.byCategory(com.pulsereborn.module.ModuleCategory.HUD)) {
            if (HudLayout.hasCustomX(module.name()) || HudLayout.hasCustomY(module.name())) {
                properties.setProperty("hud." + module.name() + ".x", Integer.toString(HudLayout.x(module.name())));
                properties.setProperty("hud." + module.name() + ".y", Integer.toString(HudLayout.y(module.name())));
            }
            if (HudLayout.hasCustomColor(module.name())) properties.setProperty("hud." + module.name() + ".color", Integer.toHexString(HudLayout.color(module.name(), 0xFFB36BFF)));
            if (HudLayout.hasCustomScale(module.name())) properties.setProperty("hud." + module.name() + ".scale", Integer.toString(HudLayout.scale(module.name())));
        }
        try {
            Files.createDirectories(FILE.getParent());
            Path temporary = FILE.resolveSibling(FILE.getFileName() + ".tmp");
            try (OutputStream output = Files.newOutputStream(temporary)) {
                properties.store(output, "Pulse Reborn client settings");
            }
            try {
                Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            System.err.println("[Pulse Reborn] Could not save config: " + exception.getMessage());
        }
    }
}
