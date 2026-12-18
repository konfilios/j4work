package org.j4work.collections.chm.primitive;

import static org.j4work.collections.chm.primitive.CollectorChecks.ELEMENTS;
import static org.j4work.collections.chm.primitive.CollectorChecks.SIZE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.DoubleBinaryOperator;
import java.util.function.Function;
import java.util.function.IntBinaryOperator;
import java.util.function.LongBinaryOperator;
import java.util.function.LongFunction;
import java.util.function.LongToDoubleFunction;
import java.util.function.LongToIntFunction;
import java.util.function.LongUnaryOperator;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import org.j4work.collections.primitive.map.ConcurrentLongDoubleMap;
import org.j4work.collections.primitive.map.ConcurrentLongIntMap;
import org.j4work.collections.primitive.map.ConcurrentLongLongMap;
import org.j4work.collections.primitive.map.ConcurrentLongObjectMap;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.j4work.collections.primitive.stream.LongCollector;
import org.junit.jupiter.api.Test;

/**
 * The collectors of {@link PrimitiveCollectors} of the maps with long keys, each against the boxed collector of the JDK
 * on the same 10,000 elements, sequential and parallel: the plain form against {@code Collectors.toConcurrentMap}, the
 * form with a merge function against {@code Collectors.toMap}, the form for the elements of an enhanced stream against
 * {@code Collectors.toMap} of the boxed range. A duplicate key without a merge function is refused with its key and
 * both values, a null argument is refused by name, the collector of an object stream is concurrent, unordered and
 * finishes with the identity, and the combiner, called directly, applies the rule of the accumulator.
 */
class PrimitiveLongKeyedMapCollectorsTest {

    static final ToLongFunction<Integer> KEY = Integer::longValue;
    static final ToLongFunction<Integer> KEY_MOD_100 = element -> element % 100L;
    static final ToLongFunction<Integer> KEY_MOD_3 = element -> element % 3L;
    static final ToLongFunction<Integer> KEY_MOD_5000 = element -> element % 5000L;
    static final LongUnaryOperator ELEMENT_MOD_5000 = element -> element % 5000L;
    private static final ToLongFunction<Integer> NULL_KEY = null;
    static final ToIntFunction<Integer> VALUE_INT = element -> (int) (element * 10L);
    static final IntBinaryOperator MERGE_INT = Integer::sum;
    static final LongToIntFunction ENHANCED_VALUE_INT = element -> (int) (element * 10L);
    private static final ToIntFunction<Integer> NULL_VALUE_INT = null;
    private static final IntBinaryOperator NULL_MERGE_INT = null;
    private static final LongToIntFunction NULL_ENHANCED_VALUE_INT = null;
    static final ToLongFunction<Integer> VALUE_LONG = element -> element * 10L;
    static final LongBinaryOperator MERGE_LONG = Long::sum;
    static final LongUnaryOperator ENHANCED_VALUE_LONG = element -> element * 10L;
    private static final ToLongFunction<Integer> NULL_VALUE_LONG = null;
    private static final LongBinaryOperator NULL_MERGE_LONG = null;
    private static final LongUnaryOperator NULL_ENHANCED_VALUE_LONG = null;
    static final ToDoubleFunction<Integer> VALUE_DOUBLE = element -> element * 0.5;
    static final DoubleBinaryOperator MERGE_DOUBLE = Double::sum;
    static final LongToDoubleFunction ENHANCED_VALUE_DOUBLE = element -> element * 0.5;
    private static final ToDoubleFunction<Integer> NULL_VALUE_DOUBLE = null;
    private static final DoubleBinaryOperator NULL_MERGE_DOUBLE = null;
    private static final LongToDoubleFunction NULL_ENHANCED_VALUE_DOUBLE = null;
    static final Function<Integer, String> VALUE_OBJECT = element -> "v" + element;
    static final BinaryOperator<String> MERGE_OBJECT = CollectorChecks::greater;
    static final LongFunction<String> ENHANCED_VALUE_OBJECT = element -> "v" + element;
    private static final Function<Integer, String> NULL_VALUE_OBJECT = null;
    private static final BinaryOperator<String> NULL_MERGE_OBJECT = null;
    private static final LongFunction<String> NULL_ENHANCED_VALUE_OBJECT = null;

    private static Map<Long, Integer> boxedLongInt(ConcurrentLongIntMap map) {
        final Map<Long, Integer> boxed = new HashMap<>();
        map.forEach(boxed::put);
        return boxed;
    }

    @Test
    void toLongIntMapCollectsWhatToConcurrentMapCollectsSequential() {
        final Map<Long, Integer> expected = ELEMENTS.stream().collect(
                Collectors.toConcurrentMap(Integer::longValue, VALUE_INT::applyAsInt));
        final Collector<Integer, ?, ConcurrentLongIntMap> collector = PrimitiveCollectors.toLongIntMap(KEY, VALUE_INT);
        assertEquals(expected, boxedLongInt(ELEMENTS.stream().collect(collector)));
    }

