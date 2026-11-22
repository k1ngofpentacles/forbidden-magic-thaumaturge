# Fidelity gaps: original Forbidden Magic 0.575 vs this port

Static audit, 2026-11-21; nothing tested in game. `F:` = `reference/src/Forbidden_Magic-1.7.10-0.575/fox/spiteful/forbidden/`. Ours = this module. Reforged = Forbidden Magic: Reforged 2.0.3, the core we vendor. Counts are by item family, approximate for recipes and research.

## Summary

| Area | ✅ | 🟡 | ⬜ | Notes |
|---|---|---|---|---|
| Aspects (6 sins + infernus) | 6 | 1 | 0 | infernus is `thaumadditions:infernum` |
| Items | 22 | 2 | 5 | all 5 missing are Blood Magic items |
| Blocks | 12 | 0 | 4 | the 4 Botania flowers |
| Enchantments (8) | 8 | 0 | 0 | max level, costs, targets match |
| Wand rods (10 in original) | 6 | 0 | 4 | blood, blood staff, witchwood, witchwood staff |
| Wand caps (6) | 5 | 1 | 0 | vinteum has no recipe |
| Research (about 52 in original) | 30 | 0 | about 22 | Botania 4, Blood Magic 7, Ars/witchwood 3, cap pages |
| Recipes | about 33 | about 4 | about 12 | |
| Event behaviours | 15 | 2 | 4 | |
| Potions (2) | 0 | 0 | 2 | Blood Seal, Dragonwrack |
| Config options | 12 | 0 | 6 | mod-toggle options |
| Languages | 2 | 0 | 4 | en, ru; original also fr, ja, ko, zh_CN |

The Thaumcraft and vanilla half is ported in full. Every gap is a third-party-mod feature (Blood Magic, Botania flowers, Ars Magica, Equivalent Exchange, Thaumic Tinkerer) or a TC4 internal.

## ⬜ Missing

Blood Magic family (`F:compat/BloodMagic.java`, gated on `Compat.bm`). Ours: none. A 1.21.1 Blood Magic exists and the pack plans Neo Vitae (MIT), so this is blocked on a decision, not a missing mod.
- Bloody Scrivener's Tools `F:items/scribes/ItemBloodwell.java`; Bound Scribing Tools `ItemBoundwell.java`.
- Eldritch Blood Orb `F:items/ItemDivineOrb.java`; crafting it also hands back an Eldritch Object (`F:FMEventHandler.java:621-638`).
- Rapier of the Strix `F:items/tools/ItemBloodRapier.java`; Sword of the Dragonslayer `F:items/tools/ItemDragonslayer.java`.
- Blood Seal potion `F:potions/PotionBloodSeal.java` with its LP-cap handler (`F:FMEventHandler.java:596-619`); Dragonwrack potion `F:potions/PotionDragonwrack.java`.
- Blood wand rod and staff core (`F:items/ItemForbiddenItems`-registered `WAND_ROD_BLOOD`, `STAFF_ROD_BLOOD`; `F:items/wands/BloodWandUpdate.java`, `BloodStaffUpdate.java`).
- Blood-rod owner tooltip (`F:FMEventHandler.java:582-594`); blood rod plus alchemical cap applies weakness on hit (`F:FMEventHandler.java:535-548`). Ours has the creative-only and profane-contract tooltips only.
- Ritual of Sanity `F:compat/RitualSanity.java`.
- Research BLOODMAGIC, ROD_blood, ROD_blood_staff, CAP_alchemical, BLOODWELL, BLOODRAPIER, ELDRITCHORB (`F:compat/BloodMagic.java:45-231`).

Botania (`F:compat/ForbiddenBotany.java`, `F:tiles/SubTile*.java`). Botania Revived exists for 1.21.1 and `tools/gen_botania_data.py` already depends on it.
- Flowers Euclidaisy, Whisperweed, Tainthistle, Bloodthorn (`F:tiles/SubTileEuclidaisy.java` and siblings). Ours: none (the names appear only in `tools/original/en_US.lang`).
- Research EUCLIDAISY, WHISPERWEED, TAINTHISTLE (`ForbiddenBotany.java:244,274,303`); CAP_terrasteel page (`:220`). Ours: `botany.json` is the header only; the terrasteel cap recipe exists with no page.

Ars Magica 2 and Equivalent Exchange (`F:compat/Compat.java:130-235`). No 1.21.1 versions.
- Witchwood rod and staff core (`ManaWandUpdate`, `ManaStaffUpdate`), vinteum cap, equivalent rod: the items exist in our registry and lang but have no recipe or research. Research ROD_witchwood, ROD_witchwood_staff, CAP_vinteum (`Compat.java:138-207`): none.
- EE3 EMC values (`Compat.java:235`), AM2 cross-wand recipes and aspects (`Compat.java:71-130`): none.

