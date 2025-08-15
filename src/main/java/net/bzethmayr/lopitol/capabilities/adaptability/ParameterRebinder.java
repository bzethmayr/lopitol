package net.bzethmayr.lopitol.capabilities.adaptability;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.Adaptation;
import net.bzethmayr.lopitol.declarations.StealMe;
import net.zethmayr.fungu.core.declarations.ReuseResults;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.lang.Math.min;
import static java.util.Arrays.stream;
import static java.util.Collections.unmodifiableMap;
import static net.bzethmayr.lopitol.capabilities.adaptability.Adaptable.hasArgs;
import static net.zethmayr.fungu.CoalescenceHelper.defaultUnless;
import static net.zethmayr.fungu.core.ExceptionFactory.becauseIllegal;
import static net.zethmayr.fungu.core.TypeHelper.allows;
import static net.zethmayr.fungu.core.TypeHelper.typeOrDefault;

/**
 * Functional type of parameter binders in general.
 * <p>
 * Factory methods provide various implementations.
 */
@FunctionalInterface
public interface ParameterRebinder extends BiFunction<Class<?>[],Object[],Object[]> {
    /*
     * This is, indeed, the only class in this package that IDEA shows as having any branches in the coverage report,
     * because it is indeed the only class that has any explicit branching.
     * You can stop restarting the IDE now.
     */

    String EXTRA_VALUES_F1 = "Extra values: %s";
    String TYPE_MISMATCH_F3 = "Cannot fulfill %s:%s with %s";
    String MISSING_VALUES_F1 = "Missing values for %s";
    String JOINS = ", ";
    String MISSING_A_VALUE_F2 = "Missing value for %s:%s";

    /**
     * A predicate-style guard over rebinding context,
     * returning true on failure.
     * <p>
     * Note that, if {@code filter} took bi-predicates,
     * implementations would generally have opposite the expected behavior there,
     * and would want to be {@code negate}d.
     */
    @StealMe // want to look at fork predicates
    @FunctionalInterface
    interface ParameterPredicate extends BiPredicate<Class<?>[],Object[]> {
    }

    /**
     * Internal rebinding implementation.
     * The rules here are:<ul>
     * <li>Rebinders can do anything they want to the arguments including changing the size.</li>
     * <li>If any returns null, rebinding stops and null is returned.</li>
     * <li>They don't change the types.</li>
     * <!-- If they do change the types, only later rebindings will see the changes. -->
     * </ul>
     * This does not necessarily complete the arguments relative to the types,
     * although that is a possible outcome.
     * @param parameterTypes the expected types
     * @param arguments the actual arguments
     * @param rebinders any changes to make
     * @return arguments after rebinding.
     */
    private static Object[] rebind(
            final Class<?>[] parameterTypes, Object[] arguments, final ParameterRebinder[] rebinders
    ) {
        for (ParameterRebinder step : rebinders) {
            arguments = step.apply(parameterTypes, arguments);
            if (null == arguments) {
                return null;
            }
        }
        return arguments;
    }

    /**
     * Returns an adaptable wrapper that provides custom late rebinding for a specific adaptation.
     * @param base the adaptation to bind arguments for.
     * @param rebinders ways to bind arguments.
     * @return an adaptation with rebinding as around advice.
     * @param <S> the adaptable type.
     * @param <T> the target type.
     */
    static <S extends Adaptable<S>, T> Adaptation<S, T> rebinds(
            final Adaptation<S, T> base, ParameterRebinder... rebinders
    ) {
        if (base == null) return Adaptable.noArgs(x -> null);

        final Class<?>[] typeSafety = base.getParameterTypes();
        return hasArgs(
                (s, a) -> {
                    Object[] rebound = rebind(typeSafety, a, rebinders);
                    return null == rebound
                            ? null
                            : base.apply(s, rebound);
                },
                typeSafety
        );
    }

