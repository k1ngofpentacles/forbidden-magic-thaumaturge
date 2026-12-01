# Forbidden Magic (Thaumaturge)

Forbidden Magic for NeoForge 1.21.1 on **Thaumaturge**. It is built from
Forbidden Magic: Reforged's core (MIT, by Tanjiro / MxxFoxx2) with a new adapter for
Thaumaturge, and carries SpitefulFox's original content (WTFPL): the sin aspects, nether shards, morphic
tools, the Wrath Cage, the Blink Focus and the rest of the Apocrypha.

It adds the Corpus (flesh) aspect, TC4's FLESH, next to the sins. With Botania Revived installed it adds the livingwood and
dreamwood wand cores, the manasteel, elementium and terrasteel caps and the Euclidaisy, Whisperweed and Tainthistle;
with Neo Vitae, the Blood Magic family (Blood Rod, Blood Staff Core, Alchemical Wand Cap, Bloody Scrivener's Tools, Rapier of the Strix, Eldritch Blood Orb).

Made for the moving castle pack; Thaumic Concilium's port requires it.

Current version: **2.0.3-thaumaturge.0.2.12**.

- Requires: Minecraft 1.21.1, NeoForge 21.1.265+, Thaumaturge 1.1.x, Curios 9.5.1+,
  [Castle Lib](https://github.com/k1ngofpentacles/castle-lib) 0.2.0+ (draws the research tab background)
- Optional: Thaumic Additions CE (supplies the infernum aspect; a fallback is built in), Thaumaturge Tinker 1.1.3+,
  Botania Revived, Neo Vitae

Never install it alongside Forbidden Magic: Reforged (same mod id) or a Thaumcraft 4 port.

See `docs/PORT_STATUS.md` for what maps to what, `docs/CORE_PATCHES.md` for changes to the Reforged core, and
`tools/README.md` for the data generators.

## Download

Take the newest build from the [Releases](../../releases) page. Builds marked **pre-release** have passed the automated
tests but not yet the in-game test sweep. The `main` branch is development and may be ahead of any release.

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
