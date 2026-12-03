# Forbidden Magic (Thaumaturge)

Forbidden Magic for NeoForge 1.21.1 on **Thaumaturge**. It is built from Forbidden Magic: Reforged's core (MIT, by
Tanjiro / MxxFoxx2) with a new adapter for Thaumaturge, and carries SpitefulFox's original content (WTFPL): the sin
aspects, nether shards, morphic tools, the Wrath Cage, the Blink Focus and the rest of the Apocrypha.

Made for the moving castle pack; Thaumic Concilium's port requires it.

Current version: **2.0.3-thaumaturge.0.2.13**. Minecraft 1.21.1, NeoForge.

## Requirements

- Required: NeoForge 21.1.265+, Thaumaturge 1.1.x (1.1.0 up to, not including, 1.2), Curios 9.5.1+,
  [Castle Lib](https://github.com/k1ngofpentacles/castle-lib) 0.2.0+ (draws the research tab background; data only)
- Optional: Thaumic Additions CE (supplies the infernum aspect; without it Forbidden Magic defines infernum itself), Thaumaturge Tinker 1.1.3+, Botania Revived, Neo Vitae.
  Thaumic Horizons and Witchery Remake are not listed as dependencies; their extra data applies only when they are loaded.

Never install it alongside Forbidden Magic: Reforged (same mod id) or a Thaumcraft 4 port.

## From the original

- **Aspects**: the sin aspects, including Infernus (mapped to Thaumic Additions' infernum when present).
- **Research**: the Apocrypha tab, 30 entries, opened after Thaumaturge's infusion unlock; 33 recipes, 8 enchantment infusions.
- **Enchantments** (applied by infusion): Wrath, Impact (3x3 break) and the other dark enchantments.
- **Tools**: morph pickaxe, shovel, sword and axe; Skull axe; Diabolist Fork; Spork.
- **Blocks**: tainted log, leaves, planks, sapling and stone; the Wrath Cage.
- **Spells and gear**: Blink Focus with the Hellfire and Pandemonium upgrades; Ring of Nutrition; Collar of Pain
  (banks vis on the stack); Crystalwell and Primewell scribing tools; Balanced Shard.
- **Other**: Emerald Transmutation, the Consuming garbage list, villager trades, the Witchery demon aspect (data only),
  the Corpus (flesh) aspect, tainted imprints of pig, sheep, cow, chicken and villager.
- **With Botania**: livingwood and dreamwood wand rods, manasteel, elementium and terrasteel caps, and the Euclidaisy,
  Whisperweed and Tainthistle. The Bloodthorn is registered but also needs Neo Vitae.
- **With Neo Vitae**: Blood Rod, Blood Staff Core, Alchemical Wand Cap, Bloody Scrivener's Tools, Rapier of the Strix,
  Eldritch Blood Orb, Bloodwell and Boundwell, Ritual of Sanity.

Not yet ported: Thaumic Tinkerer enchanter costs (that table cannot be extended); the Ars Magica witchwood rods and
vinteum cap and the Equivalent Exchange rod (ids exist, hidden, no recipe).

## New in this port

- **Balanced Shard variant with Thaumic Horizons**: when Horizons is loaded, the Balanced Shard recipes also use its
  wisp essence.
- **Wrath Cage player gate**: the cage only spawns while a player is within 16 blocks.
- **Castle Lib research background**: the Apocrypha tab is drawn by Castle Lib.

## Moved to Interstice

These additions now live in the separate content mod Interstice (install it to keep them). Interstice is not public
yet; it ships in a later release. Without it, Forbidden Magic runs on its own.

- Botania floating flower variants and potted flowers (`interstice:floating_<flower>`, `interstice:potted_<flower>`).

## Looks still owed

The mechanics work; these visual pieces are still being made:

- Blink: a short push of the view on arrival, and a landing pose when you arrive on the ground.
- Hellfire: the wand struck down at the stone.
- Shovel of the Purifier: the original's small bolts to each cleared spot of flux.

## Download

The current pre-release is [0.3.1](https://github.com/k1ngofpentacles/forbidden-magic-thaumaturge/releases/tag/v0.3.1).
Take the newest build from the [Releases](../../releases) page. Builds marked **pre-release** have passed the automated
tests but not yet the in-game test sweep. The `main` branch is development and may be ahead of any release.

See `docs/PORT_STATUS.md` for what maps to what, `docs/CORE_PATCHES.md` for changes to the Reforged core, and
`tools/README.md` for the data generators.

## Building

Copy the jars listed in `libs/README.md` into `libs/`, then `./gradlew build`.

## Tests

The GameTest suite (a headless NeoForge server that loads this mod with its dependencies and checks every datapack
reference and the mod's behaviour) and its runner live in
[moving-castle-kit](https://github.com/k1ngofpentacles/moving-castle-kit), together with the in-game QA checks
(the FTB Quests chapter **QA: Forbidden Magic**).

## Licence

Port and adapter code: MIT (see `LICENSE` and `NOTICE`, which keep Forbidden Magic: Reforged's notice). Original
Forbidden Magic content: WTFPL. Every borrowed asset and design (Thaumaturge, Botania, Blood Magic and Neo Vitae,
Primal Magick) is credited in `CREDITS.md`; Thaumaturge's asset permission is in `PERMISSIONS.md`.
