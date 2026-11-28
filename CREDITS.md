# Credits

This mod is Forbidden Magic for NeoForge 1.21.1 on Thaumaturge. It is built from other people's work, listed here with
their licences. "Altered" marks every file or design we changed.

## Forbidden Magic 0.574/0.575 (1.7.10), by SpitefulFox: WTFPL

The design, behaviour, research text and most of the art.

- **Art, unaltered** (inherited through Forbidden Magic: Reforged, renamed to 1.21.1 paths): the seven sin aspect icons
  (`textures/aspects/desidia`, `gula`, `infernus`, `invidia`, `ira`, `luxuria`, `superbia`), the blocks (Arcane Cake top,
  bottom and inside, Euclidaisy, Whisperweed, Tainthistle, Bloodthorn, black flower, Umbral Rose, Spirit Box, star
  block, tainted sapling, leaves, logs, planks and stone), the items (morphic and Eye tools, Skull Axe, Diabolist Fork,
  Spork, Riding Crop, Collar of Pain, Ring of Nutrition, Blood Rapier, Dragonslayer, Eldritch Blood Orb, emerald
  fragment, black dye, the envy, lust, pride, wrath and taint shards, Tainted Blood Shard, taint coal, taint fruit,
  tainted pickaxe and shovel, the Blink Focus ornament and the manasteel caps), the research icons in `textures/misc/`
  and the wand model textures in `textures/model/` (caps: alchemical, elementium, manasteel, orichalcum, terrasteel,
  vinteum; rods: blood, equivalent, livingwood, neutronium, profane, profaned, tainted).
- **Art, altered:** the Blood Seal and Dragonwrack effect icons (`textures/mob_effect/`), cropped from the original's
  `misc/potions.png` by `tools/gen_neovitae_data.py`.
- **Text:** the original lang files in `tools/original/` (`en_US`, `fr_FR`, `ja_JP`, `ko_KR`, `zh_CN`.lang), kept as data
  for the generator. The research text in the mod comes from them, altered: reworded where the Thaumaturge version works
  differently.
- **Code:** the Botania (`ForbiddenBotany`) and Blood Magic (`compat/BloodMagic.java`) integrations are translated into
  `tools/gen_botania_data.py`, `tools/gen_neovitae_data.py`, `integration/botania` and `integration/neovitae`, altered for
  Botania Revived and Neo Vitae.

This project is not endorsed by the original author.

## Forbidden Magic: Reforged 2.0.3, by Tanjiro (MxxFoxx2): MIT

The host-agnostic core (`src/main/java/dev/visfox/forbiddenreforged/**` outside our `integration/thaumaturge`,
`integration/botania` and `integration/neovitae`). Its `NOTICE` is kept and shipped. Altered: every change is listed in
`docs/CORE_PATCHES.md`. The equivalent rod item icon (`textures/item/equivalent_rod.png`) is Reforged's, unaltered.

## Thaumaturge, by Leclowndu93150 and contributors: assets used with the author's permission

On 2026-11-27 the author allowed projects that depend on Thaumaturge to use its assets (`PERMISSIONS.md`). This mod copies
**no** Thaumaturge file. It uses these by reference (resource location), drawn from the Thaumaturge jar at run time:

| Thaumaturge asset | Used for | How |
|---|---|---|
| `item/wand_rod_bone`, `item/staff_rod_bone` | every Forbidden Magic wand rod and staff rod item | layer 0, tinted in code (`client/FmItemTints`); our own vein overlay (`textures/item/overlay/rod_*`) on top, positioned on the host rod's outline when `tools/gen_art.py` runs |
| `item/wand_cap_silver` (with its animation), `item/wand_cap_iron` | the alchemical, vinteum, elementium, inert elementium and terrasteel cap items | tinted |
| `item/scribing_tools` | the Bloodwell, Boundwell, Crystalwell and Primewell | layer 0, with our ink overlays (`textures/item/overlay/ink_*`) |
| `item/essentia_crystal` | the Mob Crystal (empty and filled) | tinted |
| `item/focus_1` | the Blink Focus | tinted grey, with the original's ornament on top |
| `textures/models/wand_rod_silverwood.png`, `wand_rod_blaze.png` | the held dreamwood and infernal rods (`TtWands`) | as the rod model texture |
| sound event `thaumaturge:wandfail` (`TTSounds.WANDFAIL`) | morph tool form cycling and the Taint Shovel, as the original's `thaumcraft:wandfail` | played by reference; no sound file is shipped |

Thaumaturge's code is All Rights Reserved and is not included; this mod compiles against it.

## Botania (Botania Revived), by Vazkii, VelronDevs and the Botania team: Botania License

The livingwood and dreamwood rods, the Botania caps and the Euclidaisy, Whisperweed, Tainthistle and Bloodthorn flowers
are built on Botania Revived's API (`integration/botania`): mana, special flowers and their client registration, which
follow the pattern of Botania's own add-on modules. The flower models use Botania's `block/shapes/cross` model by
reference. No Botania code or art is copied. Following the Botania License: Botania is credited here, our flower code is
our own adaptation of the original Forbidden Magic flowers, and this mod is free and never sold.

## Blood Magic (1.7.10), by WayofTime: CC BY 4.0; Neo Vitae, by WayofTime and Saereth: MIT

Forbidden Magic's Blood Magic family (blood rod, Eldritch Blood Orb, Rapier of the Strix, Blood Seal, Ritual of Sanity and
the rest) is rebuilt on Neo Vitae's API (`integration/neovitae`); the Blood Magic mechanics it refers to (LP, soul network,
altar tiers, binding) are Blood Magic's, mapped to Neo Vitae's (altered: see `tools/gen_neovitae_data.py`). No Blood Magic
or Neo Vitae code or art is copied.

## Primal Magick, by Verdus: MIT (art included)

The despair, sloth, greed and gluttony shard icons are Primal Magick's essence shards, altered: halved to 16x16 and
recoloured (`tools/gen_art.py`).

## Drawn for this port (MIT)

The Corpus aspect icon (`tools/gen_corpus_icon.py`), the Blink Focus spell glyph (`textures/foci/blink_focus.png`), the
Arcane Cake side and the rod and ink overlays (`tools/gen_art.py`).

## Thaumaturge adapter and port work

k1ngofpentacles, for the moving castle pack (MIT, see `LICENSE`).
