package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.types.meta.TypeToken;

import static net.bzethmayr.lopitol.capabilities.adaptability.AdapterRegistry.adaptRegistered;
import static net.zethmayr.fungu.core.SuppressionConstants.CHECK_ASSURED;

/**
 * Describes {@link Adaptable adaptable}s that
 * know their own type parameterization and
 * have their adapter registry injected
 * from somewhere.
 * @param <T> use-specific type parameters.
 * @param <A> own type.
 */
public interface ParameterizedDynamicallyRegisteringAdaptable<T, A extends ParameterizedDynamicallyRegisteringAdaptable<T, A>>
        extends DynamicallyRegisteringAdaptable<A>, ParameterizedAdaptable<T, A> {

    /**
     * {@inheritDoc}
     * Uses adaptations specific to own type parameterization.
     */
    @Override
    @SuppressWarnings(CHECK_ASSURED)
    default <R> R adaptTo(final TypeToken<R> target, final Object... arguments) {
        return adaptRegistered(getTypeToken(), (A) this, getAdapterRegistry(), target, arguments);
    }

    /**
     * {@inheritDoc}
     * Uses adaptations specific to own type parameterization.
     */
    @Override
    @SuppressWarnings(CHECK_ASSURED)
    default <R> R adaptTo(final Class<R> target, final Object... arguments) {
        return adaptRegistered(getTypeToken(), (A) this, getAdapterRegistry(), target, arguments);
    }
}
