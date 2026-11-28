# Tools

**Run order:** the data generators first (`gen_thaumaturge_data.py`, `gen_botania_data.py`, `gen_neovitae_data.py`),
`gen_art.py` last. The Botania and Neo Vitae generators write plain rod and well item models; `gen_art.py` then rewrites
them onto the Thaumaturge base layer. Run in the other order, the committed models are lost.

`gen_thaumaturge_data.py` turns the shared core's catalogs into Thaumaturge datapack JSON: the sin aspects (and the
`thaumadditions:infernum` fallback), the "Apocrypha" research tab and its entries, every infusion, infusion
enchantment, crucible and arcane recipe, the Blink Focus spell part, object and entity aspects, curio and Thaumaturge
tags, item warp, and the research and aspect lang keys. Run it from the repo root after changing the catalogs:

    python3 tools/gen_thaumaturge_data.py

It reads:

- `tools/catalog.json`, the core catalogs with default config, written by `CatalogDump.java`. To refresh it, compile
  the core (`src/main/java/dev/visfox/forbiddenreforged/core`) with `CatalogDump.java` on the classpath and run
  `CatalogDump > tools/catalog.json`.
- Thaumaturge's own `base_aspects` and `entity_aspects` data maps, from an unpacked Thaumaturge jar: by default the
  workspace's `reference/unpacked/thaumaturge/data/thaumaturge` (made by `tools\decompile.ps1`); set `TT_DATA` to use
  another location. Forbidden's aspects are added
  to Thaumaturge's values for the same item rather than replacing them.

The scaling rules from TC4 numbers to Thaumaturge's are listed at the top of the script.
