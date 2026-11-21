package dev.visfox.forbiddenreforged.core.wand;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.List;

public final class BlinkFocusRules {
   private static final ContentId ENTROPY = concept("entropy");
   private static final ContentId FIRE = concept("fire");
   private static final ContentId ORDER = concept("order");

   private BlinkFocusRules() {
   }

   public static BlinkFocusRules.CostProfile costProfile(boolean hellfire, boolean pandemonium) {
      if (hellfire) {
         return BlinkFocusRules.CostProfile.HELLFIRE;
      } else {
         return pandemonium ? BlinkFocusRules.CostProfile.PANDEMONIUM : BlinkFocusRules.CostProfile.BASE;
      }
   }

   public static List<BlinkFocusRules.VisCost> visCosts(boolean hellfire, boolean pandemonium) {
      return switch (costProfile(hellfire, pandemonium)) {
         case BASE -> List.of(new BlinkFocusRules.VisCost(ENTROPY, 300));
         case HELLFIRE -> List.of(new BlinkFocusRules.VisCost(ENTROPY, 300), new BlinkFocusRules.VisCost(FIRE, 100));
         case PANDEMONIUM -> List.of(new BlinkFocusRules.VisCost(ENTROPY, 300), new BlinkFocusRules.VisCost(ORDER, 100));
      };
   }

   public static List<BlinkFocusRules.Upgrade> possibleUpgradesByRank(int rank, boolean hellfire, boolean pandemonium) {
      return switch (rank) {
         case 1 -> List.of(BlinkFocusRules.Upgrade.FRUGAL);
         case 2 -> List.of(BlinkFocusRules.Upgrade.HELLFIRE, BlinkFocusRules.Upgrade.PANDEMONIUM, BlinkFocusRules.Upgrade.FRUGAL);
         case 3, 4, 5 -> hellfire
         ? List.of(BlinkFocusRules.Upgrade.POTENCY, BlinkFocusRules.Upgrade.FRUGAL, BlinkFocusRules.Upgrade.ENLARGE)
         : (pandemonium ? List.of(BlinkFocusRules.Upgrade.FRUGAL, BlinkFocusRules.Upgrade.ENLARGE) : List.of(BlinkFocusRules.Upgrade.FRUGAL));
         default -> List.of();
      };
   }

   private static ContentId concept(String name) {
      return new ContentId("forbiddenmagic", "concept/" + name);
   }

   public static enum CostProfile {
      BASE,
      HELLFIRE,
      PANDEMONIUM;
   }

   public static enum Upgrade {
      FRUGAL,
      HELLFIRE,
      PANDEMONIUM,
      POTENCY,
      ENLARGE;
   }

   public static record VisCost(ContentId aspect, int amount) {
      public VisCost(ContentId aspect, int amount) {
         if (aspect == null) {
            throw new NullPointerException("aspect");
         } else if (amount <= 0) {
            throw new IllegalArgumentException("Vis cost must be positive");
         } else {
            this.aspect = aspect;
            this.amount = amount;
         }
      }
   }
}
