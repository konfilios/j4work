import org.jspecify.annotations.NullMarked;

/**
 * A readable equivalent of {@code java.util.concurrent.ConcurrentHashMap} on the table of the hash map module. It
 * offers nothing the JDK's class does not; it exists to be read, to be tested against the original and to be measured
 * against it. Its published signatures name the types of the hash map module, which is why the requirement is
 * transitive.
 */
@NullMarked
module org.j4work.collections.chm.readable {
    requires static transitive org.jspecify;
    requires transitive org.j4work.collections;

    exports org.j4work.collections.chm.readable;
}
