package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.Adaptation;
import net.bzethmayr.lopitol.declarations.StealMe;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.lang.reflect.Type;

/**
 * A base class for adapter registries,
 * implementing the external interface
 * over a less type-safe internal interface.
 * This implementation considers classes and types interchangeable,
 * leading to type invariance - {@literal e.g.}
 * {@code List}, {@code List<String>}, and {@code List<CharSequence>}
 * are considered distinct and unrelated.
 */
@StealMe
public abstract class AdapterRegistryBase implements AdapterRegistry {

    /**
     * Registers an adaptation from the source type (A) to the target type (R).
     * Part of the internal interface by common supertype {@link Type}.
     * Note the lack of enforced type correlation.
     * @param source the source type
     * @param target the target type
     * @param adapts the adaptation
     * @param <A> the source type
     * @param <R> the target type
     */
    protected abstract <A extends Adaptable<A>, R> void registerTypeAdaptation(
            final Type source, final Type target, final Adaptation<A, R> adapts);

    /**
     * Looks up any adaptation from the source type (A) to the target type (R).
     * Part of the internal interface by common supertype {@link Type}.
     * Note the lack of enforced type correlation.
     * @param source the source type
     * @param target the target type
     * @param arguments any relevant arguments
     * @return an adaptation, or null
     * @param <A> the source type
     * @param <R> the target type
     */
    protected abstract <A extends Adaptable<A>, R> Adaptation<A, R> findTypeAdaptation(
            final Type source, final Type  target, final Object... arguments);

    /**
     * {@inheritDoc}
     */
    @Override
    public <A extends Adaptable<A>, R> void registerAdaptation(
            final TypeToken<A> source, final TypeToken<R> target, final Adaptation<A, R> adapts) {
        registerTypeAdaptation(source.getType(), target.getType(), adapts);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public <A extends Adaptable<A>, R> void registerAdaptation(
            final Class<A> source, final TypeToken<R> target, final Adaptation<A, R> adapts) {
        registerTypeAdaptation(source, target.getType(), adapts);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public <A extends Adaptable<A>, R> void registerAdaptation(
            final TypeToken<A> source, final Class<R> target, final Adaptation<A, R> adapts) {
        registerTypeAdaptation(source.getType(), target, adapts);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public <A extends Adaptable<A>, R> void registerAdaptation(
            final Class<A> source, final Class<R> target, final Adaptation<A, R> adapts) {
        registerTypeAdaptation(source, target, adapts);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(
            final TypeToken<A> source, final TypeToken<R> target, final Object... arguments
    ) {
        return findTypeAdaptation(source.getType(), target.getType(), arguments);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(
            final Class<A> source, final TypeToken<R> target, final Object... arguments
    ) {
        return findTypeAdaptation(source, target.getType(), arguments);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(
            final TypeToken<A> source, final Class<R> target, final Object... arguments
    ) {
        return findTypeAdaptation(source.getType(), target, arguments);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(
            final Class<A> source, final Class<R> target, final Object... arguments
    ) {
        return findTypeAdaptation(source, target, arguments);
    }
}
