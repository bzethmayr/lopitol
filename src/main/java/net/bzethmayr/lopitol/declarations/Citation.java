package net.bzethmayr.lopitol.declarations;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.*;
import static java.lang.annotation.RetentionPolicy.SOURCE;

@Retention(SOURCE)
@Target({PACKAGE, TYPE, METHOD})
public @interface Citation {
    String title() default "45 CFR 170";
    String[] value() default "et. al.";
}
