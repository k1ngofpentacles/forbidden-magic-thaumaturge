package dev.visfox.forbiddenreforged.integration.thaumaturge;

import com.leclowndu93150.thaumaturge.api.spell.behavior.AbstractEffectBehavior;
import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehaviorType;
import com.leclowndu93150.thaumaturge.api.spell.cast.CastContext;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPartKind;
import com.mojang.serialization.MapCodec;
import dev.visfox.forbiddenreforged.core.wand.BlinkFocusBehavior;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Blink Focus as a Thaumaturge spell part. The shared {@link BlinkFocusBehavior} does the 128-block pick and
 * teleport; Thaumaturge's engine has already paid the vis, so the behaviour's own vis check always passes.
 * Settings replace the old focus upgrades: {@code upgrade} (none, Hellfire, Pandemonium), {@code potency} and
 * {@code enlarge}.
 */
public final class BlinkFocusEffect extends AbstractEffectBehavior {
    public static final BlinkFocusEffect INSTANCE = new BlinkFocusEffect();
    public static final MapCodec<BlinkFocusEffect> CODEC = MapCodec.unit(INSTANCE);

    public static final DeferredRegister<SpellBehaviorType<?>> BEHAVIORS = DeferredRegister.create(SpellBehaviorType.REGISTRY_KEY, "forbiddenmagic");
    public static final DeferredHolder<SpellBehaviorType<?>, SpellBehaviorType<BlinkFocusEffect>> TYPE =
            BEHAVIORS.register("blink_focus", () -> new SpellBehaviorType<>(SpellPartKind.EFFECT, CODEC));

    private BlinkFocusEffect() {
    }

    public static void register(IEventBus modBus) {
        BEHAVIORS.register(modBus);
    }

    @Override
    public SpellBehaviorType<?> type() {
        return TYPE.get();
    }

    @Override
    protected boolean widens() {
        return false;
    }

    @Override
    protected void apply(CastContext ctx, SpellTarget target, float power, int index) {
        if (index > 0 || !(ctx.caster() instanceof Player player)) {
            return;
        }
        int upgrade = ctx.setting("upgrade");
        BlinkFocusBehavior.onRightClick(player.getMainHandItem(), ctx.level(), player, upgrade == 1, upgrade == 2,
                ctx.setting("potency"), ctx.setting("enlarge"), (stack, holder, apply) -> true);
    }
}
