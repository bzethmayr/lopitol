package net.bzethmayr.lopitol.capabilities.adaptability;

import org.hamcrest.Matcher;

import static net.zethmayr.fungu.test.MatcherFactory.has;
import static net.zethmayr.fungu.test.MatcherFactory.hasNull;
import static org.hamcrest.Matchers.is;

interface TestsAdaptable {
    String ROOT_SYMBOL = "/";

    default Matcher<Adaptable<?>> hasNoObjectAdaptation() {
        return hasNull(a -> a.adaptTo(Object.class));
    }

    default Matcher<Adaptable<?>> adaptsToRootSymbol() {
        return adaptsTo(String.class, is(ROOT_SYMBOL));
    }

    default <T> Matcher<Adaptable<?>> adaptsTo(final Class<T> target, final Matcher<T> expectation) {
        return has(a -> a.adaptTo(target), expectation);
    }
}
