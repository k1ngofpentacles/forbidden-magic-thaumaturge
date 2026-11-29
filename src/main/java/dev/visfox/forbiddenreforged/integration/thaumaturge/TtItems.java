package dev.visfox.forbiddenreforged.integration.thaumaturge;

import com.leclowndu93150.thaumaturge.api.items.IWarpingGear;
import com.leclowndu93150.thaumaturge.api.spell.CastStyle;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellNode;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPart;
import com.leclowndu93150.thaumaturge.content.equipment.TTMaterials;
import com.leclowndu93150.thaumaturge.content.equipment.bauble.AmuletVisItem;
import com.leclowndu93150.thaumaturge.content.spell.item.FocusItem;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import com.leclowndu93150.thaumaturge.content.wands.ItemWandCap;
import com.leclowndu93150.thaumaturge.content.wands.ItemWandRod;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.spell.TTSpellParts;
import com.leclowndu93150.thaumaturge.content.wands.WandVisHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.CustomData;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import dev.visfox.forbiddenreforged.FmComponents;
import dev.visfox.forbiddenreforged.FmEnchantments;
import dev.visfox.forbiddenreforged.FmItems;
import dev.visfox.forbiddenreforged.MorphState;
import dev.visfox.forbiddenreforged.core.model.ContentId;
import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import dev.visfox.forbiddenreforged.integration.runtime.HostScribingServices;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** Item properties and the host-bound item implementations, on Thaumaturge. */
public final class TtItems {
    private TtItems() {
    }

    // ---------------------------------------------------------------- properties

