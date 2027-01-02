package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Set;
import java.util.TreeMap;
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
import org.junit.jupiter.api.Test;

/**
 * Every default method of the interfaces that an adapter implements (the fastutil map, its function, and {@code
 * java.util.Map} with the JDK function types) is overridden by a class of this module, unless it is a read-only
 * default that calls one overridden method, which is listed by name with its reason in {@link
 * #isRecordedDefault(Method)}. A default that is left over would be built from a lookup and a write and would not be
 * atomic; deleting the override of any method fails this test naming it. It covers all eight map adapters. The three
 * hash set adapters and the two sorted set adapters are held to the same by their own tests, which list every default
 * they accept by interface, name and parameters with its reason and fail on a default that is not listed and on a
 * listed one that no longer exists.
 */
class FastutilDefaultsCoverageTest {

    private static final String ADAPTER_PACKAGE = "org.j4work.collections.chm.fastutil.";
    private static final String FASTUTIL_PACKAGE = "it.unimi.dsi.fastutil.";

    private static final List<Class<?>> ADAPTERS = List.of(FastutilInt2IntConcurrentHashMap.class,
            FastutilInt2LongConcurrentHashMap.class, FastutilInt2DoubleConcurrentHashMap.class,
            FastutilLong2IntConcurrentHashMap.class, FastutilLong2LongConcurrentHashMap.class,
            FastutilLong2DoubleConcurrentHashMap.class, FastutilInt2ObjectConcurrentHashMap.class,
            FastutilLong2ObjectConcurrentHashMap.class);

    private static final List<Class<?>> SORTED_MAP_ADAPTERS = List.of(
            FastutilInt2IntConcurrentSkipListMap.class,
            FastutilInt2LongConcurrentSkipListMap.class,
            FastutilInt2DoubleConcurrentSkipListMap.class,
            FastutilInt2ObjectConcurrentSkipListMap.class,
            FastutilLong2IntConcurrentSkipListMap.class,
            FastutilLong2LongConcurrentSkipListMap.class,
            FastutilLong2DoubleConcurrentSkipListMap.class,
            FastutilLong2ObjectConcurrentSkipListMap.class);

    private static final String SORTED_ADAPTER_PACKAGE = "org.j4work.collections.skiplist.fastutil.";

    private static final List<Class<?>> SET_ADAPTERS =
            List.of(FastutilIntConcurrentHashSet.class, FastutilLongConcurrentHashSet.class);

    private static final List<Class<?>> SORTED_SET_ADAPTERS =
            List.of(FastutilIntConcurrentSkipListSet.class, FastutilLongConcurrentSkipListSet.class);

    /**
     * The first Java release whose {@code SortedSet} has the default methods of a sequenced collection.
     */
    private static final int SEQUENCED_COLLECTIONS_RELEASE = 21;

    private static final Class<?> OBJECT_SET_ADAPTER = FastutilObjectConcurrentHashSet.class;

    private static final Class<?> OBJECT_MAP_ADAPTER = FastutilObject2ObjectConcurrentHashMap.class;

