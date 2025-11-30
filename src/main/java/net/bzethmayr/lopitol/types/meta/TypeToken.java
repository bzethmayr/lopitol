package net.bzethmayr.lopitol.types.meta;

import net.bzethmayr.lopitol.types.meta.TypeMappingHelper.VarKey;

import java.lang.reflect.*;
import java.util.HashMap;
import java.util.Map;

import static net.bzethmayr.lopitol.types.meta.TypeMappingHelper.*;
import static net.bzethmayr.lopitol.types.meta.TypeMappingHelper.substituteTypeParameters;
import static net.zethmayr.fungu.core.ExceptionFactory.becauseIllegal;
import static net.zethmayr.fungu.core.SuppressionConstants.CHECK_ASSURED;

/**
 * Describes "super" type tokens.
 * Semantically similar to Guava's {@code TypeCapture} class,
 * or Jackson's {@code TypeReference},
 * exposing {@link #getType()}.
 * If not using either of those, there is a minimal implementation included.
 *
 * @param <T> the captured type
 */
@FunctionalInterface
public interface TypeToken<T> {

    /**
     * Returns the captured type.
     * @return the captured type {@code <T>}.
     */
    Type getType();

    /**
     * Gets the instance class for a token.
     * @param token a token
     * @return an instance class
     * @param <T> the token type
     */
    @SuppressWarnings(CHECK_ASSURED)
    static <T> Class<T> reifiableFromToken(final TypeToken<T>  token) {
        final Type captured = token.getType();
        return (Class<T>) TypeMappingHelper.rawFromType(captured);
    }

    /**
     * Returns a reference to a runtime type.
     * @param erased a runtime type.
     * @return a type token
     * @param <T> the runtime (erased) type
     */
    static <T> TypeToken<T> from(final Class<T> erased) {
        return () -> erased;
    }

    /**
     * Returns a reference to an arbitrary type.
     * @param blank a Type instance
     * @return a type token
     * @param <T> the type represented
     */
    static <T> TypeToken<T> from(final Type blank) {
        return () -> blank;
    }

    /**
     * Returns true if the type of this reference could be assigned
     * from the type of the candidate reference.
     * @param other a candidate reference
     * @return true if assignable, else false
     */
    default boolean isAssignableFrom(TypeToken<?> other) {
        return isAssignable(this.getType(), other.getType());
    }

    /**
     * A minimal implementation of {@link TypeToken}.
     * Instantiate an anonymous subclass to capture the generic type.
     * @param <T> the capture type
     */
    abstract class TypeReference<T> implements TypeToken<T> {
        private final Type captured;

        /**
         * Creates a new reference, capturing the generic type.
         */
        protected TypeReference() {
            final Type supertype = getClass().getGenericSuperclass();
            if (supertype instanceof Class) {
                throw becauseIllegal("You need to supply type parameters - no generic arrays");
            }
            /*
             * Regardless of the complexity or simplicity of the type captured,
             * the only type parameter of this instance is <T> at 0.
             */
            captured = ((ParameterizedType) supertype).getActualTypeArguments()[0];
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public Type getType() {
            return captured;
        }
    }

    default <U> TypeToken<? super T> asSupertype(Class<U> supertype) {
        Class<?> raw = reifiableFromToken(this);
        if (!supertype.isAssignableFrom(raw)) {
            throw new IllegalArgumentException(supertype + " is not a supertype of " + raw);
        }

        final Map<VarKey, Type> map = new HashMap<>();
        Type current = this.getType();

        // Seed from starting token
        if (current instanceof ParameterizedType ptStart) {
            addTypeBindings(raw, ptStart, map);
        }

        // Climb; at each hop, rebind the map to the hop's declaration
        while (!raw.equals(supertype)) {
            Type next = pickParentHop(raw, supertype);
            if (next == null) break; // hit Object, defensive

            if (next instanceof ParameterizedType ptHop) {
                Class<?> nextRaw = (Class<?>) ptHop.getRawType();
                addTypeBindings(nextRaw, ptHop, map);
                raw = nextRaw;
                current = ptHop;
            } else {
                // raw hop (no generics)
                raw = (Class<?>) next;
                current = next;
            }
        }

        // Apply substitutions to the final view
        Type resolved = substituteTypeParameters(current, map);
        return TypeToken.from(resolved);
    }
}
