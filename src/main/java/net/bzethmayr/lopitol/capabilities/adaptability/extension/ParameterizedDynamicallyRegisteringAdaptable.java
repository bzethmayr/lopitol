package net.bzethmayr.lopitol.capabilities.adaptability.extension;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.annotation.Implementation;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import static net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry.adaptRegistered;
import static net.zethmayr.fungu.core.SuppressionConstants.CHECK_ASSURED;

/**
 * Describes {@link Adaptable adaptable}s that
 * know their own type parameterization and
 * have their adapter registry injected
 * from somewhere.
 * @param <P> use-specific type parameters.
 * @param <S> own type.
 */
@Implementation
public interface ParameterizedDynamicallyRegisteringAdaptable<P, S extends ParameterizedDynamicallyRegisteringAdaptable<P, S>>
        extends DynamicallyRegisteringAdaptable<S>, ParameterizedAdaptable<P, S> {

    /**
     * {@inheritDoc}
     * Uses adaptations specific to own type parameterization.
     */
    @Override
    @SuppressWarnings(CHECK_ASSURED)
    default <T> T adaptTo(final TypeToken<T> target, final Object... arguments) {
        return adaptRegistered(getTypeToken(), (S) this, getAdapterRegistry(), target, arguments);
    }

    @Override
    default <T> void registerSelfAdaptation(final TypeToken<T> target, final Adaptation<S, T> adapts) {
        getAdapterRegistry().registerAdaptation(getTypeToken(), target, adapts);
    }
}