    private static Set<Class<?>> interfacesOf(Class<?> type) {
        final Set<Class<?>> found = new LinkedHashSet<>();
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (final Class<?> declared : current.getInterfaces()) {
                addWithSuperInterfaces(declared, found);
            }
        }
        return found;
    }

    private static void addWithSuperInterfaces(Class<?> type, Set<Class<?>> found) {
        if (found.add(type)) {
            for (final Class<?> parent : type.getInterfaces()) {
                addWithSuperInterfaces(parent, found);
            }
        }
    }

    /**
     * The recorded defaults, each with the reason it needs no override: it only reads through one method that is
     * overridden, converts its argument and calls an overridden method, or composes functions without touching the map.
     */
    private static boolean isRecordedDefault(Method method) {
        final String name = method.getName();
        if (name.equals("forEach") || name.equals("fastForEach") || name.equals("entrySet")) {
            return true; // a traversal of the entry set, which is itself a live weakly consistent view
        }
        if (name.equals("containsKey") && method.getParameterTypes()[0] == Object.class) {
            return true; // unboxes the key and calls the overridden primitive containsKey
        }
        if (name.equals("containsValue") && method.getParameterTypes()[0] == Object.class) {
            return true; // unboxes the value and calls the overridden primitive containsValue, one traversal
        }
        if (name.equals("apply") || name.startsWith("applyAs") || name.startsWith("andThen")
                || name.startsWith("compose")) {
            return true; // function application and composition, which read through the overridden get
        }
        if (name.equals("computeIfAbsentPartial")) {
            return true; // a deprecated alias that calls the overridden computeIfAbsent
        }
        return name.startsWith("merge") && takesAFastutilType(method);
    }

    private static boolean takesAFastutilType(Method method) {
        for (final Class<?> parameter : method.getParameterTypes()) {
            if (parameter.getName().startsWith(FASTUTIL_PACKAGE)) {
                return true; // converts fastutil's operator to the JDK's and calls the overridden merge
            }
        }
        return false;
    }

    private static List<String> defaultsLeftOver(Class<?> adapter) throws NoSuchMethodException {
        final List<String> leftOver = new ArrayList<>();
        for (final Class<?> type : interfacesOf(adapter)) {
            for (final Method method : type.getDeclaredMethods()) {
                if (method.isDefault() && !isRecordedDefault(method)
                        && !isOverriddenInThisModule(adapter, method)) {
                    leftOver.add(type.getSimpleName() + "." + method.getName());
                }
            }
        }
        return leftOver;
    }

    private static boolean isOverriddenInThisModule(Class<?> adapter, Method method) throws NoSuchMethodException {
        final Method resolved = adapter.getMethod(method.getName(), method.getParameterTypes());
        final String declaring = resolved.getDeclaringClass().getName();
        return declaring.startsWith(ADAPTER_PACKAGE) || declaring.startsWith(SORTED_ADAPTER_PACKAGE);
    }

    @Test
    void everyDefaultOfTheInterfacesIsOverriddenOrRecorded() throws NoSuchMethodException {
        for (final Class<?> adapter : ADAPTERS) {
            final List<String> leftOver = defaultsLeftOver(adapter);
            assertTrue(leftOver.isEmpty(), adapter.getSimpleName() + " leaves these defaults without an override: "
                    + leftOver);
        }
    }

    /**
     * The defaults that a sorted map adapter keeps beyond the recorded ones of every map, by name, each with the
     * reason that it needs no override. None reads and then writes. Every default that writes is overridden.
     */
    private static Map<String, String> acceptedSortedMapDefaults() {
        final Map<String, String> accepted = new LinkedHashMap<>();
        accepted.put("Long2LongSortedMap.firstKey", "boxes the overridden first key");
        accepted.put("Long2LongSortedMap.lastKey", "boxes the overridden last key");
        accepted.put("Long2LongSortedMap.subMap", "unboxes and calls the overridden subMap");
        accepted.put("Long2LongSortedMap.headMap", "unboxes and calls the overridden headMap");
        accepted.put("Long2LongSortedMap.tailMap", "unboxes and calls the overridden tailMap");
        if (Runtime.version().feature() >= SEQUENCED_COLLECTIONS_RELEASE) {
            accepted.put("SortedMap.reversed", "a view over this map, made without reading it");
            accepted.put("SequencedMap.sequencedKeySet", "a view over this map, made without reading it");
            accepted.put("SequencedMap.sequencedValues", "a view over this map, made without reading it");
            accepted.put("SequencedMap.sequencedEntrySet", "a view over this map, made without reading it");
            accepted.put("SortedMap.putFirst", "always throws");
            accepted.put("SortedMap.putLast", "always throws");
            accepted.put("SequencedMap.putFirst", "replaced by that of SortedMap, which always throws");
            accepted.put("SequencedMap.putLast", "replaced by that of SortedMap, which always throws");
        }
        return accepted;
    }

    @Test
    void everyDefaultOfTheSortedMapInterfacesIsOverriddenOrAccepted() throws NoSuchMethodException {
        for (final Class<?> adapter : SORTED_MAP_ADAPTERS) {
            // the accepted names are written for long to long: the interface of each map is named for its own pair
            final String pair = adapter.getSimpleName().replace("Fastutil", "").replace("ConcurrentSkipListMap", "");
            final Set<String> leftOver = new LinkedHashSet<>(defaultsLeftOver(adapter));
            for (final String accepted : acceptedSortedMapDefaults().keySet()) {
                leftOver.remove(accepted.replace("Long2Long", pair));
            }
            assertTrue(leftOver.isEmpty(), adapter.getSimpleName() + " leaves these defaults without an override and"
                    + " without a recorded reason: " + leftOver);
        }
    }

    /**
     * The label of a parameter type: its simple name, with "fastutil " before it for a type of fastutil, because the
     * JDK and fastutil both have an {@code IntPredicate} and an {@code IntConsumer}.
     */
    private static String label(Class<?> parameter) {
        final String name = parameter.getSimpleName();
        return parameter.getName().startsWith(FASTUTIL_PACKAGE) ? "fastutil " + name : name;
    }

    private static String keyOf(Class<?> type, Method method) {
        final List<String> labels = new ArrayList<>();
        for (final Class<?> parameter : method.getParameterTypes()) {
            labels.add(label(parameter));
        }
        return type.getSimpleName() + "." + method.getName() + "(" + String.join(", ", labels) + ")";
    }

    /**
     * The defaults that the set adapter really inherits: those that no class of this module overrides and that no more
     * specific interface redeclares (a redeclared default is looked at in its own interface).
     */
    private static Map<String, Method> inheritedDefaults(Class<?> adapter) throws NoSuchMethodException {
        final Map<String, Method> inherited = new TreeMap<>();
        for (final Class<?> type : interfacesOf(adapter)) {
            for (final Method method : type.getDeclaredMethods()) {
                if (method.isDefault() && !method.isBridge() && isResolvedAt(adapter, type, method)) {
                    inherited.put(keyOf(type, method), method);
                }
            }
        }
        return inherited;
    }

    private static boolean isResolvedAt(Class<?> adapter, Class<?> type, Method method) throws NoSuchMethodException {
        return adapter.getMethod(method.getName(), method.getParameterTypes()).getDeclaringClass().equals(type);
    }

    /**
     * The defaults a set adapter keeps, each with the reason that it needs no override. Each is one call of one
     * overridden method of the set after a conversion, or builds a stream or a spliterator from the overridden
     * iterator or spliterator; none reads and then writes. {@code type} is {@code Int} or {@code Long}.
     */
    private static Map<String, String> acceptedSetDefaults(String type) {
        final String lower = type.toLowerCase(Locale.ROOT);
        final String boxed = type.equals("Int") ? "Integer" : type;
        final Map<String, String> accepted = new LinkedHashMap<>();
        accepted.put(type + "Set.remove(Object)",
                "unboxes and makes one call of the atomic remove; null is not in the set");
        accepted.put(type + "Set.add(" + boxed + ")", "unboxes and makes one call of the atomic add; null is refused");
        accepted.put(type + "Set.contains(Object)", "unboxes and makes one call of the lock-free contains");
        accepted.put(type + "Set.rem(" + lower + ")", "one call of the atomic remove");
        accepted.put(type + "Collection." + lower + "Iterator()", "the overridden iterator()");
        accepted.put(type + "Collection." + lower + "Spliterator()", "the overridden spliterator()");
        accepted.put(type + "Collection.to" + type + "Array(" + lower + "[])",
                "the overridden toArray(" + lower + "[])");
        accepted.put(type + "Collection.removeIf(Predicate)",
                "converts the predicate and calls the overridden removeIf");
        accepted.put(type + "Collection.removeIf(fastutil " + type + "Predicate)",
                "casts the predicate and calls the overridden removeIf");
        accepted.put(type + "Collection.stream()", "a stream over the overridden spliterator()");
        accepted.put(type + "Collection." + lower + "Stream()", "a stream over the overridden spliterator()");
        accepted.put(type + "Collection.parallelStream()", "a stream over the overridden spliterator()");
        accepted.put(type + "Collection." + lower + "ParallelStream()",
                "a stream over the overridden spliterator()");
        accepted.put(type + "Iterable.forEach(fastutil " + type + "Consumer)", "the overridden forEach");
        accepted.put(type + "Iterable.forEach(Consumer)", "converts the consumer and calls the overridden forEach");
        accepted.put("Collection.toArray(IntFunction)",
                "the overridden toArray(Object[]) with an array of length zero");
        return accepted;
    }

    @Test
    void everyDefaultOfTheSetInterfacesIsOverriddenOrAccepted() throws NoSuchMethodException {
        for (final Class<?> adapter : SET_ADAPTERS) {
            final String type = adapter.getSimpleName().startsWith("FastutilInt") ? "Int" : "Long";
            final Set<String> leftOver = new LinkedHashSet<>(inheritedDefaults(adapter).keySet());
            leftOver.removeAll(acceptedSetDefaults(type).keySet());
            assertTrue(leftOver.isEmpty(), adapter.getSimpleName() + " leaves these defaults without an override and"
                    + " without a recorded reason: " + leftOver);
        }
    }

    @Test
    void everyAcceptedDefaultOfTheSetsStillExists() throws NoSuchMethodException {
        for (final Class<?> adapter : SET_ADAPTERS) {
            final String type = adapter.getSimpleName().startsWith("FastutilInt") ? "Int" : "Long";
            final Set<String> stale = new LinkedHashSet<>(acceptedSetDefaults(type).keySet());
            stale.removeAll(inheritedDefaults(adapter).keySet());
            assertTrue(stale.isEmpty(), adapter.getSimpleName() + " has these recorded defaults that it no longer"
                    + " inherits as defaults: " + stale);
        }
    }

    /**
     * The defaults a sorted set adapter keeps: those of the hash set adapter of the same element type, the boxed
     * methods of the sorted interface, and on a Java release that has them the methods of a sequenced collection that
     * do not write. {@code removeFirst} and {@code removeLast} read and then write and are not accepted.
     */
    private static Map<String, String> acceptedSortedSetDefaults(String type) {
        final String boxed = type.equals("Int") ? "Integer" : type;
        final Map<String, String> accepted = new LinkedHashMap<>(acceptedSetDefaults(type));
        accepted.put(type + "SortedSet.subSet(" + boxed + ", " + boxed + ")",
                "unboxes and calls the overridden subSet");
        accepted.put(type + "SortedSet.headSet(" + boxed + ")", "unboxes and calls the overridden headSet");
        accepted.put(type + "SortedSet.tailSet(" + boxed + ")", "unboxes and calls the overridden tailSet");
        accepted.put(type + "SortedSet.first()", "one call of the overridden first element");
        accepted.put(type + "SortedSet.last()", "one call of the overridden last element");
        if (Runtime.version().feature() >= SEQUENCED_COLLECTIONS_RELEASE) {
            accepted.put("SortedSet.getFirst()", "one call of first");
            accepted.put("SortedSet.getLast()", "one call of last");
            accepted.put("SortedSet.addFirst(Object)", "always throws");
            accepted.put("SortedSet.addLast(Object)", "always throws");
            accepted.put("SortedSet.reversed()", "a view over this set, made without reading it");
        }
        return accepted;
    }

    @Test
    void everyDefaultOfTheSortedSetInterfacesIsOverriddenOrAccepted() throws NoSuchMethodException {
        for (final Class<?> adapter : SORTED_SET_ADAPTERS) {
            final String type = adapter.getSimpleName().startsWith("FastutilInt") ? "Int" : "Long";
            final Set<String> leftOver = new LinkedHashSet<>(inheritedDefaults(adapter).keySet());
            leftOver.removeAll(acceptedSortedSetDefaults(type).keySet());
            assertTrue(leftOver.isEmpty(), adapter.getSimpleName() + " leaves these defaults without an override and"
                    + " without a recorded reason: " + leftOver);
        }
    }

    @Test
    void everyAcceptedDefaultOfTheSortedSetsStillExists() throws NoSuchMethodException {
        for (final Class<?> adapter : SORTED_SET_ADAPTERS) {
            final String type = adapter.getSimpleName().startsWith("FastutilInt") ? "Int" : "Long";
            final Set<String> stale = new LinkedHashSet<>(acceptedSortedSetDefaults(type).keySet());
            stale.removeAll(inheritedDefaults(adapter).keySet());
            assertTrue(stale.isEmpty(), adapter.getSimpleName() + " has these recorded defaults that it no longer"
                    + " inherits as defaults: " + stale);
        }
    }

    /**
     * The defaults that the generic set adapter keeps, each with the reason that it needs no override. Each builds a
     * stream or an array from the overridden spliterator or toArray; none reads and then writes. Every other default
     * of the interface chain ({@code removeIf}, {@code forEach}, {@code spliterator}) is overridden by the adapter.
     */
    private static Map<String, String> acceptedObjectSetDefaults() {
        final Map<String, String> accepted = new LinkedHashMap<>();
        accepted.put("Collection.stream()", "a stream over the overridden spliterator()");
        accepted.put("Collection.parallelStream()", "a stream over the overridden spliterator()");
        accepted.put("Collection.toArray(IntFunction)",
                "the overridden toArray(Object[]) with an array of length zero");
        return accepted;
    }

    @Test
    void everyDefaultOfTheObjectSetInterfacesIsOverriddenOrAccepted() throws NoSuchMethodException {
        final Set<String> leftOver = new LinkedHashSet<>(inheritedDefaults(OBJECT_SET_ADAPTER).keySet());
        leftOver.removeAll(acceptedObjectSetDefaults().keySet());
        assertTrue(leftOver.isEmpty(), "the object set adapter leaves these defaults without an override and"
                + " without a recorded reason: " + leftOver);
    }

    @Test
    void everyAcceptedDefaultOfTheObjectSetStillExists() throws NoSuchMethodException {
        final Set<String> stale = new LinkedHashSet<>(acceptedObjectSetDefaults().keySet());
        stale.removeAll(inheritedDefaults(OBJECT_SET_ADAPTER).keySet());
        assertTrue(stale.isEmpty(), "the object set adapter has these recorded defaults that it no longer inherits"
                + " as defaults: " + stale);
    }

    /**
     * The defaults that the generic map adapter keeps, by interface and name, each with the reason that it needs no
     * override. None reads and then writes: each calls one overridden method, or only composes functions. Every other
     * default of the interface chain, among them all the atomic ones ({@code putIfAbsent}, {@code remove(key, value)},
     * {@code replace}, {@code computeIfAbsent} in both forms, {@code computeIfPresent}, {@code compute}, {@code merge},
     * {@code getOrDefault}, {@code replaceAll}, {@code forEach}), is overridden by the adapter. The compositions of
     * {@code Object2ObjectFunction} ({@code andThenX} and {@code composeX}) are accepted by their name, for the same
     * reason.
     */
    private static Map<String, String> acceptedObjectMapDefaults() {
        final Map<String, String> accepted = new LinkedHashMap<>();
        accepted.put("Object2ObjectMap.entrySet", "casts the overridden object2ObjectEntrySet(), a live view");
        accepted.put("Object2ObjectMap.computeObjectIfAbsentPartial",
                "a deprecated alias that calls the overridden computeIfAbsent");
        accepted.put("Function.apply", "calls the overridden get");
        accepted.put("Function.andThen", "composes functions and reads through the overridden get");
        accepted.put("Function.compose", "composes functions and reads through the overridden get");
        return accepted;
    }

    private static boolean isComposition(String key) {
        return key.startsWith("Object2ObjectFunction.andThen") || key.startsWith("Object2ObjectFunction.compose");
    }

    private static Set<String> inheritedObjectMapDefaultNames() throws NoSuchMethodException {
        final Set<String> names = new LinkedHashSet<>();
        for (final String key : inheritedDefaults(OBJECT_MAP_ADAPTER).keySet()) {
            names.add(key.substring(0, key.indexOf('(')));
        }
        return names;
    }

    @Test
    void everyDefaultOfTheObjectMapInterfacesIsOverriddenOrAccepted() throws NoSuchMethodException {
        final Set<String> leftOver = new LinkedHashSet<>(inheritedObjectMapDefaultNames());
        leftOver.removeAll(acceptedObjectMapDefaults().keySet());
        leftOver.removeIf(FastutilDefaultsCoverageTest::isComposition);
        assertTrue(leftOver.isEmpty(), "the object map adapter leaves these defaults without an override and"
                + " without a recorded reason: " + leftOver);
    }

    @Test
    void everyAcceptedDefaultOfTheObjectMapStillExists() throws NoSuchMethodException {
        final Set<String> stale = new LinkedHashSet<>(acceptedObjectMapDefaults().keySet());
        stale.removeAll(inheritedObjectMapDefaultNames());
        assertTrue(stale.isEmpty(), "the object map adapter has these recorded defaults that it no longer inherits"
                + " as defaults: " + stale);
    }
}
