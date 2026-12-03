package dev.visfox.forbiddenreforged.integration.botania;

import dev.visfox.forbiddenreforged.ForbiddenMagic;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import velrondevs.botania.api.block_entity.SpecialFlowerBlockEntity;
import velrondevs.botania.common.item.block.SpecialFlowerBlockItem;
import velrondevs.botania.xplat.XplatAbstractions;

/**
 * Forbidden Magic's three Botania functional and generating flowers, registered the way Botania Revived registers its own
 * add-on flowers (see its Asgard module): a flower block, its item and one block entity type. Only loaded when Botania
 * is present ({@code ForbiddenMagic} checks), and ordered after it in {@code neoforge.mods.toml}.
 * <p>
 * Euclidaisy, Whisperweed and Tainthistle. The floating and potted variants live in Interstice
 * ({@code interstice:floating_<f>}, {@code interstice:potted_<f>}); it adds the floating blocks to these block entity
 * types with {@code BlockEntityTypeAddBlocksEvent}. The Bloodthorn is {@link BloodthornFlower}.
 */
public final class BotaniaFlowers {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ForbiddenMagic.MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ForbiddenMagic.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ForbiddenMagic.MODID);

    // Block entity types are declared first: the blocks' suppliers read them lazily.
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EuclidaisyBlockEntity>> EUCLIDAISY_BE =
            BLOCK_ENTITIES.register("euclidaisy", () -> XplatAbstractions.INSTANCE.createBlockEntityType(
                    EuclidaisyBlockEntity::new, Flower.EUCLIDAISY.block.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WhisperweedBlockEntity>> WHISPERWEED_BE =
            BLOCK_ENTITIES.register("whisperweed", () -> XplatAbstractions.INSTANCE.createBlockEntityType(
                    WhisperweedBlockEntity::new, Flower.WHISPERWEED.block.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TainthistleBlockEntity>> TAINTHISTLE_BE =
            BLOCK_ENTITIES.register("tainthistle", () -> XplatAbstractions.INSTANCE.createBlockEntityType(
                    TainthistleBlockEntity::new, Flower.TAINTHISTLE.block.get()));

    /** One flower: its block and block item. */
    public static final class Flower {
        public static final Flower EUCLIDAISY = new Flower("euclidaisy", MobEffects.NIGHT_VISION, 120, () -> BotaniaFlowers.EUCLIDAISY_BE.get());
        public static final Flower WHISPERWEED = new Flower("whisperweed", MobEffects.CONFUSION, 120, () -> BotaniaFlowers.WHISPERWEED_BE.get());
        public static final Flower TAINTHISTLE = new Flower("tainthistle", MobEffects.POISON, 20, () -> BotaniaFlowers.TAINTHISTLE_BE.get());

        public final DeferredBlock<Block> block;
        public final DeferredItem<Item> item;

        private Flower(String name, Holder<MobEffect> stew, int stewSeconds,
                Supplier<? extends BlockEntityType<? extends SpecialFlowerBlockEntity>> type) {
            Supplier<BlockEntityType<? extends SpecialFlowerBlockEntity>> beType = type::get;
            this.block = BLOCKS.register(name, () -> XplatAbstractions.INSTANCE.createSpecialFlowerBlock(
                    stew, stewSeconds, BlockBehaviour.Properties.ofFullCopy(Blocks.POPPY), beType));
            this.item = ITEMS.register(name, () -> new SpecialFlowerBlockItem(this.block.get(), new Item.Properties()));
        }
    }

    private BotaniaFlowers() {
    }

    public static void register(IEventBus modBus) {
        Flower.EUCLIDAISY.getClass();   // touch the flowers so their registrations are queued before the registers are bound
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
    }

    /** The flower items for the creative tab. */
    public static void addCreativeContent(List<ItemStack> stacks) {
        for (Flower flower : List.of(Flower.EUCLIDAISY, Flower.WHISPERWEED, Flower.TAINTHISTLE)) {
            stacks.add(new ItemStack((ItemLike) flower.item.get()));
        }
    }
}
