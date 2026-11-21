package dev.visfox.forbiddenreforged;

import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class RidingCropItem extends Item {
   public RidingCropItem(Properties properties) {
      super(properties);
   }

   public static boolean dropsLustShard(int roll) {
      return roll == 1;
   }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (!(target instanceof AbstractHorse) && !(target instanceof Pig)) {
         if (target instanceof Player || HostAdapterRegistry.requireEntityClassification().isHostGolem(target)) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1));
            target.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 200, 1));
            target.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 1));
         }
      } else {
         target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 5));
      }

      maybeDropLustShard(target, attacker);
      return super.hurtEnemy(stack, target, attacker);
   }

   public float getDestroySpeed(ItemStack stack, BlockState state) {
      return 1.0F;
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      if (player.getVehicle() instanceof LivingEntity livingMount) {
         if (!level.isClientSide()) {
            player.getItemInHand(hand).hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            livingMount.hurt(player.damageSources().generic(), 1.0F);
            livingMount.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 5));
         }

         player.swing(hand);
         return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
      } else {
         return super.use(level, player, hand);
      }
   }

   private static void maybeDropLustShard(LivingEntity victim, LivingEntity attacker) {
      if (!attacker.level().isClientSide()
         && !FmConfig.lustDisabled()
         && attacker.level().dimension() == Level.NETHER
         && dropsLustShard(attacker.getRandom().nextInt(15))) {
         RandomSource random = attacker.getRandom();
         ItemEntity drop = new ItemEntity(
            victim.level(), victim.getX(), victim.getY(), victim.getZ(), new ItemStack((ItemLike)FmItems.DEADLY_SHARDS.get("lust").get())
         );
         drop.setPickUpDelay(10);
         double y = (double)random.nextFloat() * 0.05;
         double x = (double)(random.nextFloat() - random.nextFloat()) * 0.1;
         double z = (double)(random.nextFloat() - random.nextFloat()) * 0.1;
         drop.setDeltaMovement(drop.getDeltaMovement().add(x, y, z));
         victim.level().addFreshEntity(drop);
      }
   }
}
