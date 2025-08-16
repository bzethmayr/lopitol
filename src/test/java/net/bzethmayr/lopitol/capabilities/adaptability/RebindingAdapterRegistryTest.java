package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.Adaptation;
import net.bzethmayr.lopitol.capabilities.adaptability.ParameterRebinder.ClassContext;
import net.bzethmayr.lopitol.types.meta.TypeToken;
import net.bzethmayr.lopitol.types.meta.TypeToken.TypeReference;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import static net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.hasArgs;
import static net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.noArgs;
import static net.bzethmayr.lopitol.capabilities.adaptability.ParameterRebinder.*;
import static net.zethmayr.fungu.CoalescenceHelper.coalesced;
import static net.zethmayr.fungu.UponHelper.with;
import static net.zethmayr.fungu.test.MatcherFactory.has;
import static net.zethmayr.fungu.test.TestConstants.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RebindingAdapterRegistryTest {

    AdapterRegistry<?> underTest;
    ClassContext contextValues;
    TestRoot root;

    private record TestRoot(AdapterRegistry<?> getAdapterRegistry) implements SelfRegisteringAdaptable<TestRoot> {

        @Override
        public void registerAdaptations() {
            getAdapterRegistry().registerAdaptation(TestRoot.class, String.class, Adaptable.noArgs(x -> "/"));
        }
    }

    private record TestTrunk(AdapterRegistry<?> getAdapterRegistry, String name)
            implements SelfRegisteringAdaptable<TestTrunk> {
        private static final Map<String, TestTrunk> NAMED_TRUNKS = new HashMap<>();
        private static void resetTrunksForNextTest() {
            NAMED_TRUNKS.clear();
        }

        @Override
        public void registerAdaptations() {
            getAdapterRegistry().registerAdaptation(TestRoot.class, TestTrunk.class, hasArgs((s, a) ->
                            NAMED_TRUNKS.computeIfAbsent((String) a[1], k -> new TestTrunk((AdapterRegistry<?>) a[0], k)),
                    AdapterRegistry.class, String.class)); // assumes registry injection and string provision
            getAdapterRegistry().registerAdaptation(TestRoot.class, new TypeReference<Set<String>>() {}, s -> NAMED_TRUNKS.keySet());
            getAdapterRegistry().registerAdaptation(TestTrunk.class, TestRoot.class, hasArgs((x, a) ->
                        (TestRoot) a[0],
                    TestRoot.class)); // assumes injection from context
            getAdapterRegistry().registerAdaptation(TestTrunk.class, String.class, hasArgs(
                    (s, a) ->
                            ((TestRoot) a[0]).adaptTo(String.class) + s.name(),
                    TestRoot.class // assumes injection from context
            ));
        }
    }

    private record TestSynonym(AdapterRegistry<?> getAdapterRegistry, String term, String synonym)
            implements SelfRegisteringAdaptable<TestSynonym> {
        private static final Map<String, TestSynonym> TERMS = new HashMap<>();

        private static void resetSynonymsForNextTest() {
            TERMS.clear();
        }

        @Override
        public void registerAdaptations() {
            getAdapterRegistry().registerAdaptation(TestRoot.class, TestSynonym.class, hasArgs((s, a) -> {
                final String term = (String)a[1];
                final String synonym = (String)a[2];
                return coalesced(
                        () -> Optional.ofNullable(TERMS.get(term))
                                .map(with(t -> TERMS.putIfAbsent(synonym, t)))
                                .orElse(null),
                        () -> Optional.ofNullable(TERMS.get(synonym))
                                .map(with(t -> TERMS.putIfAbsent(term, t)))
                                .orElse(null),
                        () -> {
                            final TestSynonym created = new TestSynonym((AdapterRegistry<?>)a[0], term, synonym);
                            TERMS.putIfAbsent(term, created);
                            TERMS.putIfAbsent(synonym, created);
                            return created;
                        }
                );
            }, AdapterRegistry.class, String.class, String.class));
        }
    }

    @BeforeEach
    void setUpUnderTest() {
        contextValues = simpleContext(ConcurrentHashMap::new);
        underTest = new RebindingAdapterRegistry(
                new ConcurrentAdapterRegistry(),
                rejectExcessArguments(),
                bindFromContextClasses(contextValues),
                nullFillMissingArguments(),
                loudlyCheckTypes()
        );
        rebindTestClasses();
    }

    void rebindTestClasses() {
        contextValues.setIntoContext(AdapterRegistry.class, underTest);
        root = new TestRoot(underTest);
        contextValues.setIntoContext(TestRoot.class, root);
        root.registerAdaptations();
        TestTrunk.resetTrunksForNextTest();
        final TestTrunk registeringTrunk = new TestTrunk(underTest, UNEXPECTED);
        registeringTrunk.registerAdaptations();
        final TestSynonym registeringSynonym = new TestSynonym(underTest, null, null);
        registeringSynonym.registerAdaptations();
    }

    @Test
    void adaptTo_fromRegistry_toLists_returnsLists() {

        final ListsAdapterRegistry lists = underTest.adaptTo(ListsAdapterRegistry.class);

        assertThat(lists.getTargetsFrom(TestRoot.class), hasSize(4));
    }

    @Test
    void adaptTo_fromRoot_toString_givenNothing_returnsExpected() {

        final String result = root.adaptTo(String.class);

        assertThat(result, is("/"));
    }

    @Test
    void adaptTo_fromRoot_toSetString_whenNone_returnsEmpty() {

        assertThat(root.adaptTo(new TypeReference<Set<String>>() {}), emptyCollectionOf(String.class));
    }

    @Test
    void adaptTo_fromRoot_toSetString_whenSome_returnsNames() {
        final List<TestTrunk> trunks = Stream.of("first", "second", "third")
                .map(n -> root.adaptTo(TestTrunk.class, n))
                .toList();
        final String[] expectedNames = trunks.stream().map(TestTrunk::name).toArray(String[]::new);

        final Set<String> result = root.adaptTo(new TypeReference<>() {});

        assertThat(result, Matchers.containsInAnyOrder(expectedNames));
    }

    @Test
    void adaptTo_fromTrunk_toRoot_givenNothing_returnsRoot() {
        final TestTrunk underTest = new TestTrunk(this.underTest, EXPECTED);

        final TestRoot result = underTest.adaptTo(TestRoot.class);

        assertThat(result, sameInstance(root));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenString_returnsTrunk() {

        final TestTrunk result = root.adaptTo(TestTrunk.class, EXPECTED);

        assertThat(result.name(), is(EXPECTED));
        assertThat(result.adaptTo(String.class), is("/" + EXPECTED));
    }

    /**
     * It is probably not a good idea to allow both nulls and rebinding at the same time.
     */
    @Test
    void adaptTo_fromRoot_toTrunk_givenObject_rebindsToAllowedNull_returnsNullTrunk() {

        final TestTrunk result = root.adaptTo(TestTrunk.class, NOT_EVEN_WRONG);

        assertThat(result.name(), is(NULL_STRING));
        assertThat(result.adaptTo(String.class), is("/" + NULL_STRING));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenAllowedNullString_returnsNullTrunk() {

        final TestTrunk result = root.adaptTo(TestTrunk.class, NULL_STRING);

        assertThat(result.name(), is(NULL_STRING));
        assertThat(result.adaptTo(String.class), is("/" + NULL_STRING));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenDefaultedMissingString_returnsNullTrunk() {

        final TestTrunk result = root.adaptTo(TestTrunk.class);

        assertThat(result.name(), is(NULL_STRING));
        assertThat(result.adaptTo(String.class), is("/" + NULL_STRING));
    }

    void setUpUnderTestDifferently() {
        /*
         * Whether or not this choice is safe depends strongly on application structure,
         * particularly threading.
         */
        contextValues = simpleContext(HashMap::new);
        /*
         * This is not a realistic way to initialize a registry for an application.
         * In particular, since it is happening after binding,
         * null-filling the arguments is not actually useful here.
         */
        underTest = new RebindingAdapterRegistry(new LocalAdapterRegistry(),
                rejectExcessArguments(),
                nullFillMissingArguments(), // for demonstration / coverage
                bindFromContextClasses(contextValues),
                rejectNullArguments(),
                loudlyCheckTypes());
        rebindTestClasses();
    }

    @Test
    void adaptTo_fromRoot_toString_givenExcessArguments_throws() {

        assertThrows(IllegalArgumentException.class, () ->
                root.adaptTo(String.class, UNEXPECTED));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenRejectedNullString_throws() {
        setUpUnderTestDifferently();

        assertThrows(IllegalArgumentException.class, () ->
                root.adaptTo(TestTrunk.class, NULL_STRING));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenObject_rebindsToRejectedNull_throws() {
        setUpUnderTestDifferently();

        assertThrows(IllegalArgumentException.class, () ->
                root.adaptTo(TestTrunk.class, NOT_EVEN_WRONG));
    }

    @Test
    void adaptTo_fromParameterized_toParameterized_givenTokens_returnsOnlyForRegistered() {
        final TypeToken<TestParameterizedDynamic<String>> sourceToken = new TypeReference<>() {};
        final TypeToken<TestParameterizedDynamic<TestTrunk>> lookupToken = new TypeReference<>() {};
        final TestParameterizedDynamic<String> source = new TestParameterizedDynamic<>(sourceToken, underTest, SHIBBOLETH);
        source.registerSelfAdaptation(lookupToken, noArgs(g -> new TestParameterizedDynamic<>(
                lookupToken,
                underTest,
                root.adaptTo(TestTrunk.class, g.getValue())
        )));

        assertNull(source.adaptTo(sourceToken));
        final TestParameterizedDynamic<TestTrunk> result = source.adaptTo(lookupToken);

        assertThat(result.getValue(), has(TestTrunk::name, SHIBBOLETH));
        assertNull(result.adaptTo(sourceToken));
        assertNull(result.adaptTo(lookupToken));
    }

    @Test
    void adaptTo_fromRoot_toSynonymPair_givenTwoStrings_returnsPair() {

        final TestSynonym result = root.adaptTo(TestSynonym.class, "orange", "banana");

        assertThat(result, allOf(
                has(TestSynonym::term, "orange"),
                has(TestSynonym::synonym, "banana")
        ));
    }

    private void setUpUnderTestAlaCarte() {
        underTest = new LocalAdapterRegistry();
        final ParameterRebinder noExtras = rejectExcessArguments();
        underTest.registerAdaptation(TestRoot.class, String.class, rebinds(Adaptable.noArgs((TestRoot x) -> "/"), noExtras));
        final ClassContext context = simpleContext(HashMap::new);
        context.setIntoContext(AdapterRegistry.class, underTest);
        final ParameterRebinder contextBinder = bindFromContextClasses(context);
        final Map<String, TestTrunk> enclosedTrunks = new HashMap<>();
        final ParameterRebinder noNulls = rejectNullArguments();
        underTest.registerAdaptation(TestRoot.class, TestTrunk.class, rebinds(hasArgs((TestRoot s, Object[] a) ->
                        enclosedTrunks.computeIfAbsent((String) a[1], k ->
                                new TestTrunk((AdapterRegistry<?>) a[0], k)), AdapterRegistry.class, String.class),
                contextBinder, noNulls));
        underTest.registerAdaptation(TestRoot.class, new TypeReference<Set<String>>() {}, rebinds(Adaptable.noArgs((TestRoot s) ->
                enclosedTrunks.keySet()), noExtras));
        underTest.registerAdaptation(TestTrunk.class, TestRoot.class, rebinds(hasArgs(((TestTrunk x, Object[] a) ->
                (TestRoot) a[0]), TestRoot.class), contextBinder));
        root = new TestRoot(underTest);
        contextValues.setIntoContext(TestRoot.class, root);
        underTest.registerAdaptation(TestTrunk.class, String.class, rebinds(hasArgs(((TestTrunk s, Object[] a) ->
                ((TestRoot) a[0]).adaptTo(String.class) + s.name()), TestRoot.class), contextBinder));
    }

    @Test
    void adaptTo_fromRoot_toString_whenAlaCarte_returnsString() {
        setUpUnderTestAlaCarte();

        assertThat(root.adaptTo(String.class), is("/"));
    }

    @Test
    void adaptTo_fromTrunk_toRoot_whenAlaCarte_returnsRoot() {
        final TestTrunk trunk = root.adaptTo(TestTrunk.class, EXPECTED);

        assertThat(trunk.adaptTo(TestRoot.class), sameInstance(root));
    }

    @Test
    void rebinds_whenNoBase_returnsEmpty() {
        final Adaptation<TestRoot, String> underTest = rebinds(null);

        assertNull(underTest.apply(null, null));
    }
}
