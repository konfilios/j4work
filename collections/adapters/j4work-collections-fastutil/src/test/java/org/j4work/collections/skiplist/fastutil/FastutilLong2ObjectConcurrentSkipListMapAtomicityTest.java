// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.AbstractLong2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectFunction;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectSortedMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.ObjIntConsumer;
import java.util.function.LongFunction;
import org.j4work.collections.chm.fastutil.ParallelRun;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * Several threads start together on one map, or on a view of it, and the outcome is exact: {@code putIfAbsent} and
 * {@code remove(key, value)} have one winner per key, every form of {@code computeIfAbsent} enters one value that all
 * threads then get, and the sums of {@code merge}, {@code compute} and {@code computeIfPresent}, whose functions may
 * run again, lose no increment; the boxed methods are held to the same. Traversals beside writers never throw and never
 * pair a key with a value it never had.
 */
class FastutilLong2ObjectConcurrentSkipListMapAtomicityTest {

    private static final int THREADS = 8;
    private static final int KEY_COUNT = 100;
    private static final int ROUNDS = 200;
    private static final int WRITING_THREADS = 4;
    private static final int NULL_EVERY = 3;
    private static final long VIEW_START = 10;
    private static final long VIEW_END = 90;
    private static final Integer ONE = 1;
    private static final Integer SUM = THREADS * ROUNDS;

    /**
     * An empty map, and an empty view over every key of the test.
     */
    private static <V extends @Nullable Object> List<Long2ObjectSortedMap<V>> targets() {
        return List.of(new FastutilLong2ObjectConcurrentSkipListMap<V>(),
                new FastutilLong2ObjectConcurrentSkipListMap<V>().subMap((long) 0, (long) KEY_COUNT));
    }

    private static List<Long2ObjectSortedMap<String>> textTargets() {
        return targets();
    }

    private static List<Long2ObjectSortedMap<@Nullable String>> nullableTextTargets() {
        return targets();
    }

    private static List<Long2ObjectSortedMap<Integer>> numberTargets() {
        return targets();
    }

    private static List<Long2ObjectSortedMap<@Nullable Integer>> nullableNumberTargets() {
        return targets();
    }

    private static long key(int index) {
        return index;
    }

    private static Long boxedKey(int index) {
        return Long.valueOf(key(index));
    }

    /**
     * The value that the filled maps give the key; every third key has a null value.
     */
    @Nullable
    private static String valueOfKey(long key) {
        return key % NULL_EVERY == 0 ? null : Long2ObjectSortedMapData.derivedFrom(key);
    }

    private static void fill(Long2ObjectSortedMap<@Nullable String> map) {
        for (int index = 0; index < KEY_COUNT; index++) {
            map.put(key(index), valueOfKey(key(index)));
        }
    }

