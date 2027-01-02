package org.j4work.collections.chm.fastutil;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import org.j4work.collections.chm.generic.map.AbstractConcurrentHashMap;
import org.j4work.collections.chm.generic.set.AbstractObjectConcurrentHashSet;
import org.j4work.collections.chm.primitive.map.AbstractIntDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.AbstractIntIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.AbstractIntLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.AbstractIntObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.AbstractLongDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.AbstractLongIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.AbstractLongLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.AbstractLongObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.AbstractIntConcurrentHashSet;
import org.j4work.collections.chm.primitive.set.AbstractLongConcurrentHashSet;
import org.j4work.collections.skiplist.fastutil.FastutilInt2DoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilInt2IntConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilInt2LongConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilInt2ObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilIntConcurrentSkipListSet;
import org.j4work.collections.skiplist.fastutil.FastutilLong2DoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilLong2IntConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilLong2LongConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilLong2ObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilLongConcurrentSkipListSet;
import org.j4work.collections.skiplist.primitive.map.AbstractIntDoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.AbstractIntIntConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.AbstractIntLongConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.AbstractIntObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.AbstractLongDoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.AbstractLongIntConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.AbstractLongLongConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.AbstractLongObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.set.AbstractIntConcurrentSkipListSet;
import org.j4work.collections.skiplist.primitive.set.AbstractLongConcurrentSkipListSet;

/**
 * What the gate tests of the published API of the fastutil adapter module share: the twenty published adapter
 * classes, the base of the core module that each one extends, the two packages that this module publishes, those that
 * the core module exports, and one instance of each adapter.
 */
final class FastutilPublishedApi {

    /**
     * The two packages of this module; the module has no module descriptor, so they are the only packages of the jar.
     */
    static final Set<String> PACKAGES = Set.of(
            "org.j4work.collections.chm.fastutil",
            "org.j4work.collections.skiplist.fastutil");

    /**
     * The packages that the module descriptor of the core module exports.
     */
    static final Set<String> CORE_EXPORTED_PACKAGES = Set.of(
            "org.j4work.collections.chm",
            "org.j4work.collections.chm.generic.map",
            "org.j4work.collections.chm.generic.set",
            "org.j4work.collections.chm.primitive",
            "org.j4work.collections.chm.primitive.map",
            "org.j4work.collections.chm.primitive.set",
            "org.j4work.collections.skiplist.primitive.map",
            "org.j4work.collections.skiplist.primitive.set");

    /**
     * The prefixes of every package of the core module and of this one, exported or not.
     */
    static final List<String> MODULE_PACKAGE_PREFIXES =
            List.of("org.j4work.collections.chm", "org.j4work.collections.skiplist");

    /**
     * The prefix of fastutil's packages, whose interfaces and abstract types the adapters publish and whose
     * implementation classes no published signature may name.
     */
    static final String FASTUTIL_PREFIX = "it.unimi.dsi.fastutil";

