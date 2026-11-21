package dev.visfox.forbiddenreforged.core.wand;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class WitchwoodManaBehavior {
   private WitchwoodManaBehavior() {
   }

   public static boolean supportsArsMagicaModId(String modId) {
      return "arsmagicalegacy".equals(modId) || "arsmagica2".equals(modId);
   }

   public static int rechargeInterval(boolean staff) {
      return staff ? 40 : 100;
   }

   public static float manaCost(boolean staff, WandCapKind capKind) {
      Objects.requireNonNull(capKind, "capKind");
      if (staff) {
         return capKind == WandCapKind.VINTEUM ? 50.0F : 100.0F;
      } else {
         return capKind == WandCapKind.VINTEUM ? 80.0F : 140.0F;
      }
   }

   public static float manaCost(boolean staff, WandCapKind capKind, int deficit) {
      return deficit <= 0 ? 0.0F : manaCost(staff, capKind) * (float)Math.min(deficit, 100) / 100.0F;
   }

   public static WitchwoodManaBehavior.RechargePlan planRecharge(
      boolean staff, WandCapKind capKind, double currentMana, List<WitchwoodManaBehavior.VisDeficit> deficits
   ) {
      Objects.requireNonNull(capKind, "capKind");
      Objects.requireNonNull(deficits, "deficits");
      if (currentMana <= 0.0) {
         return new WitchwoodManaBehavior.RechargePlan(List.of(), currentMana);
      } else {
         double remaining = currentMana;
         List<ContentId> toRecharge = new ArrayList<>();

         for (WitchwoodManaBehavior.VisDeficit deficit : deficits) {
            Objects.requireNonNull(deficit, "deficit");
            if (deficit.missingInternalUnits() > 0) {
               double cost = (double)manaCost(staff, capKind, deficit.missingInternalUnits());
               if (remaining > cost) {
                  remaining -= cost;
                  toRecharge.add(deficit.aspect());
               }
            }
         }

         return new WitchwoodManaBehavior.RechargePlan(toRecharge, remaining);
      }
   }

   public static record RechargePlan(List<ContentId> aspects, double remainingMana) {
      public RechargePlan(List<ContentId> aspects, double remainingMana) {
         aspects = List.copyOf(aspects);
         this.aspects = aspects;
         this.remainingMana = remainingMana;
      }
   }

   public static record VisDeficit(ContentId aspect, int missingInternalUnits) {
      public VisDeficit(ContentId aspect, int missingInternalUnits) {
         Objects.requireNonNull(aspect, "aspect");
         this.aspect = aspect;
         this.missingInternalUnits = missingInternalUnits;
      }
   }
}
