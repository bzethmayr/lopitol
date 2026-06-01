package net.bzethmayr.lopitol.declarations;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@Citation
class CitationUtilsTest {

    @Test
    void absoluteCitation_whenDefault_appendsDefaults() {
        final Citation noParameters = CitationUtilsTest.class.getAnnotation(Citation.class);

        assertEquals("45 CFR 170 et. al.", CitationUtils.absoluteCitation(noParameters));
    }

    @Citation(value = "170.315(a)")
    static class ValueOverlapsTitle {}

    @Test
    void absoluteCitation_whenOverlap_removesDuplicate() {
        final Citation citation = ValueOverlapsTitle.class.getAnnotation(Citation.class);

        assertEquals("45 CFR 170.315(a)", CitationUtils.absoluteCitation(citation));
    }

    @Citation(value = "315(a)")
    static class ValueNoOverlap {}

    @Test
    void absoluteCitation_whenNoOverlap_appendsEntireTitle() {
        final Citation citation = ValueNoOverlap.class.getAnnotation(Citation.class);

        assertEquals("45 CFR 170315(a)", CitationUtils.absoluteCitation(citation));
    }

    @Test
    void relativeCitation_whenValueStartsWithTitle_stripsTitle() {
        final Citation citation = ValueOverlapsTitle.class.getAnnotation(Citation.class);

        assertEquals("170.315(a)", CitationUtils.relativeCitation(citation));
    }

    @Citation(value = "p-170.315(a)")
    static class ValueHasPPrefix {}

    @Test
    void relativeCitation_whenValueStartsWithP_stripsPPrefix() {
        final Citation citation = ValueHasPPrefix.class.getAnnotation(Citation.class);

        assertEquals("170.315(a)", CitationUtils.relativeCitation(citation));
    }

    @Citation(value = "Subpart A")
    static class ValueNoMatch {}

    @Test
    void relativeCitation_whenNoPrefixMatches_returnsRaw() {
        final Citation citation = ValueNoMatch.class.getAnnotation(Citation.class);

        assertEquals("Subpart A", CitationUtils.relativeCitation(citation));
    }

    @Citations({@Citation("A"), @Citation("B")})
    static class MultipleCitations {}

    @Test
    void getCitations_whenMultiple_returnsAll() {
        final Set<NodeCitation> citations = CitationUtils.getCitations(MultipleCitations.class);

        assertEquals(2, citations.size());
    }

    @Test
    void getCitations_whenSingle_returnsEmpty() {
        final Set<NodeCitation> citations = CitationUtils.getCitations(CitationUtilsTest.class);

        assertTrue(citations.isEmpty());
    }

    @Test
    void getCitations_whenNull_returnsEmpty() {
        assertTrue(CitationUtils.getCitations(null).isEmpty());
    }

    static class NoAnnotation {}

    @Test
    void getCitations_whenAbsent_returnsEmpty() {
        assertTrue(CitationUtils.getCitations(NoAnnotation.class).isEmpty());
    }
}
