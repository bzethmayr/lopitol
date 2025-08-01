package net.bzethmayr.lopitol.capabilities;

import net.bzethmayr.lopitol.capabilities.Adaptable.Adaptation;
import net.bzethmayr.lopitol.capabilities.Adaptable.BoundAdaptation;
import net.bzethmayr.lopitol.declarations.StealMe;
import net.bzethmayr.lopitol.types.meta.TypeToken;

import java.lang.reflect.Type;
import java.util.Optional;

import static net.bzethmayr.lopitol.capabilities.Adaptable.nary;

@StealMe
public interface AdapterRegistry {

    <A extends Adaptable<A>, R> void registerTypeAdaptation(
            final Type source, final Type target, final Adaptation<A, R> adapts
    );

    default <A extends Adaptable<A>, R> void registerAdaptation(
            final TypeToken<A> source, final TypeToken<R> target, final Adaptation<A, R> adapts) {
        registerTypeAdaptation(source.getType(), target.getType(), adapts);
    }

    default <A extends Adaptable<A>, R> void registerAdaptation(
            final Class<A> source, final TypeToken<R> target, final Adaptation<A, R> adapts) {
        registerTypeAdaptation(source, target.getType(), adapts);
    }

    default <A extends Adaptable<A>, R> void registerAdaptation(
            final TypeToken<A> source, final Class<R> target, final Adaptation<A, R> adapts) {
        registerTypeAdaptation(source.getType(), target, adapts);
    }

    default <A extends Adaptable<A>, R> void registerAdaptation(
            final Class<A> source, final Class<R> target, final Adaptation<A, R> adapts) {
        registerTypeAdaptation(source, target, adapts);
    }

    default <A extends Adaptable<A>, R> void registerAdaptation(
            final TypeToken<A> source, final TypeToken<R> target, final BoundAdaptation<A, R> adapts) {
        registerTypeAdaptation(source.getType(), target.getType(), nary(adapts));
    }

    default <A extends Adaptable<A>, R> void registerAdaptation(
            final Class<A> source, final TypeToken<R> target, final BoundAdaptation<A, R> adapts) {
        registerTypeAdaptation(source, target.getType(), nary(adapts));
    }

    default <A extends Adaptable<A>, R> void registerAdaptation(
            final TypeToken<A> source, final Class<R> target, final BoundAdaptation<A, R> adapts) {
        registerTypeAdaptation(source.getType(), target, nary(adapts));
    }

    default <A extends Adaptable<A>, R> void registerAdaptation(
            final Class<A> source, final Class<R> target, final BoundAdaptation<A, R> adapts) {
        registerTypeAdaptation(source, target, nary(adapts));
    }


    <A extends Adaptable<A>, R> Adaptation<A, R> findTypeAdaptation(
            final Type source, final Type  target, final Object... arguments);

    default <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(
            final TypeToken<A> source, final TypeToken<R> target, final Object... arguments
    ) {
        return findTypeAdaptation(source.getType(), target.getType(), arguments);
    }

    default <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(
            final Class<A> source, final TypeToken<R> target, final Object... arguments
    ) {
        return findTypeAdaptation(source, target.getType(), arguments);
    }

    default <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(
            final TypeToken<A> source, final Class<R> target, final Object... arguments
    ) {
        return findTypeAdaptation(source.getType(), target, arguments);
    }

    default <A extends Adaptable<A>, R> Adaptation<A, R> findAdaptation(
            final Class<A> source, final Class<R> target, final Object... arguments
    ) {
        return findTypeAdaptation(source, target, arguments);
    }

    static <A extends Adaptable<A>, R> R adaptRegistered(
            A source, final AdapterRegistry registry, final TypeToken<R> target, final Object... arguments
    ) {
        return Optional.of(registry)
                .map(r -> (Adaptation<A, R>) r.findAdaptation(source.getClass(), target, arguments))
                .map(a -> a.apply(source, arguments))
                .orElse(null);
    }

    static <A extends Adaptable<A>, R> R adaptRegistered(
            A source, final AdapterRegistry registry, final Class<R> target, final Object... arguments
    ) {
        return Optional.of(registry)
                .map(r -> (Adaptation<A, R>) r.findAdaptation(source.getClass(), target, arguments))
                .map(a -> a.apply(source, arguments))
                .orElse(null);
    }
}
