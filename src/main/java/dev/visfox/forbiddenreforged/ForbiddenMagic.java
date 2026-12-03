package dev.visfox.forbiddenreforged;

import com.mojang.logging.LogUtils;
import dev.visfox.forbiddenreforged.core.aspect.ForbiddenMagicAspectCatalog;
import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import dev.visfox.forbiddenreforged.integration.thaumaturge.BlinkFocusEffect;
import dev.visfox.forbiddenreforged.integration.thaumaturge.TtCapabilities;
import dev.visfox.forbiddenreforged.integration.thaumaturge.TtEnchantInfusion;
import dev.visfox.forbiddenreforged.integration.thaumaturge.TtFallbackPacks;
import dev.visfox.forbiddenreforged.integration.thaumaturge.TtHostAdapter;
import dev.visfox.forbiddenreforged.integration.thaumaturge.TtWands;
import dev.visfox.forbiddenreforged.integration.botania.BotaniaFlowers;
import dev.visfox.forbiddenreforged.integration.botania.BotaniaFlowersClient;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod("forbiddenmagic")
public final class ForbiddenMagic {
   public static final String MODID = "forbiddenmagic";
   public static final Logger LOGGER = LogUtils.getLogger();

   public ForbiddenMagic(IEventBus modEventBus, ModContainer modContainer) {
      FmConfig.register(modContainer);
      HostAdapterRegistry.install(TtHostAdapter.INSTANCE);
      TtWands.register(modEventBus);
      BlinkFocusEffect.register(modEventBus);
      TtCapabilities.register(modEventBus);
      TtEnchantInfusion.register(modEventBus);
      TtFallbackPacks.register(modEventBus);
      HostAdapterRegistry.require().registerAspects(ForbiddenMagicAspectCatalog.definitions(!FmConfig.lustDisabled()));
      HostAdapterRegistry.require().registerAspectTags();
      FmComponents.register(modEventBus);
      FmBlocks.register(modEventBus);
      FmItems.ITEMS.register(modEventBus);
      FmBlockEntities.register(modEventBus);
      FmCreativeTab.register(modEventBus);
      if (ModList.get().isLoaded("botania")) {
         // Euclidaisy, Whisperweed, Tainthistle: classes that touch Botania load only here
         BotaniaFlowers.register(modEventBus);
         if (FMLEnvironment.dist == Dist.CLIENT) {
            BotaniaFlowersClient.init(modEventBus);
         }
      }

      if (ModList.get().isLoaded("botania") && ModList.get().isLoaded("neovitae")) {
         // The Bloodthorn: its recipe is an Ara Vitae recipe, so it needs both
         dev.visfox.forbiddenreforged.integration.botania.BloodthornFlower.register(modEventBus);
      }

      if (ModList.get().isLoaded("neovitae")) {
         // The Blood Magic family: classes that touch Neo Vitae load only here
         dev.visfox.forbiddenreforged.integration.neovitae.NeoVitaeContent.register(modEventBus);
      }

      FmVillagers.register(modEventBus);
      FmDrops.register();
      FmEnchantmentEffects.register();
      FmToolEvents.register();
      ScribeWellEvents.register();
      NeoForge.EVENT_BUS.addListener(FmItemEvents::onFuel);
   }

   public static ResourceLocation id(String path) {
      return ResourceLocation.fromNamespaceAndPath("forbiddenmagic", path);
   }
}
