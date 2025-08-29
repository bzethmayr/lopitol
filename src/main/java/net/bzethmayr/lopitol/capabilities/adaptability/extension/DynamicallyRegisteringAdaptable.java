package net.bzethmayr.lopitol.capabilities.adaptability.extension;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.annotation.Implementation;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry;
import net.bzethmayr.lopitol.declarations.StealMe;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import static net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.noArgs;
import static net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry.adaptRegistered;
import static net.zethmayr.fungu.core.SuppressionConstants.CHECK_ASSURED;

/**
 * Describes {@link Adaptable adaptable}s that
 * have their {@link AdapterRegistry registry} injected
 * from somewhere.
 */
@StealMe
@Implementation
public interface DynamicallyRegisteringAdaptable<S extends DynamicallyRegisteringAdaptable<S>> extends Adaptable<S> {

    /**
     * Exposes the injected registry.
     * @return the registry
     */
    AdapterRegistry<?> getAdapterRegistry();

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

    @SuppressWarnings(CHECK_ASSURED)
    default <T> void registerSelfAdaptation(final TypeToken<T> target, final Adaptation<S, T> adapts) {
        getAdapterRegistry().registerAdaptation((Class<S>)this.getClass(), target, adapts);
    }

    default <T> void registerSelfAdaptation(final Class<T> target, final Adaptation<S, T> adapts) {
        registerSelfAdaptation(TypeToken.from(target), adapts);
    }

    default <T> void registerSelfAdaptation(final TypeToken<T> target, final BoundAdaptation<S, T> adapts) {
        registerSelfAdaptation(target, noArgs(adapts));
    }

    default <T> void registerSelfAdaptation(final Class<T> target, final BoundAdaptation<S, T> adapts) {
        registerSelfAdaptation(target, noArgs(adapts));
    }
}
