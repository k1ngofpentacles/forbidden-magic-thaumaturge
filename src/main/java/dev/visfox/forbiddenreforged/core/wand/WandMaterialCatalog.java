package dev.visfox.forbiddenreforged.core.wand;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class WandMaterialCatalog {
   private static final String MOD = "forbiddenmagic";

   private WandMaterialCatalog() {
   }

   public static List<WandMaterialCatalog.RodDefinition> rods(boolean arsMagicaLoaded) {
      ArrayList<WandMaterialCatalog.RodDefinition> rods = new ArrayList<>();
      rods.add(rod("tainted", 150, "tainted_rod", 12, WandMaterialCatalog.RodUpdateKind.TAINTED, false, false, false, "textures/model/wand_rod_tainted.png"));
      rods.add(
         rod("infernal", 150, "infernal_rod", 12, WandMaterialCatalog.RodUpdateKind.INFERNAL, false, false, false, "textures/model/wand_rod_infernal.png")
      );
      rods.add(rod("profane", 50, "profane_rod", 12, WandMaterialCatalog.RodUpdateKind.PROFANE, false, false, false, "textures/model/wand_rod_profane.png"));
      if (arsMagicaLoaded) {
         rods.add(
            rod(
               "witchwood",
               100,
               "witchwood_rod",
               12,
               WandMaterialCatalog.RodUpdateKind.WITCHWOOD_WAND,
               false,
               false,
               false,
               "textures/model/wand_rod_witchwood.png"
            )
         );
         rods.add(
            rod(
               "witchwood",
               50,
               "witchwood_staff_rod",
               24,
               WandMaterialCatalog.RodUpdateKind.WITCHWOOD_STAFF,
               false,
               true,
               false,
               "textures/model/wand_rod_witchwood_staff.png"
            )
         );
      }

      rods.add(
         new WandMaterialCatalog.RodDefinition(
            "profaned",
            50,
            id("minecraft", "bedrock"),
            1000,
            WandMaterialCatalog.RodUpdateKind.NONE,
            false,
            false,
            false,
            id("forbiddenmagic", "textures/model/wand_rod_profaned.png")
         )
      );
      rods.add(
         rod("equivalent", 100, "equivalent_rod", 12, WandMaterialCatalog.RodUpdateKind.NONE, false, false, false, "textures/model/wand_rod_equivalent.png")
      );
      rods.add(
         new WandMaterialCatalog.RodDefinition(
            "neutronium",
            9001,
            id("minecraft", "bedrock"),
            1000,
            WandMaterialCatalog.RodUpdateKind.CREATIVE,
            true,
            false,
            false,
            id("forbiddenmagic", "textures/model/wand_rod_neutronium.png")
         )
      );
      rods.add(
         new WandMaterialCatalog.RodDefinition(
            "neutronium",
            9002,
            id("minecraft", "bedrock"),
            1000,
            WandMaterialCatalog.RodUpdateKind.CREATIVE,
            true,
            true,
            false,
            id("forbiddenmagic", "textures/model/wand_rod_neutronium.png")
         )
      );
      return List.copyOf(rods);
   }

   public static List<WandMaterialCatalog.CapDefinition> caps() {
      return List.of(
         new WandMaterialCatalog.CapDefinition(
            "orichalcum", 0.0F, List.of(), 0.0F, id("minecraft", "command_block"), 1000, id("forbiddenmagic", "textures/model/wand_cap_orichalcum.png")
         ),
         new WandMaterialCatalog.CapDefinition(
            "alchemical",
            0.9F,
            List.of(id("forbiddenmagic", "concept/water")),
            0.8F,
            id("forbiddenmagic", "alchemical_cap"),
            7,
            id("forbiddenmagic", "textures/model/wand_cap_alchemical.png")
         ),
         new WandMaterialCatalog.CapDefinition(
            "vinteum", 0.9F, List.of(), 0.0F, id("forbiddenmagic", "vinteum_cap"), 6, id("forbiddenmagic", "textures/model/wand_cap_vinteum.png")
         ),
         new WandMaterialCatalog.CapDefinition(
            "manasteel", 0.9F, List.of(), 0.0F, id("forbiddenmagic", "manasteel_cap"), 6, id("forbiddenmagic", "textures/model/wand_cap_manasteel.png")
         ),
         new WandMaterialCatalog.CapDefinition(
            "elementium", 0.8F, List.of(), 0.0F, id("forbiddenmagic", "elementium_cap"), 9, id("forbiddenmagic", "textures/model/wand_cap_elementium.png")
         ),
         new WandMaterialCatalog.CapDefinition(
            "terrasteel", 1.8F, List.of(), 0.0F, id("forbiddenmagic", "terrasteel_cap"), 1, id("forbiddenmagic", "textures/model/wand_cap_terrasteel.png")
         )
      );
   }

   public static ContentId rodId(String tag) {
      return materialId("wand_rod/", tag);
   }

   public static ContentId capId(String tag) {
      return materialId("wand_cap/", tag);
   }

   public static String rodTag(ContentId id) {
      return materialTag(id, "wand_rod/");
   }

   public static String capTag(ContentId id) {
      return materialTag(id, "wand_cap/");
   }

   private static ContentId materialId(String prefix, String tag) {
      Objects.requireNonNull(tag, "tag");
      if (!tag.isBlank() && tag.indexOf(47) < 0) {
         return id("forbiddenmagic", prefix + tag);
      } else {
         throw new IllegalArgumentException("Invalid wand material tag: " + tag);
      }
   }

   private static String materialTag(ContentId id, String prefix) {
      Objects.requireNonNull(id, "id");
      if ("forbiddenmagic".equals(id.namespace()) && id.path().startsWith(prefix)) {
         String tag = id.path().substring(prefix.length());
         if (!tag.isBlank() && tag.indexOf(47) < 0) {
            return tag;
         } else {
            throw new IllegalArgumentException("Unsupported wand material identifier: " + id);
         }
      } else {
         throw new IllegalArgumentException("Unsupported wand material identifier: " + id);
      }
   }

   private static WandMaterialCatalog.RodDefinition rod(
      String tag,
      int capacity,
      String item,
      int cost,
      WandMaterialCatalog.RodUpdateKind update,
      boolean creative,
      boolean staff,
      boolean sceptre,
      String texture
   ) {
      return new WandMaterialCatalog.RodDefinition(
         tag, capacity, id("forbiddenmagic", item), cost, update, creative, staff, sceptre, id("forbiddenmagic", texture)
      );
   }

   private static ContentId id(String namespace, String path) {
      return new ContentId(namespace, path);
   }

   public static record CapDefinition(String tag, float multiplier, List<ContentId> aspects, float discount, ContentId item, int cost, ContentId texture) {
      public CapDefinition(String tag, float multiplier, List<ContentId> aspects, float discount, ContentId item, int cost, ContentId texture) {
         aspects = List.copyOf(aspects);
         this.tag = tag;
         this.multiplier = multiplier;
         this.aspects = aspects;
         this.discount = discount;
         this.item = item;
         this.cost = cost;
         this.texture = texture;
      }
   }

   public static record RodDefinition(
      String tag,
      int capacity,
      ContentId item,
      int cost,
      WandMaterialCatalog.RodUpdateKind update,
      boolean creative,
      boolean staff,
      boolean sceptre,
      ContentId texture
   ) {
   }

   public static enum RodUpdateKind {
      TAINTED,
      INFERNAL,
      PROFANE,
      WITCHWOOD_WAND,
      WITCHWOOD_STAFF,
      CREATIVE,
      NONE;
   }
}
