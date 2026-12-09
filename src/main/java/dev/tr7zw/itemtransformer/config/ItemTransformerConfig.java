package dev.tr7zw.itemtransformer.config;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import dev.tr7zw.transition.config.ConfigManager;

public class ItemTransformerConfig {

    public static class Config {
        public boolean showTransformFeedback = false;

        /** Allow cross-oxidation copper transforms; waxed/unwaxed always stay separate. */
        public boolean allowCopperOxidation = true;

        /** Per-family enabled overrides; unlisted families default to enabled. */
        public Map<String, Boolean> familyOverrides = new ConcurrentHashMap<>();

        public boolean isFamilyEnabled(String family) {
            if (family != null && familyOverrides != null) {
                Boolean override = familyOverrides.get(family);
                if (override != null) {
                    return override;
                }
            }
            return true;
        }
    }

    static {
        // transition's ConfigManager writes config/itemtransformer.json relative to the game
        // directory; ensure the directory exists so the first save() never fails on a bare launch.
        try {
            java.nio.file.Files.createDirectories(java.nio.file.Path.of("config"));
        } catch (Exception ignored) {
            // if the directory can't be created, ConfigManager logs and falls back to defaults
        }
    }

    private static final ConfigManager<Config> manager = new ConfigManager<>("itemtransformer", Config::new, null);

    public static Config get() {
        return manager.getConfig();
    }

    public static void save() {
        manager.writeConfig();
    }
}