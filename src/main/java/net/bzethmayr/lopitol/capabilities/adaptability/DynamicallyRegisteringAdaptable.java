package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.declarations.StealMe;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import static net.bzethmayr.lopitol.capabilities.adaptability.AdapterRegistry.adaptRegistered;
import static net.zethmayr.fungu.core.SuppressionConstants.CHECK_ASSURED;

/**
 * Describes {@link Adaptable adaptable}s that
 * have their {@link AdapterRegistry registry} injected
 * from somewhere.
 */
@StealMe
public interface DynamicallyRegisteringAdaptable<A extends DynamicallyRegisteringAdaptable<A>> extends Adaptable<A> {

    /**
     * Exposes the injected registry.
     * @return the registry
     */
    AdapterRegistry getAdapterRegistry();

    /**
     * {@inheritDoc}
     * <p>
     * Available adaptations are based on the injected registry.
     */
    @Override
    @SuppressWarnings(CHECK_ASSURED)
    default <R> R adaptTo(final Class<R> target, final Object... arguments) {
        return adaptRegistered((A) this, getAdapterRegistry(), target, arguments);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Available adaptations are based on the injected registry.
     */
    @Override
    @SuppressWarnings(CHECK_ASSURED)
    default <R> R adaptTo(final TypeToken<R> target, final Object... arguments) {
        return adaptRegistered((A) this, getAdapterRegistry(), target, arguments);
    }
}
