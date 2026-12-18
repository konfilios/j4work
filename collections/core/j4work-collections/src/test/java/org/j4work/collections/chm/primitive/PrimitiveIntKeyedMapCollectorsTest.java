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
import java.util.function.IntFunction;
import java.util.function.IntToDoubleFunction;
import java.util.function.IntToLongFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.LongBinaryOperator;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.j4work.collections.primitive.map.ConcurrentIntDoubleMap;
import org.j4work.collections.primitive.map.ConcurrentIntIntMap;
import org.j4work.collections.primitive.map.ConcurrentIntLongMap;
import org.j4work.collections.primitive.map.ConcurrentIntObjectMap;
import org.j4work.collections.primitive.stream.EnhancedIntStream;
import org.j4work.collections.primitive.stream.IntCollector;
import org.junit.jupiter.api.Test;

/**
 * The collectors of {@link PrimitiveCollectors} of the maps with int keys, each against the boxed collector of the JDK
 * on the same 10,000 elements, sequential and parallel: the plain form against {@code Collectors.toConcurrentMap}, the
 * form with a merge function against {@code Collectors.toMap}, the form for the elements of an enhanced stream against
 * {@code Collectors.toMap} of the boxed range. A duplicate key without a merge function is refused with its key and
 * both values, a null argument is refused by name, the collector of an object stream is concurrent, unordered and
 * finishes with the identity, and the combiner, called directly, applies the rule of the accumulator.
 */
class PrimitiveIntKeyedMapCollectorsTest {

    static final ToIntFunction<Integer> KEY = Integer::intValue;
    static final ToIntFunction<Integer> KEY_MOD_100 = element -> element % 100;
    static final ToIntFunction<Integer> KEY_MOD_3 = element -> element % 3;
    static final ToIntFunction<Integer> KEY_MOD_5000 = element -> element % 5000;
    static final IntUnaryOperator ELEMENT_MOD_5000 = element -> element % 5000;
    private static final ToIntFunction<Integer> NULL_KEY = null;
    static final ToIntFunction<Integer> VALUE_INT = element -> (int) (element * 10L);
    static final IntBinaryOperator MERGE_INT = Integer::sum;
    static final IntUnaryOperator ENHANCED_VALUE_INT = element -> (int) (element * 10L);
    private static final ToIntFunction<Integer> NULL_VALUE_INT = null;
    private static final IntBinaryOperator NULL_MERGE_INT = null;
    private static final IntUnaryOperator NULL_ENHANCED_VALUE_INT = null;
    static final ToLongFunction<Integer> VALUE_LONG = element -> element * 10L;
    static final LongBinaryOperator MERGE_LONG = Long::sum;
    static final IntToLongFunction ENHANCED_VALUE_LONG = element -> element * 10L;
    private static final ToLongFunction<Integer> NULL_VALUE_LONG = null;
    private static final LongBinaryOperator NULL_MERGE_LONG = null;
    private static final IntToLongFunction NULL_ENHANCED_VALUE_LONG = null;
    static final ToDoubleFunction<Integer> VALUE_DOUBLE = element -> element * 0.5;
    static final DoubleBinaryOperator MERGE_DOUBLE = Double::sum;
    static final IntToDoubleFunction ENHANCED_VALUE_DOUBLE = element -> element * 0.5;
    private static final ToDoubleFunction<Integer> NULL_VALUE_DOUBLE = null;
    private static final DoubleBinaryOperator NULL_MERGE_DOUBLE = null;
    private static final IntToDoubleFunction NULL_ENHANCED_VALUE_DOUBLE = null;
    static final Function<Integer, String> VALUE_OBJECT = element -> "v" + element;
    static final BinaryOperator<String> MERGE_OBJECT = CollectorChecks::greater;
    static final IntFunction<String> ENHANCED_VALUE_OBJECT = element -> "v" + element;
    private static final Function<Integer, String> NULL_VALUE_OBJECT = null;
    private static final BinaryOperator<String> NULL_MERGE_OBJECT = null;
    private static final IntFunction<String> NULL_ENHANCED_VALUE_OBJECT = null;

    private static Map<Integer, Integer> boxedIntInt(ConcurrentIntIntMap map) {
        final Map<Integer, Integer> boxed = new HashMap<>();
        map.forEach(boxed::put);
        return boxed;
    }

    @Test
    void toIntIntMapCollectsWhatToConcurrentMapCollectsSequential() {
        final Map<Integer, Integer> expected = ELEMENTS.stream().collect(
                Collectors.toConcurrentMap(Integer::intValue, VALUE_INT::applyAsInt));
        final Collector<Integer, ?, ConcurrentIntIntMap> collector = PrimitiveCollectors.toIntIntMap(KEY, VALUE_INT);
        assertEquals(expected, boxedIntInt(ELEMENTS.stream().collect(collector)));
    }

