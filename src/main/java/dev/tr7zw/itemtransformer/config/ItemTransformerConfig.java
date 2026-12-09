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

    /**
     * Ensures every known family group has an explicit entry in the config file (default: {@code true}),
     * so server admins can toggle families by editing config/itemtransformer.json directly. Existing
     * entries — including {@code false} ones set by the admin — are never overwritten. The map is
     * normalized to a sorted TreeMap so the written file lists families alphabetically.
     */
    public static void seedFamilyDefaults(java.util.Collection<String> groups) {
        Config cfg = manager.getConfig();
        java.util.Map<String, Boolean> current = cfg.familyOverrides;
        java.util.Map<String, Boolean> seeded = new java.util.TreeMap<>();
        if (current != null) {
            seeded.putAll(current);
        }
        // Rewriting on every launch is intentional: it normalizes ordering and heals a hand-edited file.
        boolean changed = !(current instanceof java.util.TreeMap);
        if (groups != null) {
            for (String g : groups) {
                if (g != null && !seeded.containsKey(g)) {
                    seeded.put(g, true);
                    changed = true;
                }
            }
        }
        if (changed) {
            cfg.familyOverrides = seeded;
            manager.writeConfig();
        }
    }
}