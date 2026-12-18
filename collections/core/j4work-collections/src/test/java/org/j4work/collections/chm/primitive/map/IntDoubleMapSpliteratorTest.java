// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Spliterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.Supplier;
import java.util.function.IntConsumer;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.junit.jupiter.api.Test;

/**
 * The spliterators of the keys, of the values and of the mapped mappings of {@code IntDoubleConcurrentHashMap},
 * which the key stream, the value stream and the mapped stream of the map are built on, tried at the sizes 0, 1 and
 * 10,000: advancing to the end, traversing the rest after three advances and traversing the parts of a recursive split
 * all give what {@code forEach} gives, the characteristics are the same in every split part, the size estimate is the
 * size and halves at a split, a null action is refused by name, and readers that traverse a full split tree while a
 * writer changes another range of keys see every stable key exactly once. The mapped spliterator reports exactly
 * {@code CONCURRENT}, calls its function once for each mapping and only when traversed, and hands a null result on as
 * an element.
 */
class IntDoubleMapSpliteratorTest {

    private static final int LARGE_SIZE = 10_000;
    private static final int[] SIZES = {0, 1, LARGE_SIZE};
    private static final int ADVANCES_BEFORE_THE_REST = 3;
    private static final int STABLE_KEYS = 2_000;
    private static final int CHANGING_KEYS = 1_000;
    private static final int READERS = 4;
    private static final int TRAVERSALS_PER_READER = 30;
    private static final int KEY_CHARACTERISTICS = Spliterator.DISTINCT | Spliterator.CONCURRENT | Spliterator.NONNULL;
    private static final int VALUE_CHARACTERISTICS = Spliterator.CONCURRENT | Spliterator.NONNULL;
    private static final int MAPPED_CHARACTERISTICS = Spliterator.CONCURRENT;
    private static final IntConsumer NULL_KEY_ACTION = null;
    private static final DoubleConsumer NULL_VALUE_ACTION = null;

    private static IntDoubleConcurrentHashMap filled(int size) {
        final IntDoubleConcurrentHashMap map = new IntDoubleConcurrentHashMap();
        for (int index = 0; index < size; index++) {
            map.put(index, value(index));
        }
        return map;
    }

    private static double value(int index) {
        return (double) (index * 10);
    }

    private static List<Object> keysByForEach(int size) {
        final List<Object> keys = new ArrayList<>();
        filled(size).forEach((key, value) -> keys.add(key));
        return sortedByText(keys);
    }

    private static List<Object> valuesByForEach(int size) {
        final List<Object> values = new ArrayList<>();
        filled(size).forEach((key, value) -> values.add(value));
        return sortedByText(values);
    }

    private static int traverseRepeatedly(Supplier<Spliterator.OfInt> supplier) {
        for (int traversal = 0; traversal < TRAVERSALS_PER_READER; traversal++) {
            final Set<Object> seen = new HashSet<>();
            for (final Spliterator<Integer> leaf : splitUntilNothingSplits(supplier.get(), KEY_CHARACTERISTICS)) {
                leaf.forEachRemaining(key -> assertTrue(seen.add(key), () -> "seen twice: " + key));
            }
            for (int key = 0; key < STABLE_KEYS; key++) {
                assertTrue(seen.contains(Integer.valueOf(key)), "a stable key was not seen: " + key);
            }
        }
        return TRAVERSALS_PER_READER;
    }

    private static List<Object> expectedKeys(int size) {
        final List<Object> keys = new ArrayList<>();
        for (int index = 0; index < size; index++) {
            keys.add(Integer.valueOf(index));
        }
        return keys;
    }

    private static List<Object> sortedByText(List<Object> elements) {
        elements.sort(Comparator.comparing(Object::toString));
        return elements;
    }

    private static <T> List<Object> advanceToTheEnd(Spliterator<T> spliterator) {
        final List<Object> seen = new ArrayList<>();
        boolean advanced = spliterator.tryAdvance(seen::add);
        while (advanced) {
            advanced = spliterator.tryAdvance(seen::add);
        }
        final int countAtTheEnd = seen.size();
        assertFalse(spliterator.tryAdvance(seen::add), "tryAdvance after the end");
        assertEquals(countAtTheEnd, seen.size());
        return sortedByText(seen);
    }

    private static <T> List<Object> advanceThreeTimesThenTraverseTheRest(Spliterator<T> spliterator, int size) {
        final List<Object> seen = new ArrayList<>();
        for (int count = 0; count < ADVANCES_BEFORE_THE_REST; count++) {
            final boolean advanced = spliterator.tryAdvance(seen::add);
            assertEquals(count < size, advanced, "advance number " + count);
        }
        spliterator.forEachRemaining(seen::add);
        return sortedByText(seen);
    }

