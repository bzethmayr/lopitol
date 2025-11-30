package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.types.meta.TypeToken;
import org.hamcrest.Matcher;

import static net.zethmayr.fungu.test.MatcherFactory.has;
import static net.zethmayr.fungu.test.MatcherFactory.hasNull;
import static org.hamcrest.Matchers.is;

/**
 * Certain common fixtures, fakes, mocks, assertions, and verifications
 * apply to all adaptables.
 */
public interface TestsAdaptable {
    String ROOT_SYMBOL = "/";

    /**
     * Object should often not be a valid source to adapt from.
     * @return matching when no adaptation from null exists.
     */
    default Matcher<Adaptable<?>> hasNoObjectAdaptation() {
        return adaptsToNull(Object.class);
    }

    /**
     * In the local test idiom, some categories of adaptables
     * should produce the {@code "/"}  symbol when adapted to strings.
     * @return matches when adaptation to string produces a root symbol.
     */
    default Matcher<Adaptable<?>> adaptsToRootSymbol() {
        return adaptsTo(String.class, is(ROOT_SYMBOL));
    }

    /**
     * Matches when the tested instance has
     * an adaptation to the given target
     * whose result matches the given expectation.
     * @param target the target type
     * @param expectation the result expectation
     * @return matches when the target adaptation result meets expectations
     * @param <T> the target type
     */
    default <T> Matcher<Adaptable<?>> adaptsTo(final TypeToken<T> target, final Matcher<? super T> expectation) {
        return has(a -> a.adaptTo(target), expectation);
    }

    /**
     * Matches when the tested instance has
     * an adaptation to the given target
     * whose result matches the given expectation.
     * @param target the target class
     * @param expectation the result expectation
     * @return matches when the target adaptation result meets expectations
     * @param <T> the target type
     */
    default <T> Matcher<Adaptable<?>> adaptsTo(final Class<T> target, final Matcher<? super T> expectation) {
        return has(a -> a.adaptTo(target), expectation);
    }

    /**
     * Matches when the tested instance has
     * no adaptation to the given target.
     * @param target the target class
     * @return matches when no adaptation exists to the given target
     * @param <T> the target type
     */
    default <T> Matcher<Adaptable<?>> adaptsToNull(final Class<T> target) {
        return hasNull(a -> a.adaptTo(target));
    }

    /**
     * Matches when the tested instance has
     * no adaptation to the given target.
     * @param target the target type
     * @return matches when no adaptation exists to the given target
     * @param <T> the target type
     */
    default <T> Matcher<Adaptable<?>> adaptsToNull(final TypeToken<T> target) {
        return hasNull(a -> a.adaptTo(target));
    }
}
