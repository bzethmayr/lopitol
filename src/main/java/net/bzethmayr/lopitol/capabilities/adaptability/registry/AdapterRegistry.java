package net.bzethmayr.lopitol.capabilities.adaptability.registry;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.util.Optional;

import static net.zethmayr.fungu.core.SuppressionConstants.ACTUALLY_CHECKED;

/**
 * Type-safe interface for adapter registries.
 * <p>
 * Note that {@link IllegalArgumentException}, where specified here,
 * is checked for on an ala-carte basis. Implementations should note deviations.
 */
public interface AdapterRegistry<R extends AdapterRegistry<R> & Adaptable<R>> extends Adaptable <R> {

    /**
     * Looks up and performs an adaptation, as applicable.
     * The registry may supply parameterization and around advice by manipulating the {@link Adaptation}.
     * @param sourceType the (captured) source type
     * @param source the existing source instance
     * @param registry the relevant registry
     * @param target the desired target type
     * @param arguments any relevant arguments
     * @return the result of adaptation, possibly null
     * @param <S> the source type (captured)
     * @param <T> the target type (captured)
     * @throws IllegalArgumentException if the arguments do not allow the adaptation.
     */
    static <S extends Adaptable<S>, T> T adaptRegistered(
            TypeToken<S> sourceType, S source, AdapterRegistry<?> registry, TypeToken<T> target, Object... arguments
    ) {
        return Optional.of(registry)
                .map(r ->
                        (Adaptation<S, T>) r.findAdaptation(sourceType, target, arguments))
                .map(a -> a.apply(source, arguments))
                .orElse(null);
    }

    /**
     * Looks up and performs an adaptation, as applicable.
     * The registry may supply parameterization and around advice by manipulating the {@link Adaptation}.
     * @param source the existing source instance
     * @param registry the relevant registry
     * @param target the desired target type
     * @param arguments any relevant arguments
     * @return the result of adaptation, possibly null
     * @param <S> the source type (erased)
     * @param <T> the target type (captured)
     * @throws IllegalArgumentException if the arguments do not allow the adaptation.
     */
    @SuppressWarnings(ACTUALLY_CHECKED)
    static <S extends Adaptable<S>, T> T adaptRegistered(
            S source, AdapterRegistry<?> registry, TypeToken<T> target, Object... arguments
    ) {
        return Optional.of(registry)
                .map(r ->
                        (Adaptation<S, T>) r.findAdaptation(source.getClass(), target, arguments))
                .map(a -> a.apply(source, arguments))
                .orElse(null);
    }


    /**
     * Registers an adaptation from the source type {@code <A>} to the target type {@code <R>}.
     * Adaptations registered in this way are found by source and target type -
     * inferring {@literal vs.} declaring the target type is allowed but may reduce clarity.
     * @param source the source type
     * @param target the target type
     * @param adapts the relating adaptation
     * @param <S> the source type (captured)
     * @param <T> the target type (captured)
     */
    <S extends Adaptable<S>, T> void registerAdaptation(
            TypeToken<S> source, TypeToken<T> target, Adaptation<S, T> adapts);

    /**
     * Registers an adaptation from the source class {@code A} to the target type {@code <R>}.
     * Adaptations registered in this way are found by source class and target type -
     * inferring {@literal vs.} declaring the target type is allowed but may reduce clarity.
     * @param source the source class
     * @param target the target type
     * @param adapts the relating adaptation
     * @param <S> the source class (erased)
     * @param <T> the target type (captured)
     */
    default <S extends Adaptable<S>, T> void registerAdaptation(
            Class<S> source, TypeToken<T> target, Adaptation<S, T> adapts) {
        registerAdaptation(TypeToken.from(source), target, adapts);
    }

    /**
     * Registers an adaptation from the source type {@code <A>} to the target class {@code R}.
     * Adaptations registered in this way are found by source type and target class.
     * @param source the source type
     * @param target the target class
     * @param adapts the relating adaptation
     * @param <S> the source type (captured)
     * @param <T> the target class (erased)
     */
    default <S extends Adaptable<S>, T> void registerAdaptation(
            TypeToken<S> source, Class<T> target, Adaptation<S, T> adapts) {
        registerAdaptation(source, TypeToken.from(target), adapts);
    }

    /**
     * Registers an adaptation from the source class {@code A} to the target class {@code R}.
     * Adaptations registered in this way are found by source and target class.
     * @param source the source class
     * @param target the target class
     * @param adapts the relating adaptation
     * @param <S> the source class (erased)
     * @param <T> the target class (erased)
     */
    default <S extends Adaptable<S>, T> void registerAdaptation(
            Class<S> source, Class<T> target, Adaptation<S, T> adapts) {
        registerAdaptation(TypeToken.from(source), TypeToken.from(target), adapts);
    }

