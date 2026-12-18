import org.jspecify.annotations.NullMarked;

/**
 * The interfaces of the primitive maps and sets: eight kinds of map (int or long keys; object, int, long or double
 * values) and two kinds of set, each in a base form and a concurrent form, and the stream types they return: enhanced
 * int, long and double streams that accept a collector, with the collector interfaces. Three exported packages, nothing
 * else. See {@code docs/design/primitive-api-design.md}.
 */
@NullMarked
module org.j4work.collections.api {
    requires transitive org.j4work.function;
    requires static transitive org.jspecify;

    exports org.j4work.collections.primitive.map;
    exports org.j4work.collections.primitive.set;
    exports org.j4work.collections.primitive.stream;
}
