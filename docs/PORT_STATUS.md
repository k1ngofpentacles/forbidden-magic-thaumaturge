# Port status

Forbidden Magic (Thaumaturge) is Forbidden Magic: Reforged's host-agnostic core with a Thaumaturge host adapter in
`integration/thaumaturge`. The core's content catalogs become datapack JSON at build time (`tools/`); the adapter
covers the runtime.

Legend: ✅ ported · 🟡 partial · ⬜ not available

| Area | Status | Notes |
|---|---|---|
| Sin aspects | ✅ | `forbiddenmagic:ira`, `gula`, `invidia`, `superbia`, `desidia`, `luxuria`. Infernus is Thaumic Additions CE's `thaumadditions:infernum`, with a fallback datapack when that mod is absent (`TtFallbackPacks`; briefly in Interstice in 0.3.0, back here since 0.3.1). `general.no_lust` (default false) removes Luxuria and its content; the lust shard becomes the Despair Shard, as the original |
| Research tab "Apocrypha" | ✅ | 30 entries, original layout. Opens after Thaumaturge's `unlock_infusion`. Two stages per entry (theory, then recipes); STUB/auto-unlock entries have one |
| Recipes | ✅ | 14 infusion, 8 enchantment infusion, 4 crucible, 2 arcane plus the vanilla crafting recipes |
| Enchantments | ✅ | Real enchantments applied in Thaumaturge's infusion matrix through `forbiddenmagic:infusion_enchantment`, which reports Thaumaturge's infusion-enchantment recipe type (Thaumaturge's own type only takes its fixed list) |
| Wand rods and caps | ✅ | Tainted, infernal, profane, equivalent rods; alchemical and the Botania/Ars caps as Thaumaturge wand parts. Rod update behaviour (taint recharge, nether recharge, the profane contract) is the core's |
| Hellfire wand trigger | ✅ | Wand with no focus on the top of obsidian or netherrack |
| Blink Focus | ✅ | A Thaumaturge focus inscribed with the `forbiddenmagic:blink_focus` part. Hellfire/Pandemonium are the part's `upgrade` setting; Potency and Enlarge are settings too |
| Morphic tools, skull axe, fork, taint tools | ✅ | Elemental/thaumium tiers. Impact breaks 3x3; Voidtouched mends and carries 1 warp |
| Ring of Nutrition, Collar of Pain | ✅ | Curios ring and necklace. Thaumaturge's vis amulet holds no vis, so the collar banks its doses and pours them into a hotbar wand |
| Balanced Shard (0.1.7) | ✅ | The Taint Shovel infusion and Crystalwell arcane recipe use item tag `c:balanced_shards` when Thaumic Horizons is loaded (`neoforge:mod_loaded`), else any essentia crystal. Generated as two variants (`<id>` and `<id>_no_horizons`); research pages list both ids, the unloaded one is an empty bookmark gap. FM does not depend on Horizons. Untested in game |
| Crystalwell, Primewell | ✅ | In `thaumaturge:scribing_tools`; the spent crystalwell grants 4–7 of each primal |
| Wrath Cage | ✅ | Thaumaturge essentia conduit (tubes push in) and pulls from neighbours itself; same three-channel storage |
| Object and entity aspects | ✅ | Added to Thaumaturge's values (x2.5 scale) |
| Villager trades | ✅ | Profane wand; a fire bolt focus replaces TC4's fire focus |
| Thaumic Tinkerer enchanter costs | ⬜ | Thaumaturge Tinker's cost table is immutable; the enchantments come from infusion instead |
| Ars Magica / Botania / Equivalent Exchange content | ⬜ | No 1.21.1 versions: the witchwood rod and staff core (only registered with Ars Magica 2), vinteum cap, equivalent rod have no recipe. As the original did when the mod was absent, they are out of the creative tab (`FmCreativeTab.HIDDEN`) and tagged `c:hidden_from_recipe_viewers`; the ids stay registered |
| Botania flowers | ✅ | Euclidaisy, Whisperweed and Tainthistle (the floating and potted variants moved to Interstice; research in the Apocrypha tab, recipes), only with Botania; the Bloodthorn only with Botania and Neo Vitae (Ara Vitae recipe; no research, as the original). Code in `integration/botania`; data from `tools/gen_botania_data.py` and `tools/gen_neovitae_data.py`. Euclidaisy drops essentia crystals in place of Wisp Essence. Untested in game |
| Blood Magic family (on Neo Vitae) | ✅ | Only with Neo Vitae (`integration/neovitae`, data `tools/gen_neovitae_data.py`): blood rod and staff core (vis refilled from the owner's LP), alchemical cap (recipe restored), Eldritch Blood Orb (tier 6, a `neovitae:blood_orb_stats` data map), Rapier of the Strix, Bloodwell and Boundwell, Blood Seal, Ritual of Sanity, 7 research entries. Blood Seal polls the LP cap (Neo Vitae posts no pre-add event). Untested in game |
| Translations | 🟡 | en, ru, plus fr, ja, ko, zh_CN generated from the original's `.lang` files (`tools/original/`). fr and ja were only partly translated upstream; untranslated and port-only keys fall back to English |
| Corpus aspect (0.2.0) | ✅ | `forbiddenmagic:corpus` = TC4's FLESH (mortuus + bestia, colour 15615885, original icon `tools/gen_corpus_icon.py`). `flesh`/`corpus`/`thaumcraft:corpus` map to it (not victus; LIFE/HEAL/sano stay victus): Luxuria is now corpus + desiderium, the Sub Collar and its research use it, bacon carries it. Vanilla items TC4 gave FLESH (rotten flesh, bone, zombie head, raw/cooked fish, chicken, pork, beef, Thaumaturge's brain) carry it in `base_aspects`; where TC4's item had no LIFE the host's victus is replaced. Amounts are TC4's, unscaled (`CORPUS_SCALE` in the generator). Untested in game |
| Wisp essence (0.1.8) | ✅ | Euclidaisy drops Thaumic Horizons wisp essence of the aspect when Horizons is loaded (`integration/thaumaturge/WispEssenceDrop`, registry lookup, no compile dependency), else the 2 essentia crystals. Untested in game |

## Needs in-game testing

Every manual check is a QA quest: the FTB Quests chapter **QA: Forbidden Magic** (`qa_forbidden_magic`, spec `tools/qa-quests/specs/forbidden_magic.json`).

## Install notes

This mod uses the mod id `forbiddenmagic`, like Forbidden Magic: Reforged: remove `forbidden-magic-2.0.3-1.21.1.jar`
and any Thaumcraft 4 port from the pack before adding it.


## Release prep (0.2.1)

Dependency minimums set to the tested set (NeoForge 21.1.265, Thaumaturge [1.1.0,1.2), Curios 9.5.1), so a mismatch shows NeoForge's missing-dependency screen instead of a crash. No content change. First public beta release.

## Thaumaturge 1.1.1: partial vis top-ups (0.2.2)

Since 1.1.1 the host's `WandVisHelper.addVis` takes whole vis only, so a wand's last partial vis stayed empty.
`TtWands.addVis` (rods, the vis enchantment, creative wands) now adds centivis through `addRealVis`, and the Collar of
Pain finds any hotbar wand with room instead of asking the host for room for a whole vis. Host adapter only, no core
change. Test: `FmHost111Tests` (batch `fm_host111`; failed on 0.2.1 at 4950 of 5000). Full pack test 2026-11-27: 620
of 620 pass. Deployed to the pack 2026-11-27 (0.2.1 archived). Needs in-game testing: the Collar of Pain filling a nearly
full wand.

## Blink Focus art (0.2.3)

The Blink Focus no longer ships its flat purple gem (it failed the art-style lint). Its model is the host's
`thaumaturge:item/focus_1` tinted with the catalog's blink colour (0x909090, the original's grey orb, `FmItemTints`)
under the inherited Forbidden Magic ornament. The `blink_focus` spell part has its own 32x32 glyph
(`textures/foci/blink_focus.png`, drawn in `tools/gen_art.py`), like the host's and Concilium's spell parts. Art only.

