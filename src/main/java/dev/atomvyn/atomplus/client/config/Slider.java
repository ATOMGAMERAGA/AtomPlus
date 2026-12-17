package dev.atomvyn.atomplus.client.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Describes a numeric option in config/atomplus.json. Replaces OneConfig's annotation; no menu is built from it. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Slider {
    String title();

    String description() default "";

    float min();

    float max();

    float step() default 0;
}
