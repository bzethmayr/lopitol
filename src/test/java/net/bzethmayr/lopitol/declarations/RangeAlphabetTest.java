package net.bzethmayr.lopitol.declarations;

import org.junit.jupiter.api.Test;

import java.util.List;

import static net.bzethmayr.lopitol.declarations.RangeAlphabet.*;
import static org.junit.jupiter.api.Assertions.*;

class RangeAlphabetTest implements TestsRangeAlphabet {

    @Test
    void numeric_expandsInclusiveRange() {
        assertEquals(NUMERIC_1_TO_3, NUMERIC.expand("1", "3"));
    }

    @Test
    void numeric_singleValue() {
        assertEquals(List.of("(5)"), NUMERIC.expand("5", "5"));
    }

    @Test
    void numeric_matchesDigits() {
        assertAll(
                () -> assertTrue(NUMERIC.matches("123")),
                () -> assertTrue(NUMERIC.matches("0")),
                () -> assertTrue(NUMERIC.matches("007"))
        );
    }

    @Test
    void numeric_doesNotMatchLetters() {
        assertFalse(NUMERIC.matches("a"));
    }

    @Test
    void alphaLower_expandsInclusiveRange() {
        assertEquals(ALPHA_LOWER_A_TO_C, ALPHA_LOWER.expand("a", "c"));
    }

    @Test
    void alphaLower_singleValue() {
        assertEquals(List.of("(m)"), ALPHA_LOWER.expand("m", "m"));
    }

    @Test
    void alphaLower_matchesSingleLowercaseLetter() {
        assertAll(
                () -> assertTrue(ALPHA_LOWER.matches("a")),
                () -> assertTrue(ALPHA_LOWER.matches("z")),
                () -> assertFalse(ALPHA_LOWER.matches("A")),
                () -> assertFalse(ALPHA_LOWER.matches("ab")),
                () -> assertFalse(ALPHA_LOWER.matches("1"))
        );
    }

    @Test
    void alphaUpper_expandsInclusiveRange() {
        assertEquals(ALPHA_UPPER_A_TO_C, ALPHA_UPPER.expand("A", "C"));
    }

    @Test
    void alphaUpper_matchesSingleUppercaseLetter() {
        assertAll(
                () -> assertTrue(ALPHA_UPPER.matches("A")),
                () -> assertTrue(ALPHA_UPPER.matches("Z")),
                () -> assertFalse(ALPHA_UPPER.matches("a")),
                () -> assertFalse(ALPHA_UPPER.matches("AB")),
                () -> assertFalse(ALPHA_UPPER.matches("1"))
        );
    }

    @Test
    void romanLower_expandsSequentially() {
        assertEquals(ROMAN_LOWER_I_TO_III, ROMAN_LOWER.expand("i", "iii"));
    }

    @Test
    void romanLower_expandsLargerRange() {
        final var result = ROMAN_LOWER.expand("i", "iv");
        assertEquals(List.of("(i)", "(ii)", "(iii)", "(iv)"), result);
    }

    @Test
    void romanLower_matchesLowercaseRoman() {
        assertAll(
                () -> assertTrue(ROMAN_LOWER.matches("i")),
                () -> assertTrue(ROMAN_LOWER.matches("iv")),
                () -> assertTrue(ROMAN_LOWER.matches("mcmxcix")),
                () -> assertFalse(ROMAN_LOWER.matches("I")),
                () -> assertFalse(ROMAN_LOWER.matches("a")),
                () -> assertFalse(ROMAN_LOWER.matches("123"))
        );
    }

    @Test
    void romanUpper_expandsSequentially() {
        assertEquals(ROMAN_UPPER_I_TO_III, ROMAN_UPPER.expand("I", "III"));
    }

    @Test
    void romanUpper_matchesUppercaseRoman() {
        assertAll(
                () -> assertTrue(ROMAN_UPPER.matches("I")),
                () -> assertTrue(ROMAN_UPPER.matches("IV")),
                () -> assertTrue(ROMAN_UPPER.matches("MCMXCIX")),
                () -> assertFalse(ROMAN_UPPER.matches("i")),
                () -> assertFalse(ROMAN_UPPER.matches("A"))
        );
    }

    @Test
    void detect_identifiesNumeric() {
        assertEquals(NUMERIC, detect("1", "5"));
    }

    @Test
    void detect_identifiesAlphaLower() {
        assertEquals(ALPHA_LOWER, detect("a", "e"));
    }

    @Test
    void detect_identifiesAlphaUpper() {
        assertEquals(ALPHA_UPPER, detect("A", "E"));
    }

    @Test
    void detect_identifiesRomanLower() {
        assertEquals(ROMAN_LOWER, detect("i", "iii"));
    }

    @Test
    void detect_identifiesRomanUpper() {
        assertEquals(ROMAN_UPPER, detect("I", "III"));
    }

    @Test
    void detect_matchesAlphaBeforeRomanForAmbiguousSingleLetters() {
        assertEquals(ALPHA_LOWER, detect("i", "v"));
        assertEquals(ALPHA_UPPER, detect("I", "V"));
    }

    @Test
    void detect_rejectsMixedCaseRoman() {
        assertThrows(IllegalArgumentException.class, () -> detect("i", "III"));
    }

    @Test
    void detect_rejectsNonRomanStart() {
        assertThrows(IllegalArgumentException.class, () -> detect("a", "III"));
    }

    @Test
    void detectSingle_numeric() {
        assertEquals(NUMERIC, detect("123"));
    }

    @Test
    void detectSingle_parensNumeric() {
        assertEquals(NUMERIC, detect("(123)"));
    }

    @Test
    void detectSingle_alphaLower() {
        assertEquals(ALPHA_LOWER, detect("(a)"));
        assertEquals(ALPHA_LOWER, detect("a"));
    }

    @Test
    void detectSingle_alphaUpper() {
        assertEquals(ALPHA_UPPER, detect("(A)"));
        assertEquals(ALPHA_UPPER, detect("A"));
    }

    @Test
    void detectSingle_romanLower() {
        assertEquals(ROMAN_LOWER, detect("(i)"));
        assertEquals(ROMAN_LOWER, detect("i"));
        assertEquals(ROMAN_LOWER, detect("ii"));
    }

    @Test
    void detectSingle_romanUpper() {
        assertEquals(ROMAN_UPPER, detect("(I)"));
        assertEquals(ROMAN_UPPER, detect("I"));
        assertEquals(ROMAN_UPPER, detect("II"));
    }

    @Test
    void detectSingle_emptyReturnsNull() {
        assertNull(detect(""));
    }

    @Test
    void detectSingle_unknownReturnsNull() {
        assertNull(detect("?"));
    }

    @Test
    void detectSingle_bareDigitIsNumeric() {
        assertEquals(NUMERIC, detect("170"));
    }

    @Test
    void romanValue_computesCorrectly() {
        assertAll(
                () -> assertEquals(1, romanValue("i")),
                () -> assertEquals(4, romanValue("iv")),
                () -> assertEquals(9, romanValue("ix")),
                () -> assertEquals(1999, romanValue("mcmxcix")),
                () -> assertEquals(1, romanValue("I")),
                () -> assertEquals(4, romanValue("IV")),
                () -> assertEquals(1999, romanValue("MCMXCIX"))
        );
    }
}
