package org.j4work.collections.chm.internal.table;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Internal — not API.
 *
 * <p>A contract clause of a method that the nullness checker of the build reads, in the syntax of the JetBrains
 * annotation of the same name, for example {@code "null -> true"}. It exists so that the library needs no annotation
 * library for the one contract it states.
 */
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.METHOD)
public @interface Contract {
    /**
     * The contract clause, for example {@code "null -> true"}.
     *
     * @return the clause
     */
    String value();
}