    @Test
    void toIntIntMapCollectsWhatToConcurrentMapCollectsParallel() {
        final Map<Integer, Integer> expected = ELEMENTS.stream().collect(
                Collectors.toConcurrentMap(Integer::intValue, VALUE_INT::applyAsInt));
        final Collector<Integer, ?, ConcurrentIntIntMap> collector = PrimitiveCollectors.toIntIntMap(KEY, VALUE_INT);
        assertEquals(expected, boxedIntInt(ELEMENTS.stream().parallel().collect(collector)));
    }

    @Test
    void toIntIntMapWithMergeCollectsWhatToMapCollectsSequential() {
        final Map<Integer, Integer> expected = ELEMENTS.stream().collect(
                Collectors.toMap(KEY_MOD_100::applyAsInt, VALUE_INT::applyAsInt, Integer::sum));
        final Collector<Integer, ?, ConcurrentIntIntMap> collector =
                PrimitiveCollectors.toIntIntMap(KEY_MOD_100, VALUE_INT, MERGE_INT);
        assertEquals(expected, boxedIntInt(ELEMENTS.stream().collect(collector)));
    }

    @Test
    void toIntIntMapWithMergeCollectsWhatToMapCollectsParallel() {
        final Map<Integer, Integer> expected = ELEMENTS.stream().collect(
                Collectors.toMap(KEY_MOD_100::applyAsInt, VALUE_INT::applyAsInt, Integer::sum));
        final Collector<Integer, ?, ConcurrentIntIntMap> collector =
                PrimitiveCollectors.toIntIntMap(KEY_MOD_100, VALUE_INT, MERGE_INT);
        assertEquals(expected, boxedIntInt(ELEMENTS.stream().parallel().collect(collector)));
    }

    @Test
    void toIntIntMapRefusesADuplicateKeyNamingTheKeyAndBothValuesSequential() {
        final List<Integer> clashing = List.of(1, 2, 3, 4);
        final Collector<Integer, ?, ConcurrentIntIntMap> collector =
                PrimitiveCollectors.toIntIntMap(KEY_MOD_3, VALUE_INT);
        CollectorChecks.assertDuplicateKeyReported(
                () -> clashing.stream().collect(collector), "Duplicate key 1", "10", "40");
    }

    @Test
    void toIntIntMapRefusesADuplicateKeyParallel() {
        final Collector<Integer, ?, ConcurrentIntIntMap> collector =
                PrimitiveCollectors.toIntIntMap(KEY_MOD_5000, VALUE_INT);
        CollectorChecks.assertDuplicateKeyReported(
                () -> ELEMENTS.stream().parallel().collect(collector), "Duplicate key ");
    }

    @Test
    void toIntIntMapOfAnEnhancedStreamCollectsWhatToMapCollectsSequential() {
        final Map<Integer, Integer> expected = IntStream.range(0, SIZE).boxed().collect(
                Collectors.toMap(Function.identity(), ENHANCED_VALUE_INT::applyAsInt));
        final IntCollector<ConcurrentIntIntMap> collector = PrimitiveCollectors.toIntIntMap(ENHANCED_VALUE_INT);
        assertEquals(expected, boxedIntInt(EnhancedIntStream.of(IntStream.range(0, SIZE)).collect(collector)));
    }

    @Test
    void toIntIntMapOfAnEnhancedStreamCollectsWhatToMapCollectsParallel() {
        final Map<Integer, Integer> expected = IntStream.range(0, SIZE).boxed().collect(
                Collectors.toMap(Function.identity(), ENHANCED_VALUE_INT::applyAsInt));
        final IntCollector<ConcurrentIntIntMap> collector = PrimitiveCollectors.toIntIntMap(ENHANCED_VALUE_INT);
        assertEquals(expected,
                boxedIntInt(EnhancedIntStream.of(IntStream.range(0, SIZE)).parallel().collect(collector)));
    }

    @Test
    void toIntIntMapOfAnEnhancedStreamRefusesAnElementThatOccursTwiceSequential() {
        final EnhancedIntStream twice = EnhancedIntStream.of(IntStream.of(1, 2, 1));
        final IntCollector<ConcurrentIntIntMap> collector = PrimitiveCollectors.toIntIntMap(ENHANCED_VALUE_INT);
        CollectorChecks.assertDuplicateKeyReported(() -> twice.collect(collector), "Duplicate key 1");
    }

    @Test
    void toIntIntMapOfAnEnhancedStreamRefusesAnElementThatOccursTwiceParallel() {
        final EnhancedIntStream twice = EnhancedIntStream.of(IntStream.range(0, SIZE).map(ELEMENT_MOD_5000).parallel());
        final IntCollector<ConcurrentIntIntMap> collector = PrimitiveCollectors.toIntIntMap(ENHANCED_VALUE_INT);
        CollectorChecks.assertDuplicateKeyReported(() -> twice.collect(collector), "Duplicate key ");
    }