    private static <T> List<Spliterator<T>> splitUntilNothingSplits(Spliterator<T> root, int characteristics) {
        final List<Spliterator<T>> leaves = new ArrayList<>();
        final Deque<Spliterator<T>> pending = new ArrayDeque<>();
        pending.push(root);
        while (!pending.isEmpty()) {
            final Spliterator<T> current = pending.pop();
            final Spliterator<T> prefix = current.trySplit();
            if (prefix == null) {
                leaves.add(current);
            } else {
                assertEquals(characteristics, prefix.characteristics(), "characteristics of a split part");
                assertEquals(characteristics, current.characteristics(), "characteristics after a split");
                pending.push(current);
                pending.push(prefix);
            }
        }
        return leaves;
    }

    private static <T> List<Object> traverseTheSplitTree(Spliterator<T> root, int characteristics) {
        final List<Object> seen = new ArrayList<>();
        for (final Spliterator<T> leaf : splitUntilNothingSplits(root, characteristics)) {
            leaf.forEachRemaining(seen::add);
        }
        return sortedByText(seen);
    }

    private static <T> void assertTheEstimateIsTheSizeAndHalvesAtASplit(
            Supplier<? extends Spliterator<T>> supplier, int size) {
        final Spliterator<T> root = supplier.get();
        assertEquals(size, root.estimateSize());
        final Spliterator<T> prefix = root.trySplit();
        if (size == LARGE_SIZE) {
            assertNotNull(prefix, "a large map splits");
        }
        if (prefix != null) {
            assertEquals(size / 2, root.estimateSize());
            assertEquals(size / 2, prefix.estimateSize());
        }
    }

    private static <T> void assertTheContract(
            Supplier<? extends Spliterator<T>> supplier, int size, int characteristics, List<Object> expected) {
        assertEquals(characteristics, supplier.get().characteristics());
        assertEquals(expected, advanceToTheEnd(supplier.get()));
        assertEquals(expected, advanceThreeTimesThenTraverseTheRest(supplier.get(), size));
        assertEquals(expected, traverseTheSplitTree(supplier.get(), characteristics));
        assertTheEstimateIsTheSizeAndHalvesAtASplit(supplier, size);
    }

    @Test
    void theKeySpliteratorHoldsWhatForEachGivesWhicheverWayItIsTraversed() {
        for (final int size : SIZES) {
            assertEquals(sortedByText(expectedKeys(size)), keysByForEach(size));
            assertTheContract(() -> filled(size).newKeySpliterator(), size, KEY_CHARACTERISTICS,
                    keysByForEach(size));
        }
    }

    @Test
    void theValueSpliteratorHoldsWhatForEachGivesWhicheverWayItIsTraversed() {
        for (final int size : SIZES) {
            assertTheContract(() -> filled(size).newValueSpliterator(), size, VALUE_CHARACTERISTICS,
                    valuesByForEach(size));
        }
    }

    @Test
    void aNullActionIsRefusedAndNamed() {
        assertEquals("action", assertThrows(NullPointerException.class,
                () -> filled(1).newKeySpliterator().tryAdvance(NULL_KEY_ACTION)).getMessage());
        assertEquals("action", assertThrows(NullPointerException.class,
                () -> filled(1).newKeySpliterator().forEachRemaining(NULL_KEY_ACTION)).getMessage());
        assertEquals("action", assertThrows(NullPointerException.class,
                () -> filled(1).newValueSpliterator().tryAdvance(NULL_VALUE_ACTION)).getMessage());
        assertEquals("action", assertThrows(NullPointerException.class,
                () -> filled(1).newValueSpliterator().forEachRemaining(NULL_VALUE_ACTION)).getMessage());
    }

    @Test
    void readersOfAFullSplitTreeSeeEveryStableKeyOnceWhileAWriterChangesAnotherRange() throws Exception {
        final IntDoubleConcurrentHashMap map = filled(STABLE_KEYS);
        final AtomicBoolean writing = new AtomicBoolean(true);
        final ExecutorService executor = Executors.newFixedThreadPool(READERS + 1);
        try {
            final Future<?> writer = executor.submit(() -> {
                while (writing.get()) {
                    for (int key = STABLE_KEYS; key < STABLE_KEYS + CHANGING_KEYS; key++) {
                        map.put(key, value(key));
                    }
                    for (int key = STABLE_KEYS; key < STABLE_KEYS + CHANGING_KEYS; key++) {
                        map.remove(key);
                    }
                }
            });
            final List<Future<Integer>> readers = new ArrayList<>();
            for (int reader = 0; reader < READERS; reader++) {
                readers.add(executor.submit(() -> traverseRepeatedly(() -> map.newKeySpliterator())));
            }
            for (final Future<Integer> reader : readers) {
                assertEquals(TRAVERSALS_PER_READER, reader.get().intValue());
            }
            writing.set(false);
            assertNull(writer.get());
        } finally {
            executor.shutdownNow();
        }
    }