    @Test
    void toLongIntMapCollectsWhatToConcurrentMapCollectsParallel() {
        final Map<Long, Integer> expected = ELEMENTS.stream().collect(
                Collectors.toConcurrentMap(Integer::longValue, VALUE_INT::applyAsInt));
        final Collector<Integer, ?, ConcurrentLongIntMap> collector = PrimitiveCollectors.toLongIntMap(KEY, VALUE_INT);
        assertEquals(expected, boxedLongInt(ELEMENTS.stream().parallel().collect(collector)));
    }

    @Test
    void toLongIntMapWithMergeCollectsWhatToMapCollectsSequential() {
        final Map<Long, Integer> expected = ELEMENTS.stream().collect(
                Collectors.toMap(KEY_MOD_100::applyAsLong, VALUE_INT::applyAsInt, Integer::sum));
        final Collector<Integer, ?, ConcurrentLongIntMap> collector =
                PrimitiveCollectors.toLongIntMap(KEY_MOD_100, VALUE_INT, MERGE_INT);
        assertEquals(expected, boxedLongInt(ELEMENTS.stream().collect(collector)));
    }

    @Test
    void toLongIntMapWithMergeCollectsWhatToMapCollectsParallel() {
        final Map<Long, Integer> expected = ELEMENTS.stream().collect(
                Collectors.toMap(KEY_MOD_100::applyAsLong, VALUE_INT::applyAsInt, Integer::sum));
        final Collector<Integer, ?, ConcurrentLongIntMap> collector =
                PrimitiveCollectors.toLongIntMap(KEY_MOD_100, VALUE_INT, MERGE_INT);
        assertEquals(expected, boxedLongInt(ELEMENTS.stream().parallel().collect(collector)));
    }

    @Test
    void toLongIntMapRefusesADuplicateKeyNamingTheKeyAndBothValuesSequential() {
        final List<Integer> clashing = List.of(1, 2, 3, 4);
        final Collector<Integer, ?, ConcurrentLongIntMap> collector =
                PrimitiveCollectors.toLongIntMap(KEY_MOD_3, VALUE_INT);
        CollectorChecks.assertDuplicateKeyReported(
                () -> clashing.stream().collect(collector), "Duplicate key 1", "10", "40");
    }

    @Test
    void toLongIntMapRefusesADuplicateKeyParallel() {
        final Collector<Integer, ?, ConcurrentLongIntMap> collector =
                PrimitiveCollectors.toLongIntMap(KEY_MOD_5000, VALUE_INT);
        CollectorChecks.assertDuplicateKeyReported(
                () -> ELEMENTS.stream().parallel().collect(collector), "Duplicate key ");
    }

    @Test
    void toLongIntMapOfAnEnhancedStreamCollectsWhatToMapCollectsSequential() {
        final Map<Long, Integer> expected = LongStream.range(0, SIZE).boxed().collect(
                Collectors.toMap(Function.identity(), ENHANCED_VALUE_INT::applyAsInt));
        final LongCollector<ConcurrentLongIntMap> collector = PrimitiveCollectors.toLongIntMap(ENHANCED_VALUE_INT);
        assertEquals(expected, boxedLongInt(EnhancedLongStream.of(LongStream.range(0, SIZE)).collect(collector)));
    }

    @Test
    void toLongIntMapOfAnEnhancedStreamCollectsWhatToMapCollectsParallel() {
        final Map<Long, Integer> expected = LongStream.range(0, SIZE).boxed().collect(
                Collectors.toMap(Function.identity(), ENHANCED_VALUE_INT::applyAsInt));
        final LongCollector<ConcurrentLongIntMap> collector = PrimitiveCollectors.toLongIntMap(ENHANCED_VALUE_INT);
        assertEquals(expected,
                boxedLongInt(EnhancedLongStream.of(LongStream.range(0, SIZE)).parallel().collect(collector)));
    }

    @Test
    void toLongIntMapOfAnEnhancedStreamRefusesAnElementThatOccursTwiceSequential() {
        final EnhancedLongStream twice = EnhancedLongStream.of(LongStream.of(1L, 2L, 1L));
        final LongCollector<ConcurrentLongIntMap> collector = PrimitiveCollectors.toLongIntMap(ENHANCED_VALUE_INT);
        CollectorChecks.assertDuplicateKeyReported(() -> twice.collect(collector), "Duplicate key 1");
    }

    @Test
    void toLongIntMapOfAnEnhancedStreamRefusesAnElementThatOccursTwiceParallel() {
        final EnhancedLongStream twice =
                EnhancedLongStream.of(LongStream.range(0, SIZE).map(ELEMENT_MOD_5000).parallel());
        final LongCollector<ConcurrentLongIntMap> collector = PrimitiveCollectors.toLongIntMap(ENHANCED_VALUE_INT);
        CollectorChecks.assertDuplicateKeyReported(() -> twice.collect(collector), "Duplicate key ");
    }

