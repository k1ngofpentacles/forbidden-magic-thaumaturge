package dev.visfox.forbiddenreforged.integration.runtime;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public interface HostScribingServices {
   boolean isNoResearchDifficulty();

   List<ContentId> primalAspectIds();

   boolean addAspectPool(ServerPlayer var1, ContentId var2, int var3);

   ItemStack createSpentScribingToolsStack();
}
