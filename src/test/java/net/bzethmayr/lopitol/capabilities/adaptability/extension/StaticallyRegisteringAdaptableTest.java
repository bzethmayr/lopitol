package net.bzethmayr.lopitol.capabilities.adaptability.extension;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.TestsAdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.ListsAdapterRegistry;
import net.bzethmayr.lopitol.types.meta.TypeToken;
import net.bzethmayr.lopitol.types.meta.TypeToken.TypeReference;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.hasArgs;
import static net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterRebinder.*;
import static net.bzethmayr.lopitol.capabilities.adaptability.extension.StaticallyRegisteringAdaptable.getAdapterRegistry;
import static net.zethmayr.fungu.test.MatcherFactory.has;
import static net.zethmayr.fungu.test.TestConstants.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests and demonstrates the capabilities of a static registry.
 */
public class StaticallyRegisteringAdaptableTest implements TestsAdapterRegistry {

    /**
     * We assume that classes may register some or all of their adaptations on static initialization -
     * this imposes a cost on find since we need to assure that the target class has been loaded.
     * This is done at find {@literal vs.} at register since we need to avoid initialization cycles.
     */
    private static class TestRoot extends StaticallyRegisteringAdaptable<TestRoot> {
        static {
            ADAPTER_REGISTRY.registerAdaptation(TestRoot.class, String.class, Adaptable.noArgs(x -> ROOT_SYMBOL));
        }

        private enum Roots {
            ONLY {
                private final AtomicReference<TestRoot> lazy = new AtomicReference<>();

                TestRoot get() {
                    return lazy.updateAndGet(r -> r == null ? new TestRoot() : r);
                }
            };
            abstract TestRoot get();
        }

        public static TestRoot getRoot() {
            return Roots.ONLY.get();
        }
    }

    private static class TestTrunk extends StaticallyRegisteringAdaptable<TestTrunk> {
        private static final Map<String, TestTrunk> NAMED_TRUNKS = new HashMap<>();
        static {
            ADAPTER_REGISTRY.registerAdaptation(TestRoot.class, TestTrunk.class,
                    rebinds(hasArgs((TestRoot s, Object[] a) -> NAMED_TRUNKS.computeIfAbsent((String) a[0], TestTrunk::new), String.class),
                            rejectMissingArguments()));
            ADAPTER_REGISTRY.registerAdaptation(TestTrunk.class, TestRoot.class, x -> TestRoot.getRoot());
            ADAPTER_REGISTRY.registerAdaptation(TestTrunk.class, String.class,
                    t -> TestRoot.getRoot().adaptTo(String.class) +  t.name);
            ADAPTER_REGISTRY.registerAdaptation(TestTrunk.class, new TypeReference<List<String>>() {},
                    t -> List.of(TestRoot.getRoot().adaptTo(String.class), t.name));
        }
        private final String name;
        private TestTrunk(final String name) {
            this.name = name;
        }
    }

    /**
     * This exposes listing capability if the underlying registry does.
     * In this case, the underlying registry is map-based and does.
     * Note that the registry may not be aware of all adaptations at the time of listing.
     */
    @Test
    void adaptTo_fromRegistry_toLists_returnsLists() {
        final ListsAdapterRegistry lists = getAdapterRegistry().adaptTo(ListsAdapterRegistry.class);

        assertNotNull(lists);
    }

    @Test
    void adaptTo_fromRoot_toString_returnsRootSymbol() {
        final TestRoot underTest = TestRoot.getRoot();

        assertThat(underTest, adaptsToRootSymbol());
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenName_returnsNamedTrunk() {
        final TestRoot underTest = TestRoot.getRoot();

        final TestTrunk result = underTest.adaptTo(TestTrunk.class, EXPECTED);

        assertThat(result, allOf(
                instanceOf(TestTrunk.class),
                has(t -> t.name, EXPECTED),
                has(t -> t.adaptTo(String.class), ROOT_SYMBOL + EXPECTED)
        ));
    }

    @Test
    void adaptTo_fromTrunk_toRoot_returnsRoot() {
        final TestTrunk underTest = new TestTrunk(EXPECTED);

        assertThat(underTest, adaptsTo(TestRoot.class, sameInstance(TestRoot.getRoot())));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenNothing_whenChecked_throwsIae() {
        final TestRoot underTest = TestRoot.getRoot();

        assertThrows(IllegalArgumentException.class, () -> underTest.adaptTo(TestTrunk.class));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenObject_whenChecked_throwsIae() {
        final TestRoot underTest = TestRoot.getRoot();

        assertThrows(IllegalArgumentException.class, () -> underTest.adaptTo(TestTrunk.class, NOT_EVEN_WRONG));
    }

    @Test
    void adaptTo_fromTrunk_toStringList_returnsList() {
        final TestTrunk underTest = new TestTrunk(EXPECTED);

        assertThat(underTest, adaptsTo(new TypeReference<List<String>>() {}, contains(ROOT_SYMBOL, EXPECTED)));
    }

    private static class TestParameterized<T> extends ParameterizedStaticallyRegisteringAdaptable<T, TestParameterized<T>> {
        private final TypeToken<TestParameterized<T>> valueType;
        private final T value;

        TestParameterized(final TypeToken<TestParameterized<T>> valueType, final T value) {
            this.valueType = valueType;
            this.value = value;
        }

        public T getValue() {
            return value;
        }

        @Override
        public TypeToken<TestParameterized<T>> getTypeToken() {
            return valueType;
        }
    }


    @Test
    void adaptTo_fromParameterized_toConcrete_adaptsOnlyFromSameParameterization() {
        getAdapterRegistry().registerAdaptation(new TypeReference<TestParameterized<String>>() {}, String.class,
                Adaptable.noArgs(TestParameterized::getValue));
        final TestParameterized<String> working = new TestParameterized<>(new TypeReference<>() {}, EXPECTED);
        final TestParameterized<List<String>> nonworking = new TestParameterized<>(new TypeReference<>() {}, List.of(UNEXPECTED));

        assertThat(working, adaptsTo(String.class, is(EXPECTED)));
        assertThat(nonworking, adaptsToNull(String.class));
        assertThat(working, adaptsTo(new TypeReference<>() {}, is(EXPECTED)));
    }

    @Test
    void adaptTo_fromParameterized_toParameterized_adaptsOnlyForMatchingParameters() {
        getAdapterRegistry().registerAdaptation(
                new TypeReference<TestParameterized<Collection<String>>>() {},
                new TypeReference<>() {},
                s -> new TestParameterized<String>(
                        new TypeReference<>() {}, String.join(",", s.getValue())
                )
        );
        final TestParameterized<Collection<String>> source =
                new TestParameterized<>(new TypeReference<>() {
                }, List.of("1", "2", "3"));

        assertThat(source, adaptsTo(new TypeReference<TestParameterized<String>>() {},
                has(TestParameterized::getValue, "1,2,3")
        ));
    }
}
