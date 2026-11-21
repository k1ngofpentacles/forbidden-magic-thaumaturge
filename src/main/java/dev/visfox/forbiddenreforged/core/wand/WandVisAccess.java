package dev.visfox.forbiddenreforged.core.wand;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.List;
import net.minecraft.world.item.ItemStack;

public interface WandVisAccess {
   List<ContentId> primalAspects();

   int maximumVis(ItemStack var1);

   int vis(ItemStack var1, ContentId var2);

   void addVis(ItemStack var1, ContentId var2, int var3, boolean var4);

   void addRealVis(ItemStack var1, ContentId var2, int var3, boolean var4);

   void fill(ItemStack var1);
}
