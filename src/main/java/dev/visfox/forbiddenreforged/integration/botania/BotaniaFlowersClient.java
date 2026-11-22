package dev.visfox.forbiddenreforged.integration.botania;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import velrondevs.botania.api.BotaniaClientCapabilities;
import velrondevs.botania.api.block_entity.BindableSpecialFlowerBlockEntity;
import velrondevs.botania.client.render.block_entity.SpecialFlowerBlockEntityRenderer;

/**
 * Client side of {@link BotaniaFlowers}, as Botania Revived's own add-on modules do it: the shared special flower
 * renderer (floating island, binding and radius overlays) and the wand HUD capability (mana bar and binding).
 * Never touched on a dedicated server.
 */
public final class BotaniaFlowersClient {
    private BotaniaFlowersClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(BotaniaFlowersClient::renderers);
        modBus.addListener(BotaniaFlowersClient::capabilities);
    }

    private static boolean bloodthorn() {
        return net.neoforged.fml.ModList.get().isLoaded("neovitae");   // BotaniaFlowersClient only runs with Botania
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        if (bloodthorn()) {
            e.registerBlockEntityRenderer(BloodthornFlower.BE.get(), SpecialFlowerBlockEntityRenderer::new);
        }
        e.registerBlockEntityRenderer(BotaniaFlowers.EUCLIDAISY_BE.get(), SpecialFlowerBlockEntityRenderer::new);
        e.registerBlockEntityRenderer(BotaniaFlowers.WHISPERWEED_BE.get(), SpecialFlowerBlockEntityRenderer::new);
        e.registerBlockEntityRenderer(BotaniaFlowers.TAINTHISTLE_BE.get(), SpecialFlowerBlockEntityRenderer::new);
    }

    private static void capabilities(RegisterCapabilitiesEvent e) {
        if (bloodthorn()) {
            e.registerBlockEntity(BotaniaClientCapabilities.WAND_HUD, BloodthornFlower.BE.get(),
                    (be, ctx) -> new BindableSpecialFlowerBlockEntity.BindableFlowerWandHud<>(be));
        }
        e.registerBlockEntity(BotaniaClientCapabilities.WAND_HUD, BotaniaFlowers.EUCLIDAISY_BE.get(),
                (be, ctx) -> new BindableSpecialFlowerBlockEntity.BindableFlowerWandHud<>(be));
        e.registerBlockEntity(BotaniaClientCapabilities.WAND_HUD, BotaniaFlowers.WHISPERWEED_BE.get(),
                (be, ctx) -> new BindableSpecialFlowerBlockEntity.BindableFlowerWandHud<>(be));
        e.registerBlockEntity(BotaniaClientCapabilities.WAND_HUD, BotaniaFlowers.TAINTHISTLE_BE.get(),
                (be, ctx) -> new BindableSpecialFlowerBlockEntity.BindableFlowerWandHud<>(be));
    }
}
