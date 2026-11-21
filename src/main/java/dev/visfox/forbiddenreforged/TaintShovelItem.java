package dev.visfox.forbiddenreforged;

import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import dev.visfox.forbiddenreforged.integration.runtime.HostTaintBlockServices;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class TaintShovelItem extends Item {
   public TaintShovelItem(Properties properties) {
      super(properties);
   }

   public float getDestroySpeed(ItemStack stack, BlockState state) {
      HostTaintBlockServices host = HostAdapterRegistry.requireTaintBlocks();
      return !host.isTaintMaterial(state) && !state.is((Block)FmBlocks.TAINT_LEAVES.get())
         ? super.getDestroySpeed(stack, state)
         : host.taintShovelMiningSpeed();
   }

   public InteractionResult useOn(UseOnContext context) {
      Level level = context.getLevel();
      BlockPos center = context.getClickedPos();
      ItemStack stack = context.getItemInHand();
      Player player = context.getPlayer();
      HostTaintBlockServices host = HostAdapterRegistry.requireTaintBlocks();
      int purified = 0;

      for (int x = center.getX() - 5; x <= center.getX() + 5; x++) {
         for (int y = center.getY() - 4; y <= center.getY() + 4; y++) {
            for (int z = center.getZ() - 5; z <= center.getZ() + 5; z++) {
               BlockPos target = new BlockPos(x, y, z);
               if (level.hasChunkAt(target)) {
                  BlockState state = level.getBlockState(target);
                  if (host.isTaintShovelPurificationTarget(state)) {
                     purified++;
                     if (!level.isClientSide()) {
                        level.removeBlock(target, false);
                     }
                  }
               }
            }
         }
      }

      if (purified == 0) {
         return InteractionResult.PASS;
      } else {
         if (!level.isClientSide() && player != null) {
            stack.hurtAndBreak(Math.min(purified, 15), player, context.getHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            host.playTaintShovelSound(level, center);
         }

         return InteractionResult.SUCCESS;
      }
   }
}
