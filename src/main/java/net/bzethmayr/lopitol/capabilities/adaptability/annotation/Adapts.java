package net.bzethmayr.lopitol.capabilities.adaptability.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Methods with this annotation
 * perform adaptations.
 * <p>
 * Type invariance does not allow moving the source up or down in specificity -
 * but for static methods, we can specify an arbitrary source.
 * We can allow underspecifying the target.
 * We can allow overspecifying the parameters.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Adapts {
    /**
     * The source class - inferred by default.
     * For static methods, this is inferred by default based on the type of the first argument.
     * For dynamic methods, this is ignored in favor of the declaring class.
     * Using {@code Adapts} here explicitly calls for inference.
     * @return the source class.
     */
    Class<?> source() default Adapts.class;

    /**
     * The target class - inferred by default based on return type.
     * This can be underspecified {@literal e.g.} to hide the implementation.
     * Using {@code Adapts} here explicitly calls for inference.
     * @return the target class.
     */
    Class<?> target() default Adapts.class;

    /**
     * The parameter types - inferred by default.
     * These can be overspecified if somehow this is called for.
     * Using {@code Adapts} here explicitly calls for inference.
     * @return the parameter types.
     */
    Class<?>[] parameterTypes() default {};
}
