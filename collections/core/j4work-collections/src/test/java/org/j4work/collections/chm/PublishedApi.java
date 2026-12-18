package org.j4work.collections.chm;

import org.j4work.collections.chm.generic.map.AbstractConcurrentHashMap;
import org.j4work.collections.chm.generic.map.AbstractJavaUtilConcurrentHashMap;
import org.j4work.collections.chm.generic.set.AbstractObjectConcurrentHashSet;
import org.j4work.collections.chm.primitive.PrimitiveCollectors;
import org.j4work.collections.chm.primitive.map.AbstractIntObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.AbstractIntIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.AbstractIntLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.AbstractIntDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.AbstractLongObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.AbstractLongIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.AbstractLongLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.AbstractLongDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.AbstractIntConcurrentHashSet;
import org.j4work.collections.chm.primitive.set.AbstractLongConcurrentHashSet;
import org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView;
import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
import org.j4work.collections.chm.primitive.map.IntDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
import org.j4work.collections.chm.primitive.set.LongConcurrentHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * What the two gate tests of the published API share: the thirteen published collection classes and {@code TablePolicy}
 * and the thirteen public abstract bases of the extension layer, and the class of collectors (the twenty-eight types
 * that make the API), the six exported packages of the module, and one instance of each type.
 */
final class PublishedApi {

    /**
     * The six packages that {@code module-info} exports.
     */
    static final Set<String> EXPORTED_PACKAGES = Set.of(
            "org.j4work.collections.chm",
            "org.j4work.collections.chm.generic.map",
            "org.j4work.collections.chm.generic.set",
            "org.j4work.collections.chm.primitive",
            "org.j4work.collections.chm.primitive.map",
            "org.j4work.collections.chm.primitive.set");

    /**
     * The prefix of every package of this module, exported or not.
     */
    static final String MODULE_PACKAGE_PREFIX = "org.j4work.collections.chm";

    /**
     * The one instance of each type, from a public constructor or factory; the key set view is that of a map.
     */
    private static final Map<Class<?>, Supplier<Object>> INSTANCES = Map.ofEntries(
            Map.entry(ViewlessConcurrentHashMap.class, ViewlessConcurrentHashMap::new),
            Map.entry(ConcurrentHashMapKeySetView.class, ViewlessConcurrentHashMap::newKeySet),
            Map.entry(ObjectConcurrentHashSet.class, ObjectConcurrentHashSet::new),
            Map.entry(IntObjectConcurrentHashMap.class, IntObjectConcurrentHashMap::new),
            Map.entry(IntIntConcurrentHashMap.class, IntIntConcurrentHashMap::new),
            Map.entry(IntLongConcurrentHashMap.class, IntLongConcurrentHashMap::new),
            Map.entry(IntDoubleConcurrentHashMap.class, IntDoubleConcurrentHashMap::new),
            Map.entry(LongObjectConcurrentHashMap.class, LongObjectConcurrentHashMap::new),
            Map.entry(LongIntConcurrentHashMap.class, LongIntConcurrentHashMap::new),
            Map.entry(LongLongConcurrentHashMap.class, LongLongConcurrentHashMap::new),
            Map.entry(LongDoubleConcurrentHashMap.class, LongDoubleConcurrentHashMap::new),
            Map.entry(IntConcurrentHashSet.class, IntConcurrentHashSet::new),
            Map.entry(LongConcurrentHashSet.class, LongConcurrentHashSet::new));

    /**
     * The thirteen collection classes: two of the generic maps, the set, eight primitive maps and two sets.
     */
    static final List<Class<?>> COLLECTIONS = List.of(
            ViewlessConcurrentHashMap.class, ConcurrentHashMapKeySetView.class, ObjectConcurrentHashSet.class,
            IntObjectConcurrentHashMap.class, IntIntConcurrentHashMap.class, IntLongConcurrentHashMap.class,
            IntDoubleConcurrentHashMap.class, LongObjectConcurrentHashMap.class, LongIntConcurrentHashMap.class,
            LongLongConcurrentHashMap.class, LongDoubleConcurrentHashMap.class,
            IntConcurrentHashSet.class, LongConcurrentHashSet.class);

    /**
     * The twelve collection classes that are a table of their own: every collection but the key set view.
     */
    static final List<Class<?>> TABLES = COLLECTIONS.stream().filter(type -> type != ConcurrentHashMapKeySetView.class)
            .toList();

    /**
     * The thirteen public abstract bases: the generic map base and its java.util layer, the
     * generic set base, the eight primitive map bases and the two primitive set bases.
     */
    static final List<Class<?>> BASES = List.of(
            AbstractConcurrentHashMap.class, AbstractJavaUtilConcurrentHashMap.class,
            AbstractObjectConcurrentHashSet.class, AbstractIntObjectConcurrentHashMap.class,
            AbstractIntIntConcurrentHashMap.class, AbstractIntLongConcurrentHashMap.class,
            AbstractIntDoubleConcurrentHashMap.class, AbstractLongObjectConcurrentHashMap.class,
            AbstractLongIntConcurrentHashMap.class, AbstractLongLongConcurrentHashMap.class,
            AbstractLongDoubleConcurrentHashMap.class, AbstractIntConcurrentHashSet.class,
            AbstractLongConcurrentHashSet.class);

    private static final List<Class<?>> POLICY = List.of(TablePolicy.class);

    /**
     * The one class of static factories: the collectors of the primitive collections. It has no instance.
     */
    static final List<Class<?>> FACTORIES = List.of(PrimitiveCollectors.class);

    /**
     * The fourteen types of the published API that are not an extension point (the thirteen collections and the table
     * policy), then the thirteen bases, then the class of collectors: twenty-eight types.
     */
    static final List<Class<?>> ALL = Stream.of(COLLECTIONS, POLICY, BASES, FACTORIES)
            .flatMap(List::stream).toList();

    private PublishedApi() {
    }

    /**
     * A new instance of a collection class, {@code TablePolicy.DEFAULT} for the policy, and null for a base,
     * which has no public constructor to call.
     */
    static Object instanceOf(Class<?> type) {
        if (type == TablePolicy.class) {
            return TablePolicy.DEFAULT;
        }
        final Supplier<Object> supplier = INSTANCES.get(type);
        return supplier == null ? null : supplier.get();
    }
}
