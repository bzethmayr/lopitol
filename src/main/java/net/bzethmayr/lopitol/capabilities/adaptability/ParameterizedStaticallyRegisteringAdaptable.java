package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.types.meta.TypeToken;

import static net.bzethmayr.lopitol.capabilities.adaptability.AdapterRegistry.adaptRegistered;
import static net.zethmayr.fungu.core.SuppressionConstants.CHECK_ASSURED;

/**
 * Base class for statically registering adaptables
 * whose adaptations need to differ by parameterization.
 * <p>
 * Included for completeness of demonstration.
 *
 * @param <P> implementation parameters {@literal e.g.} {@code Implementation<T>}
 * @param <A> lookup parameters
 * @see StaticallyRegisteringAdaptable
 */
public abstract class ParameterizedStaticallyRegisteringAdaptable<P, A extends ParameterizedStaticallyRegisteringAdaptable<P, A>> extends StaticallyRegisteringAdaptable<A> implements ParameterizedAdaptable<P, A> {

    /**
     * {@inheritDoc}
     * <p>
     * Uses the static registry from {@link #getAdapterRegistry()}
     */
    @Override
    @SuppressWarnings(CHECK_ASSURED)
    public <R> R adaptTo(final Class<R> target, final Object... arguments) {
        return adaptRegistered(getTypeToken(), (A) this, getAdapterRegistry(), target, arguments);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Uses the static registry from {@link #getAdapterRegistry()}
     */
    @Override
    @SuppressWarnings(CHECK_ASSURED)
    public <R> R adaptTo(final TypeToken<R> target, final Object... arguments) {
        return adaptRegistered(getTypeToken(), (A) this, getAdapterRegistry(), target, arguments);
    }
}
