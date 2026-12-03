# Changes to the Forbidden Magic: Reforged core

The core under `src/main/java/dev/visfox/forbiddenreforged` is Forbidden Magic: Reforged 2.0.3 for 1.21.1 (MIT,
see `NOTICE`), decompiled from the release jar because the 1.21.1 branch source was not available. Its `integration/tc4`
package (the Thaumcraft 4 port adapter) is removed and `integration/thaumaturge` replaces it. Everything else is
unchanged except:

| File | Change | Why |
|---|---|---|
| `ForbiddenMagic.java` | Installs `TtHostAdapter`; registers Thaumaturge wand parts, the Blink spell part, the Wrath Cage conduit capability, the enchantment infusion serializer and the infernum fallback pack (`TtFallbackPacks`, only without Thaumic Additions CE) | Composition root for the new host |
| `FmItems.java` | Rod and cap items come from `HostItemFactoryServices.createWandPart` | Thaumaturge needs `ItemWandRod`/`ItemWandCap` items bound to its wand part registries |
| `FmItems.java` (Botania) | Registers `livingwood_rod`, `livingwood_inert_rod`, `dreamwood_rod`, `dreamwood_inert_rod` and `dreamwood_staff_rod` when Botania is loaded | Forbidden Magic's original Botania rods; their wand parts are host-side (`TtWands.botaniaRod`, Castle Lib's `shared/botania/BotaniaMana` since 0.3.0) |
| `integration/runtime/HostItemFactoryServices.java` | New default method `createWandPart(name, properties)` | As above; other hosts keep plain items |
| `FmCreativeTab.java` | `HIDDEN` id set kept out of the creative tab; with Botania, adds the flower items | Items whose source mod has no 1.21.1 version (vinteum cap, witchwood rods, equivalent rod, alchemical cap); Euclidaisy, Whisperweed, Tainthistle |
| `ForbiddenMagic.java` (Botania) | With Botania loaded, `BotaniaFlowers.register` (and the client half on the client) | The three Botania flowers |
| `FmSpawnerMobs.java` | `thaumcraft:*` entity ids → Thaumaturge's (taint spider → mind spider, plus taint crawler, taintacle, brainy husk/drowned, cultist ranger) | Wrath Cage imprint list |
| `FmEnchantmentEffects.java` | Corrupting converts drops in `thaumaturge:vis_crystals` (the host's shard) instead of `thaumcraft` drops; since 0.2.8 one 1-in-3 roll per block (not per drop) and one random sin shard per crystal, extra kinds as new `ItemEntity`s | Infused stone drops, as the original's `FMEventHandler:415-443` (port audit) |
| `FmConfig.java` | `SPEC = BUILDER.build()` moved back below the defines (the decompile had hoisted it to the top, as upstream builds it last in a static block) | With the spec built first it was empty, and reading any value in the mod constructor threw (fixed in 0.1.1) |
| `data/forbiddenmagic/tags/...` | `thaumcraft:*` ids → Thaumaturge ids | Infused stones, taint ingredients, the primal crusher |
| `FmCreativeTab.java` (Neo Vitae) | `alchemical_cap` leaves `HIDDEN` and is hidden only without Neo Vitae; with Neo Vitae adds `NeoVitaeContent.addCreativeContent` | The Blood Magic family on Neo Vitae |
| `ForbiddenMagic.java` (Neo Vitae) | With Neo Vitae loaded, `NeoVitaeContent.register` | The Blood Magic family: items, effects, ritual, events |
| `FmEnchantmentEffects.java` (Wrath, 0.2.5) | The `LivingIncomingDamageEvent` branch that added 1.25 x level for Wrath and `wrathDamage` are removed; `data/forbiddenmagic/enchantment/wrath.json` carries a vanilla `minecraft:damage` add effect (linear, 1.25 base, 1.25 per level above first) | The bonus then follows vanilla charge, crit and sweep rules as the original's did (fm-number-checks Q1 a) |
| `FmEnchantmentEffects.java` (Educational, 0.2.5) | `educationalExperience(original, baseReward, level)` = original + 3 x `Mob.xpReward` x level; `onExperienceDrop` applies it only to a `Mob` victim (animals, xpReward 0, get nothing extra) | The original multiplied the mob's base `experienceValue` field (fm-number-checks Q2 a). Needs `META-INF/accesstransformer.cfg` (`public net.minecraft.world.entity.Mob xpReward`, picked up by default) |
| `FmSpawnerMobs.java` (tainted imprints, 0.2.5) | Five imprint-only pseudo ids `forbiddenmagic:tainted_pig/sheep/cow/chicken/villager` (in `MOBS`), `baseId`, `isTaintedImprint`, `imprintId` | The original's tainted pig, sheep, cow, chicken and villager imprints (fm-number-checks Q3 a); Thaumaturge has them as a trait, not entity types |
| `FmEnchantmentEffects.java` (tainted imprints, 0.2.5) | Fork kill imprints `FmSpawnerMobs.imprintId(victim)` instead of the raw type id | A tainted pig etc. imprints its tainted pseudo id |
| `core/block/WrathCageSpawnBehavior.java` (0.2.5) | Spawns the pseudo id's base vanilla type and, after `addFreshEntity`, calls `HostEntityClassificationServices.taintMob` | Tainted cage spawns; host refusal (Peaceful, wuss mode) leaves the plain mob |
| `FmEnchantmentEffects.java` (audio pass) | Cluster plays `SoundEvents.EXPERIENCE_ORB_PICKUP` (0.2, pitch 0.7-0.9, `BLOCKS`) at the block for each drop it turns into a cluster | The original played `random.orb` there; Reforged dropped it (audio inventory: the one silent moment) |
| `core/block/WrathCageSpawnBehavior.java` (launch audit A1) | The nearby-entity cap is checked before `type.create`, not after | No entity is created and thrown away on each attempt at the cap |
| `client/WrathCageRenderer.java` (0.2.5) | Resolves the cage mob id through `FmSpawnerMobs.baseId` | A pseudo id has no entity type (the registry default would draw a pig) |
| `integration/runtime/HostEntityClassificationServices.java` (0.2.5) | New default method `taintMob(ServerLevel, LivingEntity)` (no-op) | Host taint hook; `TtHostAdapter` calls `TaintInfection.tryInfect` (host internal, on the host-update watch list with `MobTraits`) |
| `assets/forbiddenmagic/lang/en_us.json` (0.2.5) | `entity.forbiddenmagic.tainted_*` names | Crystal and creative-tab names (Russian and other languages fall back to English) |
| `FmConfig.java` (triage, 2026-12-01) | `garbageBlocks()` caches the parsed set against the config string it came from and returns it read-only | It was re-parsed (split, `ResourceLocation.parse`, registry look-up) for every drop a Consuming tool made; pack test `fm_triage` |
| `client/WrathCageRenderer.java` (triage, 2026-12-01) | One display entity per cage in a weak map, made again only when the mob id changes; `ResourceLocation.tryParse` | It created a new `Entity` (and parsed the id) every frame for every cage in view; not checked in the render harness |
