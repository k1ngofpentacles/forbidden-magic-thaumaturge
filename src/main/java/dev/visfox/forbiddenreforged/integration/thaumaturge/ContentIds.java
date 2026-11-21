package dev.visfox.forbiddenreforged.integration.thaumaturge;

import net.minecraft.resources.ResourceLocation;

/**
 * Id helpers. The core's {@code host:item/...} references are resolved at build time by
 * {@code tools/gen_thaumaturge_data.py} (its {@code HOST} table), since only datapack content uses them.
 */
public final class ContentIds {
    private ContentIds() {
    }

    public static ResourceLocation rl(String id) {
        return ResourceLocation.parse(id);
    }
}
