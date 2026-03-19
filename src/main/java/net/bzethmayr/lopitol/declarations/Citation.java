package net.bzethmayr.lopitol.declarations;

import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.*;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Retention(RUNTIME)
@Target({PACKAGE, TYPE, METHOD})
@Repeatable(Citations.class)
public @interface Citation {
    String title() default "45 CFR 170";
    String value() default " et. al.";
    CitedBecause reason() default CitedBecause.AS_PER;
}
