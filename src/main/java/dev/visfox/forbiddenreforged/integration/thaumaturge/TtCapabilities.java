package dev.visfox.forbiddenreforged.integration.thaumaturge;

import com.leclowndu93150.thaumaturge.api.essentia.EssentiaCapabilities;
import dev.visfox.forbiddenreforged.FmBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Exposes the Wrath Cage to Thaumaturge essentia tubes. Forbidden curios implement {@code ICurioItem} directly. */
public final class TtCapabilities {
    private TtCapabilities() {
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(TtCapabilities::onRegister);
    }

    @SuppressWarnings("unchecked")
    private static void onRegister(RegisterCapabilitiesEvent event) {
        BlockEntityType<BlockEntity> type = (BlockEntityType<BlockEntity>) (BlockEntityType<?>) FmBlockEntities.WRATH_CAGE.get();
        EssentiaCapabilities.registerConduit(event, type, (be, side) -> be instanceof TtWrathCage cage ? cage : null);
    }
}
