package net.bzethmayr.lopitol.capabilities.adaptability;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static net.bzethmayr.lopitol.capabilities.adaptability.AdaptsRegistrar.registerAdaptations;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

class AdaptsRegistrarTest {

    private AdapterRegistry<?> registry;
    private TestRoot root;

    private record TestRoot(AdapterRegistry<?> registry) implements DynamicallyRegisteringAdaptable<TestRoot> {

        @Override
        public AdapterRegistry<?> getAdapterRegistry() {
            return registry;
        }

        @Adapts
        public String name() {
            return "/";
        }
    }

    private record TestTrunk(AdapterRegistry<?> registry,
                             String name) implements DynamicallyRegisteringAdaptable<TestTrunk> {

            private static final Map<String, TestTrunk> TRUNKS = new HashMap<>();

            @Override
            public AdapterRegistry<?> getAdapterRegistry() {
                return registry;
            }

            private TestTrunk(final AdapterRegistry<?> registry, final String name) {
                this.registry = registry;
                TRUNKS.putIfAbsent(name, this);
                this.name = name;
            }

            @Adapts
            public String path(final TestRoot root) {
                return root.adaptTo(String.class) + name;
            }
        }

    @BeforeEach
    void setUpRegistry() {
        registry = new LocalAdapterRegistry();
        root = new TestRoot(registry);
    }

    @Test
    void registerAdaptations_registersSimplestAdaptation() {
        registerAdaptations(TestRoot.class, registry);

        assertThat(root.adaptTo(String.class), is("/"));
    }

    @Test
    void registerAdaptations_registersAdaptationWithArgument() {
        registerAdaptations(TestRoot.class, registry);
        registerAdaptations(TestTrunk.class, registry);

        final TestTrunk trunk = new TestTrunk(registry, "foo");

        assertThat(trunk.adaptTo(String.class, root), is("/foo"));
    }
}