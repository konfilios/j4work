// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.AbstractInt2DoubleMap;
import it.unimi.dsi.fastutil.ints.Int2DoubleFunction;
import it.unimi.dsi.fastutil.ints.Int2DoubleMap;
import it.unimi.dsi.fastutil.ints.Int2DoubleSortedMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.IntToDoubleFunction;
import java.util.function.DoubleBinaryOperator;
import java.util.function.ObjIntConsumer;
import org.j4work.collections.chm.fastutil.ParallelRun;
import org.junit.jupiter.api.Test;

/**
 * Several threads start together on one map, or on a view of it, and the outcome is exact: {@code putIfAbsent} and
 * {@code remove(key, value)} have one winner per key, every form of {@code computeIfAbsent} enters one value that all
 * threads then get, and the sums of {@code addTo}, {@code merge} and {@code compute} lose no increment; the boxed
 * methods are held to the same. Traversals beside writers never throw and never pair a key with a value it never had.
 */
class FastutilInt2DoubleConcurrentSkipListMapAtomicityTest {

    private static final int THREADS = 8;
    private static final int KEY_COUNT = 100;
    private static final int ROUNDS = 200;
    private static final int WRITING_THREADS = 4;
    private static final int VIEW_START = 10;
    private static final int VIEW_END = 90;
    private static final double ONE = 1;
    private static final double SUM = THREADS * ROUNDS;

    /**
     * An empty map, and an empty view over every key of the test.
     */
    private static List<Int2DoubleSortedMap> targets() {
        return List.of(new FastutilInt2DoubleConcurrentSkipListMap(),
                new FastutilInt2DoubleConcurrentSkipListMap().subMap((int) 0, (int) KEY_COUNT));
    }

    private static int key(int index) {
        return index;
    }

    private static Integer boxedKey(int index) {
        return Integer.valueOf(key(index));
    }

    private static void fill(Int2DoubleSortedMap map) {
        for (int index = 0; index < KEY_COUNT; index++) {
            map.put(key(index), Int2DoubleSortedMapData.derivedFrom(key(index)));
        }
    }

