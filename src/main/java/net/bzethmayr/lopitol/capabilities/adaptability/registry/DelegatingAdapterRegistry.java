package net.bzethmayr.lopitol.capabilities.adaptability.registry;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.DynamicallyRegisteringAdaptable;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toCollection;
import static net.zethmayr.fungu.core.ExceptionFactory.becauseIllegal;

/**
 * An adapter registry implemented
 * over a series of other registries.
 * This class performs no explicit safety checks,
 * although adaptations may still include their own.
 */
public final class DelegatingAdapterRegistry implements DynamicallyRegisteringAdaptable<DelegatingAdapterRegistry>,
        AdapterRegistry<DelegatingAdapterRegistry>, ListsAdapterRegistry {

    private final AdapterRegistry<?> primary;
    private final AdapterRegistry<?>[] allRegistries;
    private final ListsAdapterRegistry[] lists;

    /**
     * Creates a registry that performs lookups over all registries provided.
     * The primary registry, if provided, is used for registration.
     *
     * @param primary the primary registry, if any
     * @param additional additional registries
     */
    public DelegatingAdapterRegistry(final AdapterRegistry<?> primary, final AdapterRegistry<?>... additional) {
        this.primary = primary;
        allRegistries = Stream.concat(Stream.of(primary), Stream.of(additional))
                .filter(Objects::nonNull)
                .toArray(AdapterRegistry[]::new);
        if (allRegistries.length == 0) {
            throw becauseIllegal("At least one registry must be provided - refusing to create no-op instance");
        }
        lists = Stream.of(allRegistries)
                .map(r -> r.adaptTo(ListsAdapterRegistry.class))
                .filter(Objects::nonNull)
                .toArray(ListsAdapterRegistry[]::new);
        registerSelfAdaptation(ListsAdapterRegistry.class, Adaptable.noArgs(x -> this));
    }

    @Override
    public AdapterRegistry<?> getAdapterRegistry() {
        return this;
    }

    /**
     * {@inheritDoc}
     * This implementation delegates to the first registry provided, if any.
     */
    @Override
    public <S extends Adaptable<S>, T> void registerAdaptation(
            TypeToken<S> source, TypeToken<T> target, Adaptation<S, T> adapts
    ) {
        Optional.ofNullable(primary)
                .ifPresent(p -> p.registerAdaptation(source, target, adapts));
    }

    /**
     * {@inheritDoc}
     * This implementation checks the registries provided, in order.
     */
    @Override
    public <S extends Adaptable<S>, T> Adaptation<S, T> findAdaptation(
            final TypeToken<S> source, final TypeToken<T> target, final Object... arguments
    ) {
        return Stream.of(allRegistries)
                .map(r -> r.findAdaptation(source, target, arguments))
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    @Override
    public <S extends Adaptable<S>> Set<Type> getTargetsFrom(TypeToken<S> source) {
        return Stream.of(lists)
                .flatMap(r -> r.getTargetsFrom(source).stream())
                .collect(toCollection(HashSet::new));
    }

    @Override
    public <T> Set<Type> getSourcesFor(TypeToken<T> target) {
        return Stream.of(lists)
                .flatMap(r -> r.getSourcesFor(target).stream())
                .collect(toCollection(HashSet::new));
    }
}
