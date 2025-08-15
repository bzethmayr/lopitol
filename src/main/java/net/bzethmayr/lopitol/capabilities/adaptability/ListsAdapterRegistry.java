package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.lang.reflect.Type;
import java.util.Set;

public interface ListsAdapterRegistry {
    default <S extends Adaptable<S>> Set<Type> getTargetsFrom(final Class<S> source) {
        return getTargetsFrom(TypeToken.from(source));
    }
    <S extends Adaptable<S>> Set<Type> getTargetsFrom(final TypeToken<S> source);
    default <T> Set<Type> getSourcesFor(final Class<T> target) {
        return getSourcesFor(TypeToken.from(target));
    }
    <T> Set<Type> getSourcesFor(final TypeToken<T> target);
}
