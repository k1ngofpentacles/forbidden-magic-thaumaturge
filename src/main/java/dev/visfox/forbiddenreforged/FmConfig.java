package dev.visfox.forbiddenreforged;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public final class FmConfig {
   private static final Builder BUILDER = new Builder();
   // Every define must run before SPEC is built (static initialisers run top to bottom), so SPEC stays last.
   public static BooleanValue noLust = BUILDER.comment("Enable to remove Luxuria aspect and related items.").define("general.no_lust", false);
   public static BooleanValue tagResearch = BUILDER.comment("Show the [FM] prefix in Forbidden Magic research titles.").define("general.tag_research", true);
   public static IntValue gluttony = BUILDER.comment("0 = Enabled, 1 = Disabled, 2 = Hardcore").defineInRange("general.gluttony", 0, 0, 2);
   public static BooleanValue enchanting = BUILDER.comment("Enable Forbidden Magic enchantments.").define("general.enchanting", true);
   public static BooleanValue greedyEnch = BUILDER.comment("Enable the Capitalist (Greedy) enchantment, its recipe and effects.")
      .define("general.greedy_ench", true);
   public static BooleanValue wrathCage = BUILDER.comment("Enable the Wrath Cage.").define("general.wrath_cage", true);
   public static IntValue wrathCost = BUILDER.comment("Essentia cost per spawn round.").defineInRange("general.wrath_cost", 5, 0, 64);
   public static IntValue wrathEff = BUILDER.comment("Spawns granted per essentia cost.").defineInRange("general.wrath_eff", 4, 1, 64);
   public static BooleanValue wrathCrazy = BUILDER.comment("Let the cage imprint on any non-boss mob.").define("general.wrath_crazy", false);
   public static BooleanValue spork = BUILDER.comment("Rename the Diabolist Fork to 'Diabolist Spork' and use the spork texture.")
      .define("general.spork", false);
   public static BooleanValue silverfishEmeralds = BUILDER.comment("Allow silverfish to drop emerald nuggets.").define("general.silverfish_emeralds", true);
   public static BooleanValue emeraldTrans = BUILDER.comment("Enable Emerald Transmutation research and recipe.").define("general.emerald_transmutation", true);
   public static ConfigValue<String> garbageBlocks = BUILDER.comment(
         "Ore-dict names (modern: item ids) of garbage blocks for the Consuming enchantment to eat."
      )
      .define("general.garbage_blocks", "minecraft:dirt;minecraft:sand;minecraft:gravel;minecraft:cobblestone;minecraft:netherrack");
   public static final ModConfigSpec SPEC = BUILDER.build();

   private FmConfig() {
   }

   public static void register(ModContainer container) {
      container.registerConfig(Type.STARTUP, SPEC);
   }

   public static boolean lustDisabled() {
      return SPEC.isLoaded() ? (Boolean)noLust.get() : (Boolean)noLust.getDefault();
   }

   public static boolean tagResearchEnabled() {
      return SPEC.isLoaded() ? (Boolean)tagResearch.get() : (Boolean)tagResearch.getDefault();
   }

   public static int gluttonyMode() {
      return SPEC.isLoaded() ? (Integer)gluttony.get() : (Integer)gluttony.getDefault();
   }

   public static boolean enchantmentsEnabled() {
      return SPEC.isLoaded() ? (Boolean)enchanting.get() : (Boolean)enchanting.getDefault();
   }

   public static boolean greedyEnchantmentEnabled() {
      return SPEC.isLoaded() ? (Boolean)greedyEnch.get() : (Boolean)greedyEnch.getDefault();
   }

   public static boolean wrathCage() {
      return SPEC.isLoaded() ? (Boolean)wrathCage.get() : (Boolean)wrathCage.getDefault();
   }

   public static int wrathCost() {
      return SPEC.isLoaded() ? (Integer)wrathCost.get() : (Integer)wrathCost.getDefault();
   }

   public static int wrathEff() {
      return SPEC.isLoaded() ? (Integer)wrathEff.get() : (Integer)wrathEff.getDefault();
   }

   public static boolean wrathCrazy() {
      return SPEC.isLoaded() ? (Boolean)wrathCrazy.get() : (Boolean)wrathCrazy.getDefault();
   }

   public static boolean spork() {
      return SPEC.isLoaded() ? (Boolean)spork.get() : (Boolean)spork.getDefault();
   }

   public static boolean silverfishEmeralds() {
      return SPEC.isLoaded() ? (Boolean)silverfishEmeralds.get() : (Boolean)silverfishEmeralds.getDefault();
   }

   public static boolean emeraldTrans() {
      return SPEC.isLoaded() ? (Boolean)emeraldTrans.get() : (Boolean)emeraldTrans.getDefault();
   }

   /** The parsed list for the config string it came from: re-parsed only when the value changes (was once per drop). */
   private static volatile Map.Entry<String, Set<Item>> garbageCache;

   public static Set<Item> garbageBlocks() {
      String raw = SPEC.isLoaded() ? (String)garbageBlocks.get() : (String)garbageBlocks.getDefault();
      Map.Entry<String, Set<Item>> cached = garbageCache;
      if (cached != null && cached.getKey().equals(raw)) {
         return cached.getValue();
      }
      Set<Item> parsed = parseGarbage(raw);
      garbageCache = Map.entry(raw, parsed);
      return parsed;
   }

   private static Set<Item> parseGarbage(String raw) {
      Set<Item> result = new LinkedHashSet<>();

      for (String part : raw.split(";")) {
         String id = part.trim();
         if (!id.isEmpty()) {
            if (!id.contains(":")) {
               id = "minecraft:" + id;
            }

            BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).ifPresent(result::add);
         }
      }

      return Collections.unmodifiableSet(result);
   }
}
