package net.bzethmayr.lopitol.types.time;

import net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry;
import net.bzethmayr.lopitol.types.time.TimeframeFactory.MutableTimeframe;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;

import static net.zethmayr.fungu.test.MatcherFactory.hasNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class TimeframeFactoryTest {

    private AdapterRegistry<?> registry = mock();
    private TimeframeFactory underTest = new TimeframeFactory(Clock.systemUTC(), registry);

    @Test
    void mutable_givenNothing_returnsMutable() {

        final MutableTimeframe result = underTest.mutable();

        assertThat(result, allOf(
                instanceOf(HasStart.class), instanceOf(HasEnd.class), instanceOf(HasStartAndEnd.class),
                instanceOf(SetsStart.class), instanceOf(SetsEnd.class), instanceOf(SetsStartAndEnd.class), instanceOf(EditsStartAndEnd.class),
                hasNull(Timeframe::getStart),
                hasNull(Timeframe::getEnd)
        ));
    }

    @Test
    void mutable_whenSettersCalled_hasSetterValues() {
        final Instant value = Clock.systemUTC().instant();
        final MutableTimeframe mutable = underTest.mutable();

        assertNull(mutable.getStart());
        assertNull(mutable.getEnd());

        mutable.setStart(value);

        assertThat(mutable.getStart(), is(value));
        assertNull(mutable.getEnd());

        mutable.setEnd(value);

        assertThat(mutable.getStart(), is(value));
        assertThat(mutable.getEnd(), is(value));
    }
}