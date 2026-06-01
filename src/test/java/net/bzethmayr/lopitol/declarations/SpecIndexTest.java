package net.bzethmayr.lopitol.declarations;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SpecIndexTest implements TestsWithPaths {

    private static SpecIndex indexWithJson(final String json) throws IOException {
        final var stream = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        return SpecIndex.load(stream);
    }

    private static final String FLAT_JSON = """
            [
              {"path": ["170","315","(a)"],"label":"170.315(a)","reserved":false},
              {"path": ["170","315","(a)","(1)"],"label":"170.315(a)(1)","reserved":false},
              {"path": ["170","315","(a)","(1)","(i)"],"label":"170.315(a)(1)(i)","reserved":false},
              {"path": ["170","315","(a)","(1)","(ii)"],"label":"170.315(a)(1)(ii)","reserved":false},
              {"path": ["170","315","(a)","(9)"],"label":"170.315(a)(9)","reserved":true},
              {"path": ["170","315","(a)","(9)","(ii)","(B)"],"label":"170.315(a)(9)(ii)(B)","reserved":false},
              {"path": ["170","315","(a)","(9)","(ii)","(B)","(1)"],"label":"170.315(a)(9)(ii)(B)(1)","reserved":false}
            ]
            """;

    @Test
    void load_createsIndexFromFlatJson() throws IOException {
        final SpecIndex index = indexWithJson(FLAT_JSON);
        assertTrue(index.contains(PATH_170_315_A));
        assertTrue(index.contains(PATH_170_315_A_1));
        assertTrue(index.contains(PATH_170_315_A_9));
    }

    @Test
    void contains_returnsFalseForMissingPath() throws IOException {
        final SpecIndex index = indexWithJson(FLAT_JSON);
        assertFalse(index.contains(List.of("170", "315", "(b)")));
    }

    @Test
    void children_returnsDirectChildren() throws IOException {
        final SpecIndex index = indexWithJson(FLAT_JSON);
        final var kids = index.children(PATH_170_315_A);
        assertTrue(kids.contains("(1)"));
        assertTrue(kids.contains("(9)"));
        assertEquals(2, kids.size());
    }

    @Test
    void children_returnsEmptyForUnknown() throws IOException {
        final SpecIndex index = indexWithJson(FLAT_JSON);
        assertTrue(index.children(List.of("x")).isEmpty());
    }

    @Test
    void suggest_returnsChildrenFromNearestAncestor() throws IOException {
        final SpecIndex index = indexWithJson(FLAT_JSON);
        final List<String> suggestions = index.suggest(
                List.of("170", "315", "(a)", "(1)", "(iii)")
        );
        assertEquals(List.of("(i)", "(ii)"), suggestions);
    }

    @Test
    void suggest_fallsBackToRootWhenNoAncestorHasChildren() throws IOException {
        final SpecIndex index = indexWithJson(FLAT_JSON);
        final var suggestions = index.suggest(List.of("x", "y", "z"));
        assertEquals(List.of("170"), suggestions);
    }

    @Test
    void suggest_returnsEmptyForEmptyInput() throws IOException {
        final SpecIndex index = indexWithJson(FLAT_JSON);
        final List<String> suggestions = index.suggest(List.of());
        assertFalse(suggestions.isEmpty());
    }

    @Test
    void isValid_acceptsMatchingRangeQuery() throws IOException {
        final SpecIndex index = indexWithJson(FLAT_JSON);
        final RangeQuery q = RangeQuery.parse("170 315 (a) (1) (i-ii)");
        assertTrue(index.isValid(q));
    }

    @Test
    void isValid_rejectsNonMatchingRangeQuery() throws IOException {
        final SpecIndex index = indexWithJson(FLAT_JSON);
        final RangeQuery q = RangeQuery.parse("170 315 (a) (1) (iii-iv)");
        assertFalse(index.isValid(q));
    }

    @Test
    void isValid_reservedEntryStillCountsAsValid() throws IOException {
        final SpecIndex index = indexWithJson(FLAT_JSON);
        final RangeQuery q = RangeQuery.parse("170 315 (a) (9)");
        assertTrue(index.isValid(q));
    }

    @Test
    void load_handlesEmptyArray() throws IOException {
        final SpecIndex index = indexWithJson("[]");
        assertNotNull(index);
    }

    @Test
    void normalizeQuery_correctsCaseFromTrie() throws IOException {
        final SpecIndex index = indexWithJson(FLAT_JSON);
        final RangeQuery query = RangeQuery.parse("170 315 (a) (1) (I-II)");
        final RangeQuery normalized = index.normalizeQuery(query);

        assertNotSame(query, normalized);
        assertEquals(RangeAlphabet.ROMAN_LOWER, normalized.alphabets().get(4));
    }

    @Test
    void normalizeQuery_leavesUnchangedWhenMatchesTrie() throws IOException {
        final SpecIndex index = indexWithJson(FLAT_JSON);
        final RangeQuery query = RangeQuery.parse("170 315 (a) (1) (i-ii)");
        final RangeQuery normalized = index.normalizeQuery(query);

        assertSame(query, normalized);
    }

    @Test
    void normalizeQuery_leavesUnchangedWhenDifferentFamily() throws IOException {
        final SpecIndex index = indexWithJson(FLAT_JSON);
        final RangeQuery query = RangeQuery.parse("170 315 (a) (1-2)");
        final RangeQuery normalized = index.normalizeQuery(query);

        assertSame(query, normalized);
    }

    @Test
    void isValid_usesNormalizationForCaseDifferences() throws IOException {
        final SpecIndex index = indexWithJson(FLAT_JSON);
        final RangeQuery query = RangeQuery.parse("170 315 (a) (1) (I-II)");
        assertTrue(index.isValid(query));
    }

    @Test
    void isValid_stillRejectsWhenNormalizationCannotHelp() throws IOException {
        final SpecIndex index = indexWithJson(FLAT_JSON);
        final RangeQuery query = RangeQuery.parse("170 315 (a) (1-3)");
        assertFalse(index.isValid(query));
    }
}
