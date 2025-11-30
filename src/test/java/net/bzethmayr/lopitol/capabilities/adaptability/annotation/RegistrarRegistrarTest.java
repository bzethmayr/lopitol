package net.bzethmayr.lopitol.capabilities.adaptability.annotation;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.BoundAdaptation;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry;
import net.zethmayr.fungu.test.ExampleCheckedException;
import net.zethmayr.fungu.test.ExampleUncheckedException;
import net.zethmayr.fungu.throwing.SunkenException;
import org.junit.jupiter.api.Test;

import static net.bzethmayr.lopitol.capabilities.adaptability.annotation.RegistrarRegistrar.callRegistrars;
import static net.bzethmayr.lopitol.capabilities.adaptability.annotation.RegistrarRegistrar.callStaticRegistrars;
import static net.zethmayr.fungu.test.TestConstants.EXPECTED;
import static net.zethmayr.fungu.test.TestHelper.invokeDefaultConstructor;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class RegistrarRegistrarTest {

    @Test
    void registrarRegistrar_whenInstantiated_throwsInstead() {
        assertThrows(UnsupportedOperationException.class,

                () -> invokeDefaultConstructor(RegistrarRegistrar.class));
    }

    private static class Plain implements Adaptable<Plain> {

        static void takesARegistry(final AdapterRegistry<?> registry) {
            registry.registerAdaptation(Plain.class, Plain.class, s -> s);
        }
    }

    @Test
    void callStaticRegistrars_givenPlain_doesNothing() {
        final AdapterRegistry<?> registry = mock();

        callStaticRegistrars(Plain.class, registry);

        verifyNoInteractions(registry);
    }

    private static class Marked implements Adaptable<Marked> {

        @RegistersAdaptations
        void registeringDynamicMethod(final AdapterRegistry<?> registry) {
            registry.registerAdaptation(Plain.class, Marked.class, s -> this);
        }

        @RegistersAdaptations
        static void registeringStaticMethod(final AdapterRegistry<?> registry) {
            registry.registerAdaptation(Marked.class, Marked.class, s -> s);
        }

        @RegistersAdaptations
        static void invalidUsageNoArguments() {

        }

        @RegistersAdaptations
        static void invalidUsageMoreArguments(final AdapterRegistry<?> registry, final String foo) {

        }
    }

    @Test
    void callStaticRegistrars_givenMarked_invokesStaticRegistrar() {
        final AdapterRegistry<?> registry = mock();

        callStaticRegistrars(Marked.class, registry);

        verify(registry).registerAdaptation(eq(Marked.class), eq(Marked.class), any(BoundAdaptation.class));
        verifyNoMoreInteractions(registry);
    }

    @Test
    void callRegistrars_givenMarked_invokesAllRegistrars() {
        final AdapterRegistry<?> registry = mock();
        final Marked marked = new Marked();

        callRegistrars(marked, registry);

        verify(registry).registerAdaptation(eq(Marked.class), eq(Marked.class), any(BoundAdaptation.class));
        verify(registry).registerAdaptation(eq(Plain.class), eq(Marked.class), any(BoundAdaptation.class));
        verifyNoMoreInteractions(registry);
    }

    @Test
    void callRegistrars_givenPlain_doesNothing() {
        final AdapterRegistry<?> registry = mock();
        final Plain plain = new Plain();

        callRegistrars(plain, registry);

        verifyNoInteractions(registry);
    }

    private static class Dramatic {
        @RegistersAdaptations
        private static void accessGranted(final AdapterRegistry<?> registry) {

        }
    }

    @Test
    void callRegistrars_givenPrivateMethod_throwsWrapped() {
        final AdapterRegistry<?> registry = mock();
        assertThat(assertThrows(SunkenException.class, () ->

                        callStaticRegistrars(Dramatic.class, registry)).getCause(),

                instanceOf(IllegalAccessException.class));
    }

    private static class Troublesome {
        @RegistersAdaptations
        static void kaboom(final AdapterRegistry<?> registry) {
            throw new ExampleUncheckedException(EXPECTED);
        }
    }

    @Test
    void callsRegistrars_givenRegistrarThrows_throwsWrapped() {
        final AdapterRegistry<?> registry = mock();
        assertThat(assertThrows(SunkenException.class, () ->

                        callStaticRegistrars(Troublesome.class, registry)).getCause(),

                instanceOf(ExampleUncheckedException.class));
    }
}