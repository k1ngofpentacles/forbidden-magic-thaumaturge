package dev.visfox.forbiddenreforged.client;

import dev.visfox.forbiddenreforged.FmBlockEntities;
import dev.visfox.forbiddenreforged.FmComponents;
import dev.visfox.forbiddenreforged.FmConfig;
import dev.visfox.forbiddenreforged.FmItems;
import dev.visfox.forbiddenreforged.ForbiddenMagic;
import dev.visfox.forbiddenreforged.MorphState;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.level.ItemLike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterGeometryLoaders;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item;

@EventBusSubscriber(
   modid = "forbiddenmagic",
   value = {Dist.CLIENT}
)
public final class FmClientEvents {
   private FmClientEvents() {
   }

   @SubscribeEvent
   public static void registerRenderers(RegisterRenderers event) {
      event.registerBlockEntityRenderer(FmBlockEntities.WRATH_CAGE.get(), WrathCageRenderer::new);
   }

   @SubscribeEvent
   public static void registerItemColors(Item event) {
      event.register(
         (stack, tintIndex) -> tintIndex != 1 ? -1 : ((MorphState)stack.getOrDefault(FmComponents.MORPH_STATE.get(), MorphState.EMPTY)).tintColor() & 16777215,
         new ItemLike[]{
            (ItemLike)FmItems.MORPH_PICKAXE.get(), (ItemLike)FmItems.MORPH_SWORD.get(), (ItemLike)FmItems.MORPH_SHOVEL.get(), (ItemLike)FmItems.MORPH_AXE.get()
         }
      );
   }

   @SubscribeEvent
   public static void registerGeometryLoaders(RegisterGeometryLoaders event) {
      event.register(TaintLogFaceModel.Loader.ID, TaintLogFaceModel.Loader.INSTANCE);
   }

   @SubscribeEvent
   public static void clientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(
         () -> {
            ItemProperties.register(
               (net.minecraft.world.item.Item)FmItems.DIABOLIST_FORK.get(),
               ForbiddenMagic.id("spork"),
               (stack, level, entity, seed) -> FmConfig.spork() ? 1.0F : 0.0F
            );
            ItemProperties.register(
               (net.minecraft.world.item.Item)FmItems.DEADLY_SHARDS.get("lust").get(),
               ForbiddenMagic.id("no_lust"),
               (stack, level, entity, seed) -> FmConfig.lustDisabled() ? 1.0F : 0.0F
            );
            ItemProperties.register(
               (net.minecraft.world.item.Item)FmItems.MOB_CRYSTAL.get(),
               ForbiddenMagic.id("filled"),
               (stack, level, entity, seed) -> stack.has(FmComponents.MOB_ID.get()) ? 1.0F : 0.0F
            );
         }
      );
   }
}
