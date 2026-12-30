package org.j4work.collections.skiplist.primitive;

import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import org.j4work.collections.primitive.map.ConcurrentSortedLongLongMap;
import org.j4work.collections.primitive.map.SortedLongLongMap;
import org.j4work.collections.primitive.set.ConcurrentSortedIntSet;
import org.j4work.collections.primitive.set.ConcurrentSortedLongSet;
import org.j4work.collections.primitive.set.SortedIntSet;
import org.j4work.collections.primitive.set.SortedLongSet;

/**
 * Calls every method of the six sorted interfaces, the inherited ones included, with a lambda and with a method
 * reference wherever a functional argument is taken. It has no assertions and is never run: it exists so that an
 * ambiguous overload, or a clash between a new method and an inherited one, fails the compile of the tests.
 */
final class SortedInterfacesCompileProbe {

    private SortedInterfacesCompileProbe() {
    }

    static void acceptLong(long value) {
    }

    static void acceptInt(int value) {
    }

    static boolean testLong(long value) {
        return true;
    }

    static boolean testInt(int value) {
        return true;
    }

    static void acceptPair(long key, long value) {
    }

    static boolean testPair(long key, long value) {
        return true;
    }

    static long unary(long key) {
        return key;
    }

    static long binary(long oldValue, long newValue) {
        return newValue;
    }

    static long combine(long key, long value) {
        return value;
    }

    static OptionalLong optionalValue(long key, OptionalLong value) {
        return value;
    }

    static String describe(long key, long value) {
        return key + "=" + value;
    }

    static void probeSortedLongSet(SortedLongSet set) {
        final long[] elements = {1L, 2L};
        set.contains(1L);
        set.containsAll(elements);
        set.containsAll(set);
        set.add(1L);
        set.addAll(elements);
        set.addAll(set);
        set.addAll(List.of(1L));
        set.remove(1L);
        set.removeAll(elements);
        set.removeAll(set);
        set.retainAll(elements);
        set.retainAll(set);
        set.removeIf(value -> true);
        set.removeIf(SortedInterfacesCompileProbe::testLong);
        set.clear();
        set.size();
        set.isEmpty();
        set.forEach(value -> { });
        set.forEach(SortedInterfacesCompileProbe::acceptLong);
        set.forEachWhile(value -> true);
        set.forEachWhile(SortedInterfacesCompileProbe::testLong);
        set.iterator();
        set.stream();
        set.toArray();
        set.toArray(elements);
        final int hashCode = set.hashCode();
        final String text = set.toString();
        final boolean same = set.equals(new Object());
        set.findFirst();
        set.findLast();
        set.firstOrDefault(0L);
        set.lastOrDefault(0L);
        set.findFloor(1L);
        set.findCeiling(1L);
        set.findLower(1L);
        set.findHigher(1L);
        set.floorOrDefault(1L, 0L);
        set.ceilingOrDefault(1L, 0L);
        set.lowerOrDefault(1L, 0L);
        set.higherOrDefault(1L, 0L);
        set.pollFirst();
        set.pollLast();
        set.forEach(1L, 9L, value -> { });
        set.forEach(1L, 9L, SortedInterfacesCompileProbe::acceptLong);
        set.forEachWhile(1L, 9L, value -> true);
        set.forEachWhile(1L, 9L, SortedInterfacesCompileProbe::testLong);
        set.toArray(1L, 9L);
        set.stream(1L, 9L);
        set.forEachDescending(1L, 9L, value -> { });
        set.forEachWhileDescending(1L, 9L, value -> true);
        set.toArrayDescending(1L, 9L);
        set.streamDescending(1L, 9L);
        set.removeRange(1L, 9L);
        final SortedLongSet rangeView = set.range(1L, 9L);
        final SortedLongSet fromView = set.rangeFrom(1L);
        final SortedLongSet upToView = set.rangeUpTo(9L);
    }

