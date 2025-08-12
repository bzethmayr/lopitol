package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.Adaptation;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.function.Supplier;

import static net.zethmayr.fungu.core.SuppressionConstants.LOCAL_CONVENTION;

/**
 * An adapter registry implemented over a two-level map by {@link Type}.
 */
public class MappingAdapterRegistry extends AdapterRegistryBase {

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
    protected <A extends Adaptable<A>, R> void registerTypeAdaptation(Type source, Type target, Adaptation<A, R> adapts) {
        adapters.computeIfAbsent(source, k -> branchCtor.get())
                .putIfAbsent(target, adapts);

    }

    /**
     * {@inheritDoc}
     */
    @SuppressWarnings(LOCAL_CONVENTION)
    @Override
    protected <A extends Adaptable<A>, R> Adaptation<A, R> findTypeAdaptation(Type source, Type target, Object... arguments) {
        return (Adaptation<A, R>) adapters.getOrDefault(source, emptyBranch)
                .getOrDefault(target, null);
    }
}
