package net.bzethmayr.lopitol.declarations;

import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@Citation
class CitationUtilsTest {

    @Test
    void absoluteCitation_whenDefault_appendsDefaults() {

        final Citation noParameters = CitationUtilsTest.class.getAnnotation(Citation.class);

        assertEquals("45 CFR 170 et. al.", CitationUtils.absoluteCitation(noParameters));
    }

    @Test
    void absoluteCitation_whenNoOverlap_appends() {
    }

    @Test
    void relativeCitation() {
    }

    @Test
    void getCitations() {
    }
}