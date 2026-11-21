package dev.visfox.forbiddenreforged.core.block;

import java.util.Objects;

public final class WrathCageState {
   private final WrathCageStorage storage = new WrathCageStorage();
   private String mobId;
   private int fuel;
   private int spawnDelay = 20;
   private boolean slothful;

   public String mobId() {
      return this.mobId;
   }

   public void setMobId(String mobId) {
      if (!Objects.equals(this.mobId, mobId)) {
         this.storage.setAmount(WrathCageStorage.Channel.MOB, 0);
      }

      this.mobId = mobId;
   }

   public WrathCageStorage storage() {
      return this.storage;
   }

   public int fuel() {
      return this.fuel;
   }

   public void setFuel(int fuel) {
      this.fuel = fuel;
   }

   public void consumeFuel() {
      if (this.fuel > 0) {
         this.fuel--;
      }
   }

   public int spawnDelay() {
      return this.spawnDelay;
   }

   public void setSpawnDelay(int spawnDelay) {
      this.spawnDelay = spawnDelay;
   }

   public boolean advanceSpawnDelay() {
      if (this.spawnDelay <= 0) {
         return false;
      } else {
         this.spawnDelay--;
         return true;
      }
   }

   public boolean slothful() {
      return this.slothful;
   }

   public void setSlothful(boolean slothful) {
      this.slothful = slothful;
   }

   public boolean canSpawn(boolean powered, int cost) {
      return WrathCageBehavior.shouldSpawn(powered, this.mobId != null, this.fuel, cost, this.storage.total());
   }

   public boolean loadFuel(int cost, int fuelDuration) {
      if (cost > 0 && this.fuel <= 0) {
         WrathCageBehavior.FuelChannel channel = WrathCageBehavior.selectFuelChannel(
            this.storage.amount(WrathCageStorage.Channel.MOB),
            this.storage.amount(WrathCageStorage.Channel.WRATH),
            this.storage.amount(WrathCageStorage.Channel.SLOTH),
            cost
         );
         switch (channel) {
            case SPECIAL:
               this.storage.remove(WrathCageStorage.Channel.MOB, cost);
               break;
            case WRATH:
               this.storage.remove(WrathCageStorage.Channel.WRATH, cost);
               break;
            case SLOTH:
               this.storage.remove(WrathCageStorage.Channel.SLOTH, cost);
               break;
            case NONE:
               return false;
         }

         this.fuel = fuelDuration;
         this.slothful = channel == WrathCageBehavior.FuelChannel.SLOTH;
         return true;
      } else {
         return false;
      }
   }

   public WrathCageState.Snapshot snapshot() {
      return new WrathCageState.Snapshot(this.mobId, this.storage.snapshot(), this.fuel, this.spawnDelay, this.slothful);
   }

   public void restore(WrathCageState.Snapshot snapshot) {
      Objects.requireNonNull(snapshot, "snapshot");
      this.mobId = snapshot.mobId();
      this.storage.restore(snapshot.storage());
      this.fuel = snapshot.fuel();
      this.spawnDelay = snapshot.spawnDelay();
      this.slothful = snapshot.slothful();
   }

   public static record Snapshot(String mobId, WrathCageStorage.State storage, int fuel, int spawnDelay, boolean slothful) {
   }
}
