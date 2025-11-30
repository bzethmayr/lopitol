package net.bzethmayr.lopitol.capabilities.adaptability.registry;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.TestsAdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.TestsWithAdaptables;
import net.bzethmayr.lopitol.capabilities.adaptability.TestsWithAdaptables.DynamicTestRoot;
import net.bzethmayr.lopitol.capabilities.adaptability.TestsWithAdaptables.DynamicTestTrunk;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterizedDynamicallyRegisteringAdaptable;
import net.bzethmayr.lopitol.types.meta.TypeToken;
import net.bzethmayr.lopitol.types.meta.TypeToken.TypeReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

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
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(TestsWithAdaptables.class)
class ConcurrentAdapterRegistryTest implements TestsAdapterRegistry {

    ConcurrentAdapterRegistry underTest;
    DynamicTestRoot root;

    @BeforeEach
    void setUpUnderTest(final TestsWithAdaptables adaptables) {
        underTest = new ConcurrentAdapterRegistry();
        adaptables.setAdapterRegistry(underTest);
        final Map<String, DynamicTestTrunk> enclosedTrunks = new HashMap<>();
        underTest.registerAdaptation(DynamicTestRoot.class, DynamicTestTrunk.class, hasArgs(
                (s, a) ->
                        enclosedTrunks.computeIfAbsent((String) a[0], adaptables::dynamicTrunk),
                String.class
        ));
        root = adaptables.dynamicRoot();
        underTest.registerAdaptation(DynamicTestTrunk.class, DynamicTestRoot.class, x -> root);
        underTest.registerAdaptation(DynamicTestRoot.class, String.class, x -> "/");
        underTest.registerAdaptation(DynamicTestTrunk.class, String.class, t -> root.adaptTo(String.class) + t.getName());
        underTest.registerAdaptation(DynamicTestRoot.class, new TypeReference<Map<String, String>>() {
                }, x -> enclosedTrunks.entrySet().stream()
                .collect(Collectors.toMap(Entry::getKey, e -> e.getValue().adaptTo(String.class)))
        );
    }

    @Test
    void findAdaptation_givenTokens_onlyFindsByTokens() {
        final TypeToken<Map<String, String>> lookupToken = new TypeReference<>() {
        };
        final Class<?> lookupRaw = Map.class;

        assertThat(underTest, hasAdaptation(DynamicTestRoot.class, lookupToken));
        assertThat(underTest, hasNoAdaptation(DynamicTestRoot.class, lookupRaw));
        assertThat(underTest, hasNoAdaptation(DynamicTestRoot.class, HashMap.class));
    }

    @Test
    void findAdaptation_givenClasses_findsByClassesOrClassTokens() {
        final TypeToken<String> lookupToken = new TypeReference<>() {};
        final TypeToken<CharSequence> superToken = new TypeReference<>() {};
        final Class<String> lookupClass = String.class;
        final Class<?> lookupRaw = "".getClass();

        assertThat(underTest, hasAdaptation(DynamicTestRoot.class, lookupClass));
        assertThat(underTest, hasAdaptation(DynamicTestRoot.class, lookupToken));
        assertThat(underTest, hasNoAdaptation(DynamicTestRoot.class, superToken));
        assertThat(underTest, hasAdaptation(DynamicTestRoot.class, lookupRaw));
    }

    private record TestGeneric<T>(
            TypeToken<TestGeneric<T>> getTypeToken,
            AdapterRegistry<?> getAdapterRegistry,
            T value) implements ParameterizedDynamicallyRegisteringAdaptable<T, TestGeneric<T>> {
    }

    @Test
    void findAdaptation_givenSourceTokens_onlyFindsByTokens() {
        underTest.registerAdaptation(new TypeReference<TestGeneric<Set<String>>>() {}, new TypeReference<Map<String, DynamicTestTrunk>>() {}, Adaptable.noArgs(
                g -> g.value().stream().collect(Collectors.toMap(s -> s, s -> new DynamicTestTrunk(underTest, s)))));
        final TestGeneric<Set<String>> sourceInstance = new TestGeneric<>(
                new TypeReference<>() {}, underTest, Set.of("first", "second", "third")
        );
        final TypeToken<Map<String, DynamicTestTrunk>> lookupToken = new TypeReference<>() {};

        assertThat(underTest, hasAdaptation(new TypeReference<TestGeneric<Set<String>>>() {}, lookupToken));
        assertThat(underTest, hasNoAdaptation(TestGeneric.class, Map.class));
        assertThat(underTest, hasNoAdaptation(TestGeneric.class, lookupToken));
        assertThat(underTest, hasNoAdaptation(new TypeReference<TestGeneric<Set<String>>>() {}, Map.class));
        assertThat(sourceInstance, allOf(
                adaptsTo(lookupToken, allOf(
                        aMapWithSize(3),
                        has((Map<String, DynamicTestTrunk> m) -> m.get("first"), allOf(
                                has(DynamicTestTrunk::getName, "first"),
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

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> root.adaptTo(DynamicTestTrunk.class));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenObject_whenUnchecked_throwsCce() {

        assertThrows(ClassCastException.class, () -> root.adaptTo(DynamicTestTrunk.class, NOT_EVEN_WRONG));
    }

    @Test
    void adaptTo_fromRoot_toStringList_returnsNull() {

        assertThat(root, adaptsToNull(new TypeReference<List<String>>() {}));
    }

    @Test
    void adaptTo_fromRegistry_toLists_returnsLists() {

        assertThat(underTest, hasListing(allOf(
                listsSources(ListsAdapterRegistry.class, hasItem(underTest.getClass())),
                listsTargets(DynamicTestRoot.class, hasSize(3))
        )));
    }
}
