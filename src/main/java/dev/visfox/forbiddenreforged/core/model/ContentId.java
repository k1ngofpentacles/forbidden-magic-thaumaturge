package dev.visfox.forbiddenreforged.core.model;

import java.util.Objects;
import java.util.regex.Pattern;

public record ContentId(String namespace, String path) implements Comparable<ContentId> {
   private static final Pattern NAMESPACE = Pattern.compile("[a-z0-9_.-]+");
   private static final Pattern PATH = Pattern.compile("[a-z0-9/._-]+");

   public ContentId(String namespace, String path) {
      Objects.requireNonNull(namespace, "namespace");
      Objects.requireNonNull(path, "path");
      if (!NAMESPACE.matcher(namespace).matches()) {
         throw new IllegalArgumentException("Invalid content namespace: " + namespace);
      } else if (PATH.matcher(path).matches() && !path.startsWith("/") && !path.endsWith("/")) {
         this.namespace = namespace;
         this.path = path;
      } else {
         throw new IllegalArgumentException("Invalid content path: " + path);
      }
   }

   public static ContentId parse(String value) {
      Objects.requireNonNull(value, "value");
      int separator = value.indexOf(58);
      if (separator > 0 && separator == value.lastIndexOf(58) && separator != value.length() - 1) {
         return new ContentId(value.substring(0, separator), value.substring(separator + 1));
      } else {
         throw new IllegalArgumentException("Expected a namespaced identifier, got: " + value);
      }
   }

   public int compareTo(ContentId other) {
      int namespaceOrder = this.namespace.compareTo(other.namespace);
      return namespaceOrder != 0 ? namespaceOrder : this.path.compareTo(other.path);
   }

   @Override
   public String toString() {
      return this.namespace + ":" + this.path;
   }
}