Thaumic Tinkerer and TC4 internals.
- Enchanter cost registration for the 8 enchantments, Kami aspect tags (`F:enchantments/DarkEnchantments.java`, `Compat.java:53-70`): none; Thaumaturge Tinker's table is immutable (known).
- `addSmeltingBonus` emerald to fragment (`F:ForbiddenRecipes.java:613`, stack count 0, may never have worked): none.
- Soul rod core and Ender cap (`F:items/wands/ItemWandCores.java:25`): unused in original recipes; none.
- Tainted pig, sheep, cow, chicken and villager in the imprint list (`F:Config.java`), plus Special Mobs and Twilight Forest mobs: none. Ours adds Thaumaturge-only mobs (brainy husk and drowned, taint crawler, taintacle, cultist ranger).
- Two creative tabs (`itemGroup.forbidden`, `itemGroup.mobcrystal`): ours has one (`FmCreativeTab`).
- Translations fr_FR, ja_JP, ko_KR, zh_CN: ours en_us and ru_ru.

## 🟡 Changed

- Infernus: original defines its own aspect (`F:DarkAspects.java:24`); ours maps to `thaumadditions:infernum` with a fallback pack (adapter).
- Number scale: object aspects x2.5, infusion x2, enchant infusion x4, crucible x3, arcane vis = sum of costs (generator; adapter). TC4 numbers are not kept.
- `Config.noLust` removed; Lust is always on (adapter).
- Wrath shard roll (`F:FMEventHandler.java:196-247`): original adds weapon damage for any tool or sword and uses `IMob`; ours counts swords only (`heldWrathDamage`) and uses `Enemy` (Reforged).
- Wrath enchantment: original 1.25 x level as an enchantment damage bonus (`F:enchantments/EnchantmentWrath.java`); ours adds `wrathDamage(level)` on incoming damage (Reforged; formula not compared).
- Educational: original `3 x XP x level` only without Looting (`F:FMEventHandler.java:306-340`); ours uses `educationalExperience` on the experience event (Reforged; numbers not compared).
- Rod capacities (150, 150, 50) and cost 12 carried over from TC4 without rescaling to Thaumaturge's vis; update behaviours are the core's `WandBehaviors`.
- Hellfire and Pandemonium focus upgrades become settings of the `blink_focus` spell part (adapter).
- Collar of Pain banks vis on the stack and pours it into a hotbar wand; original was a Baubles amulet that held vis (adapter).
- Research: STUB and auto-unlock entries have one stage; the Apocrypha tab opens after `thaumaturge:unlock_infusion` (adapter).
- Tainted pickaxe break speed (`F:FMEventHandler.java:77-96`): present in `FmToolEvents.onBreakSpeed`, formula not compared.

## Candidate work, ranked by player-visible value

1. **Botania flowers (4) with research.** Botania Revived is in the pack and the Botania generator exists. **Adapter code** (functional-flower classes) plus **data-only** (research, lang, loot). Original `F:tiles/SubTile*.java`, `ForbiddenBotany.java:244-303`. Not used by Concilium.
2. **Recipes and pages for items that already exist** (terrasteel cap page, alchemical cap, vinteum cap, equivalent rod): give each a recipe or hide it. **Data-only**. Concilium uses `terrasteel_cap`, `manasteel_cap` and `elementium_cap`: keep those ids.
3. **Blood Magic family** (orb, scribing tools, rapier, Dragonslayer, blood rod and staff, two potions). **Unblocked** (user, 2026-11-21): target Neo Vitae; brief `docs/agents/briefs/fm-gaps-2-bloodmagic.md`. The rapier, sword and potions could be standalone **adapter code** without LP. Check Concilium's phase 10 plan before starting.
4. **Translations** (fr, ja, ko, zh_CN): port the original `.lang` files (WTFPL) through the generator. **Data-only**.
5. **Ars Magica, Equivalent Exchange, Tinkerer enchanter costs.** **Blocked**: no 1.21.1 mods, or an immutable table.
6. **Tainted animals in the imprint list.** **Blocked** unless Thaumaturge has such entities (check its entity ids).
7. **Numeric spot checks** (wrath shard, educational, tainted pickaxe, rod capacities): only if stricter parity is wanted.

## Concilium dependencies

Grep of `mods/thaumic-concilium` for `forbiddenmagic:`: aspects `superbia`, `ira`, `desidia`, `invidia`, `luxuria`; shards (taint, wrath, envy, sloth, pride, greed, lust); `crystalwell`; caps `terrasteel_cap`, `manasteel_cap`, `elementium_cap`; rods `tainted_rod`, `infernal_rod`, `profane_rod`, `livingwood_rod`, `dreamwood_staff_rod`; research `rod_tainted`, `rod_infernal`, `rod_livingwood`, `rod_dreamwood`, `cap_*`. None are in the missing list. Candidates 1 and 2 touch the Botania caps and rods, so keep those ids stable.
