package dev.visfox.forbiddenreforged;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import dev.visfox.forbiddenreforged.core.wand.WandRodKind;
import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import dev.visfox.forbiddenreforged.integration.runtime.HostWandInspectionServices;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.BreakSpeed;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

public final class FmToolEvents {
   private static final ContentId[] TAINTED_PRIMALS = new ContentId[]{
      ContentId.parse("forbiddenmagic:concept/entropy"),
      ContentId.parse("forbiddenmagic:concept/order"),
      ContentId.parse("forbiddenmagic:concept/fire"),
      ContentId.parse("forbiddenmagic:concept/water"),
      ContentId.parse("forbiddenmagic:concept/earth"),
      ContentId.parse("forbiddenmagic:concept/air")
   };

   private FmToolEvents() {
   }

   public static void register() {
      NeoForge.EVENT_BUS.addListener(FmToolEvents::onBreakSpeed);
      NeoForge.EVENT_BUS.addListener(FmToolEvents::onBlockDrops);
      NeoForge.EVENT_BUS.addListener(FmToolEvents::onFoodFinished);
      NeoForge.EVENT_BUS.addListener(FmToolEvents::onTooltip);
   }

   public static float taintPickaxeSpeed(float hardness) {
      if (hardness == 0.0F) {
         return 0.0F;
      } else if (hardness < 5.0F) {
         return 0.1F;
      } else {
         return hardness < 20.0F ? hardness / 2.0F : 5.0F + hardness;
      }
   }

   public static boolean taintShardRoll(int roll, int fortune, boolean silkTouch) {
      int chance = 1 + 2 * fortune + (silkTouch ? 6 : 0);
      return roll <= chance;
   }

   public static void collarDamage(Player wearer, float amount, Entity attacker) {
      if (FmItems.SUB_COLLAR != null) {
         ItemStack collar = HostAdapterRegistry.requireAccessories().accessory(wearer, 0);
         if (collar.is((Item)FmItems.SUB_COLLAR.get())) {
            int doses = 3 * (int)amount;
            RandomSource random = wearer.getRandom();
            if (attacker instanceof Player dominator) {
               int chance = 1;
               if (dominator.getMainHandItem().is((Item)FmItems.RIDING_CROP.get())) {
                  doses += 3;
                  chance += 3;
               }

               if (wearer.level().dimension() == Level.NETHER && random.nextInt(30) < chance) {
                  ItemEntity drop = new ItemEntity(
                     wearer.level(), wearer.getX(), wearer.getY(), wearer.getZ(), new ItemStack((ItemLike)FmItems.DEADLY_SHARDS.get("lust").get())
                  );
                  drop.setPickUpDelay(10);
                  drop.setDeltaMovement(
                     drop.getDeltaMovement()
                        .add(
                           (double)random.nextFloat() * 0.05,
                           (double)(random.nextFloat() - random.nextFloat()) * 0.1,
                           (double)(random.nextFloat() - random.nextFloat()) * 0.1
                        )
                  );
                  wearer.level().addFreshEntity(drop);
               }
            }

            for (int dose = 0; dose < doses; dose++) {
               HostAdapterRegistry.requireWandVis().addItemRealVis(collar, TAINTED_PRIMALS[random.nextInt(TAINTED_PRIMALS.length)], 1, true);
            }
         }
      }
   }

   public static String wandTooltipKind(ItemStack stack) {
      return wandTooltipKind(HostAdapterRegistry.requireWandInspection().wandRodKind(stack));
   }

   public static String wandTooltipKind(WandRodKind rodKind) {
      return switch (rodKind) {
         case NEUTRONIUM -> "creativeonly";
         case PROFANE -> "profane_contract";
         default -> "";
      };
   }

   private static void onBreakSpeed(BreakSpeed event) {
      Player player = event.getEntity();
      if (player.getMainHandItem().is((Item)FmItems.TAINT_PICKAXE.get())) {
         BlockPos pos = event.getPosition().orElse(BlockPos.ZERO);
         float hardness = event.getState().getDestroySpeed(player.level(), pos);
         event.setNewSpeed(taintPickaxeSpeed(hardness));
      }
   }

