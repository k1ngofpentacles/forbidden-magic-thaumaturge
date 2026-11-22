# Changes to the Forbidden Magic: Reforged core

The core under `src/main/java/dev/visfox/forbiddenreforged` is Forbidden Magic: Reforged 2.0.3 for 1.21.1 (MIT,
see `NOTICE`), decompiled from the release jar because the 1.21.1 branch source was not available. Its `integration/tc4`
package (the Thaumcraft 4 port adapter) is removed and `integration/thaumaturge` replaces it. Everything else is
unchanged except:

| File | Change | Why |
|---|---|---|
| `ForbiddenMagic.java` | Installs `TtHostAdapter`; registers Thaumaturge wand parts, the Blink spell part, the Wrath Cage conduit capability, the enchantment infusion serializer and the infernum fallback pack | Composition root for the new host |
| `FmItems.java` | Rod and cap items come from `HostItemFactoryServices.createWandPart` | Thaumaturge needs `ItemWandRod`/`ItemWandCap` items bound to its wand part registries |
| `FmItems.java` (Botania) | Registers `livingwood_rod`, `livingwood_inert_rod`, `dreamwood_rod`, `dreamwood_inert_rod` and `dreamwood_staff_rod` when Botania is loaded | Forbidden Magic's original Botania rods; their wand parts are host-side (`TtWands.botaniaRod`, `integration/botania/BotaniaMana`) |
| `integration/runtime/HostItemFactoryServices.java` | New default method `createWandPart(name, properties)` | As above; other hosts keep plain items |
| `FmCreativeTab.java` | `HIDDEN` id set kept out of the creative tab; with Botania, adds the flower items | Items whose source mod has no 1.21.1 version (vinteum cap, witchwood rods, equivalent rod, alchemical cap); Euclidaisy, Whisperweed, Tainthistle |
| `ForbiddenMagic.java` (Botania) | With Botania loaded, `BotaniaFlowers.register` (and the client half on the client) | The three Botania flowers |
| `FmSpawnerMobs.java` | `thaumcraft:*` entity ids → Thaumaturge's (taint spider → mind spider, plus taint crawler, taintacle, brainy husk/drowned, cultist ranger) | Wrath Cage imprint list |
| `FmEnchantmentEffects.java` | Corrupting checks for `thaumaturge` drops instead of `thaumcraft` | Infused stone drops |
| `FmConfig.java` | `SPEC = BUILDER.build()` moved back below the defines (the decompile had hoisted it to the top, as upstream builds it last in a static block) | With the spec built first it was empty, and reading any value in the mod constructor threw (fixed in 0.1.1) |
| `data/forbiddenmagic/tags/...` | `thaumcraft:*` ids → Thaumaturge ids | Infused stones, taint ingredients, the primal crusher |
| `FmCreativeTab.java` (Neo Vitae) | `alchemical_cap` leaves `HIDDEN` and is hidden only without Neo Vitae; with Neo Vitae adds `NeoVitaeContent.addCreativeContent` | The Blood Magic family on Neo Vitae |
| `ForbiddenMagic.java` (Neo Vitae) | With Neo Vitae loaded, `NeoVitaeContent.register` | The Blood Magic family: items, effects, ritual, events |
