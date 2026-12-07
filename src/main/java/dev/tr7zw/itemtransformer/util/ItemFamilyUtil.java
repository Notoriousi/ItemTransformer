package dev.tr7zw.itemtransformer.util;

import dev.tr7zw.itemtransformer.config.ItemTransformerConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.*;

/** Two items are transformable if they share the same family. */
public final class ItemFamilyUtil {

    // ---- Copper shape tables (single source of truth) ----
    // Copper item names are (waxed_)? + <oxidation prefix> + <shape>. Three groups, kept separate:
    //  (a) COPPER_INGOT_ITEMS — each oxidizes only into its own 4 states (gated by allowCopperOxidation),
    //      never reshaped into another shape.
    //  (b) COPPER_BLOCK_VARIANTS — the cut family, cross-reshaping within one wax state.
    //  (c) plain copper block — its own family per wax state (1 block = 4 cut copper).
    private static final String[] COPPER_INGOT_ITEMS = {
            "copper_door", "copper_trapdoor", "copper_chain", "copper_bars",
            "lightning_rod", "copper_lantern", "copper_bulb", "copper_chest", "copper_golem_statue"
    };
    private static final String[] COPPER_BLOCK_VARIANTS = {
            "cut_copper", "cut_copper_stairs", "cut_copper_slab", "chiseled_copper", "copper_grate"
    };
    // Oxidation names are irregular (exposed/weathered/oxidized drop the "_block" suffix).
    private static final String[] COPPER_BLOCK_UNWAXED = {"copper_block", "exposed_copper", "weathered_copper", "oxidized_copper"};
    private static final String[] COPPER_BLOCK_WAXED = {"waxed_copper_block", "waxed_exposed_copper", "waxed_weathered_copper", "waxed_oxidized_copper"};

    private static final List<List<String>> FAMILIES = buildFamilies();

    private ItemFamilyUtil() {
    }

    /** @return true if both items are in the same family. */
    /** @return true if both items are in the same family (or allowed copper cross-oxidation) and enabled. */
    public static boolean canTransformTo(Item from, Item to) {
        if (from == null || to == null || from == Items.AIR || to == Items.AIR) {
            return false;
        }
        if (from == to) {
            return true;
        }

        ItemTransformerConfig.Config cfg = ItemTransformerConfig.get();

        // 1) Cross-shape family (copper block variants share a per-state family; everything else is its own).
        Set<Item> family = LazyHolder.FAMILY.get(from);
        boolean allowed = family != null && family.contains(to);
        String group = LazyHolder.FAMILY_NAME.get(from);

        // 2) Per-shape oxidation (same wax only, gated by allowCopperOxidation): a door becomes an
        //    exposed door, but never a chain.
        if (!allowed && cfg != null && cfg.allowCopperOxidation) {
            Set<Item> oxidation = LazyHolder.COPPER_OXIDATION.get(from);
            if (oxidation != null && oxidation.contains(to)) {
                allowed = true;
                if (group == null) group = "copper";
            }
        }

        if (!allowed) {
            return false;
        }
        // 3) Respect the family's enabled/disabled config.
        if (group != null && cfg != null && !cfg.isFamilyEnabled(group)) {
            return false;
        }
        return true;
    }

    public static Set<String> getFamilyGroups() {
        return LazyHolder.FAMILY_NAME.values().stream().collect(java.util.stream.Collectors.toSet());
    }

    /** @return the family set for this item, or null. */
    /** @return all items this item may be transformed into (its cross-shape family, plus its own
     *  oxidation states when allowCopperOxidation is on), or null if it has no family. */
    public static Set<Item> getFamily(Item item) {
        if (item == null || item == Items.AIR) {
            return null;
        }
        Set<Item> base = LazyHolder.FAMILY.get(item);
        ItemTransformerConfig.Config cfg = ItemTransformerConfig.get();
        Set<Item> oxidation = (cfg != null && cfg.allowCopperOxidation)
                ? LazyHolder.COPPER_OXIDATION.get(item) : null;
        if (base == null) {
            return oxidation;
        }
        if (oxidation == null) {
            return base;
        }
        Set<Item> union = new LinkedHashSet<>(base);
        union.addAll(oxidation);
        return union;
    }

    /** slab=1, block=2, door=4 */
    public static int itemCost(Item item) {
        if (item == null) return 2;
        String name = simpleName(item);
        if (name.endsWith("_slab")) return 1;
        if (name.endsWith("_door")) return 4;
        return 2;
    }

