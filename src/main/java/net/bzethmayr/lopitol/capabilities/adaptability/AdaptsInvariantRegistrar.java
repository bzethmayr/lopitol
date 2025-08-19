package net.bzethmayr.lopitol.capabilities.adaptability;

import net.zethmayr.fungu.throwing.Sink;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Method;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.hasArgs;
import static net.zethmayr.fungu.core.ExceptionFactory.*;
import static net.zethmayr.fungu.core.TypeHelper.allows;
import static net.zethmayr.fungu.throwing.SinkFactory.wrapper;
import static net.zethmayr.fungu.throwing.Sinkable.sinking;
import static net.zethmayr.fungu.throwing.SinkableHelper.sinkable;
import static net.zethmayr.fungu.throwing.SunkenException.becauseSunken;

/**
 * Provides a means of registering annotated methods into a registry at runtime.
 */
public final class AdaptsInvariantRegistrar {

    private AdaptsInvariantRegistrar() {
        throw becauseStaticsOnly();
    }

    public static <S extends Adaptable<S>> void registerAdaptationsInvariant(
            final Class<S> sourceClass, final AdapterRegistry<?> registry
    ) {
        final Lookup lookup = MethodHandles.lookup();
        Stream.of(sourceClass.getDeclaredMethods())
                .filter(m -> m.isAnnotationPresent(Adapts.class))
                .forEach(m -> {
                    final Adapts overrides = m.getAnnotation(Adapts.class);
                    final Class<?> sourceType = m.getDeclaringClass();
                    final Class<?> targetType = determineTargetType(m, overrides);
                    final Class<?>[] argumentTypes = determineArgumentTypes(m, overrides);
                    final MethodHandle rebound = convertMethod(m, lookup);
                    bindAdapterWithTypes(rebound, (Class<S>) sourceType, targetType, argumentTypes, registry);
                });
    }

    private static <S extends Adaptable<S>, T> void bindAdapterWithTypes(
            final MethodHandle unbound,
            final Class<S> sourceType, final Class<T> targetType, final Class<?>[] argumentTypes,
            final AdapterRegistry<?> registry
    ) {
        registry.registerAdaptation(sourceType, targetType, hasArgs(
                (s, a) -> {
                    try {
                        final Object[] buffer = new Object[a.length + 1];
                        buffer[0] = s;
                        System.arraycopy(a, 0, buffer, 1, a.length);
                        return (T) unbound.invokeWithArguments(buffer);
                    } catch (final Throwable t) {
                        throw becauseSunken(t);
                    }
                },
                argumentTypes
        ));
    }

    private static Class<?> constrainedTarget(
            final Class<?> override, final Class<?> limiting,
            final String errorFormat, final Object objectionable) {
        if (allows(override, limiting)) {
            return override;
        }
        throw becauseIllegal(errorFormat, objectionable);
    }

    private static Class<?> determineTargetType(final Method adapter, final Adapts overrides) {
        final Class<?> realReturn = adapter.getReturnType();
        final Class<?> overReturn = overrides.target();
        if (Adapts.class.equals(overReturn)) {
            return realReturn;
        }
        return constrainedTarget(overReturn, realReturn, "Invalid target specification for %s", adapter);
    }

    private static Class<?> constrainedArgument(
            final Class<?> override, final Class<?> limiting,
            final String errorFormat, final Object objectionable) {
        if (allows(limiting, override)) {
            return override;
        }
        throw becauseIllegal(errorFormat, objectionable);
    }

    private static Class<?>[] determineArgumentTypes(final Method adapter, final Adapts overrides) {
        final Class<?>[] realArgs = adapter.getParameterTypes();
        final Class<?>[] overArgs = overrides.parameterTypes();
        if (overArgs.length == 0) {
            return realArgs;
        }
        if (overArgs.length != realArgs.length) {
            throw becauseIllegal("Saw %s argument types - expected %s", overArgs.length, realArgs.length);
        }
        final Class<?>[] combinedArgs = new Class[realArgs.length];
        IntStream.range(0, combinedArgs.length).forEach(i ->
                combinedArgs[i] = constrainedArgument(overArgs[i], realArgs[i], "Invalid argument type at %s", i)
        );
        return combinedArgs;
    }

    private static MethodHandle convertMethod(final Method reflected, final Lookup permissions) {
        final Sink<IllegalAccessException> cantHappen = wrapper(iae -> becauseThrewBecauseIllegal(
                "The method %s was not accessible per %s",
                iae, reflected, permissions));
        final MethodHandle handle = sinking(sinkable(() -> permissions.unreflect(reflected)), cantHappen).get();
        cantHappen.raiseChecked(IllegalArgumentException.class);
        return handle;
    }
}
