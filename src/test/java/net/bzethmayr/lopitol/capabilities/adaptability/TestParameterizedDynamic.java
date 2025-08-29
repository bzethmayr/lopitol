package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterizedDynamicallyRegisteringAdaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry;
import net.bzethmayr.lopitol.types.meta.TypeToken;

public record TestParameterizedDynamic<T>(
        TypeToken<TestParameterizedDynamic<T>> getTypeToken,
        AdapterRegistry<?> getAdapterRegistry,
        T getValue
) implements ParameterizedDynamicallyRegisteringAdaptable<T, TestParameterizedDynamic<T>> {
}
