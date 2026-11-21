package dev.visfox.forbiddenreforged.core.research;

import dev.visfox.forbiddenreforged.core.aspect.AspectDefinition;
import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public record ResearchDefinition(
   ContentId id,
   ContentId category,
   ResearchDefinition.Icon icon,
   int column,
   int row,
   int complexity,
   AspectDefinition.Cost noteCost,
   List<ContentId> parents,
   List<ContentId> hiddenParents,
   List<ContentId> siblings,
   Set<ResearchDefinition.Flag> flags,
   List<ContentId> itemTriggers,
   List<ContentId> entityTriggers,
   List<ContentId> aspectTriggers,
   List<ResearchDefinition.Stage> stages
) {
   public ResearchDefinition(
      ContentId id,
      ContentId category,
      ResearchDefinition.Icon icon,
      int column,
      int row,
      int complexity,
      AspectDefinition.Cost noteCost,
      List<ContentId> parents,
      List<ContentId> hiddenParents,
      Set<ResearchDefinition.Flag> flags,
      List<ContentId> aspectTriggers,
      List<ResearchDefinition.Stage> stages
   ) {
      this(id, category, icon, column, row, complexity, noteCost, parents, hiddenParents, List.of(), flags, List.of(), List.of(), aspectTriggers, stages);
   }

   public ResearchDefinition(
      ContentId id,
      ContentId category,
      ResearchDefinition.Icon icon,
      int column,
      int row,
      int complexity,
      AspectDefinition.Cost noteCost,
      List<ContentId> parents,
      List<ContentId> hiddenParents,
      List<ContentId> siblings,
      Set<ResearchDefinition.Flag> flags,
      List<ContentId> itemTriggers,
      List<ContentId> entityTriggers,
      List<ContentId> aspectTriggers,
      List<ResearchDefinition.Stage> stages
   ) {
      Objects.requireNonNull(id, "id");
      Objects.requireNonNull(category, "category");
      Objects.requireNonNull(icon, "icon");
      Objects.requireNonNull(noteCost, "noteCost");
      Objects.requireNonNull(parents, "parents");
      Objects.requireNonNull(hiddenParents, "hiddenParents");
      Objects.requireNonNull(siblings, "siblings");
      Objects.requireNonNull(flags, "flags");
      Objects.requireNonNull(itemTriggers, "itemTriggers");
      Objects.requireNonNull(entityTriggers, "entityTriggers");
      Objects.requireNonNull(aspectTriggers, "aspectTriggers");
      Objects.requireNonNull(stages, "stages");
      parents = List.copyOf(parents);
      hiddenParents = List.copyOf(hiddenParents);
      siblings = List.copyOf(siblings);
      flags = Set.copyOf(flags);
      itemTriggers = List.copyOf(itemTriggers);
      entityTriggers = List.copyOf(entityTriggers);
      aspectTriggers = List.copyOf(aspectTriggers);
      stages = List.copyOf(stages);
      if (complexity < 0) {
         throw new IllegalArgumentException("Research complexity cannot be negative");
      } else if (parents.contains(id) || hiddenParents.contains(id)) {
         throw new IllegalArgumentException("Research cannot depend on itself");
      } else if (stages.isEmpty()) {
         throw new IllegalArgumentException("Research must have at least one stage");
      } else {
         this.id = id;
         this.category = category;
         this.icon = icon;
         this.column = column;
         this.row = row;
         this.complexity = complexity;
         this.noteCost = noteCost;
         this.parents = parents;
         this.hiddenParents = hiddenParents;
         this.siblings = siblings;
         this.flags = flags;
         this.itemTriggers = itemTriggers;
         this.entityTriggers = entityTriggers;
         this.aspectTriggers = aspectTriggers;
         this.stages = stages;
      }
   }

   public static enum Flag {
      SPECIAL,
      SECONDARY,
      ROUND_ICON,
      STUB,
      VIRTUAL,
      CONCEALED,
      HIDDEN,
      LOST,
      AUTO_UNLOCK;
   }

   public static record Icon(ResearchDefinition.IconKind kind, ContentId value) {
      public Icon(ResearchDefinition.IconKind kind, ContentId value) {
         Objects.requireNonNull(kind, "kind");
         Objects.requireNonNull(value, "value");
         this.kind = kind;
         this.value = value;
      }

      public static ResearchDefinition.Icon item(ContentId item) {
         return new ResearchDefinition.Icon(ResearchDefinition.IconKind.ITEM, item);
      }

      public static ResearchDefinition.Icon texture(ContentId texture) {
         return new ResearchDefinition.Icon(ResearchDefinition.IconKind.TEXTURE, texture);
      }
   }

   public static enum IconKind {
      ITEM,
      TEXTURE;
   }

   public static record Page(ResearchDefinition.PageKind pageKind, String reference) {
      public Page(ResearchDefinition.PageKind pageKind, String reference) {
         Objects.requireNonNull(pageKind, "pageKind");
         Objects.requireNonNull(reference, "reference");
         if (reference.isBlank()) {
            throw new IllegalArgumentException("Research page reference cannot be blank");
         } else {
            if (pageKind != ResearchDefinition.PageKind.TEXT) {
               ContentId.parse(reference);
            }

            this.pageKind = pageKind;
            this.reference = reference;
         }
      }

      public static ResearchDefinition.Page text(String translationKey) {
         return new ResearchDefinition.Page(ResearchDefinition.PageKind.TEXT, translationKey);
      }

      public static ResearchDefinition.Page recipe(ResearchDefinition.PageKind kind, ContentId recipeId) {
         if (kind == ResearchDefinition.PageKind.TEXT) {
            throw new IllegalArgumentException("Use Page.text for text pages");
         } else {
            return new ResearchDefinition.Page(kind, Objects.requireNonNull(recipeId, "recipeId").toString());
         }
      }
   }

   public static enum PageKind {
      TEXT,
      CRAFTING_RECIPE,
      ARCANE_RECIPE,
      CRUCIBLE_RECIPE,
      INFUSION_RECIPE,
      INFUSION_ENCHANTMENT;
   }

   public static record Stage(List<ResearchDefinition.Page> pages, List<ContentId> prerequisites, int warp) {
      public Stage(List<ResearchDefinition.Page> pages, List<ContentId> prerequisites, int warp) {
         Objects.requireNonNull(pages, "pages");
         Objects.requireNonNull(prerequisites, "prerequisites");
         pages = List.copyOf(pages);
         prerequisites = List.copyOf(prerequisites);
         if (warp < 0) {
            throw new IllegalArgumentException("Warp cannot be negative");
         } else if (pages.isEmpty()) {
            throw new IllegalArgumentException("Research stage must have at least one page");
         } else {
            this.pages = pages;
            this.prerequisites = prerequisites;
            this.warp = warp;
         }
      }
   }
}
