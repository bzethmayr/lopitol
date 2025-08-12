package net.bzethmayr.lopitol.types.meta;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

import static net.zethmayr.fungu.core.ExceptionFactory.becauseIllegal;
import static net.zethmayr.fungu.core.SuppressionConstants.CHECK_ASSURED;
import static net.zethmayr.fungu.core.SuppressionConstants.SPECIFICATION;

/**
 * Describes "super" type tokens.
 * Semantically similar to Guava's {@code TypeCapture} class,
 * or Jackson's {@code TypeReference}.
 * If not using either of those, there is a minimal implementation included.
 * {@link #getType()}.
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
        return captured instanceof Class<?>
                ? (Class<T>) captured
                : (Class<T>) ((ParameterizedType) captured).getRawType();
    }

    static <T> TypeToken<T> from(final Class<T> erased) {
        return () -> erased;
    }

    static <T> TypeToken<T> from(final Type specific) {
        return () -> specific;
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
}
