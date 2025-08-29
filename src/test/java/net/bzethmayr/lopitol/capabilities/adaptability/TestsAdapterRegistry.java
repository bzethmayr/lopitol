package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.Adaptation;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.registry.ListsAdapterRegistry;
import net.bzethmayr.lopitol.types.meta.TypeToken;
import org.hamcrest.Matcher;

import java.lang.reflect.Type;
import java.util.Set;

import static net.zethmayr.fungu.test.MatcherFactory.has;
import static net.zethmayr.fungu.test.MatcherFactory.hasNull;
import static org.hamcrest.Matchers.instanceOf;

public interface TestsAdapterRegistry extends TestsAdaptable {

    default <S extends Adaptable<S>, T> Matcher<AdapterRegistry<?>> hasAdaptation(
            final TypeToken<S> source, final TypeToken<T> target
    ) {
        return hasAdaptation(source, target, instanceOf(Adaptation.class));
    }

    default <S extends Adaptable<S>, T> Matcher<AdapterRegistry<?>> hasAdaptation(
            final Class<S> source, final TypeToken<T> target
    ) {
        return hasAdaptation(source, target, instanceOf(Adaptation.class));
    }

    default <S extends Adaptable<S>, T> Matcher<AdapterRegistry<?>> hasAdaptation(
            final TypeToken<S> source, final Class<T> target
    ) {
        return hasAdaptation(source, target, instanceOf(Adaptation.class));
    }

    default <S extends Adaptable<S>, T> Matcher<AdapterRegistry<?>> hasAdaptation(
            final Class<S> source, final Class<T> target
    ) {
        return hasAdaptation(source, target, instanceOf(Adaptation.class));
    }

    default <S extends Adaptable<S>, T> Matcher<AdapterRegistry<?>> hasAdaptation(
            final TypeToken<S> source, final TypeToken<T> target, final Matcher<Adaptation<S, T>> expectation
    ) {
        return has(r -> r.findAdaptation(source, target), expectation);
    }

    default <S extends Adaptable<S>, T> Matcher<AdapterRegistry<?>> hasAdaptation(
            final Class<S> source, final TypeToken<T> target, final Matcher<Adaptation<S, T>> expectation
    ) {
        return has(r -> r.findAdaptation(source, target), expectation);
    }

    default <S extends Adaptable<S>, T> Matcher<AdapterRegistry<?>> hasAdaptation(
            final TypeToken<S> source, final Class<T> target, final Matcher<Adaptation<S, T>> expectation
    ) {
        return has(r -> r.findAdaptation(source, target), expectation);
    }

    default <S extends Adaptable<S>, T> Matcher<AdapterRegistry<?>> hasAdaptation(
            final Class<S> source, final Class<T> target, final Matcher<Adaptation<S, T>> expectation
    ) {
        return has(r -> r.findAdaptation(source, target), expectation);
    }

    default <S extends Adaptable<S>, T> Matcher<AdapterRegistry<?>> hasNoAdaptation(
            final TypeToken<S> source, final TypeToken<T> target
    ) {
        return hasNull(r -> r.findAdaptation(source, target));
    }

    default <S extends Adaptable<S>, T> Matcher<AdapterRegistry<?>> hasNoAdaptation(
            final Class<S> source, final TypeToken<T> target
    ) {
        return hasNull(r -> r.findAdaptation(source, target));
    }

    default <S extends Adaptable<S>, T> Matcher<AdapterRegistry<?>> hasNoAdaptation(
            final TypeToken<S> source, final Class<T> target
    ) {
        return hasNull(r -> r.findAdaptation(source, target));
    }

    default <S extends Adaptable<S>, T> Matcher<AdapterRegistry<?>> hasNoAdaptation(
            final Class<S> source, final Class<T> target
    ) {
        return hasNull(r -> r.findAdaptation(source, target));
    }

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
