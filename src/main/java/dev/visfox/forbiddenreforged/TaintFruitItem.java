package dev.visfox.forbiddenreforged;

import dev.visfox.forbiddenreforged.core.warp.WarpKind;
import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public final class TaintFruitItem extends Item {
   private static final FoodProperties FOOD = new Builder().nutrition(4).saturationModifier(0.8F).build();

   public TaintFruitItem(Properties properties) {
      super(properties.food(FOOD));
   }

   public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
      if (!level.isClientSide() && entity instanceof ServerPlayer player) {
         HostAdapterRegistry.requireWarp().changeWarp(player, 1, WarpKind.STICKY);
         player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 600, 0, false, false));
         if (level.getRandom().nextFloat() < 0.4F) {
            player.sendSystemMessage(Component.translatable("warp.text.15").withStyle(ChatFormatting.DARK_PURPLE));
         }
      }

      return super.finishUsingItem(stack, level, entity);
   }
}
