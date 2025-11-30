package net.bzethmayr.lopitol.types.meta;

import java.lang.reflect.*;
import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import static java.util.Objects.requireNonNull;
import static net.zethmayr.fungu.core.ExceptionFactory.becauseStaticsOnly;

final class TypeMappingHelper {
    private TypeMappingHelper() {
        throw becauseStaticsOnly();
    }

    // Normalize TypeVariable keys by (declaring generic, name)
    record VarKey(GenericDeclaration declaration, String name) {
        VarKey {
            requireNonNull(declaration);
            requireNonNull(name);
        }

        static VarKey of(TypeVariable<?> tv) {
            return new VarKey(tv.getGenericDeclaration(), tv.getName());
        }
    }

    static Class<?> rawFromType(final ParameterizedType type) {
        return (Class<?>) type.getRawType();
    }

    static Class<?> rawFromType(Type type) {
        return switch (type) {
            case Class<?> c -> c;
            case ParameterizedType pt -> rawFromType(pt);
            case GenericArrayType gat -> {
                Class<?> rawComponent = rawFromType(gat.getGenericComponentType());
                // Create a 0-length array of that component to get its Class object
                yield Array.newInstance(rawComponent, 0).getClass();
            }
            case TypeVariable<?> tv -> {
                // Erasure: first bound or Object if none
                Type[] bounds = tv.getBounds();
                yield rawFromType(bounds.length > 0 ? bounds[0] : Object.class);
            }
            case WildcardType wt -> {
                // Erasure: first upper bound or Object if none
                Type[] bounds = wt.getUpperBounds();
                yield rawFromType(bounds.length > 0 ? bounds[0] : Object.class);
            }
            default -> throw new IllegalArgumentException("Unsupported Type: " + type);
        };
    }

    static Type substituteTypeParameters(final Type type, final Map<VarKey, Type> map) {
        return Resolver.substituteParametersSingle(type, map);
    }

    private interface Resolver<T> extends BiFunction<T, Map<VarKey, Type>, Type> {
        static Type substituteParametersSingle(Type type, Map<VarKey, Type> map) {
            return switch (type) {
                case null -> NULL_TRANSPARENT.apply(null, map);
                case TypeVariable<?> tv -> TYPE_VARIABLE.apply(tv, map);
                case ParameterizedType pt -> PARAMETERIZED.apply(pt, map);
                case WildcardType wc -> WILDCARD.apply(wc, map);
                case GenericArrayType gat -> GENERIC_ARRAY.apply(gat, map);
                default -> DEFAULT_TRANSPARENT.apply(type, map);
            };
        }

        static Type[] substituteParametersMultiple(final Type[] types, Map<VarKey, Type> map) {
            return Stream.of(types)
                    .map(t -> substituteParametersSingle(t, map))
                    .toArray(Type[]::new);
        }

        Resolver<Void> NULL_TRANSPARENT = (x, m) -> null;
        Resolver<TypeVariable<?>> TYPE_VARIABLE = (tv, map) -> map.getOrDefault(VarKey.of(tv), tv);
        Resolver<GenericArrayType> GENERIC_ARRAY = (gat, map) -> {
            Type comp = substituteParametersSingle(gat.getGenericComponentType(), map);
            return (comp instanceof Class<?> c)
                    ? Array.newInstance(c, 0).getClass()
                    : genericArray(comp);
        };
        Resolver<WildcardType> WILDCARD = (wct, map) -> wildcard(
                substituteParametersMultiple(wct.getUpperBounds(), map),
                substituteParametersMultiple(wct.getLowerBounds(), map)
        );
        Resolver<ParameterizedType> PARAMETERIZED = (pmt, map) -> parameterized(
                (Class<?>) pmt.getRawType(),
                substituteParametersSingle(pmt.getOwnerType(), map),
                substituteParametersMultiple(pmt.getActualTypeArguments(), map)
        );
        Resolver<Type> DEFAULT_TRANSPARENT = (type, x) -> type;
    }

    static void addTypeBindings(Class<?> raw, ParameterizedType parameterized, Map<VarKey, Type> map) {
        TypeVariable<?>[] vars = raw.getTypeParameters();
        Type[] args = parameterized.getActualTypeArguments();
        for (int i = 0; i < vars.length; i++) {
            map.put(VarKey.of(vars[i]), substituteTypeParameters(args[i], map));
        }
    }

    // Deterministic hop selection (DFS over interfaces that can reach target; otherwise superclass)
    static Type pickParentHop(Class<?> from, Class<?> target) {
        // Prefer an interface path when target is an interface
        for (Type next : from.getGenericInterfaces()) {
            Class<?> rawNext = rawFromType(next);
            if (target.isAssignableFrom(rawNext)) return next;
        }
        return from.getGenericSuperclass();
    }

