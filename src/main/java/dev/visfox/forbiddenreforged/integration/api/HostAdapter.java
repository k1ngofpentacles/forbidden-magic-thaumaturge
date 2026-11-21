package dev.visfox.forbiddenreforged.integration.api;

import dev.visfox.forbiddenreforged.core.aspect.AspectDefinition;
import dev.visfox.forbiddenreforged.core.recipe.RecipeDefinition;
import dev.visfox.forbiddenreforged.core.research.ResearchCategoryDefinition;
import dev.visfox.forbiddenreforged.core.research.ResearchDefinition;
import java.util.List;

public interface HostAdapter {
   HostProfile profile();

   void registerAspectTags();

   boolean crystalwellUsesShardTag();

   void initializeRuntime();

   default List<String> aspectDiagnostics() {
      return List.of();
   }

   void registerAspects(List<AspectDefinition> var1);

   void registerRecipes(List<RecipeDefinition> var1);

   void registerResearch(List<ResearchCategoryDefinition> var1, List<ResearchDefinition> var2);
}
