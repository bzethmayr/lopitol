package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.Adaptation;
import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.BoundAdaptation;
import net.bzethmayr.lopitol.types.meta.TypeToken;
import net.bzethmayr.lopitol.types.meta.TypeToken.TypeReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Type;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DelegatingAdapterRegistryTest {

    LocalAdapterRegistry primary;
    AdapterRegistry<?> secondary;
    AdapterRegistry<?> tertiary;

    DelegatingAdapterRegistry underTest;

    @BeforeEach
    void setUpRegistryMocks() {
        primary = spy(new LocalAdapterRegistry());
        secondary = mock();
        tertiary = mock();
    }

    @Test
    void delegatingAdapterRegistry_givenNoRegistries_throws() {
        assertThrows(IllegalArgumentException.class, () -> new DelegatingAdapterRegistry(null));
    }

    @Test
    void registerAdaptation_givenNoPrimaryRegistry_doesNothing() {
        underTest = new DelegatingAdapterRegistry(null, primary, secondary);
        reset(primary, secondary, tertiary);

        underTest.registerAdaptation(new TypeReference<TestParameterizedDynamic<String>>() {},
                String.class, TestParameterizedDynamic::toString);

        verifyNoInteractions(primary, secondary, tertiary);
    }

    @Test
    void registerAdaptation_givenPrimaryRegistry_registersWithPrimary() {
        underTest = new DelegatingAdapterRegistry(primary, secondary, tertiary);
        reset(primary, secondary, tertiary);
        final TypeToken<TestParameterizedDynamic<String>> sourceToken = new TypeReference<>() {};

        underTest.registerAdaptation(sourceToken,
                String.class, TestParameterizedDynamic::toString);

        verify(primary).registerAdaptation(any(TypeToken.class), any(TypeToken.class), any(Adaptation.class));
        verifyNoInteractions(secondary, tertiary);
    }

    @Test
    void findAdaptation_givenNoPrimary_checksAdditionalInOrder() {
        underTest = new DelegatingAdapterRegistry(null, secondary, tertiary);
        reset(primary, secondary, tertiary);

        assertNull(underTest.findAdaptation(new TypeReference<TestParameterizedDynamic<String>>() {}, String.class));

        verify(secondary).findAdaptation(any(TypeToken.class), any(TypeToken.class));
        verify(tertiary).findAdaptation(any(TypeToken.class), any(TypeToken.class));
        verifyNoInteractions(primary);
    }

    @Test
    void findAdaptation_givenNoTertiary_checksProvidedInOrder() {
        underTest = new DelegatingAdapterRegistry(primary, secondary);
        reset(primary, secondary, tertiary);

        assertNull(underTest.findAdaptation(new TypeReference<TestParameterizedDynamic<String>>() {}, String.class));

        verify(primary).findAdaptation(any(TypeToken.class), any(TypeToken.class));
        verify(secondary).findAdaptation(any(TypeToken.class), any(TypeToken.class));
        verifyNoInteractions(tertiary);
    }

    @Test
    void adaptTo_toLists_lists() {
        underTest = new DelegatingAdapterRegistry(primary, secondary);
        verify(primary).adaptTo(ListsAdapterRegistry.class);
        verify(secondary).adaptTo(ListsAdapterRegistry.class);

        final ListsAdapterRegistry lists = underTest.adaptTo(ListsAdapterRegistry.class);

        final Set<Type> sources = lists.getSourcesFor(ListsAdapterRegistry.class);
        assertThat(sources, hasSize(2));
        final Set<Type> targets = lists.getTargetsFrom(LocalAdapterRegistry.class);
        assertThat(targets, hasSize(1));
    }
}