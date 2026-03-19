package net.bzethmayr.lopitol.types.demographics;

import org.junit.jupiter.api.Test;

import static net.bzethmayr.lopitol.types.demographics.CommonNameSenses.CORPORATE;
import static net.bzethmayr.lopitol.types.demographics.CommonNameSenses.WESTERN_SECULAR;
import static net.bzethmayr.lopitol.types.demographics.PersonName.fromFullName;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PersonNameTest implements TestsWithNames {

    PersonName underTest;

    void setUpExplicit(final String fullName, final NameSense... interpretations) {
        underTest = fromFullName(fullName, interpretations);
    }

    void setUpDefault(final String fullName) {
        underTest = fromFullName(fullName);
    }

    @Test
    void personName_whenCreatedFromFullName_returnsDistinctFirstLastAndMiddle() {
        setUpDefault(LONG_NAME);

        assertEquals(LONG_NAME, underTest.fullName());
        assertEquals(LONG_FIRST, underTest.namePart("given"));
        assertEquals(LONG_LAST, underTest.namePart("family"));
        assertEquals("Jacob Jingleheimer", underTest.namePart("middle"));
        assertNull(underTest.namePart(-1));
        assertEquals(LONG_FIRST, underTest.namePart(0));
        assertEquals("Jacob", underTest.namePart(1));
        assertEquals("Jingleheimer", underTest.namePart(2));
        assertEquals(LONG_LAST, underTest.namePart(3));
        assertNull(underTest.namePart(4));
    }

    @Test
    void personName_whenCreatedFromShortName_consistsOfShortName() {
        setUpDefault(SHORT_NAME);

        assertEquals(SHORT_NAME, underTest.fullName());
        assertEquals(LONG_FIRST, underTest.namePart("given"));
        assertEquals(LONG_LAST, underTest.namePart("family"));
        assertNull(underTest.namePart("middle"));
        assertNull(underTest.namePart(-1));
        assertEquals(LONG_FIRST, underTest.namePart(0));
        assertEquals(LONG_LAST, underTest.namePart(1));
        assertNull(underTest.namePart(2));
    }

    @Test
    void personName_whenCreatedFromOneName_consistsOfOneName() {
        setUpDefault(ONE_NAME);

        assertEquals(ONE_NAME, underTest.fullName());
        assertEquals(ONE_NAME, underTest.namePart("given"));
        assertEquals(ONE_NAME, underTest.namePart("family"));
        assertEquals(ONE_NAME, underTest.namePart("middle"));
        assertNull(underTest.namePart(-1));
        assertEquals(ONE_NAME, underTest.namePart(0));
        assertNull(underTest.namePart(1));
    }

    @Test
    void personName_whenCreatedFromOneNameAssumingMultiple_consistsOfOneNameInconsistently() {
        setUpExplicit(ONE_NAME, WESTERN_SECULAR);

        assertEquals(ONE_NAME, underTest.fullName());
        assertEquals(ONE_NAME, underTest.namePart("given"));
        assertNull(underTest.namePart("family"));
        assertNull(underTest.namePart("middle"));
    }

    @Test
    void personName_whenCreatedFromDoubledName_consistsOfSameNames() {
        setUpDefault(DOUBLE_NAME);

        assertEquals(DOUBLE_NAME, underTest.fullName());
        assertEquals(HALF_NAME, underTest.namePart("given"));
        assertEquals(HALF_NAME, underTest.namePart("family"));
        assertNull(underTest.namePart("middle"));
        assertNull(underTest.namePart(-1));
        assertEquals(HALF_NAME, underTest.namePart(0));
        assertEquals(HALF_NAME, underTest.namePart(1));
        assertNull(underTest.namePart(2));
    }

    @Test
    void personName_whenCreatedFromCorporateName_consistsOfSameNames() {
        setUpExplicit(STAGE_NAME, CORPORATE);

        assertEquals(STAGE_NAME, underTest.fullName());
        assertEquals(STAGE_NAME, underTest.namePart("given"));
        assertEquals(STAGE_NAME, underTest.namePart("family"));
        assertEquals(STAGE_NAME, underTest.namePart("middle"));
        assertNull(underTest.namePart(-1));
        assertEquals("The", underTest.namePart(0));
        assertEquals("Rock", underTest.namePart(1));
        assertNull(underTest.namePart(2));
    }

    @Test
    void personName_whenCreatedFromCorporateName_consistsOfMisparsedNames() {
        setUpDefault(STAGE_NAME);

        assertEquals(STAGE_NAME, underTest.fullName());
        assertEquals("The", underTest.namePart("given"));
        assertEquals("Rock", underTest.namePart("family"));
        assertNull(underTest.namePart("middle"));
    }
}