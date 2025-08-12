package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.Adaptation;
import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.BoundAdaptation;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.util.Optional;

import static net.zethmayr.fungu.core.SuppressionConstants.LOCAL_CONVENTION;

/**
 * Type-safe interface for adapter registries.
 */
public interface AdapterRegistry {

    /**
     * Looks up and performs an adaptation, as applicable.
     * The registry may supply parameterization and around advice by manipulating the {@link Adaptation}.
     * @param source the existing source instance
     * @param registry the relevant registry
     * @param target the desired target type
     * @param arguments any relevant arguments
     * @return the result of adaptation, possibly null
     * @param <A> the source class (erased)
     * @param <R> the target type (captured)
     * @throws IllegalArgumentException if the arguments do not allow the adaptation.
     */
    @SuppressWarnings(LOCAL_CONVENTION)
    static <A extends Adaptable<A>, R> R adaptRegistered(
            A source, AdapterRegistry registry, TypeToken<R> target, Object... arguments
    ) {
        return Optional.of(registry)
                .map(r ->
                        (Adaptation<A, R>) r.findAdaptation(source.getClass(), target, arguments))
                .map(a -> a.apply(source, arguments))
                .orElse(null);
    }

    /**
     * Looks up and performs an adaptation, as applicable.
     * The registry may supply parameterization and around advice by manipulating the {@link Adaptation}.
     * @param sourceType the (captured) source type
     * @param source the existing source instance
     * @param registry the relevant registry
     * @param target the desired target type
     * @param arguments any relevant arguments
     * @return the result of adaptation, possibly null
     * @param <A> the source type (captured)
     * @param <R> the target type (captured)
     * @throws IllegalArgumentException if the arguments do not allow the adaptation.
     */
    static <A extends Adaptable<A>, R> R adaptRegistered(
            TypeToken<A> sourceType, A source, AdapterRegistry registry, TypeToken<R> target, Object... arguments
    ) {
        return Optional.of(registry)
                .map(r ->
                        (Adaptation<A, R>) r.findAdaptation(sourceType, target, arguments))
                .map(a -> a.apply(source, arguments))
                .orElse(null);
    }

    /**
     * Looks up and performs an adaptation, as applicable.
     * The registry may supply parameterization and around advice by manipulating the {@link Adaptation}.
     * @param source the existing source instance
     * @param registry the relevant registry
     * @param target the desired target class
     * @param arguments any relevant arguments
     * @return the result of adaptation, possibly null
     * @param <A> the source class (erased)
     * @param <R> the target class (erased)
     */
    @SuppressWarnings(LOCAL_CONVENTION)
    static <A extends Adaptable<A>, R> R adaptRegistered(
            A source, AdapterRegistry registry, Class<R> target, Object... arguments
    ) {
        return Optional.of(registry)
                .map(r ->
                        (Adaptation<A, R>) r.findAdaptation(source.getClass(), target, arguments))
                .map(a -> a.apply(source, arguments))
                .orElse(null);
    }