    static void probeConcurrentSortedLongSet(ConcurrentSortedLongSet set) {
        final long[] elements = {1L, 2L};
        set.contains(1L);
        set.containsAll(elements);
        set.containsAll(set);
        set.add(1L);
        set.addAll(elements);
        set.addAll(set);
        set.addAll(List.of(1L));
        set.remove(1L);
        set.removeAll(elements);
        set.removeAll(set);
        set.retainAll(elements);
        set.retainAll(set);
        set.removeIf(value -> true);
        set.removeIf(SortedInterfacesCompileProbe::testLong);
        set.clear();
        set.size();
        set.isEmpty();
        set.forEach(value -> { });
        set.forEach(SortedInterfacesCompileProbe::acceptLong);
        set.forEachWhile(value -> true);
        set.forEachWhile(SortedInterfacesCompileProbe::testLong);
        set.iterator();
        set.stream();
        set.toArray();
        set.toArray(elements);
        final int hashCode = set.hashCode();
        final String text = set.toString();
        final boolean same = set.equals(new Object());
        set.findFirst();
        set.findLast();
        set.firstOrDefault(0L);
        set.lastOrDefault(0L);
        set.findFloor(1L);
        set.findCeiling(1L);
        set.findLower(1L);
        set.findHigher(1L);
        set.floorOrDefault(1L, 0L);
        set.ceilingOrDefault(1L, 0L);
        set.lowerOrDefault(1L, 0L);
        set.higherOrDefault(1L, 0L);
        set.pollFirst();
        set.pollLast();
        set.forEach(1L, 9L, value -> { });
        set.forEach(1L, 9L, SortedInterfacesCompileProbe::acceptLong);
        set.forEachWhile(1L, 9L, value -> true);
        set.forEachWhile(1L, 9L, SortedInterfacesCompileProbe::testLong);
        set.toArray(1L, 9L);
        set.stream(1L, 9L);
        set.forEachDescending(1L, 9L, value -> { });
        set.forEachWhileDescending(1L, 9L, value -> true);
        set.toArrayDescending(1L, 9L);
        set.streamDescending(1L, 9L);
        set.removeRange(1L, 9L);
        final ConcurrentSortedLongSet rangeView = set.range(1L, 9L);
        final ConcurrentSortedLongSet fromView = set.rangeFrom(1L);
        final ConcurrentSortedLongSet upToView = set.rangeUpTo(9L);
    }

    static void probeSortedIntSet(SortedIntSet set) {
        final int[] elements = {1, 2};
        set.contains(1);
        set.containsAll(elements);
        set.containsAll(set);
        set.add(1);
        set.addAll(elements);
        set.addAll(set);
        set.addAll(List.of(1));
        set.remove(1);
        set.removeAll(elements);
        set.removeAll(set);
        set.retainAll(elements);
        set.retainAll(set);
        set.removeIf(value -> true);
        set.removeIf(SortedInterfacesCompileProbe::testInt);
        set.clear();
        set.size();
        set.isEmpty();
        set.forEach(value -> { });
        set.forEach(SortedInterfacesCompileProbe::acceptInt);
        set.forEachWhile(value -> true);
        set.forEachWhile(SortedInterfacesCompileProbe::testInt);
        set.iterator();
        set.stream();
        set.toArray();
        set.toArray(elements);
        final int hashCode = set.hashCode();
        final String text = set.toString();
        final boolean same = set.equals(new Object());
        set.findFirst();
        set.findLast();
        set.firstOrDefault(0);
        set.lastOrDefault(0);
        set.findFloor(1);
        set.findCeiling(1);
        set.findLower(1);
        set.findHigher(1);
        set.floorOrDefault(1, 0);
        set.ceilingOrDefault(1, 0);
        set.lowerOrDefault(1, 0);
        set.higherOrDefault(1, 0);
        set.pollFirst();
        set.pollLast();
        set.forEach(1, 9, value -> { });
        set.forEach(1, 9, SortedInterfacesCompileProbe::acceptInt);
        set.forEachWhile(1, 9, value -> true);
        set.forEachWhile(1, 9, SortedInterfacesCompileProbe::testInt);
        set.toArray(1, 9);
        set.stream(1, 9);
        set.forEachDescending(1, 9, value -> { });
        set.forEachWhileDescending(1, 9, value -> true);
        set.toArrayDescending(1, 9);
        set.streamDescending(1, 9);
        set.removeRange(1, 9);
        final SortedIntSet rangeView = set.range(1, 9);
        final SortedIntSet fromView = set.rangeFrom(1);
        final SortedIntSet upToView = set.rangeUpTo(9);
    }

