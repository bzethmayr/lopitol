package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.declarations.StealMe;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Instances of implementations can
 * be adapted to instances of related types.
 * @param <A> the implementing type
 */
@StealMe
public interface Adaptable<A extends Adaptable<A>> {

    /**
     * Adapts from this instance to the target class,
     * if possible.
     * When no such adaptation exists, returns null.
     * If the adaptation requires arguments, they must be provided.
     * By default, delegates to {@link #adaptTo(TypeToken, Object...)}.
     * @see #adaptTo(TypeToken, Object...)
     * @param target the type to adapt to
     * @param adaptArgs any required arguments
     * @return the result of adaptation.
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
     * @param target the type to adapt to
     * @param adaptArgs any required arguments
     * @return the result of adaptation.
     * @param <T> the target type
     */
    default <T> T adaptTo(final TypeToken<T> target, final Object... adaptArgs) {
        return null;
    }

    /**
     * A means of adapting from one type to another, including declared parameters.
     * @param <T> the source type adapted from
     * @param <R> the target type adapted to
     */
    interface Adaptation<T extends Adaptable<T>, R> extends BiFunction<T, Object[], R> {
        Class<?>[] getParameterTypes();
    }

    /**
     * Wraps adaptations that
     * take no parameters except the source instance.
     * @param adapts the adapting function, taking only the source.
     * @return a simple adaptation
     * @param <T> the source type adapted from
     * @param <R> the target type adapted to
     */
    static <T extends Adaptable<T>, R> Adaptation<T, R> nary(
            final BoundAdaptation<T, R> adapts
    ) {
        return new Adaptation<>() {
            @Override
            public Class<?>[] getParameterTypes() {
                return new Class[0];
            }

            @Override
            public R apply(T source, Object[] none) {
                return adapts.apply(source);
            }
        };
    }

    /**
     * Wraps adaptations that
     * need to declare parameters.
     * Note that mismatch between {@param adapts}'s usage and {@param parameterTypes}'s content
     * is likely to lead to confusing behavior, since it will confuse attempts to bind parameters.
     * @param adapts the adapting function, taking the source and parameters.
     * @param parameterTypes parameter types
     * @return an adaptation that takes parameters.
     * @param <T> the source type adapted from
     * @param <R> the target type adapted to
     */
    static <T extends Adaptable<T>, R> Adaptation<T, R> nary(
            final BiFunction<T, Object[], R> adapts, final Class<?>... parameterTypes
    ) {
        return new Adaptation<>() {
            @Override
            public Class<?>[] getParameterTypes() {
                return parameterTypes;
            }

            @Override
            public R apply(T source, Object[] objects) {
                return adapts.apply(source, objects);
            }
        };
    }

    /**
     * Functional type of adaptations that take no parameters.
     * @param <T> the source type adapted from
     * @param <R> the target type adapted to
     */
    @FunctionalInterface
    interface BoundAdaptation<T extends Adaptable<T>, R> extends Function<T, R> {
        /*
         * This Function specialization is the ephemeral target state of an adaptation with parameters.
         * Mostly, it exists to be a target type for lambdas.
         */
    }
}
