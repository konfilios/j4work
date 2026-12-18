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

/**
 * What the gate tests of the published API of the fastutil adapter module share: the twelve published adapter classes,
 * the base of the core module that each one extends, the one package that this module publishes, the five that the
 * core module exports, and one instance of each adapter.
 */
final class FastutilPublishedApi {

    /**
     * The one package of this module; the module has no module descriptor, so it is the only package of the jar.
     */
    static final String PACKAGE = "org.j4work.collections.chm.fastutil";

    /**
     * The five packages that the module descriptor of the core module exports.
     */
    static final Set<String> CORE_EXPORTED_PACKAGES = Set.of(
            "org.j4work.collections.chm",
            "org.j4work.collections.chm.generic.map",
            "org.j4work.collections.chm.generic.set",
            "org.j4work.collections.chm.primitive.map",
            "org.j4work.collections.chm.primitive.set");

    /**
     * The prefix of every package of the core module and of this one, exported or not.
     */
    static final String MODULE_PACKAGE_PREFIX = "org.j4work.collections.chm";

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
            Map.entry(FastutilObjectConcurrentHashSet.class, AbstractObjectConcurrentHashSet.class));

    /**
     * The twelve published adapter classes: eight primitive-keyed maps, the generic map, two primitive sets and the
     * generic set.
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
            FastutilObjectConcurrentHashSet.class);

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
            Map.entry(FastutilObjectConcurrentHashSet.class, FastutilObjectConcurrentHashSet::new));

    private FastutilPublishedApi() {
    }

    /**
     * Whether a package belongs to the core module or to this module, exported or not.
     */
    static boolean isOfTheTwoModules(String packageName) {
        return packageName.startsWith(MODULE_PACKAGE_PREFIX);
    }

    /**
     * Whether a package is published by this module or exported by the core module.
     */
    static boolean isPublishedByTheTwoModules(String packageName) {
        return PACKAGE.equals(packageName) || CORE_EXPORTED_PACKAGES.contains(packageName);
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
