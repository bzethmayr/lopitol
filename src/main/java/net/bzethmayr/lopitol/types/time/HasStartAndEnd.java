package net.bzethmayr.lopitol.types.time;

import java.time.Instant;
import java.util.Optional;
import java.util.function.Function;

public interface HasStartAndEnd extends HasStart, HasEnd {
    static Instant normalStart(final HasStartAndEnd timeframe) {
        return normalize(timeframe, HasStartAndEnd::getStart, Instant.MIN);
    }

    static Instant normalEnd(final HasStartAndEnd timeframe) {
        return normalize(timeframe, HasStartAndEnd::getEnd, Instant.MAX);
    }

    static Instant normalize(
            final HasStartAndEnd timeframe, final Function<HasStartAndEnd, Instant> getter, final Instant placeholder
    ) {
        return Optional.ofNullable(timeframe)
                .map(getter)
                .orElse(placeholder);
    }
}
