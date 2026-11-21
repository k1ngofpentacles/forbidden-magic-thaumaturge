package dev.visfox.forbiddenreforged;

import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import dev.visfox.forbiddenreforged.integration.runtime.HostBlockEntityServices;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;

public final class WrathCageBlock extends Block implements EntityBlock {
   public WrathCageBlock(Properties properties) {
      super(properties);
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return HostAdapterRegistry.requireBlockEntities().createWrathCageBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return type != FmBlockEntities.WRATH_CAGE.get()
         ? null
         : (tickLevel, pos, tickState, entity) -> HostAdapterRegistry.requireBlockEntities().tickWrathCage(tickLevel, pos, tickState, entity);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      BlockEntity cage = level.getBlockEntity(pos);
      return cage != null && attune(cage, player.getMainHandItem()) ? InteractionResult.sidedSuccess(level.isClientSide()) : InteractionResult.PASS;
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      BlockEntity cage = level.getBlockEntity(pos);
      if (cage == null) {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      } else if (attune(cage, stack)) {
         return ItemInteractionResult.sidedSuccess(level.isClientSide());
      } else if (stack.is((Item)FmItems.DIABOLIST_FORK.get()) && FmConfig.wrathCost() > 0) {
         if (!level.isClientSide()) {
            HostAdapterRegistry.requireBlockEntities().cycleWrathCageMode(cage);
         }

         player.swing(hand);
         return ItemInteractionResult.sidedSuccess(level.isClientSide());
      } else {
         return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      HostAdapterRegistry.requireBlockEntities().beforeRemoveWrathCage(state, level, pos, newState);
      super.onRemove(state, level, pos, newState, isMoving);
   }

   public static boolean attune(BlockEntity cage, ItemStack held) {
      String incoming = MobCrystalItem.mob(held);
      if (incoming != null && FmSpawnerMobs.ids().contains(incoming)) {
         HostBlockEntityServices host = HostAdapterRegistry.requireBlockEntities();
         String previous = host.wrathCageMobId(cage);
         host.setWrathCageMobId(cage, incoming);
         if (previous == null) {
            held.remove(FmComponents.MOB_ID.get());
         } else {
            MobCrystalItem.setMob(held, previous);
         }

         return true;
      } else {
         return false;
      }
   }

   public static ItemStack crystalForBreak(BlockEntity cage) {
      ItemStack stack = new ItemStack((ItemLike)FmItems.MOB_CRYSTAL.get());
      String mobId = HostAdapterRegistry.requireBlockEntities().wrathCageMobId(cage);
      if (mobId != null) {
         MobCrystalItem.setMob(stack, mobId);
      }

      return stack;
   }
}
