package dev.visfox.forbiddenreforged.integration.thaumaturge;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import dev.visfox.forbiddenreforged.core.model.ContentId;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * Resolves the core's semantic aspect identifiers to Thaumaturge aspects.
 * <ul>
 *   <li>{@code forbiddenmagic:concept/<name>} names a TC4 concept; it maps to the closest Thaumaturge aspect.</li>
 *   <li>{@code forbiddenmagic:<sin>} are this mod's own data-driven aspects; {@code infernus} is Thaumic Additions CE's
 *   {@code thaumadditions:infernum} (this mod ships a fallback copy for packs without it).</li>
 *   <li>{@code thaumcraft:<tc4 tag>} (used by a few core tables) maps like the concepts.</li>
 * </ul>
 * The same table drives the datapack generator ({@code tools/gen_data.py}); keep the two in step.
 */
public final class TtAspects {
    public static final String T = "thaumaturge";

    /** TC4 concept or tag name -> Thaumaturge aspect path. */
    public static final Map<String, String> CONCEPTS = Map.ofEntries(
            Map.entry("air", "aer"), Map.entry("earth", "terra"), Map.entry("fire", "ignis"), Map.entry("water", "aqua"),
            Map.entry("order", "ordo"), Map.entry("entropy", "perditio"),
            Map.entry("aura", "auram"), Map.entry("beast", "bestia"), Map.entry("craft", "fabrico"), Map.entry("crystal", "vitreus"),
            Map.entry("darkness", "tenebrae"), Map.entry("eldritch", "alienis"), Map.entry("energy", "potentia"),
            Map.entry("exchange", "permutatio"), Map.entry("flesh", "forbiddenmagic:corpus"), Map.entry("flight", "volatus"),
            Map.entry("greed", "desiderium"), Map.entry("heal", "victus"), Map.entry("hunger", "desiderium"),
            Map.entry("life", "victus"), Map.entry("magic", "praecantatio"), Map.entry("mechanism", "machina"),
            Map.entry("metal", "metallum"), Map.entry("mind", "cognitio"), Map.entry("mine", "instrumentum"),
            Map.entry("plant", "herba"), Map.entry("poison", "mortuus"), Map.entry("senses", "sensus"),
            Map.entry("soul", "spiritus"), Map.entry("taint", "vitium"), Map.entry("tool", "instrumentum"),
            Map.entry("trap", "vinculum"), Map.entry("travel", "motus"), Map.entry("tree", "herba"),
            Map.entry("void", "vacuos"), Map.entry("weapon", "aversio"), Map.entry("cloth", "fabrico"),
            Map.entry("slime", "aqua"), Map.entry("light", "lux"), Map.entry("cold", "gelum"), Map.entry("death", "mortuus"),
            Map.entry("undead", "exanimis"), Map.entry("man", "humanus"), Map.entry("armor", "praemunio"),
            Map.entry("motion", "motus"), Map.entry("glass", "vitreus"), Map.entry("weather", "aer"),
            // TC4 Latin tags that the core uses directly
            Map.entry("aer", "aer"), Map.entry("terra", "terra"), Map.entry("ignis", "ignis"), Map.entry("aqua", "aqua"),
            Map.entry("ordo", "ordo"), Map.entry("perditio", "perditio"), Map.entry("corpus", "forbiddenmagic:corpus"),
            Map.entry("mortuus", "mortuus"), Map.entry("bestia", "bestia"), Map.entry("pannus", "fabrico"),
            Map.entry("herba", "herba"), Map.entry("volatus", "volatus"), Map.entry("sensus", "sensus"),
            Map.entry("limus", "aqua"), Map.entry("lucrum", "desiderium"), Map.entry("alienis", "alienis"),
            Map.entry("venenum", "mortuus"), Map.entry("praecantatio", "praecantatio"), Map.entry("auram", "auram"),
            Map.entry("vitium", "vitium"), Map.entry("cognitio", "cognitio"), Map.entry("fames", "desiderium"),
            Map.entry("telum", "aversio"), Map.entry("sano", "victus"), Map.entry("tutamen", "praemunio"),
            Map.entry("iter", "motus"), Map.entry("messis", "herba"), Map.entry("perfodio", "instrumentum"));

    public static final ResourceLocation INFERNUM = ResourceLocation.fromNamespaceAndPath("thaumadditions", "infernum");

    private TtAspects() {
    }

    /** The Thaumaturge aspect id for a semantic id. */
    public static ResourceLocation resolveId(ContentId id) {
        Objects.requireNonNull(id, "id");
        String ns = id.namespace();
        String path = id.path();
        if ("forbiddenmagic".equals(ns)) {
            if (path.startsWith("concept/")) {
                return concept(path.substring("concept/".length()));
            }
            if ("infernus".equals(path)) {
                return INFERNUM;
            }
            return ResourceLocation.fromNamespaceAndPath(ns, path);
        }
        if ("thaumcraft".equals(ns)) {
            return concept(path);
        }
        return ResourceLocation.fromNamespaceAndPath(ns, path);
    }

    private static ResourceLocation concept(String name) {
        String mapped = CONCEPTS.get(name);
        if (mapped == null) {
            throw new IllegalArgumentException("No Thaumaturge aspect for TC4 concept '" + name + "'");
        }
        return mapped.indexOf(':') >= 0 ? ResourceLocation.parse(mapped) : ResourceLocation.fromNamespaceAndPath(T, mapped);
    }

    public static ResourceKey<IAspect> key(ContentId id) {
        return ResourceKey.create(IAspect.REGISTRY_KEY, resolveId(id));
    }

    public static Optional<Holder.Reference<IAspect>> holder(HolderLookup.Provider registries, ContentId id) {
        return registries.lookup(IAspect.REGISTRY_KEY).flatMap(lookup -> lookup.get(key(id)));
    }

    private static final Map<String, String> PRIMAL_CONCEPTS = Map.of(
            "aer", "air", "terra", "earth", "ignis", "fire", "aqua", "water", "ordo", "order", "perditio", "entropy");

    /** Semantic ids of the six primals, in Thaumaturge's order (aer, ignis, aqua, terra, ordo, perditio). */
    public static final List<ContentId> PRIMALS = List.of("aer", "ignis", "aqua", "terra", "ordo", "perditio").stream()
            .map(p -> new ContentId("forbiddenmagic", "concept/" + PRIMAL_CONCEPTS.get(p))).toList();

    /** Back from a Thaumaturge aspect to the core's semantic id: primals become concepts, infernum becomes infernus. */
    public static ContentId toContentId(ResourceLocation aspect) {
        if (aspect.equals(INFERNUM)) {
            return new ContentId("forbiddenmagic", "infernus");
        }
        if (T.equals(aspect.getNamespace()) && PRIMAL_CONCEPTS.containsKey(aspect.getPath())) {
            return new ContentId("forbiddenmagic", "concept/" + PRIMAL_CONCEPTS.get(aspect.getPath()));
        }
        return new ContentId(aspect.getNamespace(), aspect.getPath());
    }
}
