package dev.visfox.forbiddenreforged.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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

   public WrathCageRenderer(Context context) {
      this.dispatcher = context.getEntityRenderer();
   }

   public void render(BlockEntity cage, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
      Level level = cage.getLevel();
      String mobId = HostAdapterRegistry.requireBlockEntities().wrathCageMobId(cage);
      if (level != null && mobId != null && !mobId.isBlank()) {
         EntityType<?> type = (EntityType<?>)BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(FmSpawnerMobs.baseId(mobId)));
         Entity entity = type.create(level);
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