    // Small helpers to build reflective types
    static ParameterizedType parameterized(Class<?> raw, Type owner, Type... args) {
        return new ParameterizedType() {
            public Type[] getActualTypeArguments() {
                return args.clone();
            }

            public Type getRawType() {
                return raw;
            }

            public Type getOwnerType() {
                return owner;
            }

            public boolean equals(Object o) {
                if (!(o instanceof ParameterizedType p)) return false;
                return Objects.equals(raw, p.getRawType()) &&
                        Objects.equals(owner, p.getOwnerType()) &&
                        Arrays.equals(args, p.getActualTypeArguments());
            }

            public int hashCode() {
                return Arrays.hashCode(args) ^ Objects.hashCode(owner) ^ Objects.hashCode(raw);
            }

            public String toString() {
                return raw.getTypeName() + "<" + String.join(", ",
                        Arrays.stream(args).map(Type::getTypeName).toList()) + ">";
            }
        };
    }

    static WildcardType wildcard(Type[] uppers, Type[] lowers) {
        return new WildcardType() {
            private static Type[] normalizeUppers(final Type[] uppers) {
                return uppers.length == 0 ? new Type[]{Object.class} : uppers.clone();
            }

            public Type[] getUpperBounds() {
                return normalizeUppers(uppers);
            }

            public Type[] getLowerBounds() {
                return lowers.clone();
            }

            public boolean equals(Object o) {
                if (!(o instanceof WildcardType wt)) return false;
                return Arrays.equals(normalizeUppers(uppers), wt.getUpperBounds()) &&
                        Arrays.equals(lowers, wt.getLowerBounds());
            }

            public int hashCode() {
                return Arrays.hashCode(uppers) ^ Arrays.hashCode(lowers);
            }

            public String toString() {
                if (lowers.length > 0) return "? super " + lowers[0].getTypeName();
                if (uppers.length == 0 || (uppers.length == 1 && uppers[0] == Object.class)) return "?";
                return "? extends " + uppers[0].getTypeName();
            }
        };
    }

    static GenericArrayType genericArray(Type component) {
        return new GenericArrayType() {
            public Type getGenericComponentType() {
                return component;
            }

            public boolean equals(Object o) {
                if (!(o instanceof GenericArrayType gat)) return false;
                return Objects.equals(component, gat.getGenericComponentType());
            }

            public int hashCode() {
                return Objects.hashCode(component);
            }

            public String toString() {
                return component.getTypeName() + "[]";
            }
        };
    }

    private static boolean requiringOneAssignable(final Type left, final Type[] right) {
        for (Type each : right) {
            if (isAssignable(left, each)) return true;
        }
        return false;
    }

    private static boolean typeArgsAssignable(Type[] leftArgs, Type[] rightArgs) {
        if (leftArgs.length != rightArgs.length) return false;

        for (int i = 0; i < leftArgs.length; i++) {
            Type left = leftArgs[i];
            Type right = rightArgs[i];

            if (Objects.equals(left, right)) continue;

            if (left instanceof WildcardType wLeft) {
                // Right must satisfy wildcard bounds
                for (Type ub : wLeft.getUpperBounds()) {
                    if (!isAssignable(ub, right)) return false;
                }
                for (Type lb : wLeft.getLowerBounds()) {
                    if (!isAssignable(right, lb)) return false;
                }
            } else if (right instanceof WildcardType wRight) {
                // Left must satisfy wildcard bounds
                for (Type ub : wRight.getUpperBounds()) {
                    if (!isAssignable(left, ub)) return false;
                }
                for (Type lb : wRight.getLowerBounds()) {
                    if (!isAssignable(lb, left)) return false;
                }
            } else {
                // Fallback: direct assignability
                if (!isAssignable(left, right)) return false;
            }
        }

        return true;
    }

    private static boolean classAssignable(final Class<?> cLeft, final Type right) {
        return switch (right) {
            case Class<?> cRight -> cLeft.isAssignableFrom(cRight);
            case ParameterizedType ptRight -> cLeft.isAssignableFrom(rawFromType(ptRight));
            case GenericArrayType gaRight -> Object.class.equals(cLeft) || cLeft.isArray() &&
                    isAssignable(cLeft.getComponentType(), gaRight.getGenericComponentType());
            case WildcardType wRight -> {
                // For ? extends U, check if U is assignable to left
                for (Type ub : wRight.getUpperBounds()) {
                    if (isAssignable(cLeft, ub)) {
                        yield true;
                    }
                }
                // For ? super L, check if left is assignable to L
                for (Type lb : wRight.getLowerBounds()) {
                    if (isAssignable(lb, cLeft)) {
                        yield true;
                    }
                }
                yield false;
            }
            case TypeVariable<?> tvRight -> requiringOneAssignable(cLeft, tvRight.getBounds());
            default -> false;
        };
    }

