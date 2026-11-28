package dev.visfox.forbiddenreforged;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

public final class FmSpawnerMobs {
   private static final Set<String> MOBS = Set.of(
      "minecraft:zombie",
      "minecraft:skeleton",
      "minecraft:creeper",
      "minecraft:horse",
      "minecraft:pig",
      "minecraft:sheep",
      "minecraft:cow",
      "minecraft:mooshroom",
      "minecraft:ocelot",
      "minecraft:chicken",
      "minecraft:squid",
      "minecraft:wolf",
      "minecraft:bat",
      "minecraft:spider",
      "minecraft:slime",
      "minecraft:ghast",
      "minecraft:zombified_piglin",
      "minecraft:enderman",
      "minecraft:cave_spider",
      "minecraft:silverfish",
      "minecraft:blaze",
      "minecraft:magma_cube",
      "minecraft:witch",
      "minecraft:villager",
      "thaumaturge:firebat",
      "thaumaturge:wisp",
      "thaumaturge:thaumic_slime",
      "thaumaturge:brainy_zombie",
      "thaumaturge:brainy_husk",
      "thaumaturge:brainy_drowned",
      "thaumaturge:giant_brainy_zombie",
      "thaumaturge:mind_spider",
      "thaumaturge:taint_crawler",
      "thaumaturge:taint_swarm",
      "thaumaturge:taintacle",
      "thaumaturge:cultist_knight",
      "thaumaturge:cultist_cleric",
      "thaumaturge:cultist_ranger",
      "thaumaturge:eldritch_crab",
      "thaumaturge:inhabited_zombie",
      "thaumaturge:pech",
      "thaumaturge:eldritch_guardian",
      "forbiddenmagic:tainted_pig",
      "forbiddenmagic:tainted_sheep",
      "forbiddenmagic:tainted_cow",
      "forbiddenmagic:tainted_chicken",
      "forbiddenmagic:tainted_villager"
   );
   /** Imprint-only pseudo ids for the original's five tainted mobs (F:Config.java:205-209) and the vanilla type each one spawns. */
   private static final Map<String, String> TAINTED_BASE = Map.of(
      "forbiddenmagic:tainted_pig", "minecraft:pig",
      "forbiddenmagic:tainted_sheep", "minecraft:sheep",
      "forbiddenmagic:tainted_cow", "minecraft:cow",
      "forbiddenmagic:tainted_chicken", "minecraft:chicken",
      "forbiddenmagic:tainted_villager", "minecraft:villager"
   );

   private FmSpawnerMobs() {
   }

   @Nullable
   public static ContentId aspectId(@Nullable String id) {
      if (id == null) {
         return null;
      } else {
         ContentId entityId;
         try {
            entityId = ContentId.parse(id);
         } catch (IllegalArgumentException var3) {
            return null;
         }

         return HostAdapterRegistry.requireEntityAspects().aspectCatalog(FmConfig.silverfishEmeralds()).get(entityId);
      }
   }

   /** The vanilla entity id a pseudo id spawns (the id itself for a real entity type). */
   public static String baseId(String id) {
      return TAINTED_BASE.getOrDefault(id, id);
   }

   public static boolean isTaintedImprint(@Nullable String id) {
      return id != null && TAINTED_BASE.containsKey(id);
   }

   /** The id a fork kill imprints: a tainted pig, sheep, cow, chicken or villager gives its pseudo id, anything else its own type id. */
   public static String imprintId(LivingEntity victim) {
      String id = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).toString();
      if (HostAdapterRegistry.requireEntityClassification().isTaintedMob(victim)) {
         for (Map.Entry<String, String> entry : TAINTED_BASE.entrySet()) {
            if (entry.getValue().equals(id)) {
               return entry.getKey();
            }
         }
      }

      return id;
   }

   public static List<String> ids() {
      return List.copyOf(MOBS);
   }

   public static boolean canImprint(EntityType<?> type) {
      if (!FmConfig.wrathCage()) {
         return false;
      } else {
         String id = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
         return MOBS.contains(id) || FmConfig.wrathCrazy() && !isBoss(type);
      }
   }

   public static boolean isBoss(EntityType<?> type) {
      String id = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
      return !id.equals("minecraft:ender_dragon") && !id.equals("minecraft:wither")
         ? HostAdapterRegistry.requireEntityClassification().bossEntityIds().contains(ContentId.parse(id))
         : true;
   }
}
