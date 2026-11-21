package dev.visfox.forbiddenreforged.integration.runtime;

import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public interface HostEnchantmentEffectServices {
   ItemStack specialMiningDrop(BlockState var1, ItemStack var2, float var3, RandomSource var4);

   boolean isTaintDamage(DamageSource var1);
}
