package net.bzethmayr.lopitol.capabilities.adaptability;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Adapts {
    Class<?> source() default Adapts.class;
    Class<?> target() default Adapts.class;
    Class<?>[] parameterTypes() default {};
}
