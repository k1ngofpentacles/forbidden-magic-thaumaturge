package dev.visfox.forbiddenreforged.core.wand;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface WandTriggerAccess {
   boolean isWand(ItemStack var1);

   boolean hasFocus(ItemStack var1);

   boolean researchComplete(Player var1, ContentId var2);

   boolean consumeVis(ItemStack var1, Player var2, ContentId var3, int var4);
}