    /**
     * Each adapter with the published base of the core module that is its direct superclass.
     */
    static final Map<Class<?>, Class<?>> BASE_OF = Map.ofEntries(
            Map.entry(FastutilInt2ObjectConcurrentHashMap.class, AbstractIntObjectConcurrentHashMap.class),
            Map.entry(FastutilInt2IntConcurrentHashMap.class, AbstractIntIntConcurrentHashMap.class),
            Map.entry(FastutilInt2LongConcurrentHashMap.class, AbstractIntLongConcurrentHashMap.class),
            Map.entry(FastutilInt2DoubleConcurrentHashMap.class, AbstractIntDoubleConcurrentHashMap.class),
            Map.entry(FastutilLong2ObjectConcurrentHashMap.class, AbstractLongObjectConcurrentHashMap.class),
            Map.entry(FastutilLong2IntConcurrentHashMap.class, AbstractLongIntConcurrentHashMap.class),
            Map.entry(FastutilLong2LongConcurrentHashMap.class, AbstractLongLongConcurrentHashMap.class),
            Map.entry(FastutilLong2DoubleConcurrentHashMap.class, AbstractLongDoubleConcurrentHashMap.class),
            Map.entry(FastutilObject2ObjectConcurrentHashMap.class, AbstractConcurrentHashMap.class),
            Map.entry(FastutilIntConcurrentHashSet.class, AbstractIntConcurrentHashSet.class),
            Map.entry(FastutilLongConcurrentHashSet.class, AbstractLongConcurrentHashSet.class),
            Map.entry(FastutilObjectConcurrentHashSet.class, AbstractObjectConcurrentHashSet.class),
            Map.entry(FastutilIntConcurrentSkipListSet.class, AbstractIntConcurrentSkipListSet.class),
            Map.entry(FastutilLongConcurrentSkipListSet.class, AbstractLongConcurrentSkipListSet.class),
            Map.entry(FastutilInt2ObjectConcurrentSkipListMap.class, AbstractIntObjectConcurrentSkipListMap.class),
            Map.entry(FastutilInt2IntConcurrentSkipListMap.class, AbstractIntIntConcurrentSkipListMap.class),
            Map.entry(FastutilInt2LongConcurrentSkipListMap.class, AbstractIntLongConcurrentSkipListMap.class),
            Map.entry(FastutilInt2DoubleConcurrentSkipListMap.class, AbstractIntDoubleConcurrentSkipListMap.class),
            Map.entry(FastutilLong2ObjectConcurrentSkipListMap.class, AbstractLongObjectConcurrentSkipListMap.class),
            Map.entry(FastutilLong2IntConcurrentSkipListMap.class, AbstractLongIntConcurrentSkipListMap.class),
            Map.entry(FastutilLong2LongConcurrentSkipListMap.class, AbstractLongLongConcurrentSkipListMap.class),
            Map.entry(FastutilLong2DoubleConcurrentSkipListMap.class, AbstractLongDoubleConcurrentSkipListMap.class));

    /**
     * The adapters of the skip list sets and maps, which have no table policy.
     */
    static final Set<Class<?>> SKIP_LIST_ADAPTERS = Set.of(FastutilIntConcurrentSkipListSet.class,
            FastutilLongConcurrentSkipListSet.class, FastutilInt2IntConcurrentSkipListMap.class,
            FastutilInt2LongConcurrentSkipListMap.class,
            FastutilInt2DoubleConcurrentSkipListMap.class,
            FastutilLong2IntConcurrentSkipListMap.class,
            FastutilLong2LongConcurrentSkipListMap.class,
            FastutilLong2DoubleConcurrentSkipListMap.class,
            FastutilInt2ObjectConcurrentSkipListMap.class,
            FastutilLong2ObjectConcurrentSkipListMap.class);

    /**
     * The twenty-two published adapter classes: eight primitive-keyed maps, the generic map, two primitive hash sets,
     * the generic set, two sorted sets and eight sorted maps.
     */
    static final List<Class<?>> ADAPTERS = List.of(
            FastutilInt2ObjectConcurrentHashMap.class,
            FastutilInt2IntConcurrentHashMap.class,
            FastutilInt2LongConcurrentHashMap.class,
            FastutilInt2DoubleConcurrentHashMap.class,
            FastutilLong2ObjectConcurrentHashMap.class,
            FastutilLong2IntConcurrentHashMap.class,
            FastutilLong2LongConcurrentHashMap.class,
            FastutilLong2DoubleConcurrentHashMap.class,
            FastutilObject2ObjectConcurrentHashMap.class,
            FastutilIntConcurrentHashSet.class,
            FastutilLongConcurrentHashSet.class,
            FastutilObjectConcurrentHashSet.class,
            FastutilIntConcurrentSkipListSet.class,
            FastutilLongConcurrentSkipListSet.class,
            FastutilInt2ObjectConcurrentSkipListMap.class,
            FastutilInt2IntConcurrentSkipListMap.class,
            FastutilInt2LongConcurrentSkipListMap.class,
            FastutilInt2DoubleConcurrentSkipListMap.class,
            FastutilLong2ObjectConcurrentSkipListMap.class,
            FastutilLong2IntConcurrentSkipListMap.class,
            FastutilLong2LongConcurrentSkipListMap.class,
            FastutilLong2DoubleConcurrentSkipListMap.class);

