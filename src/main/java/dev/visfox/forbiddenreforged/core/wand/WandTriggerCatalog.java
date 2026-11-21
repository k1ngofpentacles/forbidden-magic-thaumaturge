package dev.visfox.forbiddenreforged.core.wand;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.List;

public final class WandTriggerCatalog {
   private WandTriggerCatalog() {
   }

   public static WandTriggerCatalog.Definition hellfire() {
      return new WandTriggerCatalog.Definition(
         ContentId.parse("forbiddenmagic:wand_trigger/hellfire"),
         List.of(ContentId.parse("minecraft:obsidian"), ContentId.parse("minecraft:netherrack")),
         ContentId.parse("forbiddenmagic:research/hellfire"),
         ContentId.parse("forbiddenmagic:concept/fire"),
         2
      );
   }

   public static record Definition(ContentId id, List<ContentId> blocks, ContentId research, ContentId aspect, int visCost) {
      public Definition(ContentId id, List<ContentId> blocks, ContentId research, ContentId aspect, int visCost) {
         blocks = List.copyOf(blocks);
         this.id = id;
         this.blocks = blocks;
         this.research = research;
         this.aspect = aspect;
         this.visCost = visCost;
      }
   }
}
