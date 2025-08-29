package net.bzethmayr.lopitol.capabilities.adaptability.registry;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.DynamicallyRegisteringAdaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterizedDynamicallyRegisteringAdaptable;
import net.bzethmayr.lopitol.types.meta.TypeToken;
import net.bzethmayr.lopitol.types.meta.TypeToken.TypeReference;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ResolvingAdapterRegistryTest {

    private final AdapterRegistry<?> wrapped = new ConcurrentAdapterRegistry();
    private final ResolvingAdapterRegistry underTest = new ResolvingAdapterRegistry(wrapped);

    @Test
    void findAdaptation_givenConcreteRegistryToListing_somethingSomething() {

        final Adaptable.Adaptation<ConcurrentAdapterRegistry, ListsAdapterRegistry> result = underTest.findAdaptation(
                ConcurrentAdapterRegistry.class, ListsAdapterRegistry.class);

        assertNotNull(result);
    }

    @Test
    void findAdaptation_givenRelatedRawTypes_canAdaptChildAsParent() {
        class Parent implements DynamicallyRegisteringAdaptable<Parent> {
            @Override
            public AdapterRegistry<?> getAdapterRegistry() {
                return underTest;
            }
        }
        class Child extends Parent {
            @Override
            public AdapterRegistry<?> getAdapterRegistry() {
                return underTest;
            }
        }
        class Target {

        }
        underTest.registerAdaptation(Parent.class, Target.class, p -> new Target());

        assertThat(new Child().adaptTo(Target.class), instanceOf(Target.class));
    }
}