package net.bzethmayr.lopitol.types.time;

import net.bzethmayr.lopitol.capabilities.adaptability.annotation.Adapts;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.DynamicallyRegisteringAdaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry;

import java.time.Instant;
import java.util.Objects;

/**
 * Generates timeframes,
 * which are adaptable so need registry access,
 * and deal with time so need clock access.
 */
public class TimeframeFactory implements DynamicallyRegisteringAdaptable<TimeframeFactory> {
    private final AdapterRegistry<?> adapterRegistry;

    /**
     * Creates a new factory using the given clock and registry.
     * @param adapterRegistry the adapter registry
     */
    public TimeframeFactory(final AdapterRegistry<?> adapterRegistry) {
        this.adapterRegistry = adapterRegistry;
    }

    @Override
    public AdapterRegistry<?> getAdapterRegistry() {
        return adapterRegistry;
    }

    private static abstract class TimeframeBase implements HasStartAndEnd {
        protected final AdapterRegistry<?> adapterRegistry;
        protected final TimeframeFactory factory;

        public abstract TimeframeFactory getSourceFactory();
        public abstract AdapterRegistry<?> getSourceRegistry();

        protected TimeframeBase(final AdapterRegistry<?> adapterRegistry, final TimeframeFactory factory) {
            this.adapterRegistry = adapterRegistry;
            this.factory = factory;
        }
        public AdapterRegistry<?> getAdapterRegistry() {
            return adapterRegistry;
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

        public ImmutableTimeframe(final AdapterRegistry<?> adapterRegistry, final TimeframeFactory factory,
                                  final Instant start, final Instant end) {
            super(adapterRegistry, factory);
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

        @Override
        @Adapts
        public TimeframeFactory getSourceFactory() {
            return factory;
        }

        @Override
        @Adapts
        public AdapterRegistry<?> getSourceRegistry() {
            return adapterRegistry;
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
        return new ImmutableTimeframe(adapterRegistry, this, start, end);
    }

    /**
     * A mutable timeframe.
     */
    public static final class MutableTimeframe extends TimeframeBase implements Timeframe, EditsStartAndEnd {
        private Instant start;
        private Instant end;

        public MutableTimeframe(final AdapterRegistry<?> adapterRegistry, final TimeframeFactory factory,
                                final Instant start, final Instant end) {
            super(adapterRegistry, factory);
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

        @Override
        @Adapts
        public TimeframeFactory getSourceFactory() {
            return factory;
        }

        @Override
        @Adapts
        public AdapterRegistry<?> getSourceRegistry() {
            return adapterRegistry;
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
        return new MutableTimeframe(adapterRegistry, this, start, end);
    }

    /**
     * Creates a mutable timeframe
     * with no start or end value.
     * @return a mutable timeframe.
     */
    public MutableTimeframe mutable() {
        return new MutableTimeframe(adapterRegistry, this, null, null);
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

    @Adapts
    public static TimeframeFactory factoryFrom(final Timeframe timeframe, final TimeframeFactory factory) {
        return factory;
    }

    @Adapts
    public static AdapterRegistry<?> registryFrom(final Timeframe timeframe, final TimeframeFactory factory) {
        return factory.getAdapterRegistry();
    }
}
