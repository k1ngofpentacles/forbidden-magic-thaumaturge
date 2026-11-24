package dev.visfox.forbiddenreforged.integration.thaumaturge;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * The original's Thaumcraft 4 wisp essence: Thaumic Horizons' wisp essence of the aspect when that mod is loaded (one item), else
 * two essentia crystals of the aspect (the stand-in, one point each). Horizons is found by registry id: no compile dependency.
 */
public final class WispEssenceDrop {
    private static final ResourceLocation ITEM = ResourceLocation.fromNamespaceAndPath("thaumichorizons", "wisp_essence");
    private static final ResourceLocation COMPONENT = ResourceLocation.fromNamespaceAndPath("thaumichorizons", "wisp_aspect");

    private WispEssenceDrop() {
    }

    @SuppressWarnings("unchecked")
    public static ItemStack of(Holder<IAspect> aspect) {
        if (BuiltInRegistries.ITEM.containsKey(ITEM) && BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(COMPONENT)) {
            ItemStack essence = new ItemStack(BuiltInRegistries.ITEM.get(ITEM));
            essence.set((DataComponentType<AspectInstance>) BuiltInRegistries.DATA_COMPONENT_TYPE.get(COMPONENT), new AspectInstance(aspect, 1));
            return essence;
        }
        ItemStack crystals = new ItemStack(TTItems.ESSENTIA_CRYSTAL.get(), 2);
        crystals.set(TTDataComponents.CRYSTAL_ASPECT.get(), new AspectInstance(aspect, 1));
        return crystals;
    }
}
