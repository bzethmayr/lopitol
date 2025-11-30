package net.bzethmayr.lopitol.capabilities.adaptability.annotation;

import net.bzethmayr.lopitol.capabilities.adaptability.*;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.DynamicallyRegisteringAdaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.LocalAdapterRegistry;
import net.zethmayr.fungu.test.TestHelper;
import net.zethmayr.fungu.throwing.SunkenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static net.bzethmayr.lopitol.capabilities.adaptability.annotation.AdaptsMethodRegistrar.registerAdapterMethods;
import static net.zethmayr.fungu.core.ExceptionFactory.becauseIllegal;
import static net.zethmayr.fungu.test.TestConstants.SHIBBOLETH;
import static net.zethmayr.fungu.test.TestConstants.UNEXPECTED;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AdaptsMethodRegistrarTest implements TestsAdaptable {

    @Test
    void adaptsInvariantRegistrar_whenInstantiated_throwsInstead() {
        assertThrows(UnsupportedOperationException.class, () ->

                TestHelper.invokeDefaultConstructor(AdaptsMethodRegistrar.class));
    }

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

        @Adapts
        public Object askName(final String name) {
            if (name.equals("/")) {
                return "yes that is my getName";
            }
            throw becauseIllegal("this is not my getName");
        }
    }

    private record TestTrunk(AdapterRegistry<?> registry, String name)
            implements DynamicallyRegisteringAdaptable<TestTrunk> {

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
    void registerAdapterMethods_registersSimplestAdaptation() {
        registerAdapterMethods(TestRoot.class, registry);

        assertThat(root.adaptTo(String.class), is("/"));
    }

    @Test
    void registeredAdaptation_whenThrows_throwsSunken() {
        registerAdapterMethods(TestRoot.class, registry);
        final RuntimeException expected = assertThrows(SunkenException.class, () -> {
            root.adaptTo(Object.class, "foo");
        });
        assertThat(expected.getCause(), instanceOf(IllegalArgumentException.class));
    }

    @Test
    void registerAdapterMethods_registersAdaptationWithArgument() {
        registerAdapterMethods(TestRoot.class, registry);
        registerAdapterMethods(TestTrunk.class, registry);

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
    void registerAdapterMethods_givenTypeVagary_registersAtVagueTypes() {
        registerAdapterMethods(Argumentative.class, registry);
        final Adaptable<?> source = new Argumentative(registry);
        registerAdapterMethods(Argumentative.class, registry);

        assertThat(source, adaptsTo(Object.class, is(SHIBBOLETH)));
        assertThat(source, adaptsTo(AdapterRegistry.class, is(registry)));
        assertThat(source.adaptTo(CharSequence.class, "foo"), is("foo"));
    }

    private class UnrelatedTarget implements DynamicallyRegisteringAdaptable<UnrelatedTarget> {
        @Override
        @Adapts(target = String.class)
        public AdapterRegistry<?> getAdapterRegistry() {
            return registry;
        }
    }

    @Test
    void registerAdapterMethods_givenIncompatibleReturn_throws() {
        assertThrows(IllegalArgumentException.class, () ->

                registerAdapterMethods(UnrelatedTarget.class, registry));
    }

    private class OverspecifiedTarget implements DynamicallyRegisteringAdaptable<OverspecifiedTarget> {
        @Override
        @Adapts(target = LocalAdapterRegistry.class)
        public AdapterRegistry<?> getAdapterRegistry() {
            return registry;
        }
    }

    @Test
    void registerAdapterMethods_givenOverspecifiedReturn_throws() {
        assertThrows(IllegalArgumentException.class, () ->

                registerAdapterMethods(OverspecifiedTarget.class, registry));
    }

    private class TooManyArguments implements DynamicallyRegisteringAdaptable<TooManyArguments> {
        @Override
        @Adapts(parameterTypes = {Object.class})
        public AdapterRegistry<?> getAdapterRegistry() {
            return registry;
        }
    }

    @Test
    void registerAdapterMethods_givenTooManyArguments_throws() {
        assertThrows(IllegalArgumentException.class, () ->

                registerAdapterMethods(TooManyArguments.class, registry));
    }

    private class UnderspecifiedArguments implements DynamicallyRegisteringAdaptable<UnderspecifiedArguments> {
        @Override
        public AdapterRegistry<?> getAdapterRegistry() {
            return registry;
        }

        @Adapts(parameterTypes = {Object.class, String.class})
        public String intercalate(final String start, final String end) {
            return start + this + end;
        }
    }

    @Test
    void registerAdapterMethods_givenUnderspecifiedArguments_throws() {
        assertThrows(IllegalArgumentException.class, () ->

                registerAdapterMethods(UnderspecifiedArguments.class, registry));
    }

    private class AdaptsStatically implements Adaptable<AdaptsStatically> {

        @Adapts
        static String intercalate(final UnderspecifiedArguments middle, final String start, final String end) {
            return middle.intercalate(start, end);
        }
    }

    @Test
    void registerAdapterMethods_givenStaticAdapter_registersAgainstFirstArgument() {
        final UnderspecifiedArguments target = new UnderspecifiedArguments();

        registerAdapterMethods(AdaptsStatically.class, registry);

        assertThat(target.adaptTo(String.class, "<", ">"), allOf(
                startsWith("<"), endsWith(">")
        ));
    }

    private static class AdaptsNonAdaptables {
        private String value;

        AdaptsNonAdaptables(final String value) {
            this.value = value;
        }

        @Adapts
        public static AdaptsNonAdaptables fromString(final String notAdaptable) {
            return new AdaptsNonAdaptables(notAdaptable);
        }
    }

    @Test
    void registerAdapterMethods_givenStaticAdapterAgainstNotAdaptable() {

        assertThrows(IllegalArgumentException.class, () ->

                registerAdapterMethods(AdaptsNonAdaptables.class, registry));
    }

    private static class AdaptsMismatchedSource {

        @Adapts(source = TestRoot.class)
        public static AdaptsMismatchedSource oddly(final TestTrunk source) {
            return new AdaptsMismatchedSource();
        }
    }

    @Test
    void registerAdapterMethods_givenSourceMismatchOnStatic_throws() {

        assertThrows(IllegalArgumentException.class, () ->

                registerAdapterMethods(AdaptsMismatchedSource.class, registry));
    }

    private class AdaptsIllegally {

        @Adapts
        String phantom(final AdaptsIllegally source) {
            return UNEXPECTED;
        }
    }

    @Test
    void registerAdapterMethods_givenDynamicAdapterNotAdaptable_throws() {

        assertThrows(IllegalArgumentException.class, () ->

                registerAdapterMethods(AdaptsIllegally.class, registry));
    }

    private class DoesNotAdapt {
        @Adapts
        public static void nothingForSomething(final TestRoot root) {}
    }

    @Test
    void registerAdapterMethods_givenVoidAdapter_throws() {

        assertThrows(IllegalArgumentException.class, () ->

                registerAdapterMethods(DoesNotAdapt.class, registry));
    }

    private static class AdaptsNothing {
        @Adapts
        public static AdaptsNothing somethingForNothing() {
            return new AdaptsNothing();
        }
    }

    @Test
    void registerAdapterMethods_givenNoSourceArgument_throws() {

        assertThrows(IllegalArgumentException.class, () ->

                registerAdapterMethods(AdaptsNothing.class, registry));
    }
}
