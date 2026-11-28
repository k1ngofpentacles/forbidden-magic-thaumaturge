# Forbidden Magic (Thaumaturge)

Forbidden Magic for NeoForge 1.21.1 on **Thaumaturge**. It is built from
Forbidden Magic: Reforged's host-agnostic core (MIT, by Tanjiro / MxxFoxx2) with a new
Thaumaturge host adapter, and carries SpitefulFox's original content (WTFPL): the sin aspects, nether shards, morphic
tools, the Wrath Cage, the Blink Focus and the rest of the Apocrypha.

It adds the Corpus (flesh) aspect, TC4's FLESH, next to the sins.

Made for the moving castle pack; Thaumic Concilium's port requires it.

- Requires: NeoForge 21.1, Thaumaturge 1.1+, Curios 9.5+
- Optional: Thaumic Additions CE (supplies the infernum aspect; a fallback is built in), Thaumaturge Tinker

See `docs/PORT_STATUS.md` for what maps to what, `docs/CORE_PATCHES.md` for changes to the Reforged core, and
`tools/README.md` for the data generator.

## Building

Copy the jars listed in `libs/README.md` into `libs/`, then `./gradlew build`.

## Licence

Port and adapter code: MIT (see `LICENSE` and `NOTICE`, which keep Forbidden Magic: Reforged's notice). Original
Forbidden Magic content: WTFPL. Every borrowed asset and design (Thaumaturge, Botania, Blood Magic and Neo Vitae,
Primal Magick) is credited in `CREDITS.md`; Thaumaturge's asset permission is in `PERMISSIONS.md`.

## In-game testing

The manual checks for this mod are the FTB Quests chapter **QA: Forbidden Magic** (`qa_forbidden_magic`, spec `tools/qa-quests/specs/forbidden_magic.json` in the workspace); nothing is listed here.
