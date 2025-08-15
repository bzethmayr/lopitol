package net.bzethmayr.lopitol.capabilities.adaptability;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;

class MappingAdapterRegistryTest {

    AdapterRegistry<?> underTest = new MappingAdapterRegistry<>(HashMap::new, HashMap::new);

    @Test
    void adaptTo_listsAdapterRegistry_listsTargets() {
        final ListsAdapterRegistry lists = underTest.adaptTo(ListsAdapterRegistry.class);

        final Set<Type> targets = lists.getTargetsFrom(underTest.getClass());

        assertThat(targets, hasSize(1));
    }
}