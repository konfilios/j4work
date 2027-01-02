// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.BidirectionalIterator;
import it.unimi.dsi.fastutil.longs.AbstractLong2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongRBTreeMap;
import it.unimi.dsi.fastutil.longs.Long2LongSortedMap;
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
class FastutilLong2LongConcurrentSkipListMapIteratorTest {

    private static final int SEEDS = 100;
    private static final int STEPS = 120;
    private static final int OPERATIONS = 7;
    private static final long ONE = 1;
    private static final long TWO = 2;
    private static final long THREE = 3;

    private static FastutilLong2LongConcurrentSkipListMap oneTwoThree() {
        return Long2LongSortedMapData.derivedMap(ONE, TWO, THREE);
    }

    /**
     * One step of a walk; {@code remove} is asked only once an element has been returned.
     */
    private static Object step(BidirectionalIterator<?> iterator, int operation) {
        return LongSortedSetData.attempt(() -> switch (operation) {
            case 0 -> iterator.hasNext();
            case 1, 2 -> Long2LongSortedMapData.text(iterator.next());
            case 3 -> iterator.hasPrevious();
            case 4, 5 -> Long2LongSortedMapData.text(iterator.previous());
            default -> {
                iterator.remove();
                yield "removed";
            }
        });
    }

    private static void walk(Function<Long2LongSortedMap, BidirectionalIterator<?>> source, String scope,
            int seed) {
        final Random random = new Random(seed);
        final Long2LongRBTreeMap reference = Long2LongSortedMapData.someEntries(random);
        final FastutilLong2LongConcurrentSkipListMap adapter =
                new FastutilLong2LongConcurrentSkipListMap((Long2LongMap) reference);
        final BidirectionalIterator<?> iterator =
                source.apply(Long2LongSortedMapData.scope(scope).apply(adapter));
        final BidirectionalIterator<?> model = source.apply(Long2LongSortedMapData.scope(scope).apply(reference));
        boolean returned = false;
        for (int count = 0; count < STEPS; count++) {
            final int operation = random.nextInt(returned ? OPERATIONS : OPERATIONS - 1);
            final String message = scope + ", seed " + seed + ", step " + count + ", operation " + operation;
            final Object wanted = step(model, operation);
            assertEquals(wanted, step(iterator, operation), message);
            assertEquals(Long2LongSortedMapData.contents(reference),
                    Long2LongSortedMapData.contents(adapter), message);
            returned |= operation != 0 && operation != 3 && !(wanted instanceof Class<?>);
        }
    }

    private static void walkEverywhere(Function<Random, Function<Long2LongSortedMap, BidirectionalIterator<?>>>
            source) {
        for (final String scope : Long2LongSortedMapData.scopes().keySet()) {
            for (int seed = 0; seed < SEEDS; seed++) {
                walk(source.apply(new Random(seed)), scope, seed);
            }
        }
    }

    private static Long2LongMap.Entry someEntry(Random random) {
        return new AbstractLong2LongMap.BasicEntry(LongSortedSetData.value(random), (long) 0);
    }

    @Test
    void randomWalksOverTheKeysAgree() {
        walkEverywhere(random -> map -> map.keySet().iterator());
        walkEverywhere(random -> {
            final long from = LongSortedSetData.value(random);
            return map -> map.keySet().iterator(from);
        });
    }

    @Test
    void randomWalksOverTheEntriesAgree() {
        walkEverywhere(random -> map -> map.long2LongEntrySet().iterator());
        walkEverywhere(random -> {
            final Long2LongMap.Entry from = someEntry(random);
            return map -> map.long2LongEntrySet().iterator(from);
        });
    }

    @Test
    void randomWalksOverTheFastEntriesAgree() {
        walkEverywhere(random -> {
            final Long2LongMap.Entry from = someEntry(random);
            return map -> Long2LongSortedMapData.fastOrPlain(map, from);
        });
    }

    @Test
    void theFastIteratorReturnsOneEntryObjectAndThePlainOneANewOneEachTime() {
        final FastutilLong2LongConcurrentSkipListMap map = oneTwoThree();
        final ObjectBidirectionalIterator<Long2LongMap.Entry> fast =
                ((Long2LongSortedMap.FastSortedEntrySet) map.long2LongEntrySet()).fastIterator();
        assertSame(fast.next(), fast.next());
        final ObjectBidirectionalIterator<Long2LongMap.Entry> plain = map.long2LongEntrySet().iterator();
        final Long2LongMap.Entry first = plain.next();
        assertEquals(TWO, plain.next().getLongKey());
        assertEquals(ONE, first.getLongKey());
    }

