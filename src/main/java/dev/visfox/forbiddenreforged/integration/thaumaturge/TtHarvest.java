package dev.visfox.forbiddenreforged.integration.thaumaturge;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * The Impact enchantment's 3x3 break, across the face the player is mining (the original's
 * {@code ItemMorphPickaxe/ItemMorphShovel.onBlockDestroyed}). Durability follows the original: one point for every block
 * of the 3x3 the tool harvests, the centre included, on top of the centre's normal break charge (the caller's
 * {@code super.mineBlock}). The loop stops as soon as the tool breaks.
 */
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
                    if (tool.isEmpty()) {
                        return;
                    }
                    if (a == 0 && b == 0) {
                        // The original's loop also visits the centre (still standing then) and charges it.
                        tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                        continue;
                    }
                    BlockPos pos = switch (face.getAxis()) {
                        case X -> origin.offset(0, a, b);
                        case Y -> origin.offset(a, 0, b);
                        case Z -> origin.offset(a, b, 0);
                    };
                    BlockState state = level.getBlockState(pos);
                    if (!state.isAir() && state.getDestroySpeed(level, pos) >= 0.0F && correctTool.test(state)
                            && player.gameMode.destroyBlock(pos)) {
                        tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                    }
                }
            }
        } finally {
            harvesting = false;
        }
    }
}
