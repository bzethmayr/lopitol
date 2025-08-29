package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.types.meta.TypeToken;
import org.hamcrest.Matcher;

import static net.zethmayr.fungu.test.MatcherFactory.has;
import static net.zethmayr.fungu.test.MatcherFactory.hasNull;
import static org.hamcrest.Matchers.is;

public interface TestsAdaptable {
    String ROOT_SYMBOL = "/";

    default Matcher<Adaptable<?>> hasNoObjectAdaptation() {
        return adaptsToNull(Object.class);
    }

    default Matcher<Adaptable<?>> adaptsToRootSymbol() {
        return adaptsTo(String.class, is(ROOT_SYMBOL));
    }

    default <T> Matcher<Adaptable<?>> adaptsTo(final TypeToken<T> target, final Matcher<? super T> expectation) {
        return has(a -> a.adaptTo(target), expectation);
    }

    default <T> Matcher<Adaptable<?>> adaptsTo(final Class<T> target, final Matcher<? super T> expectation) {
        return has(a -> a.adaptTo(target), expectation);
    }

    default <T> Matcher<Adaptable<?>> adaptsToNull(final Class<T> target) {
        return hasNull(a -> a.adaptTo(target));
    }

    default <T> Matcher<Adaptable<?>> adaptsToNull(final TypeToken<T> target) {
        return hasNull(a -> a.adaptTo(target));
    }
}