    private static void assertEveryCountIsOne(AtomicIntegerArray counts) {
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(1, counts.get(index), "count of key " + index);
        }
    }

    /**
     * Runs the update of one key by every thread, for every key and round, and expects the exact sum.
     */
    private static void assertExactSums(ObjIntConsumer<Long2ObjectSortedMap<Integer>> addOne) {
        for (final Long2ObjectSortedMap<Integer> map : numberTargets()) {
            ParallelRun.run(THREADS, thread -> {
                for (int round = 0; round < ROUNDS; round++) {
                    for (int index = 0; index < KEY_COUNT; index++) {
                        addOne.accept(map, index);
                    }
                }
            });
            for (int index = 0; index < KEY_COUNT; index++) {
                assertEquals(SUM, map.get(key(index)), "value of key " + index);
            }
        }
    }

    @Test
    void putIfAbsentHasExactlyOneWinnerPerKey() {
        for (final Long2ObjectSortedMap<String> map : textTargets()) {
            map.defaultReturnValue("absent");
            final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
            final AtomicIntegerArray winningThread = new AtomicIntegerArray(KEY_COUNT);
            ParallelRun.run(THREADS, thread -> {
                for (int index = 0; index < KEY_COUNT; index++) {
                    if ("absent".equals(map.putIfAbsent(key(index), "thread " + thread))) {
                        winners.incrementAndGet(index);
                        winningThread.set(index, thread);
                    }
                }
            });
            assertEveryCountIsOne(winners);
            for (int index = 0; index < KEY_COUNT; index++) {
                assertEquals("thread " + winningThread.get(index), map.get(key(index)));
            }
        }
    }

    @Test
    void theBoxedPutIfAbsentHasExactlyOneWinnerPerKeyAlsoOverANullValue() {
        for (final Long2ObjectSortedMap<@Nullable String> map : nullableTextTargets()) {
            for (int index = 0; index < KEY_COUNT; index += 2) {
                map.put(key(index), null);
            }
            final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
            ParallelRun.run(THREADS, thread -> {
                for (int index = 0; index < KEY_COUNT; index++) {
                    if (map.putIfAbsent(boxedKey(index), "value") == null) {
                        winners.incrementAndGet(index);
                    }
                }
            });
            assertEveryCountIsOne(winners);
        }
    }

    @Test
    void removingAnEntryByKeyAndValueHasExactlyOneWinnerPerKey() {
        for (final Long2ObjectSortedMap<@Nullable String> map : nullableTextTargets()) {
            fill(map);
            final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
            ParallelRun.run(THREADS, thread -> {
                for (int index = 0; index < KEY_COUNT; index++) {
                    final String value = valueOfKey(key(index));
                    final Object boxedKey = boxedKey(index);
                    if (thread % 2 == 0 ? map.remove(key(index), value) : map.remove(boxedKey, value)) {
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
            BiPredicate<Long2ObjectSortedMap<@Nullable String>, Long2ObjectMap.Entry<@Nullable String>> removal) {
        for (int round = 0; round < ROUNDS; round++) {
            for (final Long2ObjectSortedMap<@Nullable String> map
                    : nullableTextTargets()) {
                fill(map);
                final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
                ParallelRun.run(THREADS, thread -> {
                    for (int index = 0; index < KEY_COUNT; index++) {
                        final String value = valueOfKey(key(index));
                        final boolean won = thread % 2 == 0
                                ? map.replace(key(index), value, "replaced")
                                : removal.test(map, new AbstractLong2ObjectMap.BasicEntry<@Nullable String>(
                                        key(index), value));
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
        assertRemovedOnlyWithItsValue((map, entry) -> map.remove(entry.getLongKey(), entry.getValue()));
        assertRemovedOnlyWithItsValue((map, entry) -> map.long2ObjectEntrySet().remove(entry));
    }

    /**
     * The values of the keys differ, so each value is removed by exactly one call.
     */
    @Test
    void theRemovalOfAValueFromTheValuesTakesOneEntryForOneThread() {
        for (final Long2ObjectSortedMap<String> map : textTargets()) {
            for (int index = 0; index < KEY_COUNT; index++) {
                map.put(key(index), Long2ObjectSortedMapData.derivedFrom(key(index)));
            }
            final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
            ParallelRun.run(THREADS, thread -> {
                for (int index = 0; index < KEY_COUNT; index++) {
                    if (map.values().remove(Long2ObjectSortedMapData.derivedFrom(key(index)))) {
                        winners.incrementAndGet(index);
                    }
                }
            });
            assertEveryCountIsOne(winners);
            assertTrue(map.isEmpty());
        }
    }

    @Test
    void theBoxedRemoveReturnsEachValueToOneThread() {
        for (final Long2ObjectSortedMap<String> map : textTargets()) {
            for (int index = 0; index < KEY_COUNT; index++) {
                map.put(key(index), "value");
            }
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
            Function<Long2ObjectSortedMap<Integer>, BiFunction<Long, Integer, Integer>> computeIfAbsent) {
        for (final Long2ObjectSortedMap<Integer> map : numberTargets()) {
            final AtomicIntegerArray[] results = new AtomicIntegerArray[THREADS];
            for (int thread = 0; thread < THREADS; thread++) {
                results[thread] = new AtomicIntegerArray(KEY_COUNT);
            }
            ParallelRun.run(THREADS, thread -> {
                for (int index = 0; index < KEY_COUNT; index++) {
                    final Integer offered = Integer.valueOf(thread + 1);
                    results[thread].set(index, computeIfAbsent.apply(map).apply(boxedKey(index), offered).intValue());
                }
            });
            for (int index = 0; index < KEY_COUNT; index++) {
                for (int thread = 0; thread < THREADS; thread++) {
                    assertEquals(map.get(key(index)).intValue(), results[thread].get(index), "key " + index);
                }
            }
        }
    }

    @Test
    void everyFormOfComputeIfAbsentGivesAllThreadsTheOneValueEntered() {
        assertOneValueForAll(map -> (key, offered) -> {
            final LongFunction<Integer> function = given -> offered;
            return map.computeIfAbsent(key.longValue(), function);
        });
        assertOneValueForAll(map -> (key, offered) -> {
            final Long2ObjectFunction<Integer> function = given -> offered;
            return map.computeIfAbsent(key.longValue(), function);
        });
        assertOneValueForAll(map -> (key, offered) -> {
            final Function<Long, Integer> function = given -> offered;
            return map.computeIfAbsent(key, function);
        });
    }

    @Test
    void theSumsOfEveryFormOfMergeAreExact() {
        final BiFunction<Integer, Integer, Integer> add = (old, given) -> old + given;
        assertExactSums((map, index) -> map.merge(key(index), ONE, add));
        assertExactSums((map, index) -> map.merge(boxedKey(index), ONE, add));
    }

    @Test
    void theSumsOfComputeAreExact() {
        final BiFunction<Long, @Nullable Integer, Integer> addOne = (given, old) -> old == null ? ONE : old + ONE;
        assertExactSums((map, index) -> map.compute(key(index), addOne));
        assertExactSums((map, index) -> map.compute(boxedKey(index), addOne));
    }

    /**
     * A key with a null value is present for the method with a primitive key, so its function starts the sum from it.
     */
    @Test
    void theSumsOfComputeIfPresentStartedOnNullValuesAreExact() {
        final BiFunction<Long, @Nullable Integer, Integer> addOne = (given, old) -> old == null ? ONE : old + ONE;
        for (final Long2ObjectSortedMap<@Nullable Integer> map
                : nullableNumberTargets()) {
            for (int index = 0; index < KEY_COUNT; index++) {
                map.put(key(index), null);
            }
            ParallelRun.run(THREADS, thread -> {
                for (int round = 0; round < ROUNDS; round++) {
                    for (int index = 0; index < KEY_COUNT; index++) {
                        map.computeIfPresent(key(index), addOne);
                    }
                }
            });
            for (int index = 0; index < KEY_COUNT; index++) {
                assertEquals(SUM, map.get(key(index)), "value of key " + index);
            }
        }
    }

    // ---- traversals beside writers ----

    private static void write(Long2ObjectSortedMap<@Nullable String> map, int thread) {
        for (int round = 0; round < ROUNDS; round++) {
            for (int index = thread; index < KEY_COUNT; index += WRITING_THREADS) {
                if (round % 2 == 0) {
                    map.remove(key(index));
                } else {
                    map.put(key(index), valueOfKey(key(index)));
                }
            }
        }
    }

    private static void assertDerived(Long2ObjectMap.Entry<@Nullable String> entry) {
        assertEquals(valueOfKey(entry.getLongKey()), entry.getValue());
    }

    private static void walkBothWays(ObjectBidirectionalIterator<Long2ObjectMap.Entry<@Nullable String>> iterator) {
        while (iterator.hasNext()) {
            assertDerived(iterator.next());
        }
        while (iterator.hasPrevious()) {
            assertDerived(iterator.previous());
        }
    }

    private static void besideWriters(
            FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map, Runnable reader) {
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
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map =
                new FastutilLong2ObjectConcurrentSkipListMap<>();
        final Long2ObjectSortedMap<@Nullable String> view = map.subMap(VIEW_START, VIEW_END);
        besideWriters(map, () -> {
            walkBothWays(map.long2ObjectEntrySet().iterator());
            walkBothWays(view.long2ObjectEntrySet().iterator());
            walkBothWays(Long2ObjectSortedMapData.fastOrPlain(view));
        });
    }

    @Test
    void theWholeTraversalsOfAViewThatShrinksNeverThrow() {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map =
                new FastutilLong2ObjectConcurrentSkipListMap<>();
        final Long2ObjectSortedMap<@Nullable String> view = map.subMap(VIEW_START, VIEW_END);
        besideWriters(map, () -> {
            assertTrue(view.toString().startsWith("{"));
            assertTrue(view.keySet().toLongArray().length <= KEY_COUNT);
            assertTrue(view.keySet().toString().startsWith("{"));
            assertTrue(view.values().toArray().length <= KEY_COUNT);
            assertTrue(view.values().toString().startsWith("{"));
            assertTrue(view.long2ObjectEntrySet().toArray().length <= KEY_COUNT);
            assertTrue(view.long2ObjectEntrySet().toString().startsWith("{"));
            final int unusedHashCode = view.hashCode() + view.keySet().hashCode()
                    + view.long2ObjectEntrySet().hashCode();
            final boolean unusedEquality = view.equals(map);
        });
    }
}
