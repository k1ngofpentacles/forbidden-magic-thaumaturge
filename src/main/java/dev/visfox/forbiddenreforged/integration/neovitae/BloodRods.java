package dev.visfox.forbiddenreforged.integration.neovitae;

import dev.movingcastle.castlelib.shared.neovitae.NvLp;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import com.leclowndu93150.thaumaturge.content.wands.WandVisHelper;
import com.leclowndu93150.thaumaturge.registry.TTWandParts;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The blood rod and blood staff core's vis refill ({@code BloodWandUpdate}, {@code BloodStaffUpdate}). Each pass, every
 * primal that isn't full takes up to one vis (100 centivis), paid from the wand owner's soul network at
 * {@link NvLp#LP_PER_CENTIVIS} per centivis (one less with the alchemical cap). A network that can't pay falls back on the
 * carrier's health: the wand costs 3 hearts of health per primal and stops only when the carrier is at 3 hearts, the
 * staff takes 1.5 hearts and kills a carrier at 3 health points or fewer. Creative players refill for free.
 * <p>
 * Only loaded when Neo Vitae is installed: the rods that call it are only registered then.
 */
public final class BloodRods {
    /** Wand: every five seconds, anywhere in the inventory. */
    public static final int WAND_PERIOD = 100;
    /** Staff: four times as often, on the hotbar only. */
    public static final int STAFF_PERIOD = 25;
    /** Centivis added per payment (TC4's {@code addVis(..., 1, true)}). */
    public static final int VIS_STEP = 100;

    private BloodRods() {
    }

    public static void wandUpdate(ItemStack wand, Player player) {
        if (!player.level().isClientSide() && player.tickCount % WAND_PERIOD == 0) {
            NvLp.bindIfFree(player, wand);
            refill(wand, player, false);
        }
    }

    public static void staffUpdate(ItemStack wand, Player player) {
        if (!player.level().isClientSide() && player.tickCount % STAFF_PERIOD == 0 && onHotbar(wand, player)) {
            NvLp.bindIfFree(player, wand);
            refill(wand, player, true);
        }
    }

    /** One refill pass; callers handle the period. Returns the centivis added in total. */
    public static int refill(ItemStack wand, Player player, boolean staff) {
        int cost = Math.max(0, NvLp.LP_PER_CENTIVIS - (hasAlchemicalCap(wand) ? 1 : 0));
        UUID owner = NvLp.owner(wand);
        int max = WandVisHelper.getMaxVis(wand);
        int added = 0;
        for (ResourceKey<IAspect> primal : TTAspects.PRIMALS) {
            int deficit = max - WandVisHelper.getVis(wand, primal);
            if (deficit <= 0) {
                continue;
            }
            deficit = Math.min(deficit, 100);
            if (player.getAbilities().instabuild || cost * deficit > 0 && NvLp.trySyphon(owner, cost * deficit)) {
                added += VIS_STEP - WandVisHelper.addRealVis(wand, primal, VIS_STEP, true);
            } else if (syphonHealth(player, staff)) {
                added += VIS_STEP - WandVisHelper.addRealVis(wand, primal, VIS_STEP, true);
                return added;
            } else {
                return added;
            }
        }
        return added;
    }

    /** True when the carrier paid (or died paying, for the staff). */
    private static boolean syphonHealth(Player player, boolean staff) {
        float health = player.getHealth();
        if (health > (staff ? 3.0F : 6.0F)) {
            player.setHealth(health - 3.0F);
            return true;
        }
        if (staff && health > 0.0F) {
            DamageSource blooderp = player.level().damageSources().source(NeoVitaeContent.BLOODERP_DAMAGE);
            player.hurt(blooderp, health + player.getAbsorptionAmount());
            return true;
        }
        return false;
    }

    public static boolean hasAlchemicalCap(ItemStack wand) {
        ResourceLocation cap = TTWandParts.caps().getKey(WandVisHelper.getParts(wand).cap());
        return cap != null && "forbiddenmagic".equals(cap.getNamespace()) && "alchemical".equals(cap.getPath());
    }

    /** The path of the wand's rod ("blood", "blood_staff", "tainted"...), or null when it isn't one of ours. */
    @Nullable
    public static String forbiddenRod(ItemStack stack) {
        if (!(stack.getItem() instanceof ItemWand)) {
            return null;
        }
        ResourceLocation rod = TTWandParts.rods().getKey(WandVisHelper.getParts(stack).rod());
        return rod != null && "forbiddenmagic".equals(rod.getNamespace()) ? rod.getPath() : null;
    }

    private static boolean onHotbar(ItemStack wand, Player player) {
        for (int slot = 0; slot < 9; slot++) {
            if (player.getInventory().getItem(slot) == wand) {
                return true;
            }
        }
        return false;
    }
}
