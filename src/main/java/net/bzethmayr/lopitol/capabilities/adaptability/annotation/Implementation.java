package net.bzethmayr.lopitol.capabilities.adaptability.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Indicates that a type is a basis for adaptable types {@literal vs.} a direct source or target of adaptations.
 * This marker is equivalent to directly encountering the interface
 * {@link net.bzethmayr.lopitol.capabilities.adaptability.Adaptable Adaptable}
 * in the context of ascending the type hierarchy.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Implementation {
}
