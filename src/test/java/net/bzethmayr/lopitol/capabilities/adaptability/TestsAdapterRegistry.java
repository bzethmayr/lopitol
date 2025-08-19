package net.bzethmayr.lopitol.capabilities.adaptability;

import org.hamcrest.Matcher;

import java.lang.reflect.Type;
import java.util.Set;

import static net.zethmayr.fungu.test.MatcherFactory.has;

public interface TestsAdapterRegistry extends TestsAdaptable {

    default Matcher<AdapterRegistry<?>> hasListing(
            final Matcher<ListsAdapterRegistry> expectation
    ) {
        return has(a -> a.adaptTo(ListsAdapterRegistry.class), expectation);
    }

    default Matcher<ListsAdapterRegistry> listsSources(
            final Class<?> target, final Matcher<? super Set<Type>> expectation
    ) {
        return has(a -> a.getSourcesFor(target), expectation);
    }

    default <S extends Adaptable<S>> Matcher<ListsAdapterRegistry> listsTargets(
            final Class<S> source, final Matcher<? super Set<Type>> expectation
    ) {
        return has(a -> a.getTargetsFrom(source), expectation);
    }
}