    /**
     * Returns a check that fails silently when the fail condition is met.
     * @param failCondition the fail condition.
     * @return a check that short-circuits to null on failure.
     */
    static ParameterRebinder shortCircuitCheck(final ParameterPredicate failCondition) {
        return (t, a) ->
                failCondition.test(t, a) ? null : a;
    }

    /**
     * A consumer-style guard over rebinding context,
     * that either throws or does nothing.
     */
    @FunctionalInterface
    interface ThrowingCheck extends BiConsumer<Class<?>[],Object[]> {
    }

    /**
     * Returns a check that either fails loudly or does nothing.
     * @param throwsInternally a consumer-style check.
     * @return a check that throws on failure.
     */
    static ParameterRebinder throwingCheck(final ThrowingCheck throwsInternally) {
        return (t, a) -> {
            throwsInternally.accept(t, a);
            return a;
        };
    }

    /**
     * Adapts a short-circuiting check into a throwing check.
     * @param shortingCheck the short-circuiting check.
     * @param reporter an error reporter, receiving the types and arguments and returning an exception.
     * @return a check that throws on failure.
     */
    static ParameterRebinder throwingCheck(
            final ParameterRebinder shortingCheck, final BiFunction<Class<?>[], Object[], IllegalArgumentException> reporter
    ) {
        return (t, a) -> Optional.of(shortingCheck)
                .map(c -> c.apply(t, a))
                .orElseThrow(() -> reporter.apply(t, a));
    }

    /**
     * Returns a non-mutative rebinder that
     * will return null
     * if too many arguments are provided.
     * @return an excess argument check.
     */
    static ParameterRebinder silenceExcessArguments() {
        return shortCircuitCheck((t, a) -> a.length > t.length);
    }

    /**
     * Returns a non-mutative rebinder that
     * will throw {@link IllegalArgumentException}
     * if too many arguments are provided.
     * @return an excess argument check.
     */
    static ParameterRebinder rejectExcessArguments() {
        return throwingCheck(
                silenceExcessArguments(),
                (t, a) -> becauseIllegal(EXTRA_VALUES_F1,
                        Arrays.stream(a, t.length, a.length)
                                .map(s -> defaultUnless("null", s))
                                .map(Object::toString)
                                .collect(Collectors.joining(JOINS))
                )
        );
    }

    /**
     * Returns a non-mutative rebinder that
     * will return null
     * if argument types are not compatible with the declared parameter types.
     * @return a type check.
     */
    static ParameterRebinder silentlyCheckTypes() {
        return shortCircuitCheck((t, a) -> findTypeMismatch(t, a).isPresent());
    }

    /**
     * Finds up to 1
     * mismatch between types and arguments.
     * @param types the expected types.
     * @param arguments the actual arguments.
     * @return a mismatch position, or empty.
     */
    private static OptionalInt findTypeMismatch(final Class<?>[] types, final Object[] arguments) {
        return IntStream.range(0, min(types.length, arguments.length))
                .filter(i -> !allows(types[i], typeOrDefault(arguments[i], types[i])))
                .findAny();
    }

    /**
     * Returns a non-mutative rebinder that
     * will throw {@link IllegalArgumentException}
     * if argument types are not compatible with the declared parameter types.
     * @return a type check.
     */
    static ParameterRebinder loudlyCheckTypes() {
        return throwingCheck((t, a) -> findTypeMismatch(t, a)
                .ifPresent(i -> {
                    throw becauseIllegal(TYPE_MISMATCH_F3,
                            i, t[i], a[i]);
                }));
    }

    /**
     * Returns a non-mutative reminder that
     * will return null
     * if not enough arguments are provided.
     * @return a missing arguments check
     */
    static ParameterRebinder silenceMissingArguments() {
        return shortCircuitCheck((t, a) -> a.length < t.length);
    }

