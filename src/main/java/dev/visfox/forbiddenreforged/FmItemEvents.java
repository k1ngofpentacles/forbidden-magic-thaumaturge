package dev.visfox.forbiddenreforged;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;

public final class FmItemEvents {
   private FmItemEvents() {
   }

   public static void onFuel(FurnaceFuelBurnTimeEvent event) {
      if (event.getItemStack().is((Item)FmItems.TAINT_COAL.get())) {
         event.setBurnTime(ThreadLocalRandom.current().nextInt(1, 2401));
      }
   }
}
