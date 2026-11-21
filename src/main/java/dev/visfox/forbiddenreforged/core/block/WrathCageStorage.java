package dev.visfox.forbiddenreforged.core.block;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class WrathCageStorage {
   public static final int CAPACITY = 64;
   private int mob;
   private int wrath;
   private int sloth;
   private int mode;

   public int amount(WrathCageStorage.Channel channel) {
      return switch (channel) {
         case MOB -> this.mob;
         case WRATH -> this.wrath;
         case SLOTH -> this.sloth;
      };
   }

   public WrathCageStorage.Channel channelFor(ContentId aspect, ContentId mobAspect, ContentId wrathAspect, ContentId slothAspect) {
      if (aspect == null) {
         return null;
      } else if (aspect.equals(mobAspect)) {
         return WrathCageStorage.Channel.MOB;
      } else if (wrathAspect != null && aspect.equals(wrathAspect)) {
         return WrathCageStorage.Channel.WRATH;
      } else {
         return slothAspect != null && aspect.equals(slothAspect) ? WrathCageStorage.Channel.SLOTH : null;
      }
   }

   public void setAmount(WrathCageStorage.Channel channel, int amount) {
      switch (channel) {
         case MOB:
            this.mob = amount;
            break;
         case WRATH:
            this.wrath = amount;
            break;
         case SLOTH:
            this.sloth = amount;
      }
   }

   public WrathCageStorage.State snapshot() {
      return new WrathCageStorage.State(this.mob, this.wrath, this.sloth, this.mode);
   }

   public void restore(WrathCageStorage.State state) {
      Objects.requireNonNull(state, "state");
      this.mob = state.mob();
      this.wrath = state.wrath();
      this.sloth = state.sloth();
      this.mode = state.mode();
   }

   public int add(WrathCageStorage.Channel channel, int requested) {
      int accepted = WrathCageBehavior.acceptedAmount(this.amount(channel), requested, 64);
      this.setAmount(channel, this.amount(channel) + accepted);
      return accepted;
   }

   public int remove(WrathCageStorage.Channel channel, int requested) {
      int removed = Math.min(Math.max(0, requested), Math.max(0, this.amount(channel)));
      this.setAmount(channel, this.amount(channel) - removed);
      return removed;
   }

   public boolean contains(WrathCageStorage.Channel channel, int requested) {
      return this.amount(channel) >= requested;
   }

   public boolean hasRoom() {
      return this.mob < 64 || this.wrath < 64 || this.sloth < 64;
   }

   public List<WrathCageStorage.Channel> extractionOrder(int cost) {
      if (cost <= 0) {
         return List.of();
      } else {
         List<WrathCageStorage.Channel> order = new ArrayList<>(3);
         int mobStored = this.amount(WrathCageStorage.Channel.MOB);
         int wrathStored = this.amount(WrathCageStorage.Channel.WRATH);
         int slothStored = this.amount(WrathCageStorage.Channel.SLOTH);
         if (WrathCageBehavior.canDrawMobEssentia(mobStored, 64)) {
            order.add(WrathCageStorage.Channel.MOB);
         }

         if (WrathCageBehavior.canDrawWrathEssentia(mobStored, wrathStored, 64, cost)) {
            order.add(WrathCageStorage.Channel.WRATH);
         }

         if (WrathCageBehavior.canDrawSlothEssentia(mobStored, wrathStored, slothStored, 64, cost)) {
            order.add(WrathCageStorage.Channel.SLOTH);
         }

         return List.copyOf(order);
      }
   }

   public int total() {
      return this.mob + this.wrath + this.sloth;
   }

   public WrathCageStorage.Channel selectedChannel() {
      return switch (this.mode) {
         case 0 -> WrathCageStorage.Channel.MOB;
         case 1 -> WrathCageStorage.Channel.WRATH;
         default -> WrathCageStorage.Channel.SLOTH;
      };
   }

   public int selectedAmount() {
      return this.amount(this.selectedChannel());
   }

   public int mode() {
      return this.mode;
   }

   public int cycleMode() {
      this.mode = this.mode >= 2 ? 0 : this.mode + 1;
      return this.mode;
   }

   public void setMode(int mode) {
      this.mode = mode;
   }

   public static enum Channel {
      MOB,
      WRATH,
      SLOTH;
   }

   public static record State(int mob, int wrath, int sloth, int mode) {
   }
}
