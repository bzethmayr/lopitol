package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.types.meta.TypeToken;

record TestParameterizedDynamic<T>(
        TypeToken<TestParameterizedDynamic<T>> getTypeToken,
        AdapterRegistry<?> getAdapterRegistry,
        T getValue
) implements ParameterizedDynamicallyRegisteringAdaptable<T, TestParameterizedDynamic<T>> {
}
