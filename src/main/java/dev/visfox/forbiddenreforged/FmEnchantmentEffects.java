package dev.visfox.forbiddenreforged;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import dev.visfox.forbiddenreforged.core.wand.WandRodKind;
import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import dev.visfox.forbiddenreforged.integration.runtime.HostWandInspectionServices;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

public final class FmEnchantmentEffects {
   private static final TagKey<Block> INFUSED_STONES = TagKey.create(Registries.BLOCK, ForbiddenMagic.id("infused_stones"));
   /** The host's shard items (Thaumaturge: {@code thaumaturge:vis_crystals}, the essentia crystal). Original: Config.thaumcraftShard. */
   private static final TagKey<Item> SHARDS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("thaumaturge", "vis_crystals"));
   private static final List<String> SIN_POOL = List.of("wrath", "envy", "gluttony", "pride", "lust", "sloth", "greed");

   private FmEnchantmentEffects() {
   }

   public static void register() {
      NeoForge.EVENT_BUS.addListener(FmEnchantmentEffects::onBlockDrops);
      NeoForge.EVENT_BUS.addListener(FmEnchantmentEffects::onLivingDrops);
      NeoForge.EVENT_BUS.addListener(FmEnchantmentEffects::onExperienceDrop);
      NeoForge.EVENT_BUS.addListener(FmEnchantmentEffects::onIncomingDamage);
   }

   public static boolean isGarbage(ItemStack stack) {
      return FmConfig.garbageBlocks().contains(stack.getItem());
   }

   public static ItemStack sinShard(RandomSource random) {
      String vice;
      do {
         vice = SIN_POOL.get(random.nextInt(SIN_POOL.size()));
      } while (vice.equals("lust") && FmConfig.lustDisabled());

      return vice.equals("gluttony") ? new ItemStack((ItemLike)FmItems.GLUTTONY_SHARD.get()) : new ItemStack((ItemLike)FmItems.DEADLY_SHARDS.get(vice).get());
   }

   public static boolean corruptRoll(RandomSource random) {
      return random.nextInt(3) == 1;
   }

   public static ItemStack greedyDrop(boolean villager, int roll) {
      if (villager) {
         return new ItemStack(Items.EMERALD);
      } else {
         return roll < 3 ? new ItemStack((ItemLike)FmItems.EMERALD_FRAGMENT.get()) : ItemStack.EMPTY;
      }
   }

   /** Original (FMEventHandler:306-336): extra experience = 3 x the mob's base xpReward field x level, on top of the drop. */
   public static int educationalExperience(int original, int baseReward, int level) {
      return original + 3 * baseReward * level;
   }

   public static float clusterChance(int level) {
      return 0.2F + 0.075F * (float)level;
   }

   private static void onBlockDrops(BlockDropsEvent event) {
      if (FmEnchantments.enabled()) {
         Entity breaker = event.getBreaker();
         if (breaker instanceof ServerPlayer player && !(breaker instanceof FakePlayer)) {
            ItemStack tool = event.getTool();
            int consuming = FmEnchantments.level(player.level().registryAccess(), tool, FmEnchantments.CONSUMING);
            if (consuming > 0) {
               event.getDrops().removeIf(dropx -> isGarbage(dropx.getItem()));
            }

            int cluster = FmEnchantments.level(player.level().registryAccess(), tool, FmEnchantments.CLUSTER);
            if (cluster > 0 && FmEnchantments.level(player.level().registryAccess(), tool, Enchantments.FORTUNE) == 0) {
               RandomSource random = event.getLevel().getRandom();
               float chance = clusterChance(cluster);

               for (ItemEntity drop : event.getDrops()) {
                  ItemStack before = drop.getItem();
                  ItemStack after = HostAdapterRegistry.requireEnchantmentEffects().specialMiningDrop(event.getState(), before, chance, random);
                  drop.setItem(after);
                  if (!ItemStack.isSameItem(before, after)) {
                     // Original (FMEventHandler cluster branch): random.orb at 0.2, pitch 0.7-0.9, once per converted drop.
                     event.getLevel().playSound(null, event.getPos(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.2F, 0.7F + random.nextFloat() * 0.2F);
                  }
               }
            }

            int corrupting = FmEnchantments.level(player.level().registryAccess(), tool, FmEnchantments.CORRUPTING);
            // Original (FMEventHandler:415-443): one 1-in-3 roll per block; every shard drop then becomes that many sin
            // shards, each picked on its own. Non-shard drops stay.
            if (corrupting > 0 && event.getState().is(INFUSED_STONES) && corruptRoll(event.getLevel().getRandom())) {
               RandomSource random = event.getLevel().getRandom();
               List<ItemEntity> extra = new java.util.ArrayList<>();

               for (ItemEntity drop : event.getDrops()) {
                  ItemStack stack = drop.getItem();
                  if (stack.is(SHARDS)) {
                     List<ItemStack> sins = new java.util.ArrayList<>();
                     for (int i = 0; i < stack.getCount(); i++) {
                        ItemStack sin = sinShard(random);
                        sins.stream().filter(s -> ItemStack.isSameItemSameComponents(s, sin)).findFirst()
                           .ifPresentOrElse(s -> s.grow(1), () -> sins.add(sin));
                     }
                     drop.setItem(sins.get(0));
                     for (int i = 1; i < sins.size(); i++) {
                        extra.add(new ItemEntity(event.getLevel(), drop.getX(), drop.getY(), drop.getZ(), sins.get(i)));
                     }
                  }
               }
               event.getDrops().addAll(extra);
            }

            return;
         }
      }
   }

   public static boolean silverfishEmeraldRoll(boolean windsweptHills, int roll, int looting) {
      return roll <= (windsweptHills ? 2 + looting * 2 : 1 + looting * 3);
   }

   public static boolean skullAxeRoll(int roll, int looting, int baseChance, int lootingMultiplier) {
      return roll <= baseChance + looting * lootingMultiplier;
   }

   private static void onLivingDrops(LivingDropsEvent event) {
      LivingEntity victim = event.getEntity();
      ResourceLocation victimType = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType());
      if (FmConfig.silverfishEmeralds() && event.isRecentlyHit() && victimType.equals(ResourceLocation.withDefaultNamespace("silverfish"))) {
         Entity killer = event.getSource().getEntity();
         if (killer instanceof ServerPlayer player) {
            boolean windsweptHills = victim.level()
               .getBiome(victim.blockPosition())
               .is(ResourceKey.create(Registries.BIOME, ResourceLocation.withDefaultNamespace("windswept_hills")));
            if (windsweptHills || !(killer instanceof FakePlayer)) {
               int looting = FmEnchantments.level(player.level().registryAccess(), player.getMainHandItem(), Enchantments.LOOTING);
               int bound = windsweptHills ? 30 : 70;
               int roll = victim.getRandom().nextInt(bound);
               if (silverfishEmeraldRoll(windsweptHills, roll, looting)) {
                  addDrop(event, new ItemStack((ItemLike)FmItems.EMERALD_FRAGMENT.get()));
               }
            }
         }
      }

      Entity attacker = event.getSource().getEntity();
      if (attacker instanceof ServerPlayer playerx && !(attacker instanceof FakePlayer) && event.isRecentlyHit()) {
         if (FmEnchantments.enabled()) {
            greedyDrops(event, playerx);
         }

         ItemStack weapon = playerx.getMainHandItem();
         if (weapon.is((Item)FmItems.SKULL_AXE.get())) {
            skullAxeDrops(event, playerx, weapon);
         }

         if (!weapon.is((Item)FmItems.DIABOLIST_FORK.get())) {
            return;
         }

         if (FmSpawnerMobs.canImprint(event.getEntity().getType())) {
            String id = FmSpawnerMobs.imprintId(event.getEntity());

            for (int slot = 0; slot < playerx.getInventory().getContainerSize(); slot++) {
               ItemStack candidate = playerx.getInventory().getItem(slot);
               if (candidate.is((Item)FmItems.MOB_CRYSTAL.get()) && MobCrystalItem.mob(candidate) == null) {
                  MobCrystalItem.setMob(candidate, id);
                  break;
               }
            }
         }

         return;
      }
   }

   private static void skullAxeDrops(LivingDropsEvent event, ServerPlayer player, ItemStack weapon) {
      LivingEntity victim = event.getEntity();
      ResourceLocation type = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType());
      int looting = FmEnchantments.level(player.level().registryAccess(), weapon, Enchantments.LOOTING);
      if (type.equals(ResourceLocation.withDefaultNamespace("skeleton")) || type.equals(ResourceLocation.withDefaultNamespace("wither_skeleton"))) {
         if (skullAxeRoll(victim.getRandom().nextInt(26), looting, 3, 1)) {
            addDrop(
               event, new ItemStack(type.equals(ResourceLocation.withDefaultNamespace("wither_skeleton")) ? Items.WITHER_SKELETON_SKULL : Items.SKELETON_SKULL)
            );
         }
      } else if (type.equals(ResourceLocation.withDefaultNamespace("zombie"))) {
         if (skullAxeRoll(victim.getRandom().nextInt(26), looting, 2, 2)) {
            addDrop(event, new ItemStack(Items.ZOMBIE_HEAD));
         }
      } else if (type.equals(ResourceLocation.withDefaultNamespace("creeper"))) {
         if (skullAxeRoll(victim.getRandom().nextInt(26), looting, 2, 2)) {
            addDrop(event, new ItemStack(Items.CREEPER_HEAD));
         }
      } else if (victim instanceof Player target && skullAxeRoll(victim.getRandom().nextInt(11), looting, 1, 1)) {
         ItemStack head = new ItemStack(Items.PLAYER_HEAD);
         head.set(DataComponents.PROFILE, new ResolvableProfile(target.getGameProfile()));
         addDrop(event, head);
      }
   }

   private static void greedyDrops(LivingDropsEvent event, ServerPlayer player) {
      if (FmConfig.greedyEnchantmentEnabled()) {
         ItemStack weapon = player.getMainHandItem();
         if (FmEnchantments.level(player.level().registryAccess(), weapon, FmEnchantments.GREEDY) > 0) {
            if (FmEnchantments.level(player.level().registryAccess(), weapon, Enchantments.LOOTING) <= 0) {
               boolean villager = event.getEntity() instanceof Villager;
               boolean hostile = event.getEntity() instanceof Enemy;
               if (villager || hostile) {
                  ItemStack drop = greedyDrop(villager, player.getRandom().nextInt(35));
                  if (!drop.isEmpty()) {
                     addDrop(event, drop);
                  }
               }
            }
         }
      }
   }

   private static void onExperienceDrop(LivingExperienceDropEvent event) {
      if (FmEnchantments.enabled() && event.getAttackingPlayer() instanceof ServerPlayer player) {
         ItemStack var4 = player.getMainHandItem();
         int level = FmEnchantments.level(player.level().registryAccess(), var4, FmEnchantments.EDUCATIONAL);
         if (level > 0) {
            if (FmEnchantments.level(player.level().registryAccess(), var4, Enchantments.LOOTING) <= 0
               && event.getEntity() instanceof Mob mob) {
               event.setDroppedExperience(educationalExperience(event.getDroppedExperience(), mob.xpReward, level));
            }
         }
      }
   }

   private static void onIncomingDamage(LivingIncomingDamageEvent event) {
      if (event.getEntity() instanceof Player wearer && !wearer.level().isClientSide()) {
         FmToolEvents.collarDamage(wearer, event.getAmount(), event.getSource().getEntity());
         ItemStack held = wearer.getMainHandItem();
         HostWandInspectionServices wandHost = HostAdapterRegistry.requireWandInspection();
         if (wandHost.wandRodKind(held) != WandRodKind.NONE) {
            boolean fireOrWither = event.getSource().is(DamageTypeTags.IS_FIRE) || event.getSource().is(DamageTypes.WITHER);
            if (FmToolEvents.cancelsInfernalDamage(held, fireOrWither)) {
               event.setCanceled(true);
               return;
            }

            boolean taintDamage = HostAdapterRegistry.requireEnchantmentEffects().isTaintDamage(event.getSource());
            if (FmToolEvents.restoresTaintedVis(held, taintDamage)) {
               for (ContentId aspect : FmToolEvents.taintedVisRolls(wearer.getRandom())) {
                  HostAdapterRegistry.requireWandVis().addVis(held, aspect, 1, true);
               }
            }
         }
      }
   }

   private static void addDrop(LivingDropsEvent event, ItemStack stack) {
      LivingEntity entity = event.getEntity();
      ItemEntity drop = new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), stack);
      drop.setPickUpDelay(10);
      event.getDrops().add(drop);
   }
}
