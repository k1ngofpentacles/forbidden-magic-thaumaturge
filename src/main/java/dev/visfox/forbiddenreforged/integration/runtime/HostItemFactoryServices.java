package dev.visfox.forbiddenreforged.integration.runtime;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

public interface HostItemFactoryServices {
   Item createMorphTool(Properties var1);

   Item createRingNutrition(Properties var1);

   Item createCrystalwell(Properties var1);

   Item createPrimewell(Properties var1);

   Item createBlinkFocus(Properties var1);

   Item primordialPearlItem();

   Item createSubCollar(Properties var1);

   /** Thaumaturge patch: wand rod and cap items, which the host may need to bind to its own wand part registries. */
   default Item createWandPart(String name, Properties properties) {
      return new Item(properties);
   }
}
