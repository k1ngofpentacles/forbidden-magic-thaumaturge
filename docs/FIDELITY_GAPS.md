# Fidelity gaps: original Forbidden Magic 0.575 vs this port

Refreshed 2026-11-27 (0.2.4; first static audit 2026-11-21). `F:` = `reference/src/Forbidden_Magic-1.7.10-0.575/fox/spiteful/forbidden/`.
Ours = this module. Reforged = Forbidden Magic: Reforged 2.0.3, the core we vendor. What is ported is in `PORT_STATUS.md`;
this file lists only what is missing or changed.

## State

Everything that has a 1.21.1 source mod is ported: the Thaumcraft and vanilla half, the Botania flowers and caps (Botania
Revived), the Blood Magic family (on Neo Vitae), the one Witchery hook (Just Another Witchery Remake), the fr, ja, ko and
zh_CN translations, and both creative tabs. The remaining gaps are content of mods with no 1.21.1 version, TC4
internals. The number checks (`docs/design/fm-number-checks-decisions.md`) were answered and built in 0.2.5.

## ⬜ Missing

Ars Magica 2 and Equivalent Exchange (`F:compat/Compat.java:130-235`). No 1.21.1 versions.
- Witchwood rod and staff core, vinteum cap, equivalent rod: registered (id stability), with no recipe or research, out
  of the creative tab and tagged `c:hidden_from_recipe_viewers`, as the original hid them when the mod was absent.
- EE3 EMC values (`Compat.java:235`), AM2 cross-wand recipes and aspects (`Compat.java:71-130`).

Thaumic Tinkerer and TC4 internals.
- Enchanter cost registration for the 8 enchantments and Kami aspect tags (`F:enchantments/DarkEnchantments.java`,
  `Compat.java:53-70`): Thaumaturge Tinker's table is immutable; the enchantments come from infusion instead.
- `addSmeltingBonus` emerald to fragment (`F:ForbiddenRecipes.java:613`, stack count 0, may never have worked).
- Soul rod core and Ender cap (`F:items/wands/ItemWandCores.java:25`): unused in the original's recipes.

Imprint list (`F:Config.java:169-209`).
- Special Mobs and Twilight Forest mobs: those mods are not in the pack. Ours adds Thaumaturge-only mobs instead (brainy
  husk and drowned, taint crawler, taintacle, cultist ranger).

Blood Magic leftovers: the Sword of the Dragonslayer and Dragonwrack are creative-only, as in the original (never
registered there).

## 🟡 Changed

- Infernus: original defines its own aspect (`F:DarkAspects.java:24`); ours maps to `thaumadditions:infernum` with a
  fallback pack when Thaumic Additions CE is absent (adapter).
- Number scale: object aspects x2.5, infusion x2, enchant infusion x4, crucible x3, arcane vis = sum of costs
  (generator; adapter). TC4 numbers are not kept. Corpus amounts stay TC4's (unscaled).
- `Config.noLust` removed; Lust is always on (adapter).
- Tainted pig, sheep, cow, chicken and villager imprints: Thaumaturge has them as vanilla mobs with its `TAINTED` trait,
  so they imprint pseudo ids (`forbiddenmagic:tainted_pig` ...) and the cage taints what it spawns (0.2.5, adapter + core).
- Hellfire and Pandemonium focus upgrades become settings of the `blink_focus` spell part (adapter).
- Collar of Pain banks vis on the stack and pours it into a hotbar wand; original was a Baubles amulet that held vis (adapter).
- Research: STUB and auto-unlock entries have one stage; the Apocrypha tab opens after `thaumaturge:unlock_infusion` (adapter).
- Euclidaisy drops Thaumic Horizons wisp essence when Horizons is loaded, else essentia crystals (adapter).
- Blood Seal polls the LP cap, since Neo Vitae posts no pre-add event (adapter).
- Wrath Cage spawns only with a player within 16 blocks (Reforged's core; the original has no player check). Kept by the
  user, 2026-11-28 (PORT_STATUS 0.2.8).
- Impact stops its 3x3 when the tool breaks; the original went on harvesting with the broken stack (adapter, 0.2.8).
- fr and ja were only partly translated upstream; missing and port-only keys fall back to English.

Compared and found 1:1 on 2026-11-27, or made so in 0.2.5 (Wrath enchantment as a vanilla damage effect, Educational on base experience) (details on the decision page): the Wrath shard roll (the original's tool branch
never added damage, so "swords only" matches), the tainted pickaxe break speed, and the rod capacities and craft costs
(Thaumaturge kept TC4's rod table, so no rescale is needed).

## Candidate work

1. Research pages show an empty bookmark gap for the absent Balanced Shard variant (cosmetic).
2. **Blocked:** Ars Magica, Equivalent Exchange, Tinkerer enchanter costs (no 1.21.1 mods, or an immutable table).

## Concilium dependencies

Grep of `mods/thaumic-concilium` for `forbiddenmagic:`: aspects `superbia`, `ira`, `desidia`, `invidia`, `luxuria`; shards (taint, wrath, envy, sloth, pride, greed, lust); `crystalwell`; caps `terrasteel_cap`, `manasteel_cap`, `elementium_cap`; rods `tainted_rod`, `infernal_rod`, `profane_rod`, `livingwood_rod`, `dreamwood_staff_rod`; research `rod_tainted`, `rod_infernal`, `rod_livingwood`, `rod_dreamwood`, `cap_*`. Keep these ids stable. (List from 2026-11-21; Concilium also uses `forbiddenmagic:corpus` since 0.2.0.)
