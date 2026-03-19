package net.bzethmayr.lopitol.declarations;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.*;
import static java.lang.annotation.RetentionPolicy.SOURCE;

/**
 * This functionality should be extracted downwards to libraries.
 * <!--TODO also, this annotation -->
 */
@Retention(SOURCE)
@Target({PACKAGE, TYPE, METHOD})
@StealMe
public @interface StealMe {
}
