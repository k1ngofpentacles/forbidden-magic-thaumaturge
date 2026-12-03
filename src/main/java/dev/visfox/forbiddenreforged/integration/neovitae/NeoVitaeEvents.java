package dev.visfox.forbiddenreforged.integration.neovitae;

import dev.movingcastle.castlelib.shared.neovitae.NvLp;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Event behaviour of the Blood Magic family: Blood Seal's LP cap, the blood wand tooltip and weakness. */
public final class NeoVitaeEvents {
    /**
     * The network content a Blood Sealed player may not exceed (the original's {@code lastLP}). Dropped at logout and server
     * stop, so a player still sealed at the next login starts from their LP then, not from a stale value.
     */
    private static final Map<UUID, Integer> LAST_LP = new HashMap<>();

    private NeoVitaeEvents() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(NeoVitaeEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(NeoVitaeEvents::onTooltip);
        NeoForge.EVENT_BUS.addListener(NeoVitaeEvents::onDamaged);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> LAST_LP.remove(event.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> LAST_LP.clear());
    }

    /**
     * Blood Seal: the soul network can only fall. Neo Vitae 1.1.54 posts no cancellable add event (PreAdd is declared and
     * never fired), so, as the original did, the content is watched each tick and pulled back to its last value.
     */
    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.hasEffect(NeoVitaeContent.BLOOD_SEAL)) {
            blockGain(player.getUUID());
        } else if (!LAST_LP.isEmpty()) {
            LAST_LP.remove(player.getUUID());
        }
    }

    /** One tick of the cap for {@code owner}; public for the tests. */
    public static void blockGain(UUID owner) {
        int now = NvLp.current(owner);
        Integer last = LAST_LP.get(owner);
        if (last != null && now > last) {
            NvLp.set(owner, last);
        } else {
            LAST_LP.put(owner, now);
        }
    }

    public static void clearSeal(UUID owner) {
        LAST_LP.remove(owner);
    }

    private static void onTooltip(ItemTooltipEvent event) {
        String rod = BloodRods.forbiddenRod(event.getItemStack());
        if (rod != null && rod.startsWith("blood")) {
            var binding = NvLp.binding(event.getItemStack());
            if (binding != null) {
                event.getToolTip().add(Component.translatable("tooltip.forbiddenmagic.currentowner", binding.name()));
            }
        }
    }

    /** A blood rod with an alchemical cap, in hand, makes everything the player hurts Weak III for three seconds. */
    private static void onDamaged(LivingDamageEvent.Post event) {
        if (event.getSource().getEntity() instanceof Player player && event.getEntity().isAlive()) {
            ItemStack held = player.getMainHandItem();
            String rod = BloodRods.forbiddenRod(held);
            if (rod != null && rod.startsWith("blood") && BloodRods.hasAlchemicalCap(held)) {
                event.getEntity().addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 2));
            }
        }
    }
}
