package net.bzethmayr.lopitol.declarations;

import java.lang.reflect.AnnotatedElement;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static net.bzethmayr.lopitol.util.StringAnalysisUtils.maximumPrefix;
import static net.zethmayr.fungu.core.ExceptionFactory.becauseAdaptersOnly;

public final class CitationUtils {
    private static final Set<String> ALSO_PREFIXES = Set.of("p-");

    private CitationUtils() {
        throw becauseAdaptersOnly();
    }

    public static String absoluteCitation(final Citation citation) {
        final String relative = relativeCitation(citation);
        return maximumPrefix(citation.title(), relative) + relative;
    }

    public static String relativeCitation(final Citation citation) {
        final String raw = citation.value();
        return Stream.concat(Stream.of(citation.title()), ALSO_PREFIXES.stream())
                .filter(raw::startsWith)
                .findFirst()
                .map(p -> raw.substring(p.length()))
                .orElse(raw);
    }

    public static Set<NodeCitation> getCitations(final AnnotatedElement bearer) {
        return Optional.ofNullable(bearer)
                .map(c -> c.getAnnotation(Citations.class))
                .stream()
                .flatMap(c -> Stream.of(c.value()))
                .map(NodeCitation::new)
                .collect(Collectors.toSet());
    }
}
