package dev.visfox.forbiddenreforged.integration.runtime;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface HostAccessoryServices {
   ItemStack accessory(Player var1, int var2);

   void setAccessory(Player var1, int var2, ItemStack var3);
}
