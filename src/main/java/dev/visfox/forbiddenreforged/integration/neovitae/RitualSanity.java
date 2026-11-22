package dev.visfox.forbiddenreforged.integration.neovitae;

import com.breakinblocks.neovitae.api.ritual.AreaDescriptor;
import com.breakinblocks.neovitae.ritual.EnumRuneType;
import com.breakinblocks.neovitae.ritual.IMasterRitualStone;
import com.breakinblocks.neovitae.ritual.Ritual;
import com.breakinblocks.neovitae.ritual.RitualComponent;
import com.breakinblocks.neovitae.ritual.RitualHelper;
import com.leclowndu93150.thaumaturge.api.warp.WarpHelper;
import com.leclowndu93150.thaumaturge.api.warp.WarpType;
import com.leclowndu93150.thaumaturge.registry.TTMobEffects;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

/**
 * Ritual of Sanity ({@code RitualSanity}, Blood Magic 1.7.10 addon): every 600 ticks every player in range who has less
 * than a full period of Warp Ward left gets a fresh one, at 15,000 EV a player. One refresh in four, each warded player
 * has 4 chances in 35 of gaining 1 to 3 temporary warp. When the owner's network can't pay for everyone in range, nobody
 * is warded and the owner is made nauseous.
 * <p>
 * Deviations: the Crystallos reagent that tripled the range has no Neo Vitae equivalent, so the range is adjustable (up
 * to the tripled size) with the ritual reader instead. The ritual lives in the {@code forbiddenmagic} namespace, and
 * Neo Vitae looks ritual stats up by the {@code neovitae} namespace, so cost and period are coded here, not in its data map.
 */
public class RitualSanity extends Ritual {
    public static final String NAME = "sanity";
    public static final String RANGE = "sanityRange";
    public static final int PERIOD = 600;
    public static final int COST_PER_PLAYER = 15000;

    public RitualSanity() {
        super(NAME, 1, 20000, "ritual.forbiddenmagic.sanity");
        this.addBlockRange(RANGE, new AreaDescriptor.Rectangle(new BlockPos(-15, -15, -15), 31, 31, 31));
        this.setMaximumVolumeAndDistanceOfRange(RANGE, 91 * 91 * 91, 45, 45);
    }

    @Override
    public int getRefreshTime() {
        return PERIOD;
    }

    @Override
    public int getRefreshCost() {
        return COST_PER_PLAYER;
    }

    @Override
    public void performRitual(IMasterRitualStone master) {
        RitualHelper.RitualContext ctx = RitualHelper.createContext(master);
        if (ctx == null) {
            return;
        }
        List<Player> players = RitualHelper.getAlivePlayersInRange(ctx, this, RANGE);
        if (players.isEmpty()) {
            return;
        }
        if (ctx.currentEV() < (long) COST_PER_PLAYER * players.size()) {
            Player owner = master.getOwner() == null ? null : ctx.level().getPlayerByUUID(master.getOwner());
            if (owner != null) {
                owner.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
            }
            return;
        }
        boolean crazy = (master.getRunningTime() / PERIOD) % 4 == 0;
        int warded = 0;
        for (Player player : players) {
            MobEffectInstance current = player.getEffect(TTMobEffects.WARP_WARD);
            if (current == null || current.getDuration() <= PERIOD) {
                player.addEffect(new MobEffectInstance(TTMobEffects.WARP_WARD, PERIOD + 2, 0, true, true));
                warded++;
                if (crazy && player instanceof ServerPlayer server && ctx.level().getRandom().nextInt(35) <= 3) {
                    WarpHelper.addWarp(server, 1 + ctx.level().getRandom().nextInt(3), WarpType.TEMPORARY);
                }
            }
        }
        if (warded > 0) {
            ctx.syphon(COST_PER_PLAYER * warded);
        }
    }

    @Override
    public void gatherComponents(Consumer<RitualComponent> components) {
        // Blood Magic 1.7.10 rune ids: 2 fire, 3 earth, 4 air, 5 dusk (tenebrae).
        int[][] layers = {{5, 1}, {3, 2}, {5, 3}, {4, 4}};
        for (int[] layer : layers) {
            EnumRuneType type = switch (layer[0]) {
                case 5 -> EnumRuneType.TENEBRAE;
                case 3 -> EnumRuneType.EARTH;
                default -> EnumRuneType.AIR;
            };
            this.addRune(components, 4, layer[1], 0, type);
            this.addRune(components, -4, layer[1], 0, type);
            this.addRune(components, 0, layer[1], 4, type);
            this.addRune(components, 0, layer[1], -4, type);
        }
        for (int[] o : new int[][]{{4, 1}, {-4, 1}, {1, 4}, {1, -4}, {4, -1}, {-4, -1}, {-1, 4}, {-1, -4}}) {
            this.addRune(components, o[0], 4, o[1], EnumRuneType.EARTH);   // the eight runes beside the air ring
        }
        for (int[] o : new int[][]{{3, 0}, {-3, 0}, {0, 3}, {0, -3}}) {
            this.addRune(components, o[0], 4, o[1], EnumRuneType.FIRE);
        }
    }

    @Override
    public Ritual getNewCopy() {
        return new RitualSanity();
    }
}
