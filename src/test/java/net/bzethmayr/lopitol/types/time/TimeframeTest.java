package net.bzethmayr.lopitol.types.time;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.annotation.AdaptsMethodRegistrar;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterRebinder;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.LocalAdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.RebindingAdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.ResolvingAdapterRegistry;
import net.bzethmayr.lopitol.types.time.TimeframeFactory.ImmutableTimeframe;
import net.bzethmayr.lopitol.types.time.TimeframeFactory.MutableTimeframe;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashMap;

import static java.time.temporal.ChronoUnit.DAYS;
import static net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterRebinder.bindFromContextClasses;
import static net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterRebinder.simpleContext;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/*
 * Includes factory integration with registry.
 */
class TimeframeTest {

    private final ParameterRebinder.ClassContext context = simpleContext(HashMap::new);
    private final AdapterRegistry<?> registry = new ResolvingAdapterRegistry(new RebindingAdapterRegistry(
            new LocalAdapterRegistry(),
            bindFromContextClasses(context)
    ));
    private final TimeframeFactory factory = new TimeframeFactory(registry);

    private final Timeframe indefiniteFrame = factory.immutable(null, null);
    private final Instant future = Instant.now().plus(1L, DAYS);
    private final Instant past = Instant.now().minus(1L, DAYS);

    @BeforeEach
    void completeSetUp() {
        /*
         * The instantiations above do not complete the wiring needed to support Timeframe's adaptations.
         * We have so far:
         * 1. Created a context to allow binding missing arguments from
         * 2. Created a rebinding registry which uses that context
         * 3. Wrapped in a resolving registry to allow loose resolution
         * 4. Created a timeframe factory that uses that registry
         *
         * We still need to:
         * 5. Place the factory in context so that the rebinding will see it
         * 6. Process the factory's annotations to wire up adapters
         */
        context.setIntoContext(TimeframeFactory.class, factory);
        AdaptsMethodRegistrar.registerAdapterMethods(TimeframeFactory.class, registry);
    }

    @Test
    void compareTo_placesFutureWithinIndefiniteFrame() {
        final Timeframe futureStart = factory.immutable(future, null);
        final Timeframe futureEnd = factory.immutable(null, future);

        assertThat(futureStart.compareTo(futureEnd), is(1));
        assertThat(futureEnd.compareTo(futureStart), is(-1));
        assertThat(indefiniteFrame.compareTo(futureStart), is(-1));
        assertThat(futureStart.compareTo(indefiniteFrame), is(1));
        assertThat(indefiniteFrame.compareTo(futureEnd), is(1));
        assertThat(futureEnd.compareTo(indefiniteFrame), is(-1));
    }

    @Test
    void compareTo_placesPastWithinIndefiniteFrame() {
        final Timeframe pastStart = factory.immutable(past, null);
        final Timeframe pastEnd = factory.immutable(null, past);

        assertThat(pastStart.compareTo(pastEnd), is(1));
        assertThat(pastEnd.compareTo(pastStart), is(-1));
        assertThat(indefiniteFrame.compareTo(pastStart), is(-1));
        assertThat(pastStart.compareTo(indefiniteFrame), is(1));
        assertThat(indefiniteFrame.compareTo(pastEnd), is(1));
        assertThat(pastEnd.compareTo(indefiniteFrame), is(-1));
    }

    @Test
    void adaptTo_mutableImplementation_whenAdaptersRegistered_returnsMutable() {
        /*
         * This test and its mirror image demonstrate allowing type variance in lookup.
         * Both of the initial source instances have the nominal type `Timeframe`,
         * but their `adaptTo` methods will see the respective concrete class.
         * The adaptations are registered against `Timeframe` (and `TimeframeFactory`),
         * so direct map lookup does not succeed.
         * By using the resolving wrapper, we allow resolution to proceed to the interface
         * where it can find the registered adaptations.
         */
        final Timeframe mutable = factory.mutable();
        final Timeframe immutable = factory.immutable(null, null);

        final MutableTimeframe copied = mutable.adaptTo(MutableTimeframe.class);
        final MutableTimeframe translated = immutable.adaptTo(MutableTimeframe.class);

        assertThat(copied, allOf(
                equalTo(mutable), equalTo(immutable), equalTo(translated),
                not(anyOf(sameInstance(immutable), sameInstance(translated)))
        ));
        assertThat(translated, allOf(
                equalTo(mutable), equalTo(immutable), equalTo(copied),
                not(anyOf(sameInstance(copied), sameInstance(mutable)))
        ));
    }

    @Test
    void adaptTo_immutableImplementation_whenAdaptersRegistered_returnsImmutable() {
        final Timeframe mutable = factory.mutable(past, future);
        final Timeframe immutable = factory.immutable(past, future);

        final ImmutableTimeframe copied = immutable.adaptTo(ImmutableTimeframe.class);
        final ImmutableTimeframe translated = mutable.adaptTo(ImmutableTimeframe.class);

        assertThat(copied, allOf(
                equalTo(mutable), equalTo(immutable), equalTo(translated),
                not(anyOf(sameInstance(mutable), sameInstance(translated)))
        ));
        assertThat(translated, allOf(
                equalTo(mutable), equalTo(immutable), equalTo(copied),
                not(anyOf(sameInstance(copied), sameInstance(immutable)))
        ));
    }

    @Test
    void adaptTo_timeframeFactory_returnsFactory() {
        final Timeframe immutable = factory.immutable(past, future);

        final TimeframeFactory result = immutable.adaptTo(TimeframeFactory.class);

        assertThat(result, sameInstance(factory));
    }

    @Test
    void adaptTo_adapterRegistry_returnsRegistry() {
        final Timeframe immutable = factory.immutable(past, future);

        final AdapterRegistry<?> result = immutable.adaptTo(AdapterRegistry.class);

        assertThat(result, sameInstance(registry));
    }
}
