package dev.visfox.forbiddenreforged;

import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;

public final class FmWandTriggers {
   private FmWandTriggers() {
   }

   public static void register() {
      HostAdapterRegistry.requireWandRegistration().registerWandTriggers();
   }
}
