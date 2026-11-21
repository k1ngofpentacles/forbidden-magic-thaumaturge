package dev.visfox.forbiddenreforged.core.wand;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.List;

public final class BlinkFocusCatalog {
   private static final BlinkFocusCatalog.Presentation PRESENTATION = new BlinkFocusCatalog.Presentation(
      "BL", 9474192, ContentId.parse("forbiddenmagic:item/blink_focus"), ContentId.parse("forbiddenmagic:item/blink_focus_ornament")
   );
   private static final List<BlinkFocusCatalog.Definition> DEFINITIONS = List.of(
      new BlinkFocusCatalog.Definition(
         BlinkFocusRules.Upgrade.HELLFIRE,
         "hellfire",
         ContentId.parse("forbiddenmagic:textures/misc/hellfire.png"),
         List.of(new BlinkFocusRules.VisCost(ContentId.parse("forbiddenmagic:infernus"), 1))
      ),
      new BlinkFocusCatalog.Definition(
         BlinkFocusRules.Upgrade.PANDEMONIUM,
         "pandemonium",
         ContentId.parse("forbiddenmagic:textures/misc/pandemonium.png"),
         List.of(new BlinkFocusRules.VisCost(ContentId.parse("forbiddenmagic:concept/darkness"), 1))
      )
   );

   private BlinkFocusCatalog() {
   }

   public static BlinkFocusCatalog.Presentation presentation() {
      return PRESENTATION;
   }

   public static List<BlinkFocusCatalog.Definition> definitions() {
      return DEFINITIONS;
   }

   public static BlinkFocusCatalog.Definition hellfire() {
      return DEFINITIONS.get(0);
   }

   public static BlinkFocusCatalog.Definition pandemonium() {
      return DEFINITIONS.get(1);
   }

   public static record Definition(BlinkFocusRules.Upgrade upgrade, String name, ContentId texture, List<BlinkFocusRules.VisCost> visCosts) {
      public Definition(BlinkFocusRules.Upgrade upgrade, String name, ContentId texture, List<BlinkFocusRules.VisCost> visCosts) {
         if (upgrade != null && name != null && !name.isBlank() && texture != null) {
            visCosts = List.copyOf(visCosts);
            this.upgrade = upgrade;
            this.name = name;
            this.texture = texture;
            this.visCosts = visCosts;
         } else {
            throw new IllegalArgumentException("Blink Focus upgrade metadata is incomplete");
         }
      }
   }

   public static record Presentation(String sortingPrefix, int color, ContentId focusTexture, ContentId ornamentTexture) {
      public Presentation(String sortingPrefix, int color, ContentId focusTexture, ContentId ornamentTexture) {
         if (sortingPrefix != null && focusTexture != null && ornamentTexture != null) {
            this.sortingPrefix = sortingPrefix;
            this.color = color;
            this.focusTexture = focusTexture;
            this.ornamentTexture = ornamentTexture;
         } else {
            throw new IllegalArgumentException("Blink Focus presentation metadata is incomplete");
         }
      }
   }
}
