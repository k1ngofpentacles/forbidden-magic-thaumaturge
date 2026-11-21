package dev.visfox.forbiddenreforged.core.aspect;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record AspectDefinition(ContentId id, int color, AspectDefinition.BlendMode blendMode, List<ContentId> components, ContentId texture) {
   public AspectDefinition(ContentId id, int color, AspectDefinition.BlendMode blendMode, List<ContentId> components, ContentId texture) {
      Objects.requireNonNull(id, "id");
      Objects.requireNonNull(blendMode, "blendMode");
      Objects.requireNonNull(components, "components");
      Objects.requireNonNull(texture, "texture");
      if ((color & 0xFF000000) != 0) {
         throw new IllegalArgumentException("Aspect color must be RGB (0xRRGGBB)");
      } else {
         components = List.copyOf(components);
         if (!components.isEmpty() && components.size() != 2) {
            throw new IllegalArgumentException("An aspect must have zero or two components");
         } else if (components.contains(id)) {
            throw new IllegalArgumentException("An aspect cannot be a component of itself");
         } else {
            this.id = id;
            this.color = color;
            this.blendMode = blendMode;
            this.components = components;
            this.texture = texture;
         }
      }
   }

   public static record Amount(ContentId aspect, int amount) {
      public Amount(ContentId aspect, int amount) {
         Objects.requireNonNull(aspect, "aspect");
         if (amount <= 0) {
            throw new IllegalArgumentException("Aspect amount must be positive");
         } else {
            this.aspect = aspect;
            this.amount = amount;
         }
      }
   }

   public static enum BlendMode {
      ADDITIVE,
      ONE_MINUS_SOURCE_COLOR;
   }

   public static final class Cost {
      public static final AspectDefinition.Cost EMPTY = new AspectDefinition.Cost(List.of());
      private final List<AspectDefinition.Amount> amounts;

      public Cost(List<AspectDefinition.Amount> amounts) {
         Objects.requireNonNull(amounts, "amounts");
         Map<ContentId, Integer> merged = new LinkedHashMap<>();

         for (AspectDefinition.Amount amount : amounts) {
            Objects.requireNonNull(amount, "amount");
            merged.merge(amount.aspect(), amount.amount(), Math::addExact);
         }

         this.amounts = merged.entrySet().stream().map(entry -> new AspectDefinition.Amount(entry.getKey(), entry.getValue())).toList();
      }

      public static AspectDefinition.Cost of(AspectDefinition.Amount... amounts) {
         return new AspectDefinition.Cost(List.of(amounts));
      }

      public List<AspectDefinition.Amount> amounts() {
         return this.amounts;
      }

      public int amountOf(ContentId aspect) {
         Objects.requireNonNull(aspect, "aspect");
         return this.amounts.stream().filter(entry -> entry.aspect().equals(aspect)).mapToInt(AspectDefinition.Amount::amount).findFirst().orElse(0);
      }

      public int totalAmount() {
         return this.amounts.stream().mapToInt(AspectDefinition.Amount::amount).reduce(0, Math::addExact);
      }

      public AspectDefinition.Cost plus(AspectDefinition.Cost other) {
         Objects.requireNonNull(other, "other");
         List<AspectDefinition.Amount> combined = new ArrayList<>(this.amounts);
         combined.addAll(other.amounts);
         return new AspectDefinition.Cost(combined);
      }

      public boolean isEmpty() {
         return this.amounts.isEmpty();
      }

      @Override
      public boolean equals(Object other) {
         if (other instanceof AspectDefinition.Cost cost && this.amounts.equals(cost.amounts)) {
            return true;
         }

         return false;
      }

      @Override
      public int hashCode() {
         return this.amounts.hashCode();
      }

      @Override
      public String toString() {
         return this.amounts.toString();
      }
   }
}
