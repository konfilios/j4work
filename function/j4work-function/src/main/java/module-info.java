import org.jspecify.annotations.NullMarked;

/**
 * The two-argument functional interfaces the JDK lacks, over a primitive key and a value; one exported package, nothing
 * else. See {@code docs/design/primitive-api-design.md}.
 */
@NullMarked
module org.j4work.function {
    requires static transitive org.jspecify;

    exports org.j4work.function;
}
