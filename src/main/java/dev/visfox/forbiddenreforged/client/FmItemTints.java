package dev.visfox.forbiddenreforged.client;

import dev.visfox.forbiddenreforged.FmComponents;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/**
 * Material tints for items whose base texture is referenced from the host (Thaumaturge) instead of shipped:
 * rods, staff rods, caps and the mob crystal tint the host's neutral texture (tint index 0); overlay layers
 * (tint index 1) are untinted. Items that are absent (Botania, Neo Vitae, Ars Magica not loaded) are skipped.
 */
@EventBusSubscriber(modid = "forbiddenmagic", value = {Dist.CLIENT})
public final class FmItemTints {
   private static final Map<String, Integer> TINTS = Map.ofEntries(
      Map.entry("livingwood_rod", 0xA8754A), Map.entry("livingwood_inert_rod", 0x77706A),
      Map.entry("dreamwood_rod", 0xEEE6FA), Map.entry("dreamwood_inert_rod", 0x7F8F96),
      Map.entry("dreamwood_staff_rod", 0xEEE6FA),
      Map.entry("witchwood_rod", 0xB9A6E6), Map.entry("witchwood_staff_rod", 0xB9A6E6),
      Map.entry("blood_rod", 0x6A2A30), Map.entry("blood_inert_rod", 0x6F6C70), Map.entry("blood_staff_rod", 0x6A2A30),
      Map.entry("infernal_rod", 0xE0552A), Map.entry("profane_rod", 0xA86A48), Map.entry("tainted_rod", 0x8348D8),
      Map.entry("alchemical_cap", 0xFF5A66), Map.entry("vinteum_cap", 0x6FA0FF), Map.entry("elementium_cap", 0xFF88D2),
      Map.entry("elementium_inert_cap", 0xA08C9E), Map.entry("terrasteel_cap", 0x6FD65A),
      Map.entry("blink_focus", 0x909090)
   );
   private static final int MOB_EMPTY = 0xB03040;
   private static final int MOB_FILLED = 0xFF9A30;

   private FmItemTints() {
   }

   @SubscribeEvent
   public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
      List<ItemLike> items = new ArrayList<>();
      for (String name : TINTS.keySet()) {
         BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("forbiddenmagic", name)).ifPresent(items::add);
      }
      event.register((stack, tintIndex) -> {
         if (tintIndex != 0) return -1;
         Integer c = TINTS.get(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath());
         return c == null ? -1 : c | 0xFF000000;
      }, items.toArray(new ItemLike[0]));
      BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("forbiddenmagic", "mob_crystal")).ifPresent(item ->
         event.register((stack, tintIndex) -> tintIndex != 0 ? -1
            : (stack.has(FmComponents.MOB_ID.get()) ? MOB_FILLED : MOB_EMPTY) | 0xFF000000, item));
   }
}
