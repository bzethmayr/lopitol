package net.bzethmayr.lopitol.declarations;

public record NodeCitation(String absoluteCitation, CitedBecause reason) {
    public NodeCitation(final Citation citation) {
        this(CitationUtils.absoluteCitation(citation), citation.reason());
    }
}
