package dev.visfox.forbiddenreforged;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.state.BlockState;

public class SkullAxeItem extends Item {
   public SkullAxeItem(Properties properties) {
      super(properties);
   }

   public float getDestroySpeed(ItemStack stack, BlockState state) {
      return 1.0F;
   }
}
