package dev.visfox.forbiddenreforged;

import dev.visfox.forbiddenreforged.core.wand.WandCapKind;
import dev.visfox.forbiddenreforged.core.wand.WitchwoodManaBehavior;
import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;

public final class FmWands {
   private FmWands() {
   }

   public static void register() {
      HostAdapterRegistry.requireWandRegistration().registerWands();
   }

   public static boolean supportsArsMagicaModId(String modId) {
      return WitchwoodManaBehavior.supportsArsMagicaModId(modId);
   }

   public static boolean isArsMagicaLoaded() {
      return HostAdapterRegistry.requireWandRegistration().isArsMagicaLoaded();
   }

   public static int witchwoodRechargeInterval(boolean staff) {
      return WitchwoodManaBehavior.rechargeInterval(staff);
   }

   public static float witchwoodManaCost(boolean staff, WandCapKind capKind) {
      return WitchwoodManaBehavior.manaCost(staff, capKind);
   }

   public static float witchwoodManaCost(boolean staff, WandCapKind capKind, int deficit) {
      return WitchwoodManaBehavior.manaCost(staff, capKind, deficit);
   }

   @Deprecated
   public static float witchwoodManaCost(boolean staff, String legacyCapTag) {
      return witchwoodManaCost(staff, legacyCapKind(legacyCapTag));
   }

   @Deprecated
   public static float witchwoodManaCost(boolean staff, String legacyCapTag, int deficit) {
      return witchwoodManaCost(staff, legacyCapKind(legacyCapTag), deficit);
   }

   private static WandCapKind legacyCapKind(String tag) {
      if ("iron".equals(tag)) {
         return WandCapKind.IRON;
      } else {
         return "vinteum".equals(tag) ? WandCapKind.VINTEUM : WandCapKind.OTHER;
      }
   }
}
