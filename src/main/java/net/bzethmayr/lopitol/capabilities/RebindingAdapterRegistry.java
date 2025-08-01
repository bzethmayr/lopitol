package net.bzethmayr.lopitol.capabilities;

import net.bzethmayr.lopitol.capabilities.Adaptable.Adaptation;
import net.bzethmayr.lopitol.capabilities.Adaptable.ParameterChecker;
import net.bzethmayr.lopitol.capabilities.Adaptable.ParameterRebinder;

import java.lang.reflect.Type;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.lang.Math.min;
import static java.util.Arrays.stream;
import static net.bzethmayr.lopitol.capabilities.Adaptable.nary;
import static net.zethmayr.fungu.core.ExceptionFactory.becauseIllegal;
import static net.zethmayr.fungu.core.TypeHelper.allows;
import static net.zethmayr.fungu.core.TypeHelper.typeOrDefault;

public class RebindingAdapterRegistry implements AdapterRegistry {

    private final AdapterRegistry wrapped;
    private final ParameterRebinder[] rebinders;

    public RebindingAdapterRegistry(final AdapterRegistry wrapped, final ParameterRebinder... rebinders) {
        this.wrapped = wrapped;
        this.rebinders = rebinders;
    }

    @Override
    public <A extends Adaptable<A>, R> void registerTypeAdaptation(Type source, Type target, Adaptation<A, R> adapts) {
        wrapped.registerTypeAdaptation(source, target, adapts);
    }

    @Override
    public <A extends Adaptable<A>, R> Adaptation<A, R> findTypeAdaptation(Type source, Type target, Object... arguments) {
        final Adaptation<A, R> base = wrapped.findTypeAdaptation(source, target, arguments);

        for (ParameterRebinder step : rebinders) {
            arguments = step.apply(base.getParameterTypes(), arguments);
        }
        final Object[] endArguments = arguments;
        return nary(a -> base.apply(a, endArguments));
    }

    public static ParameterRebinder pureCheck(final ParameterChecker checker) {
        return (t, a) -> {
            checker.accept(t, a);
            return a;
        };
    }

    public static ParameterRebinder rejectExcessArguments() {
        return pureCheck((t, a) -> {
            if (a.length > t.length) {
                final Object[] extraObjects = a;
                throw becauseIllegal("Extra values %s",
                        IntStream.range(t.length, a.length)
                                .mapToObj(i -> extraObjects[i])
                                .map(Object::toString)
                                .collect(Collectors.joining(", "))
                );
            }
        });
    }

    public static ParameterRebinder checkTypes() {
        return pureCheck((t, a) -> {
            final int common = min(t.length, a.length);
            for (int i = 0; i < common; i++) {
                if (!allows(t[i], typeOrDefault(a[i], Void.class))) {
                    throw becauseIllegal("Cannot fulfill %s:%s with %s",
                            i, t[i], a[i]);
                }
            }
        });
    }

    public static ParameterRebinder rejectMissingArguments() {
        return pureCheck((t, a) -> {
            if (a.length < t.length) {
                throw becauseIllegal("Missing parameters %s",
                        stream(t, a.length, t.length)
                                .map(Object::toString)
                                .collect(Collectors.joining(", "))
                );
            }
        });
    }

    public static ParameterRebinder nullFillMissingArguments() {
        return (t, a) -> {
            if (a.length < t.length) {
                return Stream.concat(
                        Stream.of(a),
                        IntStream.range(0, t.length - a.length).mapToObj(x -> null)
                ).toArray();
            }
            return a;
        };
    }
}