    /** @return true if input count is enough to yield at least 1 target. */
    public static boolean canConvert(ItemStack input, Item to) {
        if (!canTransformTo(input.getItem(), to)) return false;
        int fromCost = itemCost(input.getItem());
        int toCost = itemCost(to);
        return (input.getCount() * fromCost) / toCost >= 1;
    }

    /** Number of output items a conversion yields. */
    public static int conversionCount(ItemStack input, Item to) {
        int fromCost = itemCost(input.getItem());
        int toCost = itemCost(to);
        int toCount = (input.getCount() * fromCost) / toCost;
        if (toCount < 1) toCount = 1;
        return toCount;
    }

    /** Strip the registry namespace from the item name. */
    private static String simpleName(Item item) {
        String name = BuiltInRegistries.ITEM.getKey(item).toString().toLowerCase();
        int idx = name.lastIndexOf(':');
        if (idx >= 0) name = name.substring(idx + 1);
        return name;
    }

    // Family definitions.
    private static List<List<String>> buildFamilies() {
        List<List<String>> families = new ArrayList<>();

        // Wood: plank family and log family are separate.
        String[] woods = {
                "oak", "spruce", "birch", "jungle", "acacia", "dark_oak",
                "mangrove", "cherry", "bamboo", "crimson", "warped",
                "poplar", "pale_oak"
        };
        for (String wood : woods) {
            List<String> plankFamily = new ArrayList<>(List.of(
                    wood + "_planks", wood + "_slab", wood + "_stairs", wood + "_shelf",
                    wood + "_trapdoor", wood + "_door", wood + "_fence_gate", wood + "_fence",
                    wood + "_sign", wood + "_hanging_sign", wood + "_button", wood + "_pressure_plate",
                    wood + "_wall"));
            if ("bamboo".equals(wood)) {
                plankFamily.add("bamboo_mosaic");
                plankFamily.add("bamboo_mosaic_slab");
                plankFamily.add("bamboo_mosaic_stairs");
            }
            families.add(plankFamily);
            families.add(List.of(
                    wood + "_log", wood + "_wood",
                    "stripped_" + wood + "_log", "stripped_" + wood + "_wood"));
        }



        // Copper: grouped by oxidation state; waxed is a separate family from unwaxed.
        // Plain copper block: own 4-state family per wax state (kept separate from the cut family).
        families.add(Arrays.asList(COPPER_BLOCK_UNWAXED));
        families.add(Arrays.asList(COPPER_BLOCK_WAXED));
        // Cut family: 5 cut shapes cross-reshape in one step, across all 4 oxidation states.
        String[] copperPrefixes = {"", "exposed_", "weathered_", "oxidized_"};
            // Unwaxed family.
        List<String> copperCutUnwaxed = new ArrayList<>();
            // Waxed family.
        List<String> copperCutWaxed = new ArrayList<>();
        for (String shape : COPPER_BLOCK_VARIANTS) {
            for (String p : copperPrefixes) {
                copperCutUnwaxed.add(p + shape);
                copperCutWaxed.add("waxed_" + p + shape);
            }
        }
        families.add(copperCutUnwaxed);
        families.add(copperCutWaxed);

        // Stone: raw stone family + smooth/polished stone family (separate).
        families.add(List.of("stone", "stone_slab", "stone_stairs", "stone_wall", "stone_pressure_plate", "stone_button"));
        // Smooth/polished stone family.
        families.add(List.of(
                "smooth_stone", "polished_stone",
                "smooth_stone_slab", "smooth_stone_stairs", "smooth_stone_wall",
                "polished_stone_slab", "polished_stone_stairs", "polished_stone_wall"));
        // Stone-brick group.
        families.add(List.of(
                "stone_bricks", "chiseled_stone_bricks", "mottled_stone_bricks",
                "stone_brick_stairs", "stone_brick_slab", "stone_brick_wall"));
        // Mossy stone bricks (separate family).
        addStoneFamily(families, "mossy_stone_bricks");

        // Natural stone materials.
        addStoneFamily(families, "tuff", "polished_tuff", "chiseled_tuff", "tuff_bricks", "chiseled_tuff_bricks");
        addStoneFamily(families, "granite", "polished_granite");
        addStoneFamily(families, "andesite", "polished_andesite");
        addStoneFamily(families, "diorite", "polished_diorite");
        // Deepslate (raw "deepslate" excluded).
        addStoneFamily(families, "cobbled_deepslate", "cobbled_deepslate_tiles",
                "deepslate_tiles", "polished_deepslate_tiles",
                "polished_deepslate", "deepslate_bricks", "chiseled_deepslate", "chiseled_deepslate_bricks");
        // Basalt (smooth_basalt excluded).
        addStoneFamily(families, "basalt", "polished_basalt");
        addStoneFamily(families, "sandstone", "chiseled_sandstone", "cut_sandstone");

        addStoneFamily(families, "smooth_sandstone");

        addStoneFamily(families, "red_sandstone", "chiseled_red_sandstone", "cut_red_sandstone");

        addStoneFamily(families, "smooth_red_sandstone");
        addStoneFamily(families, "end_stone", "end_stone_bricks", "chiseled_end_stone_bricks");

        addStoneFamily(families, "mud");

        addStoneFamily(families, "packed_mud", "reinforced_deepslate", "mud_bricks", "chiseled_mud_bricks");
        // Blackstone (gilded and cracked forms excluded).
        addStoneFamily(families, "blackstone", "polished_blackstone",
                "polished_blackstone_bricks", "chiseled_polished_blackstone", "polished_blackstone_tiles");
        // Cobblestone (separate from mossy).
        addStoneFamily(families, "cobblestone", "cut_cobblestone");
        addStoneFamily(families, "mossy_cobblestone", "cut_mossy_cobblestone");

        families.add(List.of("bricks", "brick_slab", "brick_stairs", "brick_wall"));
        addQuartzFamily(families);

        // Special block families.
        // Purpur.
        families.add(List.of("purpur_block", "purpur_pillar", "purpur_slab", "purpur_stairs"));
        // Nether bricks (plain and red are separate).
        addStoneFamily(families, "nether_bricks", "chiseled_nether_bricks");
        addStoneFamily(families, "red_nether_bricks");
        // Prismarine (three grades, separate).
        addStoneFamily(families, "prismarine", "chiseled_prismarine");
        addStoneFamily(families, "prismarine_bricks");
        addStoneFamily(families, "dark_prismarine");
        // Sulfur / cinnabar / resin.
        addStoneFamily(families, "sulfur", "polished_sulfur", "chiseled_sulfur", "sulfur_bricks");
        addStoneFamily(families, "cinnabar", "polished_cinnabar", "chiseled_cinnabar", "cinnabar_bricks");
        addStoneFamily(families, "resin_block", "resin_bricks", "chiseled_resin_bricks");

        // Concrete (each color separate; powder excluded).
        String[] colors = {
                "white", "orange", "magenta", "light_blue", "yellow", "lime",
                "pink", "gray", "light_gray", "red", "purple", "blue", "brown",
                "green", "black"
        };
        for (String color : colors) {
            families.add(List.of(color + "_concrete", color + "_concrete_slab", color + "_concrete_stairs"));
        }

        return families;
    }

