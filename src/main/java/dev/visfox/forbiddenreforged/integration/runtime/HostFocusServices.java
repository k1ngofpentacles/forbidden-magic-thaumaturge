package dev.visfox.forbiddenreforged.integration.runtime;

import dev.visfox.forbiddenreforged.core.wand.BlinkFocusRules;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface HostFocusServices {
   boolean hasFocusUpgrade(ItemStack var1, BlinkFocusRules.Upgrade var2);

   boolean consumeFocusVis(ItemStack var1, Player var2, List<BlinkFocusRules.VisCost> var3, boolean var4);
}
