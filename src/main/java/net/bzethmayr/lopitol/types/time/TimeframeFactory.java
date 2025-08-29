package net.bzethmayr.lopitol.types.time;

import net.bzethmayr.lopitol.capabilities.adaptability.annotation.Adapts;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.DynamicallyRegisteringAdaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

/**
 * Generates timeframes,
 * which are adaptable so need registry access,
 * and deal with time so need clock access.
 */
public class TimeframeFactory implements DynamicallyRegisteringAdaptable<TimeframeFactory> {
    private final AdapterRegistry<?> adapterRegistry;
    private final Clock clock;

    /**
     * Creates a new factory using the given clock and registry.
     * @param clock the clock used by this factory and all timeframes it creates.
     * @param adapterRegistry the adapter registry
     */
    public TimeframeFactory(final Clock clock, final AdapterRegistry<?> adapterRegistry) {
        this.adapterRegistry = adapterRegistry;
        this.clock = clock;
    }

    @Override
    public AdapterRegistry<?> getAdapterRegistry() {
        return adapterRegistry;
    }

    private static abstract class TimeframeBase implements HasStartAndEnd {
        protected final Clock clock;
        protected final AdapterRegistry<?> adapterRegistry;

        protected TimeframeBase(final Clock clock, final AdapterRegistry<?> adapterRegistry) {
            this.clock = clock;
            this.adapterRegistry = adapterRegistry;
        }
        public AdapterRegistry<?> getAdapterRegistry() {
            return adapterRegistry;
        }
        public Clock getClock() {
            return clock;
        }
        @Override
        public boolean equals(final Object other) {
            if (!(other instanceof HasStartAndEnd brother)) return false;
            return Objects.equals(getStart(), brother.getStart()) &&
                    Objects.equals(getEnd(), brother.getEnd());
        }
        @Override
        public int hashCode() {
            return Objects.hashCode(getStart()) ^ Objects.hashCode(getEnd());
        }
    }

    /**
     * A read-only timeframe.
     */
    public static final class ImmutableTimeframe extends TimeframeBase implements Timeframe, HasStartAndEnd {
        private final Instant start;
        private final Instant end;

        public ImmutableTimeframe(final Clock clock, final AdapterRegistry<?> adapterRegistry, final Instant start, final Instant end) {
            super(clock, adapterRegistry);
            this.start = start;
            this.end = end;
        }

        @Override
        public Instant getStart() {
            return start;
        }

        @Override
        public Instant getEnd() {
            return end;
        }
    }

    /**
     * Creates a read-only timeframe
     * using the given start and end values.
     * @param start the start time
     * @param end the end time
     * @return a read-only timeframe
     */
    public ImmutableTimeframe immutable(final Instant start, final Instant end) {
        return new ImmutableTimeframe(clock, adapterRegistry, start, end);
    }

    /**
     * A mutable timeframe.
     */
    public static final class MutableTimeframe extends TimeframeBase implements Timeframe, EditsStartAndEnd {
        private Instant start;
        private Instant end;

        public MutableTimeframe(final Clock clock, final AdapterRegistry<?> adapterRegistry, final Instant start, final Instant end) {
            super(clock, adapterRegistry);
            this.start = start;
            this.end = end;
        }

        @Override
        public Instant getStart() {
            return start;
        }

        @Override
        public void setStart(final Instant start) {
            this.start = start;
        }

        @Override
        public Instant getEnd() {
            return end;
        }

        @Override
        public void setEnd(final Instant end) {
            this.end = end;
        }
    }

    /**
     * Creates a mutable timeframe
     * using the given start and end values.
     * @param start the start time.
     * @param end the end time.
     * @return a mutable timeframe.
     */
    public MutableTimeframe mutable(final Instant start, final Instant end) {
        return new MutableTimeframe(clock, adapterRegistry, start, end);
    }

    /**
     * Creates a mutable timeframe
     * with no start or end value.
     * @return a mutable timeframe.
     */
    public MutableTimeframe mutable() {
        return new MutableTimeframe(clock, adapterRegistry, null, null);
    }

    /**
     * Provides adaptation to read-only timeframes.
     * Creates a read-only timeframe
     * using values from the given timeframe.
     * @param timeframe a timeframe.
     * @return an immutable timeframe.
     */
    @Adapts
    public ImmutableTimeframe immutableFrom(final Timeframe timeframe) {
        return immutable(timeframe.getStart(), timeframe.getEnd());
    }

    /**
     * Provides adaptation to read-only timeframes.
     * Returns a read-only timeframe
     * using values from the given timeframe
     * and factory.
     * @param timeframe a timeframe.
     * @param factory the factory.
     * @return the same timeframe.
     */
    @Adapts
    public static ImmutableTimeframe immutableFrom(final Timeframe timeframe, final TimeframeFactory factory) {
        return factory.immutableFrom(timeframe);
    }

    /**
     * Provides adaptations to mutable timeframes.
     * Creates a mutable timeframe
     * using values from the given timeframe.
     * @param timeframe a timeframe.
     * @return a mutable timeframe.
     */
    @Adapts
    public MutableTimeframe mutableFrom(final Timeframe timeframe) {
        return mutable(timeframe.getStart(), timeframe.getEnd());
    }

    /**
     * Provides adaptations to mutable timeframes.
     * Creates a mutable timeframe
     * using values from the given timeframe
     * and factory.
     * @param timeframe a timeframe
     * @param factory the factory.
     * @return a mutable timeframe.
     */
    @Adapts
    public static MutableTimeframe mutableFrom(final Timeframe timeframe, final TimeframeFactory factory) {
        return factory.mutableFrom(timeframe);
    }
}