    static void probeConcurrentSortedIntSet(ConcurrentSortedIntSet set) {
        final int[] elements = {1, 2};
        set.contains(1);
        set.containsAll(elements);
        set.containsAll(set);
        set.add(1);
        set.addAll(elements);
        set.addAll(set);
        set.addAll(List.of(1));
        set.remove(1);
        set.removeAll(elements);
        set.removeAll(set);
        set.retainAll(elements);
        set.retainAll(set);
        set.removeIf(value -> true);
        set.removeIf(SortedInterfacesCompileProbe::testInt);
        set.clear();
        set.size();
        set.isEmpty();
        set.forEach(value -> { });
        set.forEach(SortedInterfacesCompileProbe::acceptInt);
        set.forEachWhile(value -> true);
        set.forEachWhile(SortedInterfacesCompileProbe::testInt);
        set.iterator();
        set.stream();
        set.toArray();
        set.toArray(elements);
        final int hashCode = set.hashCode();
        final String text = set.toString();
        final boolean same = set.equals(new Object());
        set.findFirst();
        set.findLast();
        set.firstOrDefault(0);
        set.lastOrDefault(0);
        set.findFloor(1);
        set.findCeiling(1);
        set.findLower(1);
        set.findHigher(1);
        set.floorOrDefault(1, 0);
        set.ceilingOrDefault(1, 0);
        set.lowerOrDefault(1, 0);
        set.higherOrDefault(1, 0);
        set.pollFirst();
        set.pollLast();
        set.forEach(1, 9, value -> { });
        set.forEach(1, 9, SortedInterfacesCompileProbe::acceptInt);
        set.forEachWhile(1, 9, value -> true);
        set.forEachWhile(1, 9, SortedInterfacesCompileProbe::testInt);
        set.toArray(1, 9);
        set.stream(1, 9);
        set.forEachDescending(1, 9, value -> { });
        set.forEachWhileDescending(1, 9, value -> true);
        set.toArrayDescending(1, 9);
        set.streamDescending(1, 9);
        set.removeRange(1, 9);
        final ConcurrentSortedIntSet rangeView = set.range(1, 9);
        final ConcurrentSortedIntSet fromView = set.rangeFrom(1);
        final ConcurrentSortedIntSet upToView = set.rangeUpTo(9);
    }

