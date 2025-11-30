package net.bzethmayr.lopitol.capabilities.adaptability.annotation;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry;
import net.zethmayr.fungu.throwing.Sink;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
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
public final class AdaptsMethodRegistrar {

    private AdaptsMethodRegistrar() {
        throw becauseStaticsOnly();
    }

    /**
     * Registers methods marked with {@link Adapts} as adapter methods.
     * Dynamic adapters can adapt from instances of their own class to arbitrary targets.
     * Static adapters take the adaptation source as their first parameter.
     * @param sourceClass a class to examine
     * @param registry the adapter registry.
     */
    public static void registerAdapterMethods(
            final Class<?> sourceClass, final AdapterRegistry<?> registry
    ) {
        final Lookup lookup = MethodHandles.lookup();
        Stream.of(sourceClass.getDeclaredMethods())
                .filter(m -> m.isAnnotationPresent(Adapts.class))
                .forEach(m -> {
                    final Adapts overrides = m.getAnnotation(Adapts.class);
                    if (Modifier.isStatic(m.getModifiers())) {
                        bindStaticAdapter(m, overrides, lookup, registry);
                    } else {
                        bindDynamicAdapter(m, overrides, lookup, registry);
                    }
                });
    }

    /**
     * Static sources (and sources) are actually arguments, in terms of type constraint.
     * We can only increase the specificity or keep it the same.
     * This does not in itself require type invariance.
     * @param adapter the adapting method
     * @param overrides the informing annotation
     * @return the source type to register
     */
    private static Class<?> determineStaticSourceType(final Method adapter, final Adapts overrides) {
        final Class<?> realSource = adapter.getParameterTypes()[0];
        final Class<?> overSource = overrides.source();
        if (Adapts.class.equals(overSource)) {
            return realSource;
        }
        return constrainedArgument(overSource, realSource, "Invalid source specification for %s", adapter);
    }

    private static void checkSourceType(final Class<?> sourceType) {
        if (!allows(Adaptable.class, sourceType)) {
            throw becauseIllegal("%s is not an adaptable source", sourceType);
        }
    }

    private static <S extends Adaptable<S>, T> void bindStaticAdapter(
            final Method adapter, final Adapts overrides, final Lookup lookup, final AdapterRegistry<?> registry
    ) {
        final Class<?>[] realArgs = adapter.getParameterTypes();
        if (realArgs.length == 0) {
            throw becauseIllegal("Nothing to adapt at %s", adapter);
        }
        final Class<?> sourceType = determineStaticSourceType(adapter, overrides);
        checkSourceType(sourceType);
        final Class<?> targetType = determineTargetType(adapter, overrides);
        final Class<?>[] additionalArgumentTypes = new Class<?>[realArgs.length - 1];
        System.arraycopy(realArgs, 1, additionalArgumentTypes, 0, additionalArgumentTypes.length);
        final Class<?>[] argumentTypes = determineArgumentTypes(additionalArgumentTypes, overrides);
        final MethodHandle rebound = convertMethod(adapter, lookup);
        bindAdapterWithTypes(rebound, (Class<S>) sourceType, targetType, argumentTypes, registry);
    }

    private static <S extends Adaptable<S>, T> void bindDynamicAdapter(
            final Method adapter, final Adapts overrides, final Lookup lookup, final AdapterRegistry<?> registry
    ) {
        final Class<?> sourceType = adapter.getDeclaringClass();
        checkSourceType(sourceType);
        final Class<?> targetType = determineTargetType(adapter, overrides);
        final Class<?>[] argumentTypes = determineArgumentTypes(adapter.getParameterTypes(), overrides);
        final MethodHandle rebound = convertMethod(adapter, lookup);
        bindAdapterWithTypes(rebound, (Class<S>) sourceType, targetType, argumentTypes, registry);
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
        if (void.class.equals(realReturn)) {
            throw becauseIllegal("%s does not return a value", adapter);
        }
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

    private static Class<?>[] determineArgumentTypes(final Class<?>[] realArgs, final Adapts overrides) {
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
