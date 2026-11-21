package dev.visfox.forbiddenreforged.core.wand;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.List;

public final class CreativeWandCatalog {
   private static final CreativeWandCatalog.Definition PROFANE = definition("iron", "profane", 5000);
   private static final List<CreativeWandCatalog.Definition> DEFINITIONS = List.of(
      definition("thaumium", "tainted", 0),
      definition("thaumium", "infernal", 0),
      definition("void", "equivalent", 0),
      definition("orichalcum", "neutronium", 0),
      definition("orichalcum", "neutronium_staff", 0),
      PROFANE
   );

   private CreativeWandCatalog() {
   }

   public static List<CreativeWandCatalog.Definition> definitions() {
      return DEFINITIONS;
   }

   public static CreativeWandCatalog.Definition profane() {
      return PROFANE;
   }

   private static CreativeWandCatalog.Definition definition(String cap, String rod, int visPerPrimal) {
      return new CreativeWandCatalog.Definition(WandMaterialCatalog.capId(cap), WandMaterialCatalog.rodId(rod), visPerPrimal);
   }

   public static record Definition(ContentId cap, ContentId rod, int visPerPrimal) {
      public Definition(ContentId cap, ContentId rod, int visPerPrimal) {
         if (cap == null || rod == null) {
            throw new IllegalArgumentException("Creative wand cap and rod identifiers are required");
         } else if (visPerPrimal < 0) {
            throw new IllegalArgumentException("Creative wand Vis amount cannot be negative");
         } else {
            this.cap = cap;
            this.rod = rod;
            this.visPerPrimal = visPerPrimal;
         }
      }
   }
}