    /** Adds a base + its shapes (slab, stairs, wall, etc.) as one family. */
    private static void addStoneFamily(List<List<String>> out, String... bases) {
        List<String> family = new ArrayList<>();
        for (String base : bases) {
            family.add(base);
            // Strip trailing 's' for plural bases.
            String shape;
            if (base.endsWith("_bricks") || base.endsWith("_tiles")) {
                shape = base.substring(0, base.length() - 1);
            } else {
                shape = base;
            }
            family.add(shape + "_slab");
            family.add(shape + "_stairs");
            family.add(shape + "_wall");
            family.add(shape + "_pressure_plate");
            family.add(shape + "_fence");
            family.add(shape + "_fence_gate");
            family.add(shape + "_trapdoor");
            family.add(shape + "_door");
            family.add(shape + "_sign");
            family.add(shape + "_hanging_sign");
            family.add(shape + "_button");
        }
        out.add(family);
    }

    /** Quartz has inconsistent naming, so enumerate explicitly. */
    private static void addQuartzFamily(List<List<String>> out) {
        out.add(List.of(
                "quartz_block", "quartz_slab", "quartz_stairs",
                "chiseled_quartz_block", "chiseled_quartz_slab", "chiseled_quartz_stairs",
                "quartz_pillar", "quartz_bricks"));
        // Smooth quartz (smelted).
        out.add(List.of("smooth_quartz", "smooth_quartz_slab", "smooth_quartz_stairs"));
    }

    // Lazy holder.
    private static final class LazyHolder {
        static final Map<Item, Set<Item>> FAMILY;
        static final Map<Item, String> FAMILY_NAME;
        // Each copper item -> its own 4 same-wax oxidation states (per-shape oxidation set).
        static final Map<Item, Set<Item>> COPPER_OXIDATION;

