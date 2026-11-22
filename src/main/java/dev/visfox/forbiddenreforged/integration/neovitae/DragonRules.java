package dev.visfox.forbiddenreforged.integration.neovitae;

import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * What the Sword of the Dragonslayer and the Dragonwrack potion share (Forbidden Magic 0.575 {@code ItemDragonslayer}):
 * what counts as a dragon, damage that ignores armour, and draining the energy stored in a victim's gear.
 */
public final class DragonRules {
    private DragonRules() {
    }

    /**
     * The Ender Dragon, anything whose name contains "dragon", "drake" or "dracon", and any player wearing Draconic
     * Evolution armour (the original's {@code Compat.dargon} check, which meant DE's chestplate-and-friends).
     */
    public static boolean isDragon(@Nullable Entity target) {
        if (target == null) {
            return false;
        }
        if (target instanceof Player player) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack worn = player.getItemBySlot(slot);
                if (!worn.isEmpty() && "draconicevolution".equals(BuiltInRegistries.ITEM.getKey(worn.getItem()).getNamespace())) {
                    return true;
                }
            }
            return false;
        }
        if (target instanceof EnderDragon) {
            return true;
        }
        String name = target.getName().getString().toLowerCase(Locale.ROOT);
        return name.contains("dragon") || name.contains("drake") || name.contains("dracon");
    }

    /**
     * {@code ItemDragonslayer.absoluteDamage}: health comes off directly. The damage types carry the bypass tags
     * (armour, enchantments, effects, cooldown), so the hit still reaches the victim and its death message.
     */
    public static void absoluteDamage(LivingEntity target, DamageSource source, float damage) {
        target.invulnerableTime = 0;
        target.hurt(source, damage);
    }

    /** Takes {@code 1 / divisor} of the capacity from every energy item the entity holds or wears (RF, FE). */
    public static void drainGear(LivingEntity victim, int divisor) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR || slot == EquipmentSlot.MAINHAND) {
                ItemStack stack = victim.getItemBySlot(slot);
                IEnergyStorage battery = stack.isEmpty() ? null : stack.getCapability(Capabilities.EnergyStorage.ITEM);
                if (battery != null) {
                    battery.extractEnergy(battery.getMaxEnergyStored() / divisor, false);
                }
            }
        }
    }
}
