package io.sakura.subseries.core.module;

import io.sakura.subseries.core.SubSeries;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Static description of a module. Read once at registration time. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ModuleInfo {
    String name();

    SubSeries subseries();

    Category category();

    Risk risk() default Risk.LOW;

    String description();

    /** Default key code (GLFW). 0 means unbound. */
    int key() default 0;
}