    public static Item.Properties food(Item.Properties p, int nutrition, float saturation) {
        return p.food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build());
    }

    public static Item.Properties sword(Item.Properties p, Tier tier, float damage, float speed) {
        return p.durability(tier.getUses()).attributes(SwordItem.createAttributes(tier, damage, speed))
                .component(DataComponents.TOOL, SwordItem.createToolProperties());
    }

    public static Item.Properties digger(Item.Properties p, Tier tier, TagKey<Block> mineable, float damage, float speed) {
        return p.durability(tier.getUses()).attributes(DiggerItem.createAttributes(tier, damage, speed))
                .component(DataComponents.TOOL, tier.createToolProperties(mineable));
    }

    public static Item.Properties pickaxe(Item.Properties p, Tier tier, float damage, float speed) {
        return digger(p, tier, BlockTags.MINEABLE_WITH_PICKAXE, damage, speed);
    }

    public static Item.Properties shovel(Item.Properties p, Tier tier, float damage, float speed) {
        return digger(p, tier, BlockTags.MINEABLE_WITH_SHOVEL, damage, speed);
    }

    public static Item.Properties axe(Item.Properties p, Tier tier, float damage, float speed) {
        return digger(p, tier, BlockTags.MINEABLE_WITH_AXE, damage, speed);
    }

    public static Tier elemental() {
        return TTMaterials.TOOL_ELEMENTAL;
    }

    public static Tier thaumium() {
        return TTMaterials.TOOL_THAUMIUM;
    }

    /** The Blink Focus spell: origin straight into this mod's {@code blink_focus} effect part. */
    public static Spell blinkSpell() {
        SpellNode blink = new SpellNode(ResourceKey.create(SpellPart.REGISTRY_KEY, ContentIds.rl("forbiddenmagic:blink_focus")),
                Optional.empty(), Map.of(), List.of());
        return new Spell(CastStyle.INSTANT, new SpellNode(Spell.ORIGIN, Optional.empty(), Map.of(), List.of(blink)));
    }

    /** A tier-1 focus inscribed with a fire bolt, for the villager trade. */
    public static ItemStack fireFocus() {
        ItemStack focus = new ItemStack(TTItems.FOCUS_1.get());
        SpellNode fire = new SpellNode(TTSpellParts.FIRE, Optional.empty(), Map.of(), List.of());
        SpellNode bolt = new SpellNode(TTSpellParts.BOLT, Optional.empty(), Map.of(), List.of(fire));
        Spells.setSpell(focus, new Spell(CastStyle.INSTANT, new SpellNode(Spell.ORIGIN, Optional.empty(), Map.of(), List.of(bolt))));
        return focus;
    }

    /** Rod and cap items point at the Thaumaturge wand parts so Thaumaturge's wand assembly picks them up. */
    public static Item wandPart(String itemName, Item.Properties p) {
        String rod = TtWands.ROD_ITEMS.get(itemName);
        if (rod != null) {
            return new ItemWandRod(p, () -> TtWands.ROD_HOLDERS.get(rod).get());
        }
        String cap = TtWands.CAP_ITEMS.get(itemName);
        if (cap != null) {
            return new ItemWandCap(p, () -> TtWands.CAP_HOLDERS.get(cap).get());
        }
        return new Item(p);
    }

    // ---------------------------------------------------------------- items

    /** Morphic tools: cycle stored enchantment sets with sneak-use; Impact breaks 3x3; Voidtouched mends and warps. */
    public static final class MorphTool extends Item implements IWarpingGear {
        public MorphTool(Properties properties) {
            super(properties);
        }

        @Override
        public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
            return repair.is(FmItems.DEADLY_SHARDS.get("envy").get()) || super.isValidRepairItem(toRepair, repair);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!player.isShiftKeyDown()) {
                return InteractionResultHolder.pass(stack);
            }
            if (!hasTags(stack) || stack.getMaxDamage() - stack.getDamageValue() <= 5) {
                return InteractionResultHolder.pass(stack);
            }
            if (!level.isClientSide()) {
                MorphState state = stack.getOrDefault(FmComponents.MORPH_STATE.get(), MorphState.EMPTY);
                String current = stack.has(DataComponents.CUSTOM_NAME) ? stack.getHoverName().getString() : "";
                MorphState next = state.store(stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY), current).advance();
                stack.set(FmComponents.MORPH_STATE.get(), next);
                stack.set(DataComponents.ENCHANTMENTS, next.currentSet());
                if (next.currentName().isEmpty()) {
                    stack.remove(DataComponents.CUSTOM_NAME);
                } else {
                    stack.set(DataComponents.CUSTOM_NAME, Component.literal(next.currentName()).withStyle(ChatFormatting.ITALIC));
                }
                stack.hurtAndBreak(5, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                HostAdapterRegistry.requireMorphTools().playMorphCycleSound(level, player.blockPosition(), player.getRandom());
            }
            player.swing(hand);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        @Override
        public void inventoryTick(ItemStack stack, Level level, Entity owner, int slot, boolean selected) {
            if (owner instanceof LivingEntity && stack.isDamaged() && owner.tickCount % 10 == 0
                    && FmEnchantments.level(level.registryAccess(), stack, FmEnchantments.VOIDTOUCHED) > 0) {
                stack.setDamageValue(stack.getDamageValue() - 1);
            }
        }

        @Override
        public int warp(ItemStack stack, LivingEntity wearer) {
            return FmEnchantments.level(wearer.level().registryAccess(), stack, FmEnchantments.VOIDTOUCHED) > 0 ? 1 : 0;
        }

        @Override
        public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity owner) {
            if (TtHarvest.isHarvesting()) {
                return true;
            }
            if (!level.isClientSide() && owner instanceof ServerPlayer player && level instanceof ServerLevel serverLevel
                    && FmEnchantments.level(serverLevel.registryAccess(), stack, FmEnchantments.IMPACT) > 0
                    && stack.isCorrectToolForDrops(state)) {
                TtHarvest.breakArea(stack, serverLevel, player, pos, stack::isCorrectToolForDrops);
                if (stack.isEmpty()) {
                    return true; // broke inside the 3x3: no second break event for the centre's normal charge
                }
            }
            return super.mineBlock(stack, level, state, pos, owner);
        }

        private static boolean hasTags(ItemStack stack) {
            return stack.has(FmComponents.MORPH_STATE.get()) || stack.has(DataComponents.ENCHANTMENTS) || stack.has(DataComponents.CUSTOM_NAME);
        }
    }

    /** Ring of Nutrition: a plain ring curio; the food bonus lives in the shared tool events. */
    public static final class RingNutrition extends Item implements ICurioItem {
        public RingNutrition(Properties properties) {
            super(properties.stacksTo(1));
        }
    }

    /** Crystalwell: self-refilling scribing tools. Once spent, using it grants a few points of each primal. */
    public static final class Crystalwell extends Item {
        public Crystalwell(Properties properties) {
            super(properties.stacksTo(1).durability(100));
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            HostScribingServices scribing = HostAdapterRegistry.requireScribing();
            if (scribing.isNoResearchDifficulty() || stack.getDamageValue() < stack.getMaxDamage() - 1) {
                return InteractionResultHolder.pass(stack);
            }
            if (level.isClientSide()) {
                return InteractionResultHolder.sidedSuccess(stack, true);
            }
            if (!(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResultHolder.pass(stack);
            }
            for (ContentId aspect : scribing.primalAspectIds()) {
                scribing.addAspectPool(serverPlayer, aspect, 4 + level.getRandom().nextInt(4));
            }
            player.setItemInHand(hand, scribing.createSpentScribingToolsStack());
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), false);
        }
    }

    /** Primewell: scribing tools that never run dry. */
    public static final class Primewell extends Item {
        public Primewell(Properties properties) {
            super(properties.stacksTo(1).rarity(Rarity.EPIC));
        }

        @Override
        public boolean isBarVisible(ItemStack stack) {
            return false;
        }

        @Override
        public boolean isDamageable(ItemStack stack) {
            return false;
        }
    }

    /** Blink Focus: a Thaumaturge focus pre-inscribed with the {@code blink_focus} spell part. */
    public static final class BlinkFocus extends FocusItem {
        public BlinkFocus(Properties properties) {
            super(properties);
        }

        @Override
        public ItemStack getDefaultInstance() {
            ItemStack stack = super.getDefaultInstance();
            Spells.setSpell(stack, blinkSpell());
            return stack;
        }

        /** Crafted and traded stacks arrive blank; inscribe them the first time they are held. */
        @Override
        public void inventoryTick(ItemStack stack, Level level, Entity owner, int slot, boolean selected) {
            if (!level.isClientSide() && Spells.spellOf(stack) == null) {
                Spells.setSpell(stack, blinkSpell());
            }
        }

        @Override
        public void onCraftedBy(ItemStack stack, Level level, Player player) {
            Spells.setSpell(stack, blinkSpell());
        }
    }

    /** Collar of Pain: a vis amulet that can be fastened onto another player. */
    public static final class SubCollar extends Item implements ICurioItem {
        public SubCollar(Properties properties) {
            super(properties.stacksTo(1));
        }

        @Override
        public void curioTick(SlotContext slot, ItemStack stack) {
            if (TTItems.AMULET_VIS.get() instanceof AmuletVisItem amulet) {
                amulet.wornTick(stack, slot.entity());
            }
            if (slot.entity() instanceof Player wearer && !wearer.level().isClientSide() && wearer.tickCount % 10 == 0) {
                pourBank(stack, wearer);
            }
        }

        /** Moves banked collar vis (see {@link TtHostAdapter#addItemRealVis}) into a hotbar wand with room. */
        private static void pourBank(ItemStack collar, Player wearer) {
            CustomData data = collar.get(DataComponents.CUSTOM_DATA);
            if (data == null || !data.contains(TtHostAdapter.COLLAR_VIS)) {
                return;
            }
            CompoundTag bank = data.copyTag().getCompound(TtHostAdapter.COLLAR_VIS);
            boolean changed = false;
            for (String key : List.copyOf(bank.getAllKeys())) {
                int amount = bank.getInt(key);
                ResourceKey<IAspect> aspect = ResourceKey.create(IAspect.REGISTRY_KEY, ResourceLocation.parse(key));
                ItemStack wand = wandWithRoom(wearer, aspect);
                if (amount <= 0 || wand.isEmpty()) {
                    continue;
                }
                int moved = Math.min(amount, 100);
                int left = WandVisHelper.addRealVis(wand, aspect, moved, true);
                bank.putInt(key, amount - moved + left);
                if (bank.getInt(key) <= 0) {
                    bank.remove(key);
                }
                changed = true;
            }
            if (changed) {
                CustomData.update(DataComponents.CUSTOM_DATA, collar, tag -> {
                    if (bank.isEmpty()) {
                        tag.remove(TtHostAdapter.COLLAR_VIS);
                    } else {
                        tag.put(TtHostAdapter.COLLAR_VIS, bank);
                    }
                });
            }
        }

        /** The first hotbar wand with any room for the aspect (the host's finder asks for room for a whole vis). */
        private static ItemStack wandWithRoom(Player wearer, ResourceKey<IAspect> aspect) {
            for (int slot = 0; slot < 9; slot++) {
                ItemStack stack = wearer.getInventory().getItem(slot);
                if (stack.getItem() instanceof ItemWand && WandVisHelper.getVis(stack, aspect) < WandVisHelper.getMaxVis(stack)) {
                    return stack;
                }
            }
            return ItemStack.EMPTY;
        }

        @Override
        public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
            if (!(target instanceof ServerPlayer sub) || player.level().isClientSide()) {
                return InteractionResult.PASS;
            }
            if (!HostAdapterRegistry.requireAccessories().accessory(sub, 0).isEmpty()) {
                player.sendSystemMessage(Component.translatable("message.collar.alreadywearing", sub.getDisplayName()));
                return InteractionResult.FAIL;
            }
            ItemStack collar = stack.copyWithCount(1);
            collar.set(FmComponents.COLLAR_OWNER.get(), player.getDisplayName().getString());
            HostAdapterRegistry.requireAccessories().setAccessory(sub, 0, collar);
            stack.shrink(1);
            sub.sendSystemMessage(Component.translatable("message.collar.placescollar", player.getDisplayName()));
            player.sendSystemMessage(Component.translatable("message.collar.youplacecollar", sub.getDisplayName()));
            return InteractionResult.SUCCESS;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("item.thaumaturge.amulet_vis.text").withStyle(ChatFormatting.AQUA));
            String owner = stack.get(FmComponents.COLLAR_OWNER.get());
            if (owner != null && !owner.isEmpty()) {
                tooltip.add(Component.translatable("tooltip.collar.owner").append(" " + owner));
            }
        }
    }

    public static Item primordialPearl() {
        return TTItems.PRIMORDIAL_PEARL.get();
    }
}
