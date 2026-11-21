package dev.visfox.forbiddenreforged;

import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

public final class FmDrops {
   private FmDrops() {
   }

   public static void register() {
      NeoForge.EVENT_BUS.addListener(FmDrops::onLivingDrops);
      NeoForge.EVENT_BUS.addListener(FmDrops::onTaintedBloodShardDrop);
      NeoForge.EVENT_BUS.addListener(FmDrops::onFoodFinished);
      NeoForge.EVENT_BUS.addListener(FmDrops::onQuartzOreDrops);
      NeoForge.EVENT_BUS.addListener(FmDrops::onEntityJoinLevel);
   }

   public static boolean rollWrath(int bonus, int roll) {
      return roll <= bonus;
   }

   public static int prideCount(int looting, int roll) {
      return 2 + roll;
   }

   public static boolean rollSloth(int roll) {
      return roll < 4;
   }

   public static int slothCount(int roll) {
      return 1 + roll;
   }

   public static boolean rollGreed(int greed, int roll) {
      return greed > 0 && roll <= greed;
   }

   public static boolean rollGluttony(int roll) {
      return roll < 2;
   }

   public static boolean rollQuartzGreed(int fortune, int roll) {
      return fortune > 0 && roll <= fortune;
   }

   public static boolean rollEnvy(int roll) {
      return roll == 1;
   }

