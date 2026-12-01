package dev.visfox.forbiddenreforged.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Map;
import java.util.WeakHashMap;
import dev.visfox.forbiddenreforged.FmSpawnerMobs;
import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class WrathCageRenderer implements BlockEntityRenderer<BlockEntity> {
   private final EntityRenderDispatcher dispatcher;
   /** Weak keys: a cage that is unloaded or broken drops its entry with its block entity. Render thread only. */
   private final Map<BlockEntity, Shown> shown = new WeakHashMap<>();

   private record Shown(String mobId, Entity entity) {
   }

   public WrathCageRenderer(Context context) {
      this.dispatcher = context.getEntityRenderer();
   }

   public void render(BlockEntity cage, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
      Level level = cage.getLevel();
      String mobId = HostAdapterRegistry.requireBlockEntities().wrathCageMobId(cage);
      if (level != null && mobId != null && !mobId.isBlank()) {
         // One display entity per cage, made again only when the cage's mob changes (was a new Entity every frame).
         Shown shown = this.shown.get(cage);
         if (shown == null || !shown.mobId().equals(mobId)) {
            ResourceLocation id = ResourceLocation.tryParse(FmSpawnerMobs.baseId(mobId));
            EntityType<?> type = id == null ? null : (EntityType<?>)BuiltInRegistries.ENTITY_TYPE.get(id);
            shown = new Shown(mobId, type == null ? null : type.create(level));
            this.shown.put(cage, shown);
         }
         Entity entity = shown.entity();
         if (entity != null) {
            entity.setNoGravity(true);
            if (entity instanceof Mob mob) {
               mob.setNoAi(true);
            }

            entity.setYRot(0.0F);
            entity.yRotO = 0.0F;
            poseStack.pushPose();
            poseStack.translate(0.5, 0.22, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees((float)(cage.getBlockPos().asLong() % 360L) + partialTick));
            poseStack.scale(0.38F, 0.38F, 0.38F);
            this.dispatcher.render(entity, 0.0, 0.0, 0.0, entity.getYRot(), partialTick, poseStack, buffers, packedLight);
            poseStack.popPose();
         }
      }
   }
}
