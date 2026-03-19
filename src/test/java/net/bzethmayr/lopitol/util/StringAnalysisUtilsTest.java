package net.bzethmayr.lopitol.util;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static net.bzethmayr.lopitol.util.StringAnalysisUtils.maximumPrefix;
import static net.bzethmayr.lopitol.util.StringAnalysisUtils.zFunction;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class StringAnalysisUtilsTest {

    private static List<Integer> boxed(final int[] result) {
        return IntStream.of(result).boxed().toList();
    }

    @Test
    void zFunction_givenActualPalindrome_somethingSomething() {

        final int[] result = zFunction("ablewasiereisawelba");

        assertEquals(19, result.length);
    }

    @Test
    void zFunction_givenReferenceValues_returnsExpected() {

        assertThat(boxed(zFunction("aaaaa")),
                contains(0, 4, 3, 2, 1));
        assertThat(boxed(zFunction("aaabaab")),
                contains(0, 2, 1, 0, 2, 1, 0));
        assertThat(boxed(zFunction("abacaba")),
                contains(0, 0, 1, 0, 3, 0, 1));
    }

    @Test
    void zFunction_givenGray_returnsExpected() {

        assertThat(boxed(zFunction("aba")),
                contains(0, 0, 1));
        assertThat(boxed(zFunction("abacaba")),
                contains(0, 0, 1, 0, 3, 0, 1));
        assertThat(boxed(zFunction("abacabadabacaba")),
                contains(0, 0, 1, 0, 3, 0, 1, 0, 7, 0, 1, 0, 3, 0, 1));
    }

    @Test
    void zFunction_givenAbutment_showsOverlap() {
        final String head = "45 CFR 170";
        final String tail = "170.315";

        final int[] normal = zFunction(head + "^" + tail);
        final int[] reverse = zFunction(tail + "^" + head);

        assertEquals(0, IntStream.range(0, normal.length).map(x -> normal[x]).max().getAsInt());
        assertEquals(3, IntStream.range(0, reverse.length).map(x -> reverse[x]).max().getAsInt());
    }

    @Test
    void maximumPrefix_givenAbutted_removesOverlap() {
        final String head = "45 CFR 170";
        final String tail = "170.315";

        final String result = maximumPrefix(head, tail);

        assertEquals("45 CFR ", result);
    }
}