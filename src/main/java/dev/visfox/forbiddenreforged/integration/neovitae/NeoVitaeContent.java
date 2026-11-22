package dev.visfox.forbiddenreforged.integration.neovitae;

import com.breakinblocks.neovitae.common.item.OrbFluidHandler;
import com.breakinblocks.neovitae.ritual.Ritual;
import com.breakinblocks.neovitae.ritual.RitualRegistry;
import dev.visfox.forbiddenreforged.integration.thaumaturge.TtItems;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Everything Forbidden Magic adds on top of Neo Vitae (the Blood Magic family of the original): items, the two
 * potions, the Ritual of Sanity and the events. Registered only when Neo Vitae is loaded ({@code ForbiddenMagic}
 * checks); no Neo Vitae class is referenced outside {@code integration/neovitae}. The data (recipes, research, orb
 * stats, models, lang) is {@code tools/gen_neovitae_data.py}, conditioned on {@code neovitae}.
 */
public final class NeoVitaeContent {
    public static final String MODID = "forbiddenmagic";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, MODID);
    public static final DeferredRegister<Ritual> RITUALS = DeferredRegister.create(RitualRegistry.RITUAL_REGISTRY_KEY, MODID);

    public static final DeferredHolder<MobEffect, BloodSealEffect> BLOOD_SEAL = EFFECTS.register("blood_seal", BloodSealEffect::new);
    public static final DeferredHolder<MobEffect, DragonwrackEffect> DRAGONWRACK = EFFECTS.register("dragonwrack", DragonwrackEffect::new);

    public static final ResourceKey<DamageType> BLOODERP_DAMAGE = damage("blooderp");
    public static final ResourceKey<DamageType> DRAGONSLAYER_DAMAGE = damage("dragonslayer");
    public static final ResourceKey<DamageType> DRAGONWRACK_DAMAGE = damage("dragonwrack");

    public static final DeferredItem<Item> BLOODWELL = ITEMS.registerItem("bloodwell", BloodItems.Bloodwell::new);
    public static final DeferredItem<Item> BOUNDWELL = ITEMS.registerItem("boundwell", BloodItems.Boundwell::new);
    public static final DeferredItem<Item> ELDRITCH_BLOOD_ORB = ITEMS.register("eldritch_blood_orb", BloodItems.EldritchOrb::new);
    public static final DeferredItem<Item> BLOOD_RAPIER = ITEMS.registerItem("blood_rapier", p -> new BloodItems.BloodRapier(p.rarity(Rarity.RARE)));
    public static final DeferredItem<Item> DRAGONSLAYER = ITEMS.registerItem("dragonslayer", p -> new BloodItems.Dragonslayer(p.rarity(Rarity.EPIC)));
    public static final DeferredItem<Item> BLOOD_INERT_ROD = ITEMS.registerSimpleItem("blood_inert_rod");
    public static final DeferredItem<Item> BLOOD_ROD = ITEMS.registerItem("blood_rod", p -> TtItems.wandPart("blood_rod", p));
    public static final DeferredItem<Item> BLOOD_STAFF_ROD = ITEMS.registerItem("blood_staff_rod", p -> TtItems.wandPart("blood_staff_rod", p));

    public static final DeferredHolder<Ritual, RitualSanity> SANITY = RITUALS.register("sanity", RitualSanity::new);

    private NeoVitaeContent() {
    }

    private static ResourceKey<DamageType> damage(String path) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(MODID, path));
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        EFFECTS.register(modBus);
        RITUALS.register(modBus);
        modBus.addListener(NeoVitaeContent::registerCapabilities);
        NeoVitaeEvents.register();
    }

    /** The orb's fluid tank, as Neo Vitae gives its own six orbs. */
    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new OrbFluidHandler(stack), (ItemLike) ELDRITCH_BLOOD_ORB.get());
    }

    public static void addCreativeContent(List<ItemStack> stacks) {
        for (Supplier<? extends Item> item : List.of(BLOODWELL, BOUNDWELL, ELDRITCH_BLOOD_ORB, BLOOD_RAPIER, DRAGONSLAYER,
                BLOOD_INERT_ROD, BLOOD_ROD, BLOOD_STAFF_ROD)) {
            stacks.add(new ItemStack(item.get()));
        }
    }
}
