package net.bzethmayr.lopitol.capabilities.adaptability.registry;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.DynamicallyRegisteringAdaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterRebinder;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.util.Arrays;

import static net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterRebinder.rebinds;

/**
 * An adapter registry that can
 * check and manipulate the arguments passed to {@link Adaptable#adaptTo}.
 * This class can be configured to provide explicit safety checks,
 * which are applied prior to any adaptation-specific checks.
 * <!--TODO we don't actually like being applied prior, we'd rather go latter -->
 */
public final class RebindingAdapterRegistry implements AdapterRegistry<RebindingAdapterRegistry>, DynamicallyRegisteringAdaptable<RebindingAdapterRegistry> {

    private final AdapterRegistry<?> wrapped;
    private final ParameterRebinder[] rebinders;

    /**
     * Creates a new rebinding registry over the given lookup registry, using any given rebinders in order.
     * @param wrapped the lookup registry
     * @param rebinders any rebinders
     */
    public RebindingAdapterRegistry(final AdapterRegistry<?> wrapped, final ParameterRebinder... rebinders) {
        this.wrapped = wrapped;
        this.rebinders = Arrays.copyOf(rebinders, rebinders.length);
        this.registerSelfAdaptation(ListsAdapterRegistry.class, Adaptable.noArgs(s ->
                wrapped.adaptTo(ListsAdapterRegistry.class)));
    }

    /**
     * {@inheritDoc}
     * @return this instance
     */
    @Override
    public AdapterRegistry<?> getAdapterRegistry() {
        return this;
    }

    /**
     * {@inheritDoc}
     * This implementation also attaches any argument checking or rebinding
     * known to this registry.
     */
    @Override
    public <S extends Adaptable<S>, T> void registerAdaptation(TypeToken<S> source, TypeToken<T> target, Adaptation<S, T> adapts) {
        wrapped.registerAdaptation(source, target, rebinds(adapts, rebinders));
    }

    /**
     * {@inheritDoc}
     * Note that no early checking or binding of arguments is performed.
     */
    @Override
    public <S extends Adaptable<S>, T> Adaptation<S, T> findAdaptation(TypeToken<S> source, TypeToken<T> target, Object... arguments) {
        return wrapped.findAdaptation(source, target, arguments);
    }
}
