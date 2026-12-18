package org.j4work.collections.chm.eclipse;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import org.j4work.collections.chm.eclipse.generic.map.EclipseObjectObjectConcurrentHashMap;
import org.j4work.collections.chm.eclipse.generic.set.EclipseObjectConcurrentHashSet;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntDoubleConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntIntConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntLongConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntObjectConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongDoubleConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongIntConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongLongConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongObjectConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseIntConcurrentHashSet;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseLongConcurrentHashSet;
import org.j4work.collections.chm.generic.map.AbstractJavaUtilConcurrentHashMap;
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
 * What the gate tests of the published API of the adapter module share: the twelve published adapter classes, the base
 * of the core module that each one extends, the four packages that this module exports, the five that the core module
 * exports, and one instance of each adapter.
 */
final class EclipsePublishedApi {

    /**
     * The four packages that the module descriptor of this module exports.
     */
    static final Set<String> EXPORTED_PACKAGES = Set.of(
            "org.j4work.collections.chm.eclipse.generic.map",
            "org.j4work.collections.chm.eclipse.generic.set",
            "org.j4work.collections.chm.eclipse.primitive.map",
            "org.j4work.collections.chm.eclipse.primitive.set");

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
     * The prefix of every package of the two modules, exported or not: this module lies below the core module's name.
     */
    static final String MODULE_PACKAGE_PREFIX = "org.j4work.collections.chm";

    /**
     * The prefix of the Eclipse Collections implementation, which no published signature may name.
     */
    static final String ECLIPSE_IMPLEMENTATION_PREFIX = "org.eclipse.collections.impl";

    /**
     * Each adapter with the published base of the core module that is its direct superclass.
     */
    static final Map<Class<?>, Class<?>> BASE_OF = Map.ofEntries(
            Map.entry(EclipseObjectObjectConcurrentHashMap.class, AbstractJavaUtilConcurrentHashMap.class),
            Map.entry(EclipseObjectConcurrentHashSet.class, AbstractObjectConcurrentHashSet.class),
            Map.entry(EclipseIntObjectConcurrentHashMap.class, AbstractIntObjectConcurrentHashMap.class),
            Map.entry(EclipseIntIntConcurrentHashMap.class, AbstractIntIntConcurrentHashMap.class),
            Map.entry(EclipseIntLongConcurrentHashMap.class, AbstractIntLongConcurrentHashMap.class),
            Map.entry(EclipseIntDoubleConcurrentHashMap.class, AbstractIntDoubleConcurrentHashMap.class),
            Map.entry(EclipseLongObjectConcurrentHashMap.class, AbstractLongObjectConcurrentHashMap.class),
            Map.entry(EclipseLongIntConcurrentHashMap.class, AbstractLongIntConcurrentHashMap.class),
            Map.entry(EclipseLongLongConcurrentHashMap.class, AbstractLongLongConcurrentHashMap.class),
            Map.entry(EclipseLongDoubleConcurrentHashMap.class, AbstractLongDoubleConcurrentHashMap.class),
            Map.entry(EclipseIntConcurrentHashSet.class, AbstractIntConcurrentHashSet.class),
            Map.entry(EclipseLongConcurrentHashSet.class, AbstractLongConcurrentHashSet.class));

    /**
     * The twelve published adapter classes: the generic map and set, eight primitive maps and two primitive sets.
     */
    static final List<Class<?>> ADAPTERS = List.of(
            EclipseObjectObjectConcurrentHashMap.class, EclipseObjectConcurrentHashSet.class,
            EclipseIntObjectConcurrentHashMap.class, EclipseIntIntConcurrentHashMap.class,
            EclipseIntLongConcurrentHashMap.class, EclipseIntDoubleConcurrentHashMap.class,
            EclipseLongObjectConcurrentHashMap.class, EclipseLongIntConcurrentHashMap.class,
            EclipseLongLongConcurrentHashMap.class, EclipseLongDoubleConcurrentHashMap.class,
            EclipseIntConcurrentHashSet.class, EclipseLongConcurrentHashSet.class);

    /**
     * The one instance of each adapter, from its public no-argument constructor.
     */
    private static final Map<Class<?>, Supplier<Object>> INSTANCES = Map.ofEntries(
            Map.entry(EclipseObjectObjectConcurrentHashMap.class, EclipseObjectObjectConcurrentHashMap::new),
            Map.entry(EclipseObjectConcurrentHashSet.class, EclipseObjectConcurrentHashSet::new),
            Map.entry(EclipseIntObjectConcurrentHashMap.class, EclipseIntObjectConcurrentHashMap::new),
            Map.entry(EclipseIntIntConcurrentHashMap.class, EclipseIntIntConcurrentHashMap::new),
            Map.entry(EclipseIntLongConcurrentHashMap.class, EclipseIntLongConcurrentHashMap::new),
            Map.entry(EclipseIntDoubleConcurrentHashMap.class, EclipseIntDoubleConcurrentHashMap::new),
            Map.entry(EclipseLongObjectConcurrentHashMap.class, EclipseLongObjectConcurrentHashMap::new),
            Map.entry(EclipseLongIntConcurrentHashMap.class, EclipseLongIntConcurrentHashMap::new),
            Map.entry(EclipseLongLongConcurrentHashMap.class, EclipseLongLongConcurrentHashMap::new),
            Map.entry(EclipseLongDoubleConcurrentHashMap.class, EclipseLongDoubleConcurrentHashMap::new),
            Map.entry(EclipseIntConcurrentHashSet.class, EclipseIntConcurrentHashSet::new),
            Map.entry(EclipseLongConcurrentHashSet.class, EclipseLongConcurrentHashSet::new));

    private EclipsePublishedApi() {
    }

    /**
     * Whether a package belongs to one of the two modules, exported or not.
     */
    static boolean isOfTheTwoModules(String packageName) {
        return packageName.startsWith(MODULE_PACKAGE_PREFIX);
    }

    /**
     * Whether a package is exported by this module or by the core module.
     */
    static boolean isExportedByTheTwoModules(String packageName) {
        return EXPORTED_PACKAGES.contains(packageName) || CORE_EXPORTED_PACKAGES.contains(packageName);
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
