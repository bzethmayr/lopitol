package net.bzethmayr.lopitol.capabilities.adaptability;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotates a method as an adapter.
 * <p>
 * Type invariance does not allow moving the source up or down in specificity.
 * Type invariance can allow underspecifying the target.
 * Type invariance can allow overspecifying the parameters.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Adapts {
    Class<?> source() default Adapts.class;
    Class<?> target() default Adapts.class;
    Class<?>[] parameterTypes() default {};
}