    private static void assertEveryCountIsOne(AtomicIntegerArray counts) {
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(1, counts.get(index), "count of key " + index);
        }
    }

    private static void assertEveryValue(Int2DoubleSortedMap map, double expected) {
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(expected, map.get(key(index)), "value of key " + index);
        }
    }

    /**
     * Runs the update of one key by every thread, for every key and round, and expects the exact sum.
     */
    private static void assertExactSums(ObjIntConsumer<Int2DoubleSortedMap> addOne) {
        for (final Int2DoubleSortedMap map : targets()) {
            ParallelRun.run(THREADS, thread -> {
                for (int round = 0; round < ROUNDS; round++) {
                    for (int index = 0; index < KEY_COUNT; index++) {
                        addOne.accept(map, index);
                    }
                }
            });
            assertEveryValue(map, SUM);
        }
    }

    @Test
    void putIfAbsentHasExactlyOneWinnerPerKey() {
        for (final Int2DoubleSortedMap map : targets()) {
            final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
            final AtomicIntegerArray winningValue = new AtomicIntegerArray(KEY_COUNT);
            ParallelRun.run(THREADS, thread -> {
                for (int index = 0; index < KEY_COUNT; index++) {
                    if (map.putIfAbsent(key(index), (double) (thread + 1)) == 0) {
                        winners.incrementAndGet(index);
                        winningValue.set(index, thread + 1);
                    }
                }
            });
            assertEveryCountIsOne(winners);
            for (int index = 0; index < KEY_COUNT; index++) {
                assertEquals(winningValue.get(index), (int) map.get(key(index)));
            }
        }
    }

    @Test
    void theBoxedPutIfAbsentHasExactlyOneWinnerPerKey() {
        for (final Int2DoubleSortedMap map : targets()) {
            final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
            ParallelRun.run(THREADS, thread -> {
                for (int index = 0; index < KEY_COUNT; index++) {
                    if (map.putIfAbsent(boxedKey(index), Double.valueOf(ONE)) == null) {
                        winners.incrementAndGet(index);
                    }
                }
            });
            assertEveryCountIsOne(winners);
        }
    }

    @Test
    void removingAnEntryByKeyAndValueHasExactlyOneWinnerPerKey() {
        for (final Int2DoubleSortedMap map : targets()) {
            fill(map);
            final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
            ParallelRun.run(THREADS, thread -> {
                for (int index = 0; index < KEY_COUNT; index++) {
                    final double value = Int2DoubleSortedMapData.derivedFrom(key(index));
                    final Object boxedValue = Double.valueOf(value);
                    final Object boxedKey = boxedKey(index);
                    if (thread % 2 == 0 ? map.remove(key(index), value) : map.remove(boxedKey, boxedValue)) {
                        winners.incrementAndGet(index);
                    }
                }
            });
            assertEveryCountIsOne(winners);
            assertTrue(map.isEmpty());
        }
    }

    /**
     * Half of the threads replace the one value, the others remove the entry that has it: only one call per key may
     * succeed, so a removal that checks the value first and removes the key afterwards is found.
     */
    private static void assertRemovedOnlyWithItsValue(
            BiPredicate<Int2DoubleSortedMap, Int2DoubleMap.Entry> removal) {
        for (int round = 0; round < ROUNDS; round++) {
            for (final Int2DoubleSortedMap map : targets()) {
                fill(map);
                final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
                ParallelRun.run(THREADS, thread -> {
                    for (int index = 0; index < KEY_COUNT; index++) {
                        final double value = Int2DoubleSortedMapData.derivedFrom(key(index));
                        final boolean won = thread % 2 == 0
                                ? map.replace(key(index), value, (double) (value + 1))
                                : removal.test(map, new AbstractInt2DoubleMap.BasicEntry(key(index), value));
                        if (won) {
                            winners.incrementAndGet(index);
                        }
                    }
                });
                assertEveryCountIsOne(winners);
            }
        }
    }

    @Test
    void anEntryIsRemovedOnlyWhileItHasItsValue() {
        assertRemovedOnlyWithItsValue((map, entry) -> map.remove(entry.getIntKey(), entry.getDoubleValue()));
        assertRemovedOnlyWithItsValue((map, entry) -> map.int2DoubleEntrySet().remove(entry));
    }

    @Test
    void theBoxedRemoveReturnsEachValueToOneThread() {
        for (final Int2DoubleSortedMap map : targets()) {
            fill(map);
            final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
            ParallelRun.run(THREADS, thread -> {
                for (int index = 0; index < KEY_COUNT; index++) {
                    final Object boxedKey = boxedKey(index);
                    if (map.remove(boxedKey) != null) {
                        winners.incrementAndGet(index);
                    }
                }
            });
            assertEveryCountIsOne(winners);
        }
    }

    /**
     * Each thread offers a value of its own for a key; all of them must get the one that was entered.
     */
    private static void assertOneValueForAll(
            Function<Int2DoubleSortedMap, BiFunction<Integer, Double, Double>> computeIfAbsent) {
        for (final Int2DoubleSortedMap map : targets()) {
            final AtomicIntegerArray[] results = new AtomicIntegerArray[THREADS];
            for (int thread = 0; thread < THREADS; thread++) {
                results[thread] = new AtomicIntegerArray(KEY_COUNT);
            }
            ParallelRun.run(THREADS, thread -> {
                for (int index = 0; index < KEY_COUNT; index++) {
                    final Double offered = Double.valueOf(thread + 1);
                    results[thread].set(index, computeIfAbsent.apply(map).apply(boxedKey(index), offered).intValue());
                }
            });
            for (int index = 0; index < KEY_COUNT; index++) {
                for (int thread = 0; thread < THREADS; thread++) {
                    assertEquals((int) map.get(key(index)), results[thread].get(index), "key " + index);
                }
            }
        }
    }

    @Test
    void everyFormOfComputeIfAbsentGivesAllThreadsTheOneValueEntered() {
        assertOneValueForAll(map -> (key, offered) -> {
            final IntToDoubleFunction function = given -> offered;
            return map.computeIfAbsent(key.intValue(), function);
        });
        assertOneValueForAll(map -> (key, offered) -> {
            final Int2DoubleFunction function = given -> offered;
            return map.computeIfAbsent(key.intValue(), function);
        });
        assertOneValueForAll(map -> (key, offered) -> map.computeIfAbsentNullable(key.intValue(), given -> offered));
        assertOneValueForAll(map -> (key, offered) -> {
            final Function<Integer, Double> function = given -> offered;
            return map.computeIfAbsent(key, function);
        });
    }

    @Test
    void theSumsOfEveryFormOfMergeAreExact() {
        final DoubleBinaryOperator typed = (old, given) -> old + given;
        final BiFunction<Double, Double, Double> boxed = (old, given) -> old + given;
        assertExactSums((map, index) -> map.mergeDouble(key(index), ONE, typed));
        assertExactSums((map, index) -> map.merge(key(index), ONE, boxed));
        assertExactSums((map, index) -> map.merge(boxedKey(index), Double.valueOf(ONE), boxed));
    }

    @Test
    void theSumsOfComputeAreExact() {
        final BiFunction<Integer, Double, Double> addOne = (given, old) -> old == null ? ONE : old + ONE;
        assertExactSums((map, index) -> map.compute(key(index), addOne));
        assertExactSums((map, index) -> map.compute(boxedKey(index), addOne));
    }

    @Test
    void theSumsOfAddToAreExactAndStartAtTheDefaultReturnValue() {
        for (final double start : new double[] {0, 1000}) {
            final FastutilInt2DoubleConcurrentSkipListMap map = new FastutilInt2DoubleConcurrentSkipListMap();
            map.defaultReturnValue(start);
            ParallelRun.run(THREADS, thread -> {
                for (int round = 0; round < ROUNDS; round++) {
                    for (int index = 0; index < KEY_COUNT; index++) {
                        map.addTo(key(index), ONE);
                    }
                }
            });
            assertEveryValue(map, start + SUM);
        }
    }

    // ---- traversals beside writers ----

    private static void write(Int2DoubleSortedMap map, int thread) {
        for (int round = 0; round < ROUNDS; round++) {
            for (int index = thread; index < KEY_COUNT; index += WRITING_THREADS) {
                if (round % 2 == 0) {
                    map.remove(key(index));
                } else {
                    map.put(key(index), Int2DoubleSortedMapData.derivedFrom(key(index)));
                }
            }
        }
    }

    private static void assertDerived(Int2DoubleMap.Entry entry) {
        assertEquals(Int2DoubleSortedMapData.derivedFrom(entry.getIntKey()), entry.getDoubleValue());
    }

    private static void walkBothWays(ObjectBidirectionalIterator<Int2DoubleMap.Entry> iterator) {
        while (iterator.hasNext()) {
            assertDerived(iterator.next());
        }
        while (iterator.hasPrevious()) {
            assertDerived(iterator.previous());
        }
    }

    private static void besideWriters(FastutilInt2DoubleConcurrentSkipListMap map, Runnable reader) {
        fill(map);
        ParallelRun.run(THREADS, thread -> {
            if (thread < WRITING_THREADS) {
                write(map, thread);
                return;
            }
            for (int round = 0; round < ROUNDS; round++) {
                reader.run();
            }
        });
    }

    @Test
    void theEntriesBesideWritersKeepTheValueOfTheirKey() {
        final FastutilInt2DoubleConcurrentSkipListMap map = new FastutilInt2DoubleConcurrentSkipListMap();
        final Int2DoubleSortedMap view = map.subMap(VIEW_START, VIEW_END);
        besideWriters(map, () -> {
            walkBothWays(map.int2DoubleEntrySet().iterator());
            walkBothWays(view.int2DoubleEntrySet().iterator());
            walkBothWays(Int2DoubleSortedMapData.fastOrPlain(view));
        });
    }

    @Test
    void theWholeTraversalsOfAViewThatShrinksNeverThrow() {
        final FastutilInt2DoubleConcurrentSkipListMap map = new FastutilInt2DoubleConcurrentSkipListMap();
        final Int2DoubleSortedMap view = map.subMap(VIEW_START, VIEW_END);
        besideWriters(map, () -> {
            assertTrue(view.toString().startsWith("{"));
            assertTrue(view.keySet().toIntArray().length <= KEY_COUNT);
            assertTrue(view.keySet().toString().startsWith("{"));
            assertTrue(view.values().toDoubleArray().length <= KEY_COUNT);
            assertTrue(view.values().toString().startsWith("{"));
            assertTrue(view.int2DoubleEntrySet().toArray().length <= KEY_COUNT);
            assertTrue(view.int2DoubleEntrySet().toString().startsWith("{"));
            final int unusedHashCode = view.hashCode() + view.keySet().hashCode()
                    + view.int2DoubleEntrySet().hashCode();
            final boolean unusedEquality = view.equals(map);
        });
    }
}
