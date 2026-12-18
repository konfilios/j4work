package org.j4work.collections.chm.primitive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.j4work.collections.chm.primitive.CollectorChecks.ELEMENTS;
import static org.j4work.collections.chm.primitive.CollectorChecks.SIZE;

import java.util.List;
import java.util.Set;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import org.j4work.collections.primitive.set.ConcurrentIntSet;
import org.j4work.collections.primitive.set.ConcurrentLongSet;
import org.j4work.collections.primitive.stream.EnhancedIntStream;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.j4work.collections.primitive.stream.IntCollector;
import org.j4work.collections.primitive.stream.LongCollector;
import org.junit.jupiter.api.Test;

/**
 * The set collectors of {@link PrimitiveCollectors}, each against {@code Collectors.toSet} of the boxed elements, on
 * 10,000 elements of which every one occurs twice, sequential and parallel, for the object stream and for the
 * enhanced stream: a null function is refused by name, the collector of an object stream is concurrent, unordered and
 * finishes with the identity, and the combiner, called directly, makes the union of its two containers.
 */
class PrimitiveSetCollectorsTest {

    private static final int DISTINCT = 5_000;
    private static final ToIntFunction<Integer> NULL_INT_ELEMENT = null;
    private static final ToLongFunction<Integer> NULL_LONG_ELEMENT = null;

    private static Set<Integer> boxedInts(ConcurrentIntSet set) {
        return set.stream().boxed().collect(Collectors.toSet());
    }

    private static Set<Long> boxedLongs(ConcurrentLongSet set) {
        return set.stream().boxed().collect(Collectors.toSet());
    }

    @Test
    void toIntSetCollectsWhatToSetCollectsSequential() {
        final Set<Integer> expected = ELEMENTS.stream().map(element -> element % DISTINCT).collect(Collectors.toSet());
        final ConcurrentIntSet set = ELEMENTS.stream().collect(
                PrimitiveCollectors.toIntSet(element -> element % DISTINCT));
        assertEquals(DISTINCT, set.size());
        assertEquals(expected, boxedInts(set));
    }

    @Test
    void toIntSetCollectsWhatToSetCollectsParallel() {
        final Set<Integer> expected = ELEMENTS.stream().map(element -> element % DISTINCT).collect(Collectors.toSet());
        final ConcurrentIntSet set = ELEMENTS.stream().parallel().collect(
                PrimitiveCollectors.toIntSet(element -> element % DISTINCT));
        assertEquals(DISTINCT, set.size());
        assertEquals(expected, boxedInts(set));
    }

    @Test
    void toLongSetCollectsWhatToSetCollectsSequential() {
        final Set<Long> expected =
                ELEMENTS.stream().map(element -> element % DISTINCT * 3L).collect(Collectors.toSet());
        final ConcurrentLongSet set = ELEMENTS.stream().collect(
                PrimitiveCollectors.toLongSet(element -> element % DISTINCT * 3L));
        assertEquals(DISTINCT, set.size());
        assertEquals(expected, boxedLongs(set));
    }

    @Test
    void toLongSetCollectsWhatToSetCollectsParallel() {
        final Set<Long> expected =
                ELEMENTS.stream().map(element -> element % DISTINCT * 3L).collect(Collectors.toSet());
        final ConcurrentLongSet set = ELEMENTS.stream().parallel().collect(
                PrimitiveCollectors.toLongSet(element -> element % DISTINCT * 3L));
        assertEquals(DISTINCT, set.size());
        assertEquals(expected, boxedLongs(set));
    }

    @Test
    void toIntSetOfAnEnhancedStreamCollectsWhatToSetCollectsSequential() {
        final Set<Integer> expected = IntStream.range(0, SIZE).boxed().map(element -> element % DISTINCT)
                .collect(Collectors.toSet());
        final ConcurrentIntSet set = EnhancedIntStream.of(IntStream.range(0, SIZE).map(element -> element % DISTINCT))
                .collect(PrimitiveCollectors.toIntSet());
        assertEquals(expected, boxedInts(set));
    }

