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
import org.j4work.collections.skiplist.primitive.map.IntIntConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntLongConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntDoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongIntConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongLongConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongDoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.set.IntConcurrentSkipListSet;
import org.j4work.collections.skiplist.primitive.set.LongConcurrentSkipListSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * What the gate tests of the published API share: the twenty-three published collection classes (thirteen hash
 * collections and ten skip lists) and {@code TablePolicy}, the thirteen public abstract bases of the extension layer of
 * the hash collections, and the class of collectors (the thirty-eight types that make the API), the eight exported
 * packages of the module, and one instance of each type. The abstract bases of the skip lists are package-private and
 * not in the list.
 */
final class PublishedApi {

    /**
     * The eight packages that {@code module-info} exports.
     */
    static final Set<String> EXPORTED_PACKAGES = Set.of(
            "org.j4work.collections.chm",
            "org.j4work.collections.chm.generic.map",
            "org.j4work.collections.chm.generic.set",
            "org.j4work.collections.chm.primitive",
            "org.j4work.collections.chm.primitive.map",
            "org.j4work.collections.chm.primitive.set",
            "org.j4work.collections.skiplist.primitive.map",
            "org.j4work.collections.skiplist.primitive.set");

    /**
     * The package roots of this module: every package of the module, exported or not, is one of these or below one.
     */
    static final List<String> MODULE_PACKAGE_ROOTS = List.of(
            "org.j4work.collections.chm",
            "org.j4work.collections.skiplist");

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
            Map.entry(LongConcurrentHashSet.class, LongConcurrentHashSet::new),
            Map.entry(IntIntConcurrentSkipListMap.class, IntIntConcurrentSkipListMap::new),
            Map.entry(IntLongConcurrentSkipListMap.class, IntLongConcurrentSkipListMap::new),
            Map.entry(IntDoubleConcurrentSkipListMap.class, IntDoubleConcurrentSkipListMap::new),
            Map.entry(IntObjectConcurrentSkipListMap.class, IntObjectConcurrentSkipListMap::new),
            Map.entry(LongIntConcurrentSkipListMap.class, LongIntConcurrentSkipListMap::new),
            Map.entry(LongLongConcurrentSkipListMap.class, LongLongConcurrentSkipListMap::new),
            Map.entry(LongDoubleConcurrentSkipListMap.class, LongDoubleConcurrentSkipListMap::new),
            Map.entry(LongObjectConcurrentSkipListMap.class, LongObjectConcurrentSkipListMap::new),
            Map.entry(IntConcurrentSkipListSet.class, IntConcurrentSkipListSet::new),
            Map.entry(LongConcurrentSkipListSet.class, LongConcurrentSkipListSet::new));

    /**
     * The thirteen hash collection classes: two of the generic maps, the set, eight primitive maps and two sets.
     */
    private static final List<Class<?>> HASH_COLLECTIONS = List.of(
            ViewlessConcurrentHashMap.class, ConcurrentHashMapKeySetView.class, ObjectConcurrentHashSet.class,
            IntObjectConcurrentHashMap.class, IntIntConcurrentHashMap.class, IntLongConcurrentHashMap.class,
            IntDoubleConcurrentHashMap.class, LongObjectConcurrentHashMap.class, LongIntConcurrentHashMap.class,
            LongLongConcurrentHashMap.class, LongDoubleConcurrentHashMap.class,
            IntConcurrentHashSet.class, LongConcurrentHashSet.class);

    /**
     * The ten skip list classes: eight primitive maps and two sets.
     */
    private static final List<Class<?>> SKIP_LISTS = List.of(
            IntObjectConcurrentSkipListMap.class, IntIntConcurrentSkipListMap.class,
            IntLongConcurrentSkipListMap.class, IntDoubleConcurrentSkipListMap.class,
            LongObjectConcurrentSkipListMap.class, LongIntConcurrentSkipListMap.class,
            LongLongConcurrentSkipListMap.class, LongDoubleConcurrentSkipListMap.class,
            IntConcurrentSkipListSet.class, LongConcurrentSkipListSet.class);

    /**
     * The twenty-three collection classes: the thirteen hash collections, then the ten skip lists.
     */
    static final List<Class<?>> COLLECTIONS = Stream.of(HASH_COLLECTIONS, SKIP_LISTS)
            .flatMap(List::stream).toList();

    /**
     * The twelve hash collection classes that are a table of their own, with a table policy: every hash collection
     * but the key set view. A skip list has no table and no policy.
     */
    static final List<Class<?>> TABLES = HASH_COLLECTIONS.stream()
            .filter(type -> type != ConcurrentHashMapKeySetView.class).toList();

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
     * The twenty-four types of the published API that are not an extension point (the twenty-three collections and the
     * table policy), then the thirteen bases, then the class of collectors: thirty-eight types.
     */
    static final List<Class<?>> ALL = Stream.of(COLLECTIONS, POLICY, BASES, FACTORIES)
            .flatMap(List::stream).toList();

    private PublishedApi() {
    }

    /**
     * Whether a package belongs to this module: it is a package root of the module or lies below one. A package of
     * another module that merely starts with the same letters (as {@code org.j4work.collections.primitive}, which is
     * in the api module) does not belong.
     */
    static boolean isPackageOfThisModule(String packageName) {
        for (final String root : MODULE_PACKAGE_ROOTS) {
            if (packageName.equals(root) || packageName.startsWith(root + ".")) {
                return true;
            }
        }
        return false;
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