   private static void onBlockDrops(BlockDropsEvent event) {
      Entity breaker = event.getBreaker();
      if (breaker instanceof ServerPlayer player && !(breaker instanceof FakePlayer)) {
         ItemStack tool = event.getTool();
         BlockState state = event.getState();
         if (tool.is((Item)FmItems.TAINT_SHOVEL.get()) && event.getDrops().isEmpty() && isTaintMaterial(state) && !state.is((Block)FmBlocks.TAINT_LEAVES.get())
            )
          {
            int fortune = enchantmentLevel(player, tool, Enchantments.FORTUNE);
            boolean silkTouch = enchantmentLevel(player, tool, Enchantments.SILK_TOUCH) > 0;
            if (!taintShardRoll(event.getLevel().getRandom().nextInt(31), fortune, silkTouch)) {
               return;
            }

            BlockPos pos = event.getPos();
            ItemEntity drop = new ItemEntity(
               player.level(),
               (double)pos.getX() + 0.5,
               (double)pos.getY() + 0.5,
               (double)pos.getZ() + 0.5,
               new ItemStack((ItemLike)FmItems.DEADLY_SHARDS.get("taint").get())
            );
            drop.setPickUpDelay(10);
            event.getDrops().add(drop);
            return;
         }

         return;
      }
   }

   public static boolean hasNutritionRingInRingSlot(Player player) {
      return hasNutritionRingInRingSlots(
         HostAdapterRegistry.requireAccessories().accessory(player, 1), HostAdapterRegistry.requireAccessories().accessory(player, 2)
      );
   }

   public static boolean hasNutritionRingInRingSlots(ItemStack firstRingSlot, ItemStack secondRingSlot) {
      return firstRingSlot.is((Item)FmItems.RING_NUTRITION.get()) || secondRingSlot.is((Item)FmItems.RING_NUTRITION.get());
   }

   public static boolean cancelsInfernalDamage(ItemStack held, boolean fireOrWither) {
      HostWandInspectionServices host = HostAdapterRegistry.requireWandInspection();
      return fireOrWither && held != null && !held.isEmpty() && host.wandRodKind(held) == WandRodKind.INFERNAL;
   }

   public static boolean restoresTaintedVis(ItemStack held, boolean taintDamage) {
      HostWandInspectionServices host = HostAdapterRegistry.requireWandInspection();
      return taintDamage && held != null && !held.isEmpty() && host.wandRodKind(held) == WandRodKind.TAINTED;
   }

   public static List<ContentId> taintedVisRolls(RandomSource random) {
      return List.of(
         TAINTED_PRIMALS[random.nextInt(TAINTED_PRIMALS.length)],
         TAINTED_PRIMALS[random.nextInt(TAINTED_PRIMALS.length)],
         TAINTED_PRIMALS[random.nextInt(TAINTED_PRIMALS.length)]
      );
   }

   private static void onTooltip(ItemTooltipEvent event) {
      ItemStack stack = event.getItemStack();
      String var2 = wandTooltipKind(stack);
      switch (var2) {
         case "creativeonly":
            event.getToolTip().add(Component.translatable("tooltip.creativeonly"));
            break;
         case "profane_contract":
            event.getToolTip()
               .add(Component.translatable("tooltip.profane_contract", new Object[]{stack.getOrDefault(FmComponents.PROFANE_CONTRACT.get(), 0)}));
      }
   }

   private static void onFoodFinished(Finish event) {
      if (event.getEntity() instanceof Player player
         && !player.level().isClientSide()
         && event.getItem().get(DataComponents.FOOD) != null
         && hasNutritionRingInRingSlot(player)) {
         player.getFoodData().eat(2, 2.0F);
         return;
      }
   }

   private static boolean isTaintMaterial(BlockState state) {
      return HostAdapterRegistry.requireTaintBlocks().isTaintMaterial(state)
         || state.is((Block)FmBlocks.TAINT_LOG.get())
         || state.is((Block)FmBlocks.TAINT_PLANKS.get())
         || state.is((Block)FmBlocks.TAINT_STONE_SMOOTH.get())
         || state.is((Block)FmBlocks.TAINT_STONE_BRICK.get());
   }

   private static int enchantmentLevel(ServerPlayer player, ItemStack stack, ResourceKey<Enchantment> key) {
      return stack.getEnchantmentLevel(player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key));
   }
}
