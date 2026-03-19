package net.bzethmayr.lopitol.types.demographics;

import org.junit.jupiter.api.Test;

import static net.bzethmayr.lopitol.types.demographics.NamesPerson.*;
import static net.bzethmayr.lopitol.types.demographics.NamesPerson.normalPart;
import static net.zethmayr.fungu.test.TestConstants.NULL_STRING;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.arrayContaining;
import static org.hamcrest.Matchers.arrayWithSize;
import static org.junit.jupiter.api.Assertions.*;

class NamesPersonTest implements TestsWithNames {

    @Test
    void splitPart_givenNull_doesNotThrow() {

        assertDoesNotThrow(() -> splitPart(null));
    }

    @Test
    void splitPart_givenOneInSpaces_returnsOne() {

        final String[] result = splitPart("  one ");

        assertThat(result, arrayWithSize(1));
        assertEquals("one", result[0]);
    }

    @Test
    void splitPart_givenTwoSpaced_returnsTwo() {

        final String[] result = splitPart("\none two");

        assertThat(result, arrayWithSize(2));
        assertThat(result, arrayContaining("one", "two"));
    }

    @Test
    void splitPart_givenTwoManySpaced_returnsTwo() {

        final String[] result = splitPart("one  \n   two");

        assertThat(result, arrayWithSize(2));
        assertThat(result, arrayContaining("one", "two"));
    }

    @Test
    void cleanPart() {
    }

    @Test
    void joinPart_givenNone_returnsEmpty() {

        final String result = joinPart();

        assertEquals("", result);
    }

    @Test
    void joinPart_givenNulls_returnsEmpty() {

        final String result = joinPart(NULL_STRING);

        assertEquals("", result);
    }

    @Test
    void joinPart_givenSome_returnsSome() {

        final String result = joinPart("one", "two");

        assertEquals("one two", result);
    }

    @Test
    void normalPart_givenNone_returnsEmpty() {

        final String result = normalPart(null);

        assertEquals("", result);
    }

    @Test
    void normalPart_givenSome_returnsSome() {

        final String result = normalPart(LONG_NAME);

        assertEquals(LONG_NAME, result);
    }
}