package net.bzethmayr.lopitol.declarations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class RangeQuery {

    private static final Pattern SEGMENT = Pattern.compile("\\([^)]+\\)|\\d+");
    private static final Pattern EM_TAG = Pattern.compile("</?em>", Pattern.CASE_INSENSITIVE);

    private final List<Segment> segments;
    private final List<RangeAlphabet> alphabets;
    private final String raw;

    private RangeQuery(final List<Segment> segments, final List<RangeAlphabet> alphabets, final String raw) {
        this.segments = List.copyOf(segments);
        this.alphabets = Collections.unmodifiableList(new ArrayList<>(alphabets));
        this.raw = raw;
    }

    RangeQuery(final RangeQuery source, final List<RangeAlphabet> adjustedAlphabets) {
        this.segments = source.segments;
        this.alphabets = Collections.unmodifiableList(new ArrayList<>(adjustedAlphabets));
        this.raw = source.raw;
    }

    public List<String> segments() {
        return segments.stream().map(Segment::display).toList();
    }

    public List<RangeAlphabet> alphabets() {
        return alphabets;
    }

    public Stream<List<String>> expand() {
        return expand(0, List.of());
    }

    private Stream<List<String>> expand(final int index, final List<String> prefix) {
        if (index >= segments.size()) {
            return Stream.of(List.copyOf(prefix));
        }
        final Segment seg = segments.get(index);
        if (seg instanceof Concrete c) {
            final List<String> next = new ArrayList<>(prefix);
            next.add(c.value);
            return expand(index + 1, next);
        }
        final Range r = (Range) segments.get(index);
        final RangeAlphabet alpha = alphabets.get(index);
        final Stream.Builder<List<String>> builder = Stream.builder();
        for (final String expanded : alpha.expand(r.start, r.end)) {
            final List<String> next = new ArrayList<>(prefix);
            next.add(expanded);
            expand(index + 1, next).forEach(builder);
        }
        return builder.build();
    }

    public boolean matches(final List<String> concrete) {
        if (concrete.size() != segments.size()) return false;
        for (int i = 0; i < segments.size(); i++) {
            final Segment seg = segments.get(i);
            final String given = concrete.get(i);
            if (seg instanceof Concrete c) {
                if (!c.value.equals(given)) return false;
            } else {
                final Range r = (Range) segments.get(i);
                final RangeAlphabet alpha = alphabets.get(i);
                if (!alpha.expand(r.start, r.end).contains(given)) return false;
            }
        }
        return true;
    }

    public static RangeQuery parse(final String raw) {
        final String cleaned = EM_TAG.matcher(raw).replaceAll("");
        final String normalized = normalize(cleaned);
        final List<String> tokens = SEGMENT.matcher(normalized)
                .results()
                .map(MatchResult::group)
                .toList();
        final List<Segment> segments = new ArrayList<>();
        final List<RangeAlphabet> alphabets = new ArrayList<>();
        for (final String token : tokens) {
            final int dash = token.indexOf('-');
            if (dash > 0 && token.endsWith(")") && token.startsWith("(")) {
                final String inner = token.substring(1, token.length() - 1);
                final int innerDash = inner.indexOf('-');
                if (innerDash > 0) {
                    final String s = inner.substring(0, innerDash);
                    final String e = inner.substring(innerDash + 1);
                    segments.add(new Range(s, e, token));
                    alphabets.add(RangeAlphabet.detect(s, e));
                    continue;
                }
            }
            segments.add(new Concrete(token));
            alphabets.add(null);
        }
        return new RangeQuery(segments, alphabets, raw);
    }

    private static String normalize(final String raw) {
        String s = raw.strip();
        if (s.startsWith("45 CFR ")) {
            s = s.substring("45 CFR ".length());
        }
        if (s.startsWith("p-") || s.startsWith("P-")) {
            s = s.substring(2);
        }
        return s;
    }

    private sealed interface Segment {
        String display();
    }

    private record Concrete(String value) implements Segment {
        @Override
        public String display() {
            return value;
        }
    }

    private record Range(String start, String end, String display) implements Segment {}

    @Override
    public String toString() {
        return raw;
    }
}
