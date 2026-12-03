package dev.visfox.forbiddenreforged.integration.neovitae;

import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.common.datacomponent.Binding;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Forwarder to Castle Lib's {@code dev.movingcastle.castlelib.shared.neovitae.NvLp}, which now holds the one copy.
 * Kept for Thaumic Concilium until its import switch (queue lq-121); delete then.
 * <p>
 * Only loaded when Neo Vitae is installed.
 */
@Deprecated
public final class NvLp {
    /** Forbidden Magic's {@code Config.bloodvis} default: LP for 0.01 vis. */
    public static final int LP_PER_CENTIVIS = dev.movingcastle.castlelib.shared.neovitae.NvLp.LP_PER_CENTIVIS;

    private NvLp() {
    }

    @Nullable
    public static IAnima network(@Nullable UUID owner) {
        return dev.movingcastle.castlelib.shared.neovitae.NvLp.network(owner);
    }

    @Nullable
    public static Binding binding(ItemStack stack) {
        return dev.movingcastle.castlelib.shared.neovitae.NvLp.binding(stack);
    }

    @Nullable
    public static UUID owner(ItemStack stack) {
        return dev.movingcastle.castlelib.shared.neovitae.NvLp.owner(stack);
    }

    public static int current(@Nullable UUID owner) {
        return dev.movingcastle.castlelib.shared.neovitae.NvLp.current(owner);
    }

    public static boolean trySyphon(@Nullable UUID owner, int amount) {
        return dev.movingcastle.castlelib.shared.neovitae.NvLp.trySyphon(owner, amount);
    }

    public static boolean set(@Nullable UUID owner, int value) {
        return dev.movingcastle.castlelib.shared.neovitae.NvLp.set(owner, value);
    }

    public static boolean bindIfFree(Player player, ItemStack stack) {
        return dev.movingcastle.castlelib.shared.neovitae.NvLp.bindIfFree(player, stack);
    }
}
