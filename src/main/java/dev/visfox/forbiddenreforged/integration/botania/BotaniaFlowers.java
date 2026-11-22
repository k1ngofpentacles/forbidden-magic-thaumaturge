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
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import velrondevs.botania.api.block_entity.SpecialFlowerBlockEntity;
import velrondevs.botania.common.block.FloatingSpecialFlowerBlock;
import velrondevs.botania.common.item.block.SpecialFlowerBlockItem;
import velrondevs.botania.xplat.XplatAbstractions;

/**
 * Forbidden Magic's three Botania functional and generating flowers, registered the way Botania Revived registers its own
 * add-on flowers (see its Asgard module): a flower block, a floating variant, a flower pot, and one block entity type
 * shared by the first two. Only loaded when Botania is present ({@code ForbiddenMagic} checks), and ordered after it in
 * {@code neoforge.mods.toml}.
 * <p>
 * Euclidaisy, Whisperweed and Tainthistle. The Bloodthorn is not ported: its original recipe is a Blood Magic altar
 * recipe (LP), and the Blood Magic family is undecided.
 */
public final class BotaniaFlowers {
    /** Same as Botania's own floating flower blocks. */
    private static final BlockBehaviour.Properties FLOATING_PROPS = BlockBehaviour.Properties.of()
            .mapColor(MapColor.PLANT).strength(0.5F).sound(SoundType.GRAVEL).lightLevel(s -> 15);

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ForbiddenMagic.MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ForbiddenMagic.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ForbiddenMagic.MODID);

    // Block entity types are declared first: the blocks' suppliers read them lazily.
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EuclidaisyBlockEntity>> EUCLIDAISY_BE =
            BLOCK_ENTITIES.register("euclidaisy", () -> XplatAbstractions.INSTANCE.createBlockEntityType(
                    EuclidaisyBlockEntity::new, Flower.EUCLIDAISY.block.get(), Flower.EUCLIDAISY.floating.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WhisperweedBlockEntity>> WHISPERWEED_BE =
            BLOCK_ENTITIES.register("whisperweed", () -> XplatAbstractions.INSTANCE.createBlockEntityType(
                    WhisperweedBlockEntity::new, Flower.WHISPERWEED.block.get(), Flower.WHISPERWEED.floating.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TainthistleBlockEntity>> TAINTHISTLE_BE =
            BLOCK_ENTITIES.register("tainthistle", () -> XplatAbstractions.INSTANCE.createBlockEntityType(
                    TainthistleBlockEntity::new, Flower.TAINTHISTLE.block.get(), Flower.TAINTHISTLE.floating.get()));

    /** One flower: its block, floating block, pot and the two block items. */
    public static final class Flower {
        public static final Flower EUCLIDAISY = new Flower("euclidaisy", MobEffects.NIGHT_VISION, 120, () -> BotaniaFlowers.EUCLIDAISY_BE.get());
        public static final Flower WHISPERWEED = new Flower("whisperweed", MobEffects.CONFUSION, 120, () -> BotaniaFlowers.WHISPERWEED_BE.get());
        public static final Flower TAINTHISTLE = new Flower("tainthistle", MobEffects.POISON, 20, () -> BotaniaFlowers.TAINTHISTLE_BE.get());

        public final DeferredBlock<Block> block;
        public final DeferredBlock<Block> floating;
        public final DeferredBlock<Block> potted;
        public final DeferredItem<Item> item;
        public final DeferredItem<Item> floatingItem;

        private Flower(String name, Holder<MobEffect> stew, int stewSeconds,
                Supplier<? extends BlockEntityType<? extends SpecialFlowerBlockEntity>> type) {
            Supplier<BlockEntityType<? extends SpecialFlowerBlockEntity>> beType = type::get;
            this.block = BLOCKS.register(name, () -> XplatAbstractions.INSTANCE.createSpecialFlowerBlock(
                    stew, stewSeconds, BlockBehaviour.Properties.ofFullCopy(Blocks.POPPY), beType));
            this.floating = BLOCKS.register("floating_" + name, () -> new FloatingSpecialFlowerBlock(FLOATING_PROPS, beType));
            this.potted = BLOCKS.register("potted_" + name, () -> new FlowerPotBlock(this.block.get(),
                    BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.DESTROY)));
            this.item = ITEMS.register(name, () -> new SpecialFlowerBlockItem(this.block.get(), new Item.Properties()));
            this.floatingItem = ITEMS.register("floating_" + name, () -> new SpecialFlowerBlockItem(this.floating.get(), new Item.Properties()));
        }

        private void registerPot() {
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(this.block.getId(), this.potted);
        }
    }

    private BotaniaFlowers() {
    }

    public static void register(IEventBus modBus) {
        Flower.EUCLIDAISY.getClass();   // touch the flowers so their registrations are queued before the registers are bound
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(() -> {
            Flower.EUCLIDAISY.registerPot();
            Flower.WHISPERWEED.registerPot();
            Flower.TAINTHISTLE.registerPot();
        }));
    }

    /** The flower items for the creative tab. */
    public static void addCreativeContent(List<ItemStack> stacks) {
        for (Flower flower : List.of(Flower.EUCLIDAISY, Flower.WHISPERWEED, Flower.TAINTHISTLE)) {
            stacks.add(new ItemStack((ItemLike) flower.item.get()));
            stacks.add(new ItemStack((ItemLike) flower.floatingItem.get()));
        }
    }
}
