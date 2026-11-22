package dev.visfox.forbiddenreforged.integration.botania;

import com.leclowndu93150.thaumaturge.api.warp.WarpHelper;
import com.leclowndu93150.thaumaturge.api.warp.WarpType;
import com.leclowndu93150.thaumaturge.content.research.pool.AspectPools;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import velrondevs.botania.api.block_entity.FunctionalFlowerBlockEntity;
import velrondevs.botania.api.block_entity.RadiusDescriptor;

/**
 * Whisperweed (Forbidden Magic's {@code SubTileWhisperweed}): with 6000 mana stored, every 300 ticks it whispers one to
 * three aspect points into a random player within 3 blocks (23 in 25 a primal, otherwise a compound), and 1 time in 5
 * adds one to three more and 1 to 5 temporary warp. The 6000 mana is only spent when a player is in range. A redstone
 * signal stops it.
 * <p>
 * "Aspect pool" is TC4's research-point store; Thaumaturge's equivalent is {@link AspectPools}, and TC4's temporary warp
 * is {@link WarpType#TEMPORARY}.
 */
public class WhisperweedBlockEntity extends FunctionalFlowerBlockEntity {
    public static final int COST = 6000;
    public static final int RANGE = 3;
    private static final int INTERVAL = 300;
    private static final int COLOR = 0x745380;

    public WhisperweedBlockEntity(BlockPos pos, BlockState state) {
        super(BotaniaFlowers.WHISPERWEED_BE.get(), pos, state);
    }

    @Override
    public void tickFlower() {
        super.tickFlower();
        if (getLevel().isClientSide || redstoneSignal > 0 || ticksExisted % INTERVAL != 0 || getMana() < COST) {
            return;
        }
        ServerLevel level = (ServerLevel) getLevel();
        List<ServerPlayer> players = level.getEntitiesOfClass(ServerPlayer.class, new AABB(getEffectivePos()).inflate(RANGE));
        if (players.isEmpty()) {
            return;
        }
        RandomSource random = level.random;
        ServerPlayer player = players.get(random.nextInt(players.size()));
        int amount = 1 + random.nextInt(3);
        if (random.nextInt(10) < 2) {
            amount += 1 + random.nextInt(3);
            WarpHelper.addWarp(player, 1 + random.nextInt(5), WarpType.TEMPORARY);
        }
        for (int i = 0; i < amount; i++) {
            var aspect = random.nextInt(25) > 2 ? FlowerAspects.primal(level, random) : FlowerAspects.compound(level, random);
            AspectPools.grant(player, aspect, 1);
        }
        addMana(-COST);
    }

    @Override
    public boolean acceptsRedstone() {
        return true;
    }

    @Override
    public int getColor() {
        return COLOR;
    }

    @Override
    public int getMaxMana() {
        return COST;
    }

    @Override
    public RadiusDescriptor getRadius() {
        return RadiusDescriptor.Rectangle.square(getEffectivePos(), RANGE);
    }
}
