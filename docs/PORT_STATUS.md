# Port status

Forbidden Magic (Thaumaturge) is Forbidden Magic: Reforged's host-agnostic core with a Thaumaturge host adapter in
`integration/thaumaturge`. The core's content catalogs become datapack JSON at build time (`tools/`); the adapter
covers the runtime.

Legend: ✅ ported · 🟡 partial · ⬜ not available

| Area | Status | Notes |
|---|---|---|
| Sin aspects | ✅ | `forbiddenmagic:ira`, `gula`, `invidia`, `superbia`, `desidia`, `luxuria`. Infernus is Thaumic Additions CE's `thaumadditions:infernum`, with a fallback when that mod is absent. Lust can no longer be disabled by config |
| Research tab "Apocrypha" | ✅ | 30 entries, original layout. Opens after Thaumaturge's `unlock_infusion`. Two stages per entry (theory, then recipes); STUB/auto-unlock entries have one |
| Recipes | ✅ | 14 infusion, 8 enchantment infusion, 4 crucible, 2 arcane plus the vanilla crafting recipes |
| Enchantments | ✅ | Real enchantments applied in Thaumaturge's infusion matrix through `forbiddenmagic:infusion_enchantment`, which reports Thaumaturge's infusion-enchantment recipe type (Thaumaturge's own type only takes its fixed list) |
| Wand rods and caps | ✅ | Tainted, infernal, profane, equivalent rods; alchemical and the Botania/Ars caps as Thaumaturge wand parts. Rod update behaviour (taint recharge, nether recharge, the profane contract) is the core's |
| Hellfire wand trigger | ✅ | Wand with no focus on the top of obsidian or netherrack |
| Blink Focus | ✅ | A Thaumaturge focus inscribed with the `forbiddenmagic:blink_focus` part. Hellfire/Pandemonium are the part's `upgrade` setting; Potency and Enlarge are settings too |
| Morphic tools, skull axe, fork, taint tools | ✅ | Elemental/thaumium tiers. Impact breaks 3x3; Voidtouched mends and carries 1 warp |
| Ring of Nutrition, Collar of Pain | ✅ | Curios ring and necklace. Thaumaturge's vis amulet holds no vis, so the collar banks its doses and pours them into a hotbar wand |
| Crystalwell, Primewell | ✅ | In `thaumaturge:scribing_tools`; the spent crystalwell grants 4–7 of each primal |
| Wrath Cage | ✅ | Thaumaturge essentia conduit (tubes push in) and pulls from neighbours itself; same three-channel storage |
| Object and entity aspects | ✅ | Added to Thaumaturge's values (x2.5 scale) |
| Villager trades | ✅ | Profane wand; a fire bolt focus replaces TC4's fire focus |
| Thaumic Tinkerer enchanter costs | ⬜ | Thaumaturge Tinker's cost table is immutable; the enchantments come from infusion instead |
| Ars Magica / Botania / Equivalent Exchange content | ⬜ | No 1.21.1 versions: the witchwood rod, vinteum/mana caps and the equivalent rod have no recipe |

## Needs in-game testing

- The Apocrypha tab opens, entries unlock in order, and recipes show on their pages.
- Infusion enchanting with a Forbidden enchantment on a valid tool, including the cost increase per extra enchantment.
- Wand assembly with the Forbidden rods; the infernal rod recharging in the Nether, the tainted rod in taint.
- The Wrath Cage with Thaumaturge tubes and jars.
- Blink Focus casting (128-block range) and both upgrades.

## Install notes

This mod uses the mod id `forbiddenmagic`, like Forbidden Magic: Reforged: remove `forbidden-magic-2.0.3-1.21.1.jar`
and any Thaumcraft 4 port from the pack before adding it.
