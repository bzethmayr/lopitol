package net.bzethmayr.lopitol.capabilities.adaptability.registry;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.TestsAdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.DynamicallyRegisteringAdaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterizedDynamicallyRegisteringAdaptable;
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

class ConcurrentAdapterRegistryTest implements TestsAdapterRegistry {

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

        assertThat(underTest, hasAdaptation(TestRoot.class, lookupToken));
        assertThat(underTest, hasNoAdaptation(TestRoot.class, lookupRaw));
        assertThat(underTest, hasNoAdaptation(TestRoot.class, HashMap.class));
    }

    @Test
    void findAdaptation_givenClasses_findsByClassesOrClassTokens() {
        final TypeToken<String> lookupToken = new TypeReference<>() {};
        final TypeToken<CharSequence> superToken = new TypeReference<>() {};
        final Class<String> lookupClass = String.class;
        final Class<?> lookupRaw = "".getClass();

        assertThat(underTest, hasAdaptation(TestRoot.class, lookupClass));
        assertThat(underTest, hasAdaptation(TestRoot.class, lookupToken));
        assertThat(underTest, hasNoAdaptation(TestRoot.class, superToken));
        assertThat(underTest, hasAdaptation(TestRoot.class, lookupRaw));
    }

    private record TestGeneric<T>(
            TypeToken<TestGeneric<T>> getTypeToken,
            AdapterRegistry<?> getAdapterRegistry,
            T value) implements ParameterizedDynamicallyRegisteringAdaptable<T, TestGeneric<T>> {
    }

    @Test
    void findAdaptation_givenSourceTokens_onlyFindsByTokens() {
        underTest.registerAdaptation(new TypeReference<TestGeneric<Set<String>>>() {}, new TypeReference<Map<String, TestTrunk>>() {}, Adaptable.noArgs(
                g -> g.value().stream().collect(Collectors.toMap(s -> s, s -> new TestTrunk(underTest, s)))));
        final TestGeneric<Set<String>> sourceInstance = new TestGeneric<>(
                new TypeReference<>() {}, underTest, Set.of("first", "second", "third")
        );
        final TypeToken<Map<String, TestTrunk>> lookupToken = new TypeReference<>() {};

        assertThat(underTest, hasAdaptation(new TypeReference<TestGeneric<Set<String>>>() {}, lookupToken));
        assertThat(underTest, hasNoAdaptation(TestGeneric.class, Map.class));
        assertThat(underTest, hasNoAdaptation(TestGeneric.class, lookupToken));
        assertThat(underTest, hasNoAdaptation(new TypeReference<TestGeneric<Set<String>>>() {}, Map.class));
        assertThat(sourceInstance, allOf(
                adaptsTo(lookupToken, allOf(
                        aMapWithSize(3),
                        has((Map<String, TestTrunk> m) -> m.get("first"), allOf(
                                has(TestTrunk::name, "first"),
                                has(t -> t.adaptTo(String.class), "/first")
                        ))
                )),
                adaptsToNull(Map.class)
        ));
    }

    @Test
    void findAdaptations_givenAllTokens_onlyFindsByTokens() {
        final TypeToken<TestGeneric<Set<String>>> sourceToken = new TypeReference<>() {};
        final TypeToken<TestGeneric<String>> lookupToken = new TypeReference<>() {};
        underTest.registerAdaptation(sourceToken, lookupToken, g ->
                new TestGeneric<>(lookupToken, underTest, String.join(",", g.value())));

        final TestGeneric<Set<String>> source = new TestGeneric<>(sourceToken, underTest,
                IntStream.rangeClosed(1, 3).mapToObj(i -> "" + i).collect(Collectors.toSet()));

        assertThat(source, allOf(
                adaptsToNull(sourceToken),
                adaptsTo(lookupToken, allOf(
                        has(TestGeneric::value, "1,2,3"),
                        adaptsToNull(sourceToken),
                        adaptsToNull(lookupToken)
                ))
        ));
    }

    @Test
    void findAdaptations_fromParameterized_toConcrete_adaptsFromMatchingParameters() {
        final TypeToken<TestGeneric<Set<String>>> sourceToken = new TypeReference<>() {};
        underTest.registerAdaptation(sourceToken, String.class, g ->
                String.join(",", g.value()));
        final TestGeneric<Set<String>> source = new TestGeneric<>(sourceToken, underTest,
                IntStream.rangeClosed(1, 3).mapToObj(i -> "" + i).collect(Collectors.toSet()));

        assertThat(source, adaptsTo(String.class, is("1,2,3")));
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

        assertThat(root, adaptsToNull(new TypeReference<List<String>>() {}));
    }

    @Test
    void adaptTo_fromRegistry_toLists_returnsLists() {

        assertThat(underTest, hasListing(allOf(
                listsSources(ListsAdapterRegistry.class, hasItem(underTest.getClass())),
                listsTargets(TestRoot.class, hasSize(3))
        )));
    }
}
