package net.bzethmayr.lopitol.types.meta;

import java.lang.reflect.*;
import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import static java.util.Objects.requireNonNull;

final class TypeMappingHelper {
    // Normalize TypeVariable keys by (declaring generic, name)
    record VarKey(GenericDeclaration decl, String name) {
        VarKey {
            requireNonNull(decl);
            requireNonNull(name);
        }
        static VarKey of(TypeVariable<?> tv) {
            return new VarKey(tv.getGenericDeclaration(), tv.getName());
        }
    }

    static Class<?> rawFromType(final Type type) {
        return type instanceof Class<?> c
                ? c
                : (Class<?>) ((ParameterizedType) type).getRawType();
    }

    static Type substituteTypeParameters(Type type, Map<VarKey, Type> map) {
        return switch (type) {
            case null -> Resolver.NULL_TRANSPARENT.apply(null, map);
            case TypeVariable<?> tv -> Resolver.TYPE_VARIABLE.apply(tv, map);
            case ParameterizedType pt -> Resolver.PARAMETERIZED.apply(pt, map);
            case WildcardType wc -> Resolver.WILDCARD.apply(wc, map);
            case GenericArrayType gat -> Resolver.GENERIC_ARRAY.apply(gat, map);
            default -> Resolver.DEFAULT_TRANSPARENT.apply(type, map);
        };
    }

    private interface Resolver<T> extends BiFunction<T, Map<VarKey, Type>, Type> {
        Resolver<Void> NULL_TRANSPARENT = (x, m) -> null;
        Resolver<TypeVariable<?>> TYPE_VARIABLE = (tv, map) -> map.getOrDefault(VarKey.of(tv), tv);
        Resolver<GenericArrayType> GENERIC_ARRAY = (gat, map) -> {
            Type comp = substituteTypeParameters(gat.getGenericComponentType(), map);
            return (comp instanceof Class<?> c)
                    ? Array.newInstance(c, 0).getClass()
                    : genericArray(comp);
        };
        Resolver<WildcardType> WILDCARD = (wct, map) -> wildcard(
                Stream.of(wct.getUpperBounds())
                        .map(a -> substituteTypeParameters(a, map))
                        .toArray(Type[]::new),
                Stream.of(wct.getLowerBounds())
                        .map(a -> substituteTypeParameters(a, map))
                        .toArray(Type[]::new)
        );
        Resolver<ParameterizedType> PARAMETERIZED = (pmt, map) -> parameterized(
                (Class<?>) pmt.getRawType(),
                substituteTypeParameters(pmt.getOwnerType(), map),
                Stream.of(pmt.getActualTypeArguments())
                        .map(a -> substituteTypeParameters(a, map))
                        .toArray(Type[]::new)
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
            public Type[] getActualTypeArguments() { return args.clone(); }
            public Type getRawType() { return raw; }
            public Type getOwnerType() { return owner; }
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
            public Type[] getUpperBounds() { return uppers.length == 0 ? new Type[]{Object.class} : uppers.clone(); }
            public Type[] getLowerBounds() { return lowers.clone(); }
            public boolean equals(Object o) {
                if (!(o instanceof WildcardType wt)) return false;
                return Arrays.equals(uppers, wt.getUpperBounds()) &&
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

    private static final int GAT_CLASS_HASHCODE = Objects.hashCode(GenericArrayType.class);

    static GenericArrayType genericArray(Type component) {
        return new GenericArrayType() {
            public Type getGenericComponentType() { return component; }
            public boolean equals(Object o) {
                if (!(o instanceof GenericArrayType gat)) return false;
                return Objects.equals(component, gat.getGenericComponentType());
            }
            public int hashCode() {
                return GAT_CLASS_HASHCODE ^ Objects.hashCode(component);
            }
            public String toString() { return component.getTypeName() + "[]"; }
        };
    }

    // A helper method for comparing the types - WARNING LLM
    static boolean isAssignable(Type type1, Type type2) {
        // Implement the complex logic for generic type assignability
        // This is a simplified check. A robust solution is complex.
        if (Objects.equals(type1, type2)) {
            return true;
        }

        if (type1 instanceof ParameterizedType && type2 instanceof ParameterizedType) {
            ParameterizedType pt1 = (ParameterizedType) type1;
            ParameterizedType pt2 = (ParameterizedType) type2;

            if (((Class<?>)pt1.getRawType()).isAssignableFrom((Class<?>)pt2.getRawType())) {
                // Check if the generic arguments are assignable
                Type[] args1 = pt1.getActualTypeArguments();
                Type[] args2 = pt2.getActualTypeArguments();
                if (args1.length == args2.length) {
                    for (int i = 0; i < args1.length; i++) {
                        if (!isAssignable(args1[i], args2[i])) {
                            return false;
                        }
                    }
                    return true;
                }
            }
        } else if (type1 instanceof Class && type2 instanceof Class) {
            return ((Class<?>) type1).isAssignableFrom((Class<?>) type2);
        }

        return false;
    }
}
