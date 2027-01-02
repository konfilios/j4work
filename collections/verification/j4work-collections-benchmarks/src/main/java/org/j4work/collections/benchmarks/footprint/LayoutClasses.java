package org.j4work.collections.benchmarks.footprint;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.openjdk.jol.info.ClassLayout;

/**
 * The object classes whose instance size the scorecard reports under both header models: what a container allocates.
 * Classes are named by string because most JDK ones are package-private; JOL lays out a class without opening it.
 */
public final class LayoutClasses {

    private static final String SKIP_LIST_MAP_PACKAGE = "org.j4work.collections.skiplist.primitive.map.";
    private static final String SKIP_LIST_SET_PACKAGE = "org.j4work.collections.skiplist.primitive.set.";
    private static final String FASTUTIL_SORTED_PACKAGE = "org.j4work.collections.skiplist.fastutil.";
    private static final List<String> KEY_KINDS = List.of("Int", "Long");
    private static final List<String> VALUE_KINDS = List.of("Int", "Long", "Double", "Object");

    private static final List<String> LIBRARY_NAMES = List.of(
            "java.util.HashMap",
            "java.util.HashMap$Node",
            "java.util.HashMap$TreeNode",
            "java.util.LinkedHashMap$Entry",
            "java.util.HashSet",
            "java.util.TreeMap",
            "java.util.TreeMap$Entry",
            "java.util.concurrent.ConcurrentSkipListMap",
            "java.util.concurrent.ConcurrentSkipListMap$Node",
            "java.util.concurrent.ConcurrentSkipListMap$Index",
            "java.util.concurrent.CopyOnWriteArrayList",
            "java.util.concurrent.CopyOnWriteArraySet",
            "java.util.concurrent.ConcurrentHashMap",
            "java.util.concurrent.ConcurrentHashMap$Node",
            "java.util.concurrent.ConcurrentHashMap$TreeNode",
            "java.util.concurrent.ConcurrentHashMap$TreeBin",
            "java.util.concurrent.ConcurrentHashMap$ForwardingNode",
            "java.util.concurrent.ConcurrentHashMap$ReservationNode",
            "java.util.concurrent.ConcurrentHashMap$CounterCell",
            "java.util.concurrent.ConcurrentHashMap$KeySetView",
            "java.util.concurrent.ConcurrentHashMap$Traverser",
            "org.j4work.collections.reference.chm.ConcurrentHashMap",
            "org.j4work.collections.reference.chm.ConcurrentHashMap$Node",
            "org.j4work.collections.reference.chm.ConcurrentHashMap$TreeNode",
            "org.j4work.collections.reference.chm.ConcurrentHashMap$TreeBin",
            "org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap",
            "org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView",
            "org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet",
            "org.j4work.collections.chm.internal.table.ConcurrentHashTable",
            "org.j4work.collections.chm.generic.map.MapNode",
            "org.j4work.collections.chm.generic.map.MapTreeNode",
            "org.j4work.collections.chm.generic.set.SetNode",
            "org.j4work.collections.chm.generic.set.SetTreeNode",
            "org.j4work.collections.chm.internal.bin.TreeBin",
            "org.j4work.collections.chm.internal.bin.ForwardingNode",
            "org.j4work.collections.chm.internal.bin.ReservationNode",
            "org.j4work.collections.chm.internal.table.CounterCell",
            "org.j4work.collections.chm.internal.table.Traverser");

    private static final List<String> NAMES = Stream.of(LIBRARY_NAMES, skipListNames(), fastutilSortedNames())
            .flatMap(List::stream)
            .toList();

    private LayoutClasses() {
    }

    public static List<String> names() {
        return NAMES;
    }

    /**
     * Class name to the instance size under each model, for the run document.
     */
    public static Map<String, Object> instanceSizes() {
        final Map<String, Object> result = new LinkedHashMap<>();
        for (final String name : NAMES) {
            final Class<?> type = load(name);
            final Map<String, Object> sizes = new LinkedHashMap<>();
            for (final HeaderModel model : HeaderModel.values()) {
                sizes.put(model.name(), ClassLayout.parseClass(type, model.newLayouter()).instanceSize());
            }
            result.put(name, sizes);
        }
        return result;
    }

    /**
     * Class name to the instance size under the layout of the running JVM, recorded under the id of the pass model.
     */
    public static Map<String, Object> instanceSizes(PassModel passModel) {
        final Map<String, Object> result = new LinkedHashMap<>();
        for (final String name : NAMES) {
            final Map<String, Object> sizes = new LinkedHashMap<>();
            sizes.put(passModel.name(),
                    ClassLayout.parseClass(load(name), HeaderModel.CURRENT.newLayouter()).instanceSize());
            result.put(name, sizes);
        }
        return result;
    }

    /**
     * The primitive skip list classes with their node and index classes, which are package-private, and the classes of
     * their range views and cursors: the maps of each key kind and value kind, then the set of each key kind.
     */
    private static List<String> skipListNames() {
        final List<String> names = new ArrayList<>();
        for (final String keyKind : KEY_KINDS) {
            for (final String valueKind : VALUE_KINDS) {
                final String stem = SKIP_LIST_MAP_PACKAGE + keyKind + valueKind;
                names.add(stem + "ConcurrentSkipListMap");
                names.add(stem + "MapNode");
                names.add(stem + "MapIndex");
                names.add(stem + "SkipListMapView");
                names.add(stem + "SkipListCursor");
            }
            final String stem = SKIP_LIST_SET_PACKAGE + keyKind;
            names.add(stem + "ConcurrentSkipListSet");
            names.add(stem + "SetNode");
            names.add(stem + "SetIndex");
            names.add(stem + "SkipListSetView");
            names.add(stem + "SkipListCursor");
        }
        return List.copyOf(names);
    }

    /**
     * The sorted adapters over fastutil's interfaces and the classes of their range views: the maps of each key kind
     * and value kind, then the set of each key kind.
     */
    private static List<String> fastutilSortedNames() {
        final List<String> names = new ArrayList<>();
        for (final String keyKind : KEY_KINDS) {
            for (final String valueKind : VALUE_KINDS) {
                final String stem = keyKind + "2" + valueKind;
                names.add(FASTUTIL_SORTED_PACKAGE + "Fastutil" + stem + "ConcurrentSkipListMap");
                names.add(FASTUTIL_SORTED_PACKAGE + stem + "SortedMapView");
            }
            names.add(FASTUTIL_SORTED_PACKAGE + "Fastutil" + keyKind + "ConcurrentSkipListSet");
            names.add(FASTUTIL_SORTED_PACKAGE + keyKind + "SortedSetView");
        }
        return List.copyOf(names);
    }

    private static Class<?> load(String name) {
        try {
            return Class.forName(name, false, LayoutClasses.class.getClassLoader());
        } catch (ClassNotFoundException missing) {
            throw new IllegalStateException("layout class " + name + " is not on the class path", missing);
        }
    }
}
