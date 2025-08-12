package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.Adaptation;
import net.bzethmayr.lopitol.types.meta.TypeToken;
import net.zethmayr.fungu.core.declarations.SingleUse;

import java.util.Arrays;

import static net.bzethmayr.lopitol.capabilities.adaptability.ParameterRebinder.rebinds;

/**
 * An adapter registry that can
 * check and manipulate the arguments passed to {@link Adaptable#adaptTo}.
 */
public class RebindingAdapterRegistry implements AdapterRegistry {

    private final AdapterRegistry wrapped;
    private final ParameterRebinder[] rebinders;

    /**
     * Creates a new rebinding registry over the given lookup registry, using any given rebinders in order.
     * @param wrapped the lookup registry
     * @param rebinders any rebinders
     */
    public RebindingAdapterRegistry(final AdapterRegistry wrapped, final ParameterRebinder... rebinders) {
        this.wrapped = wrapped;
        this.rebinders = Arrays.copyOf(rebinders, rebinders.length);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public <A extends Adaptable<A>, R> void registerAdaptation(TypeToken<A> source, TypeToken<R> target, Adaptation<A, R> adapts) {
        wrapped.registerAdaptation(source, target, rebinds(adapts, rebinders));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public <A extends Adaptable<A>, R> void registerAdaptation(Class<A> source, TypeToken<R> target, Adaptation<A, R> adapts) {
        wrapped.registerAdaptation(source, target, rebinds(adapts, rebinders));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public <A extends Adaptable<A>, R> void registerAdaptation(TypeToken<A> source, Class<R> target, Adaptation<A, R> adapts) {
        wrapped.registerAdaptation(source, target, rebinds(adapts, rebinders));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public <A extends Adaptable<A>, R> void registerAdaptation(Class<A> source, Class<R> target, Adaptation<A, R> adapts) {
        wrapped.registerAdaptation(source, target, rebinds(adapts, rebinders));
    }

    /**
     * {@inheritDoc}
     * This implementation also performs any argument checking or rebinding
     * known to this registry.
     */
    @Override
    @SingleUse
    public <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(TypeToken<A> source, TypeToken<R> target, Object... arguments) {
        return wrapped.findAdaptation(source, target, arguments);
    }

    /**
     * {@inheritDoc}
     * This implementation also performs any argument checking or rebinding
     * known to this registry.
     */
    @Override
    @SingleUse
    public <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(Class<A> source, TypeToken<R> target, Object... arguments) {
        return wrapped.findAdaptation(source, target, arguments);
    }

    /**
     * {@inheritDoc}
     * This implementation also performs any argument checking or rebinding
     * known to this registry.
     */
    @Override
    @SingleUse
    public <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(TypeToken<A> source, Class<R> target, Object... arguments) {
        return wrapped.findAdaptation(source, target, arguments);
    }

    /**
     * {@inheritDoc}
     * This implementation also performs any argument checking or rebinding
     * known to this registry.
     */
    @Override
    @SingleUse
    public <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(Class<A> source, Class<R> target, Object... arguments) {
        return wrapped.findAdaptation(source, target, arguments);
    }
}
