package dev.visfox.forbiddenreforged.integration.runtime;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface HostEssentiaTransportServices {
   boolean takeOneFromOutput(BlockEntity var1, Direction var2, ContentId var3);
}
