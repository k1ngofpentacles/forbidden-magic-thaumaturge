package dev.visfox.forbiddenreforged;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;

public class MobCrystalItem extends Item {
   public MobCrystalItem(Properties properties) {
      super(properties);
   }

   @Nullable
   public static String mob(ItemStack stack) {
      return (String)stack.get(FmComponents.MOB_ID.get());
   }

   public static void setMob(ItemStack stack, String id) {
      stack.set(FmComponents.MOB_ID.get(), id);
   }

   public Component getName(ItemStack stack) {
      String id = mob(stack);
      return id == null
         ? Component.translatable("item.forbiddenmagic.mob_crystal.empty")
         : Component.translatable(
            "item.forbiddenmagic.mob_crystal.filled", new Object[]{Component.translatable(entityTranslationKey(ResourceLocation.parse(id)))}
         );
   }

   private static String entityTranslationKey(ResourceLocation id) {
      return "entity." + id.getNamespace() + "." + id.getPath().replace('/', '.');
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      ContentId aspect = FmSpawnerMobs.aspectId(mob(stack));
      if (aspect != null) {
         tooltip.add(HostAdapterRegistry.requireAspects().aspectDescription(aspect));
      }
   }
}
