package dev.visfox.forbiddenreforged.integration.neovitae;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * Blood Seal ({@code PotionBloodSeal}): no tick behaviour of its own. While a player carries it their soul network can
 * only fall; {@link NeoVitaeEvents} enforces that, as the original's {@code onEntityUpdate} did.
 */
public class BloodSealEffect extends MobEffect {
    public BloodSealEffect() {
        super(MobEffectCategory.HARMFUL, 11278617);
    }
}
