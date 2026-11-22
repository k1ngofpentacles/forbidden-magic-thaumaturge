package dev.visfox.forbiddenreforged.integration.neovitae;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Dragonwrack ({@code PotionDragonwrack}): a dragon with the effect loses a twentieth of its maximum health (at least
 * one) every 40 ticks, halved in period per level, and a player dragon's stored-energy gear drains by a fiftieth.
 * Anything that isn't a dragon is left alone.
 */
public class DragonwrackEffect extends MobEffect {
    public DragonwrackEffect() {
        super(MobEffectCategory.BENEFICIAL, 16777130);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int period = 40 >> amplifier;
        return period <= 0 || duration % period == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity victim, int amplifier) {
        if (!victim.level().isClientSide() && DragonRules.isDragon(victim)) {
            DamageSource wrack = victim.level().damageSources().source(NeoVitaeContent.DRAGONWRACK_DAMAGE);
            DragonRules.absoluteDamage(victim, wrack, Math.max(1.0F, victim.getMaxHealth() / 20.0F));
            if (victim instanceof Player) {
                DragonRules.drainGear(victim, 50);
            }
        }
        return true;
    }
}
