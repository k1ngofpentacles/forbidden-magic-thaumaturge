import java.lang.reflect.*;
import java.util.*;
import dev.visfox.forbiddenreforged.core.aspect.*;
import dev.visfox.forbiddenreforged.core.recipe.*;
import dev.visfox.forbiddenreforged.core.research.*;
import dev.visfox.forbiddenreforged.core.wand.*;
import dev.visfox.forbiddenreforged.core.model.*;

/** Dumps the shared core catalogs (default config) to tools/catalog.json; see tools/README.md. */
public class CatalogDump {
  static String q(String s){return "\""+s.replace("\\","\\\\").replace("\"","\\\"")+"\"";}
  static String j(Object o) throws Exception {
    if (o==null) return "null";
    if (o instanceof String s) return q(s);
    if (o instanceof Number || o instanceof Boolean) return o.toString();
    if (o instanceof ContentId c) return q(c.toString());
    if (o instanceof Enum<?> e) return q(e.name());
    if (o instanceof Optional<?> op) return op.isPresent()? j(op.get()) : "null";
    if (o instanceof Collection<?> c) { StringJoiner sj=new StringJoiner(",","[","]"); for(Object x:c) sj.add(j(x)); return sj.toString(); }
    if (o instanceof Map<?,?> m) { StringJoiner sj=new StringJoiner(",","{","}"); for(var e:m.entrySet()) sj.add(q(String.valueOf(e.getKey()))+":"+j(e.getValue())); return sj.toString(); }
    if (o instanceof AspectDefinition.Cost c) return j(c.amounts());
    Class<?> k=o.getClass();
    StringJoiner sj=new StringJoiner(",","{","}");
    sj.add("\"$type\":"+q(k.getSimpleName()));
    if (k.isRecord()) { for (RecordComponent rc: k.getRecordComponents()) { Method m=rc.getAccessor(); m.setAccessible(true); sj.add(q(rc.getName())+":"+j(m.invoke(o))); } }
    else sj.add("\"$str\":"+q(o.toString()));
    return sj.toString();
  }
  public static void main(String[] a) throws Exception {
    StringBuilder sb=new StringBuilder("{");
    sb.append("\"aspects\":").append(j(ForbiddenMagicAspectCatalog.definitions(true))).append(",");
    sb.append("\"recipes\":").append(j(ForbiddenMagicRecipeCatalog.definitions(new ForbiddenMagicRecipeCatalog.Options(true,true,true,0,false,false)))).append(",");
    sb.append("\"category\":").append(j(ForbiddenMagicResearchCatalog.category())).append(",");
    sb.append("\"research\":").append(j(ForbiddenMagicResearchCatalog.definitions(new ForbiddenMagicResearchCatalog.Options(true,true,false,true,false,false)))).append(",");
    sb.append("\"rods\":").append(j(WandMaterialCatalog.rods(false))).append(",");
    sb.append("\"caps\":").append(j(WandMaterialCatalog.caps())).append(",");
    sb.append("\"blink\":").append(j(BlinkFocusCatalog.definitions())).append(",");
    sb.append("\"blinkPresentation\":").append(j(BlinkFocusCatalog.presentation())).append(",");
    sb.append("\"creativeWands\":").append(j(CreativeWandCatalog.definitions())).append(",");
    sb.append("\"triggers\":").append(j(WandTriggerCatalog.class.getDeclaredMethods().length));
    sb.append("}");
    System.out.println(sb);
  }
}