    static void probeSortedLongLongMap(SortedLongLongMap map) {
        final long[] keys = {1L, 2L};
        final long[] values = {3L, 4L};
        map.getOrDefault(1L, 0L);
        map.containsKey(1L);
        map.find(1L);
        map.containsValue(2L);
        map.put(1L, 2L);
        map.putOrDefault(1L, 2L, 0L);
        map.putIfAbsent(1L, 2L);
        map.putIfAbsentOrDefault(1L, 2L, 0L);
        map.putAll(map);
        map.putAll(keys, values);
        map.putAll(Map.of(1L, 2L));
        map.remove(1L);
        map.removeOrDefault(1L, 0L);
        map.remove(1L, 2L);
        map.replace(1L, 2L);
        map.replaceOrDefault(1L, 2L, 0L);
        map.replace(1L, 2L, 3L);
        map.computeIfAbsent(1L, key -> key);
        map.computeIfAbsent(1L, SortedInterfacesCompileProbe::unary);
        map.merge(1L, 2L, (oldValue, newValue) -> newValue);
        map.merge(1L, 2L, SortedInterfacesCompileProbe::binary);
        map.addAndGet(1L, 2L);
        map.getAndAdd(1L, 2L);
        map.updateValue(1L, 0L, (key, value) -> value);
        map.updateValue(1L, 0L, SortedInterfacesCompileProbe::combine);
        map.compute(1L, 0L, (key, value) -> value);
        map.compute(1L, 0L, SortedInterfacesCompileProbe::combine);
        map.computeIfPresent(1L, 0L, (key, value) -> value);
        map.computeIfPresent(1L, 0L, SortedInterfacesCompileProbe::combine);
        map.computeOptional(1L, (key, value) -> value);
        map.computeOptional(1L, SortedInterfacesCompileProbe::optionalValue);
        map.size();
        map.isEmpty();
        map.clear();
        map.keysToArray();
        map.valuesToArray();
        map.forEach((key, value) -> { });
        map.forEach(SortedInterfacesCompileProbe::acceptPair);
        map.forEachWhile((key, value) -> true);
        map.forEachWhile(SortedInterfacesCompileProbe::testPair);
        map.removeIf((key, value) -> true);
        map.removeIf(SortedInterfacesCompileProbe::testPair);
        map.replaceAll((key, value) -> value);
        map.replaceAll(SortedInterfacesCompileProbe::combine);
        map.keyIterator();
        map.valueIterator();
        map.keyStream();
        map.valueStream();
        map.stream((key, value) -> key + value);
        map.stream(SortedInterfacesCompileProbe::describe);
        final int hashCode = map.hashCode();
        final String text = map.toString();
        final boolean same = map.equals(new Object());
        map.findFirstKey();
        map.findLastKey();
        map.firstKeyOrDefault(0L);
        map.lastKeyOrDefault(0L);
        map.findFloorKey(1L);
        map.findCeilingKey(1L);
        map.findLowerKey(1L);
        map.findHigherKey(1L);
        map.floorKeyOrDefault(1L, 0L);
        map.ceilingKeyOrDefault(1L, 0L);
        map.lowerKeyOrDefault(1L, 0L);
        map.higherKeyOrDefault(1L, 0L);
        map.pollFirst((key, value) -> { });
        map.pollFirst(SortedInterfacesCompileProbe::acceptPair);
        map.pollLast((key, value) -> { });
        map.pollLast(SortedInterfacesCompileProbe::acceptPair);
        map.forEach(1L, 9L, (key, value) -> { });
        map.forEach(1L, 9L, SortedInterfacesCompileProbe::acceptPair);
        map.forEachWhile(1L, 9L, (key, value) -> true);
        map.forEachWhile(1L, 9L, SortedInterfacesCompileProbe::testPair);
        map.keysToArray(1L, 9L);
        map.keyStream(1L, 9L);
        map.forEachDescending(1L, 9L, (key, value) -> { });
        map.forEachWhileDescending(1L, 9L, (key, value) -> true);
        map.keysToArrayDescending(1L, 9L);
        map.keyStreamDescending(1L, 9L);
        map.removeRange(1L, 9L);
        final SortedLongLongMap rangeView = map.range(1L, 9L);
        final SortedLongLongMap fromView = map.rangeFrom(1L);
        final SortedLongLongMap upToView = map.rangeUpTo(9L);
    }

