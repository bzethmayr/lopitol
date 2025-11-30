package net.bzethmayr.lopitol.capabilities.adaptability.registry;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.Adaptation;
import net.bzethmayr.lopitol.capabilities.adaptability.TestParameterizedDynamic;
import net.bzethmayr.lopitol.capabilities.adaptability.TestsAdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.TestsWithAdaptables;
import net.bzethmayr.lopitol.capabilities.adaptability.TestsWithAdaptables.RegisteringTestRoot;
import net.bzethmayr.lopitol.capabilities.adaptability.TestsWithAdaptables.RegisteringTestTrunk;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterRebinder;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.SelfRegisteringAdaptable;
import net.bzethmayr.lopitol.types.meta.TypeToken;
import net.bzethmayr.lopitol.types.meta.TypeToken.TypeReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import static net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.hasArgs;
import static net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.noArgs;
import static net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterRebinder.*;
import static net.zethmayr.fungu.CoalescenceHelper.coalesced;
import static net.zethmayr.fungu.UponHelper.with;
import static net.zethmayr.fungu.test.MatcherFactory.has;
import static net.zethmayr.fungu.test.TestConstants.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(TestsWithAdaptables.class)
class RebindingAdapterRegistryTest implements TestsAdapterRegistry {

    AdapterRegistry<?> underTest;
    ClassContext contextValues;
    RegisteringTestRoot root;

    @AfterEach
    void resetSynonyms() {
        TestSynonym.resetSynonymsForNextTest();
    }