## Witchery Remake: Demon aspect (0.2.4)

The original gave the mob `witchery.demon` the NETHER aspect, amount 8 (`DarkAspects.java:180`), its one Witchery hook. The pack
now has Just Another Witchery Remake (`witchery`), whose entity is `witchery:demon`, so `tools/gen_thaumaturge_data.py` adds
`forbiddenmagic:infernus` 20 (8 x 2.5) for it to the entity aspect data map. The entry carries a `neoforge:mod_loaded`
condition (`witchery`), so the file loads cleanly without the remake (a bare unregistered key would log an error). Data only.
Test: `FmWitcheryTests` (batch `fm_witchery`); no in-game check needed beyond the pack test.

## Number fixes (0.2.5)

From the number checks (`docs/design/fm-number-checks-decisions.md` in the workspace, user answers Q1-Q3 a, 2026-11-28). Core patches
listed in `CORE_PATCHES.md`.
- **Wrath enchantment** is data: a vanilla `minecraft:damage` effect, +1.25 per level, so it scales with attack charge and
  follows vanilla crit and sweep rules, like Sharpness; the incoming-damage handler is gone.
- **Educational** adds 3 x the mob's base `xpReward` x level (original `FMEventHandler:306-336`), only without Looting: no
  bonus on animals and other mobs whose base field is 0, none for worn gear. Access transformer `Mob.xpReward`.
- **Tainted imprints:** a fork kill of a tainted pig, sheep, cow, chicken or villager imprints `forbiddenmagic:tainted_<mob>`
  (vitium); the cage spawns the vanilla mob and taints it through Thaumaturge's `TaintInfection.tryInfect` (plain on
  Peaceful or in the host's wuss mode).
Tests: `FmNumberFixTests` (batch `fm_numbers`, 5). QA check `tainted_imprints`. Peaceful and wuss-mode refusal not tested
headlessly. Full pack test 2026-11-28 (`mc-lanes/packtest-fm-full-025.log`): all pass except Gadomancy's
`removal_spares_wards_and_the_field_stops_the_bursts`, FLAKY (passed alone); `fm_` + QA spec rerun 74 of 74, 218 quests load.
Deployed to the pack 2026-11-28 (0.2.4 archived). Needs in-game testing: QA check `tainted_imprints`.