    /**
     * The one instance of each adapter, from its public no-argument constructor.
     */
    private static final Map<Class<?>, Supplier<Object>> INSTANCES = Map.ofEntries(
            Map.entry(FastutilInt2ObjectConcurrentHashMap.class, FastutilInt2ObjectConcurrentHashMap::new),
            Map.entry(FastutilInt2IntConcurrentHashMap.class, FastutilInt2IntConcurrentHashMap::new),
            Map.entry(FastutilInt2LongConcurrentHashMap.class, FastutilInt2LongConcurrentHashMap::new),
            Map.entry(FastutilInt2DoubleConcurrentHashMap.class, FastutilInt2DoubleConcurrentHashMap::new),
            Map.entry(FastutilLong2ObjectConcurrentHashMap.class, FastutilLong2ObjectConcurrentHashMap::new),
            Map.entry(FastutilLong2IntConcurrentHashMap.class, FastutilLong2IntConcurrentHashMap::new),
            Map.entry(FastutilLong2LongConcurrentHashMap.class, FastutilLong2LongConcurrentHashMap::new),
            Map.entry(FastutilLong2DoubleConcurrentHashMap.class, FastutilLong2DoubleConcurrentHashMap::new),
            Map.entry(FastutilObject2ObjectConcurrentHashMap.class, FastutilObject2ObjectConcurrentHashMap::new),
            Map.entry(FastutilIntConcurrentHashSet.class, FastutilIntConcurrentHashSet::new),
            Map.entry(FastutilLongConcurrentHashSet.class, FastutilLongConcurrentHashSet::new),
            Map.entry(FastutilObjectConcurrentHashSet.class, FastutilObjectConcurrentHashSet::new),
            Map.entry(FastutilIntConcurrentSkipListSet.class, FastutilIntConcurrentSkipListSet::new),
            Map.entry(FastutilLongConcurrentSkipListSet.class, FastutilLongConcurrentSkipListSet::new),
            Map.entry(FastutilInt2ObjectConcurrentSkipListMap.class, FastutilInt2ObjectConcurrentSkipListMap::new),
            Map.entry(FastutilInt2IntConcurrentSkipListMap.class, FastutilInt2IntConcurrentSkipListMap::new),
            Map.entry(FastutilInt2LongConcurrentSkipListMap.class, FastutilInt2LongConcurrentSkipListMap::new),
            Map.entry(FastutilInt2DoubleConcurrentSkipListMap.class, FastutilInt2DoubleConcurrentSkipListMap::new),
            Map.entry(FastutilLong2ObjectConcurrentSkipListMap.class, FastutilLong2ObjectConcurrentSkipListMap::new),
            Map.entry(FastutilLong2IntConcurrentSkipListMap.class, FastutilLong2IntConcurrentSkipListMap::new),
            Map.entry(FastutilLong2LongConcurrentSkipListMap.class, FastutilLong2LongConcurrentSkipListMap::new),
            Map.entry(FastutilLong2DoubleConcurrentSkipListMap.class, FastutilLong2DoubleConcurrentSkipListMap::new));

    private FastutilPublishedApi() {
    }

    /**
     * Whether a package belongs to the core module or to this module, exported or not.
     */
    static boolean isOfTheTwoModules(String packageName) {
        return MODULE_PACKAGE_PREFIXES.stream().anyMatch(packageName::startsWith);
    }

    /**
     * Whether a package is published by this module or exported by the core module.
     */
    static boolean isPublishedByTheTwoModules(String packageName) {
        return PACKAGES.contains(packageName) || CORE_EXPORTED_PACKAGES.contains(packageName);
    }

    /**
     * A new empty instance of an adapter class.
     */
    static Object instanceOf(Class<?> type) {
        final Supplier<Object> supplier = INSTANCES.get(type);
        if (supplier == null) {
            throw new IllegalArgumentException("type must be one of the published adapters, but was " + type.getName());
        }
        return supplier.get();
    }

    /**
     * The published base of the core module that an adapter class extends.
     */
    static Class<?> baseOf(Class<?> type) {
        final Class<?> base = BASE_OF.get(type);
        if (base == null) {
            throw new IllegalArgumentException("type must be one of the published adapters, but was " + type.getName());
        }
        return base;
    }
}
