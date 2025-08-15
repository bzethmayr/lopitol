package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.Adaptation;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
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

    @Test
    void adaptTo_listsAdapterRegistry_listsSources() {
        final ListsAdapterRegistry lists = underTest.adaptTo(ListsAdapterRegistry.class);

        final Set<Type> sources = lists.getSourcesFor(ListsAdapterRegistry.class);

        assertThat(sources, hasSize(1));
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
        final ListsAdapterRegistry lists = underTest.adaptTo(ListsAdapterRegistry.class);

        final Set<Type> targets = lists.getTargetsFrom(underTest.getClass());

        assertThat(targets, hasSize(1));
    }

    @Test
    void adaptTo_listsAdapterRegistry_whenInternalCorruption_listsSources() {
        final Evil evil = new Evil();
        underTest = new MappingAdapterRegistry<>(() -> evil.root, () -> evil.branch);
        final ListsAdapterRegistry lists = underTest.adaptTo(ListsAdapterRegistry.class);

        final Set<Type> sources = lists.getSourcesFor(ListsAdapterRegistry.class);

        assertThat(sources, hasSize(1));
    }

    @Test
    void adaptTo_listsAdapterRegistry_whenMoreInternalCorruption_listsSources() {
        final Evil evil = new Evil();
        evil.root.put(Nowhere.class, null);
        underTest = new MappingAdapterRegistry<>(() -> evil.root, () -> evil.branch);
        final ListsAdapterRegistry lists = underTest.adaptTo(ListsAdapterRegistry.class);

        final Set<Type> sources = lists.getSourcesFor(ListsAdapterRegistry.class);

        assertThat(sources, hasSize(1));
    }
}