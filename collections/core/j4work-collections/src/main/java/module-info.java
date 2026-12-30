import org.jspecify.annotations.NullMarked;

/**
 * Concurrent hash maps and sets, among them a readable rewrite of the JDK's {@code ConcurrentHashMap}, and concurrent
 * sorted sets and maps with {@code int} and {@code long} keys.
 *
 * <p>Eight packages are API, six of the hash collections and two of the skip lists: {@code org.j4work.collections.chm}
 * (one type, {@code TablePolicy}: the variation points a table is built with, passed to a constructor of the map, the
 * set or a primitive collection),
 * {@code chm.generic.map} (the map {@code ViewlessConcurrentHashMap},
 * the key set view {@code ConcurrentHashMapKeySetView}, and the abstract bases of the maps),
 * {@code chm.generic.set} (the set and its abstract base), {@code chm.primitive.map} (the eight primitive-keyed maps,
 * {@code int} and {@code long} keys by object, {@code int}, {@code long} and {@code double} values, all generated, and
 * their abstract bases), {@code chm.primitive} (one class, {@code PrimitiveCollectors}: the collectors that gather a
 * stream into a primitive set or map) and {@code chm.primitive.set} (the two primitive sets,
 * {@code IntConcurrentHashSet} and {@code LongConcurrentHashSet}, generated, and their abstract bases). The
 * abstract bases are public in their
 * packages so that the collections of this library, which live in several packages and modules, can extend them: a
 * subclass adds the methods of one collection interface by calling their protected operations. Subclassing them is
 * allowed and is at the subclasser's own risk; their protected members are outside the stability promise. Each package
 * that holds bases also holds a package-private table class between the bases and the core table class, so that no
 * published class extends a class of a package the module does not export. The callbacks of the primitive maps, such
 * as {@code IntObjectConsumer}, come from the {@code j4work-function} module, those of the sets are the
 * JDK's. The primitive maps and sets implement the interfaces of the {@code j4work-collections-api} module
 * ({@code ConcurrentIntObjectMap}, {@code ConcurrentLongSet} and the others). The classes the collections are built
 * on are not API: the table class, its nodes and its traverser are in
 * {@code chm.internal.table}, and the machinery they are assembled from (bins, collection algorithms, and the key
 * nodes and key iterators the primitive maps and sets share) is in the other packages below {@code chm.internal}. The
 * packages below {@code chm.internal} are public so the parts can see each other across packages, but they are not
 * exported. A consumer that puts the jar on the
 * class path instead of the module path bypasses the exports and can reach them; nothing there is supported.
 *
 * <p>The two skip list packages hold the ten concurrent sorted collections with primitive keys:
 * {@code skiplist.primitive.set} the sets {@code IntConcurrentSkipListSet} and {@code LongConcurrentSkipListSet},
 * which implement {@code ConcurrentSortedIntSet} and {@code ConcurrentSortedLongSet} of the
 * {@code j4work-collections-api} module, and {@code skiplist.primitive.map} the eight maps with {@code int} and
 * {@code long} keys and {@code int}, {@code long}, {@code double} or object values, such as
 * {@code LongObjectConcurrentSkipListMap}, which implement the matching {@code ConcurrentSorted...Map} interfaces of
 * that module. Each of the ten classes has a public abstract base in its package, and each base a public cursor class,
 * such as {@code IntSkipListCursor} and {@code LongObjectSkipListCursor}, that a subclass gets from a protected
 * factory of the base. The nodes, indexes and iterators they are built on are package-private, so these two packages
 * export exactly those ten classes, their bases and their cursors.
 */
@NullMarked
module org.j4work.collections {
    requires static transitive org.jspecify;
    // the callbacks of chm.primitive.map (IntObjectConsumer, IntObjectToObjectFunction) are in the exported API
    requires transitive org.j4work.function;
    // the interfaces of the primitive maps and sets (IntObjectMap, ConcurrentIntSet, ...) are in the exported API
    requires transitive org.j4work.collections.api;

    exports org.j4work.collections.chm;
    exports org.j4work.collections.chm.generic.map;
    exports org.j4work.collections.chm.generic.set;
    // the collectors of the primitive collections
    exports org.j4work.collections.chm.primitive;
    // the generated primitive-keyed maps and sets
    exports org.j4work.collections.chm.primitive.map;
    exports org.j4work.collections.chm.primitive.set;
    // the generated concurrent sorted maps with primitive keys
    exports org.j4work.collections.skiplist.primitive.map;
    // the generated concurrent sorted sets with primitive keys
    exports org.j4work.collections.skiplist.primitive.set;
}
