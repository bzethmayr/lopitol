package net.bzethmayr.lopitol.capabilities.adaptability.registry;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.lang.reflect.Type;
import java.util.Set;

/**
 * Describes the capability to introspect on the contents of a registry.
 */
public interface ListsAdapterRegistry {
    /**
     * Returns a new, mutable set of the targets available from a source class.
     * @param source the source class
     * @return types the source can be adapted to.
     * @param <S> the source type (erased)
     */
    default <S extends Adaptable<S>> Set<Type> getTargetsFrom(final Class<S> source) {
        return getTargetsFrom(TypeToken.from(source));
    }
    /**
     * Returns a new, mutable set of the targets available from a source type.
     * @param source the source type
     * @return types the source can be adapted to.
     * @param <S> the source type (captured)
     */
    <S extends Adaptable<S>> Set<Type> getTargetsFrom(final TypeToken<S> source);

    /**
     * Returns a new, mutable set of the sources available for a target class.
     * @param target the target class.
     * @return types the target can be adapted from
     * @param <T> the target type (erased)
     */
    default <T> Set<Type> getSourcesFor(final Class<T> target) {
        return getSourcesFor(TypeToken.from(target));
    }

    /**
     * Returns a new, mutable set of the sources available for a target type.
     * @param target the target type.
     * @return types the target can be adapted from.
     * @param <T> the target type (captured)
     */
    <T> Set<Type> getSourcesFor(final TypeToken<T> target);
}
