package dev.visfox.forbiddenreforged.integration.runtime;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public interface HostEntityClassificationServices {
   boolean isTaintedMob(LivingEntity var1);

   /** Taints a freshly spawned mob (the Wrath Cage's tainted imprints). Hosts without taint leave it plain. */
   default void taintMob(ServerLevel level, LivingEntity mob) {
   }

   boolean isHostBoss(LivingEntity var1);

   boolean isHostGolem(LivingEntity var1);

   Set<ContentId> bossEntityIds();
}
