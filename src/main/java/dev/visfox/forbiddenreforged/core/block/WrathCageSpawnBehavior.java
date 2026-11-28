package dev.visfox.forbiddenreforged.core.block;

import dev.visfox.forbiddenreforged.FmSpawnerMobs;
import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.AABB;

public final class WrathCageSpawnBehavior {
   private static final int MAX_NEARBY = 6;
   private static final int SPAWN_RANGE = 4;
   private static final int SPAWN_COUNT = 3;
   private static final int PLAYER_RANGE = 16;

   private WrathCageSpawnBehavior() {
   }

   public static boolean shouldAttemptSpawn(int attempt, int fuel, int cost) {
      return attempt < 3 && (fuel > 0 || cost <= 0);
   }

   public static boolean hasReachedEntityLimit(int nearbyEntities) {
      return nearbyEntities >= 6;
   }

   public static AABB nearbyBounds(BlockPos pos) {
      return new AABB(
         (double)(pos.getX() - 4),
         (double)(pos.getY() - 1),
         (double)(pos.getZ() - 4),
         (double)(pos.getX() + 4 + 1),
         (double)(pos.getY() + 2),
         (double)(pos.getZ() + 4 + 1)
      );
   }

   public static void spawnRound(ServerLevel level, BlockPos pos, WrathCageState state, int cost) {
      if (level.getNearestPlayer((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5, 16.0, false) != null) {
         ResourceLocation id = state.mobId() == null ? null : ResourceLocation.tryParse(FmSpawnerMobs.baseId(state.mobId()));
         if (id != null && BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
            EntityType<?> type = (EntityType<?>)BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
            if (type == null) {
               resetDelay(level, state);
            } else {
               AABB nearby = nearbyBounds(pos);

               for (int attempt = 0; shouldAttemptSpawn(attempt, state.fuel(), cost); attempt++) {
                  Entity entity = type.create(level, null, pos, MobSpawnType.SPAWNER, false, false);
                  if (entity == null) {
                     break;
                  }

                  int nearbyEntities = level.getEntitiesOfClass(Entity.class, nearby, other -> other.getType() == type).size();
                  if (hasReachedEntityLimit(nearbyEntities)) {
                     break;
                  }

                  double x = (double)pos.getX() + 0.5 + (level.getRandom().nextDouble() - level.getRandom().nextDouble()) * 4.0;
                  double y = (double)(pos.getY() + level.getRandom().nextInt(3) - 1);
                  double z = (double)pos.getZ() + 0.5 + (level.getRandom().nextDouble() - level.getRandom().nextDouble()) * 4.0;
                  entity.moveTo(x, y, z, level.getRandom().nextFloat() * 360.0F, 0.0F);
                  if (level.noCollision(entity) && !level.containsAnyLiquid(entity.getBoundingBox())) {
                     level.addFreshEntity(entity);
                     if (FmSpawnerMobs.isTaintedImprint(state.mobId()) && entity instanceof LivingEntity living) {
                        HostAdapterRegistry.requireEntityClassification().taintMob(level, living);
                     }
                     state.consumeFuel();
                  }
               }

               resetDelay(level, state);
            }
         } else {
            resetDelay(level, state);
         }
      }
   }

   private static void resetDelay(ServerLevel level, WrathCageState state) {
      state.setSpawnDelay(WrathCageBehavior.nextDelay(level.getRandom().nextInt(100), state.slothful()));
   }
}
