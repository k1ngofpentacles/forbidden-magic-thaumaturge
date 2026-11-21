package dev.visfox.forbiddenreforged.integration.runtime;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import dev.visfox.forbiddenreforged.core.wand.WandVisAccess;
import net.minecraft.world.item.ItemStack;

public interface HostWandVisServices extends WandVisAccess {
   default void addWandVis(ItemStack wand, ContentId aspect, int amount, boolean apply) {
      this.addVis(wand, aspect, amount, apply);
   }

   void addItemRealVis(ItemStack var1, ContentId var2, int var3, boolean var4);
}