    static void probeConcurrentSortedLongLongMap(ConcurrentSortedLongLongMap map) {
        final long[] keys = {1L, 2L};
        final long[] values = {3L, 4L};
        map.getOrDefault(1L, 0L);
        map.containsKey(1L);
        map.find(1L);
        map.containsValue(2L);
        map.put(1L, 2L);
        map.putOrDefault(1L, 2L, 0L);
        map.putIfAbsent(1L, 2L);
        map.putIfAbsentOrDefault(1L, 2L, 0L);
        map.putAll(map);
        map.putAll(keys, values);
        map.putAll(Map.of(1L, 2L));
        map.remove(1L);
        map.removeOrDefault(1L, 0L);
        map.remove(1L, 2L);
        map.replace(1L, 2L);
        map.replaceOrDefault(1L, 2L, 0L);
        map.replace(1L, 2L, 3L);
        map.computeIfAbsent(1L, key -> key);
        map.computeIfAbsent(1L, SortedInterfacesCompileProbe::unary);
        map.merge(1L, 2L, (oldValue, newValue) -> newValue);
        map.merge(1L, 2L, SortedInterfacesCompileProbe::binary);
        map.addAndGet(1L, 2L);
        map.getAndAdd(1L, 2L);
        map.updateValue(1L, 0L, (key, value) -> value);
        map.updateValue(1L, 0L, SortedInterfacesCompileProbe::combine);
        map.compute(1L, 0L, (key, value) -> value);
        map.compute(1L, 0L, SortedInterfacesCompileProbe::combine);
        map.computeIfPresent(1L, 0L, (key, value) -> value);
        map.computeIfPresent(1L, 0L, SortedInterfacesCompileProbe::combine);
        map.computeOptional(1L, (key, value) -> value);
        map.computeOptional(1L, SortedInterfacesCompileProbe::optionalValue);
        map.size();
        map.isEmpty();
        map.clear();
        map.keysToArray();
        map.valuesToArray();
        map.forEach((key, value) -> { });
        map.forEach(SortedInterfacesCompileProbe::acceptPair);
        map.forEachWhile((key, value) -> true);
        map.forEachWhile(SortedInterfacesCompileProbe::testPair);
        map.removeIf((key, value) -> true);
        map.removeIf(SortedInterfacesCompileProbe::testPair);
        map.replaceAll((key, value) -> value);
        map.replaceAll(SortedInterfacesCompileProbe::combine);
        map.keyIterator();
        map.valueIterator();
        map.keyStream();
        map.valueStream();
        map.stream((key, value) -> key + value);
        map.stream(SortedInterfacesCompileProbe::describe);
        final int hashCode = map.hashCode();
        final String text = map.toString();
        final boolean same = map.equals(new Object());
        map.findFirstKey();
        map.findLastKey();
        map.firstKeyOrDefault(0L);
        map.lastKeyOrDefault(0L);
        map.findFloorKey(1L);
        map.findCeilingKey(1L);
        map.findLowerKey(1L);
        map.findHigherKey(1L);
        map.floorKeyOrDefault(1L, 0L);
        map.ceilingKeyOrDefault(1L, 0L);
        map.lowerKeyOrDefault(1L, 0L);
        map.higherKeyOrDefault(1L, 0L);
        map.pollFirst((key, value) -> { });
        map.pollFirst(SortedInterfacesCompileProbe::acceptPair);
        map.pollLast((key, value) -> { });
        map.pollLast(SortedInterfacesCompileProbe::acceptPair);
        map.forEach(1L, 9L, (key, value) -> { });
        map.forEach(1L, 9L, SortedInterfacesCompileProbe::acceptPair);
        map.forEachWhile(1L, 9L, (key, value) -> true);
        map.forEachWhile(1L, 9L, SortedInterfacesCompileProbe::testPair);
        map.keysToArray(1L, 9L);
        map.keyStream(1L, 9L);
        map.forEachDescending(1L, 9L, (key, value) -> { });
        map.forEachWhileDescending(1L, 9L, (key, value) -> true);
        map.keysToArrayDescending(1L, 9L);
        map.keyStreamDescending(1L, 9L);
        map.removeRange(1L, 9L);
        final ConcurrentSortedLongLongMap rangeView = map.range(1L, 9L);
        final ConcurrentSortedLongLongMap fromView = map.rangeFrom(1L);
        final ConcurrentSortedLongLongMap upToView = map.rangeUpTo(9L);
    }
}
