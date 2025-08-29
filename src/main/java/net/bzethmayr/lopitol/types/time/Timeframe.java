package net.bzethmayr.lopitol.types.time;

import net.bzethmayr.lopitol.capabilities.adaptability.extension.DynamicallyRegisteringAdaptable;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.function.Function;

import static net.zethmayr.fungu.CoalescenceHelper.defaultedUnless;

public interface Timeframe extends DynamicallyRegisteringAdaptable<Timeframe>, Comparable<Timeframe>, HasStartAndEnd {
    Clock getClock();
    Instant getStart();
    Instant getEnd();

    @Override
    default int compareTo(final Timeframe other) {
        final Instant current = getClock().instant();
        return defaultedUnless(0,
                () -> {
                    final Instant ourStart = normalize(this, Timeframe::getStart, current);
                    final Instant otherStart = normalize(other, Timeframe::getStart, current);
                    int startCompares = ourStart.compareTo(otherStart);
                    return startCompares != 0 ? startCompares : null;
                },
                () -> {
                    final Instant ourEnd = normalize(this, Timeframe::getEnd, current);
                    final Instant otherEnd = normalize(other, Timeframe::getEnd, current);
                    return ourEnd.compareTo(otherEnd);
                }
        );
    }

    private static Instant normalize(
            final Timeframe timeframe, final Function<Timeframe, Instant> getter, final Instant current
    ) {
        return Optional.ofNullable(timeframe)
                .map(getter)
                .orElse(current);
    }
}
