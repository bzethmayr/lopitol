package net.bzethmayr.lopitol.declarations;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RangeQueryTest implements TestsRangeAlphabet, TestsWithPaths {

    @Test
    void parse_concreteSegmentsOnly() {
        final RangeQuery q = RangeQuery.parse("170 315");
        assertEquals(List.of("170", "315"), q.segments());
        assertNull(q.alphabets().get(0));
        assertNull(q.alphabets().get(1));
    }

    @Test
    void parse_digitSegments() {
        final RangeQuery q = RangeQuery.parse("170 315");
        assertEquals(List.of("170", "315"), q.segments());
    }

    @Test
    void parse_strips45CFRPrefix() {
        final RangeQuery q = RangeQuery.parse("45 CFR 170(a-c)");
        assertEquals(List.of("170", "(a-c)"), q.segments());
        assertEquals(List.of(RangeAlphabet.ALPHA_LOWER), q.alphabets().subList(1, 2));
    }

    @Test
    void parse_stripsPPrefix() {
        final RangeQuery q = RangeQuery.parse("p-170(a-c)");
        assertEquals(List.of("170", "(a-c)"), q.segments());
    }

    @Test
    void parse_stripsPPrefixCaseInsensitive() {
        final RangeQuery q = RangeQuery.parse("P-170(a-c)");
        assertEquals(List.of("170", "(a-c)"), q.segments());
    }

    @Test
    void parse_stripsEmTags() {
        final RangeQuery q = RangeQuery.parse("<em>170</em>(a-c)");
        assertEquals(List.of("170", "(a-c)"), q.segments());
    }

    @Test
    void parse_alphaLowerRange() {
        final RangeQuery q = RangeQuery.parse("(a-c)");
        assertEquals(List.of("(a-c)"), q.segments());
        assertEquals(List.of(RangeAlphabet.ALPHA_LOWER), q.alphabets());
    }

    @Test
    void parse_alphaUpperRange() {
        final RangeQuery q = RangeQuery.parse("(A-C)");
        assertEquals(List.of("(A-C)"), q.segments());
        assertEquals(List.of(RangeAlphabet.ALPHA_UPPER), q.alphabets());
    }

    @Test
    void parse_numericRange() {
        final RangeQuery q = RangeQuery.parse("(1-3)");
        assertEquals(List.of("(1-3)"), q.segments());
        assertEquals(List.of(RangeAlphabet.NUMERIC), q.alphabets());
    }

    @Test
    void parse_romanLowerRange() {
        final RangeQuery q = RangeQuery.parse("(i-iii)");
        assertEquals(List.of("(i-iii)"), q.segments());
        assertEquals(List.of(RangeAlphabet.ROMAN_LOWER), q.alphabets());
    }

    @Test
    void parse_romanUpperRange() {
        final RangeQuery q = RangeQuery.parse("(I-III)");
        assertEquals(List.of("(I-III)"), q.segments());
        assertEquals(List.of(RangeAlphabet.ROMAN_UPPER), q.alphabets());
    }

    @Test
    void expand_allConcrete() {
        final RangeQuery q = RangeQuery.parse("170 315");
        final var paths = q.expand().toList();
        assertEquals(1, paths.size());
        assertEquals(List.of("170", "315"), paths.get(0));
    }

    @Test
    void expand_alphaLowerRange() {
        final RangeQuery q = RangeQuery.parse("(a-c)");
        final var paths = q.expand().toList();
        assertEquals(3, paths.size());
        assertTrue(paths.containsAll(ALPHA_LOWER_A_TO_C.stream().map(List::of).toList()));
    }

    @Test
    void expand_alphaUpperRange() {
        final RangeQuery q = RangeQuery.parse("(A-C)");
        final var paths = q.expand().toList();
        assertEquals(ALPHA_UPPER_A_TO_C, paths.stream().map(p -> p.get(0)).toList());
    }

    @Test
    void expand_numericRange() {
        final RangeQuery q = RangeQuery.parse("(1-3)");
        final var paths = q.expand().toList();
        assertEquals(NUMERIC_1_TO_3, paths.stream().map(p -> p.get(0)).toList());
    }

    @Test
    void expand_romanLowerRange() {
        final RangeQuery q = RangeQuery.parse("(i-iii)");
        final var paths = q.expand().toList();
        assertEquals(ROMAN_LOWER_I_TO_III, paths.stream().map(p -> p.get(0)).toList());
    }

    @Test
    void expand_romanUpperRange() {
        final RangeQuery q = RangeQuery.parse("(I-III)");
        final var paths = q.expand().toList();
        assertEquals(ROMAN_UPPER_I_TO_III, paths.stream().map(p -> p.get(0)).toList());
    }

    @Test
    void expand_concretePrefixWithRangeSuffix() {
        final RangeQuery q = RangeQuery.parse("170(a-c)");
        final var paths = q.expand().toList();
        assertEquals(3, paths.size());
        assertTrue(paths.contains(List.of("170", "(a)")));
        assertTrue(paths.contains(List.of("170", "(b)")));
        assertTrue(paths.contains(List.of("170", "(c)")));
    }

    @Test
    void expand_cartesianProductOfMultipleRanges() {
        final RangeQuery q = RangeQuery.parse("(1-2)(a-b)");
        final var paths = q.expand().toList();
        assertEquals(4, paths.size());
        assertTrue(paths.contains(List.of("(1)", "(a)")));
        assertTrue(paths.contains(List.of("(1)", "(b)")));
        assertTrue(paths.contains(List.of("(2)", "(a)")));
        assertTrue(paths.contains(List.of("(2)", "(b)")));
    }

    @Test
    void matches_exactPath() {
        final RangeQuery q = RangeQuery.parse("170 315 (a)");
        assertTrue(q.matches(List.of("170", "315", "(a)")));
    }

    @Test
    void matches_rangeMatch() {
        final RangeQuery q = RangeQuery.parse("170 315 (a-c)");
        assertTrue(q.matches(List.of("170", "315", "(b)")));
    }

    @Test
    void matches_rangeMismatch() {
        final RangeQuery q = RangeQuery.parse("170 315 (a-c)");
        assertFalse(q.matches(List.of("170", "315", "(d)")));
    }

    @Test
    void matches_wrongLength() {
        final RangeQuery q = RangeQuery.parse("170 315 (a)");
        assertFalse(q.matches(List.of("170", "315")));
    }

    @Test
    void segments_returnsDisplayStrings() {
        final RangeQuery q = RangeQuery.parse("170(a-c)");
        assertEquals(List.of("170", "(a-c)"), q.segments());
    }

    @Test
    void alphabets_returnsAlphabetsWithNullForConcrete() {
        final RangeQuery q = RangeQuery.parse("170(a-c)");
        assertNull(q.alphabets().get(0));
        assertEquals(RangeAlphabet.ALPHA_LOWER, q.alphabets().get(1));
    }

    @Test
    void toString_returnsRawString() {
        final String raw = "<em>170</em>(a-c)";
        final RangeQuery q = RangeQuery.parse(raw);
        assertEquals(raw, q.toString());
    }

    @Test
    void parse_dashOnlyInsideParensIsNotRange() {
        final RangeQuery q = RangeQuery.parse("170(a)-(c)");
        assertEquals(3, q.segments().size());
    }
}
