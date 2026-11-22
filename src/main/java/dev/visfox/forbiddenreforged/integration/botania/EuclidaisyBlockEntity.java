package dev.visfox.forbiddenreforged.integration.botania;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import velrondevs.botania.api.block_entity.FunctionalFlowerBlockEntity;
import velrondevs.botania.api.block_entity.RadiusDescriptor;

/**
 * Euclidaisy (Forbidden Magic's {@code SubTileEuclidaisy}): with 9000 mana stored, every 400 ticks it rips open a tiny
 * rift and drops a wisp of essence, then loses the 9000 mana. A redstone signal stops it. 40% of the time the aspect is
 * Auram, otherwise any aspect at random.
 * <p>
 * The original dropped a Thaumcraft Wisp Essence with 2 of the aspect. Thaumaturge has no such item, so the drop is two
 * essentia crystals of the aspect, the nearest aspect-carrying item (crystals hold one point each).
 */
public class EuclidaisyBlockEntity extends FunctionalFlowerBlockEntity {
    public static final int COST = 9000;
    private static final int INTERVAL = 400;
    private static final int COLOR = 0xFF8CFF;

    public EuclidaisyBlockEntity(BlockPos pos, BlockState state) {
        super(BotaniaFlowers.EUCLIDAISY_BE.get(), pos, state);
    }

    @Override
    public void tickFlower() {
        super.tickFlower();
        if (getLevel().isClientSide || redstoneSignal > 0 || ticksExisted % INTERVAL != 0 || getMana() < COST) {
            return;
        }
        ServerLevel level = (ServerLevel) getLevel();
        BlockPos pos = getBlockPos();
        level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 14, 0.3, 0.3, 0.3, 0.05);

        Holder<IAspect> aspect = level.random.nextInt(10) < 4 ? FlowerAspects.auram(level) : FlowerAspects.any(level, level.random);
        ItemStack crystals = new ItemStack(TTItems.ESSENTIA_CRYSTAL.get(), 2);
        crystals.set(TTDataComponents.CRYSTAL_ASPECT.get(), new AspectInstance(aspect, 1));
        Block.popResource(level, pos, crystals);
        addMana(-COST);
        sync();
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
        return null;
    }
}
