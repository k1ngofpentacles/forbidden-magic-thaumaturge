package dev.visfox.forbiddenreforged.core.model;

import java.util.Objects;

public final class HostContent {
   private HostContent() {
   }

   public static ContentId item(String key) {
      return reference("item", key);
   }

   public static ContentId tag(String key) {
      return reference("tag", key);
   }

   private static ContentId reference(String kind, String key) {
      Objects.requireNonNull(key, "key");
      if (key.isBlank()) {
         throw new IllegalArgumentException("Host content key cannot be blank");
      } else {
         return new ContentId("host", kind + "/" + key);
      }
   }
}
