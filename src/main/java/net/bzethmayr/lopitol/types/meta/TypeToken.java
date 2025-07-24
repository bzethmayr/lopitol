package net.bzethmayr.lopitol.types.meta;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

import static net.zethmayr.fungu.core.ExceptionFactory.becauseIllegal;
import static net.zethmayr.fungu.core.SuppressionConstants.CHECK_ASSURED;

@FunctionalInterface
public interface TypeToken<T> {

    Type getType();

    @SuppressWarnings(CHECK_ASSURED)
    static <T> Class<T> reifiableFromToken(final TypeToken<T>  token) {
        final Type captured = token.getType();
        return captured instanceof Class<?>
                ? (Class<T>) captured
                : (Class<T>) ((ParameterizedType) captured).getRawType();
    }

    abstract class TypeReference<T> implements TypeToken<T> {
        private final Type captured;

        protected TypeReference() {
            final Type supertype = getClass().getGenericSuperclass();
            if (supertype == null) {
                throw becauseIllegal("This implementation can't deal with primitives");
            } else if (supertype instanceof Class) {
                throw becauseIllegal("No generic arrays");
            }
            captured = ((ParameterizedType) supertype).getActualTypeArguments()[0];
        }

        public static <T> TypeToken<T> tokenFrom(final TypeReference<T> reference) {
            return reference;
        }

        @Override
        public Type getType() {
            return captured;
        }
    }
}
