package dev.visfox.forbiddenreforged.integration.botania;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.content.wands.WandVisHelper;
import com.leclowndu93150.thaumaturge.registry.TTWandParts;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import velrondevs.botania.api.mana.ManaItemHandler;

/**
 * The livingwood and dreamwood rods' mana-to-vis conversion (Forbidden Magic's {@code YandereWandUpdate}): every two
 * seconds, while the wand is on the hotbar, each primal that isn't full takes up to one vis, paid from the mana
 * tablets, rings and other mana items the player carries, at {@link #MANA_PER_CENTIVIS} mana per centivis (one less
 * point with a manasteel or elementium cap).
 * <p>
 * Only loaded when Botania (Botania Revived) is installed: the rods that call it are only registered then.
 */
public final class BotaniaMana {
    /** Forbidden Magic's {@code Config.manavis} default: mana per 0.01 vis. */
    public static final int MANA_PER_CENTIVIS = 8;
    private static final int PERIOD = 40;
    private static final int PER_TICK = 100;

    private BotaniaMana() {
    }

    public static void refillOnHotbar(ItemStack wand, Player player) {
        if (player.tickCount % PERIOD == 0 && onHotbar(wand, player)) {
            refill(wand, player, costFor(wand));
        }
    }

    /** One refill pass at {@code manaPerCentivis}; callers handle the period. Also used by Thaumic Concilium's bracelets. */
    public static void refill(ItemStack wand, Player player, int manaPerCentivis) {
        int max = WandVisHelper.getMaxVis(wand);
        for (ResourceKey<IAspect> primal : TTAspects.PRIMALS) {
            int deficit = Math.min(PER_TICK, max - WandVisHelper.getVis(wand, primal));
            if (deficit > 0 && ManaItemHandler.instance().requestManaExact(wand, player, manaPerCentivis * deficit, true)) {
                WandVisHelper.addRealVis(wand, primal, deficit, true);
            }
        }
    }

    /** Manasteel and elementium caps make the conversion cheaper. */
    public static int costFor(ItemStack wand) {
        ResourceLocation cap = TTWandParts.caps().getKey(WandVisHelper.getParts(wand).cap());
        boolean botanical = cap != null && "forbiddenmagic".equals(cap.getNamespace())
                && ("manasteel".equals(cap.getPath()) || "elementium".equals(cap.getPath()));
        return Math.max(0, botanical ? MANA_PER_CENTIVIS - 2 : MANA_PER_CENTIVIS);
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
