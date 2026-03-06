package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.declarations.StealMe;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Instances of implementations can
 * be adapted to instances of related types.
 * @param <S> the opted-in implementing type
 */
@StealMe
public interface Adaptable<S extends Adaptable<S>> {

    /**
     * Adapts from this instance to the target class,
     * if possible.
     * When no such adaptation exists, returns null.
     * If the adaptation requires arguments, they must be provided.
     * By default, delegates to {@link #adaptTo(TypeToken, Object...)}.
     * @see #adaptTo(TypeToken, Object...)
     * @param target the (erased) type to adapt to
     * @param adaptArgs any required arguments
     * @return the result of adaptation.
     * @throws IllegalArgumentException if the arguments do not allow the adaptation.
     * @param <T> the target type
     */
    default <T> T adaptTo(final Class<T> target, final Object... adaptArgs) {
        return adaptTo(TypeToken.from(target), adaptArgs);
    }

    /**
     * Adapts from this instance to the target type,
     * if possible.
     * When no such adaptation exists, returns null.
     * If the adaptation requires arguments, they must be provided.
     * @implSpec Implementations must override at least this method.
     * @param target the (captured) type to adapt to
     * @param adaptArgs any required arguments
     * @return the result of adaptation.
     * @throws IllegalArgumentException if the arguments do not allow the adaptation.
     * @param <T> the target type
     */
    default <T> T adaptTo(final TypeToken<T> target, final Object... adaptArgs) {
        return null;
    }

    /**
     * A means of adapting from one type to another, including declared parameters.
     * @param <S> the source type adapted from
     * @param <T> the target type adapted to
     */
    interface Adaptation<S extends Adaptable<S>, T> extends BiFunction<S, Object[], T> {
        Class<?>[] getParameterTypes();
    }

    /**
     * Wraps adaptations that
     * take no parameters except the source instance.
     * @param adapts the adapting function, taking only the source.
     * @return a simple adaptation
     * @param <S> the source type adapted from
     * @param <T> the target type adapted to
     */
    static <S extends Adaptable<S>, T> Adaptation<S, T> noArgs(
            final BoundAdaptation<S, T> adapts
    ) {
        return new Adaptation<>() {
            @Override
            public Class<?>[] getParameterTypes() {
                return new Class[0];
            }

            /**
             * {@inheritDoc}
             * Adaptations of this kind trivially succeed for our context.
             */
            @Override
            public T apply(S source, Object[] none) {
                return adapts.apply(source);
            }
        };
    }

    /**
     * Wraps adaptations that
     * need to declare parameters.
     * Note that mismatch between {@code adapts}'s real signature and {@code parameterTypes}
     * is likely to lead to confusing behavior, since {@code parameterTypes} is used for binding.
     * @param adapts the adapting function, taking the source and parameters.
     * @param parameterTypes parameter types
     * @return an adaptation that takes parameters.
     * @param <S> the source type adapted from
     * @param <T> the target type adapted to
     */
    static <S extends Adaptable<S>, T> Adaptation<S, T> hasArgs(
            final BiFunction<S, Object[], T> adapts, final Class<?>... parameterTypes
    ) {
        return new Adaptation<>() {
            @Override
            public Class<?>[] getParameterTypes() {
                return parameterTypes;
            }

            /**
             * {@inheritDoc}
             * Adaptations of this kind may throw, depending on the degree of checking applied to their parameters.
             * @throws ClassCastException if an implementation unpacks an unexpected type
             * @throws ArrayIndexOutOfBoundsException if an implementation attempts to unpack a missing argument
             */
            @Override
            public T apply(S source, Object[] objects) {
                return adapts.apply(source, objects);
            }
        };
    }

    /**
     * Functional type of adaptations that take no parameters.
     * @param <S> the source type adapted from
     * @param <T> the target type adapted to
     */
    @FunctionalInterface
    interface BoundAdaptation<S extends Adaptable<S>, T> extends Function<S, T> {
        /*
         * This Function specialization is the ephemeral target state of an adaptation with parameters.
         * Mostly, it exists to be a target type for lambdas.
         */
    }
}
