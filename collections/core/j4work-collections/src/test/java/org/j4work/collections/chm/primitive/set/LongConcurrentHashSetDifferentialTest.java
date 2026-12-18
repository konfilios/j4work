package org.j4work.collections.chm.primitive.set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.chm.primitive.map.KeyRange;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.PrimitiveIterator;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;

/**
 * Differential test of {@link LongConcurrentHashSet}: every method of the surface (both overloads of each bulk
 * method, the traversals, the iterator, both forms of {@code toArray}) is applied, in a seeded random sequence, to the
 * set under test and to a {@code ConcurrentHashMap.newKeySet()} of {@code Long}, and the results and, periodically,
 * the whole contents must agree.
 * The element ranges reach the paths: a small range (adds and removals of present elements), a wide range (growth and
 * many resizes) and a colliding range (all elements in one bucket, so chains of 40 and removal from the middle of a
 * chain). The arguments of the bulk operations are drawn partly from the elements the set holds, so that
 * {@code retainAll} keeps some and {@code removeAll} removes some.
 *
 * <p>This test is hand-written and not generated: the oracle must not share a mechanism with the code it checks.
 */
class LongConcurrentHashSetDifferentialTest {

    private static final int OPERATIONS = 150_000;
    private static final int CHECK_EVERY = 5_000;
    private static final int OPERATION_KINDS = 40;
    private static final int SMALL_RANGE = 64;
    private static final int COLLIDING_KEYS = 40;
    private static final int BULK_LENGTH = 12;
    private static final int KEPT_PERCENT = 70;
    private static final int PERCENT = 100;
    private static final int STOP_AFTER = 5;
    private static final long SEED = 20_261_109L;

    private final LongConcurrentHashSet actual = new LongConcurrentHashSet();
    private final Set<Long> expected = ConcurrentHashMap.newKeySet();
    private final Random random = new Random(SEED);

    private long nextElement(KeyRange range) {
        return switch (range) {
            case SMALL -> random.nextInt(SMALL_RANGE);
            case WIDE -> random.nextLong();
            case COLLIDING -> {
                final int index = random.nextInt(COLLIDING_KEYS);
                // both halves of the element agree, so it hashes to zero in every table
                yield index * 4_294_967_296L + index;
            }
        };
    }

    /**
     * Elements for a bulk operation: some of those the set holds, the rest fresh from the range.
     */
    private long[] nextBulk(KeyRange range) {
        final List<Long> held = new ArrayList<>(expected);
        final int length = random.nextInt(BULK_LENGTH + 1);
        final long[] bulk = new long[length];
        for (int index = 0; index < length; index++) {
            if (!held.isEmpty() && random.nextInt(PERCENT) < KEPT_PERCENT) {
                bulk[index] = held.get(random.nextInt(held.size()));
            } else {
                bulk[index] = nextElement(range);
            }
        }
        return bulk;
    }

    private static List<Long> boxed(long[] elements) {
        return Arrays.stream(elements).boxed().toList();
    }

    private static LongConcurrentHashSet setOf(long[] elements) {
        final LongConcurrentHashSet set = new LongConcurrentHashSet(elements.length);
        for (final long element : elements) {
            set.add(element);
        }
        return set;
    }

