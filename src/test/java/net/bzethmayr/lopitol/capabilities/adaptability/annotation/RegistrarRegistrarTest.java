package net.bzethmayr.lopitol.capabilities.adaptability.annotation;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.BoundAdaptation;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry;
import org.junit.jupiter.api.Test;

import static net.bzethmayr.lopitol.capabilities.adaptability.annotation.RegistrarRegistrar.callRegistrars;
import static net.bzethmayr.lopitol.capabilities.adaptability.annotation.RegistrarRegistrar.callStaticRegistrars;
import static org.mockito.Mockito.*;

class RegistrarRegistrarTest {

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
}