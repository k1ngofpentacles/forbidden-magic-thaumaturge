package dev.visfox.forbiddenreforged.core.recipe;

import dev.visfox.forbiddenreforged.core.aspect.AspectDefinition;
import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public sealed interface RecipeDefinition
   permits RecipeDefinition.Infusion,
   RecipeDefinition.InfusionEnchantment,
   RecipeDefinition.Crucible,
   RecipeDefinition.ArcaneShaped,
   RecipeDefinition.ArcaneShapeless,
   RecipeDefinition.CraftingReference {
   ContentId id();

   Optional<ContentId> research();

   public static record ArcaneShaped(
      ContentId id,
      Optional<ContentId> research,
      RecipeDefinition.Output result,
      int width,
      int height,
      List<Optional<RecipeDefinition.Ingredient>> pattern,
      AspectDefinition.Cost aspects
   ) implements RecipeDefinition {
      public ArcaneShaped(
         ContentId id,
         Optional<ContentId> research,
         RecipeDefinition.Output result,
         int width,
         int height,
         List<Optional<RecipeDefinition.Ingredient>> pattern,
         AspectDefinition.Cost aspects
      ) {
         Objects.requireNonNull(id, "id");
         Objects.requireNonNull(research, "research");
         Objects.requireNonNull(result, "result");
         Objects.requireNonNull(pattern, "pattern");
         Objects.requireNonNull(aspects, "aspects");
         if (width > 0 && width <= 3 && height > 0 && height <= 3) {
            pattern = List.copyOf(pattern);
            if (pattern.size() != width * height) {
               throw new IllegalArgumentException("Pattern cell count must equal width * height");
            } else if (pattern.stream().noneMatch(Optional::isPresent)) {
               throw new IllegalArgumentException("Arcane pattern cannot be empty");
            } else {
               this.id = id;
               this.research = research;
               this.result = result;
               this.width = width;
               this.height = height;
               this.pattern = pattern;
               this.aspects = aspects;
            }
         } else {
            throw new IllegalArgumentException("Arcane pattern dimensions must be between 1 and 3");
         }
      }
   }

   public static record ArcaneShapeless(
      ContentId id, Optional<ContentId> research, RecipeDefinition.Output result, List<RecipeDefinition.Ingredient> ingredients, AspectDefinition.Cost aspects
   ) implements RecipeDefinition {
      public ArcaneShapeless(
         ContentId id,
         Optional<ContentId> research,
         RecipeDefinition.Output result,
         List<RecipeDefinition.Ingredient> ingredients,
         AspectDefinition.Cost aspects
      ) {
         Objects.requireNonNull(id, "id");
         Objects.requireNonNull(research, "research");
         Objects.requireNonNull(result, "result");
         Objects.requireNonNull(ingredients, "ingredients");
         Objects.requireNonNull(aspects, "aspects");
         ingredients = List.copyOf(ingredients);
         if (ingredients.isEmpty()) {
            throw new IllegalArgumentException("Arcane shapeless recipe cannot be empty");
         } else {
            this.id = id;
            this.research = research;
            this.result = result;
            this.ingredients = ingredients;
            this.aspects = aspects;
         }
      }
   }

   public static record CraftingReference(ContentId id, Optional<ContentId> research, ContentId recipe, RecipeDefinition.Output result)
      implements RecipeDefinition {
      public CraftingReference(ContentId id, Optional<ContentId> research, ContentId recipe, RecipeDefinition.Output result) {
         Objects.requireNonNull(id, "id");
         Objects.requireNonNull(research, "research");
         Objects.requireNonNull(recipe, "recipe");
         Objects.requireNonNull(result, "result");
         this.id = id;
         this.research = research;
         this.recipe = recipe;
         this.result = result;
      }
   }

   public static record Crucible(
      ContentId id, Optional<ContentId> research, RecipeDefinition.Output result, RecipeDefinition.Ingredient catalyst, AspectDefinition.Cost aspects
   ) implements RecipeDefinition {
      public Crucible(
         ContentId id, Optional<ContentId> research, RecipeDefinition.Output result, RecipeDefinition.Ingredient catalyst, AspectDefinition.Cost aspects
      ) {
         Objects.requireNonNull(id, "id");
         Objects.requireNonNull(research, "research");
         Objects.requireNonNull(result, "result");
         Objects.requireNonNull(catalyst, "catalyst");
         Objects.requireNonNull(aspects, "aspects");
         this.id = id;
         this.research = research;
         this.result = result;
         this.catalyst = catalyst;
         this.aspects = aspects;
      }
   }

   public static record Infusion(
      ContentId id,
      Optional<ContentId> research,
      RecipeDefinition.Output result,
      int instability,
      AspectDefinition.Cost aspects,
      RecipeDefinition.Ingredient central,
      List<RecipeDefinition.Ingredient> components
   ) implements RecipeDefinition {
      public Infusion(
         ContentId id,
         Optional<ContentId> research,
         RecipeDefinition.Output result,
         int instability,
         AspectDefinition.Cost aspects,
         RecipeDefinition.Ingredient central,
         List<RecipeDefinition.Ingredient> components
      ) {
         Objects.requireNonNull(id, "id");
         Objects.requireNonNull(research, "research");
         Objects.requireNonNull(result, "result");
         Objects.requireNonNull(aspects, "aspects");
         Objects.requireNonNull(central, "central");
         Objects.requireNonNull(components, "components");
         components = List.copyOf(components);
         if (instability < 0) {
            throw new IllegalArgumentException("Instability cannot be negative");
         } else {
            this.id = id;
            this.research = research;
            this.result = result;
            this.instability = instability;
            this.aspects = aspects;
            this.central = central;
            this.components = components;
         }
      }
   }

   public static record InfusionEnchantment(
      ContentId id,
      Optional<ContentId> research,
      ContentId enchantment,
      int instability,
      AspectDefinition.Cost aspects,
      List<RecipeDefinition.Ingredient> components
   ) implements RecipeDefinition {
      public InfusionEnchantment(
         ContentId id,
         Optional<ContentId> research,
         ContentId enchantment,
         int instability,
         AspectDefinition.Cost aspects,
         List<RecipeDefinition.Ingredient> components
      ) {
         Objects.requireNonNull(id, "id");
         Objects.requireNonNull(research, "research");
         Objects.requireNonNull(enchantment, "enchantment");
         Objects.requireNonNull(aspects, "aspects");
         Objects.requireNonNull(components, "components");
         components = List.copyOf(components);
         if (instability < 0) {
            throw new IllegalArgumentException("Instability cannot be negative");
         } else {
            this.id = id;
            this.research = research;
            this.enchantment = enchantment;
            this.instability = instability;
            this.aspects = aspects;
            this.components = components;
         }
      }
   }

   public static record Ingredient(ContentId id, RecipeDefinition.IngredientKind kind, int count) {
      public Ingredient(ContentId id, RecipeDefinition.IngredientKind kind, int count) {
         Objects.requireNonNull(id, "id");
         Objects.requireNonNull(kind, "kind");
         if (count <= 0) {
            throw new IllegalArgumentException("Ingredient count must be positive");
         } else {
            this.id = id;
            this.kind = kind;
            this.count = count;
         }
      }

      public static RecipeDefinition.Ingredient item(ContentId id) {
         return new RecipeDefinition.Ingredient(id, RecipeDefinition.IngredientKind.ITEM, 1);
      }

      public static RecipeDefinition.Ingredient item(ContentId id, int count) {
         return new RecipeDefinition.Ingredient(id, RecipeDefinition.IngredientKind.ITEM, count);
      }

      public static RecipeDefinition.Ingredient tag(ContentId id) {
         return new RecipeDefinition.Ingredient(id, RecipeDefinition.IngredientKind.TAG, 1);
      }

      public static RecipeDefinition.Ingredient tag(ContentId id, int count) {
         return new RecipeDefinition.Ingredient(id, RecipeDefinition.IngredientKind.TAG, count);
      }
   }

   public static enum IngredientKind {
      ITEM,
      TAG;
   }

   public static record Output(ContentId item, int count) {
      public Output(ContentId item, int count) {
         Objects.requireNonNull(item, "item");
         if (count <= 0) {
            throw new IllegalArgumentException("Output count must be positive");
         } else {
            this.item = item;
            this.count = count;
         }
      }
   }
}