    private void step(KeyRange range) {
        final long element = nextElement(range);
        switch (random.nextInt(OPERATION_KINDS)) {
            case 0, 1, 2, 3 -> assertEquals(expected.contains(element), actual.contains(element));
            case 4, 5, 6, 7, 8, 9 -> assertEquals(expected.add(element), actual.add(element));
            case 10, 11, 12, 13 -> assertEquals(expected.remove(element), actual.remove(element));
            case 14 -> {
                final long[] bulk = nextBulk(range);
                assertEquals(expected.addAll(boxed(bulk)), actual.addAll(bulk));
            }
            case 15 -> {
                final long[] bulk = nextBulk(range);
                assertEquals(expected.addAll(boxed(bulk)), actual.addAll(setOf(bulk)));
            }
            case 16 -> {
                final long[] bulk = nextBulk(range);
                assertEquals(expected.removeAll(boxed(bulk)), actual.removeAll(bulk));
            }
            case 17 -> {
                final long[] bulk = nextBulk(range);
                assertEquals(expected.removeAll(new HashSet<>(boxed(bulk))), actual.removeAll(setOf(bulk)));
            }
            case 18 -> {
                final long[] bulk = nextBulk(range);
                assertEquals(expected.containsAll(boxed(bulk)), actual.containsAll(bulk));
            }
            case 19 -> {
                final long[] bulk = nextBulk(range);
                assertEquals(expected.containsAll(boxed(bulk)), actual.containsAll(setOf(bulk)));
            }
            case 20 -> {
                if (random.nextInt(STOP_AFTER) == 0) {
                    final long[] bulk = nextBulk(range);
                    assertEquals(expected.retainAll(new HashSet<>(boxed(bulk))), actual.retainAll(bulk));
                }
            }
            case 21 -> {
                if (random.nextInt(STOP_AFTER) == 0) {
                    final long[] bulk = nextBulk(range);
                    assertEquals(expected.retainAll(new HashSet<>(boxed(bulk))), actual.retainAll(setOf(bulk)));
                }
            }
            case 22 -> {
                // retaining the set's own elements, or its own copy, changes nothing
                assertFalse(actual.retainAll(actual));
                assertFalse(actual.retainAll(setOf(actual.toArray())));
                assertFalse(actual.addAll(actual));
                assertTrue(actual.containsAll(actual));
            }
            case 23, 24 -> removeIfStep(Math.floorMod(element, 3));
            case 25 -> forEachWhileStep();
            case 26 -> {
                final int[] seen = {0};
                actual.forEach(visited -> {
                    assertTrue(expected.contains(visited));
                    seen[0]++;
                });
                assertEquals(expected.size(), seen[0]);
            }
            case 27 -> {
                assertEquals(expected.size(), actual.size());
                assertEquals(expected.size(), actual.elementCount());
                assertEquals(expected.isEmpty(), actual.isEmpty());
            }
            case 28 -> assertToArray();
            case 29 -> {
                if (random.nextInt(SMALL_RANGE) == 0) {
                    actual.clear();
                    expected.clear();
                }
            }
            case 30 -> assertIterator();
            default -> assertEquals(expected.contains(element), actual.contains(element));
        }
    }

    private void removeIfStep(int remainder) {
        final boolean removed = actual.removeIf(candidate -> Math.floorMod(candidate, 3) == remainder);
        assertEquals(expected.removeIf(candidate -> Math.floorMod(candidate, 3) == remainder), removed);
    }

    private void forEachWhileStep() {
        final int limit = random.nextInt(STOP_AFTER + 1);
        final int[] seen = {0};
        final boolean ranToTheEnd = actual.forEachWhile(visited -> {
            assertTrue(expected.contains(visited));
            seen[0]++;
            return seen[0] < limit;
        });
        // the predicate refuses the limit-th element: with fewer than that, the walk runs to the end
        assertEquals(expected.size() < Math.max(limit, 1), ranToTheEnd);
        assertEquals(Math.min(Math.max(limit, 1), expected.size()), seen[0]);
    }

    private void assertIterator() {
        final Set<Long> seen = new HashSet<>();
        final PrimitiveIterator.OfLong iterator = actual.iterator();
        while (iterator.hasNext()) {
            assertTrue(seen.add(iterator.nextLong()), "the iterator repeated an element");
        }
        assertEquals(expected, seen);
        assertThrows(NoSuchElementException.class, iterator::nextLong);
    }

    private void assertToArray() {
        final int size = expected.size();
        final long[] exact = actual.toArray();
        assertEquals(size, exact.length);
        assertEquals(expected, new HashSet<>(boxed(exact)));
        // an array that is too small is replaced by a new one of the exact length
        final long[] small = new long[size / 2];
        if (size > 0) {
            final long[] grown = actual.toArray(small);
            assertNotSame(small, grown);
            assertEquals(size, grown.length);
            assertEquals(expected, new HashSet<>(boxed(grown)));
        }
        // an array that is just long enough is the one returned
        final long[] fitting = new long[size];
        assertSame(fitting, actual.toArray(fitting));
        assertEquals(expected, new HashSet<>(boxed(fitting)));
        // an array that is too long is returned too, with the elements at the front and the rest untouched
        final long[] large = new long[size + 3];
        Arrays.fill(large, Long.MIN_VALUE + 7);
        assertSame(large, actual.toArray(large));
        assertEquals(expected, new HashSet<>(boxed(Arrays.copyOf(large, size))));
        for (int index = size; index < large.length; index++) {
            assertEquals(Long.MIN_VALUE + 7, large[index]);
        }
    }

