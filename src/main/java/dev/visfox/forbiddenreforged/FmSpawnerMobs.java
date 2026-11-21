package dev.visfox.forbiddenreforged;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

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
      "thaumaturge:eldritch_guardian"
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
