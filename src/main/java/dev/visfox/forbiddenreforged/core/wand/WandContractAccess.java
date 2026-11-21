package dev.visfox.forbiddenreforged.core.wand;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface WandContractAccess {
   @Nullable
   Integer remaining(ItemStack var1);

   void setRemaining(ItemStack var1, int var2);

   void clear(ItemStack var1);
}
