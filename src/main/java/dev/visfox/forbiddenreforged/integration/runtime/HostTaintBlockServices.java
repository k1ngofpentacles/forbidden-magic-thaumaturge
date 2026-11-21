package dev.visfox.forbiddenreforged.integration.runtime;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface HostTaintBlockServices {
   boolean isTaintMaterial(BlockState var1);

   boolean isTaintShovelPurificationTarget(BlockState var1);

   float taintShovelMiningSpeed();

   void playTaintShovelSound(Level var1, BlockPos var2);
}
