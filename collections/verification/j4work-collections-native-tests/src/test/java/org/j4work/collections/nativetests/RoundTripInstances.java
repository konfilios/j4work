package org.j4work.collections.nativetests;

import java.util.ArrayList;
import java.util.List;
import org.j4work.collections.chm.TablePolicy;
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
import org.j4work.collections.chm.fastutil.FastutilInt2DoubleConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilInt2IntConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilInt2LongConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilInt2ObjectConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilIntConcurrentHashSet;
import org.j4work.collections.chm.fastutil.FastutilLong2DoubleConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilLong2IntConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilLong2LongConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilLong2ObjectConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilLongConcurrentHashSet;
import org.j4work.collections.chm.fastutil.FastutilObject2ObjectConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilObjectConcurrentHashSet;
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
import org.j4work.collections.skiplist.primitive.map.IntDoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntIntConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntLongConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongDoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongIntConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongLongConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.set.IntConcurrentSkipListSet;
import org.j4work.collections.skiplist.primitive.set.LongConcurrentSkipListSet;

/**
 * One filled instance of every serializable class that a user can obtain through the public API of the library
 * modules {@code chm} (the hash collections and the skip lists), {@code chm-eclipse} and {@code chm-fastutil}: the
 * collections, the table policy, the key set, values and entry set views, the live read-only and synchronized wrappers
 * of the Eclipse adapters and their key sets.
 * The list is written out, not scanned, so that it is the same in a native image, where there is no class path to
 * scan; {@link SerializableClassesGuardTest} holds it equal to the scan of the compiled classes on the JVM.
 */
class RoundTripInstances {

    private static final String ONE = "one";
    private static final String TWO = "two";
    private static final String THREE = "three";
    private static final int FIRST_VALUE = 10;
    private static final int SECOND_VALUE = 20;
    private static final int THIRD_VALUE = 30;
    private static final double FRACTION = 0.5;
    private static final int SMALL_TABLE = 4;

    private RoundTripInstances() {
    }

    /**
     * Returns one instance of each class that is round-tripped, in a fixed order.
     */
    static List<Object> create() {
        final List<Object> instances = new ArrayList<>();
        addChm(instances);
        addSkipLists(instances);
        addEclipse(instances);
        addFastutil(instances);
        return instances;
    }

    private static void addChm(final List<Object> instances) {
        instances.add(TablePolicy.DEFAULT.withInitialTableLength(SMALL_TABLE));
        final ViewlessConcurrentHashMap<String, Integer> map = new ViewlessConcurrentHashMap<>();
        map.put(ONE, 1);
        map.put(TWO, 2);
        map.put(THREE, 3);
        instances.add(map);
        instances.add(map.values());
        instances.add(map.entrySet());
        instances.add(map.keySet(0));
        final ConcurrentHashMapKeySetView<String, Boolean> keySet = ViewlessConcurrentHashMap.newKeySet();
        keySet.add(ONE);
        instances.add(keySet);
        final ObjectConcurrentHashSet<String> set = new ObjectConcurrentHashSet<>();
        set.add(ONE);
        instances.add(set);
        addChmPrimitives(instances);
    }

    private static void addChmPrimitives(final List<Object> instances) {
        final IntIntConcurrentHashMap intInt = new IntIntConcurrentHashMap();
        intInt.put(1, FIRST_VALUE);
        final IntLongConcurrentHashMap intLong = new IntLongConcurrentHashMap();
        intLong.put(1, (long) FIRST_VALUE);
        final IntDoubleConcurrentHashMap intDouble = new IntDoubleConcurrentHashMap();
        intDouble.put(1, FRACTION);
        final IntObjectConcurrentHashMap<String> intObject = new IntObjectConcurrentHashMap<>();
        intObject.put(1, ONE);
        final LongIntConcurrentHashMap longInt = new LongIntConcurrentHashMap();
        longInt.put(1L, FIRST_VALUE);
        final LongLongConcurrentHashMap longLong = new LongLongConcurrentHashMap();
        longLong.put(1L, (long) FIRST_VALUE);
        final LongDoubleConcurrentHashMap longDouble = new LongDoubleConcurrentHashMap();
        longDouble.put(1L, FRACTION);
        final LongObjectConcurrentHashMap<String> longObject = new LongObjectConcurrentHashMap<>();
        longObject.put(1L, ONE);
        final IntConcurrentHashSet intSet = new IntConcurrentHashSet();
        intSet.add(1);
        final LongConcurrentHashSet longSet = new LongConcurrentHashSet();
        longSet.add(1L);
        instances.addAll(List.of(intInt, intLong, intDouble, intObject, longInt, longLong, longDouble, longObject,
                intSet, longSet));
    }

