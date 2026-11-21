package dev.visfox.forbiddenreforged.core.aspect;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.ArrayList;
import java.util.List;

public final class ForbiddenMagicAspectCatalog {
   public static final ContentId LUXURIA = id("luxuria");
   public static final ContentId INFERNUS = id("infernus");
   public static final ContentId SUPERBIA = id("superbia");
   public static final ContentId GULA = id("gula");
   public static final ContentId INVIDIA = id("invidia");
   public static final ContentId DESIDIA = id("desidia");
   public static final ContentId IRA = id("ira");
   private static final ContentId FLESH = concept("flesh");
   private static final ContentId HUNGER = concept("hunger");
   private static final ContentId FIRE = concept("fire");
   private static final ContentId MAGIC = concept("magic");
   private static final ContentId FLIGHT = concept("flight");
   private static final ContentId VOID = concept("void");
   private static final ContentId SENSES = concept("senses");
   private static final ContentId TRAP = concept("trap");
   private static final ContentId SOUL = concept("soul");
   private static final ContentId WEAPON = concept("weapon");

   private ForbiddenMagicAspectCatalog() {
   }

   public static List<AspectDefinition> definitions(boolean includeLuxuria) {
      List<AspectDefinition> definitions = new ArrayList<>();
      if (includeLuxuria) {
         definitions.add(aspect(LUXURIA, 16761294, AspectDefinition.BlendMode.ADDITIVE, FLESH, HUNGER));
      }

      definitions.add(aspect(INFERNUS, 16711680, AspectDefinition.BlendMode.ONE_MINUS_SOURCE_COLOR, FIRE, MAGIC));
      definitions.add(aspect(SUPERBIA, 9845247, AspectDefinition.BlendMode.ADDITIVE, FLIGHT, VOID));
      definitions.add(aspect(GULA, 13999174, AspectDefinition.BlendMode.ADDITIVE, HUNGER, VOID));
      definitions.add(aspect(INVIDIA, 47616, AspectDefinition.BlendMode.ADDITIVE, SENSES, HUNGER));
      definitions.add(aspect(DESIDIA, 7237230, AspectDefinition.BlendMode.ONE_MINUS_SOURCE_COLOR, TRAP, SOUL));
      definitions.add(aspect(IRA, 8848388, AspectDefinition.BlendMode.ONE_MINUS_SOURCE_COLOR, WEAPON, FIRE));
      return List.copyOf(definitions);
   }

   private static AspectDefinition aspect(ContentId id, int color, AspectDefinition.BlendMode blendMode, ContentId first, ContentId second) {
      return new AspectDefinition(id, color, blendMode, List.of(first, second), new ContentId(id.namespace(), "textures/aspects/" + id.path() + ".png"));
   }

   private static ContentId concept(String name) {
      return new ContentId("forbiddenmagic", "concept/" + name);
   }

   private static ContentId id(String path) {
      return new ContentId("forbiddenmagic", path);
   }
}
