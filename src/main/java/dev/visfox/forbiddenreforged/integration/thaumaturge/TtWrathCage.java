package dev.visfox.forbiddenreforged.integration.thaumaturge;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaAccess;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaPull;
import com.leclowndu93150.thaumaturge.api.essentia.IEssentiaConduit;
import dev.visfox.forbiddenreforged.FmBlockEntities;
import dev.visfox.forbiddenreforged.FmConfig;
import dev.visfox.forbiddenreforged.FmSpawnerMobs;
import dev.visfox.forbiddenreforged.WrathCageBlock;
import dev.visfox.forbiddenreforged.core.aspect.ForbiddenMagicAspectCatalog;
import dev.visfox.forbiddenreforged.core.block.WrathCageSpawnBehavior;
import dev.visfox.forbiddenreforged.core.block.WrathCageState;
import dev.visfox.forbiddenreforged.core.block.WrathCageStorage;
import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Wrath Cage on Thaumaturge: a three-channel essentia sink (the imprinted mob's aspect, Ira and Desidia) that
 * fuels a spawner. It pulls from adjacent essentia outputs itself, as the original did, and also exposes a Thaumaturge
 * conduit so tubes can push into it. Storage, routing and spawning rules are the shared core's.
 */
public final class TtWrathCage extends BlockEntity implements IEssentiaConduit {
    private static final int SUCTION = 128;
    private final WrathCageState cageState = new WrathCageState();

    public TtWrathCage(BlockPos pos, BlockState state) {
        super(FmBlockEntities.WRATH_CAGE.get(), pos, state);
    }

    @Nullable
    public String getMobId() {
        return this.cageState.mobId();
    }

    public void setMobId(@Nullable String mobId) {
        this.cageState.setMobId(mobId);
        this.sync();
    }

    public void cycleMode() {
        this.cageState.storage().cycleMode();
        this.sync();
    }

    private void sync() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TtWrathCage cage) {
        // An empty cage sleeps: no redstone, essentia or spawn lookups until a mob crystal attunes it (the original's
        // updateSpawner and drawEssentia both do nothing without a mob either).
        if (cage.cageState.mobId() == null || level.isClientSide() || !FmConfig.wrathCage()) {
            return;
        }
        int cost = FmConfig.wrathCost();
        if (cost > 0 && cage.cageState.mobId() != null && cage.cageState.storage().hasRoom()) {
            cage.drawEssentia(level, pos);
        }
        boolean powered = level.hasNeighborSignal(pos);
        if (cage.cageState.canSpawn(powered, cost)) {
            if (cost > 0 && cage.cageState.fuel() <= 0 && cage.cageState.loadFuel(cost, FmConfig.wrathEff())) {
                cage.sync();
            }
            if ((cage.cageState.fuel() > 0 || cost <= 0) && !cage.cageState.advanceSpawnDelay() && level instanceof ServerLevel server) {
                WrathCageSpawnBehavior.spawnRound(server, pos, cage.cageState, cost);
            }
        }
    }

    // ---------------------------------------------------------------- channels

    private ContentId mobAspectId() {
        ContentId aspect = FmSpawnerMobs.aspectId(this.cageState.mobId());
        return aspect == null ? new ContentId("forbiddenmagic", "concept/greed") : aspect;
    }

    @Nullable
    private ContentId aspectOf(WrathCageStorage.Channel channel) {
        return switch (channel) {
            case MOB -> this.mobAspectId();
            case WRATH -> ForbiddenMagicAspectCatalog.IRA;
            case SLOTH -> ForbiddenMagicAspectCatalog.DESIDIA;
        };
    }

    /** The channel an incoming aspect fills; aspects are compared after resolving to Thaumaturge ids. */
    @Nullable
    private WrathCageStorage.Channel channelFor(Holder<IAspect> aspect) {
        ResourceLocation id = aspect.unwrapKey().map(k -> k.location()).orElse(null);
        if (id == null) {
            return null;
        }
        for (WrathCageStorage.Channel channel : WrathCageStorage.Channel.values()) {
            ContentId wanted = this.aspectOf(channel);
            if (wanted != null && TtAspects.resolveId(wanted).equals(id)) {
                return channel;
            }
        }
        return null;
    }

    @Nullable
    private Holder<IAspect> holder(@Nullable ContentId id) {
        if (id == null || this.level == null) {
            return null;
        }
        return TtAspects.holder(this.level.registryAccess(), id).orElse(null);
    }

    private void drawEssentia(Level level, BlockPos pos) {
        List<WrathCageStorage.Channel> order = this.cageState.storage().extractionOrder(FmConfig.wrathCost());
        if (order.isEmpty()) {
            return;
        }
        for (Direction direction : Direction.values()) {
            BlockPos neighbour = pos.relative(direction);
            if (!level.hasChunkAt(neighbour)) {
                continue;
            }
            Direction face = direction.getOpposite();
            IEssentiaConduit source = EssentiaAccess.conduit(level, neighbour, face);
            if (source == null || !source.releasesOn(face)) {
                continue;
            }
            for (WrathCageStorage.Channel channel : order) {
                Holder<IAspect> aspect = this.holder(this.aspectOf(channel));
                if (aspect != null && source.extract(aspect, 1, face, false) == 1) {
                    this.cageState.storage().add(channel, 1);
                    this.sync();
                    return;
                }
            }
        }
    }

    @Nullable
    private ContentId selectedAspect() {
        return this.aspectOf(this.cageState.storage().selectedChannel());
    }

    // ---------------------------------------------------------------- IEssentiaConduit

    @Override
    public int insert(Holder<IAspect> aspect, int amount, Direction face, boolean simulate) {
        if (FmConfig.wrathCost() <= 0 || amount <= 0) {
            return 0;
        }
        WrathCageStorage.Channel channel = this.channelFor(aspect);
        if (channel == null) {
            return 0;
        }
        if (simulate) {
            return Math.min(amount, this.roomFor(aspect, face));
        }
        int accepted = this.cageState.storage().add(channel, amount);
        if (accepted > 0) {
            this.sync();
        }
        return accepted;
    }

    @Override
    public int roomFor(Holder<IAspect> aspect, Direction face) {
        WrathCageStorage.Channel channel = this.channelFor(aspect);
        return channel != null && this.cageState.storage().hasRoom() ? 1 : 0;
    }

    @Override
    public int extract(Holder<IAspect> aspect, int amount, Direction face, boolean simulate) {
        return 0;
    }

    @Nullable
    @Override
    public Holder<IAspect> heldAspect(@Nullable Direction face) {
        return this.holder(this.selectedAspect());
    }

    @Override
    public int heldAmount(@Nullable Direction face) {
        return this.cageState.storage().selectedAmount();
    }

    @Override
    public EssentiaPull pull(@Nullable Direction face) {
        if (FmConfig.wrathCost() <= 0 || this.cageState.mobId() == null || !this.cageState.storage().hasRoom()) {
            return EssentiaPull.NONE;
        }
        return EssentiaPull.of(this.holder(this.selectedAspect()), SUCTION);
    }

    @Override
    public int pullThreshold() {
        return 0;
    }

    @Override
    public boolean releasesOn(Direction face) {
        return false;
    }

    @Override
    public boolean receivesOn(Direction face) {
        return FmConfig.wrathCost() > 0;
    }

    @Override
    public boolean connectsOn(Direction face) {
        return FmConfig.wrathCost() > 0;
    }

    // ---------------------------------------------------------------- lifecycle and persistence

    public void dropCrystal() {
        if (this.cageState.mobId() != null && this.level != null) {
            BlockPos pos = this.worldPosition;
            this.level.addFreshEntity(new ItemEntity(this.level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    WrathCageBlock.crystalForBreak(this)));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        WrathCageState.Snapshot saved = this.cageState.snapshot();
        if (saved.mobId() != null) {
            tag.putString("MobId", saved.mobId());
        }
        tag.putInt("Special", saved.storage().mob());
        tag.putInt("Wrath", saved.storage().wrath());
        tag.putInt("Sloth", saved.storage().sloth());
        tag.putInt("Fuel", saved.fuel());
        tag.putInt("Delay", saved.spawnDelay());
        tag.putBoolean("Slothful", saved.slothful());
        tag.putInt("Mode", saved.storage().mode());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.cageState.restore(new WrathCageState.Snapshot(
                tag.contains("MobId") ? tag.getString("MobId") : null,
                new WrathCageStorage.State(tag.getInt("Special"), tag.getInt("Wrath"), tag.getInt("Sloth"), tag.getInt("Mode")),
                tag.getInt("Fuel"),
                tag.contains("Delay") ? tag.getInt("Delay") : 20,
                tag.getBoolean("Slothful")));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
