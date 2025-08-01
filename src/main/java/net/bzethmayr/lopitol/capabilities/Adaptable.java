package net.bzethmayr.lopitol.capabilities;

import net.bzethmayr.lopitol.declarations.StealMe;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.util.Arrays.stream;
import static net.zethmayr.fungu.core.ExceptionFactory.becauseIllegal;

@StealMe
public interface Adaptable<A extends Adaptable<A>> {

    /**
     * Adapts from this instance to the target class,
     * if possible.
     * When no such adaptation exists, returns null.
     * If the adaptation requires arguments, they must be provided.
     * @param target
     * @param adaptArgs
     * @return the result of adaptation.
     * @param <T>
     */
    default <T> T adaptTo(final Class<T> target, final Object... adaptArgs) {
        return null;
    }

    default <T> T adaptTo(final TypeToken<T> target, final Object... adaptArgs) {
        return null;
    }

    interface Adaptation<T extends Adaptable<T>, R> extends BiFunction<T, Object[], R> {
        Class<?>[] getParameterTypes();
    }

    static <T extends Adaptable<T>, R> Adaptation<T, R> nary(
            final BoundAdaptation<T, R> adapts
    ) {
        return new Adaptation<>() {
            @Override
            public Class<?>[] getParameterTypes() {
                return new Class[0];
            }

            @Override
            public R apply(T source, Object[] objects) {
                return adapts.apply(source);
            }
        };
    }

    static <T extends Adaptable<T>, R> Adaptation<T, R> nary(
            final BiFunction<T, Object[], R> adapts, final Class<?>... parameterTypes) {
        return nary(adapts, 3, parameterTypes);
    }


    static <T extends Adaptable<T>, R> Adaptation<T, R> nary(
            final BiFunction<T, Object[], R> adapts, final int checkDepth, final Class<?>... parameterTypes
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

    @FunctionalInterface
    interface BoundAdaptation<T extends Adaptable<T>, R> extends Function<T, R> {
        /*
         * This Function specialization is the ephemeral target state of an adaptation with parameters.
         * As such, it is an identical subset of Function - which also appears strictly smaller...
         */
    }

    @FunctionalInterface
    interface ParameterRebinder extends BiFunction<Class<?>[],Object[],Object[]> {
    }

    @FunctionalInterface
    interface ParameterChecker extends BiConsumer<Class<?>[],Object[]> {
    }
}
