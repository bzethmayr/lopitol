package net.bzethmayr.lopitol.capabilities.adaptability;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static net.bzethmayr.lopitol.capabilities.adaptability.AdaptsInvariantRegistrar.registerAdaptationsInvariant;
import static net.zethmayr.fungu.test.TestConstants.SHIBBOLETH;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AdaptsInvariantRegistrarTest implements TestsAdaptable {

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
    void registerAdaptations_Invariant_registersSimplestAdaptation() {
        registerAdaptationsInvariant(TestRoot.class, registry);

        assertThat(root.adaptTo(String.class), is("/"));
    }

    @Test
    void registerAdaptations_Invariant_registersAdaptationWithArgument() {
        registerAdaptationsInvariant(TestRoot.class, registry);
        registerAdaptationsInvariant(TestTrunk.class, registry);

        final TestTrunk trunk = new TestTrunk(registry, "foo");

        assertThat(trunk.adaptTo(String.class, root), is("/foo"));
    }

    private static class Argumentative implements DynamicallyRegisteringAdaptable<Argumentative> {
        private final AdapterRegistry<?> registry;

        @Override
        @Adapts(target = AdapterRegistry.class)
        public AdapterRegistry<?> getAdapterRegistry() {
            return registry;
        }

        /**
         * These methods yield no coverage when called via {@link Adaptable#adaptTo},
         * which I think is a good thing {@literal vs.} a bad thing -
         * it means integration uses aren't as likely to be counted.
         * @return a shibboleth.
         */
        @Adapts(target = Object.class)
        String adaptsAnotherThing() {
            return SHIBBOLETH;
        }

        @Adapts(target = CharSequence.class, parameterTypes = {String.class})
                String sequenceIdentity(final Object parameter) {
            return parameter.toString();
        }

        Argumentative(final AdapterRegistry<?> registry) {
            this.registry = registry;
        }
    }

    @Test
    void registerAdaptationsInvariant_givenTypeVagary_registersAtVagueTypes() {
        registerAdaptationsInvariant(Argumentative.class, registry);
        final Adaptable<?> source = new Argumentative(registry);
        AdaptsInvariantRegistrar.registerAdaptationsInvariant(Argumentative.class, registry);

        assertThat(source, adaptsTo(Object.class, is(SHIBBOLETH)));
        assertThat(source, adaptsTo(AdapterRegistry.class, is(registry)));
        assertThat(source.adaptTo(CharSequence.class, "foo"), is("foo"));
    }

    private class BadlyAnnotated implements DynamicallyRegisteringAdaptable<BadlyAnnotated> {
        @Override
        @Adapts(target = String.class)
        public AdapterRegistry<?> getAdapterRegistry() {
            return registry;
        }
    }

    @Test
    void registerAdaptationsInvariant_givenIncompatibleReturn_throws() {
        assertThrows(IllegalArgumentException.class, () ->

                registerAdaptationsInvariant(BadlyAnnotated.class, registry));
    }
}