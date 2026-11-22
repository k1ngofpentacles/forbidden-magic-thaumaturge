package dev.visfox.forbiddenreforged.integration.botania;

import com.leclowndu93150.thaumaturge.content.taint.flux.PhysicalFlux;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import velrondevs.botania.api.block_entity.GeneratingFlowerBlockEntity;
import velrondevs.botania.api.block_entity.RadiusDescriptor;

/**
 * Tainthistle (Forbidden Magic's {@code SubTileTainthistle}): every 80 ticks it drinks all flux goo and flux gas within
 * 4 blocks (a 9x9x9 cube), banking {@code 20 x depth} burn ticks (capped at 4000), and while burning it makes 3 mana
 * every second tick. No daylight or decay rule, as in the original.
 * <p>
 * Thaumaturge's flux blocks are {@link PhysicalFlux}: the depth is their 1 to 8 quanta (the original's block metadata
 * ran 0 to 7, so a shallow puddle now counts for 20 ticks instead of none). The cube is read with one block-state lookup
 * per cell, every 80 ticks, on the server only.
 */
public class TainthistleBlockEntity extends GeneratingFlowerBlockEntity {
    public static final int RANGE = 4;
    public static final int MAX_BURN = 4000;
    private static final int SCAN_INTERVAL = 80;
    private static final int COLOR = 0x4D00FF;
    private static final String TAG_BURN_TIME = "burnTime";

    private int burnTime = 0;

    public TainthistleBlockEntity(BlockPos pos, BlockState state) {
        super(BotaniaFlowers.TAINTHISTLE_BE.get(), pos, state);
    }

    @Override
    public void tickFlower() {
        super.tickFlower();
        if (getLevel().isClientSide) {
            if (burnTime > 0 && getLevel().random.nextInt(8) == 0) {
                emitParticle(ParticleTypes.WITCH, 0.4 + Math.random() * 0.2, 0.6, 0.4 + Math.random() * 0.2, 0.0, 0.02, 0.0);
            }
            if (burnTime > 0) {
                burnTime--;
            }
            return;
        }

        if (ticksExisted % SCAN_INTERVAL == 0 && drinkFlux((ServerLevel) getLevel())) {
            sync();
        }
        if (burnTime > 0) {
            burnTime--;
            if (ticksExisted % 2 == 0) {
                addMana(3);
            }
        }
    }

    private boolean drinkFlux(ServerLevel level) {
        BlockPos centre = getEffectivePos();
        boolean drank = false;
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-RANGE, -RANGE, -RANGE), centre.offset(RANGE, RANGE, RANGE))) {
            if (!level.hasChunkAt(pos) || !PhysicalFlux.isPhysicalFlux(level.getBlockState(pos))) {
                continue;
            }
            int removed = PhysicalFlux.reduce(level, pos, PhysicalFlux.MAX_QUANTA);
            if (removed > 0) {
                drank = true;
                burnTime = Math.min(burnTime + removed * 20, MAX_BURN);
            }
        }
        if (drank) {
            level.playSound(null, getBlockPos(), SoundEvents.GENERIC_DRINK, SoundSource.BLOCKS, 0.05F, 0.5F + level.random.nextFloat() * 0.5F);
        }
        return drank;
    }

    @Override
    public int getMaxMana() {
        return 150;
    }

    @Override
    public int getColor() {
        return COLOR;
    }

    @Override
    public RadiusDescriptor getRadius() {
        return RadiusDescriptor.Rectangle.square(getEffectivePos(), RANGE);
    }

    @Override
    public void writeToPacketNBT(CompoundTag cmp, HolderLookup.Provider registries) {
        super.writeToPacketNBT(cmp, registries);
        cmp.putInt(TAG_BURN_TIME, burnTime);
    }

    @Override
    public void readFromPacketNBT(CompoundTag cmp, HolderLookup.Provider registries) {
        super.readFromPacketNBT(cmp, registries);
        burnTime = cmp.getInt(TAG_BURN_TIME);
    }
}
