package dev.visfox.forbiddenreforged;

import dev.visfox.forbiddenreforged.core.wand.WandContractAccess;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class FmWandContractAccess implements WandContractAccess {
   public static final FmWandContractAccess INSTANCE = new FmWandContractAccess();

   private FmWandContractAccess() {
   }

   @Nullable
   @Override
   public Integer remaining(ItemStack wand) {
      return (Integer)wand.get(FmComponents.PROFANE_CONTRACT.get());
   }

   @Override
   public void setRemaining(ItemStack wand, int amount) {
      wand.set(FmComponents.PROFANE_CONTRACT.get(), amount);
   }

   @Override
   public void clear(ItemStack wand) {
      wand.remove(FmComponents.PROFANE_CONTRACT.get());
   }
}