    private record TestSynonym(AdapterRegistry<?> getAdapterRegistry, String term, String synonym)
            implements SelfRegisteringAdaptable<TestSynonym> {
        private static final Map<String, TestSynonym> TERMS = new HashMap<>();

        private static void resetSynonymsForNextTest() {
            TERMS.clear();
        }

        @Override
        public void registerAdaptations() {
            getAdapterRegistry().registerAdaptation(RegisteringTestRoot.class, TestSynonym.class, hasArgs((s, a) -> {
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
    void setUpUnderTest(final TestsWithAdaptables adaptables) {
        contextValues = simpleContext(ConcurrentHashMap::new);
        underTest = new RebindingAdapterRegistry(
                new ConcurrentAdapterRegistry(),
                rejectExcessArguments(),
                bindFromContextClasses(contextValues),
                nullFillMissingArguments(),
                loudlyCheckTypes()
        );
        rebindTestClasses(adaptables);
    }

    void rebindTestClasses(final TestsWithAdaptables adaptables) {
        contextValues.setIntoContext(AdapterRegistry.class, underTest);
        adaptables.setAdapterRegistry(underTest);
        root = adaptables.registeringRoot();
        contextValues.setIntoContext(RegisteringTestRoot.class, root);
        root.registerAdaptations();
        final RegisteringTestTrunk registeringTrunk = adaptables.registeringTrunk(UNEXPECTED);
        registeringTrunk.registerAdaptations();
        final TestSynonym registeringSynonym = new TestSynonym(underTest, null, null);
        registeringSynonym.registerAdaptations();
    }

    @Test
    void adaptTo_fromRegistry_toLists_returnsLists() {

        assertThat(underTest, hasListing(listsTargets(RegisteringTestRoot.class, hasSize(4))));
    }

    @Test
    void adaptTo_fromRoot_toString_givenNothing_returnsExpected() {

        assertThat(root, adaptsToRootSymbol());
    }

    @Test
    void adaptTo_fromRoot_toSetString_whenNone_returnsEmpty() {

        assertThat(root, adaptsTo(new TypeReference<Set<String>>() {}, emptyCollectionOf(String.class)));
    }

    @Test
    void adaptTo_fromRoot_toSetString_whenSome_returnsNames() {
        final List<RegisteringTestTrunk> trunks = Stream.of("first", "second", "third")
                .map(n -> root.adaptTo(RegisteringTestTrunk.class, n))
                .toList();
        final String[] expectedNames = trunks.stream().map(RegisteringTestTrunk::getName).toArray(String[]::new);

        assertThat(root, adaptsTo(new TypeReference<Set<String>>() {}, containsInAnyOrder(expectedNames)));
    }

    @Test
    void adaptTo_fromTrunk_toRoot_givenNothing_returnsRoot(final TestsWithAdaptables adaptables) {
        final RegisteringTestTrunk underTest = adaptables.registeringTrunk(EXPECTED);

        assertThat(underTest, adaptsTo(RegisteringTestRoot.class, sameInstance(root)));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenString_returnsTrunk() {

        assertThat(root.adaptTo(RegisteringTestTrunk.class, EXPECTED), allOf(
                has(RegisteringTestTrunk::getName, EXPECTED),
                adaptsTo(String.class, is(ROOT_SYMBOL + EXPECTED))
        ));
    }

    /**
     * It is probably not a good idea to allow both nulls and rebinding at the same time.
     */
    @Test
    void adaptTo_fromRoot_toTrunk_givenObject_rebindsToAllowedNull_returnsNullTrunk() {

        assertThat(root.adaptTo(RegisteringTestTrunk.class, NOT_EVEN_WRONG), allOf(
                has(RegisteringTestTrunk::getName, is(NULL_STRING)),
                adaptsTo(String.class, is(ROOT_SYMBOL + NULL_STRING))
        ));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenAllowedNullString_returnsNullTrunk() {

        assertThat(root.adaptTo(RegisteringTestTrunk.class, NULL_STRING), allOf(
                has(RegisteringTestTrunk::getName, is(NULL_STRING)),
                adaptsTo(String.class, is(ROOT_SYMBOL + NULL_STRING))
        ));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenDefaultedMissingString_returnsNullTrunk() {

        assertThat(root, adaptsTo(RegisteringTestTrunk.class, allOf(
                has(RegisteringTestTrunk::getName, NULL_STRING),
                adaptsTo(String.class, is(ROOT_SYMBOL + NULL_STRING))
        )));
    }

    void setUpUnderTestDifferently(final TestsWithAdaptables adaptables) {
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
        adaptables.setAdapterRegistry(underTest);
        rebindTestClasses(adaptables);
    }

    @Test
    void adaptTo_fromRoot_toString_givenExcessArguments_throws() {

        assertThrows(IllegalArgumentException.class, () ->
                root.adaptTo(String.class, UNEXPECTED));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenRejectedNullString_throws(final TestsWithAdaptables adaptables) {
        setUpUnderTestDifferently(adaptables);

        assertThrows(IllegalArgumentException.class, () ->
                root.adaptTo(RegisteringTestTrunk.class, NULL_STRING));
    }

    @Test
    void adaptTo_fromRoot_toTrunk_givenObject_rebindsToRejectedNull_throws(final TestsWithAdaptables adaptables) {
        setUpUnderTestDifferently(adaptables);

        assertThrows(IllegalArgumentException.class, () ->
                root.adaptTo(RegisteringTestTrunk.class, NOT_EVEN_WRONG));
    }

    @Test
    void adaptTo_fromParameterized_toParameterized_givenTokens_returnsOnlyForRegistered() {
        final TypeToken<TestParameterizedDynamic<String>> sourceToken = new TypeReference<>() {};
        final TypeToken<TestParameterizedDynamic<RegisteringTestTrunk>> lookupToken = new TypeReference<>() {};
        final TestParameterizedDynamic<String> source = new TestParameterizedDynamic<>(sourceToken, underTest, SHIBBOLETH);
        source.registerSelfAdaptation(lookupToken, g -> new TestParameterizedDynamic<>(
                lookupToken,
                underTest,
                root.adaptTo(RegisteringTestTrunk.class, g.getValue())
        ));

        assertThat(source, allOf(
                adaptsToNull(sourceToken),
                adaptsTo(lookupToken, allOf(
                        has(TestParameterizedDynamic::getValue, has(RegisteringTestTrunk::getName, SHIBBOLETH)),
                        adaptsToNull(sourceToken),
                        adaptsToNull(lookupToken)
                ))
        ));
    }

    @Test
    void adaptTo_fromRoot_toSynonymPair_givenTwoStrings_returnsPair() {

        assertThat(root.adaptTo(TestSynonym.class, "orange", "banana"), allOf(
                has(TestSynonym::term, "orange"),
                has(TestSynonym::synonym, "banana")
        ));
    }

    private void setUpUnderTestAlaCarte(final TestsWithAdaptables adaptables) {
        underTest = new LocalAdapterRegistry();
        adaptables.setAdapterRegistry(underTest);
        final ParameterRebinder noExtras = rejectExcessArguments();
        underTest.registerAdaptation(RegisteringTestRoot.class, String.class, rebinds(noArgs((RegisteringTestRoot x) -> ROOT_SYMBOL), noExtras));
        final ClassContext context = simpleContext(HashMap::new);
        context.setIntoContext(AdapterRegistry.class, underTest);
        final ParameterRebinder contextBinder = bindFromContextClasses(context);
        final Map<String, RegisteringTestTrunk> enclosedTrunks = new HashMap<>();
        final ParameterRebinder noNulls = rejectNullArguments();
        underTest.registerAdaptation(RegisteringTestRoot.class, RegisteringTestTrunk.class, rebinds(hasArgs((RegisteringTestRoot s, Object[] a) ->
                        enclosedTrunks.computeIfAbsent((String) a[1], k ->
                                adaptables.registeringTrunk((AdapterRegistry<?>) a[0], k)), AdapterRegistry.class, String.class),
                contextBinder, noNulls));
        underTest.registerAdaptation(RegisteringTestRoot.class, new TypeReference<Set<String>>() {}, rebinds(noArgs((RegisteringTestRoot s) ->
                enclosedTrunks.keySet()), noExtras));
        underTest.registerAdaptation(RegisteringTestTrunk.class, RegisteringTestRoot.class, rebinds(hasArgs(((RegisteringTestTrunk x, Object[] a) ->
                (RegisteringTestRoot) a[0]), RegisteringTestRoot.class), contextBinder));
        root = new RegisteringTestRoot(underTest);
        context.setIntoContext(RegisteringTestRoot.class, root);
        underTest.registerAdaptation(RegisteringTestTrunk.class, String.class, rebinds(hasArgs(((RegisteringTestTrunk s, Object[] a) ->
                ((RegisteringTestRoot) a[0]).adaptTo(String.class) + s.getName()), RegisteringTestRoot.class), contextBinder));
    }

    @Test
    void adaptTo_fromRoot_toString_whenAlaCarte_returnsString(final TestsWithAdaptables adaptables) {
        setUpUnderTestAlaCarte(adaptables);

        assertThat(root, adaptsToRootSymbol());
    }

    @Test
    void adaptTo_fromTrunk_toRoot_whenAlaCarte_returnsRoot(final TestsWithAdaptables adaptables) {
        setUpUnderTestAlaCarte(adaptables);
        final RegisteringTestTrunk trunk = root.adaptTo(RegisteringTestTrunk.class, EXPECTED);

        assertThat(trunk, adaptsTo(RegisteringTestRoot.class, sameInstance(root)));
    }

    @Test
    void rebinds_whenNoBase_returnsEmpty() {
        final Adaptation<RegisteringTestRoot, String> underTest = rebinds(null);

        assertNull(underTest.apply(null, null));
    }
}