    private static boolean parameterizedTypeAssignable(final ParameterizedType ptLeft, final Type right) {
        if (right instanceof ParameterizedType ptRight) {
            if (rawFromType(ptLeft).isAssignableFrom(rawFromType(ptRight))) {
                Type[] leftArgs = ptLeft.getActualTypeArguments();
                Type[] rightArgs = ptRight.getActualTypeArguments();
                return typeArgsAssignable(leftArgs, rightArgs);
            }
        } else if (right instanceof WildcardType wRight) {
            // Handle ? extends ...
            for (Type ub : wRight.getUpperBounds()) {
                if (ub instanceof ParameterizedType ptUb) {
                    if (rawFromType(ptLeft).isAssignableFrom(rawFromType(ptUb))) {
                        if (typeArgsAssignable(ptLeft.getActualTypeArguments(),
                                ptUb.getActualTypeArguments())) {
                            return true;
                        }
                    }
                } else if (ub instanceof Class<?> cUb) {
                    if (rawFromType(ptLeft).isAssignableFrom(cUb)) {
                        // No type args to check on upper bound
                        return true;
                    }
                }
            }
            // Handle ? super ...
            for (Type lb : wRight.getLowerBounds()) {
                if (lb instanceof ParameterizedType ptLb) {
                    if (rawFromType(ptLeft).isAssignableFrom(rawFromType(ptLb))) {
                        if (typeArgsAssignable(ptLb.getActualTypeArguments(), ptLeft.getActualTypeArguments())) {
                            return true;
                        }
                    }
                } else if (lb instanceof Class<?> cLb) {
                    if (cLb.isAssignableFrom(rawFromType(ptLeft))) {
                        return true;
                    }
                }
            }
            return false;

        } else if (right instanceof Class<?> cRight) {
            return rawFromType(ptLeft).isAssignableFrom(cRight);
        }
        return false;
    }

    private static boolean wildcardTypeAssignable(final WildcardType wLeft, final Type right) {
        Type[] upperLeft = wLeft.getUpperBounds();
        Type[] lowerLeft = wLeft.getLowerBounds();

        if (right instanceof WildcardType wRight) {
            Type[] upperRight = wRight.getUpperBounds();
            Type[] lowerRight = wRight.getLowerBounds();
            // Right's uppers must be <= left's uppers
            for (Type ubRight : upperRight) {
                for (Type ubLeft : upperLeft) {
                    if (!isAssignable(ubLeft, ubRight)) {
                        return false;
                    }
                }
            }
            // Left's lowers must be <= right's lowers
            for (Type lbLeft : lowerLeft) {
                for (Type lbRight : lowerRight) {
                    if (!isAssignable(lbRight, lbLeft)) {
                        return false;
                    }
                }
            }
            return true;
        } else {
            // --- Handle ? extends ... ---
            for (Type ubLeft : upperLeft) {
                if (!isAssignable(ubLeft, right)) {
                    return false;
                }
            }
            // --- Handle ? super ... ---
            for (Type lbLeft : lowerLeft) {
                if (lbLeft instanceof Class<?> cLb) {
                    // Raw lower bound: just check raw type assignability
                    if (!cLb.isAssignableFrom(rawFromType(right))) {
                        return false;
                    }
                } else if (lbLeft instanceof ParameterizedType ptLb) {
                    // Parameterized lower bound: check raw type and type args
                    if (!rawFromType(ptLb).isAssignableFrom(rawFromType(right))) {
                        return false;
                    }
                    if (right instanceof ParameterizedType ptRight) {
                        if (!typeArgsAssignable(ptLb.getActualTypeArguments(),
                                ptRight.getActualTypeArguments())) {
                            return false;
                        }
                    } else {
                        // Right is raw but lower bound is parameterized — unsafe
                        return false;
                    }
                } else {
                    // Fallback: delegate to isAssignable
                    if (!isAssignable(right, lbLeft)) {
                        return false;
                    }
                }
            }
            return true;
        }
    }

    static boolean isAssignable(final Type left, final Type right) {
        requireNonNull(right);
        if (Objects.equals(left, right)) {
            return true;
        }
        return switch (left) {
            case Class<?> cLeft -> classAssignable(cLeft, right);
            case ParameterizedType ptLeft -> parameterizedTypeAssignable(ptLeft, right);
            case WildcardType wLeft -> wildcardTypeAssignable(wLeft, right);
            case GenericArrayType gaLeft -> {
                if (right instanceof GenericArrayType gaRight) {
                    yield isAssignable(gaLeft.getGenericComponentType(), gaRight.getGenericComponentType());
                } else if (right instanceof Class<?> cRight && cRight.isArray()) {
                    yield isAssignable(gaLeft.getGenericComponentType(), cRight.getComponentType());
                }
                yield false;
            }
            case TypeVariable<?> tvLeft -> {
                for (Type bound : tvLeft.getBounds()) {
                    if (isAssignable(bound, right)) yield true;
                }
                yield false;
            }
            default -> false;
        };
    }
}
