package dev.visfox.forbiddenreforged.integration.thaumaturge;

import dev.visfox.forbiddenreforged.ForbiddenMagic;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/**
 * Built-in datapacks that stand in for content another mod normally provides.
 *
 * <p>Forbidden Magic's infernus is Thaumic Additions CE's {@code thaumadditions:infernum}. When that mod is absent we
 * define the aspect ourselves. The definition can't sit at {@code data/thaumadditions/...} in our own jar, even behind
 * a "mod not loaded" condition: datapacks override by path, so our copy would shadow TA CE's and, with the condition
 * failing, leave the aspect undefined. It lives in a separate pack that is only offered when TA CE is missing.
 */
public final class TtFallbackPacks {
    /** Path inside this jar; the generator writes it (FALLBACK in tools/gen_thaumaturge_data.py). */
    private static final String INFERNUM_PACK = "packs/infernum_fallback";

    private TtFallbackPacks() {
    }

    public static void register(IEventBus modBus) {
        if (!ModList.get().isLoaded("thaumadditions")) {
            modBus.addListener(TtFallbackPacks::onAddPackFinders);
        }
    }

    private static void onAddPackFinders(AddPackFindersEvent event) {
        event.addPackFinders(ForbiddenMagic.id(INFERNUM_PACK), PackType.SERVER_DATA,
                Component.literal("Forbidden Magic: infernum fallback"), PackSource.BUILT_IN, true, Pack.Position.TOP);
    }
}
