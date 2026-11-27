package dev.visfox.forbiddenreforged.integration.thaumaturge;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.taint.TaintApi;
import com.leclowndu93150.thaumaturge.api.wands.IWandRodOnUpdate;
import com.leclowndu93150.thaumaturge.api.wands.WandCap;
import com.leclowndu93150.thaumaturge.api.wands.WandRod;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import com.leclowndu93150.thaumaturge.content.wands.WandParts;
import com.leclowndu93150.thaumaturge.content.wands.WandVisHelper;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTWandParts;
import dev.visfox.forbiddenreforged.FmWandContractAccess;
import dev.visfox.forbiddenreforged.core.model.ContentId;
import dev.visfox.forbiddenreforged.core.wand.CreativeWandCatalog;
import dev.visfox.forbiddenreforged.core.wand.WandBehaviors;
import dev.visfox.forbiddenreforged.core.wand.WandMaterialCatalog;
import dev.visfox.forbiddenreforged.core.wand.WandPartsAccess;
import dev.visfox.forbiddenreforged.core.wand.WandRodKind;
import dev.visfox.forbiddenreforged.core.wand.WandVisAccess;
import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import dev.visfox.forbiddenreforged.integration.botania.BotaniaMana;
import net.neoforged.fml.ModList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Forbidden Magic's rods and caps as Thaumaturge wand parts. Rods and caps are registered into Thaumaturge's
 * {@code wand_rod} / {@code wand_cap} registries under this mod's namespace ({@code forbiddenmagic:tainted}, ...).
 * Thaumaturge generates the arcane-workbench assembly recipes itself for every {@code ItemWandRod}/{@code ItemWandCap}
 * item, so the rod and cap items only need to point at these entries (see {@link TtItems#wandPart}).
 */
public final class TtWands implements WandVisAccess, WandPartsAccess {
    public static final TtWands INSTANCE = new TtWands();

    public static final DeferredRegister<WandRod> RODS = DeferredRegister.create(WandRod.REGISTRY_KEY, "forbiddenmagic");
    public static final DeferredRegister<WandCap> CAPS = DeferredRegister.create(WandCap.REGISTRY_KEY, "forbiddenmagic");

    /** Registry path ("tainted", "neutronium_staff", ...) to holder. */
    public static final Map<String, DeferredHolder<WandRod, WandRod>> ROD_HOLDERS = new LinkedHashMap<>();
    public static final Map<String, DeferredHolder<WandCap, WandCap>> CAP_HOLDERS = new LinkedHashMap<>();
    /** FM item path ("tainted_rod", "alchemical_cap") to the part it carries. */
    public static final Map<String, String> ROD_ITEMS = new LinkedHashMap<>();
    public static final Map<String, String> CAP_ITEMS = new LinkedHashMap<>();

    static {
        for (WandMaterialCatalog.RodDefinition rod : WandMaterialCatalog.rods(false)) {
            String name = rod.staff() ? rod.tag() + "_staff" : rod.tag();
            ResourceLocation texture = hostRodTexture(ResourceLocation.fromNamespaceAndPath(rod.texture().namespace(), rod.texture().path()));
            ResourceLocation gate = rod.creative() || "minecraft".equals(rod.item().namespace())
                    ? null : ResourceLocation.fromNamespaceAndPath("forbiddenmagic", "rod_" + rod.tag());
            WandMaterialCatalog.RodUpdateKind update = rod.update();
            ROD_HOLDERS.put(name, RODS.register(name, () -> new WandRod(rod.capacity(), rod.cost(), texture, updater(update),
                    rod.creative() || update == WandMaterialCatalog.RodUpdateKind.INFERNAL, rod.staff(), false,
                    "equivalent".equals(rod.tag()) ? null : gate)));
            if ("forbiddenmagic".equals(rod.item().namespace())) {
                ROD_ITEMS.put(rod.item().path(), name);
            }
        }
        if (ModList.get().isLoaded("botania")) {
            // Forbidden Magic's Botania rods (ForbiddenItems, 1.7.10): livingwood wand 100, dreamwood wand 100,
            // dreamwood staff 250 with runes; all refill from mana (BotaniaMana). Not in the shared catalog because
            // they only exist alongside Botania.
            botaniaRod("livingwood", 100, 12, false, "livingwood_rod");
            botaniaRod("dreamwood", 100, 12, false, "dreamwood_rod");
            botaniaRod("dreamwood", 250, 25, true, "dreamwood_staff_rod");
        }
        if (ModList.get().isLoaded("neovitae")) {
            // Blood rod (100 vis, cost 12) and blood staff core (50 vis, cost 24): refill from the owner's soul network
            bloodRod("blood", 100, 12, false, "blood_rod");
            bloodRod("blood", 50, 24, true, "blood_staff_rod");
        }
        for (WandMaterialCatalog.CapDefinition cap : WandMaterialCatalog.caps()) {
            ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(cap.texture().namespace(), cap.texture().path());
            List<ResourceKey<IAspect>> special = cap.aspects().stream().map(TtAspects::key).toList();
            CAP_HOLDERS.put(cap.tag(), CAPS.register(cap.tag(),
                    () -> new WandCap(cap.multiplier(), special, cap.discount(), cap.cost(), texture)));
            if ("forbiddenmagic".equals(cap.item().namespace())) {
                CAP_ITEMS.put(cap.item().path(), cap.tag());
            }
        }
    }

    private TtWands() {
    }

    /** Held-wand textures of rods without art of their own: the host's rod of the same kind (referenced, never copied). */
    private static ResourceLocation hostRodTexture(ResourceLocation own) {
        return switch (own.getPath()) {
            case "textures/model/wand_rod_infernal.png" -> ResourceLocation.fromNamespaceAndPath("thaumaturge", "textures/models/wand_rod_blaze.png");
            case "textures/model/wand_rod_dreamwood.png" -> ResourceLocation.fromNamespaceAndPath("thaumaturge", "textures/models/wand_rod_silverwood.png");
            default -> own;
        };
    }

    private static void botaniaRod(String tag, int capacity, int cost, boolean staff, String item) {
        String name = staff ? tag + "_staff" : tag;
        ResourceLocation texture = hostRodTexture(ResourceLocation.fromNamespaceAndPath("forbiddenmagic", "textures/model/wand_rod_" + tag + ".png"));
        ResourceLocation gate = ResourceLocation.fromNamespaceAndPath("forbiddenmagic", "rod_" + tag);
        ROD_HOLDERS.put(name, RODS.register(name, () -> new WandRod(capacity, cost, texture,
                (stack, player) -> BotaniaMana.refillOnHotbar(stack, player), false, staff, staff, gate)));
        ROD_ITEMS.put(item, name);
    }

    private static void bloodRod(String tag, int capacity, int cost, boolean staff, String item) {
        String name = staff ? tag + "_staff" : tag;
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath("forbiddenmagic", "textures/model/wand_rod_" + tag + ".png");
        ResourceLocation gate = ResourceLocation.fromNamespaceAndPath("forbiddenmagic", staff ? "rod_blood_staff" : "rod_blood");
        ROD_HOLDERS.put(name, RODS.register(name, () -> new WandRod(capacity, cost, texture,
                staff ? dev.visfox.forbiddenreforged.integration.neovitae.BloodRods::staffUpdate
                        : dev.visfox.forbiddenreforged.integration.neovitae.BloodRods::wandUpdate,
                false, staff, staff, gate)));
        ROD_ITEMS.put(item, name);
    }

    public static void register(IEventBus modBus) {
        RODS.register(modBus);
        CAPS.register(modBus);
    }

    @Nullable
    private static IWandRodOnUpdate updater(WandMaterialCatalog.RodUpdateKind kind) {
        return switch (kind) {
            case TAINTED -> (stack, player) -> WandBehaviors.tainted(stack, player, INSTANCE,
                    TaintApi.isTainted(player.level(), player.blockPosition()));
            case INFERNAL -> (stack, player) -> WandBehaviors.infernal(stack, player, INSTANCE);
            case PROFANE -> (stack, player) -> WandBehaviors.profane(stack, player, INSTANCE, INSTANCE,
                    FmWandContractAccess.INSTANCE, HostAdapterRegistry.requireWarp());
            case CREATIVE -> (stack, player) -> WandBehaviors.creative(stack, player, INSTANCE);
            // Witchwood rods only exist alongside Ars Magica, which has no 1.21.1 build.
            case WITCHWOOD_WAND, WITCHWOOD_STAFF, NONE -> null;
        };
    }

    // ---------------------------------------------------------------- resolution

    @Nullable
    public static WandRod rod(ContentId id) {
        String tag = WandMaterialCatalog.rodTag(id);
        DeferredHolder<WandRod, WandRod> own = ROD_HOLDERS.get(tag);
        if (own != null) {
            return own.get();
        }
        return TTWandParts.rods().get(ResourceLocation.fromNamespaceAndPath("thaumaturge", tag));
    }

    @Nullable
    public static WandCap cap(ContentId id) {
        String tag = WandMaterialCatalog.capTag(id);
        DeferredHolder<WandCap, WandCap> own = CAP_HOLDERS.get(tag);
        if (own != null) {
            return own.get();
        }
        return TTWandParts.caps().get(ResourceLocation.fromNamespaceAndPath("thaumaturge", tag));
    }

    public static boolean isWand(ItemStack stack) {
        return stack.getItem() instanceof ItemWand;
    }

    public static WandRodKind rodKind(ItemStack wand) {
        if (!isWand(wand)) {
            return WandRodKind.NONE;
        }
        ResourceLocation id = TTWandParts.rods().getKey(WandVisHelper.getParts(wand).rod());
        if (id == null || !"forbiddenmagic".equals(id.getNamespace())) {
            return WandRodKind.OTHER;
        }
        String path = id.getPath();
        if (path.startsWith("neutronium")) {
            return WandRodKind.NEUTRONIUM;
        }
        if (path.startsWith("profane")) {
            return WandRodKind.PROFANE;
        }
        return switch (path) {
            case "tainted" -> WandRodKind.TAINTED;
            case "infernal" -> WandRodKind.INFERNAL;
            default -> WandRodKind.OTHER;
        };
    }

    @Nullable
    public static ItemStack createWand(CreativeWandCatalog.Definition definition) {
        WandCap cap = cap(definition.cap());
        WandRod rod = rod(definition.rod());
        if (cap == null || rod == null) {
            return null;
        }
        ItemStack wand = ItemWand.create(TTItems.WAND.get(), cap, rod, false);
        if (definition.visPerPrimal() > 0) {
            for (ContentId aspect : INSTANCE.primalAspects()) {
                INSTANCE.addVis(wand, aspect, definition.visPerPrimal(), true);
            }
        }
        return wand;
    }

    public static void addCreativeWands(List<ItemStack> stacks) {
        for (CreativeWandCatalog.Definition definition : CreativeWandCatalog.definitions()) {
            ItemStack wand = createWand(definition);
            if (wand != null) {
                stacks.add(wand);
            }
        }
        // Botania showpieces, assembled and full, so the Botania wands are findable (Thaumaturge's own tab lists only
        // five example wands; every other combination is made at the Arcane Workbench).
        botaniaShowpiece(stacks, "manasteel", "livingwood");
        botaniaShowpiece(stacks, "elementium", "dreamwood");
        botaniaShowpiece(stacks, "elementium", "dreamwood_staff");
        botaniaShowpiece(stacks, "terrasteel", "dreamwood_staff");
    }

    private static void botaniaShowpiece(List<ItemStack> stacks, String capTag, String rodName) {
        DeferredHolder<WandRod, WandRod> rod = ROD_HOLDERS.get(rodName);
        DeferredHolder<WandCap, WandCap> cap = CAP_HOLDERS.get(capTag);
        if (rod != null && cap != null) {
            ItemStack wand = ItemWand.create(TTItems.WAND.get(), cap.get(), rod.get(), false);
            WandVisHelper.fill(wand);
            stacks.add(wand);
        }
    }

    // ---------------------------------------------------------------- WandVisAccess / WandPartsAccess

    @Override
    public List<ContentId> primalAspects() {
        return TtAspects.PRIMALS;
    }

    @Override
    public int maximumVis(ItemStack wand) {
        return WandVisHelper.getMaxVis(wand);
    }

    @Override
    public int vis(ItemStack wand, ContentId aspect) {
        return WandVisHelper.getVis(wand, TtAspects.key(aspect));
    }

    @Override
    public void addVis(ItemStack wand, ContentId aspect, int amount, boolean apply) {
        // Whole vis in centivis: since Thaumaturge 1.1.1 the host's addVis would leave the last partial vis empty.
        WandVisHelper.addRealVis(wand, TtAspects.key(aspect), amount * 100, apply);
    }

    @Override
    public void addRealVis(ItemStack wand, ContentId aspect, int amount, boolean apply) {
        WandVisHelper.addRealVis(wand, TtAspects.key(aspect), amount, apply);
    }

    @Override
    public void fill(ItemStack wand) {
        WandVisHelper.fill(wand);
    }

    @Override
    public void setRod(ItemStack wand, ContentId rodId) {
        WandRod rod = rod(rodId);
        if (rod != null && isWand(wand)) {
            WandParts parts = WandVisHelper.getParts(wand);
            wand.set(TTDataComponents.WAND_PARTS.get(), new WandParts(parts.cap(), rod, parts.sceptre()));
        }
    }

    /** Vis consumption from a wand, as TC4's {@code consumeVis}: centivis, cap discounts applied. */
    public static boolean consumeVis(ItemStack wand, Player player, Map<ResourceKey<IAspect>, Integer> centivis, boolean apply) {
        if (player.getAbilities().instabuild) {
            return true;
        }
        return WandVisHelper.payCosts(wand, player, centivis, apply, false);
    }
}
