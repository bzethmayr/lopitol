package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.Adaptation;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import static net.zethmayr.fungu.core.ExceptionFactory.becauseIllegal;

public class DelegatingAdapterRegistry implements Adaptable<DelegatingAdapterRegistry>, AdapterRegistry<DelegatingAdapterRegistry> {

    private final AdapterRegistry<?> primary;
    private final AdapterRegistry<?>[] allRegistries;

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
}