    @Test
    void toIntIntMapNamesANullArgument() {
        assertEquals("key", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntIntMap(NULL_KEY, VALUE_INT)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntIntMap(KEY, NULL_VALUE_INT)).getMessage());
        assertEquals("key", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntIntMap(NULL_KEY, VALUE_INT, MERGE_INT)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntIntMap(KEY, NULL_VALUE_INT, MERGE_INT)).getMessage());
        assertEquals("merge", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntIntMap(KEY, VALUE_INT, NULL_MERGE_INT)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntIntMap(NULL_ENHANCED_VALUE_INT)).getMessage());
    }

    @Test
    void toIntIntMapIsConcurrentUnorderedAndIdentityFinish() {
        final Collector<Integer, ?, ConcurrentIntIntMap> plain = PrimitiveCollectors.toIntIntMap(KEY, VALUE_INT);
        final Collector<Integer, ?, ConcurrentIntIntMap> merging =
                PrimitiveCollectors.toIntIntMap(KEY, VALUE_INT, MERGE_INT);
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(plain);
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(merging);
    }

    @Test
    void theCombinerOfToIntIntMapRefusesAKeyBothContainersHold() {
        final List<Integer> first = List.of(1, 2);
        final List<Integer> second = List.of(2, 3);
        final Collector<Integer, ?, ConcurrentIntIntMap> collector = PrimitiveCollectors.toIntIntMap(KEY, VALUE_INT);
        CollectorChecks.assertDuplicateKeyReported(
                () -> CollectorChecks.combineDirectly(collector, first, second), "Duplicate key 2");
    }

    @Test
    void theCombinerOfToIntIntMapWithMergeMergesAKeyBothContainersHold() {
        final List<Integer> first = List.of(1, 2);
        final List<Integer> second = List.of(2, 3);
        final Collector<Integer, ?, ConcurrentIntIntMap> collector =
                PrimitiveCollectors.toIntIntMap(KEY, VALUE_INT, MERGE_INT);
        final Map<Integer, Integer> expected = Stream.concat(first.stream(), second.stream()).collect(
                Collectors.toMap(Integer::intValue, VALUE_INT::applyAsInt, Integer::sum));
        assertEquals(expected, boxedIntInt(CollectorChecks.combineDirectly(collector, first, second)));
    }

    @Test
    void theCombinerOfToIntIntMapOfAnEnhancedStreamRefusesAKeyBothContainersHold() {
        final IntCollector<ConcurrentIntIntMap> collector = PrimitiveCollectors.toIntIntMap(ENHANCED_VALUE_INT);
        CollectorChecks.assertDuplicateKeyReported(() -> CollectorChecks.combineDirectly(
                collector, new int[] {1, 2}, new int[] {2, 3}), "Duplicate key 2");
    }

    private static Map<Integer, Long> boxedIntLong(ConcurrentIntLongMap map) {
        final Map<Integer, Long> boxed = new HashMap<>();
        map.forEach(boxed::put);
        return boxed;
    }

    @Test
    void toIntLongMapCollectsWhatToConcurrentMapCollectsSequential() {
        final Map<Integer, Long> expected = ELEMENTS.stream().collect(
                Collectors.toConcurrentMap(Integer::intValue, VALUE_LONG::applyAsLong));
        final Collector<Integer, ?, ConcurrentIntLongMap> collector = PrimitiveCollectors.toIntLongMap(KEY, VALUE_LONG);
        assertEquals(expected, boxedIntLong(ELEMENTS.stream().collect(collector)));
    }

    @Test
    void toIntLongMapCollectsWhatToConcurrentMapCollectsParallel() {
        final Map<Integer, Long> expected = ELEMENTS.stream().collect(
                Collectors.toConcurrentMap(Integer::intValue, VALUE_LONG::applyAsLong));
        final Collector<Integer, ?, ConcurrentIntLongMap> collector = PrimitiveCollectors.toIntLongMap(KEY, VALUE_LONG);
        assertEquals(expected, boxedIntLong(ELEMENTS.stream().parallel().collect(collector)));
    }

    @Test
    void toIntLongMapWithMergeCollectsWhatToMapCollectsSequential() {
        final Map<Integer, Long> expected = ELEMENTS.stream().collect(
                Collectors.toMap(KEY_MOD_100::applyAsInt, VALUE_LONG::applyAsLong, Long::sum));
        final Collector<Integer, ?, ConcurrentIntLongMap> collector =
                PrimitiveCollectors.toIntLongMap(KEY_MOD_100, VALUE_LONG, MERGE_LONG);
        assertEquals(expected, boxedIntLong(ELEMENTS.stream().collect(collector)));
    }

    @Test
    void toIntLongMapWithMergeCollectsWhatToMapCollectsParallel() {
        final Map<Integer, Long> expected = ELEMENTS.stream().collect(
                Collectors.toMap(KEY_MOD_100::applyAsInt, VALUE_LONG::applyAsLong, Long::sum));
        final Collector<Integer, ?, ConcurrentIntLongMap> collector =
                PrimitiveCollectors.toIntLongMap(KEY_MOD_100, VALUE_LONG, MERGE_LONG);
        assertEquals(expected, boxedIntLong(ELEMENTS.stream().parallel().collect(collector)));
    }

    @Test
    void toIntLongMapRefusesADuplicateKeyNamingTheKeyAndBothValuesSequential() {
        final List<Integer> clashing = List.of(1, 2, 3, 4);
        final Collector<Integer, ?, ConcurrentIntLongMap> collector =
                PrimitiveCollectors.toIntLongMap(KEY_MOD_3, VALUE_LONG);
        CollectorChecks.assertDuplicateKeyReported(
                () -> clashing.stream().collect(collector), "Duplicate key 1", "10", "40");
    }

    @Test
    void toIntLongMapRefusesADuplicateKeyParallel() {
        final Collector<Integer, ?, ConcurrentIntLongMap> collector =
                PrimitiveCollectors.toIntLongMap(KEY_MOD_5000, VALUE_LONG);
        CollectorChecks.assertDuplicateKeyReported(
                () -> ELEMENTS.stream().parallel().collect(collector), "Duplicate key ");
    }

    @Test
    void toIntLongMapOfAnEnhancedStreamCollectsWhatToMapCollectsSequential() {
        final Map<Integer, Long> expected = IntStream.range(0, SIZE).boxed().collect(
                Collectors.toMap(Function.identity(), ENHANCED_VALUE_LONG::applyAsLong));
        final IntCollector<ConcurrentIntLongMap> collector = PrimitiveCollectors.toIntLongMap(ENHANCED_VALUE_LONG);
        assertEquals(expected, boxedIntLong(EnhancedIntStream.of(IntStream.range(0, SIZE)).collect(collector)));
    }

    @Test
    void toIntLongMapOfAnEnhancedStreamCollectsWhatToMapCollectsParallel() {
        final Map<Integer, Long> expected = IntStream.range(0, SIZE).boxed().collect(
                Collectors.toMap(Function.identity(), ENHANCED_VALUE_LONG::applyAsLong));
        final IntCollector<ConcurrentIntLongMap> collector = PrimitiveCollectors.toIntLongMap(ENHANCED_VALUE_LONG);
        assertEquals(expected,
                boxedIntLong(EnhancedIntStream.of(IntStream.range(0, SIZE)).parallel().collect(collector)));
    }

    @Test
    void toIntLongMapOfAnEnhancedStreamRefusesAnElementThatOccursTwiceSequential() {
        final EnhancedIntStream twice = EnhancedIntStream.of(IntStream.of(1, 2, 1));
        final IntCollector<ConcurrentIntLongMap> collector = PrimitiveCollectors.toIntLongMap(ENHANCED_VALUE_LONG);
        CollectorChecks.assertDuplicateKeyReported(() -> twice.collect(collector), "Duplicate key 1");
    }

    @Test
    void toIntLongMapOfAnEnhancedStreamRefusesAnElementThatOccursTwiceParallel() {
        final EnhancedIntStream twice = EnhancedIntStream.of(IntStream.range(0, SIZE).map(ELEMENT_MOD_5000).parallel());
        final IntCollector<ConcurrentIntLongMap> collector = PrimitiveCollectors.toIntLongMap(ENHANCED_VALUE_LONG);
        CollectorChecks.assertDuplicateKeyReported(() -> twice.collect(collector), "Duplicate key ");
    }

    @Test
    void toIntLongMapNamesANullArgument() {
        assertEquals("key", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntLongMap(NULL_KEY, VALUE_LONG)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntLongMap(KEY, NULL_VALUE_LONG)).getMessage());
        assertEquals("key", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntLongMap(NULL_KEY, VALUE_LONG, MERGE_LONG)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntLongMap(KEY, NULL_VALUE_LONG, MERGE_LONG)).getMessage());
        assertEquals("merge", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntLongMap(KEY, VALUE_LONG, NULL_MERGE_LONG)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntLongMap(NULL_ENHANCED_VALUE_LONG)).getMessage());
    }

    @Test
    void toIntLongMapIsConcurrentUnorderedAndIdentityFinish() {
        final Collector<Integer, ?, ConcurrentIntLongMap> plain = PrimitiveCollectors.toIntLongMap(KEY, VALUE_LONG);
        final Collector<Integer, ?, ConcurrentIntLongMap> merging =
                PrimitiveCollectors.toIntLongMap(KEY, VALUE_LONG, MERGE_LONG);
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(plain);
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(merging);
    }

    @Test
    void theCombinerOfToIntLongMapRefusesAKeyBothContainersHold() {
        final List<Integer> first = List.of(1, 2);
        final List<Integer> second = List.of(2, 3);
        final Collector<Integer, ?, ConcurrentIntLongMap> collector = PrimitiveCollectors.toIntLongMap(KEY, VALUE_LONG);
        CollectorChecks.assertDuplicateKeyReported(
                () -> CollectorChecks.combineDirectly(collector, first, second), "Duplicate key 2");
    }

    @Test
    void theCombinerOfToIntLongMapWithMergeMergesAKeyBothContainersHold() {
        final List<Integer> first = List.of(1, 2);
        final List<Integer> second = List.of(2, 3);
        final Collector<Integer, ?, ConcurrentIntLongMap> collector =
                PrimitiveCollectors.toIntLongMap(KEY, VALUE_LONG, MERGE_LONG);
        final Map<Integer, Long> expected = Stream.concat(first.stream(), second.stream()).collect(
                Collectors.toMap(Integer::intValue, VALUE_LONG::applyAsLong, Long::sum));
        assertEquals(expected, boxedIntLong(CollectorChecks.combineDirectly(collector, first, second)));
    }

    @Test
    void theCombinerOfToIntLongMapOfAnEnhancedStreamRefusesAKeyBothContainersHold() {
        final IntCollector<ConcurrentIntLongMap> collector = PrimitiveCollectors.toIntLongMap(ENHANCED_VALUE_LONG);
        CollectorChecks.assertDuplicateKeyReported(() -> CollectorChecks.combineDirectly(
                collector, new int[] {1, 2}, new int[] {2, 3}), "Duplicate key 2");
    }

    private static Map<Integer, Double> boxedIntDouble(ConcurrentIntDoubleMap map) {
        final Map<Integer, Double> boxed = new HashMap<>();
        map.forEach(boxed::put);
        return boxed;
    }

    @Test
    void toIntDoubleMapCollectsWhatToConcurrentMapCollectsSequential() {
        final Map<Integer, Double> expected = ELEMENTS.stream().collect(
                Collectors.toConcurrentMap(Integer::intValue, VALUE_DOUBLE::applyAsDouble));
        final Collector<Integer, ?, ConcurrentIntDoubleMap> collector =
                PrimitiveCollectors.toIntDoubleMap(KEY, VALUE_DOUBLE);
        assertEquals(expected, boxedIntDouble(ELEMENTS.stream().collect(collector)));
    }

    @Test
    void toIntDoubleMapCollectsWhatToConcurrentMapCollectsParallel() {
        final Map<Integer, Double> expected = ELEMENTS.stream().collect(
                Collectors.toConcurrentMap(Integer::intValue, VALUE_DOUBLE::applyAsDouble));
        final Collector<Integer, ?, ConcurrentIntDoubleMap> collector =
                PrimitiveCollectors.toIntDoubleMap(KEY, VALUE_DOUBLE);
        assertEquals(expected, boxedIntDouble(ELEMENTS.stream().parallel().collect(collector)));
    }

    @Test
    void toIntDoubleMapWithMergeCollectsWhatToMapCollectsSequential() {
        final Map<Integer, Double> expected = ELEMENTS.stream().collect(
                Collectors.toMap(KEY_MOD_100::applyAsInt, VALUE_DOUBLE::applyAsDouble, Double::sum));
        final Collector<Integer, ?, ConcurrentIntDoubleMap> collector =
                PrimitiveCollectors.toIntDoubleMap(KEY_MOD_100, VALUE_DOUBLE, MERGE_DOUBLE);
        assertEquals(expected, boxedIntDouble(ELEMENTS.stream().collect(collector)));
    }

    @Test
    void toIntDoubleMapWithMergeCollectsWhatToMapCollectsParallel() {
        final Map<Integer, Double> expected = ELEMENTS.stream().collect(
                Collectors.toMap(KEY_MOD_100::applyAsInt, VALUE_DOUBLE::applyAsDouble, Double::sum));
        final Collector<Integer, ?, ConcurrentIntDoubleMap> collector =
                PrimitiveCollectors.toIntDoubleMap(KEY_MOD_100, VALUE_DOUBLE, MERGE_DOUBLE);
        assertEquals(expected, boxedIntDouble(ELEMENTS.stream().parallel().collect(collector)));
    }

    @Test
    void toIntDoubleMapRefusesADuplicateKeyNamingTheKeyAndBothValuesSequential() {
        final List<Integer> clashing = List.of(1, 2, 3, 4);
        final Collector<Integer, ?, ConcurrentIntDoubleMap> collector =
                PrimitiveCollectors.toIntDoubleMap(KEY_MOD_3, VALUE_DOUBLE);
        CollectorChecks.assertDuplicateKeyReported(
                () -> clashing.stream().collect(collector), "Duplicate key 1", "0.5", "2.0");
    }

    @Test
    void toIntDoubleMapRefusesADuplicateKeyParallel() {
        final Collector<Integer, ?, ConcurrentIntDoubleMap> collector =
                PrimitiveCollectors.toIntDoubleMap(KEY_MOD_5000, VALUE_DOUBLE);
        CollectorChecks.assertDuplicateKeyReported(
                () -> ELEMENTS.stream().parallel().collect(collector), "Duplicate key ");
    }

    @Test
    void toIntDoubleMapOfAnEnhancedStreamCollectsWhatToMapCollectsSequential() {
        final Map<Integer, Double> expected = IntStream.range(0, SIZE).boxed().collect(
                Collectors.toMap(Function.identity(), ENHANCED_VALUE_DOUBLE::applyAsDouble));
        final IntCollector<ConcurrentIntDoubleMap> collector =
                PrimitiveCollectors.toIntDoubleMap(ENHANCED_VALUE_DOUBLE);
        assertEquals(expected, boxedIntDouble(EnhancedIntStream.of(IntStream.range(0, SIZE)).collect(collector)));
    }

    @Test
    void toIntDoubleMapOfAnEnhancedStreamCollectsWhatToMapCollectsParallel() {
        final Map<Integer, Double> expected = IntStream.range(0, SIZE).boxed().collect(
                Collectors.toMap(Function.identity(), ENHANCED_VALUE_DOUBLE::applyAsDouble));
        final IntCollector<ConcurrentIntDoubleMap> collector =
                PrimitiveCollectors.toIntDoubleMap(ENHANCED_VALUE_DOUBLE);
        assertEquals(expected,
                boxedIntDouble(EnhancedIntStream.of(IntStream.range(0, SIZE)).parallel().collect(collector)));
    }

    @Test
    void toIntDoubleMapOfAnEnhancedStreamRefusesAnElementThatOccursTwiceSequential() {
        final EnhancedIntStream twice = EnhancedIntStream.of(IntStream.of(1, 2, 1));
        final IntCollector<ConcurrentIntDoubleMap> collector =
                PrimitiveCollectors.toIntDoubleMap(ENHANCED_VALUE_DOUBLE);
        CollectorChecks.assertDuplicateKeyReported(() -> twice.collect(collector), "Duplicate key 1");
    }

    @Test
    void toIntDoubleMapOfAnEnhancedStreamRefusesAnElementThatOccursTwiceParallel() {
        final EnhancedIntStream twice = EnhancedIntStream.of(IntStream.range(0, SIZE).map(ELEMENT_MOD_5000).parallel());
        final IntCollector<ConcurrentIntDoubleMap> collector =
                PrimitiveCollectors.toIntDoubleMap(ENHANCED_VALUE_DOUBLE);
        CollectorChecks.assertDuplicateKeyReported(() -> twice.collect(collector), "Duplicate key ");
    }

    @Test
    void toIntDoubleMapNamesANullArgument() {
        assertEquals("key", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntDoubleMap(NULL_KEY, VALUE_DOUBLE)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntDoubleMap(KEY, NULL_VALUE_DOUBLE)).getMessage());
        assertEquals("key", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntDoubleMap(NULL_KEY, VALUE_DOUBLE, MERGE_DOUBLE)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntDoubleMap(KEY, NULL_VALUE_DOUBLE, MERGE_DOUBLE)).getMessage());
        assertEquals("merge", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntDoubleMap(KEY, VALUE_DOUBLE, NULL_MERGE_DOUBLE)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntDoubleMap(NULL_ENHANCED_VALUE_DOUBLE)).getMessage());
    }

    @Test
    void toIntDoubleMapIsConcurrentUnorderedAndIdentityFinish() {
        final Collector<Integer, ?, ConcurrentIntDoubleMap> plain =
                PrimitiveCollectors.toIntDoubleMap(KEY, VALUE_DOUBLE);
        final Collector<Integer, ?, ConcurrentIntDoubleMap> merging =
                PrimitiveCollectors.toIntDoubleMap(KEY, VALUE_DOUBLE, MERGE_DOUBLE);
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(plain);
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(merging);
    }

    @Test
    void theCombinerOfToIntDoubleMapRefusesAKeyBothContainersHold() {
        final List<Integer> first = List.of(1, 2);
        final List<Integer> second = List.of(2, 3);
        final Collector<Integer, ?, ConcurrentIntDoubleMap> collector =
                PrimitiveCollectors.toIntDoubleMap(KEY, VALUE_DOUBLE);
        CollectorChecks.assertDuplicateKeyReported(
                () -> CollectorChecks.combineDirectly(collector, first, second), "Duplicate key 2");
    }

    @Test
    void theCombinerOfToIntDoubleMapWithMergeMergesAKeyBothContainersHold() {
        final List<Integer> first = List.of(1, 2);
        final List<Integer> second = List.of(2, 3);
        final Collector<Integer, ?, ConcurrentIntDoubleMap> collector =
                PrimitiveCollectors.toIntDoubleMap(KEY, VALUE_DOUBLE, MERGE_DOUBLE);
        final Map<Integer, Double> expected = Stream.concat(first.stream(), second.stream()).collect(
                Collectors.toMap(Integer::intValue, VALUE_DOUBLE::applyAsDouble, Double::sum));
        assertEquals(expected, boxedIntDouble(CollectorChecks.combineDirectly(collector, first, second)));
    }

    @Test
    void theCombinerOfToIntDoubleMapOfAnEnhancedStreamRefusesAKeyBothContainersHold() {
        final IntCollector<ConcurrentIntDoubleMap> collector =
                PrimitiveCollectors.toIntDoubleMap(ENHANCED_VALUE_DOUBLE);
        CollectorChecks.assertDuplicateKeyReported(() -> CollectorChecks.combineDirectly(
                collector, new int[] {1, 2}, new int[] {2, 3}), "Duplicate key 2");
    }

    private static Map<Integer, String> boxedIntObject(ConcurrentIntObjectMap<String> map) {
        final Map<Integer, String> boxed = new HashMap<>();
        map.forEach(boxed::put);
        return boxed;
    }

    @Test
    void toIntObjectMapCollectsWhatToConcurrentMapCollectsSequential() {
        final Map<Integer, String> expected = ELEMENTS.stream().collect(
                Collectors.toConcurrentMap(Integer::intValue, VALUE_OBJECT));
        final Collector<Integer, ?, ConcurrentIntObjectMap<String>> collector =
                PrimitiveCollectors.toIntObjectMap(KEY, VALUE_OBJECT);
        assertEquals(expected, boxedIntObject(ELEMENTS.stream().collect(collector)));
    }

    @Test
    void toIntObjectMapCollectsWhatToConcurrentMapCollectsParallel() {
        final Map<Integer, String> expected = ELEMENTS.stream().collect(
                Collectors.toConcurrentMap(Integer::intValue, VALUE_OBJECT));
        final Collector<Integer, ?, ConcurrentIntObjectMap<String>> collector =
                PrimitiveCollectors.toIntObjectMap(KEY, VALUE_OBJECT);
        assertEquals(expected, boxedIntObject(ELEMENTS.stream().parallel().collect(collector)));
    }

    @Test
    void toIntObjectMapWithMergeCollectsWhatToMapCollectsSequential() {
        final Map<Integer, String> expected = ELEMENTS.stream().collect(
                Collectors.toMap(KEY_MOD_100::applyAsInt, VALUE_OBJECT, CollectorChecks::greater));
        final Collector<Integer, ?, ConcurrentIntObjectMap<String>> collector =
                PrimitiveCollectors.toIntObjectMap(KEY_MOD_100, VALUE_OBJECT, MERGE_OBJECT);
        assertEquals(expected, boxedIntObject(ELEMENTS.stream().collect(collector)));
    }

    @Test
    void toIntObjectMapWithMergeCollectsWhatToMapCollectsParallel() {
        final Map<Integer, String> expected = ELEMENTS.stream().collect(
                Collectors.toMap(KEY_MOD_100::applyAsInt, VALUE_OBJECT, CollectorChecks::greater));
        final Collector<Integer, ?, ConcurrentIntObjectMap<String>> collector =
                PrimitiveCollectors.toIntObjectMap(KEY_MOD_100, VALUE_OBJECT, MERGE_OBJECT);
        assertEquals(expected, boxedIntObject(ELEMENTS.stream().parallel().collect(collector)));
    }

    @Test
    void toIntObjectMapRefusesADuplicateKeyNamingTheKeyAndBothValuesSequential() {
        final List<Integer> clashing = List.of(1, 2, 3, 4);
        final Collector<Integer, ?, ConcurrentIntObjectMap<String>> collector =
                PrimitiveCollectors.toIntObjectMap(KEY_MOD_3, VALUE_OBJECT);
        CollectorChecks.assertDuplicateKeyReported(
                () -> clashing.stream().collect(collector), "Duplicate key 1", "v1", "v4");
    }

    @Test
    void toIntObjectMapRefusesADuplicateKeyParallel() {
        final Collector<Integer, ?, ConcurrentIntObjectMap<String>> collector =
                PrimitiveCollectors.toIntObjectMap(KEY_MOD_5000, VALUE_OBJECT);
        CollectorChecks.assertDuplicateKeyReported(
                () -> ELEMENTS.stream().parallel().collect(collector), "Duplicate key ");
    }

    @Test
    void toIntObjectMapOfAnEnhancedStreamCollectsWhatToMapCollectsSequential() {
        final Map<Integer, String> expected = IntStream.range(0, SIZE).boxed().collect(
                Collectors.toMap(Function.identity(), ENHANCED_VALUE_OBJECT::apply));
        final IntCollector<ConcurrentIntObjectMap<String>> collector =
                PrimitiveCollectors.toIntObjectMap(ENHANCED_VALUE_OBJECT);
        assertEquals(expected, boxedIntObject(EnhancedIntStream.of(IntStream.range(0, SIZE)).collect(collector)));
    }

    @Test
    void toIntObjectMapOfAnEnhancedStreamCollectsWhatToMapCollectsParallel() {
        final Map<Integer, String> expected = IntStream.range(0, SIZE).boxed().collect(
                Collectors.toMap(Function.identity(), ENHANCED_VALUE_OBJECT::apply));
        final IntCollector<ConcurrentIntObjectMap<String>> collector =
                PrimitiveCollectors.toIntObjectMap(ENHANCED_VALUE_OBJECT);
        assertEquals(expected,
                boxedIntObject(EnhancedIntStream.of(IntStream.range(0, SIZE)).parallel().collect(collector)));
    }

    @Test
    void toIntObjectMapOfAnEnhancedStreamRefusesAnElementThatOccursTwiceSequential() {
        final EnhancedIntStream twice = EnhancedIntStream.of(IntStream.of(1, 2, 1));
        final IntCollector<ConcurrentIntObjectMap<String>> collector =
                PrimitiveCollectors.toIntObjectMap(ENHANCED_VALUE_OBJECT);
        CollectorChecks.assertDuplicateKeyReported(() -> twice.collect(collector), "Duplicate key 1");
    }

    @Test
    void toIntObjectMapOfAnEnhancedStreamRefusesAnElementThatOccursTwiceParallel() {
        final EnhancedIntStream twice = EnhancedIntStream.of(IntStream.range(0, SIZE).map(ELEMENT_MOD_5000).parallel());
        final IntCollector<ConcurrentIntObjectMap<String>> collector =
                PrimitiveCollectors.toIntObjectMap(ENHANCED_VALUE_OBJECT);
        CollectorChecks.assertDuplicateKeyReported(() -> twice.collect(collector), "Duplicate key ");
    }

    @Test
    void toIntObjectMapNamesANullArgument() {
        assertEquals("key", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntObjectMap(NULL_KEY, VALUE_OBJECT)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntObjectMap(KEY, NULL_VALUE_OBJECT)).getMessage());
        assertEquals("key", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntObjectMap(NULL_KEY, VALUE_OBJECT, MERGE_OBJECT)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntObjectMap(KEY, NULL_VALUE_OBJECT, MERGE_OBJECT)).getMessage());
        assertEquals("merge", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntObjectMap(KEY, VALUE_OBJECT, NULL_MERGE_OBJECT)).getMessage());
        assertEquals("value", assertThrows(NullPointerException.class,
                () -> PrimitiveCollectors.toIntObjectMap(NULL_ENHANCED_VALUE_OBJECT)).getMessage());
    }

    @Test
    void toIntObjectMapIsConcurrentUnorderedAndIdentityFinish() {
        final Collector<Integer, ?, ConcurrentIntObjectMap<String>> plain =
                PrimitiveCollectors.toIntObjectMap(KEY, VALUE_OBJECT);
        final Collector<Integer, ?, ConcurrentIntObjectMap<String>> merging =
                PrimitiveCollectors.toIntObjectMap(KEY, VALUE_OBJECT, MERGE_OBJECT);
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(plain);
        CollectorChecks.assertConcurrentUnorderedIdentityFinish(merging);
    }

    @Test
    void theCombinerOfToIntObjectMapRefusesAKeyBothContainersHold() {
        final List<Integer> first = List.of(1, 2);
        final List<Integer> second = List.of(2, 3);
        final Collector<Integer, ?, ConcurrentIntObjectMap<String>> collector =
                PrimitiveCollectors.toIntObjectMap(KEY, VALUE_OBJECT);
        CollectorChecks.assertDuplicateKeyReported(
                () -> CollectorChecks.combineDirectly(collector, first, second), "Duplicate key 2");
    }

    @Test
    void theCombinerOfToIntObjectMapWithMergeMergesAKeyBothContainersHold() {
        final List<Integer> first = List.of(1, 2);
        final List<Integer> second = List.of(2, 3);
        final Collector<Integer, ?, ConcurrentIntObjectMap<String>> collector =
                PrimitiveCollectors.toIntObjectMap(KEY, VALUE_OBJECT, MERGE_OBJECT);
        final Map<Integer, String> expected = Stream.concat(first.stream(), second.stream()).collect(
                Collectors.toMap(Integer::intValue, VALUE_OBJECT, CollectorChecks::greater));
        assertEquals(expected, boxedIntObject(CollectorChecks.combineDirectly(collector, first, second)));
    }

    @Test
    void theCombinerOfToIntObjectMapOfAnEnhancedStreamRefusesAKeyBothContainersHold() {
        final IntCollector<ConcurrentIntObjectMap<String>> collector =
                PrimitiveCollectors.toIntObjectMap(ENHANCED_VALUE_OBJECT);
        CollectorChecks.assertDuplicateKeyReported(() -> CollectorChecks.combineDirectly(
                collector, new int[] {1, 2}, new int[] {2, 3}), "Duplicate key 2");
    }

    @Test
    void toIntObjectMapRefusesANullValueOfTheValueFunction() {
        final Collector<Integer, ?, ConcurrentIntObjectMap<String>> collector =
                PrimitiveCollectors.toIntObjectMap(KEY, element -> null);
        final IntCollector<ConcurrentIntObjectMap<String>> enhancedCollector =
                PrimitiveCollectors.toIntObjectMap(element -> null);
        final EnhancedIntStream range = EnhancedIntStream.of(IntStream.range(0, SIZE));
        CollectorChecks.assertNullPointer(() -> ELEMENTS.stream().collect(collector));
        CollectorChecks.assertNullPointer(() -> range.collect(enhancedCollector));
    }
}
