# Changelog

## v1.3

### New
- **Config system** — turn individual item families on/off via `config/itemtransformer.toml`
- **Copper oxidation toggle** — `allowCopperOxidation` setting controls whether copper items can transform across oxidation states (unwaxed ↔ exposed ↔ weathered ↔ oxidized)
- **Copper families restructured** — ingot-crafted items (door, chain, bars, etc.) now only transform to their own oxidation state, not across shapes; cut-copper shapes still cross-reshape freely within one wax state

### Bug Fixes
- **Creative mode** — the mod now disables itself in Creative mode, leaving the native item swapping behaviour intact
- **Item loss prevention** — aggregated transforms now check for output space *before* consuming source items (v1.2 could destroy source items if no space was available)
- **Aggregated output placement** — prefers a free slot over overwriting the held slot, reducing the chance of losing held items

### Breaking Changes
- Ingot-crafted copper items can no longer cross-transform to a different shape (e.g. `copper_door` → `copper_chain` is gone; `copper_door` → `oxidized_copper_door` still works)
- New runtime dependency: `dev.tr7zw.transition.ConfigManager`

---

## v1.2

- Inventory & shulker-box item transforms (slab ↔ block, block ↔ stairs, etc.)
- Cost-based conversion (slab=1, block=2, door=4)
- Aggregated transform across inventory + shulkers
- Creative-inventory widget integration
- Server probe handshake
- Family system for wood, copper, stone, concrete, and other block families
