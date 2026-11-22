package dev.visfox.forbiddenreforged.integration.botania;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;

/**
 * Aspect pickers for the Botania flowers. The lists are derived once per aspect registry (it only changes when the
 * datapacks reload) and reused, so a flower's pulse costs a couple of array reads.
 */
final class FlowerAspects {
    private static Registry<IAspect> cachedFor;
    private static List<Holder<IAspect>> all = List.of();
    private static List<Holder<IAspect>> primals = List.of();
    private static List<Holder<IAspect>> compounds = List.of();

    private FlowerAspects() {
    }

    private static synchronized void ensure(ServerLevel level) {
        Registry<IAspect> registry = level.registryAccess().registryOrThrow(IAspect.REGISTRY_KEY);
        if (registry == cachedFor) {
            return;
        }
        List<Holder<IAspect>> a = new ArrayList<>();
        List<Holder<IAspect>> p = new ArrayList<>();
        List<Holder<IAspect>> c = new ArrayList<>();
        registry.holders().forEach(holder -> {
            a.add(holder);
            (holder.value().isPrimal() ? p : c).add(holder);
        });
        all = List.copyOf(a);
        primals = List.copyOf(p);
        compounds = List.copyOf(c);
        cachedFor = registry;
    }

    /** Any aspect, as TC4's {@code Aspect.aspects.values()}. */
    static Holder<IAspect> any(ServerLevel level, RandomSource random) {
        ensure(level);
        return all.get(random.nextInt(all.size()));
    }

    static Holder<IAspect> primal(ServerLevel level, RandomSource random) {
        ensure(level);
        return primals.get(random.nextInt(primals.size()));
    }

    static Holder<IAspect> compound(ServerLevel level, RandomSource random) {
        ensure(level);
        return compounds.isEmpty() ? primals.get(random.nextInt(primals.size())) : compounds.get(random.nextInt(compounds.size()));
    }

    static Holder<IAspect> auram(ServerLevel level) {
        return level.registryAccess().registryOrThrow(IAspect.REGISTRY_KEY).getHolderOrThrow(TTAspects.AURAM);
    }
}
