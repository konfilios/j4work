// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.BidirectionalIterator;
import it.unimi.dsi.fastutil.ints.AbstractInt2DoubleMap;
import it.unimi.dsi.fastutil.ints.Int2DoubleMap;
import it.unimi.dsi.fastutil.ints.Int2DoubleRBTreeMap;
import it.unimi.dsi.fastutil.ints.Int2DoubleSortedMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import java.util.List;
import java.util.Random;
import java.util.Spliterator;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

/**
 * The iterators of the keys, of the entries and of the fast entries of the sorted map adapter and of its views: random
 * walks in both directions against the iterators of fastutil's tree map, and by hand the cases that a map with other
 * writers adds: what {@code hasNext} or {@code hasPrevious} promised is returned although the entry is removed
 * meanwhile.
 */
class FastutilInt2DoubleConcurrentSkipListMapIteratorTest {

    private static final int SEEDS = 100;
    private static final int STEPS = 120;
    private static final int OPERATIONS = 7;
    private static final int ONE = 1;
    private static final int TWO = 2;
    private static final int THREE = 3;

    private static FastutilInt2DoubleConcurrentSkipListMap oneTwoThree() {
        return Int2DoubleSortedMapData.derivedMap(ONE, TWO, THREE);
    }

    /**
     * One step of a walk; {@code remove} is asked only once an element has been returned.
     */
    private static Object step(BidirectionalIterator<?> iterator, int operation) {
        return IntSortedSetData.attempt(() -> switch (operation) {
            case 0 -> iterator.hasNext();
            case 1, 2 -> Int2DoubleSortedMapData.text(iterator.next());
            case 3 -> iterator.hasPrevious();
            case 4, 5 -> Int2DoubleSortedMapData.text(iterator.previous());
            default -> {
                iterator.remove();
                yield "removed";
            }
        });
    }

    private static void walk(Function<Int2DoubleSortedMap, BidirectionalIterator<?>> source, String scope,
            int seed) {
        final Random random = new Random(seed);
        final Int2DoubleRBTreeMap reference = Int2DoubleSortedMapData.someEntries(random);
        final FastutilInt2DoubleConcurrentSkipListMap adapter =
                new FastutilInt2DoubleConcurrentSkipListMap((Int2DoubleMap) reference);
        final BidirectionalIterator<?> iterator =
                source.apply(Int2DoubleSortedMapData.scope(scope).apply(adapter));
        final BidirectionalIterator<?> model = source.apply(Int2DoubleSortedMapData.scope(scope).apply(reference));
        boolean returned = false;
        for (int count = 0; count < STEPS; count++) {
            final int operation = random.nextInt(returned ? OPERATIONS : OPERATIONS - 1);
            final String message = scope + ", seed " + seed + ", step " + count + ", operation " + operation;
            final Object wanted = step(model, operation);
            assertEquals(wanted, step(iterator, operation), message);
            assertEquals(Int2DoubleSortedMapData.contents(reference),
                    Int2DoubleSortedMapData.contents(adapter), message);
            returned |= operation != 0 && operation != 3 && !(wanted instanceof Class<?>);
        }
    }

    private static void walkEverywhere(Function<Random, Function<Int2DoubleSortedMap, BidirectionalIterator<?>>>
            source) {
        for (final String scope : Int2DoubleSortedMapData.scopes().keySet()) {
            for (int seed = 0; seed < SEEDS; seed++) {
                walk(source.apply(new Random(seed)), scope, seed);
            }
        }
    }

    private static Int2DoubleMap.Entry someEntry(Random random) {
        return new AbstractInt2DoubleMap.BasicEntry(IntSortedSetData.value(random), (double) 0);
    }

    @Test
    void randomWalksOverTheKeysAgree() {
        walkEverywhere(random -> map -> map.keySet().iterator());
        walkEverywhere(random -> {
            final int from = IntSortedSetData.value(random);
            return map -> map.keySet().iterator(from);
        });
    }

    @Test
    void randomWalksOverTheEntriesAgree() {
        walkEverywhere(random -> map -> map.int2DoubleEntrySet().iterator());
        walkEverywhere(random -> {
            final Int2DoubleMap.Entry from = someEntry(random);
            return map -> map.int2DoubleEntrySet().iterator(from);
        });
    }

    @Test
    void randomWalksOverTheFastEntriesAgree() {
        walkEverywhere(random -> {
            final Int2DoubleMap.Entry from = someEntry(random);
            return map -> Int2DoubleSortedMapData.fastOrPlain(map, from);
        });
    }

    @Test
    void theFastIteratorReturnsOneEntryObjectAndThePlainOneANewOneEachTime() {
        final FastutilInt2DoubleConcurrentSkipListMap map = oneTwoThree();
        final ObjectBidirectionalIterator<Int2DoubleMap.Entry> fast =
                ((Int2DoubleSortedMap.FastSortedEntrySet) map.int2DoubleEntrySet()).fastIterator();
        assertSame(fast.next(), fast.next());
        final ObjectBidirectionalIterator<Int2DoubleMap.Entry> plain = map.int2DoubleEntrySet().iterator();
        final Int2DoubleMap.Entry first = plain.next();
        assertEquals(TWO, plain.next().getIntKey());
        assertEquals(ONE, first.getIntKey());
    }

