package dev.visfox.forbiddenreforged.core.block;

public final class WrathCageBehavior {
   private WrathCageBehavior() {
   }

   public static boolean shouldSpawn(boolean powered, boolean mobSet, int fuel, int cost, int availableEssentia) {
      return !powered && mobSet && (cost == 0 || fuel > 0 || availableEssentia >= cost);
   }

   public static int nextDelay(int randomOffset, boolean slothful) {
      int delay = 200 + Math.max(0, Math.min(99, randomOffset));
      return slothful ? delay + 200 : delay;
   }

   public static boolean canDrawMobEssentia(int stored, int capacity) {
      return stored < capacity;
   }

   public static boolean canDrawWrathEssentia(int mobStored, int wrathStored, int capacity, int cost) {
      return wrathStored < capacity && mobStored < cost;
   }

   public static boolean canDrawSlothEssentia(int mobStored, int wrathStored, int slothStored, int capacity, int cost) {
      return slothStored < capacity && mobStored < cost && wrathStored < cost;
   }

   public static WrathCageBehavior.FuelChannel selectFuelChannel(int special, int wrath, int sloth, int cost) {
      if (cost <= 0) {
         return WrathCageBehavior.FuelChannel.NONE;
      } else if (special >= cost) {
         return WrathCageBehavior.FuelChannel.SPECIAL;
      } else if (wrath >= cost) {
         return WrathCageBehavior.FuelChannel.WRATH;
      } else {
         return sloth >= cost ? WrathCageBehavior.FuelChannel.SLOTH : WrathCageBehavior.FuelChannel.NONE;
      }
   }

   public static int acceptedAmount(int stored, int requested, int capacity) {
      return requested > 0 && capacity > stored ? Math.min(requested, capacity - Math.max(0, stored)) : 0;
   }

   public static enum FuelChannel {
      SPECIAL,
      WRATH,
      SLOTH,
      NONE;
   }
}
