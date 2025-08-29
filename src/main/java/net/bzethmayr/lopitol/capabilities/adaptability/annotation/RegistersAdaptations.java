package net.bzethmayr.lopitol.capabilities.adaptability.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Methods with this annotation
 * will register relevant adaptations
 * when provided with the adapter registry
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RegistersAdaptations {
}
