package dev.visfox.forbiddenreforged.integration.runtime;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public interface HostTaintOriginServices {
   void registerOrigin(Block var1);

   void unregisterOrigin(Block var1);

   boolean isOrigin(BlockState var1);

   boolean spreadFromOrigin(ServerLevel var1, BlockPos var2, BlockPos var3);
}