    /**
     * Looks up and performs an adaptation, as applicable.
     * The registry may supply parameterization and around advice by manipulating the {@link Adaptation}.
     * @param source the existing source instance
     * @param registry the relevant registry
     * @param target the desired target class
     * @param arguments any relevant arguments
     * @return the result of adaptation, possibly null
     * @param <A> the source type (captured)
     * @param <R> the target class (erased)
     */
    static <A extends Adaptable<A>, R> R adaptRegistered(
            TypeToken<A> sourceType, A source, AdapterRegistry registry, Class<R> target, Object... arguments
    ) {
        return Optional.of(registry)
                .map(r ->
                        (Adaptation<A, R>) r.findAdaptation(sourceType, target, arguments))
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
     * @param <A> the source type (captured)
     * @param <R> the target type (captured)
     */
    <A extends Adaptable<A>, R> void registerAdaptation(
            TypeToken<A> source, TypeToken<R> target, Adaptation<A, R> adapts);

    /**
     * Registers an adaptation from the source class {@code A} to the target type {@code <R>}.
     * Adaptations registered in this way are found by source class and target type -
     * inferring {@literal vs.} declaring the target type is allowed but may reduce clarity.
     * @param source the source class
     * @param target the target type
     * @param adapts the relating adaptation
     * @param <A> the source class (erased)
     * @param <R> the target type (captured)
     */
    <A extends Adaptable<A>, R> void registerAdaptation(
            Class<A> source, TypeToken<R> target, Adaptation<A, R> adapts);

    /**
     * Registers an adaptation from the source type {@code <A>} to the target class {@code R}.
     * Adaptations registered in this way are found by source type and target class.
     * @param source the source type
     * @param target the target class
     * @param adapts the relating adaptation
     * @param <A> the source type (captured)
     * @param <R> the target class (erased)
     */
    <A extends Adaptable<A>, R> void registerAdaptation(
            TypeToken<A> source, Class<R> target, Adaptation<A, R> adapts);

    /**
     * Registers an adaptation from the source class {@code A} to the target class {@code R}.
     * Adaptations registered in this way are found by source and target class.
     * @param source the source class
     * @param target the target class
     * @param adapts the relating adaptation
     * @param <A> the source class (erased)
     * @param <R> the target class (erased)
     */
    <A extends Adaptable<A>, R> void registerAdaptation(
            Class<A> source, Class<R> target, Adaptation<A, R> adapts);

    /**
     * Registers an adaptation from the source type {@code <A>} to the target type {@code <R>}.
     * Adaptations registered in this way are found by source and target type -
     * inferring {@literal vs.} declaring the target type is allowed but may reduce clarity.
     * @param source the source type
     * @param target the target type
     * @param adapts the relating adaptation
     * @param <A> the source type (captured)
     * @param <R> the target type (captured)
     */
    default <A extends Adaptable<A>, R> void registerAdaptation(
            final TypeToken<A> source, final TypeToken<R> target, final BoundAdaptation<A, R> adapts) {
        registerAdaptation(source, target, Adaptable.unary(adapts));
    }

    /**
     * Registers an adaptation from the source class {@code A} to the target type {@code <R>}.
     * Adaptations registered in this way are found by source class and target type -
     * inferring {@literal vs.} declaring the target type is allowed but may reduce clarity.
     * @param source the source class
     * @param target the target type
     * @param adapts the relating adaptation
     * @param <A> the source class (erased)
     * @param <R> the target type (captured)
     */
    default <A extends Adaptable<A>, R> void registerAdaptation(
            final Class<A> source, final TypeToken<R> target, final BoundAdaptation<A, R> adapts) {
        registerAdaptation(source, target, Adaptable.unary(adapts));
    }

    /**
     * Registers an adaptation from the source type {@code <A>} to the target class {@code R}.
     * Adaptations registered in this way are found by source type and target class.
     * @param source the source type
     * @param target the target class
     * @param adapts the relating adaptation
     * @param <A> the source type (captured)
     * @param <R> the target class (erased)
     */
    default <A extends Adaptable<A>, R> void registerAdaptation(
            final TypeToken<A> source, final Class<R> target, final BoundAdaptation<A, R> adapts) {
        registerAdaptation(source, target, Adaptable.unary(adapts));
    }

    /**
     * Registers an adaptation from the source class {@code A} to the target class {@code R}.
     * Adaptations registered in this way are found by source and target class.
     * @param source the source class
     * @param target the target class
     * @param adapts the relating adaptation
     * @param <A> the source class (erased)
     * @param <R> the target class (erased)
     */
    default <A extends Adaptable<A>, R> void registerAdaptation(
            final Class<A> source, final Class<R> target, final BoundAdaptation<A, R> adapts) {
        registerAdaptation(source, target, Adaptable.unary(adapts));
    }

    /**
     * Looks up any adaptation from the source type {@code <A>} to the target type {@code <R>}.
     * @param source the existing source type
     * @param target the desired target type
     * @param arguments any relevant arguments
     * @return an adaptation, or null
     * @param <A> the source type (captured)
     * @param <R> the target type (captured)
     * @throws IllegalArgumentException if the arguments do not allow the adaptation.
     */
    <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(
            TypeToken<A> source, TypeToken<R> target, Object... arguments
    );

    /**
     * Looks up any adaptation from the source class {@code A} to the target type {@code <R>}.
     * @param source the existing source class
     * @param target the desired target type
     * @param arguments any relevant arguments
     * @return an adaptation, or null
     * @param <A> the source class (erased)
     * @param <R> the target type (captured)
     * @throws IllegalArgumentException if the arguments do not allow the adaptation.
     */
    <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(
            Class<A> source, TypeToken<R> target, Object... arguments
    );

    /**
     * Looks up any adaptation from the source type {@code <A>} to the target class {@code R}.
     * @param source the existing source type
     * @param target the desired target class
     * @param arguments any relevant arguments
     * @return an adaptation, or null
     * @param <A> the source type (captured)
     * @param <R> the target class (erased)
     * @throws IllegalArgumentException if the arguments do not allow the adaptation.
     */
    <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(
            TypeToken<A> source, Class<R> target, Object... arguments
    );

    /**
     * Looks up any adaptation from the source class {@code A} to the target class {@code R}.
     * @param source the existing source class
     * @param target the desired target class
     * @param arguments any relevant arguments
     * @return an adaptation, or null
     * @param <A> the source type (captured)
     * @param <R> the target type (captured)
     * @throws IllegalArgumentException if the arguments do not allow the adaptation.
     */
    <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(
            Class<A> source, Class<R> target, Object... arguments
    );
}