## Launch audit fixes (0.2.6)

From the launch audit (workspace `docs/audits/launch-audit/forbidden-magic.md`, 2026-11-28). New `CREDITS.md` (every borrowed
asset and design; Thaumaturge textures by reference only), `PERMISSIONS.md`, `NOTICE`, `LICENSE` and toml credits aligned;
CREDITS and PERMISSIONS ship in the jar. The Wrath Cage checks its nearby-entity cap before creating a mob (core patch);
the Blood Seal LP map is cleared at logout and server stop. No gameplay change; no new in-game check.

## Audio pass (0.2.7)

From the workspace audio inventory (`docs/audits/audio-inventory.md`, decisions `docs/design/audio-pass-decisions.md`, A1 host first).
Fiery Core (Cluster) plays the vanilla experience-orb chime, quiet and low, for each drop it turns into a cluster, as the
original's `random.orb` did (core patch; Reforged had dropped it). Morph tool cycling plays Thaumaturge's `wandfail` at the
original's volume and pitch, in place of the `write` stand-in. No new sound event, so no subtitle or lang key (both sounds
carry their own). QA check `sounds`.

## Port audit fixes (0.2.8)

From the workspace's Oculifelis port comparison (`docs/audits/oculifelis-comparison.md`), each checked against the
original first. Bug fixes, so no QA check; pack test `fm_audit` (4 GameTests).
- **Impact durability** (adapter, `TtHarvest`, `TtItems.MorphTool.mineBlock`): the 3x3 now charges as the original's
  `ItemMorphPickaxe/ItemMorphShovel.onBlockDestroyed`: one point for every block of the area it harvests, the centre
  included, plus the centre's normal break charge (10 for a full 3x3; before, 1). The loop stops as soon as the tool
  breaks (the original kept harvesting with a size-0 stack).
- **Corrupting** (core patch): one 1-in-3 roll per broken infused stone, not one per drop; only shard drops
  (`thaumaturge:vis_crystals`, the essentia crystal) convert, each crystal into its own random sin shard, as the
  original (`FMEventHandler:415-443`). Other drops stay.
- **Wrath Cage idle cost** (adapter, `TtWrathCage.tick`): an empty cage returns before any lookup (redstone, essentia,
  config) until a crystal attunes it. The ticker stays registered: `getTicker` has no block entity to check, and a
  block state property for "attuned" would cost a model and a migration for ~nothing.
- **Kept deviation: the 16-block player gate.** Reforged's core spawns only with a player within 16 blocks
  (`WrathCageSpawnBehavior.spawnRound`); the original's `WrathSpawnerLogic.updateSpawner` has no player check. The user
  chose to keep it (2026-11-28: "Keep the 16-block gate").

## 0.2.9 (port finish)

- **SCHOOLS** research stub (`forbiddenmagic:schools`, Apocrypha (-1, 1), round, auto-unlock, enchanting table icon), present with Botania or Neo Vitae; parent of BOTANY and BLOODMAGIC as the original.
- **Emerald ore bonus**: `thaumaturge:infernal_bonus` data map, `#c:ores/emerald` gives `forbiddenmagic:emerald_fragment` (count 1, chance 0.25, TC4 no-bellows odds); pack test `fm_finish`.
- Dragonslayer and Dragonwrack removed (the original never registered them; user 2026-11-30).

## 0.2.10 (research background)

- **Bug**: the host draws every tab background with `blitLegacyBackground` (256 GUI px per copy, wrapping), so our non-seamless `forbiddenmagic:textures/misc/runecircle.png` showed as a quilt.
- **Cause**: TC4 (and so the original) showed one window of the texture and mapped the pan range over the rest (`GuiResearchBrowser.genResearchBackground` 264-270); the host tiles instead.
- **Fix**: client mixin, replaced in 0.2.11 (below). Pack test `fm_bg`.

## 0.2.11 (background moved to Castle Lib)

- The research tab background is drawn by Castle Lib (`castlelib` [0.2.0,), required) from `assets/forbiddenmagic/castlelib/research_backgrounds.json`; the module's own mixin, `forbiddenmagic.client.mixins.json` and `ResearchBackdrop` are deleted. No behaviour change. Pack test `fm_bg` checks the data file and that castlelib is loaded.

## 0.2.12 (research text step, 2026-12-01)

- English research text brought up to the mechanics: Wrath Cage stage 0 states the kept 16-block player gate (the
  original sentence said redstone instead of players); Emerald Transmutation stage 1 adds the Infernal Furnace emerald
  fragment. Our own addenda (Botania and Neo Vitae entries) rewritten to pass the `/text-style` lint (0 FAIL). Text only,
  all through the generators (`WRATH_OLD`/`WRATH_NEW`, `EMERALD_ADD` in `gen_thaumaturge_data.py`).
