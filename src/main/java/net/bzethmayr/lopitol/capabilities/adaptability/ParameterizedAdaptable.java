package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.types.meta.TypeToken;

/**
 * Describes {@link Adaptable adaptable}s that
 * know their own type parameterization.
 * @param <T> use-specific type parameters
 * @param <S> own parameters.
 */
public interface ParameterizedAdaptable<T, S extends ParameterizedAdaptable<T, S>> extends Adaptable<S> {
    /**
     * Must return the parameterization of the adaptable type itself,
     * {@literal e.g.} {@code TypeToken<YourSubclass<T>>}.
     * @return this adaptable's type parameterization
     */
    TypeToken<S> getTypeToken();
}