    @Test
    void toIntSetOfAnEnhancedStreamCollectsWhatToSetCollectsParallel() {
        final Set<Integer> expected = IntStream.range(0, SIZE).boxed().map(element -> element % DISTINCT)
                .collect(Collectors.toSet());
        final ConcurrentIntSet set = EnhancedIntStream.of(IntStream.range(0, SIZE).map(element -> element % DISTINCT))
                .parallel().collect(PrimitiveCollectors.toIntSet());
        assertEquals(expected, boxedInts(set));
    }

    @Test
    void toLongSetOfAnEnhancedStreamCollectsWhatToSetCollectsSequential() {
        final Set<Long> expected = LongStream.range(0, SIZE).boxed().map(element -> element % DISTINCT)
                .collect(Collectors.toSet());
        final ConcurrentLongSet set =
                EnhancedLongStream.of(LongStream.range(0, SIZE).map(element -> element % DISTINCT))
                .collect(PrimitiveCollectors.toLongSet());
        assertEquals(expected, boxedLongs(set));
    }

    @Test
    void toLongSetOfAnEnhancedStreamCollectsWhatToSetCollectsParallel() {
        final Set<Long> expected = LongStream.range(0, SIZE).boxed().map(element -> element % DISTINCT)
                .collect(Collectors.toSet());
        final ConcurrentLongSet set =
                EnhancedLongStream.of(LongStream.range(0, SIZE).map(element -> element % DISTINCT))
                .parallel().collect(PrimitiveCollectors.toLongSet());
        assertEquals(expected, boxedLongs(set));
    }

    @Test
    void theSetCollectorsNameANullArgument() {
        assertEquals("element", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntSet(NULL_INT_ELEMENT)).getMessage());
        assertEquals("element", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongSet(NULL_LONG_ELEMENT)).getMessage());
    }

    @Test
    void theSetCollectorsOfAnObjectStreamAreConcurrentUnorderedAndIdentityFinish() {
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(PrimitiveCollectors.toIntSet(Integer::intValue));
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(PrimitiveCollectors.toLongSet(Integer::longValue));
    }

    @Test
    void theCombinerOfToIntSetMakesTheUnionOfTheTwoContainers() {
        final Collector<Integer, ?, ConcurrentIntSet> collector = PrimitiveCollectors.toIntSet(Integer::intValue);
        final ConcurrentIntSet union = CollectorChecks.combineDirectly(collector, List.of(1, 2), List.of(2, 3));
        assertEquals(Set.of(1, 2, 3), boxedInts(union));
    }

    @Test
    void theCombinerOfToLongSetMakesTheUnionOfTheTwoContainers() {
        final Collector<Integer, ?, ConcurrentLongSet> collector = PrimitiveCollectors.toLongSet(Integer::longValue);
        final ConcurrentLongSet union = CollectorChecks.combineDirectly(collector, List.of(1, 2), List.of(2, 3));
        assertEquals(Set.of(1L, 2L, 3L), boxedLongs(union));
    }

    @Test
    void theCombinerOfToIntSetOfAnEnhancedStreamMakesTheUnionOfTheTwoContainers() {
        final IntCollector<ConcurrentIntSet> collector = PrimitiveCollectors.toIntSet();
        final ConcurrentIntSet union = CollectorChecks.combineDirectly(collector, new int[] {1, 2}, new int[] {2, 3});
        assertEquals(Set.of(1, 2, 3), boxedInts(union));
    }

    @Test
    void theCombinerOfToLongSetOfAnEnhancedStreamMakesTheUnionOfTheTwoContainers() {
        final LongCollector<ConcurrentLongSet> collector = PrimitiveCollectors.toLongSet();
        final ConcurrentLongSet union = CollectorChecks.combineDirectly(
                collector, new long[] {1, 2}, new long[] {2, 3});
        assertEquals(Set.of(1L, 2L, 3L), boxedLongs(union));
    }
}
