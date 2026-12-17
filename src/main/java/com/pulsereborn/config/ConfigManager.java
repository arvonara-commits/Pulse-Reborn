package com.pulsereborn.config;

import com.pulsereborn.module.ModuleEntry;
import com.pulsereborn.module.ModuleManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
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
            for (ModuleEntry module : ModuleManager.all()) {
                String value = properties.getProperty("module." + module.name());
                if (value != null) module.setEnabled(Boolean.parseBoolean(value));
            }
        } catch (IOException exception) {
            System.err.println("[Pulse Reborn] Could not load config: " + exception.getMessage());
        } finally {
            loading = false;
        }
    }

    public static void save() {
        if (loading) return;
        Properties properties = new Properties();
        for (ModuleEntry module : ModuleManager.all()) {
            properties.setProperty("module." + module.name(), Boolean.toString(module.enabled()));
        }
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "Pulse Reborn client settings");
            }
        } catch (IOException exception) {
            System.err.println("[Pulse Reborn] Could not save config: " + exception.getMessage());
        }
    }
}