    private static List<Object> mappingsByForEach(int size) {
        final List<Object> mappings = new ArrayList<>();
        filled(size).forEach((key, value) -> mappings.add(key + "=" + value));
        return sortedByText(mappings);
    }

    private static Spliterator<String> mappedSpliterator(int size) {
        return filled(size).newMappedSpliterator((key, value) -> key + "=" + value);
    }

    @Test
    void theMappedSpliteratorReportsExactlyConcurrent() {
        for (final int size : SIZES) {
            assertEquals(MAPPED_CHARACTERISTICS, mappedSpliterator(size).characteristics());
        }
    }

    @Test
    void theMappedSpliteratorAdvancedToTheEndHoldsWhatForEachGivesThroughTheSameFunction() {
        for (final int size : SIZES) {
            assertEquals(mappingsByForEach(size), advanceToTheEnd(mappedSpliterator(size)));
        }
    }

    @Test
    void theMappedSpliteratorTraversedAfterThreeAdvancesHoldsWhatForEachGives() {
        for (final int size : SIZES) {
            assertEquals(mappingsByForEach(size), advanceThreeTimesThenTraverseTheRest(mappedSpliterator(size), size));
        }
    }

    @Test
    void theMappedSplitTreeHoldsWhatForEachGivesThroughTheSameFunction() {
        for (final int size : SIZES) {
            assertEquals(mappingsByForEach(size),
                    traverseTheSplitTree(mappedSpliterator(size), MAPPED_CHARACTERISTICS));
        }
    }

    @Test
    void aParallelStreamOfTheMappedSpliteratorHoldsWhatForEachGives() {
        for (final int size : SIZES) {
            final List<Object> collected = new ArrayList<>(
                    StreamSupport.stream(mappedSpliterator(size), true).collect(Collectors.toList()));
            assertEquals(mappingsByForEach(size), sortedByText(collected));
        }
    }

    @Test
    void theMappedSpliteratorEstimatesTheSizeAndHalvesItAtASplit() {
        for (final int size : SIZES) {
            assertTheEstimateIsTheSizeAndHalvesAtASplit(() -> mappedSpliterator(size), size);
        }
    }

    @Test
    void theMappedSplitTreeCallsTheMapperExactlyOnceForEveryMapping() {
        for (final int size : SIZES) {
            final AtomicInteger calls = new AtomicInteger();
            final Spliterator<String> root = filled(size).newMappedSpliterator((key, value) -> {
                calls.incrementAndGet();
                return key + "=" + value;
            });
            final List<Object> seen = traverseTheSplitTree(root, MAPPED_CHARACTERISTICS);
            assertEquals(size, calls.get());
            assertEquals(size, seen.size());
            assertEquals(size, new HashSet<>(seen).size());
        }
    }

    @Test
    void aNullResultOfTheMapperIsAnElementOfTheMappedSpliterator() {
        for (final int size : SIZES) {
            final Spliterator<Object> spliterator = filled(size).newMappedSpliterator((key, value) -> null);
            final AtomicInteger nullElements = new AtomicInteger();
            final AtomicInteger elements = new AtomicInteger();
            spliterator.forEachRemaining(element -> {
                elements.incrementAndGet();
                if (element == null) {
                    nullElements.incrementAndGet();
                }
            });
            assertEquals(size, elements.get());
            assertEquals(size, nullElements.get());
        }
    }

    @Test
    void theMapperIsNotCalledBeforeTheMappedSpliteratorIsTraversed() {
        final AtomicInteger calls = new AtomicInteger();
        final Spliterator<String> spliterator = filled(LARGE_SIZE).newMappedSpliterator((key, value) -> {
            calls.incrementAndGet();
            return key + "=" + value;
        });
        assertEquals(0, calls.get());
        final Spliterator<String> prefix = spliterator.trySplit();
        assertNotNull(prefix, "a large map splits");
        assertEquals(0, calls.get());
        final List<Object> seen = new ArrayList<>();
        assertTrue(spliterator.tryAdvance(seen::add));
        assertEquals(1, calls.get());
    }

    @Test
    void aNullActionOfTheMappedSpliteratorIsRefusedAndNamed() {
        final Consumer<String> nullAction = null;
        assertEquals("action", assertThrows(NullPointerException.class,
                () -> mappedSpliterator(1).tryAdvance(nullAction)).getMessage());
        assertEquals("action", assertThrows(NullPointerException.class,
                () -> mappedSpliterator(1).forEachRemaining(nullAction)).getMessage());
    }
}
