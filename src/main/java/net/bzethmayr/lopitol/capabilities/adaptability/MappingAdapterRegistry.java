package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.Adaptation;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.function.Supplier;

import static net.zethmayr.fungu.core.SuppressionConstants.ACTUALLY_CHECKED;

/**
 * An adapter registry implemented over a two-level map by {@link Type}.
 */
public class MappingAdapterRegistry implements AdapterRegistry {

    private final Map<Type, Map<Type, Adaptation<?, ?>>> adapters;
    private final Supplier<Map<Type, Adaptation<?, ?>>> branchCtor;
    private final Map<Type, Adaptation<?, ?>> emptyBranch;

    /**
     * Creates a new registry
     * using given root and branch map constructors.
     * @param rootCtor used once to create the root map.
     * @param branchCtor used to create each sub-map.
     */
    public MappingAdapterRegistry(
            final Supplier<Map<Type, Map<Type, Adaptation<?, ?>>>> rootCtor,
            final Supplier<Map<Type, Adaptation<?, ?>>> branchCtor
    ) {
        this.adapters = rootCtor.get();
        this.branchCtor = branchCtor;
        emptyBranch = branchCtor.get();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public <A extends Adaptable<A>, R> void registerAdaptation(TypeToken<A> source, TypeToken<R> target, Adaptation<A, R> adapts) {
        adapters.computeIfAbsent(source.getType(), k -> branchCtor.get())
                .putIfAbsent(target.getType(), adapts);

    }

    /**
     * {@inheritDoc}
     */
    @SuppressWarnings(ACTUALLY_CHECKED)
    @Override
    public <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(TypeToken<A> source, TypeToken<R> target, Object... arguments) {
        return (Adaptation<A, R>) adapters.getOrDefault(source.getType(), emptyBranch)
                .getOrDefault(target.getType(), null);
    }
}
