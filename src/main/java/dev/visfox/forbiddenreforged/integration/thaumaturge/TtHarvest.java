package dev.visfox.forbiddenreforged.integration.thaumaturge;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** The Impact enchantment's 3x3 break, across the face the player is mining (TC4's {@code ToolHarvest.breakArea}). */
public final class TtHarvest {
    private static boolean harvesting;

    private TtHarvest() {
    }

    public static boolean isHarvesting() {
        return harvesting;
    }

    public static void breakArea(ItemStack tool, ServerLevel level, ServerPlayer player, BlockPos origin, Predicate<BlockState> correctTool) {
        HitResult hit = player.pick(player.blockInteractionRange(), 0.0F, false);
        Direction face = hit instanceof BlockHitResult block ? block.getDirection() : Direction.UP;
        harvesting = true;
        try {
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    if (a == 0 && b == 0) {
                        continue;
                    }
                    BlockPos pos = switch (face.getAxis()) {
                        case X -> origin.offset(0, a, b);
                        case Y -> origin.offset(a, 0, b);
                        case Z -> origin.offset(a, b, 0);
                    };
                    BlockState state = level.getBlockState(pos);
                    if (!state.isAir() && state.getDestroySpeed(level, pos) >= 0.0F && correctTool.test(state) && !tool.isEmpty()) {
                        player.gameMode.destroyBlock(pos);
                    }
                }
            }
        } finally {
            harvesting = false;
        }
    }
}
