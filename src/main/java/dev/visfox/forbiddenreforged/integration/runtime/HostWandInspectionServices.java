package dev.visfox.forbiddenreforged.integration.runtime;

import dev.visfox.forbiddenreforged.core.wand.WandRodKind;
import net.minecraft.world.item.ItemStack;

public interface HostWandInspectionServices {
   WandRodKind wandRodKind(ItemStack var1);

   ItemStack wandFocusItem(ItemStack var1);

   int wandFocusTreasure(ItemStack var1);

   int wandFocusPotency(ItemStack var1);

   int wandFocusEnlarge(ItemStack var1);
}
