# ItemTransformer

[![GitHub release](https://img.shields.io/github/v/release/Notoriousi/ItemTransformer)](https://github.com/Notoriousi/ItemTransformer/releases)
[![License: LGPL-3.0](https://img.shields.io/badge/License-LGPL--3.0-blue.svg)](LICENSE)

A lightweight [Fabric](https://fabricmc.net/) addon for [ItemSwapper](https://github.com/tr7zw/ItemSwapper) that enables value-conserving block-family transformations without a crafting table.

## Download & Installation

1. Grab the latest `itemtransformer-<version>.jar` from the [Releases](https://github.com/Notoriousi/ItemTransformer/releases) page.
2. Drop it into your `.minecraft/mods` folder alongside ItemSwapper and Fabric API, then launch.

**Requirements:** Minecraft 26.4 · Fabric Loader 0.15.0+ · Java 25+ · Fabric API · ItemSwapper (MC 26.4)

## How to use

1. Hold the block you want to convert in your hotbar.
2. Open ItemSwapper's palette.
3. Click a related sibling to convert it instantly — planks become stairs, slabs merge back into full blocks, and brick variants swap on the fly.

Upgrading materials (like slabs into planks) automatically pools resources from your hotbar, inventory, and shulker boxes, while server-side validation strictly enforces value-conserving ratios to prevent duplication exploits.

## Features

* **Family Swapping:** Convert items into matching sibling variants (planks ⇄ stairs, stone bricks ⇄ slabs, quartz shapes, copper oxidation states, etc.).
* **Smart Aggregation:** Pools items from your hotbar, inventory, and shulker boxes to craft up to a full stack at once. Leftover sources are preserved, never deleted.
* **Server-Authoritative:** Every conversion is fully validated server-side to ensure safety and prevent dupes, with instant client-side prediction.
* **Configurable:** Toggle transform feedback, copper cross-oxidation, and individual item families on/off — via the ModMenu config screen or `config/itemtransformer.json`.

## Conversion Rates

All conversions are value-conserving — every recipe costs exactly as much as the vanilla recipe it mirrors.

| Item | Block value |
|---|---|
| Slab | 0.5 |
| Full block, stairs, trapdoor, fence, fence gate, sign, hanging sign, button, pressure plate | 1.0 |
| Door | 2.0 |

## Supported Families

* **Wood** (oak, spruce, birch, jungle, acacia, dark oak, mangrove, cherry, bamboo, crimson, warped, poplar, pale oak): planks ⇄ slabs, stairs, trapdoors, doors, fences, fence gates, signs, hanging signs, buttons, pressure plates, walls, shelves. Logs and stripped logs form their own separate family.
* **Stone-type blocks:** stone, smooth/polished stone, stone bricks, mossy stone bricks, tuff, granite, andesite, diorite, deepslate, basalt, sandstone, red sandstone, end stone, mud, blackstone, cobblestone, bricks, purpur, nether bricks, prismarine, sulfur, cinnabar, resin, and all 16 concrete colors — each converting between full blocks, slabs, stairs, walls, pressure plates, fences, fence gates, trapdoors, doors, signs, hanging signs, and buttons.
* **Quartz:** quartz blocks, chiseled quartz, quartz pillars, quartz bricks, and smooth quartz shapes.
* **Copper:** oxidation states convert within the same wax state; waxed and unwaxed always stay separate. Cross-oxidation can be disabled in the config.

## Configuration

Settings live in `config/itemtransformer.json` and are edited in-game via ModMenu (changes are written to the file when you press **Done**):

* **Transform feedback** — toggle the chat messages shown after each conversion.
* **Copper oxidation** — allow or forbid copper transforms across oxidation states (waxed/unwaxed separation is always enforced).
* **Per-family overrides** — disable individual item families entirely. After the first launch, the config file lists **every** known family as `true`; set one to `false` (in the file or via ModMenu) to disable that family until the next restart.

## Building from source

Requires JDK 25. Run:

```
gradlew build
```

The finished mod jar is in `build/libs/`.

## Credits

* **[tr7zw](https://github.com/tr7zw)** for creating [ItemSwapper](https://github.com/tr7zw/ItemSwapper).

## License

LGPL-3.0-only
