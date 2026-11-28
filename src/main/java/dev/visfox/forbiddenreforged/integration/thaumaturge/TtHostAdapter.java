package dev.visfox.forbiddenreforged.integration.thaumaturge;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.capability.PlayerResearchAccess;
import com.leclowndu93150.thaumaturge.api.entity.trait.MobTraits;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaAccess;
import com.leclowndu93150.thaumaturge.api.essentia.IEssentiaConduit;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.taint.TaintApi;
import com.leclowndu93150.thaumaturge.content.taint.entity.TaintInfection;
import com.leclowndu93150.thaumaturge.api.warp.WarpHelper;
import com.leclowndu93150.thaumaturge.api.warp.WarpType;
import com.leclowndu93150.thaumaturge.content.entity.boss.EntityThaumaturgeBoss;
import com.leclowndu93150.thaumaturge.content.equipment.RefiningResults;
import com.leclowndu93150.thaumaturge.content.golem.EntityThaumaturgeGolem;
import com.leclowndu93150.thaumaturge.content.research.pool.AspectPools;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import com.leclowndu93150.thaumaturge.content.wands.WandVisHelper;
import com.leclowndu93150.thaumaturge.registry.TTBlockTags;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.leclowndu93150.thaumaturge.api.damagesource.TTDamageTypes;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.visfox.forbiddenreforged.ForbiddenMagic;
import dev.visfox.forbiddenreforged.core.aspect.AspectDefinition;
import dev.visfox.forbiddenreforged.core.model.ContentId;
import dev.visfox.forbiddenreforged.core.recipe.RecipeDefinition;
import dev.visfox.forbiddenreforged.core.research.ResearchCategoryDefinition;
import dev.visfox.forbiddenreforged.core.research.ResearchDefinition;
import dev.visfox.forbiddenreforged.core.wand.BlinkFocusRules;
import dev.visfox.forbiddenreforged.core.wand.CreativeWandCatalog;
import dev.visfox.forbiddenreforged.core.wand.HellfireWandBehavior;
import dev.visfox.forbiddenreforged.core.wand.WandRodKind;
import dev.visfox.forbiddenreforged.core.wand.WandTriggerAccess;
import dev.visfox.forbiddenreforged.core.wand.WandTriggerCatalog;
import dev.visfox.forbiddenreforged.core.warp.WarpKind;
import dev.visfox.forbiddenreforged.integration.api.HostAdapter;
import dev.visfox.forbiddenreforged.integration.api.HostProfile;
import dev.visfox.forbiddenreforged.integration.runtime.HostAccessoryServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostAspectServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostBlockEntityServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostCreativeContentServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostEnchantmentEffectServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostEntityAspectServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostEntityClassificationServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostEssentiaTransportServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostFocusServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostItemFactoryServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostItemPropertyServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostMorphToolServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostOptionalEnchantmentServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostScribingServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostTaintBlockServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostTaintOriginServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostVillagerTradeServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostWandInspectionServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostWandPartsServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostWandRegistrationServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostWandVisServices;
import dev.visfox.forbiddenreforged.integration.runtime.HostWarpServices;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

/**
 * The Thaumaturge host for the shared Forbidden Magic core. Data-driven content (aspects, research, recipes, object
 * aspects) is generated at build time from the core's catalogs into {@code data/}, so the registration hooks here are
 * deliberately empty; everything else maps the core's semantic calls onto Thaumaturge, Curios and NeoForge.
 */
