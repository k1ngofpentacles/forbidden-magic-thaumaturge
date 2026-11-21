package dev.visfox.forbiddenreforged;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ArcaneCakeBlock extends Block {
   public static final int SLICES = 12;
   public static final IntegerProperty SLICE = IntegerProperty.create("slice", 0, 11);

   public ArcaneCakeBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(SLICE, 0));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{SLICE});
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
   }

   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      int slice = (Integer)state.getValue(SLICE);
      double minX = Math.min(14.0, (double)(1 + slice) / 12.0 * 16.0);
      return box(minX, 0.0, 1.0, 15.0, 8.0, 15.0);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      eat(level, pos, state, player);
      return InteractionResult.SUCCESS;
   }

   protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
      eat(level, pos, state, player);
   }

   public static void eat(Level level, BlockPos pos, BlockState state, Player player) {
      if (player.canEat(false)) {
         if (!level.isClientSide()) {
            player.getFoodData().eat(2, 1.0F);
            level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.5F, 0.8F);
            int slice = (Integer)state.getValue(SLICE) + 1;
            if (slice >= 12) {
               level.removeBlock(pos, false);
            } else {
               level.setBlock(pos, (BlockState)state.setValue(SLICE, slice), 3);
            }
         }
      }
   }

   protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      int slice = (Integer)state.getValue(SLICE);
      if (slice > 0) {
         level.setBlock(pos, (BlockState)state.setValue(SLICE, slice - 1), 3);
      }
   }
}