   public static int heldWrathDamage(ItemStack held) {
      if (!held.isEmpty() && held.is(ItemTags.SWORDS)) {
         double modifier = ((ItemAttributeModifiers)held.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY))
            .modifiers()
            .stream()
            .filter(entry -> entry.attribute().is(Attributes.ATTACK_DAMAGE))
            .filter(entry -> entry.slot().test(EquipmentSlot.MAINHAND))
            .mapToDouble(entry -> entry.modifier().amount())
            .sum();
         return (int)(1.0 + modifier);
      } else {
         return 0;
      }
   }

   public static boolean wrathEligible(LivingEntity entity) {
      return entity instanceof Enemy;
   }

   public static ItemStack wrathShardStack() {
      return new ItemStack((ItemLike)FmItems.DEADLY_SHARDS.get("wrath").get());
   }

   public static void onLivingDrops(LivingDropsEvent event) {
      LivingEntity entity = event.getEntity();
      if (entity.level().dimension() == Level.NETHER) {
         DamageSource source = event.getSource();
         Entity attacker = source.getEntity();
         boolean playerKill = event.isRecentlyHit() && attacker instanceof ServerPlayer && !(attacker instanceof FakePlayer);
         if (!playerKill) {
            if (rollSloth(entity.getRandom().nextInt(30))) {
               addDrop(event, (Item)FmItems.DEADLY_SHARDS.get("sloth").get(), slothCount(entity.getRandom().nextInt(3)));
            }
         } else {
            ServerPlayer player = (ServerPlayer)attacker;
            if (wrathEligible(entity)) {
               ItemStack held = player.getMainHandItem();
               int wrath = wrathBonus(player, entity);
               if (rollWrath(wrath, entity.getRandom().nextInt(61))) {
                  addDrop(event, (Item)FmItems.DEADLY_SHARDS.get("wrath").get(), 1);
               }

               if (isBoss(entity)) {
                  int looting = enchant(player, held, Enchantments.LOOTING);
                  addDrop(event, (Item)FmItems.DEADLY_SHARDS.get("pride").get(), prideCount(looting, entity.getRandom().nextInt(1 + looting)));
               }

               int greed = enchant(player, held, Enchantments.LOOTING) + HostAdapterRegistry.requireWandInspection().wandFocusTreasure(held);
               if (rollGreed(greed, entity.getRandom().nextInt(20))) {
                  addDrop(event, (Item)FmItems.DEADLY_SHARDS.get("greed").get(), 1);
               }
            }

            if (entity instanceof ZombifiedPiglin pig && pig.getMainHandItem().is((Item)FmItems.DEADLY_SHARDS.get("envy").get())) {
               addDrop(event, (Item)FmItems.DEADLY_SHARDS.get("envy").get(), 1);
            }
         }
      }
   }

   private static void onTaintedBloodShardDrop(LivingDropsEvent event) {
      LivingEntity entity = event.getEntity();
      if (HostAdapterRegistry.requireEntityClassification().isTaintedMob(entity) && event.getSource().is(DamageTypes.PLAYER_ATTACK)) {
         MobEffectInstance weakness = entity.getEffect(MobEffects.WEAKNESS);
         int weaknessAmplifier = weakness == null ? -1 : weakness.getAmplifier();
         if (taintedBloodShardRoll(true, true, weaknessAmplifier, entity.getRandom().nextDouble())) {
            addDrop(event, (Item)FmItems.TAINTED_BLOOD_SHARD.get(), 1);
         }
      }
   }

   public static boolean taintedBloodShardRoll(boolean taintedMob, boolean playerAttack, int weaknessAmplifier, double random) {
      return taintedMob && playerAttack && weaknessAmplifier >= 2 && random < 0.5;
   }

   private static void onFoodFinished(Finish event) {
      if (event.getEntity() instanceof Player player && !player.level().isClientSide() && player.level().dimension() == Level.NETHER) {
         ItemStack consumed = event.getItem();
         if (consumed.get(DataComponents.FOOD) != null && !consumed.is((Item)FmItems.GLUTTONY_SHARD.get()) && rollGluttony(player.getRandom().nextInt(10))) {
            RandomSource random = player.getRandom();
            ItemEntity drop = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), new ItemStack((ItemLike)FmItems.GLUTTONY_SHARD.get()));
            drop.setPickUpDelay(10);
            drop.setDeltaMovement(
               (double)((random.nextFloat() - random.nextFloat()) * 0.1F),
               (double)(random.nextFloat() * 0.05F),
               (double)((random.nextFloat() - random.nextFloat()) * 0.1F)
            );
            player.level().addFreshEntity(drop);
            return;
         }

         return;
      }
   }

   private static void onQuartzOreDrops(BlockDropsEvent event) {
      if (event.getLevel().dimension() == Level.NETHER && event.getState().is(Blocks.NETHER_QUARTZ_ORE) && event.getBreaker() instanceof Player player) {
         int fortune = enchant(player, event.getTool(), Enchantments.FORTUNE);
         if (rollQuartzGreed(fortune, event.getLevel().getRandom().nextInt(60))) {
            BlockPos pos = event.getPos();
            ItemEntity drop = new ItemEntity(
               event.getLevel(),
               (double)pos.getX() + 0.5,
               (double)pos.getY() + 0.5,
               (double)pos.getZ() + 0.5,
               new ItemStack((ItemLike)FmItems.DEADLY_SHARDS.get("greed").get())
            );
            drop.setPickUpDelay(10);
            event.getDrops().add(drop);
         }
      }
   }

   private static void onEntityJoinLevel(EntityJoinLevelEvent event) {
      if (!event.getLevel().isClientSide()
         && !event.loadedFromDisk()
         && event.getLevel().dimension() == Level.NETHER
         && event.getEntity() instanceof ZombifiedPiglin piglin
         && rollEnvy(piglin.getRandom().nextInt(175))) {
         piglin.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack((ItemLike)FmItems.DEADLY_SHARDS.get("envy").get()));
      }
   }

   private static boolean isBoss(LivingEntity entity) {
      return entity instanceof WitherBoss || entity instanceof EnderDragon || HostAdapterRegistry.requireEntityClassification().isHostBoss(entity);
   }

   private static int wrathBonus(ServerPlayer player, LivingEntity target) {
      ItemStack held = player.getMainHandItem();
      int wrath = 2;
      if (held.isEmpty()) {
         return wrath;
      } else {
         wrath += heldWrathDamage(held);
         wrath += enchant(player, held, Enchantments.SHARPNESS);
         wrath += enchant(player, held, Enchantments.POWER);
         if (!target.fireImmune()) {
            wrath += enchant(player, held, Enchantments.FIRE_ASPECT);
            wrath += enchant(player, held, Enchantments.FLAME);
         }

         if (isTagged(target.getType(), EntityTypeTags.SENSITIVE_TO_SMITE)) {
            wrath += enchant(player, held, Enchantments.SMITE);
         }

         if (isTagged(target.getType(), EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS)) {
            wrath += enchant(player, held, Enchantments.BANE_OF_ARTHROPODS);
         }

         return wrath + HostAdapterRegistry.requireWandInspection().wandFocusPotency(held);
      }
   }

   private static boolean isTagged(EntityType<?> type, TagKey<EntityType<?>> tag) {
      return BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type).is(tag);
   }

   private static int enchant(LivingEntity entity, ItemStack stack, ResourceKey<Enchantment> key) {
      return stack.getEnchantmentLevel(entity.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key));
   }

   private static void addDrop(LivingDropsEvent event, Item item, int count) {
      LivingEntity entity = event.getEntity();
      ItemEntity drop = new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), new ItemStack(item, count));
      drop.setPickUpDelay(10);
      event.getDrops().add(drop);
   }
}