    /**
     * Returns a non-mutative reminder that
     * will throw {@link IllegalArgumentException}
     * if not enough arguments are provided.
     * @return a missing arguments check.
     */
    static ParameterRebinder rejectMissingArguments() {
        return throwingCheck(
                silenceMissingArguments(),
                (t, a) -> becauseIllegal(MISSING_VALUES_F1,
                        stream(t, a.length, t.length)
                                .map(Class::toString)
                                .collect(Collectors.joining(JOINS))
                )
        );
    }

    /**
     * Finds up to 1
     * null argument.
     * @param types ignored.
     * @param arguments the arguments provided.
     * @return a mismatch position, or empty.
     */
    private static OptionalInt findNullArgument(final Class<?>[] types, final Object[] arguments) {
        return IntStream.range(0, arguments.length)
                .filter(i -> null == arguments[i])
                .findAny();
    }

    /**
     * Returns a rebinder that
     * silently
     * rejects any null arguments.
     * @return a null-rejecting rebinder
     */
    static ParameterRebinder silenceNullArguments() {
        return shortCircuitCheck((t, a) -> findNullArgument(t, a).isPresent());
    }

    /**
     * Returns a rebinder that
     * loudly
     * rejects any null arguments.
     * @return a null-rejecting rebinder
     */
    static ParameterRebinder rejectNullArguments() {
        return throwingCheck((t, a) -> findNullArgument(t, a)
                .ifPresent(i -> {
                    throw becauseIllegal(MISSING_A_VALUE_F2,
                            i, t[i]);
                }));
    }

    /**
     * Returns a rebinder that
     * fills any missing arguments with nulls.
     * @return a null-filling rebinder
     */
    static ParameterRebinder nullFillMissingArguments() {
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

    /**
     * A context where there is only one value per class.
     */
    interface ClassContext {
        <R> void setIntoContext(final Class<R> keyClass, final R instance);
        Map<Class<?>, Object> getContextAsMap();
    }

    /**
     * A context where there is only one value per class.
     * @return a context
     */
    @ReuseResults
    static ClassContext simpleContext(final Supplier<Map<Class<?>, Object>> ctor) {
        final Map<Class<?>, Object> enclosed = ctor.get();

        return new ClassContext() {
            @Override
            public <R> void setIntoContext(Class<R> keyClass, R instance) {
                enclosed.put(keyClass, instance);
            }

            @Override
            public Map<Class<?>, Object> getContextAsMap() {
                return unmodifiableMap(enclosed);
            }
        };
    }

    /**
     * Returns a parameter rebinder that
     * attempts to fill in any missing arguments from a context.
     * <p>
     * This implicitly performs type-checking but will silently drop irrelevant types,
     * and should usually be combined with rejection of null arguments.
     *
     * @param context a context.
     * @return a context-applying rebinder
     */
    static ParameterRebinder bindFromContextClasses(final ClassContext context) {
        return (t, a) -> {
            if (a.length < t.length) {
                final Map<Class<?>, Object> contextValues = context.getContextAsMap();
                // determine positions to fill
                final Map<Class<?>, List<Integer>> pendingArguments = new HashMap<>();
                final Object[] bound = new Object[t.length];
                IntStream.range(0, t.length).forEach(x ->
                        pendingArguments.computeIfAbsent(t[x], k -> new LinkedList<>())
                                .add(x)
                );
                // place existing arguments
                for (final Object arg : a) {
                    if (arg != null) {
                        List<Integer> positions = pendingArguments.get(arg.getClass());
                        if (positions != null) {
                            bound[positions.removeFirst()] = arg;

                            if (positions.isEmpty()) {
                                pendingArguments.remove(arg.getClass());
                            }
                        }
                    }
                }
                // place context arguments
                pendingArguments.forEach((k, p) -> {
                    final Object value = contextValues.get(k);
                    bound[p.removeFirst()] = value;
                });
                return bound;
            }
            return a;
        };
    }
}
