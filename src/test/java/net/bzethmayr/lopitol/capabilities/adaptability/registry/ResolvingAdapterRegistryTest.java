package net.bzethmayr.lopitol.capabilities.adaptability.registry;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.TestsAdaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.TestsAdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.DynamicallyRegisteringAdaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.ResolvingAdapterRegistry.AmbiguousAdaptation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static net.zethmayr.fungu.test.TestConstants.EXPECTED;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;

class ResolvingAdapterRegistryTest implements TestsAdapterRegistry, TestsAdaptable {

    private final AdapterRegistry<?> wrapped = new ConcurrentAdapterRegistry();
    private final ResolvingAdapterRegistry underTest = new ResolvingAdapterRegistry(wrapped);

    @Test
    void findAdaptation_givenConcreteRegistryToListing_findsAdaptation() {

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

    @Test
    void adaptTo_whenResolvingRegistry_givenNoRegistrationThenRegistration_returnsNullThenAdapts() {
        class Transient implements DynamicallyRegisteringAdaptable<Transient> {
            @Override
            public AdapterRegistry<?> getAdapterRegistry() {
                return underTest;
            }
        }
        final Transient source = new Transient();

        final String priorResult = source.adaptTo(String.class);
        underTest.registerAdaptation(Transient.class, String.class, x -> EXPECTED);
        final String postResult = source.adaptTo(String.class);

        assertNull(priorResult);
        assertThat(postResult, is(EXPECTED));
    }

    @Test
    void ambiguousAdaptation_always_adaptsToNull() {
        final AmbiguousAdaptation<ResolvingAdapterRegistry, String> ambiguous = new AmbiguousAdaptation<>(
                List.of(mock(), mock()));

        assertNull(ambiguous.apply(underTest, new Object[]{}));
    }

    //TODO multiple targets at parent level (ambiguous)
    //TODO registry access (getter)
    //TODO construction fails (no listing)
}
