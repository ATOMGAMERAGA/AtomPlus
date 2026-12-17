package dev.atomvyn.atomplus.client.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Describes an on/off option in config/atomplus.json. Replaces OneConfig's annotation; no menu is built from it. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Switch {
    String title();

    String description() default "";
}