    /**
     * Registers an adaptation from the source type {@code <A>} to the target type {@code <R>}.
     * Adaptations registered in this way are found by source and target type -
     * inferring {@literal vs.} declaring the target type is allowed but may reduce clarity.
     * @param source the source type
     * @param target the target type
     * @param adapts the relating adaptation
     * @param <S> the source type (captured)
     * @param <T> the target type (captured)
     */
    default <S extends Adaptable<S>, T> void registerAdaptation(
            final TypeToken<S> source, final TypeToken<T> target, final BoundAdaptation<S, T> adapts) {
        registerAdaptation(source, target, Adaptable.noArgs(adapts));
    }

    /**
     * Registers an adaptation from the source class {@code A} to the target type {@code <R>}.
     * Adaptations registered in this way are found by source class and target type -
     * inferring {@literal vs.} declaring the target type is allowed but may reduce clarity.
     * @param source the source class
     * @param target the target type
     * @param adapts the relating adaptation
     * @param <S> the source class (erased)
     * @param <T> the target type (captured)
     */
    default <S extends Adaptable<S>, T> void registerAdaptation(
            final Class<S> source, final TypeToken<T> target, final BoundAdaptation<S, T> adapts) {
        registerAdaptation(source, target, Adaptable.noArgs(adapts));
    }

    /**
     * Registers an adaptation from the source type {@code <A>} to the target class {@code R}.
     * Adaptations registered in this way are found by source type and target class.
     * @param source the source type
     * @param target the target class
     * @param adapts the relating adaptation
     * @param <S> the source type (captured)
     * @param <T> the target class (erased)
     */
    default <S extends Adaptable<S>, T> void registerAdaptation(
            final TypeToken<S> source, final Class<T> target, final BoundAdaptation<S, T> adapts) {
        registerAdaptation(source, target, Adaptable.noArgs(adapts));
    }

    /**
     * Registers an adaptation from the source class {@code A} to the target class {@code R}.
     * Adaptations registered in this way are found by source and target class.
     * @param source the source class
     * @param target the target class
     * @param adapts the relating adaptation
     * @param <S> the source class (erased)
     * @param <T> the target class (erased)
     */
    default <S extends Adaptable<S>, T> void registerAdaptation(
            final Class<S> source, final Class<T> target, final BoundAdaptation<S, T> adapts) {
        registerAdaptation(source, target, Adaptable.noArgs(adapts));
    }

    /**
     * Looks up any adaptation from the source type {@code <A>} to the target type {@code <R>}.
     * @param source the existing source type
     * @param target the desired target type
     * @param arguments any relevant arguments
     * @return an adaptation, or null
     * @param <S> the source type (captured)
     * @param <T> the target type (captured)
     * @throws IllegalArgumentException if the arguments do not allow the adaptation.
     */
    <S extends Adaptable<S>, T> Adaptation<S, T> findAdaptation(
            TypeToken<S> source, TypeToken<T> target, Object... arguments
    );

    /**
     * Looks up any adaptation from the source class {@code A} to the target type {@code <R>}.
     * @param source the existing source class
     * @param target the desired target type
     * @param arguments any relevant arguments
     * @return an adaptation, or null
     * @param <S> the source class (erased)
     * @param <T> the target type (captured)
     * @throws IllegalArgumentException if the arguments do not allow the adaptation.
     */
    default <S extends Adaptable<S>, T> Adaptation<S, T> findAdaptation(
            Class<S> source, TypeToken<T> target, Object... arguments
    ) {
        return findAdaptation(TypeToken.from(source), target, arguments);
    }

    /**
     * Looks up any adaptation from the source type {@code <A>} to the target class {@code R}.
     * @param source the existing source type
     * @param target the desired target class
     * @param arguments any relevant arguments
     * @return an adaptation, or null
     * @param <S> the source type (captured)
     * @param <T> the target class (erased)
     * @throws IllegalArgumentException if the arguments do not allow the adaptation.
     */
    default <S extends Adaptable<S>, T> Adaptation<S, T> findAdaptation(
            TypeToken<S> source, Class<T> target, Object... arguments
    ) {
        return findAdaptation(source, TypeToken.from(target), arguments);
    }

    /**
     * Looks up any adaptation from the source class {@code A} to the target class {@code R}.
     * @param source the existing source class
     * @param target the desired target class
     * @param arguments any relevant arguments
     * @return an adaptation, or null
     * @param <S> the source type (captured)
     * @param <T> the target type (captured)
     * @throws IllegalArgumentException if the arguments do not allow the adaptation.
     */
    default <S extends Adaptable<S>, T> Adaptation<S, T> findAdaptation(
            Class<S> source, Class<T> target, Object... arguments
    ) {
        return findAdaptation(TypeToken.from(source), TypeToken.from(target), arguments);
    }
}
