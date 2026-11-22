package dev.visfox.forbiddenreforged.integration.neovitae;

import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.api.soul.SyphonResult;
import com.breakinblocks.neovitae.common.item.BloodOrbItem;
import com.breakinblocks.neovitae.common.item.IBindable;
import com.leclowndu93150.thaumaturge.api.items.IWarpingGear;
import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import dev.visfox.forbiddenreforged.integration.runtime.HostScribingServices;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.SimpleTier;

/** The Blood Magic family's items (Forbidden Magic 0.575), on Neo Vitae. Only loaded when Neo Vitae is installed. */
public final class BloodItems {
    private BloodItems() {
    }

    private static void owner(ItemStack stack, List<Component> tooltip) {
        var binding = NvLp.binding(stack);
        if (binding != null) {
            tooltip.add(Component.translatable("tooltip.forbiddenmagic.currentowner", binding.name()));
        }
    }

    /** Bloody Scrivener's Tools: five uses, refilled from the owner's network at 25 LP a point. */
    public static class Bloodwell extends Item implements IBindable {
        public Bloodwell(Properties properties) {
            super(properties.stacksTo(1).durability(5));
        }

        @Override
        public boolean isRepairable(ItemStack stack) {
            return false;
        }

        @Override
        public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
            if (level.isClientSide() || !(entity instanceof Player player) || stack.getDamageValue() <= 0) {
                return;
            }
            if (player.getAbilities().instabuild) {
                stack.setDamageValue(0);
            } else if (NvLp.owner(stack) != null) {
                if (NvLp.trySyphon(NvLp.owner(stack), 25)) {
                    stack.setDamageValue(stack.getDamageValue() - 1);
                } else if (player.getHealth() > 6.0F) {
                    player.setHealth(player.getHealth() - 2.0F);
                    stack.setDamageValue(stack.getDamageValue() - 1);
                }
            }
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            NvLp.bindIfFree(player, player.getItemInHand(hand));
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            owner(stack, tooltip);
        }
    }

    /** Bound Scribing Tools: spent after 100 uses; then a right click pays 10,000 LP (or the health for it) for the pools. */
    public static class Boundwell extends Item implements IBindable {
        public static final int COST = 10000;

        public Boundwell(Properties properties) {
            super(properties.stacksTo(1).durability(100));
        }

        @Override
        public boolean isRepairable(ItemStack stack) {
            return false;
        }

        @Override
        public boolean isFoil(ItemStack stack) {
            return stack.getDamageValue() >= stack.getMaxDamage();
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getDamageValue() < stack.getMaxDamage()) {
                return InteractionResultHolder.pass(stack);
            }
            if (level.isClientSide() || !(player instanceof ServerPlayer server)) {
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
            }
            NvLp.bindIfFree(player, stack);
            if (!player.getAbilities().instabuild) {
                UUID owner = NvLp.owner(stack) != null ? NvLp.owner(stack) : player.getUUID();
                IAnima network = NvLp.network(owner);
                if (network == null) {
                    return InteractionResultHolder.fail(stack);
                }
                SyphonResult result = network.syphonAndDamage(player, AnimaTicket.create(COST));
                if (!result.success() || !(player.getHealth() > 0.0F)) {
                    return InteractionResultHolder.fail(stack);
                }
            }
            stack.setDamageValue(0);
            HostScribingServices scribing = HostAdapterRegistry.requireScribing();
            for (var aspect : scribing.primalAspectIds()) {
                scribing.addAspectPool(server, aspect, level.getRandom().nextInt(4) + 4);
            }
            return InteractionResultHolder.sidedSuccess(stack, false);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            owner(stack, tooltip);
        }
    }

    /**
     * Eldritch Blood Orb: a tier-6 orb (one above Neo Vitae's Divinus) holding 80,000,000 EV in the network. Its stats are
     * the data map entry written by gen_neovitae_data.py. Everything else is Neo Vitae's own orb behaviour.
     */
    public static class EldritchOrb extends BloodOrbItem implements IWarpingGear {
        @Override
        public int warp(ItemStack stack, LivingEntity wearer) {
            return 5;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("tooltip.forbiddenmagic.divineorb"));
            super.appendHoverText(stack, context, tooltip, flag);
        }
    }

    /** BLOODSUCKER: harvest 3, 700 uses, speed 10, damage bonus -3, enchantability 18. */
    public static final Tier BLOODSUCKER = new SimpleTier(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 700, 10.0F, -3.0F, 18, () -> Ingredient.EMPTY);

    /** Rapier of the Strix. */
    public static class BloodRapier extends SwordItem implements IWarpingGear {
        public BloodRapier(Properties properties) {
            super(BLOODSUCKER, properties.attributes(SwordItem.createAttributes(BLOODSUCKER, 3.0F, -1.8F)));
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker) {
            super.hurtEnemy(stack, victim, attacker);
            Vec3 motion = victim.getDeltaMovement();
            victim.setDeltaMovement(motion.x, motion.y * 0.8, motion.z);
            if (victim.invulnerableTime > 18) {
                victim.invulnerableTime -= 5;
            }
            if (!victim.level().isClientSide() && victim instanceof Player target) {
                int lp = NvLp.current(target.getUUID());
                int drain = Math.max(4000, lp / 4);
                NvLp.set(target.getUUID(), lp >= drain ? lp - drain : 0);
                victim.addEffect(new MobEffectInstance(NeoVitaeContent.BLOOD_SEAL, 1200));
            }
            return true;
        }

        @Override
        public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
            if (!level.isClientSide() && stack.isDamaged() && entity.tickCount % 20 == 0) {
                stack.setDamageValue(stack.getDamageValue() - 1);
            }
        }

        @Override
        public int warp(ItemStack stack, LivingEntity wearer) {
            return 2;
        }
    }

    /** Sword of the Dragonslayer. Right-click raises it as a guard against dragons (see {@link NeoVitaeEvents}). */
    public static class Dragonslayer extends SwordItem {
        public Dragonslayer(Properties properties) {
            super(Tiers.DIAMOND, properties.attributes(SwordItem.createAttributes(Tiers.DIAMOND, 3.0F, -2.4F)));
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker) {
            super.hurtEnemy(stack, victim, attacker);
            if (!victim.level().isClientSide() && DragonRules.isDragon(victim)) {
                var source = victim.level().damageSources().source(NeoVitaeContent.DRAGONSLAYER_DAMAGE, attacker);
                DragonRules.absoluteDamage(victim, source, Math.max(4.0F, victim.getMaxHealth() / 5.0F));
                if (victim instanceof Player) {
                    DragonRules.drainGear(victim, 20);
                }
                victim.addEffect(new MobEffectInstance(NeoVitaeContent.DRAGONWRACK, 300));
            }
            return true;
        }

        @Override
        public UseAnim getUseAnimation(ItemStack stack) {
            return UseAnim.BLOCK;
        }

        @Override
        public int getUseDuration(ItemStack stack, LivingEntity entity) {
            return 72000;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            return ItemUtils.startUsingInstantly(level, player, hand);
        }
    }
}