    private static void addSkipLists(final List<Object> instances) {
        final IntIntConcurrentSkipListMap intInt = new IntIntConcurrentSkipListMap();
        intInt.put(1, FIRST_VALUE);
        final IntLongConcurrentSkipListMap intLong = new IntLongConcurrentSkipListMap();
        intLong.put(1, (long) FIRST_VALUE);
        final IntDoubleConcurrentSkipListMap intDouble = new IntDoubleConcurrentSkipListMap();
        intDouble.put(1, FRACTION);
        final IntObjectConcurrentSkipListMap<String> intObject = new IntObjectConcurrentSkipListMap<>();
        intObject.put(1, ONE);
        final LongIntConcurrentSkipListMap longInt = new LongIntConcurrentSkipListMap();
        longInt.put(1L, FIRST_VALUE);
        final LongLongConcurrentSkipListMap longLong = new LongLongConcurrentSkipListMap();
        longLong.put(1L, (long) FIRST_VALUE);
        final LongDoubleConcurrentSkipListMap longDouble = new LongDoubleConcurrentSkipListMap();
        longDouble.put(1L, FRACTION);
        final LongObjectConcurrentSkipListMap<String> longObject = new LongObjectConcurrentSkipListMap<>();
        longObject.put(1L, ONE);
        final IntConcurrentSkipListSet intSet = new IntConcurrentSkipListSet();
        intSet.add(1);
        final LongConcurrentSkipListSet longSet = new LongConcurrentSkipListSet();
        longSet.add(1L);
        instances.addAll(List.of(intInt, intLong, intDouble, intObject, longInt, longLong, longDouble, longObject,
                intSet, longSet));
    }

    private static void addEclipse(final List<Object> instances) {
        final EclipseObjectObjectConcurrentHashMap<String, Integer> map = new EclipseObjectObjectConcurrentHashMap<>();
        map.put(ONE, 1);
        instances.addAll(List.of(map, map.asUnmodifiable(), map.asSynchronized()));
        final EclipseObjectConcurrentHashSet<String> set = new EclipseObjectConcurrentHashSet<>();
        set.add(ONE);
        instances.add(set);
        addEclipseIntMaps(instances);
        addEclipseLongMaps(instances);
        final EclipseIntConcurrentHashSet intSet = new EclipseIntConcurrentHashSet();
        intSet.add(1);
        final EclipseLongConcurrentHashSet longSet = new EclipseLongConcurrentHashSet();
        longSet.add(1L);
        instances.addAll(List.of(intSet, longSet));
    }

    private static void addEclipseIntMaps(final List<Object> instances) {
        final EclipseIntIntConcurrentHashMap intInt = new EclipseIntIntConcurrentHashMap();
        intInt.put(1, FIRST_VALUE);
        instances.addAll(List.of(intInt, intInt.keySet(), intInt.asUnmodifiable(), intInt.asSynchronized()));
        final EclipseIntLongConcurrentHashMap intLong = new EclipseIntLongConcurrentHashMap();
        intLong.put(1, (long) FIRST_VALUE);
        instances.addAll(List.of(intLong, intLong.keySet(), intLong.asUnmodifiable(), intLong.asSynchronized()));
        final EclipseIntDoubleConcurrentHashMap intDouble = new EclipseIntDoubleConcurrentHashMap();
        intDouble.put(1, FRACTION);
        instances.addAll(List.of(intDouble, intDouble.keySet(), intDouble.asUnmodifiable(),
                intDouble.asSynchronized()));
        final EclipseIntObjectConcurrentHashMap<String> intObject = new EclipseIntObjectConcurrentHashMap<>();
        intObject.put(1, ONE);
        instances.addAll(List.of(intObject, intObject.keySet(), intObject.asUnmodifiable(),
                intObject.asSynchronized()));
    }

    private static void addEclipseLongMaps(final List<Object> instances) {
        final EclipseLongIntConcurrentHashMap longInt = new EclipseLongIntConcurrentHashMap();
        longInt.put(1L, FIRST_VALUE);
        instances.addAll(List.of(longInt, longInt.keySet(), longInt.asUnmodifiable(), longInt.asSynchronized()));
        final EclipseLongLongConcurrentHashMap longLong = new EclipseLongLongConcurrentHashMap();
        longLong.put(1L, (long) FIRST_VALUE);
        instances.addAll(List.of(longLong, longLong.keySet(), longLong.asUnmodifiable(),
                longLong.asSynchronized()));
        final EclipseLongDoubleConcurrentHashMap longDouble = new EclipseLongDoubleConcurrentHashMap();
        longDouble.put(1L, FRACTION);
        instances.addAll(List.of(longDouble, longDouble.keySet(), longDouble.asUnmodifiable(),
                longDouble.asSynchronized()));
        final EclipseLongObjectConcurrentHashMap<String> longObject = new EclipseLongObjectConcurrentHashMap<>();
        longObject.put(1L, ONE);
        instances.addAll(List.of(longObject, longObject.keySet(), longObject.asUnmodifiable(),
                longObject.asSynchronized()));
    }