    private void assertSameContents() {
        assertEquals(expected.size(), actual.size());
        assertEquals(expected.size(), actual.elementCount());
        assertEquals(expected.isEmpty(), actual.isEmpty());
        assertEquals(expected.hashCode(), actual.hashCode());
        final Set<Long> seen = new HashSet<>();
        actual.forEach(visited -> assertTrue(seen.add(visited), "forEach visited " + visited + " twice"));
        assertEquals(expected, seen);
        assertIterator();
        assertToArray();
        assertTrue(actual.containsAll(unboxed(expected)));
        assertTrue(setOf(unboxed(expected)).containsAll(actual));
        assertEquals(setOf(unboxed(expected)), actual);
        if (expected.size() <= SMALL_RANGE) {
            assertEquals(elementStrings(expected.toString()), elementStrings(actual.toString()));
        }
    }

    private static long[] unboxed(Set<Long> elements) {
        return elements.stream().mapToLong(Long::longValue).toArray();
    }

    private static Set<String> elementStrings(String setText) {
        final String inner = setText.substring(1, setText.length() - 1);
        return inner.isEmpty() ? Set.of() : new HashSet<>(List.of(inner.split(", ")));
    }

    private void runSequence(KeyRange range) {
        for (int operation = 1; operation <= OPERATIONS; operation++) {
            step(range);
            if (operation % CHECK_EVERY == 0) {
                assertSameContents();
            }
        }
        assertSameContents();
        actual.clear();
        expected.clear();
        assertSameContents();
        assertEquals(0, actual.size());
    }

    @Test
    void smallElementRangeAgreesWithTheBoxedSet() {
        runSequence(KeyRange.SMALL);
    }

    @Test
    void wideElementRangeAgreesWithTheBoxedSetThroughManyResizes() {
        runSequence(KeyRange.WIDE);
    }

    @Test
    void collidingElementsShareOneBucketAndAgreeWithTheBoxedSet() {
        runSequence(KeyRange.COLLIDING);
    }

    @Test
    void growingFromTinyToLargeKeepsEveryElement() {
        final LongConcurrentHashSet grown = new LongConcurrentHashSet(1);
        final int count = 200_000;
        for (long element = 0; element < count; element++) {
            assertTrue(grown.add(element * 31L));
        }
        assertEquals(count, grown.size());
        for (long element = 0; element < count; element++) {
            assertTrue(grown.contains(element * 31L));
            assertFalse(grown.add(element * 31L));
        }
        assertFalse(grown.contains(1));
    }

    @Test
    void equalSetsAreEqualAndDifferentOnesAreNot() {
        final LongConcurrentHashSet first = new LongConcurrentHashSet();
        final LongConcurrentHashSet second = new LongConcurrentHashSet(4);
        for (int element = 0; element < 100; element++) {
            first.add(element);
        }
        for (int element = 99; element >= 0; element--) {
            second.add(element);
        }
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        second.remove(5);
        assertFalse(first.equals(second));
        assertFalse(second.equals(first));
        second.add(5);
        second.add(1_000);
        assertFalse(first.equals(second));
        assertFalse(second.equals(first));
        assertFalse(first.equals(ConcurrentHashMap.<Long>newKeySet()));
        assertFalse(first.equals(null));
        assertEquals("[]", new LongConcurrentHashSet().toString());
    }

    @Test
    void theIteratorOfAnEmptySetHasNothingAndThePresizedConstructorWorks() {
        assertFalse(new LongConcurrentHashSet().iterator().hasNext());
        assertFalse(new LongConcurrentHashSet(1_000).iterator().hasNext());
        assertEquals(0, new LongConcurrentHashSet().toArray().length);
        final long[] untouched = {4, 5};
        assertArrayEquals(untouched, new LongConcurrentHashSet().toArray(untouched));
    }

    @Test
    void extremeElementsAreOrdinaryElements() {
        final LongConcurrentHashSet set = new LongConcurrentHashSet();
        final long[] extremes = {0, -1, 1, Long.MIN_VALUE, Long.MAX_VALUE};
        assertTrue(set.addAll(extremes));
        assertFalse(set.addAll(extremes));
        assertTrue(set.containsAll(extremes));
        assertEquals(extremes.length, set.size());
        assertTrue(set.removeAll(new long[] {Long.MIN_VALUE}));
        assertFalse(set.contains(Long.MIN_VALUE));
        assertEquals(extremes.length - 1, set.size());
    }
}
