package net.bzethmayr.lopitol.capabilities.adaptability.extension;

import net.bzethmayr.lopitol.capabilities.adaptability.annotation.Implementation;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import static net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry.adaptRegistered;
import static net.zethmayr.fungu.core.SuppressionConstants.CHECK_ASSURED;

/**
 * Base class for statically registering adaptables
 * whose adaptations need to differ by parameterization.
 * <p>
 * Included for completeness of demonstration.
 *
 * @param <P> implementation parameters {@literal e.g.} {@code Implementation<T>}
 * @param <S> lookup parameters
 * @see StaticallyRegisteringAdaptable
 */
@Implementation
public abstract class ParameterizedStaticallyRegisteringAdaptable<P, S extends ParameterizedStaticallyRegisteringAdaptable<P, S>>
        extends StaticallyRegisteringAdaptable<S> implements ParameterizedAdaptable<P, S> {

    /**
     * {@inheritDoc}
     * <p>
     * Uses the static registry from {@link #getAdapterRegistry()}
     */
    @Override
    @SuppressWarnings(CHECK_ASSURED)
    public <T> T adaptTo(final TypeToken<T> target, final Object... arguments) {
        return adaptRegistered(getTypeToken(), (S) this, getAdapterRegistry(), target, arguments);
    }
}