        static {
            Map<String, Item> byName = new HashMap<>();

            for (var entry : BuiltInRegistries.ITEM.entrySet()) {
                Item item = entry.getValue();
                if (item == null || item == Items.AIR) {
                    continue;
                }
                String name = item.toString().toLowerCase();
                int idx = name.lastIndexOf(':');
                if (idx >= 0) {
                    name = name.substring(idx + 1);
                }
                byName.put(name, item);
            }

            Map<Item, Set<Item>> family = new HashMap<>();
            Map<Item, String> familyName = new HashMap<>();
            for (List<String> fam : FAMILIES) {
                Set<Item> members = new LinkedHashSet<>();
                for (String n : fam) {
                    Item it = byName.get(n);
                    if (it != null) {
                        members.add(it);
                    }
                }
                if (members.isEmpty()) {
                    continue;
                }
                String group = determineGroupName(fam);
                for (Item member : members) {
                    family.put(member, members);
                    familyName.put(member, group);
                }
            }
            FAMILY = family;

            COPPER_OXIDATION = buildCopperOxidation(byName);

            // Ingot-crafted copper items aren't in a cross-shape family; still tag them "copper" for config.
            for (Item copper : COPPER_OXIDATION.keySet()) {
                familyName.putIfAbsent(copper, "copper");
            }
            FAMILY_NAME = familyName;
        }

        private LazyHolder() {
        }
    }

    /** Map each copper item to its own 4 same-wax oxidation states. Wax is invariant: a door
     *  becomes an exposed/weathered/oxidized door, never another shape or wax state. */
    private static Map<Item, Set<Item>> buildCopperOxidation(Map<String, Item> byName) {
        Map<Item, Set<Item>> map = new HashMap<>();
        String[] prefixes = {"", "exposed_", "weathered_", "oxidized_"};
        // 9 ingot-crafted items: 4 unwaxed + 4 waxed states each. Block variants need no set
        // (already inter-linked in their per-wax family).
        for (String shape : COPPER_INGOT_ITEMS) {
            List<String> unwaxed = new ArrayList<>();
            List<String> waxed = new ArrayList<>();
            for (String p : prefixes) {
                unwaxed.add(p + shape);
                waxed.add("waxed_" + p + shape);
            }
            registerCopperOxidation(map, byName, unwaxed);
            registerCopperOxidation(map, byName, waxed);
        }
        return map;
    }

    private static void registerCopperOxidation(Map<Item, Set<Item>> map, Map<String, Item> byName, List<String> names) {
        Set<Item> states = new LinkedHashSet<>();
        for (String n : names) {
            Item it = byName.get(n);
            if (it != null) {
                states.add(it);
            }
        }
        if (states.isEmpty()) {
            return;
        }
        for (Item it : states) {
            map.put(it, states);
        }
    }

    private static String determineGroupName(List<String> items) {
        if (items == null || items.isEmpty()) return "unknown";
        String first = items.get(0);
        if (first.contains("copper")) return "copper";
        if (first.contains("sandstone")) return "sandstone";
        if (first.contains("quartz")) return "quartz";
        if (first.contains("concrete")) return "concrete";
        if (first.contains("deepslate")) return "deepslate";
        if (first.contains("terracotta")) return "terracotta";
        if (first.contains("tuff")) return "tuff";
        if (first.contains("granite")) return "granite";
        if (first.contains("andesite")) return "andesite";
        if (first.contains("diorite")) return "diorite";
        if (first.contains("siltstone")) return "siltstone";
        if (first.contains("basalt")) return "basalt";
        if (first.contains("blackstone")) return "blackstone";
        if (first.contains("obsidian")) return "obsidian";
        if (first.contains("dripstone")) return "dripstone";
        if (first.contains("amethyst")) return "amethyst";
        if (first.contains("prismarine")) return "prismarine";
        if (first.contains("purpur")) return "purpur";
        if (first.contains("calcite")) return "calcite";
        if (first.contains("resin")) return "resin";
        if (first.contains("sulfur")) return "sulfur";
        if (first.contains("cinnabar")) return "cinnabar";
        if (first.endsWith("_planks")) return "planks";
        if (first.endsWith("_log") || first.endsWith("_wood")) return "logs";
        if (first.contains("_log") || first.contains("_wood")) return "logs";
        // Stone groups (more specific first)
        if (first.contains("smooth_stone") || first.contains("polished_stone")) return "smooth_stone";
        if (first.contains("stone_bricks") || first.contains("mossy_stone") || first.contains("mottled_stone")) return "stone_bricks";
        if (first.equals("stone") || first.startsWith("stone_")) return "stone";
        return first;
    }
}
