package net.bzethmayr.lopitol.declarations;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@Citation
class NodeCitationTest {

    @Citation(value = "170.315(a)", reason = CitedBecause.REQUIRED_PER)
    static class CustomCitation {}

    @Test
    void constructsAbsoluteCitationAndReasonFromAnnotation() {
        final Citation ann = CustomCitation.class.getAnnotation(Citation.class);
        final NodeCitation nc = new NodeCitation(ann);

        assertEquals("45 CFR 170.315(a)", nc.absoluteCitation());
        assertEquals(CitedBecause.REQUIRED_PER, nc.reason());
    }

    @Test
    void usesDefaultsWhenAnnotationHasNoExplicitValues() {
        final Citation ann = NodeCitationTest.class.getAnnotation(Citation.class);
        final NodeCitation nc = new NodeCitation(ann);

        assertEquals("45 CFR 170 et. al.", nc.absoluteCitation());
        assertEquals(CitedBecause.AS_PER, nc.reason());
    }
}