    @Test
    void whatHasNextPromisedSurvivesARemovalAndHasPreviousAskedBetween() {
        final FastutilInt2DoubleConcurrentSkipListMap map = oneTwoThree();
        final ObjectBidirectionalIterator<Int2DoubleMap.Entry> iterator = map.int2DoubleEntrySet().iterator();
        assertEquals(ONE, iterator.next().getIntKey());
        assertTrue(iterator.hasNext());
        assertTrue(map.remove(TWO, Int2DoubleSortedMapData.derivedFrom(TWO)));
        assertTrue(iterator.hasPrevious());
        final Int2DoubleMap.Entry promised = iterator.next();
        assertEquals(TWO, promised.getIntKey());
        assertEquals(Int2DoubleSortedMapData.derivedFrom(TWO), promised.getDoubleValue());
        assertEquals(THREE, iterator.next().getIntKey());
    }

    @Test
    void whatHasPreviousPromisedSurvivesARemovalAndHasNextAskedBetween() {
        final FastutilInt2DoubleConcurrentSkipListMap map = oneTwoThree();
        final ObjectBidirectionalIterator<Int2DoubleMap.Entry> iterator = map.int2DoubleEntrySet()
                .iterator(new AbstractInt2DoubleMap.BasicEntry(TWO, (double) 0));
        assertTrue(iterator.hasPrevious());
        assertTrue(map.remove(TWO, Int2DoubleSortedMapData.derivedFrom(TWO)));
        assertTrue(iterator.hasNext());
        assertEquals(TWO, iterator.previous().getIntKey());
        assertEquals(ONE, iterator.previous().getIntKey());
        assertFalse(iterator.hasPrevious());
    }

    @Test
    void whatHasNextPromisedSurvivesTheRemovalOfTheEntryBeforeIt() {
        final FastutilInt2DoubleConcurrentSkipListMap map = oneTwoThree();
        final ObjectBidirectionalIterator<Int2DoubleMap.Entry> iterator = map.int2DoubleEntrySet().iterator();
        assertEquals(ONE, iterator.next().getIntKey());
        assertTrue(iterator.hasNext());
        iterator.remove();
        assertTrue(map.remove(TWO, Int2DoubleSortedMapData.derivedFrom(TWO)));
        assertEquals(TWO, iterator.next().getIntKey());
        assertEquals(List.of(THREE), IntSortedSetData.contents(map.keySet()));
    }

    @Test
    void whatHasPreviousPromisedSurvivesTheRemovalOfTheEntryAfterIt() {
        final FastutilInt2DoubleConcurrentSkipListMap map = oneTwoThree();
        final ObjectBidirectionalIterator<Int2DoubleMap.Entry> iterator = map.int2DoubleEntrySet()
                .iterator(new AbstractInt2DoubleMap.BasicEntry(THREE, (double) 0));
        assertEquals(THREE, iterator.previous().getIntKey());
        assertTrue(iterator.hasPrevious());
        iterator.remove();
        assertTrue(map.remove(TWO, Int2DoubleSortedMapData.derivedFrom(TWO)));
        assertEquals(TWO, iterator.previous().getIntKey());
        assertEquals(List.of(ONE), IntSortedSetData.contents(map.keySet()));
    }

    @Test
    void removeNeedsAReturnedEntryAndRefusesASecondCall() {
        final ObjectBidirectionalIterator<Int2DoubleMap.Entry> iterator =
                oneTwoThree().int2DoubleEntrySet().iterator();
        assertTrue(iterator.hasNext());
        assertThrows(IllegalStateException.class, iterator::remove);
        iterator.next();
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
    }

    private static void assertCharacteristics(Spliterator<?> spliterator, int present, int absent) {
        assertTrue(spliterator.hasCharacteristics(present));
        for (final int single : new int[] {Spliterator.SIZED, Spliterator.SORTED, Spliterator.DISTINCT}) {
            if ((absent & single) != 0) {
                assertFalse(spliterator.hasCharacteristics(single));
            }
        }
    }

    @Test
    void theSpliteratorsAreOrderedAndClaimNoSize() {
        final FastutilInt2DoubleConcurrentSkipListMap whole = oneTwoThree();
        final int sorted = Spliterator.ORDERED | Spliterator.SORTED | Spliterator.DISTINCT;
        for (final Int2DoubleSortedMap map : List.of(whole, whole.headMap(THREE))) {
            assertCharacteristics(map.keySet().spliterator(), sorted, Spliterator.SIZED);
            assertCharacteristics(map.int2DoubleEntrySet().spliterator(), sorted, Spliterator.SIZED);
            assertCharacteristics(map.values().spliterator(), Spliterator.ORDERED,
                    Spliterator.SIZED | Spliterator.SORTED | Spliterator.DISTINCT);
        }
    }
}
