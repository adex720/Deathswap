package com.adex.deathswap.config;

import com.adex.deathswap.Deathswap;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.EnumMap;

public class SettingsManager {

    private final Deathswap plugin;
    private static SettingsManager INSTANCE;

    private final EnumMap<SettingKey, Object> settings;
    private final Object saveLock = new Object();

    public SettingsManager(Deathswap plugin) {
        settings = new EnumMap<>(SettingKey.class);

        this.plugin = plugin;
        reload();

        INSTANCE = this;
    }

    public static SettingsManager getInstance() {
        return INSTANCE;
    }

    public void reload() {
        File configFile = new File(plugin.getDataFolder(), "config.yml");
        boolean needsSave = !configFile.exists();

        plugin.reloadConfig();
        FileConfiguration cfg = plugin.getConfig();

        for (SettingKey key : SettingKey.values()) {
            // Write default into config if key doesn't exist
            if (!cfg.contains(key.name)) {
                cfg.set(key.name, key.defaultValue);
                needsSave = true;
            }

            Object value = switch (key.type) {
                case SettingKey.Type.INT -> key.clamp(cfg.getInt(key.name, (int) key.defaultValue));
                case SettingKey.Type.BOOLEAN -> cfg.getBoolean(key.name, (boolean) key.defaultValue);
            };
            settings.put(key, value);
        }

        if (needsSave) {
            plugin.getDataFolder().mkdirs();
            saveSync();
        }
    }

    public int getInt(SettingKey key) {
        if (key.type != SettingKey.Type.INT) {
            throw new IllegalArgumentException(key.name() + " is not an INT setting");
        }
        return (int) settings.get(key);
    }

    public boolean getBoolean(SettingKey key) {
        if (key.type != SettingKey.Type.BOOLEAN) {
            throw new IllegalArgumentException(key.name() + " is not a BOOLEAN setting");
        }
        return (boolean) settings.get(key);
    }

    public void set(SettingKey key, Object value) {
        Object sanitized = key.type == SettingKey.Type.INT ? key.clamp((int) value) : value;

        settings.put(key, sanitized);
        plugin.getConfig().set(key.name, sanitized);
        saveAsync();
    }

    public void saveAsync() {
        final String yamlSnapshot = plugin.getConfig().saveToString();
        final File configFile = new File(plugin.getDataFolder(), "config.yml");

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            synchronized (saveLock) {
                try {
                    Files.writeString(configFile.toPath(), yamlSnapshot, StandardCharsets.UTF_8);
                } catch (IOException e) {
                    Deathswap.LOGGER.error("Failed to save config.yml", e);
                }
            }
        });
    }

    public void saveSync() {
        synchronized (saveLock) {
            plugin.saveConfig();
        }
    }
}