    @Test
    void toLongIntMapNamesANullArgument() {
        assertEquals("key", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongIntMap(NULL_KEY, VALUE_INT)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongIntMap(KEY, NULL_VALUE_INT)).getMessage());
        assertEquals("key", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongIntMap(NULL_KEY, VALUE_INT, MERGE_INT)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongIntMap(KEY, NULL_VALUE_INT, MERGE_INT)).getMessage());
        assertEquals("merge", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongIntMap(KEY, VALUE_INT, NULL_MERGE_INT)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongIntMap(NULL_ENHANCED_VALUE_INT)).getMessage());
    }

    @Test
    void toLongIntMapIsConcurrentUnorderedAndIdentityFinish() {
        final Collector<Integer, ?, ConcurrentLongIntMap> plain = PrimitiveCollectors.toLongIntMap(KEY, VALUE_INT);
        final Collector<Integer, ?, ConcurrentLongIntMap> merging =
                PrimitiveCollectors.toLongIntMap(KEY, VALUE_INT, MERGE_INT);
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(plain);
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(merging);
    }

    @Test
    void theCombinerOfToLongIntMapRefusesAKeyBothContainersHold() {
        final List<Integer> first = List.of(1, 2);
        final List<Integer> second = List.of(2, 3);
        final Collector<Integer, ?, ConcurrentLongIntMap> collector = PrimitiveCollectors.toLongIntMap(KEY, VALUE_INT);
        CollectorChecks.assertDuplicateKeyReported(
                () -> CollectorChecks.combineDirectly(collector, first, second), "Duplicate key 2");
    }

    @Test
    void theCombinerOfToLongIntMapWithMergeMergesAKeyBothContainersHold() {
        final List<Integer> first = List.of(1, 2);
        final List<Integer> second = List.of(2, 3);
        final Collector<Integer, ?, ConcurrentLongIntMap> collector =
                PrimitiveCollectors.toLongIntMap(KEY, VALUE_INT, MERGE_INT);
        final Map<Long, Integer> expected = Stream.concat(first.stream(), second.stream()).collect(
                Collectors.toMap(Integer::longValue, VALUE_INT::applyAsInt, Integer::sum));
        assertEquals(expected, boxedLongInt(CollectorChecks.combineDirectly(collector, first, second)));
    }

    @Test
    void theCombinerOfToLongIntMapOfAnEnhancedStreamRefusesAKeyBothContainersHold() {
        final LongCollector<ConcurrentLongIntMap> collector = PrimitiveCollectors.toLongIntMap(ENHANCED_VALUE_INT);
        CollectorChecks.assertDuplicateKeyReported(() -> CollectorChecks.combineDirectly(
                collector, new long[] {1, 2}, new long[] {2, 3}), "Duplicate key 2");
    }

    private static Map<Long, Long> boxedLongLong(ConcurrentLongLongMap map) {
        final Map<Long, Long> boxed = new HashMap<>();
        map.forEach(boxed::put);
        return boxed;
    }

    @Test
    void toLongLongMapCollectsWhatToConcurrentMapCollectsSequential() {
        final Map<Long, Long> expected = ELEMENTS.stream().collect(
                Collectors.toConcurrentMap(Integer::longValue, VALUE_LONG::applyAsLong));
        final Collector<Integer, ?, ConcurrentLongLongMap> collector =
                PrimitiveCollectors.toLongLongMap(KEY, VALUE_LONG);
        assertEquals(expected, boxedLongLong(ELEMENTS.stream().collect(collector)));
    }

    @Test
    void toLongLongMapCollectsWhatToConcurrentMapCollectsParallel() {
        final Map<Long, Long> expected = ELEMENTS.stream().collect(
                Collectors.toConcurrentMap(Integer::longValue, VALUE_LONG::applyAsLong));
        final Collector<Integer, ?, ConcurrentLongLongMap> collector =
                PrimitiveCollectors.toLongLongMap(KEY, VALUE_LONG);
        assertEquals(expected, boxedLongLong(ELEMENTS.stream().parallel().collect(collector)));
    }

    @Test
    void toLongLongMapWithMergeCollectsWhatToMapCollectsSequential() {
        final Map<Long, Long> expected = ELEMENTS.stream().collect(
                Collectors.toMap(KEY_MOD_100::applyAsLong, VALUE_LONG::applyAsLong, Long::sum));
        final Collector<Integer, ?, ConcurrentLongLongMap> collector =
                PrimitiveCollectors.toLongLongMap(KEY_MOD_100, VALUE_LONG, MERGE_LONG);
        assertEquals(expected, boxedLongLong(ELEMENTS.stream().collect(collector)));
    }

    @Test
    void toLongLongMapWithMergeCollectsWhatToMapCollectsParallel() {
        final Map<Long, Long> expected = ELEMENTS.stream().collect(
                Collectors.toMap(KEY_MOD_100::applyAsLong, VALUE_LONG::applyAsLong, Long::sum));
        final Collector<Integer, ?, ConcurrentLongLongMap> collector =
                PrimitiveCollectors.toLongLongMap(KEY_MOD_100, VALUE_LONG, MERGE_LONG);
        assertEquals(expected, boxedLongLong(ELEMENTS.stream().parallel().collect(collector)));
    }

    @Test
    void toLongLongMapRefusesADuplicateKeyNamingTheKeyAndBothValuesSequential() {
        final List<Integer> clashing = List.of(1, 2, 3, 4);
        final Collector<Integer, ?, ConcurrentLongLongMap> collector =
                PrimitiveCollectors.toLongLongMap(KEY_MOD_3, VALUE_LONG);
        CollectorChecks.assertDuplicateKeyReported(
                () -> clashing.stream().collect(collector), "Duplicate key 1", "10", "40");
    }

    @Test
    void toLongLongMapRefusesADuplicateKeyParallel() {
        final Collector<Integer, ?, ConcurrentLongLongMap> collector =
                PrimitiveCollectors.toLongLongMap(KEY_MOD_5000, VALUE_LONG);
        CollectorChecks.assertDuplicateKeyReported(
                () -> ELEMENTS.stream().parallel().collect(collector), "Duplicate key ");
    }

    @Test
    void toLongLongMapOfAnEnhancedStreamCollectsWhatToMapCollectsSequential() {
        final Map<Long, Long> expected = LongStream.range(0, SIZE).boxed().collect(
                Collectors.toMap(Function.identity(), ENHANCED_VALUE_LONG::applyAsLong));
        final LongCollector<ConcurrentLongLongMap> collector = PrimitiveCollectors.toLongLongMap(ENHANCED_VALUE_LONG);
        assertEquals(expected, boxedLongLong(EnhancedLongStream.of(LongStream.range(0, SIZE)).collect(collector)));
    }

    @Test
    void toLongLongMapOfAnEnhancedStreamCollectsWhatToMapCollectsParallel() {
        final Map<Long, Long> expected = LongStream.range(0, SIZE).boxed().collect(
                Collectors.toMap(Function.identity(), ENHANCED_VALUE_LONG::applyAsLong));
        final LongCollector<ConcurrentLongLongMap> collector = PrimitiveCollectors.toLongLongMap(ENHANCED_VALUE_LONG);
        assertEquals(expected,
                boxedLongLong(EnhancedLongStream.of(LongStream.range(0, SIZE)).parallel().collect(collector)));
    }

    @Test
    void toLongLongMapOfAnEnhancedStreamRefusesAnElementThatOccursTwiceSequential() {
        final EnhancedLongStream twice = EnhancedLongStream.of(LongStream.of(1L, 2L, 1L));
        final LongCollector<ConcurrentLongLongMap> collector = PrimitiveCollectors.toLongLongMap(ENHANCED_VALUE_LONG);
        CollectorChecks.assertDuplicateKeyReported(() -> twice.collect(collector), "Duplicate key 1");
    }

    @Test
    void toLongLongMapOfAnEnhancedStreamRefusesAnElementThatOccursTwiceParallel() {
        final EnhancedLongStream twice =
                EnhancedLongStream.of(LongStream.range(0, SIZE).map(ELEMENT_MOD_5000).parallel());
        final LongCollector<ConcurrentLongLongMap> collector = PrimitiveCollectors.toLongLongMap(ENHANCED_VALUE_LONG);
        CollectorChecks.assertDuplicateKeyReported(() -> twice.collect(collector), "Duplicate key ");
    }

    @Test
    void toLongLongMapNamesANullArgument() {
        assertEquals("key", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongLongMap(NULL_KEY, VALUE_LONG)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongLongMap(KEY, NULL_VALUE_LONG)).getMessage());
        assertEquals("key", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongLongMap(NULL_KEY, VALUE_LONG, MERGE_LONG)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongLongMap(KEY, NULL_VALUE_LONG, MERGE_LONG)).getMessage());
        assertEquals("merge", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongLongMap(KEY, VALUE_LONG, NULL_MERGE_LONG)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongLongMap(NULL_ENHANCED_VALUE_LONG)).getMessage());
    }

    @Test
    void toLongLongMapIsConcurrentUnorderedAndIdentityFinish() {
        final Collector<Integer, ?, ConcurrentLongLongMap> plain = PrimitiveCollectors.toLongLongMap(KEY, VALUE_LONG);
        final Collector<Integer, ?, ConcurrentLongLongMap> merging =
                PrimitiveCollectors.toLongLongMap(KEY, VALUE_LONG, MERGE_LONG);
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(plain);
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(merging);
    }

    @Test
    void theCombinerOfToLongLongMapRefusesAKeyBothContainersHold() {
        final List<Integer> first = List.of(1, 2);
        final List<Integer> second = List.of(2, 3);
        final Collector<Integer, ?, ConcurrentLongLongMap> collector =
                PrimitiveCollectors.toLongLongMap(KEY, VALUE_LONG);
        CollectorChecks.assertDuplicateKeyReported(
                () -> CollectorChecks.combineDirectly(collector, first, second), "Duplicate key 2");
    }

    @Test
    void theCombinerOfToLongLongMapWithMergeMergesAKeyBothContainersHold() {
        final List<Integer> first = List.of(1, 2);
        final List<Integer> second = List.of(2, 3);
        final Collector<Integer, ?, ConcurrentLongLongMap> collector =
                PrimitiveCollectors.toLongLongMap(KEY, VALUE_LONG, MERGE_LONG);
        final Map<Long, Long> expected = Stream.concat(first.stream(), second.stream()).collect(
                Collectors.toMap(Integer::longValue, VALUE_LONG::applyAsLong, Long::sum));
        assertEquals(expected, boxedLongLong(CollectorChecks.combineDirectly(collector, first, second)));
    }

    @Test
    void theCombinerOfToLongLongMapOfAnEnhancedStreamRefusesAKeyBothContainersHold() {
        final LongCollector<ConcurrentLongLongMap> collector = PrimitiveCollectors.toLongLongMap(ENHANCED_VALUE_LONG);
        CollectorChecks.assertDuplicateKeyReported(() -> CollectorChecks.combineDirectly(
                collector, new long[] {1, 2}, new long[] {2, 3}), "Duplicate key 2");
    }

    private static Map<Long, Double> boxedLongDouble(ConcurrentLongDoubleMap map) {
        final Map<Long, Double> boxed = new HashMap<>();
        map.forEach(boxed::put);
        return boxed;
    }

    @Test
    void toLongDoubleMapCollectsWhatToConcurrentMapCollectsSequential() {
        final Map<Long, Double> expected = ELEMENTS.stream().collect(
                Collectors.toConcurrentMap(Integer::longValue, VALUE_DOUBLE::applyAsDouble));
        final Collector<Integer, ?, ConcurrentLongDoubleMap> collector =
                PrimitiveCollectors.toLongDoubleMap(KEY, VALUE_DOUBLE);
        assertEquals(expected, boxedLongDouble(ELEMENTS.stream().collect(collector)));
    }

    @Test
    void toLongDoubleMapCollectsWhatToConcurrentMapCollectsParallel() {
        final Map<Long, Double> expected = ELEMENTS.stream().collect(
                Collectors.toConcurrentMap(Integer::longValue, VALUE_DOUBLE::applyAsDouble));
        final Collector<Integer, ?, ConcurrentLongDoubleMap> collector =
                PrimitiveCollectors.toLongDoubleMap(KEY, VALUE_DOUBLE);
        assertEquals(expected, boxedLongDouble(ELEMENTS.stream().parallel().collect(collector)));
    }

    @Test
    void toLongDoubleMapWithMergeCollectsWhatToMapCollectsSequential() {
        final Map<Long, Double> expected = ELEMENTS.stream().collect(
                Collectors.toMap(KEY_MOD_100::applyAsLong, VALUE_DOUBLE::applyAsDouble, Double::sum));
        final Collector<Integer, ?, ConcurrentLongDoubleMap> collector =
                PrimitiveCollectors.toLongDoubleMap(KEY_MOD_100, VALUE_DOUBLE, MERGE_DOUBLE);
        assertEquals(expected, boxedLongDouble(ELEMENTS.stream().collect(collector)));
    }

    @Test
    void toLongDoubleMapWithMergeCollectsWhatToMapCollectsParallel() {
        final Map<Long, Double> expected = ELEMENTS.stream().collect(
                Collectors.toMap(KEY_MOD_100::applyAsLong, VALUE_DOUBLE::applyAsDouble, Double::sum));
        final Collector<Integer, ?, ConcurrentLongDoubleMap> collector =
                PrimitiveCollectors.toLongDoubleMap(KEY_MOD_100, VALUE_DOUBLE, MERGE_DOUBLE);
        assertEquals(expected, boxedLongDouble(ELEMENTS.stream().parallel().collect(collector)));
    }

    @Test
    void toLongDoubleMapRefusesADuplicateKeyNamingTheKeyAndBothValuesSequential() {
        final List<Integer> clashing = List.of(1, 2, 3, 4);
        final Collector<Integer, ?, ConcurrentLongDoubleMap> collector =
                PrimitiveCollectors.toLongDoubleMap(KEY_MOD_3, VALUE_DOUBLE);
        CollectorChecks.assertDuplicateKeyReported(
                () -> clashing.stream().collect(collector), "Duplicate key 1", "0.5", "2.0");
    }

    @Test
    void toLongDoubleMapRefusesADuplicateKeyParallel() {
        final Collector<Integer, ?, ConcurrentLongDoubleMap> collector =
                PrimitiveCollectors.toLongDoubleMap(KEY_MOD_5000, VALUE_DOUBLE);
        CollectorChecks.assertDuplicateKeyReported(
                () -> ELEMENTS.stream().parallel().collect(collector), "Duplicate key ");
    }

    @Test
    void toLongDoubleMapOfAnEnhancedStreamCollectsWhatToMapCollectsSequential() {
        final Map<Long, Double> expected = LongStream.range(0, SIZE).boxed().collect(
                Collectors.toMap(Function.identity(), ENHANCED_VALUE_DOUBLE::applyAsDouble));
        final LongCollector<ConcurrentLongDoubleMap> collector =
                PrimitiveCollectors.toLongDoubleMap(ENHANCED_VALUE_DOUBLE);
        assertEquals(expected, boxedLongDouble(EnhancedLongStream.of(LongStream.range(0, SIZE)).collect(collector)));
    }

    @Test
    void toLongDoubleMapOfAnEnhancedStreamCollectsWhatToMapCollectsParallel() {
        final Map<Long, Double> expected = LongStream.range(0, SIZE).boxed().collect(
                Collectors.toMap(Function.identity(), ENHANCED_VALUE_DOUBLE::applyAsDouble));
        final LongCollector<ConcurrentLongDoubleMap> collector =
                PrimitiveCollectors.toLongDoubleMap(ENHANCED_VALUE_DOUBLE);
        assertEquals(expected,
                boxedLongDouble(EnhancedLongStream.of(LongStream.range(0, SIZE)).parallel().collect(collector)));
    }

    @Test
    void toLongDoubleMapOfAnEnhancedStreamRefusesAnElementThatOccursTwiceSequential() {
        final EnhancedLongStream twice = EnhancedLongStream.of(LongStream.of(1L, 2L, 1L));
        final LongCollector<ConcurrentLongDoubleMap> collector =
                PrimitiveCollectors.toLongDoubleMap(ENHANCED_VALUE_DOUBLE);
        CollectorChecks.assertDuplicateKeyReported(() -> twice.collect(collector), "Duplicate key 1");
    }

    @Test
    void toLongDoubleMapOfAnEnhancedStreamRefusesAnElementThatOccursTwiceParallel() {
        final EnhancedLongStream twice =
                EnhancedLongStream.of(LongStream.range(0, SIZE).map(ELEMENT_MOD_5000).parallel());
        final LongCollector<ConcurrentLongDoubleMap> collector =
                PrimitiveCollectors.toLongDoubleMap(ENHANCED_VALUE_DOUBLE);
        CollectorChecks.assertDuplicateKeyReported(() -> twice.collect(collector), "Duplicate key ");
    }

    @Test
    void toLongDoubleMapNamesANullArgument() {
        assertEquals("key", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongDoubleMap(NULL_KEY, VALUE_DOUBLE)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongDoubleMap(KEY, NULL_VALUE_DOUBLE)).getMessage());
        assertEquals("key", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongDoubleMap(NULL_KEY, VALUE_DOUBLE, MERGE_DOUBLE)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongDoubleMap(KEY, NULL_VALUE_DOUBLE, MERGE_DOUBLE)).getMessage());
        assertEquals("merge", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongDoubleMap(KEY, VALUE_DOUBLE, NULL_MERGE_DOUBLE)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongDoubleMap(NULL_ENHANCED_VALUE_DOUBLE)).getMessage());
    }

    @Test
    void toLongDoubleMapIsConcurrentUnorderedAndIdentityFinish() {
        final Collector<Integer, ?, ConcurrentLongDoubleMap> plain =
                PrimitiveCollectors.toLongDoubleMap(KEY, VALUE_DOUBLE);
        final Collector<Integer, ?, ConcurrentLongDoubleMap> merging =
                PrimitiveCollectors.toLongDoubleMap(KEY, VALUE_DOUBLE, MERGE_DOUBLE);
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(plain);
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(merging);
    }

    @Test
    void theCombinerOfToLongDoubleMapRefusesAKeyBothContainersHold() {
        final List<Integer> first = List.of(1, 2);
        final List<Integer> second = List.of(2, 3);
        final Collector<Integer, ?, ConcurrentLongDoubleMap> collector =
                PrimitiveCollectors.toLongDoubleMap(KEY, VALUE_DOUBLE);
        CollectorChecks.assertDuplicateKeyReported(
                () -> CollectorChecks.combineDirectly(collector, first, second), "Duplicate key 2");
    }

    @Test
    void theCombinerOfToLongDoubleMapWithMergeMergesAKeyBothContainersHold() {
        final List<Integer> first = List.of(1, 2);
        final List<Integer> second = List.of(2, 3);
        final Collector<Integer, ?, ConcurrentLongDoubleMap> collector =
                PrimitiveCollectors.toLongDoubleMap(KEY, VALUE_DOUBLE, MERGE_DOUBLE);
        final Map<Long, Double> expected = Stream.concat(first.stream(), second.stream()).collect(
                Collectors.toMap(Integer::longValue, VALUE_DOUBLE::applyAsDouble, Double::sum));
        assertEquals(expected, boxedLongDouble(CollectorChecks.combineDirectly(collector, first, second)));
    }

    @Test
    void theCombinerOfToLongDoubleMapOfAnEnhancedStreamRefusesAKeyBothContainersHold() {
        final LongCollector<ConcurrentLongDoubleMap> collector =
                PrimitiveCollectors.toLongDoubleMap(ENHANCED_VALUE_DOUBLE);
        CollectorChecks.assertDuplicateKeyReported(() -> CollectorChecks.combineDirectly(
                collector, new long[] {1, 2}, new long[] {2, 3}), "Duplicate key 2");
    }

    private static Map<Long, String> boxedLongObject(ConcurrentLongObjectMap<String> map) {
        final Map<Long, String> boxed = new HashMap<>();
        map.forEach(boxed::put);
        return boxed;
    }

    @Test
    void toLongObjectMapCollectsWhatToConcurrentMapCollectsSequential() {
        final Map<Long, String> expected = ELEMENTS.stream().collect(
                Collectors.toConcurrentMap(Integer::longValue, VALUE_OBJECT));
        final Collector<Integer, ?, ConcurrentLongObjectMap<String>> collector =
                PrimitiveCollectors.toLongObjectMap(KEY, VALUE_OBJECT);
        assertEquals(expected, boxedLongObject(ELEMENTS.stream().collect(collector)));
    }

    @Test
    void toLongObjectMapCollectsWhatToConcurrentMapCollectsParallel() {
        final Map<Long, String> expected = ELEMENTS.stream().collect(
                Collectors.toConcurrentMap(Integer::longValue, VALUE_OBJECT));
        final Collector<Integer, ?, ConcurrentLongObjectMap<String>> collector =
                PrimitiveCollectors.toLongObjectMap(KEY, VALUE_OBJECT);
        assertEquals(expected, boxedLongObject(ELEMENTS.stream().parallel().collect(collector)));
    }

    @Test
    void toLongObjectMapWithMergeCollectsWhatToMapCollectsSequential() {
        final Map<Long, String> expected = ELEMENTS.stream().collect(
                Collectors.toMap(KEY_MOD_100::applyAsLong, VALUE_OBJECT, CollectorChecks::greater));
        final Collector<Integer, ?, ConcurrentLongObjectMap<String>> collector =
                PrimitiveCollectors.toLongObjectMap(KEY_MOD_100, VALUE_OBJECT, MERGE_OBJECT);
        assertEquals(expected, boxedLongObject(ELEMENTS.stream().collect(collector)));
    }

    @Test
    void toLongObjectMapWithMergeCollectsWhatToMapCollectsParallel() {
        final Map<Long, String> expected = ELEMENTS.stream().collect(
                Collectors.toMap(KEY_MOD_100::applyAsLong, VALUE_OBJECT, CollectorChecks::greater));
        final Collector<Integer, ?, ConcurrentLongObjectMap<String>> collector =
                PrimitiveCollectors.toLongObjectMap(KEY_MOD_100, VALUE_OBJECT, MERGE_OBJECT);
        assertEquals(expected, boxedLongObject(ELEMENTS.stream().parallel().collect(collector)));
    }

    @Test
    void toLongObjectMapRefusesADuplicateKeyNamingTheKeyAndBothValuesSequential() {
        final List<Integer> clashing = List.of(1, 2, 3, 4);
        final Collector<Integer, ?, ConcurrentLongObjectMap<String>> collector =
                PrimitiveCollectors.toLongObjectMap(KEY_MOD_3, VALUE_OBJECT);
        CollectorChecks.assertDuplicateKeyReported(
                () -> clashing.stream().collect(collector), "Duplicate key 1", "v1", "v4");
    }

    @Test
    void toLongObjectMapRefusesADuplicateKeyParallel() {
        final Collector<Integer, ?, ConcurrentLongObjectMap<String>> collector =
                PrimitiveCollectors.toLongObjectMap(KEY_MOD_5000, VALUE_OBJECT);
        CollectorChecks.assertDuplicateKeyReported(
                () -> ELEMENTS.stream().parallel().collect(collector), "Duplicate key ");
    }

    @Test
    void toLongObjectMapOfAnEnhancedStreamCollectsWhatToMapCollectsSequential() {
        final Map<Long, String> expected = LongStream.range(0, SIZE).boxed().collect(
                Collectors.toMap(Function.identity(), ENHANCED_VALUE_OBJECT::apply));
        final LongCollector<ConcurrentLongObjectMap<String>> collector =
                PrimitiveCollectors.toLongObjectMap(ENHANCED_VALUE_OBJECT);
        assertEquals(expected, boxedLongObject(EnhancedLongStream.of(LongStream.range(0, SIZE)).collect(collector)));
    }

    @Test
    void toLongObjectMapOfAnEnhancedStreamCollectsWhatToMapCollectsParallel() {
        final Map<Long, String> expected = LongStream.range(0, SIZE).boxed().collect(
                Collectors.toMap(Function.identity(), ENHANCED_VALUE_OBJECT::apply));
        final LongCollector<ConcurrentLongObjectMap<String>> collector =
                PrimitiveCollectors.toLongObjectMap(ENHANCED_VALUE_OBJECT);
        assertEquals(expected,
                boxedLongObject(EnhancedLongStream.of(LongStream.range(0, SIZE)).parallel().collect(collector)));
    }

    @Test
    void toLongObjectMapOfAnEnhancedStreamRefusesAnElementThatOccursTwiceSequential() {
        final EnhancedLongStream twice = EnhancedLongStream.of(LongStream.of(1L, 2L, 1L));
        final LongCollector<ConcurrentLongObjectMap<String>> collector =
                PrimitiveCollectors.toLongObjectMap(ENHANCED_VALUE_OBJECT);
        CollectorChecks.assertDuplicateKeyReported(() -> twice.collect(collector), "Duplicate key 1");
    }

    @Test
    void toLongObjectMapOfAnEnhancedStreamRefusesAnElementThatOccursTwiceParallel() {
        final EnhancedLongStream twice =
                EnhancedLongStream.of(LongStream.range(0, SIZE).map(ELEMENT_MOD_5000).parallel());
        final LongCollector<ConcurrentLongObjectMap<String>> collector =
                PrimitiveCollectors.toLongObjectMap(ENHANCED_VALUE_OBJECT);
        CollectorChecks.assertDuplicateKeyReported(() -> twice.collect(collector), "Duplicate key ");
    }

    @Test
    void toLongObjectMapNamesANullArgument() {
        assertEquals("key", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongObjectMap(NULL_KEY, VALUE_OBJECT)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongObjectMap(KEY, NULL_VALUE_OBJECT)).getMessage());
        assertEquals("key", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongObjectMap(NULL_KEY, VALUE_OBJECT, MERGE_OBJECT)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongObjectMap(KEY, NULL_VALUE_OBJECT, MERGE_OBJECT)).getMessage());
        assertEquals("merge", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongObjectMap(KEY, VALUE_OBJECT, NULL_MERGE_OBJECT)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toLongObjectMap(NULL_ENHANCED_VALUE_OBJECT)).getMessage());
    }

    @Test
    void toLongObjectMapIsConcurrentUnorderedAndIdentityFinish() {
        final Collector<Integer, ?, ConcurrentLongObjectMap<String>> plain =
                PrimitiveCollectors.toLongObjectMap(KEY, VALUE_OBJECT);
        final Collector<Integer, ?, ConcurrentLongObjectMap<String>> merging =
                PrimitiveCollectors.toLongObjectMap(KEY, VALUE_OBJECT, MERGE_OBJECT);
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(plain);
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(merging);
    }

    @Test
    void theCombinerOfToLongObjectMapRefusesAKeyBothContainersHold() {
        final List<Integer> first = List.of(1, 2);
        final List<Integer> second = List.of(2, 3);
        final Collector<Integer, ?, ConcurrentLongObjectMap<String>> collector =
                PrimitiveCollectors.toLongObjectMap(KEY, VALUE_OBJECT);
        CollectorChecks.assertDuplicateKeyReported(
                () -> CollectorChecks.combineDirectly(collector, first, second), "Duplicate key 2");
    }

    @Test
    void theCombinerOfToLongObjectMapWithMergeMergesAKeyBothContainersHold() {
        final List<Integer> first = List.of(1, 2);
        final List<Integer> second = List.of(2, 3);
        final Collector<Integer, ?, ConcurrentLongObjectMap<String>> collector =
                PrimitiveCollectors.toLongObjectMap(KEY, VALUE_OBJECT, MERGE_OBJECT);
        final Map<Long, String> expected = Stream.concat(first.stream(), second.stream()).collect(
                Collectors.toMap(Integer::longValue, VALUE_OBJECT, CollectorChecks::greater));
        assertEquals(expected, boxedLongObject(CollectorChecks.combineDirectly(collector, first, second)));
    }

    @Test
    void theCombinerOfToLongObjectMapOfAnEnhancedStreamRefusesAKeyBothContainersHold() {
        final LongCollector<ConcurrentLongObjectMap<String>> collector =
                PrimitiveCollectors.toLongObjectMap(ENHANCED_VALUE_OBJECT);
        CollectorChecks.assertDuplicateKeyReported(() -> CollectorChecks.combineDirectly(
                collector, new long[] {1, 2}, new long[] {2, 3}), "Duplicate key 2");
    }

    @Test
    void toLongObjectMapRefusesANullValueOfTheValueFunction() {
        final Collector<Integer, ?, ConcurrentLongObjectMap<String>> collector =
                PrimitiveCollectors.toLongObjectMap(KEY, element -> null);
        final LongCollector<ConcurrentLongObjectMap<String>> enhancedCollector =
                PrimitiveCollectors.toLongObjectMap(element -> null);
        final EnhancedLongStream range = EnhancedLongStream.of(LongStream.range(0, SIZE));
        CollectorChecks.assertNullPointer(() -> ELEMENTS.stream().collect(collector));
        CollectorChecks.assertNullPointer(() -> range.collect(enhancedCollector));
    }
}
