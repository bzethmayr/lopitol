package net.bzethmayr.lopitol.types.demographics;

import org.junit.jupiter.api.Test;

import static net.bzethmayr.lopitol.types.demographics.NameSense.noParts;
import static net.bzethmayr.lopitol.types.demographics.NameSense.reverseParts;
import static org.junit.jupiter.api.Assertions.assertEquals;

class NameSenseTest {

    @Test
    void noParts_always_returnsEmpty() {

        assertEquals(0, noParts().length);
    }

    @Test
    void reverseParts_givenEmpty_returnsEmpty() {
        final int[] none = noParts();

        reverseParts(none);

        assertEquals(0, none.length);
    }

    @Test
    void reverseParts_givenOne_returnsSame() {
        final int[] one = new int[]{1};

        reverseParts(one);

        assertEquals(1, one[0]);
    }

    @Test
    void reverseParts_givenTwo_returnsSwapped() {
        final int[] two = new int[]{1, 2};

        reverseParts(two);

        assertEquals(2, two[0]);
        assertEquals(1, two[1]);
    }

    @Test
    void reverseParts_givenThree_returnsSwapped() {
        final int[] three = new int[]{1, 2, 3};

        reverseParts(three);

        assertEquals(3, three[0]);
        assertEquals(2, three[1]);
        assertEquals(1, three[2]);
    }
}