    private static void addFastutil(final List<Object> instances) {
        final FastutilInt2IntConcurrentHashMap intInt = new FastutilInt2IntConcurrentHashMap();
        intInt.put(1, SECOND_VALUE);
        final FastutilInt2LongConcurrentHashMap intLong = new FastutilInt2LongConcurrentHashMap();
        intLong.put(1, (long) SECOND_VALUE);
        final FastutilInt2DoubleConcurrentHashMap intDouble = new FastutilInt2DoubleConcurrentHashMap();
        intDouble.put(1, FRACTION);
        final FastutilInt2ObjectConcurrentHashMap<String> intObject = new FastutilInt2ObjectConcurrentHashMap<>();
        intObject.put(1, TWO);
        final FastutilLong2IntConcurrentHashMap longInt = new FastutilLong2IntConcurrentHashMap();
        longInt.put(1L, THIRD_VALUE);
        final FastutilLong2LongConcurrentHashMap longLong = new FastutilLong2LongConcurrentHashMap();
        longLong.put(1L, (long) THIRD_VALUE);
        final FastutilLong2DoubleConcurrentHashMap longDouble = new FastutilLong2DoubleConcurrentHashMap();
        longDouble.put(1L, FRACTION);
        final FastutilLong2ObjectConcurrentHashMap<String> longObject = new FastutilLong2ObjectConcurrentHashMap<>();
        longObject.put(1L, THREE);
        final FastutilObject2ObjectConcurrentHashMap<String, String> objectObject =
                new FastutilObject2ObjectConcurrentHashMap<>();
        objectObject.put(ONE, TWO);
        final FastutilIntConcurrentHashSet intSet = new FastutilIntConcurrentHashSet();
        intSet.add(1);
        final FastutilLongConcurrentHashSet longSet = new FastutilLongConcurrentHashSet();
        longSet.add(1L);
        final FastutilObjectConcurrentHashSet<String> objectSet = new FastutilObjectConcurrentHashSet<>();
        objectSet.add(ONE);
        instances.addAll(List.of(intInt, intLong, intDouble, intObject, longInt, longLong, longDouble, longObject,
                objectObject, intSet, longSet, objectSet));
        addFastutilSortedSets(instances);
        addFastutilSortedIntMaps(instances);
        addFastutilSortedLongMaps(instances);
    }

    private static void addFastutilSortedSets(final List<Object> instances) {
        final FastutilIntConcurrentSkipListSet intSet = new FastutilIntConcurrentSkipListSet();
        intSet.add(1);
        final FastutilLongConcurrentSkipListSet longSet = new FastutilLongConcurrentSkipListSet();
        longSet.add(1L);
        instances.addAll(List.of(intSet, longSet, intSet.subSet(0, 2), longSet.subSet(0L, 2L)));
    }

    private static void addFastutilSortedIntMaps(final List<Object> instances) {
        final FastutilInt2IntConcurrentSkipListMap intInt = new FastutilInt2IntConcurrentSkipListMap();
        intInt.put(1, FIRST_VALUE);
        final FastutilInt2LongConcurrentSkipListMap intLong = new FastutilInt2LongConcurrentSkipListMap();
        intLong.put(1, FIRST_VALUE);
        final FastutilInt2DoubleConcurrentSkipListMap intDouble = new FastutilInt2DoubleConcurrentSkipListMap();
        intDouble.put(1, FRACTION);
        final FastutilInt2ObjectConcurrentSkipListMap<String> intObject =
                new FastutilInt2ObjectConcurrentSkipListMap<>();
        intObject.put(1, TWO);
        intObject.put(2, null);
        instances.addAll(List.of(intInt, intLong, intDouble, intObject,
                intInt.subMap(0, 2), intLong.subMap(0, 2), intDouble.subMap(0, 2), intObject.subMap(0, 3)));
    }

    private static void addFastutilSortedLongMaps(final List<Object> instances) {
        final FastutilLong2IntConcurrentSkipListMap longInt = new FastutilLong2IntConcurrentSkipListMap();
        longInt.put(1L, FIRST_VALUE);
        final FastutilLong2LongConcurrentSkipListMap longLong = new FastutilLong2LongConcurrentSkipListMap();
        longLong.put(1L, FIRST_VALUE);
        final FastutilLong2DoubleConcurrentSkipListMap longDouble = new FastutilLong2DoubleConcurrentSkipListMap();
        longDouble.put(1L, FRACTION);
        final FastutilLong2ObjectConcurrentSkipListMap<String> longObject =
                new FastutilLong2ObjectConcurrentSkipListMap<>();
        longObject.put(1L, TWO);
        longObject.put(2L, null);
        instances.addAll(List.of(longInt, longLong, longDouble, longObject,
                longInt.subMap(0L, 2L), longLong.subMap(0L, 2L), longDouble.subMap(0L, 2L), longObject.subMap(0L, 3L)));
    }
}
