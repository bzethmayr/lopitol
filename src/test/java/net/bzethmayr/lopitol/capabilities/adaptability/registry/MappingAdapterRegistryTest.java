package net.bzethmayr.lopitol.capabilities.adaptability.registry;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.Adaptation;
import net.bzethmayr.lopitol.capabilities.adaptability.TestsAdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.TestsWithAdaptables;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;

class MappingAdapterRegistryTest implements TestsAdapterRegistry {

    AdapterRegistry<?> underTest = new MappingAdapterRegistry<>(HashMap::new, HashMap::new);

    @Test
    void adaptTo_listsAdapterRegistry_listsTargets() {

        assertThat(underTest, hasListing(listsTargets(underTest.getClass(), hasSize(1))));
    }

    @Test
    void adaptTo_listsAdapterRegistry_listsSources() {

        assertThat(underTest, hasListing(listsSources(ListsAdapterRegistry.class, hasSize(1))));
    }

    private static class Evil {
        public final HashMap<Type, Map<Type, Adaptation<?, ?>>> root;
        public final HashMap<Type, Adaptation<?, ?>> branch;
        public Evil() {
            root = new HashMap<>();
            branch = new HashMap<>();
            branch.put(null, null);
            root.put(null, branch);
        }
    }

    @Test
    void adaptTo_listsAdapterRegistry_whenInternalCorruption_listsTargets() {
        final Evil evil = new Evil();
        underTest = new MappingAdapterRegistry<>(() -> evil.root, () -> evil.branch);

        assertThat(underTest, hasListing(listsTargets(underTest.getClass(), hasSize(1))));
    }

    @Test
    void adaptTo_listsAdapterRegistry_whenInternalCorruption_listsSources() {
        final Evil evil = new Evil();
        underTest = new MappingAdapterRegistry<>(() -> evil.root, () -> evil.branch);

        assertThat(underTest, hasListing(listsSources(ListsAdapterRegistry.class, hasSize(1))));
    }

    @Test
    void adaptTo_listsAdapterRegistry_whenMoreInternalCorruption_listsSources() {
        final Evil evil = new Evil();
        evil.root.put(TestsWithAdaptables.Nowhere.class, null);
        underTest = new MappingAdapterRegistry<>(() -> evil.root, () -> evil.branch);

        assertThat(underTest, hasListing(listsSources(ListsAdapterRegistry.class, hasSize(1))));
    }
}
