package net.bzethmayr.lopitol.capabilities.adaptability;

import org.hamcrest.Matcher;

import static net.zethmayr.fungu.test.MatcherFactory.has;
import static net.zethmayr.fungu.test.MatcherFactory.hasNull;

interface TestsAdaptable {
    String ROOT_SYMBOL = "/";

    default Matcher<Adaptable<?>> hasNoObjectAdaptation() {
        return hasNull(a -> a.adaptTo(Object.class));
    }

    default Matcher<Adaptable<?>> adaptsToRootSymbol() {
        return has(a -> a.adaptTo(String.class), ROOT_SYMBOL);
    }
}
