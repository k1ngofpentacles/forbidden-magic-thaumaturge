package dev.visfox.forbiddenreforged.integration.runtime;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.Map;

public interface HostEntityAspectServices {
   Map<ContentId, ContentId> aspectCatalog(boolean var1);
}
