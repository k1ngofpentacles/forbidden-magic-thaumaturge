package dev.visfox.forbiddenreforged.integration.runtime;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface HostMorphToolServices {
   void playMorphCycleSound(Level var1, BlockPos var2, RandomSource var3);

   boolean isAreaHarvesting();

   void breakArea(ItemStack var1, ServerLevel var2, ServerPlayer var3, BlockPos var4, Predicate<BlockState> var5);
}
