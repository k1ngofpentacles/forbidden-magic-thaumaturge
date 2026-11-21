package dev.visfox.forbiddenreforged.integration.api;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.Map;
import java.util.Objects;

public record HostProfile(ContentId id, String hostVersion, String minecraftVersion, Map<HostProfile.Feature, HostProfile.FeatureSupport> features) {
   public HostProfile(ContentId id, String hostVersion, String minecraftVersion, Map<HostProfile.Feature, HostProfile.FeatureSupport> features) {
      Objects.requireNonNull(id, "id");
      Objects.requireNonNull(hostVersion, "hostVersion");
      Objects.requireNonNull(minecraftVersion, "minecraftVersion");
      Objects.requireNonNull(features, "features");
      if (!hostVersion.isBlank() && !minecraftVersion.isBlank()) {
         features = Map.copyOf(features);
         this.id = id;
         this.hostVersion = hostVersion;
         this.minecraftVersion = minecraftVersion;
         this.features = features;
      } else {
         throw new IllegalArgumentException("Host and Minecraft versions cannot be blank");
      }
   }

   public HostProfile.FeatureSupport supportOf(HostProfile.Feature feature) {
      Objects.requireNonNull(feature, "feature");
      return this.features.getOrDefault(feature, HostProfile.FeatureSupport.unsupported("Not declared by this adapter"));
   }

   public static enum Feature {
      ASPECT_REGISTRATION,
      ASPECT_DIAGNOSTICS,
      ASPECT_PRESENTATION,
      RUNTIME_BOOTSTRAP,
      MORPH_TOOL_RUNTIME,
      WAND_INSPECTION,
      ACCESSORY_INTEGRATION,
      TAINT_BLOCK_SERVICES,
      ENCHANTMENT_EFFECTS,
      SCRIBING_RUNTIME,
      ITEM_PROPERTIES,
      ITEM_FACTORIES,
      BLOCK_ENTITY_IMPLEMENTATION,
      ASPECT_RECIPE_DERIVATION,
      ASPECT_SCAN_TARGETS,
      RESEARCH_ENTRIES,
      RESEARCH_STAGES,
      ARCANE_RECIPES,
      CRAFTING_RECIPE_REFERENCES,
      CRUCIBLE_RECIPES,
      INFUSION_RECIPES,
      INFUSION_ENCHANTMENTS,
      WAND_RODS,
      WAND_CAPS,
      WAND_TRIGGERS,
      OPTIONAL_ENCHANTMENT_INTEGRATION,
      WAND_VIS_STORAGE,
      WAND_PARTS,
      FOCI_OR_SPELLS,
      ESSENTIA_STORAGE,
      ESSENTIA_TRANSPORT,
      WARP_POOLS,
      STICKY_WARP,
      TAINT_ORIGINS,
      ENTITY_ASPECTS,
      ENTITY_CLASSIFICATION,
      VILLAGER_TRADES,
      CREATIVE_CONTENT;
   }

   public static record FeatureSupport(HostProfile.SupportLevel level, String notes) {
      public FeatureSupport(HostProfile.SupportLevel level, String notes) {
         Objects.requireNonNull(level, "level");
         Objects.requireNonNull(notes, "notes");
         this.level = level;
         this.notes = notes;
      }

      public static HostProfile.FeatureSupport nativeSupport(String notes) {
         return new HostProfile.FeatureSupport(HostProfile.SupportLevel.NATIVE, notes);
      }

      public static HostProfile.FeatureSupport adapted(String notes) {
         return new HostProfile.FeatureSupport(HostProfile.SupportLevel.ADAPTED, notes);
      }

      public static HostProfile.FeatureSupport partial(String notes) {
         return new HostProfile.FeatureSupport(HostProfile.SupportLevel.PARTIAL, notes);
      }

      public static HostProfile.FeatureSupport unsupported(String notes) {
         return new HostProfile.FeatureSupport(HostProfile.SupportLevel.UNSUPPORTED, notes);
      }
   }

   public static enum SupportLevel {
      NATIVE,
      ADAPTED,
      PARTIAL,
      UNSUPPORTED;
   }
}