    @Test
    void whatHasNextPromisedSurvivesARemovalAndHasPreviousAskedBetween() {
        final FastutilLong2LongConcurrentSkipListMap map = oneTwoThree();
        final ObjectBidirectionalIterator<Long2LongMap.Entry> iterator = map.long2LongEntrySet().iterator();
        assertEquals(ONE, iterator.next().getLongKey());
        assertTrue(iterator.hasNext());
        assertTrue(map.remove(TWO, Long2LongSortedMapData.derivedFrom(TWO)));
        assertTrue(iterator.hasPrevious());
        final Long2LongMap.Entry promised = iterator.next();
        assertEquals(TWO, promised.getLongKey());
        assertEquals(Long2LongSortedMapData.derivedFrom(TWO), promised.getLongValue());
        assertEquals(THREE, iterator.next().getLongKey());
    }

    @Test
    void whatHasPreviousPromisedSurvivesARemovalAndHasNextAskedBetween() {
        final FastutilLong2LongConcurrentSkipListMap map = oneTwoThree();
        final ObjectBidirectionalIterator<Long2LongMap.Entry> iterator = map.long2LongEntrySet()
                .iterator(new AbstractLong2LongMap.BasicEntry(TWO, (long) 0));
        assertTrue(iterator.hasPrevious());
        assertTrue(map.remove(TWO, Long2LongSortedMapData.derivedFrom(TWO)));
        assertTrue(iterator.hasNext());
        assertEquals(TWO, iterator.previous().getLongKey());
        assertEquals(ONE, iterator.previous().getLongKey());
        assertFalse(iterator.hasPrevious());
    }

    @Test
    void whatHasNextPromisedSurvivesTheRemovalOfTheEntryBeforeIt() {
        final FastutilLong2LongConcurrentSkipListMap map = oneTwoThree();
        final ObjectBidirectionalIterator<Long2LongMap.Entry> iterator = map.long2LongEntrySet().iterator();
        assertEquals(ONE, iterator.next().getLongKey());
        assertTrue(iterator.hasNext());
        iterator.remove();
        assertTrue(map.remove(TWO, Long2LongSortedMapData.derivedFrom(TWO)));
        assertEquals(TWO, iterator.next().getLongKey());
        assertEquals(List.of(THREE), LongSortedSetData.contents(map.keySet()));
    }

    @Test
    void whatHasPreviousPromisedSurvivesTheRemovalOfTheEntryAfterIt() {
        final FastutilLong2LongConcurrentSkipListMap map = oneTwoThree();
        final ObjectBidirectionalIterator<Long2LongMap.Entry> iterator = map.long2LongEntrySet()
                .iterator(new AbstractLong2LongMap.BasicEntry(THREE, (long) 0));
        assertEquals(THREE, iterator.previous().getLongKey());
        assertTrue(iterator.hasPrevious());
        iterator.remove();
        assertTrue(map.remove(TWO, Long2LongSortedMapData.derivedFrom(TWO)));
        assertEquals(TWO, iterator.previous().getLongKey());
        assertEquals(List.of(ONE), LongSortedSetData.contents(map.keySet()));
    }

    @Test
    void removeNeedsAReturnedEntryAndRefusesASecondCall() {
        final ObjectBidirectionalIterator<Long2LongMap.Entry> iterator =
                oneTwoThree().long2LongEntrySet().iterator();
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
        final FastutilLong2LongConcurrentSkipListMap whole = oneTwoThree();
        final int sorted = Spliterator.ORDERED | Spliterator.SORTED | Spliterator.DISTINCT;
        for (final Long2LongSortedMap map : List.of(whole, whole.headMap(THREE))) {
            assertCharacteristics(map.keySet().spliterator(), sorted, Spliterator.SIZED);
            assertCharacteristics(map.long2LongEntrySet().spliterator(), sorted, Spliterator.SIZED);
            assertCharacteristics(map.values().spliterator(), Spliterator.ORDERED,
                    Spliterator.SIZED | Spliterator.SORTED | Spliterator.DISTINCT);
        }
    }
}
