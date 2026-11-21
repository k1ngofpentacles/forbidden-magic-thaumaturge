package dev.visfox.forbiddenreforged.integration.runtime;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public interface HostBlockEntityServices {
   BlockEntity createWrathCageBlockEntity(BlockPos var1, BlockState var2);

   @Nullable
   String wrathCageMobId(BlockEntity var1);

   void setWrathCageMobId(BlockEntity var1, @Nullable String var2);

   void cycleWrathCageMode(BlockEntity var1);

   void tickWrathCage(Level var1, BlockPos var2, BlockState var3, BlockEntity var4);

   void beforeRemoveWrathCage(BlockState var1, Level var2, BlockPos var3, BlockState var4);
}
