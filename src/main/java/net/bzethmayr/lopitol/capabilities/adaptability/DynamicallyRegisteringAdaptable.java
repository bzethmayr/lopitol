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
public interface DynamicallyRegisteringAdaptable<S extends DynamicallyRegisteringAdaptable<S>> extends Adaptable<S> {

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
    default <T> T adaptTo(final TypeToken<T> target, final Object... arguments) {
        return adaptRegistered((S) this, getAdapterRegistry(), target, arguments);
    }
}
