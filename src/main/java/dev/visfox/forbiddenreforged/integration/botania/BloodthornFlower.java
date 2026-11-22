package dev.visfox.forbiddenreforged.integration.botania;

import dev.visfox.forbiddenreforged.ForbiddenMagic;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import velrondevs.botania.api.block_entity.FunctionalFlowerBlockEntity;
import velrondevs.botania.api.block_entity.RadiusDescriptor;
import velrondevs.botania.api.block_entity.SpecialFlowerBlockEntity;
import velrondevs.botania.common.block.FloatingSpecialFlowerBlock;
import velrondevs.botania.common.item.block.SpecialFlowerBlockItem;
import velrondevs.botania.xplat.XplatAbstractions;

/**
 * The Bloodthorn (Forbidden Magic's {@code SubTileBloodthorn}): a red mystical flower steeped in blood. It costs 40 mana
 * to give Weakness III for three seconds to a living thing within 6 blocks that is not a player and not already weak;
 * it holds 360 mana, a redstone signal stops it. Its recipe is an Ara Vitae (Blood Altar) recipe, so it is registered
 * only when Botania and Neo Vitae are both loaded ({@code ForbiddenMagic} checks); it touches no Neo Vitae class
 * itself, the recipe is data ({@code tools/gen_neovitae_data.py}).
 * <p>
 * The original checked every tick; this checks every 5 ticks, so a flower with mana still weakens a new arrival within a quarter of a second.
 */
public final class BloodthornFlower {
    public static final int RANGE = 6;
    public static final int COST = 40;
    public static final int MAX_MANA = 360;
    private static final int COLOR = 0x7D0600;
    private static final int PERIOD = 5;

    private static final BlockBehaviour.Properties FLOATING_PROPS = BlockBehaviour.Properties.of()
            .mapColor(MapColor.PLANT).strength(0.5F).sound(SoundType.GRAVEL).lightLevel(s -> 15);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ForbiddenMagic.MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ForbiddenMagic.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ForbiddenMagic.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BloodthornBlockEntity>> BE =
            BLOCK_ENTITIES.register("bloodthorn", () -> XplatAbstractions.INSTANCE.createBlockEntityType(
                    BloodthornBlockEntity::new, BloodthornFlower.BLOCK.get(), BloodthornFlower.FLOATING.get()));
    private static final Supplier<BlockEntityType<? extends SpecialFlowerBlockEntity>> BE_TYPE = BE::get;

    public static final DeferredBlock<Block> BLOCK = BLOCKS.register("bloodthorn", () -> XplatAbstractions.INSTANCE.createSpecialFlowerBlock(
            MobEffects.WEAKNESS, 10, BlockBehaviour.Properties.ofFullCopy(Blocks.POPPY), BE_TYPE));
    public static final DeferredBlock<Block> FLOATING = BLOCKS.register("floating_bloodthorn",
            () -> new FloatingSpecialFlowerBlock(FLOATING_PROPS, BE_TYPE));
    public static final DeferredBlock<Block> POTTED = BLOCKS.register("potted_bloodthorn", () -> new FlowerPotBlock(BLOCK.get(),
            BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredItem<Item> ITEM = ITEMS.register("bloodthorn", () -> new SpecialFlowerBlockItem(BLOCK.get(), new Item.Properties()));
    public static final DeferredItem<Item> FLOATING_ITEM = ITEMS.register("floating_bloodthorn",
            () -> new SpecialFlowerBlockItem(FLOATING.get(), new Item.Properties()));

    private BloodthornFlower() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(
                () -> ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(BLOCK.getId(), POTTED)));
    }

    public static void addCreativeContent(java.util.List<ItemStack> stacks) {
        stacks.add(new ItemStack(ITEM.get()));
        stacks.add(new ItemStack(FLOATING_ITEM.get()));
    }

    public static class BloodthornBlockEntity extends FunctionalFlowerBlockEntity {
        public BloodthornBlockEntity(BlockPos pos, BlockState state) {
            super(BE.get(), pos, state);
        }

        @Override
        public void tickFlower() {
            super.tickFlower();
            if (getLevel().isClientSide || redstoneSignal > 0 || ticksExisted % PERIOD != 0 || getMana() < COST) {
                return;
            }
            AABB box = new AABB(getEffectivePos()).inflate(RANGE);
            for (LivingEntity entity : getLevel().getEntitiesOfClass(LivingEntity.class, box)) {
                if (!(entity instanceof Player) && !entity.hasEffect(MobEffects.WEAKNESS) && getMana() >= COST) {
                    entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 2));
                    addMana(-COST);
                }
            }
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
            return MAX_MANA;
        }

        @Override
        public RadiusDescriptor getRadius() {
            return RadiusDescriptor.Rectangle.square(getEffectivePos(), RANGE);
        }
    }
}
