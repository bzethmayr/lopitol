package net.bzethmayr.lopitol.capabilities;

import net.bzethmayr.lopitol.capabilities.Adaptable.Adaptation;
import net.bzethmayr.lopitol.declarations.StealMe;

import java.lang.reflect.Type;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static java.util.Collections.emptyMap;

@StealMe
public class ConcurrentAdapterRegistry implements AdapterRegistry {
    private static final ConcurrentMap<Type, Adaptation<?, ?>> EMPTY_BRANCH = new ConcurrentHashMap<>();
    private final ConcurrentMap<Type, ConcurrentMap<Type, Adaptation<?, ?>>> adapters = new ConcurrentHashMap<>();

    @Override
    public <A extends Adaptable<A>, R> void registerTypeAdaptation(Type source, Type target, Adaptation<A, R> adapts) {
        adapters.computeIfAbsent(source, k -> new ConcurrentHashMap<>())
                .put(target, adapts);
    }

    @Override
    public <A extends Adaptable<A>, R> Adaptation<A, R> findTypeAdaptation(Type source, Type target, final Object... arguments) {
        return (Adaptation<A, R>) adapters.getOrDefault(source, EMPTY_BRANCH)
                .getOrDefault(target, null);
    }
}
