package dev.visfox.forbiddenreforged.integration.runtime;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;

public interface HostEntityClassificationServices {
   boolean isTaintedMob(LivingEntity var1);

   boolean isHostBoss(LivingEntity var1);

   boolean isHostGolem(LivingEntity var1);

   Set<ContentId> bossEntityIds();
}
