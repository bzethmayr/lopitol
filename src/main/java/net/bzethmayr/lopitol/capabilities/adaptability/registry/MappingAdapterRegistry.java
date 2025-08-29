package net.bzethmayr.lopitol.capabilities.adaptability.registry;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.DynamicallyRegisteringAdaptable;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toCollection;
import static java.util.stream.Collectors.toSet;
import static net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.noArgs;
import static net.zethmayr.fungu.core.SuppressionConstants.ACTUALLY_CHECKED;

/**
 * An adapter registry implemented over a two-level map by {@link Type}.
 * This class and its direct extensions generally perform no explicit safety checks,
 * although adaptations may still include their own.
 */
public class MappingAdapterRegistry<R extends MappingAdapterRegistry<R>> implements DynamicallyRegisteringAdaptable<R>, AdapterRegistry<R>, ListsAdapterRegistry {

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
        this.registerSelfAdaptation(ListsAdapterRegistry.class, noArgs(s -> this));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public <S extends Adaptable<S>, T> void registerAdaptation(TypeToken<S> source, TypeToken<T> target, Adaptation<S, T> adapts) {
        adapters.computeIfAbsent(source.getType(), k -> branchCtor.get())
                .putIfAbsent(target.getType(), adapts);
    }

    /**
     * {@inheritDoc}
     */
    @SuppressWarnings(ACTUALLY_CHECKED)
    @Override
    public <S extends Adaptable<S>, T> Adaptation<S, T> findAdaptation(TypeToken<S> source, TypeToken<T> target, Object... arguments) {
        return (Adaptation<S, T>) adapters.getOrDefault(source.getType(), emptyBranch)
                .getOrDefault(target.getType(), null);
    }

    @Override
    public <S extends Adaptable<S>> Set<Type> getTargetsFrom(final TypeToken<S> source) {
        return adapters.getOrDefault(source.getType(), emptyBranch).keySet()
                .stream()
                .filter(Objects::nonNull)
                .collect(toCollection(HashSet::new));
    }

    @Override
    public <T> Set<Type> getSourcesFor(final TypeToken<T> target) {
        return adapters.entrySet().stream()
                .filter(e -> e.getKey() != null && e.getValue() != null)
                .filter(e -> e.getValue().containsKey(target.getType()))
                .map(Entry::getKey)
                .collect(toCollection(HashSet::new));
    }

    @Override
    public AdapterRegistry<?> getAdapterRegistry() {
        return this;
    }
}
