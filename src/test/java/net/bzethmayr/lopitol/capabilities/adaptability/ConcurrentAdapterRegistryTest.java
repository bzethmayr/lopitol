package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.Adaptation;
import net.bzethmayr.lopitol.types.meta.TypeToken;
import net.bzethmayr.lopitol.types.meta.TypeToken.TypeReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.hasArgs;
import static net.zethmayr.fungu.test.MatcherFactory.has;
import static net.zethmayr.fungu.test.TestConstants.NOT_EVEN_WRONG;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

class ConcurrentAdapterRegistryTest {

    ConcurrentAdapterRegistry underTest;
    TestRoot root;

    private record TestRoot(AdapterRegistry<?> getAdapterRegistry) implements DynamicallyRegisteringAdaptable<TestRoot> {
    }

    private record TestTrunk(AdapterRegistry<?> getAdapterRegistry,
                             String name) implements DynamicallyRegisteringAdaptable<TestTrunk> {
    }

    @BeforeEach
    void setUpUnderTest() {
        underTest = new ConcurrentAdapterRegistry();
        final Map<String, TestTrunk> enclosedTrunks = new HashMap<>();
        underTest.registerAdaptation(TestRoot.class, TestTrunk.class, hasArgs(
                (s, a) ->
                        enclosedTrunks.computeIfAbsent((String) a[0], k -> new TestTrunk(underTest, k)),
                String.class
        ));
        root = new TestRoot(underTest);
        underTest.registerAdaptation(TestTrunk.class, TestRoot.class, x -> root);
        underTest.registerAdaptation(TestRoot.class, String.class, x -> "/");
        underTest.registerAdaptation(TestTrunk.class, String.class, t -> root.adaptTo(String.class) + t.name());
        underTest.registerAdaptation(TestRoot.class, new TypeReference<Map<String, String>>() {
                }, x -> enclosedTrunks.entrySet().stream()
                .collect(Collectors.toMap(Entry::getKey, e -> e.getValue().adaptTo(String.class)))
        );
    }

    @Test
    void findAdaptation_givenTokens_onlyFindsByTokens() {
        final TypeToken<Map<String, String>> lookupToken = new TypeReference<>() {
        };
        final Class<?> lookupRaw = Map.class;
        final Map<String, String> instance = new HashMap<>();
        final Class<?> lookupSubclass = instance.getClass();

        final Adaptation<TestRoot, Map<String, String>> result = underTest.findAdaptation(TestRoot.class, lookupToken);
        assertNotNull(result);
        assertNull(underTest.findAdaptation(TestRoot.class, lookupRaw));
        assertNull(underTest.findAdaptation(TestRoot.class, lookupSubclass));
    }

    @Test
    void findAdaptation_givenClasses_findsByClasses() {
        final TypeToken<String> lookupToken = new TypeReference<>() {
        };
        final Class<String> lookupClass = String.class;
        final Class<?> lookupRaw = "".getClass();

        final Adaptation<TestRoot, String> result = underTest.findAdaptation(TestRoot.class, lookupClass);
        assertNotNull(result);
        assertNotNull(underTest.findAdaptation(TestRoot.class, lookupToken));
        assertNotNull(underTest.findAdaptation(TestRoot.class, lookupRaw));
    }

    private record TestGeneric<T>(
            TypeToken<TestGeneric<T>> getTypeToken,
            AdapterRegistry<?> getAdapterRegistry,
            T value) implements ParameterizedDynamicallyRegisteringAdaptable<T, TestGeneric<T>> {
    }

    @Test
    void findAdaptation_givenSourceTokens_onlyFindsByTokens() {
        underTest.registerAdaptation(new TypeReference<TestGeneric<Set<String>>>() {
        }, new TypeReference<Map<String, TestTrunk>>() { // eliding the target type reduces clarity here
        }, Adaptable.noArgs(g ->
                g.value().stream().collect(Collectors.toMap(s -> s, s -> new TestTrunk(underTest, s)))));
        final TestGeneric<Set<String>> sourceInstance = new TestGeneric<>(
                new TypeReference<>() {
                },
                underTest,
                Set.of("first", "second", "third")
        );

        final TypeToken<Map<String, TestTrunk>> lookupToken = new TypeReference<>() {
        };
        assertNotNull(underTest.findAdaptation(new TypeReference<TestGeneric<Set<String>>>() {
        }, lookupToken));
        assertNull(underTest.findAdaptation(TestGeneric.class, Map.class));
        assertNull(underTest.findAdaptation(TestGeneric.class, lookupToken));
        assertNull(underTest.findAdaptation(new TypeReference<TestGeneric<Set<String>>>() {
        }, Map.class));
        final Map<String, TestTrunk> result = sourceInstance.adaptTo(lookupToken);
        assertThat(result, allOf(
                aMapWithSize(3),
                has((Map<String, TestTrunk> m) -> m.get("first"), allOf(
                        has(TestTrunk::name, "first"),
                        has(t -> t.adaptTo(String.class), "/first")
                ))
        ));
        assertNull(sourceInstance.adaptTo(Map.class));
    }

    @Test
    void findAdaptations_givenAllTokens_onlyFindsByTokens() {
        final TypeToken<TestGeneric<Set<String>>> sourceToken = new TypeReference<>() {};
        final TypeToken<TestGeneric<String>> lookupToken = new TypeReference<>() {};
        underTest.registerAdaptation(sourceToken, lookupToken, g ->
                new TestGeneric<>(lookupToken, underTest, String.join(",", g.value())));

        final TestGeneric<Set<String>> source = new TestGeneric<>(sourceToken, underTest,
                IntStream.rangeClosed(1, 3).mapToObj(i -> "" + i).collect(Collectors.toSet()));

        assertThat(source.adaptTo(sourceToken), nullValue());
        final TestGeneric<String> result = source.adaptTo(lookupToken);
        assertThat(result.value(), is("1,2,3"));
        assertNull(result.adaptTo(sourceToken));
        assertNull(result.adaptTo(lookupToken));
    }

    @Test
    void findAdaptations_fromParameterized_toConcrete_adaptsFromMatchingParameters() {
        final TypeToken<TestGeneric<Set<String>>> sourceToken = new TypeReference<>() {};
        underTest.registerAdaptation(sourceToken, String.class, g ->
                String.join(",", g.value()));
        final TestGeneric<Set<String>> source = new TestGeneric<>(sourceToken, underTest,
                IntStream.rangeClosed(1, 3).mapToObj(i -> "" + i).collect(Collectors.toSet()));

        final String result = source.adaptTo(String.class);

        assertThat(result, is("1,2,3"));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenNothing_whenUnchecked_throwsAbe() {

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> root.adaptTo(TestTrunk.class));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenObject_whenUnchecked_throwsCce() {

        assertThrows(ClassCastException.class, () -> root.adaptTo(TestTrunk.class, NOT_EVEN_WRONG));
    }

    @Test
    void adaptTo_fromRoot_toStringList_returnsNull() {

        assertNull(root.adaptTo(new TypeReference<List<String>>() {
        }));
    }

    @Test
    void adaptTo_fromRegistry_toLists_returnsLists() {

        final ListsAdapterRegistry lists = underTest.adaptTo(ListsAdapterRegistry.class);

        assertNotNull(lists);
        assertThat(lists.getSourcesFor(ListsAdapterRegistry.class), contains(underTest.getClass()));
        assertThat(lists.getTargetsFrom(TestRoot.class), hasSize(3));
    }
}