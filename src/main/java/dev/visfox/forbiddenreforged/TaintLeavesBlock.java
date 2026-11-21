package dev.visfox.forbiddenreforged;

import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public final class TaintLeavesBlock extends LeavesBlock {
   public TaintLeavesBlock(Properties properties) {
      super(properties);
   }

   protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      level.setBlock(pos, updateTaintDistance(state, level, pos), 3);
   }

   private static BlockState updateTaintDistance(BlockState state, LevelAccessor level, BlockPos pos) {
      int i = 7;
      MutableBlockPos mutable = new MutableBlockPos();

      for (Direction direction : Direction.values()) {
         mutable.setWithOffset(pos, direction);
         BlockState neighbor = level.getBlockState(mutable);
         OptionalInt distance = neighbor.is((Block)FmBlocks.TAINT_LOG.get()) ? OptionalInt.of(0) : LeavesBlock.getOptionalDistanceAt(neighbor);
         i = Math.min(i, distance.orElse(7) + 1);
         if (i == 1) {
            break;
         }
      }

      return (BlockState)state.setValue(DISTANCE, i);
   }
}