public final class TtHostAdapter
        implements HostAdapter,
        HostAspectServices,
        HostWarpServices,
        HostMorphToolServices,
        HostBlockEntityServices,
        HostWandInspectionServices,
        HostWandVisServices,
        HostWandPartsServices,
        HostFocusServices,
        HostEssentiaTransportServices,
        HostAccessoryServices,
        HostTaintBlockServices,
        HostTaintOriginServices,
        HostEnchantmentEffectServices,
        HostScribingServices,
        HostEntityAspectServices,
        HostEntityClassificationServices,
        HostItemFactoryServices,
        HostItemPropertyServices,
        HostWandRegistrationServices,
        HostOptionalEnchantmentServices,
        HostCreativeContentServices,
        HostVillagerTradeServices {

    public static final TtHostAdapter INSTANCE = new TtHostAdapter();
    private static final HostProfile PROFILE = createProfile();

    /** Accessory slots in the order the core numbers them (the old Baubles layout): amulet, ring, ring, belt. */
    private static final String[] SLOT_TYPES = {"necklace", "ring", "ring", "belt"};
    private static final int[] SLOT_INDEX = {0, 0, 1, 0};

    /** Pending collar vis, held on the collar until it can be poured into the wearer's wand. */
    public static final String COLLAR_VIS = "forbiddenmagic_collar_vis";

    private static final Set<ContentId> BOSSES = Set.of(
            ContentId.parse("thaumaturge:cultist_leader"),
            ContentId.parse("thaumaturge:eldritch_golem"),
            ContentId.parse("thaumaturge:eldritch_warden"),
            ContentId.parse("thaumaturge:eldritch_hierophant"),
            ContentId.parse("thaumaturge:taintacle_giant"));

    private static final Map<ContentId, ContentId> ENTITY_ASPECTS = buildEntityAspects();
    private static final Map<ContentId, ContentId> DEFAULT_ENTITY_ASPECTS = withSilverfish("bestia");
    private static final Map<ContentId, ContentId> EMERALD_SILVERFISH_ASPECTS = withSilverfish("lucrum");

    private final Set<Block> taintOrigins = ConcurrentHashMap.newKeySet();
    private boolean triggersRegistered;

    private TtHostAdapter() {
    }

    // ================================================================ profile and bootstrap

    private static HostProfile createProfile() {
        Map<HostProfile.Feature, HostProfile.FeatureSupport> s = new EnumMap<>(HostProfile.Feature.class);
        String data = "Generated at build time from the shared catalog into Thaumaturge datapack JSON";
        adapted(s, HostProfile.Feature.ASPECT_REGISTRATION, data);
        adapted(s, HostProfile.Feature.ASPECT_DIAGNOSTICS, "Logs the resolved Thaumaturge ids of the Forbidden aspects");
        adapted(s, HostProfile.Feature.ASPECT_PRESENTATION, "Resolves semantic aspects to Thaumaturge aspect translation keys");
        adapted(s, HostProfile.Feature.RUNTIME_BOOTSTRAP, "Rods and caps through Thaumaturge's wand part registries; Hellfire trigger through a block-use listener");
        adapted(s, HostProfile.Feature.ASPECT_RECIPE_DERIVATION, data);
        adapted(s, HostProfile.Feature.ASPECT_SCAN_TARGETS, "thaumaturge:base_aspects and entity_aspects data maps");
        adapted(s, HostProfile.Feature.RESEARCH_ENTRIES, "Generated thaumaturge research entries in the 'forbidden' category");
        adapted(s, HostProfile.Feature.RESEARCH_STAGES, "Semantic stages become stages of one Thaumaturge entry");
        adapted(s, HostProfile.Feature.ARCANE_RECIPES, data);
        adapted(s, HostProfile.Feature.CRAFTING_RECIPE_REFERENCES, "Listed on the owning research stage");
        adapted(s, HostProfile.Feature.CRUCIBLE_RECIPES, data);
        adapted(s, HostProfile.Feature.INFUSION_RECIPES, data);
        adapted(s, HostProfile.Feature.INFUSION_ENCHANTMENTS, data);
        adapted(s, HostProfile.Feature.WARP_POOLS, "PERMANENT/STICKY/TEMPORARY map to Thaumaturge PERMANENT/NORMAL/TEMPORARY");
        adapted(s, HostProfile.Feature.STICKY_WARP, "Sticky warp is Thaumaturge's NORMAL warp");
        adapted(s, HostProfile.Feature.VILLAGER_TRADES, "Profane Wand and a Fire bolt focus as novice trades");
        adapted(s, HostProfile.Feature.MORPH_TOOL_RUNTIME, "Own 3x3 area break; Thaumaturge write sound for the morph cycle");
        adapted(s, HostProfile.Feature.WAND_INSPECTION, "Rod kind from the Forbidden rod registry path; focus modifiers are spell settings in Thaumaturge");
        adapted(s, HostProfile.Feature.WAND_RODS, "Registered as Thaumaturge WandRods with update callbacks");
        adapted(s, HostProfile.Feature.WAND_CAPS, "Registered as Thaumaturge WandCaps");
        adapted(s, HostProfile.Feature.WAND_PARTS, "thaumaturge:wand_parts component");
        adapted(s, HostProfile.Feature.WAND_TRIGGERS, "Hellfire: wand on obsidian/netherrack top face, no focus");
        adapted(s, HostProfile.Feature.FOCI_OR_SPELLS, "Blink Focus is a Thaumaturge focus carrying the forbiddenmagic:blink_focus spell part");
        s.put(HostProfile.Feature.OPTIONAL_ENCHANTMENT_INTEGRATION, HostProfile.FeatureSupport.unsupported(
                "Thaumaturge Tinker's enchanter cost table is immutable; Forbidden enchantments come from infusion enchanting"));
        adapted(s, HostProfile.Feature.CREATIVE_CONTENT, "Catalogued wands built with ItemWand.create");
        adapted(s, HostProfile.Feature.ACCESSORY_INTEGRATION, "Curios necklace/ring/ring/belt slots");
        adapted(s, HostProfile.Feature.TAINT_BLOCK_SERVICES, "thaumaturge:taint_blocks tag, taint fibre and flux blocks");
        adapted(s, HostProfile.Feature.ENCHANTMENT_EFFECTS, "RefiningResults clusters; thaumaturge:taint damage type");
        adapted(s, HostProfile.Feature.SCRIBING_RUNTIME, "Thaumaturge aspect pools");
        adapted(s, HostProfile.Feature.BLOCK_ENTITY_IMPLEMENTATION, "Wrath Cage as a Thaumaturge essentia conduit");
        adapted(s, HostProfile.Feature.ESSENTIA_STORAGE, "Shared three-channel storage");
        adapted(s, HostProfile.Feature.ESSENTIA_TRANSPORT, "Thaumaturge essentia conduit capability");
        adapted(s, HostProfile.Feature.WAND_VIS_STORAGE, "WandVisHelper (centivis)");
        adapted(s, HostProfile.Feature.ENTITY_ASPECTS, "Semantic entity-aspect map over Thaumaturge entity ids");
        adapted(s, HostProfile.Feature.ENTITY_CLASSIFICATION, "MobTraits taint, EntityThaumaturgeBoss, EntityThaumaturgeGolem");
        adapted(s, HostProfile.Feature.ITEM_PROPERTIES, "Thaumaturge elemental/thaumium tiers");
        adapted(s, HostProfile.Feature.ITEM_FACTORIES, "Thaumaturge-bound items in TtItems");
        adapted(s, HostProfile.Feature.TAINT_ORIGINS, "Opt-in origin blocks spreading Thaumaturge taint fibres");
        return new HostProfile(ContentId.parse("host:thaumaturge"), "1.1.0", "1.21.1", s);
    }

    private static void adapted(Map<HostProfile.Feature, HostProfile.FeatureSupport> support, HostProfile.Feature feature, String notes) {
        support.put(feature, HostProfile.FeatureSupport.adapted(notes));
    }

    @Override
    public HostProfile profile() {
        return PROFILE;
    }

    @Override
    public void registerAspectTags() {
        // Object and entity aspects are generated data maps.
    }

    @Override
    public boolean crystalwellUsesShardTag() {
        return false;
    }

    @Override
    public void initializeRuntime() {
        for (String line : this.aspectDiagnostics()) {
            ForbiddenMagic.LOGGER.info("Aspect mapping: {}", line);
        }
        this.registerWandTriggers();
    }

    @Override
    public List<String> aspectDiagnostics() {
        return dev.visfox.forbiddenreforged.core.aspect.ForbiddenMagicAspectCatalog.definitions(!dev.visfox.forbiddenreforged.FmConfig.lustDisabled()).stream()
                .map(a -> a.id() + " -> " + TtAspects.resolveId(a.id()))
                .toList();
    }

    @Override
    public void registerAspects(List<AspectDefinition> aspects) {
        // Generated: data/forbiddenmagic/thaumaturge/aspect/*.json.
    }

    @Override
    public void registerRecipes(List<RecipeDefinition> recipes) {
        // Generated: data/forbiddenmagic/recipe/*.json.
    }

    @Override
    public void registerResearch(List<ResearchCategoryDefinition> categories, List<ResearchDefinition> research) {
        // Generated: data/forbiddenmagic/thaumaturge/research/*.json.
    }

    // ================================================================ aspects and warp

    @Override
    public Component aspectDescription(ContentId aspect) {
        ResourceLocation id = TtAspects.resolveId(aspect);
        return Component.translatable("aspect." + id.getNamespace() + "." + id.getPath());
    }

    @Override
    public void changeWarp(ServerPlayer player, int amount, WarpKind kind) {
        if (amount == 0) {
            return;
        }
        WarpType type = switch (kind) {
            case PERMANENT -> WarpType.PERMANENT;
            case STICKY -> WarpType.NORMAL;
            case TEMPORARY -> WarpType.TEMPORARY;
        };
        WarpHelper.addWarp(player, amount, type);
    }

    // ================================================================ morph tools

    @Override
    public void playMorphCycleSound(Level level, BlockPos pos, RandomSource random) {
        // Original (ItemMorph*.onItemRightClick): thaumcraft:wandfail at 0.2, pitch 0.2-0.4. Thaumaturge's own wandfail, by reference.
        level.playSound(null, pos, TTSounds.WANDFAIL.get(), SoundSource.PLAYERS, 0.2F, 0.2F + random.nextFloat() * 0.2F);
    }

    @Override
    public boolean isAreaHarvesting() {
        return TtHarvest.isHarvesting();
    }

    @Override
    public void breakArea(ItemStack tool, ServerLevel level, ServerPlayer player, BlockPos origin, Predicate<BlockState> correctTool) {
        TtHarvest.breakArea(tool, level, player, origin, correctTool);
    }

    // ================================================================ wrath cage

    @Override
    public BlockEntity createWrathCageBlockEntity(BlockPos pos, BlockState state) {
        return new TtWrathCage(pos, state);
    }

    @Override
    public String wrathCageMobId(BlockEntity cage) {
        return cage(cage).getMobId();
    }

    @Override
    public void setWrathCageMobId(BlockEntity cage, @Nullable String mobId) {
        cage(cage).setMobId(mobId);
    }

    @Override
    public void cycleWrathCageMode(BlockEntity cage) {
        cage(cage).cycleMode();
    }

    @Override
    public void tickWrathCage(Level level, BlockPos pos, BlockState state, BlockEntity cage) {
        TtWrathCage.tick(level, pos, state, cage(cage));
    }

    @Override
    public void beforeRemoveWrathCage(BlockState state, Level level, BlockPos pos, BlockState newState) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof TtWrathCage cage) {
            cage.dropCrystal();
        }
    }

    private static TtWrathCage cage(BlockEntity cage) {
        if (cage instanceof TtWrathCage tt) {
            return tt;
        }
        throw new IllegalArgumentException("Expected a Thaumaturge Wrath Cage block entity, got " + cage.getClass().getName());
    }

    @Override
    public boolean takeOneFromOutput(BlockEntity source, Direction outputSide, ContentId aspect) {
        Level level = source.getLevel();
        if (level == null) {
            return false;
        }
        IEssentiaConduit conduit = EssentiaAccess.conduit(level, source.getBlockPos(), outputSide);
        Optional<Holder.Reference<IAspect>> holder = TtAspects.holder(level.registryAccess(), aspect);
        return conduit != null && holder.isPresent() && conduit.releasesOn(outputSide)
                && conduit.extract(holder.get(), 1, outputSide, false) == 1;
    }

    // ================================================================ wands

    @Override
    public WandRodKind wandRodKind(ItemStack stack) {
        return TtWands.rodKind(stack);
    }

    @Override
    public ItemStack wandFocusItem(ItemStack stack) {
        return stack.getItem() instanceof com.leclowndu93150.thaumaturge.api.casters.FocusCaster caster
                ? caster.socketedFocus(stack) : ItemStack.EMPTY;
    }

    /** Thaumaturge spells carry treasure as the Fortune modifier; one point per Fortune node in the focus. */
    @Override
    public int wandFocusTreasure(ItemStack stack) {
        return countParts(this.wandFocusItem(stack), "fortune");
    }

    /** Potency is the Amplify modifier in Thaumaturge. */
    @Override
    public int wandFocusPotency(ItemStack stack) {
        return countParts(this.wandFocusItem(stack), "amplify");
    }

    @Override
    public int wandFocusEnlarge(ItemStack stack) {
        return countParts(this.wandFocusItem(stack), "widen");
    }

    private static int countParts(ItemStack focus, String part) {
        if (focus.isEmpty()) {
            return 0;
        }
        var spell = Spells.spellOf(focus);
        if (spell == null) {
            return 0;
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("thaumaturge", part);
        int[] count = {0};
        countNodes(spell.root(), id, count);
        return count[0];
    }

    private static void countNodes(com.leclowndu93150.thaumaturge.api.spell.SpellNode node, ResourceLocation id, int[] count) {
        if (node.part().location().equals(id)) {
            count[0]++;
        }
        for (var child : node.children()) {
            countNodes(child, id, count);
        }
    }

    @Override
    public List<ContentId> primalAspects() {
        return TtWands.INSTANCE.primalAspects();
    }

    @Override
    public int maximumVis(ItemStack wand) {
        return TtWands.INSTANCE.maximumVis(wand);
    }

    @Override
    public int vis(ItemStack wand, ContentId aspect) {
        return TtWands.INSTANCE.vis(wand, aspect);
    }

    @Override
    public void addVis(ItemStack wand, ContentId aspect, int amount, boolean apply) {
        TtWands.INSTANCE.addVis(wand, aspect, amount, apply);
    }

    @Override
    public void addRealVis(ItemStack wand, ContentId aspect, int amount, boolean apply) {
        TtWands.INSTANCE.addRealVis(wand, aspect, amount, apply);
    }

    @Override
    public void fill(ItemStack wand) {
        TtWands.INSTANCE.fill(wand);
    }

    /**
     * Thaumaturge's vis amulets draw from the aura and hold no vis of their own, so the Collar of Pain banks its
     * doses on the stack and {@link TtItems.SubCollar} pours them into the wearer's wand while worn.
     */
    @Override
    public void addItemRealVis(ItemStack stack, ContentId aspect, int amount, boolean apply) {
        if (!apply || amount <= 0) {
            return;
        }
        if (stack.getItem() instanceof ItemWand) {
            WandVisHelper.addRealVis(stack, TtAspects.key(aspect), amount, true);
            return;
        }
        String key = TtAspects.resolveId(aspect).toString();
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            CompoundTag bank = tag.getCompound(COLLAR_VIS);
            bank.putInt(key, Math.min(10000, bank.getInt(key) + amount));
            tag.put(COLLAR_VIS, bank);
        });
    }

    @Override
    public void setRod(ItemStack wand, ContentId rod) {
        TtWands.INSTANCE.setRod(wand, rod);
    }

    @Override
    public boolean hasFocusUpgrade(ItemStack focus, BlinkFocusRules.Upgrade upgrade) {
        return false;
    }

    @Override
    public boolean consumeFocusVis(ItemStack wand, Player player, List<BlinkFocusRules.VisCost> costs, boolean apply) {
        Map<ResourceKey<IAspect>, Integer> centivis = new LinkedHashMap<>();
        for (BlinkFocusRules.VisCost cost : costs) {
            centivis.merge(TtAspects.key(cost.aspect()), cost.amount(), Integer::sum);
        }
        return TtWands.consumeVis(wand, player, centivis, apply);
    }

    @Override
    public void registerWands() {
        // Rods and caps are DeferredRegister entries in TtWands, registered from the mod constructor.
    }

    @Override
    public synchronized void registerWandTriggers() {
        if (this.triggersRegistered) {
            return;
        }
        this.triggersRegistered = true;
        WandTriggerCatalog.Definition hellfire = WandTriggerCatalog.hellfire();
        Set<ResourceLocation> blocks = new java.util.HashSet<>();
        hellfire.blocks().forEach(id -> blocks.add(ResourceLocation.fromNamespaceAndPath(id.namespace(), id.path())));
        WandTriggerAccess access = new WandTriggerAccess() {
            @Override
            public boolean isWand(ItemStack stack) {
                return TtWands.isWand(stack);
            }

            @Override
            public boolean hasFocus(ItemStack stack) {
                return !TtHostAdapter.this.wandFocusItem(stack).isEmpty();
            }

            @Override
            public boolean researchComplete(Player player, ContentId research) {
                return TtHostAdapter.researchComplete(player, research);
            }

            @Override
            public boolean consumeVis(ItemStack wand, Player player, ContentId aspect, int amount) {
                return TtWands.consumeVis(wand, player, Map.of(TtAspects.key(aspect), amount), true);
            }
        };
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock event) -> {
            BlockState state = event.getLevel().getBlockState(event.getPos());
            if (event.getFace() == null || !blocks.contains(BuiltInRegistries.BLOCK.getKey(state.getBlock()))) {
                return;
            }
            if (HellfireWandBehavior.ignite(event.getLevel(), event.getItemStack(), event.getEntity(), event.getPos(), event.getFace(),
                    hellfire, access)) {
                event.setCanceled(true);
                event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            }
        });
    }

    @Override
    public boolean isArsMagicaLoaded() {
        return ModList.get().isLoaded("arsmagica2") || ModList.get().isLoaded("ars_nouveau");
    }

    /** {@code forbiddenmagic:research/<key>} is the Thaumaturge entry {@code forbiddenmagic:<key>}. */
    public static boolean researchComplete(Player player, ContentId research) {
        String path = research.path().startsWith("research/") ? research.path().substring("research/".length()) : research.path();
        return PlayerResearchAccess.of(player).hasCompleted(ResourceLocation.fromNamespaceAndPath(research.namespace(), path));
    }

    // ================================================================ accessories

    @Override
    public ItemStack accessory(Player player, int slot) {
        return handler(player, slot)
                .map(h -> SLOT_INDEX[slot] < h.getSlots() ? h.getStacks().getStackInSlot(SLOT_INDEX[slot]) : ItemStack.EMPTY)
                .orElse(ItemStack.EMPTY);
    }

    @Override
    public void setAccessory(Player player, int slot, ItemStack stack) {
        handler(player, slot).ifPresent(h -> {
            if (SLOT_INDEX[slot] < h.getSlots()) {
                h.getStacks().setStackInSlot(SLOT_INDEX[slot], stack);
            }
        });
    }

    private static Optional<ICurioStacksHandler> handler(Player player, int slot) {
        if (slot < 0 || slot >= SLOT_TYPES.length) {
            return Optional.empty();
        }
        return CuriosApi.getCuriosInventory(player).flatMap(inv -> inv.getStacksHandler(SLOT_TYPES[slot]));
    }

    // ================================================================ taint

    @Override
    public boolean isTaintMaterial(BlockState state) {
        return state.is(TTBlockTags.TAINT_BLOCKS) || state.is(TTBlocks.TAINT_FIBRE.get())
                || state.is(TTBlocks.FLUX_GOO.get()) || state.is(TTBlocks.FLUX_GAS.get());
    }

    @Override
    public boolean isTaintShovelPurificationTarget(BlockState state) {
        return state.is(TTBlocks.FLUX_GOO.get()) || state.is(TTBlocks.FLUX_GAS.get());
    }

    @Override
    public float taintShovelMiningSpeed() {
        return TtItems.elemental().getSpeed();
    }

    @Override
    public void playTaintShovelSound(Level level, BlockPos pos) {
        level.playSound(null, pos, TTSounds.WANDFAIL.get(), SoundSource.PLAYERS, 0.2F, 0.2F + level.getRandom().nextFloat() * 0.2F);
    }

    @Override
    public void registerOrigin(Block originBlock) {
        this.taintOrigins.add(originBlock);
    }

    @Override
    public void unregisterOrigin(Block originBlock) {
        this.taintOrigins.remove(originBlock);
    }

    @Override
    public boolean isOrigin(BlockState state) {
        return this.taintOrigins.contains(state.getBlock());
    }

    @Override
    public boolean spreadFromOrigin(ServerLevel level, BlockPos origin, BlockPos target) {
        if (!this.isOrigin(level.getBlockState(origin)) || origin.distManhattan(target) > 1 || !level.isEmptyBlock(target)) {
            return false;
        }
        TaintApi.spreadFibres(level, target, true);
        return level.getBlockState(target).is(TTBlocks.TAINT_FIBRE.get());
    }

    // ================================================================ enchantment effects

    @Override
    public ItemStack specialMiningDrop(BlockState state, ItemStack drop, float chance, RandomSource random) {
        if (random.nextFloat() > chance) {
            return drop;
        }
        Item cluster = RefiningResults.clusterFor(state);
        return cluster == null || cluster == Items.AIR ? drop : new ItemStack(cluster, drop.getCount());
    }

    @Override
    public boolean isTaintDamage(DamageSource source) {
        return source.is(TTDamageTypes.TAINT);
    }

    // ================================================================ scribing

    @Override
    public boolean isNoResearchDifficulty() {
        return false;
    }

    @Override
    public List<ContentId> primalAspectIds() {
        return TtAspects.PRIMALS;
    }

    @Override
    public boolean addAspectPool(ServerPlayer player, ContentId aspect, int amount) {
        Optional<Holder.Reference<IAspect>> holder = TtAspects.holder(player.registryAccess(), aspect);
        return holder.isPresent() && AspectPools.grant(player, holder.get(), amount) > 0;
    }

    @Override
    public ItemStack createSpentScribingToolsStack() {
        ItemStack stack = new ItemStack(TTItems.SCRIBING_TOOLS.get());
        stack.setDamageValue(stack.getMaxDamage());
        return stack;
    }

    // ================================================================ entities

    private static ContentId aspect(String tag) {
        return new ContentId("thaumcraft", tag);
    }

    private static Map<ContentId, ContentId> buildEntityAspects() {
        Map<ContentId, ContentId> m = new LinkedHashMap<>();
        Function<String, ContentId> id = ContentId::parse;
        m.put(id.apply("minecraft:zombie"), aspect("corpus"));
        m.put(id.apply("minecraft:skeleton"), aspect("mortuus"));
        m.put(id.apply("minecraft:creeper"), aspect("ignis"));
        m.put(id.apply("minecraft:horse"), aspect("bestia"));
        m.put(id.apply("minecraft:pig"), aspect("bestia"));
        m.put(id.apply("minecraft:sheep"), aspect("pannus"));
        m.put(id.apply("minecraft:cow"), aspect("bestia"));
        m.put(id.apply("minecraft:mooshroom"), aspect("herba"));
        m.put(id.apply("minecraft:ocelot"), aspect("bestia"));
        m.put(id.apply("minecraft:chicken"), aspect("volatus"));
        m.put(id.apply("minecraft:squid"), aspect("sensus"));
        m.put(id.apply("minecraft:wolf"), aspect("bestia"));
        m.put(id.apply("minecraft:bat"), aspect("volatus"));
        m.put(id.apply("minecraft:spider"), aspect("pannus"));
        m.put(id.apply("minecraft:slime"), aspect("limus"));
        m.put(id.apply("minecraft:ghast"), new ContentId("forbiddenmagic", "infernus"));
        m.put(id.apply("minecraft:zombified_piglin"), aspect("lucrum"));
        m.put(id.apply("minecraft:enderman"), aspect("alienis"));
        m.put(id.apply("minecraft:cave_spider"), aspect("venenum"));
        m.put(id.apply("minecraft:blaze"), aspect("ignis"));
        m.put(id.apply("minecraft:magma_cube"), aspect("ignis"));
        m.put(id.apply("minecraft:witch"), aspect("praecantatio"));
        m.put(id.apply("minecraft:villager"), aspect("lucrum"));
        for (String tainted : new String[] {"pig", "sheep", "cow", "chicken", "villager"}) {
            m.put(id.apply("forbiddenmagic:tainted_" + tainted), aspect("vitium"));
        }
        m.put(id.apply("thaumaturge:firebat"), aspect("ignis"));
        m.put(id.apply("thaumaturge:wisp"), aspect("auram"));
        m.put(id.apply("thaumaturge:thaumic_slime"), aspect("vitium"));
        m.put(id.apply("thaumaturge:brainy_zombie"), aspect("cognitio"));
        m.put(id.apply("thaumaturge:brainy_husk"), aspect("cognitio"));
        m.put(id.apply("thaumaturge:brainy_drowned"), aspect("cognitio"));
        m.put(id.apply("thaumaturge:giant_brainy_zombie"), aspect("cognitio"));
        m.put(id.apply("thaumaturge:mind_spider"), aspect("vitium"));
        m.put(id.apply("thaumaturge:taint_crawler"), aspect("vitium"));
        m.put(id.apply("thaumaturge:taint_swarm"), aspect("vitium"));
        m.put(id.apply("thaumaturge:taintacle"), aspect("vitium"));
        m.put(id.apply("thaumaturge:cultist_knight"), aspect("alienis"));
        m.put(id.apply("thaumaturge:cultist_cleric"), aspect("alienis"));
        m.put(id.apply("thaumaturge:cultist_ranger"), aspect("alienis"));
        m.put(id.apply("thaumaturge:eldritch_crab"), aspect("alienis"));
        m.put(id.apply("thaumaturge:inhabited_zombie"), aspect("alienis"));
        m.put(id.apply("thaumaturge:pech"), aspect("lucrum"));
        m.put(id.apply("thaumaturge:eldritch_guardian"), aspect("alienis"));
        return m;
    }

    private static Map<ContentId, ContentId> withSilverfish(String aspect) {
        Map<ContentId, ContentId> result = new LinkedHashMap<>(ENTITY_ASPECTS);
        result.put(ContentId.parse("minecraft:silverfish"), aspect(aspect));
        return Map.copyOf(result);
    }

    /** The spawner-eligible entity ids (the Wrath Cage's imprint list), shared with {@code FmSpawnerMobs}. */
    public static Set<String> spawnerEntityIds() {
        Set<String> ids = new java.util.LinkedHashSet<>();
        ENTITY_ASPECTS.keySet().forEach(id -> ids.add(id.toString()));
        ids.add("minecraft:silverfish");
        return ids;
    }

    @Override
    public Map<ContentId, ContentId> aspectCatalog(boolean silverfishEmeralds) {
        return silverfishEmeralds ? EMERALD_SILVERFISH_ASPECTS : DEFAULT_ENTITY_ASPECTS;
    }

    @Override
    public boolean isTaintedMob(LivingEntity entity) {
        return MobTraits.isTainted(entity);
    }

    @Override
    public void taintMob(ServerLevel level, LivingEntity mob) {
        // Host refuses on Peaceful and in its wuss mode: the mob then stays plain, as intended.
        TaintInfection.tryInfect(level, mob);
    }

    @Override
    public boolean isHostBoss(LivingEntity entity) {
        return entity instanceof EntityThaumaturgeBoss;
    }

    @Override
    public boolean isHostGolem(LivingEntity entity) {
        return entity instanceof EntityThaumaturgeGolem;
    }

    @Override
    public Set<ContentId> bossEntityIds() {
        return BOSSES;
    }

    // ================================================================ items

    @Override
    public Item createMorphTool(Properties properties) {
        return new TtItems.MorphTool(properties);
    }

    @Override
    public Item createRingNutrition(Properties properties) {
        return new TtItems.RingNutrition(properties);
    }

    @Override
    public Item createCrystalwell(Properties properties) {
        return new TtItems.Crystalwell(properties);
    }

    @Override
    public Item createPrimewell(Properties properties) {
        return new TtItems.Primewell(properties);
    }

    @Override
    public Item createBlinkFocus(Properties properties) {
        return new TtItems.BlinkFocus(properties);
    }

    @Override
    public Item primordialPearlItem() {
        return TtItems.primordialPearl();
    }

    @Override
    public Item createSubCollar(Properties properties) {
        return new TtItems.SubCollar(properties);
    }

    @Override
    public Item createWandPart(String name, Properties properties) {
        return TtItems.wandPart(name, properties);
    }

    @Override
    public Properties gluttonyFoodProperties(Properties properties) {
        return TtItems.food(properties, 2, 0.1F);
    }

    @Override
    public Properties skullAxeProperties(Properties properties) {
        return TtItems.sword(properties.rarity(net.minecraft.world.item.Rarity.UNCOMMON), TtItems.elemental(), 3.0F, -2.4F);
    }

    @Override
    public Properties morphPickaxeProperties(Properties properties) {
        return TtItems.pickaxe(properties.rarity(net.minecraft.world.item.Rarity.EPIC), TtItems.elemental(), 2.0F, -2.8F);
    }

    @Override
    public Properties morphSwordProperties(Properties properties) {
        return TtItems.sword(properties.rarity(net.minecraft.world.item.Rarity.EPIC), TtItems.elemental(), 3.0F, -2.4F);
    }

    @Override
    public Properties morphShovelProperties(Properties properties) {
        return TtItems.shovel(properties.rarity(net.minecraft.world.item.Rarity.EPIC), TtItems.elemental(), 1.0F, -3.0F);
    }

    @Override
    public Properties morphAxeProperties(Properties properties) {
        return TtItems.axe(properties.rarity(net.minecraft.world.item.Rarity.EPIC), TtItems.elemental(), 3.0F, -3.0F);
    }

    @Override
    public Properties diabolistForkProperties(Properties properties) {
        return TtItems.sword(properties.rarity(net.minecraft.world.item.Rarity.UNCOMMON), TtItems.thaumium(), 3.0F, -2.4F);
    }

    @Override
    public Properties taintShovelProperties(Properties properties) {
        return TtItems.shovel(properties.rarity(net.minecraft.world.item.Rarity.UNCOMMON), TtItems.elemental(), 1.0F, -3.0F);
    }

    @Override
    public Properties taintPickaxeProperties(Properties properties) {
        return TtItems.pickaxe(properties.rarity(net.minecraft.world.item.Rarity.UNCOMMON), TtItems.elemental(), 1.0F, -2.8F);
    }

    @Override
    public Properties blinkFocusProperties(Properties properties) {
        return properties.stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE);
    }

    // ================================================================ optional enchantments, creative, trades

    @Override
    public void registerOptionalEnchantments() {
        // Thaumaturge Tinker's EnchanterCosts.ENTRIES is an unmodifiable map; nothing to add to.
    }

    @Override
    public int registeredOptionalEnchantments() {
        return 0;
    }

    @Override
    public void addCreativeContent(List<ItemStack> stacks) {
        TtWands.addCreativeWands(stacks);
    }

    @Override
    public void addNoviceTrades(List<ItemListing> trades) {
        trades.add((trader, random) -> {
            ItemStack wand = TtWands.createWand(CreativeWandCatalog.profane());
            return wand.isEmpty() ? null
                    : new MerchantOffer(new ItemCost(Items.EMERALD, 8 + random.nextInt(5)), Optional.of(new ItemCost(Items.STICK, 1)), wand, 1, 0, 0.0F);
        });
        trades.add((trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 4 + random.nextInt(5)),
                Optional.of(new ItemCost(Items.DIAMOND, 1)), TtItems.fireFocus(), 1, 0, 0.0F));
    }
}
