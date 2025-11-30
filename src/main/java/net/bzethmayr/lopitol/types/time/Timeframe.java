package net.bzethmayr.lopitol.types.time;

import net.bzethmayr.lopitol.capabilities.adaptability.extension.DynamicallyRegisteringAdaptable;

import java.time.Instant;

import static net.zethmayr.fungu.CoalescenceHelper.defaultedUnless;

public interface Timeframe extends DynamicallyRegisteringAdaptable<Timeframe>, Comparable<Timeframe>, HasStartAndEnd {
    Instant getStart();
    Instant getEnd();

    @Override
    default int compareTo(final Timeframe other) {
        return defaultedUnless(0,
                () -> {
                    final Instant ourStart = HasStartAndEnd.normalStart(this);
                    final Instant otherStart = HasStartAndEnd.normalStart(other);
                    final int startCompares = ourStart.compareTo(otherStart);
                    return startCompares != 0 ? startCompares : null;
                },
                () -> {
                    final Instant ourEnd = HasStartAndEnd.normalEnd(this);
                    final Instant otherEnd = HasStartAndEnd.normalEnd(other);
                    return ourEnd.compareTo(otherEnd);
                }
        );
    }
}
