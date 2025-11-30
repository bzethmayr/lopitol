package net.bzethmayr.lopitol.capabilities.adaptability.annotation;

import net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.stream.Stream;

import static net.zethmayr.fungu.core.ExceptionFactory.becauseStaticsOnly;
import static net.zethmayr.fungu.throwing.SunkenException.becauseSunken;

public final class RegistrarRegistrar {

    private RegistrarRegistrar() {
        throw becauseStaticsOnly();
    }

    private static <S> Stream<Method> basicCandidates(final Class<S> sourceClass) {
        return Stream.of(sourceClass.getDeclaredMethods())
                .filter(m -> m.isAnnotationPresent(RegistersAdaptations.class))
                .filter(m -> m.getParameterCount() == 1);
    }

    private static void invokeRegistrars(
            final Object targetInstance, final Stream<Method> registrars, final AdapterRegistry<?> registry
    ) {
        registrars.forEach(m -> {
            try {
                m.invoke(targetInstance, registry);
            } catch (final InvocationTargetException ite) {
                throw becauseSunken(ite.getCause());
            } catch (final IllegalAccessException iae) {
                throw becauseSunken(iae);
            }
        });
    }

    /**
     * Runs static methods
     * marked with {@link RegistersAdaptations},
     * providing the adapter registry.
     * @param sourceClass a class to examine.
     * @param registry the registry.
     * @param <S> the source type.
     */
    public static <S> void callStaticRegistrars(
            final Class<S> sourceClass, final AdapterRegistry<?> registry
    ) {
        invokeRegistrars(
                null,
                basicCandidates(sourceClass)
                    .filter(m -> Modifier.isStatic(m.getModifiers())),
                registry
        );

    }

    /**
     * Runs all methods
     * marked with {@link RegistersAdaptations},
     * providing the adapter registry.
     * @param sourceInstance an instance to examine.
     * @param registry the registry.
     * @param <S> the source type.
     */
    public static <S> void callRegistrars(
            final S sourceInstance, final AdapterRegistry<?> registry
    ) {
        final Class<?> sourceClass = sourceInstance.getClass();
        invokeRegistrars(
                sourceInstance,
                basicCandidates(sourceClass),
                registry
        );
    }
}
