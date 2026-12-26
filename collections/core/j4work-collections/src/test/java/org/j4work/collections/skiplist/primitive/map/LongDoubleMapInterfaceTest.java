// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.j4work.function.LongDoubleToObjectFunction;
import org.j4work.collections.primitive.map.LongDoubleMap;
import org.j4work.collections.primitive.map.ConcurrentLongDoubleMap;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.j4work.collections.primitive.stream.EnhancedDoubleStream;
import org.junit.jupiter.api.Test;

/**
 * The contract of {@code LongDoubleMap} and {@code ConcurrentLongDoubleMap} that the class
 * {@code LongDoubleConcurrentSkipListMap} keeps, tried against a second implementation of the interface that shares no
 * code with it: {@code equals} and {@code hashCode} hold between two implementations in both directions and never
 * between a map and an object of another kind, {@code putAll} and the copy constructor take any implementation, and
 * the class can be used through the concurrent interface alone.
 */
class LongDoubleMapInterfaceTest {

    private static final int[] NO_KEYS = {};
    private static final int[] PRESENT = {1, 2, 3};
    private static final int[] UNCHANGED = {1, 2};
    private static final int MANY = 1_000;
    private static final int[] STREAM_SIZES = {0, 1, 5, MANY};
    private static final long[] NULL_KEYS = null;
    private static final LongDoubleToObjectFunction<String> NULL_MAPPER = null;

    private static final double[] NULL_VALUES = null;
    private static final Map<Long, Double> NULL_SOURCE = null;

    private static double[] valuesWithVariants(int[] keys, int... variants) {
        final double[] values = new double[keys.length];
        for (int index = 0; index < keys.length; index++) {
            values[index] = value(keys[index], variants[index]);
        }
        return values;
    }

    private static Map<Long, Double> sourceOf(int... keys) {
        final Map<Long, Double> source = new LinkedHashMap<>();
        for (final int key : keys) {
            source.put(Long.valueOf(key), value(key, 0));
        }
        return source;
    }

    private static Map<Long, Double> sourceWithNullKey() {
        final Map<Long, Double> source = sourceOf(1);
        source.put(null, value(2, 0));
        return source;
    }

    private static Map<Long, Double> sourceWithNullValue() {
        final Map<Long, Double> source = sourceOf(1);
        source.put(Long.valueOf(7), null);
        return source;
    }

    private static LongDoubleConcurrentSkipListMap fromArrays(long[] keys, double[] values) {
        return new LongDoubleConcurrentSkipListMap(keys, values);
    }

    private static LongDoubleConcurrentSkipListMap fromMap(Map<Long, Double> source) {
        return new LongDoubleConcurrentSkipListMap(source);
    }

    private static double[] valuesOf(LongDoubleMap map) {
        return map.valuesToArray();
    }

    private static List<LongDoubleMap> implementations() {
        final List<LongDoubleMap> maps = new ArrayList<>();
        maps.add(new LongDoubleConcurrentSkipListMap());
        maps.add(new BoxedLongDoubleMap());
        return maps;
    }

    private static double value(int key, int variant) {
        return (double) (key * 10 + variant);
    }

    private static ConcurrentLongDoubleMap ours(int... keys) {
        final LongDoubleConcurrentSkipListMap map = new LongDoubleConcurrentSkipListMap();
        for (final int key : keys) {
            map.put(key, value(key, 0));
        }
        return map;
    }

    private static ConcurrentLongDoubleMap copyOfBoxed(int... keys) {
        return new LongDoubleConcurrentSkipListMap(boxed(keys));
    }

    private static ConcurrentLongDoubleMap oursAfterPutAllOfOtherValues(int[] present, int... added) {
        final ConcurrentLongDoubleMap map = ours(present);
        map.putAll(boxedWithValues(1, added));
        return map;
    }

    private static BoxedLongDoubleMap boxedWithValues(int variant, int... keys) {
        final BoxedLongDoubleMap map = new BoxedLongDoubleMap();
        for (final int key : keys) {
            map.put(key, value(key, variant));
        }
        return map;
    }

    private static Object boxedOfTheOtherKeyType(int... keys) {
        final BoxedIntDoubleMap map = new BoxedIntDoubleMap();
        for (final int key : keys) {
            map.put(key, value(key, 0));
        }
        return map;
    }
    private static BoxedLongDoubleMap boxed(int... keys) {
        return boxedWithValues(0, keys);
    }

    private static BoxedLongDoubleMap boxedMixed(int[] normalKeys, int... otherKeys) {
        final BoxedLongDoubleMap map = boxed(normalKeys);
        for (final int key : otherKeys) {
            map.put(key, value(key, 1));
        }
        return map;
    }


    private static long[] keyArray(int... keys) {
        final long[] result = new long[keys.length];
        for (int index = 0; index < keys.length; index++) {
            result[index] = keys[index];
        }
        return result;
    }

    private static long[] sorted(long[] keys) {
        final long[] copy = keys.clone();
        Arrays.sort(copy);
        return copy;
    }

    private static int[] ints(long[] keys) {
        final int[] result = new int[keys.length];
        for (int index = 0; index < keys.length; index++) {
            result[index] = (int) keys[index];
        }
        return result;
    }

    private static int[] noVariants(int count) {
        return new int[count];
    }

    private static Object javaUtilMapWithTheSameContent(int... keys) {
        final Map<Object, Object> map = new HashMap<>();
        for (final int key : keys) {
            map.put(key, value(key, 0));
        }
        return map;
    }

    private static Object anotherObject() {
        return "not a map";
    }

    @Test
    void equalContentIsEqualInBothDirectionsWithTheSameHashCode() {
        assertTrue(ours(1, 2, 3).equals(boxed(1, 2, 3)));
        assertTrue(boxed(1, 2, 3).equals(ours(1, 2, 3)));
        assertEquals(boxed(1, 2, 3).hashCode(), ours(1, 2, 3).hashCode());
        assertTrue(ours(NO_KEYS).equals(boxed(NO_KEYS)));
        assertTrue(boxed(NO_KEYS).equals(ours(NO_KEYS)));
        assertEquals(boxed(NO_KEYS).hashCode(), ours(NO_KEYS).hashCode());
    }

    @Test
    void sameKeysMappedToOtherValuesAreNotEqualInEitherDirection() {
        assertFalse(ours(1, 2, 3).equals(boxedWithValues(1, 1, 2, 3)));
        assertFalse(boxedWithValues(1, 1, 2, 3).equals(ours(1, 2, 3)));
    }

    @Test
    void otherKeysAreNotEqualInEitherDirection() {
        assertFalse(ours(1, 2, 3).equals(boxed(1, 2, 4)));
        assertFalse(boxed(1, 2, 4).equals(ours(1, 2, 3)));
    }

    @Test
    void aLargerOrSmallerMapIsNotEqualInEitherDirection() {
        assertFalse(ours(1, 2, 3).equals(boxed(1, 2)));
        assertFalse(boxed(1, 2).equals(ours(1, 2, 3)));
        assertFalse(ours(1, 2).equals(boxed(1, 2, 3)));
        assertFalse(boxed(1, 2, 3).equals(ours(1, 2)));
    }

    @Test
    void aMapOfAnotherKindOrAnObjectThatIsNoPrimitiveMapIsNotEqual() {
        assertFalse(ours(1, 2).equals(boxedOfTheOtherKeyType(1, 2)));
        assertFalse(boxedOfTheOtherKeyType(1, 2).equals(ours(1, 2)));
        assertFalse(ours(1, 2).equals(javaUtilMapWithTheSameContent(1, 2)));
        assertFalse(ours(1, 2).equals(anotherObject()));
        assertFalse(boxed(1, 2).equals(anotherObject()));
    }

    @Test
    void putAllFromAnotherImplementationPutsEveryMappingAndLeavesTheOthers() {
        assertEquals(4, oursAfterPutAllOfOtherValues(PRESENT, 3, 4).size());
        assertTrue(oursAfterPutAllOfOtherValues(PRESENT, 3, 4).equals(boxedMixed(UNCHANGED, 3, 4)));
        assertTrue(boxedMixed(UNCHANGED, 3, 4).equals(oursAfterPutAllOfOtherValues(PRESENT, 3, 4)));
    }

    @Test
    void putAllOfAnEmptyMapChangesNothing() {
        assertTrue(oursAfterPutAllOfOtherValues(UNCHANGED).equals(boxed(1, 2)));
    }

    @Test
    void theCopyConstructorTakesAnotherImplementationAndCopiesItsContent() {
        assertTrue(copyOfBoxed(1, 2, 3).equals(boxed(1, 2, 3)));
        assertTrue(boxed(1, 2, 3).equals(copyOfBoxed(1, 2, 3)));
        assertEquals(3, copyOfBoxed(1, 2, 3).size());
        assertEquals(boxed(1, 2, 3).hashCode(), copyOfBoxed(1, 2, 3).hashCode());
        assertEquals(0, copyOfBoxed(NO_KEYS).size());
    }

    @Test
    void theCopyConstructorCopiesAMapMuchLargerThanTheDefaultTable() {
        final int[] keys = new int[MANY];
        for (int index = 0; index < MANY; index++) {
            keys[index] = index * 3;
        }
        assertEquals(MANY, copyOfBoxed(keys).size());
        assertTrue(copyOfBoxed(keys).equals(boxed(keys)));
    }

    @Test
    void theClassCanBeUsedThroughTheConcurrentInterfaceAlone() {
        assertTrue(ours(7).containsKey(7));
        assertFalse(ours(7).containsKey(8));
        assertEquals(2, ours(7, 8).size());
        assertFalse(ours(7).isEmpty());
        assertTrue(ours(NO_KEYS).isEmpty());
    }

    @Test
    void putAllOfArraysPutsEveryMappingAndLeavesTheOthers() {
        implementations().forEach(map -> {
            map.put(1, value(1, 1));
            map.putAll(keyArray(2, 3), valuesWithVariants(new int[] {2, 3}, 0, 0));
            assertTrue(map.equals(boxedMixed(new int[] {2, 3}, 1)));
        });
    }

    @Test
    void putAllOfArraysWithADuplicateKeyEndsWithTheLaterValue() {
        implementations().forEach(map -> {
            map.putAll(keyArray(1, 2, 1), valuesWithVariants(new int[] {1, 2, 1}, 0, 0, 1));
            assertEquals(2, map.size());
            assertTrue(map.equals(boxedMixed(new int[] {2}, 1)));
        });
    }

    @Test
    void putAllOfEmptyArraysChangesNothing() {
        implementations().forEach(map -> {
            map.put(1, value(1, 0));
            map.putAll(keyArray(NO_KEYS), valuesWithVariants(NO_KEYS));
            assertTrue(map.equals(boxed(1)));
        });
    }

    @Test
    void putAllOfArraysRefusesWhatItCannotUseAndNamesIt() {
        implementations().forEach(map -> {
            assertEquals("keys", assertThrows(NullPointerException.class,
                    () -> map.putAll(NULL_KEYS, valuesWithVariants(PRESENT, 0, 0, 0))).getMessage());
            assertEquals("values", assertThrows(NullPointerException.class,
                    () -> map.putAll(keyArray(PRESENT), NULL_VALUES)).getMessage());
            assertEquals("keys and values differ in length: keys has 3, values has 2",
                    assertThrows(IllegalArgumentException.class,
                            () -> map.putAll(keyArray(PRESENT), valuesWithVariants(UNCHANGED, 0, 0))).getMessage());
            assertTrue(map.isEmpty());
        });
    }

    @Test
    void putAllOfAMapPutsEveryMappingUnboxedAndLeavesTheOthers() {
        implementations().forEach(map -> {
            map.put(1, value(1, 1));
            map.putAll(sourceOf(2, 3));
            assertTrue(map.equals(boxedMixed(new int[] {2, 3}, 1)));
        });
    }

    @Test
    void putAllOfAnEmptyMapSourceChangesNothing() {
        implementations().forEach(map -> {
            map.put(1, value(1, 0));
            map.putAll(sourceOf(NO_KEYS));
            assertTrue(map.equals(boxed(1)));
        });
    }

    @Test
    void putAllOfAMapRefusesWhatItCannotUseNamesItAndKeepsTheEarlierEntries() {
        implementations().forEach(map -> {
            assertEquals("source", assertThrows(NullPointerException.class, () -> map.putAll(NULL_SOURCE))
                    .getMessage());
            assertEquals("source holds a null key",
                    assertThrows(NullPointerException.class, () -> map.putAll(sourceWithNullKey())).getMessage());
            assertTrue(map.equals(boxed(1)));
            assertEquals("source maps key 7 to null",
                    assertThrows(NullPointerException.class, () -> map.putAll(sourceWithNullValue())).getMessage());
            assertTrue(map.equals(boxed(1)));
        });
    }

    @Test
    void theConstructorOfArraysEqualsAMapFilledByPut() {
        assertTrue(fromArrays(keyArray(PRESENT), valuesWithVariants(PRESENT, 0, 0, 0))
                .equals(ours(PRESENT)));
        assertTrue(fromArrays(keyArray(PRESENT), valuesWithVariants(PRESENT, 0, 0, 0))
                .equals(boxed(PRESENT)));
        assertTrue(fromArrays(keyArray(1, 2, 1), valuesWithVariants(new int[] {1, 2, 1}, 0, 0, 1))
                .equals(boxedMixed(new int[] {2}, 1)));
        assertTrue(fromArrays(keyArray(NO_KEYS), valuesWithVariants(NO_KEYS)).isEmpty());
    }

    @Test
    void theConstructorOfAMapEqualsAMapFilledByPut() {
        assertTrue(fromMap(sourceOf(PRESENT)).equals(ours(PRESENT)));
        assertTrue(fromMap(sourceOf(PRESENT)).equals(boxed(PRESENT)));
        assertTrue(fromMap(sourceOf(NO_KEYS)).isEmpty());
    }

    @Test
    void theConstructorsRefuseWhatTheyCannotUseAndNameIt() {
        assertEquals("keys", assertThrows(NullPointerException.class,
                () -> fromArrays(NULL_KEYS, valuesWithVariants(PRESENT, 0, 0, 0))).getMessage());
        assertEquals("values", assertThrows(NullPointerException.class,
                () -> fromArrays(keyArray(PRESENT), NULL_VALUES)).getMessage());
        assertEquals("keys and values differ in length: keys has 3, values has 2",
                assertThrows(IllegalArgumentException.class,
                        () -> fromArrays(keyArray(PRESENT), valuesWithVariants(UNCHANGED, 0, 0)))
                        .getMessage());
        assertEquals("source", assertThrows(NullPointerException.class,
                () -> fromMap(NULL_SOURCE)).getMessage());
        assertEquals("source holds a null key", assertThrows(NullPointerException.class,
                () -> fromMap(sourceWithNullKey())).getMessage());
        assertEquals("source maps key 7 to null", assertThrows(NullPointerException.class,
                () -> fromMap(sourceWithNullValue())).getMessage());
    }

    @Test
    void keysToArrayHoldsExactlyTheKeysAndMatchesForEach() {
        implementations().forEach(map -> {
            assertEquals(0, map.keysToArray().length);
            map.putAll(keyArray(3, 1, 2), valuesWithVariants(new int[] {3, 1, 2}, 0, 0, 0));
            assertArrayEquals(keyArray(1, 2, 3), sorted(map.keysToArray()));
            final List<Long> visited = new ArrayList<>();
            map.forEach((key, value) -> visited.add(key));
            Collections.sort(visited);
            final List<Long> exported = new ArrayList<>();
            for (final long key : map.keysToArray()) {
                exported.add(key);
            }
            Collections.sort(exported);
            assertEquals(visited, exported);
        });
    }

    @Test
    void keysToArrayOfAMapMuchLargerThanItsFirstEstimateIsExact() {
        implementations().forEach(map -> {
            final int[] keys = new int[MANY];
            for (int index = 0; index < MANY; index++) {
                keys[index] = index * 3;
            }
            map.putAll(keyArray(keys), valuesWithVariants(keys, noVariants(MANY)));
            assertEquals(MANY, map.keysToArray().length);
            assertArrayEquals(keyArray(keys), sorted(map.keysToArray()));
        });
    }

    @Test
    void theArraysAreIndexAlignedWhenTheMapIsNotModified() {
        implementations().forEach(map -> {
            map.putAll(keyArray(3, 1, 2), valuesWithVariants(new int[] {3, 1, 2}, 0, 0, 0));
            final int[] keys = ints(map.keysToArray());
            assertArrayEquals(valuesWithVariants(keys, noVariants(keys.length)), valuesOf(map));
        });
    }

    private static List<Object> sortedByText(List<Object> elements) {
        elements.sort(Comparator.comparing(Object::toString));
        return elements;
    }

    private static List<Object> keysOf(EnhancedLongStream stream) {
        return new ArrayList<>(stream.boxed().collect(Collectors.toList()));
    }

    private static List<Object> valuesOf(EnhancedDoubleStream stream) {
        return new ArrayList<>(stream.boxed().collect(Collectors.toList()));
    }

    @Test
    void theKeyStreamAndTheValueStreamHoldWhatForEachGivesSequentialAndParallel() {
        for (final int count : STREAM_SIZES) {
            implementations().forEach(map -> {
                for (int key = 0; key < count; key++) {
                    map.put(key * 3, value(key, 0));
                }
                final List<Object> expectedKeys = new ArrayList<>();
                final List<Object> expectedValues = new ArrayList<>();
                map.forEach((key, value) -> {
                    expectedKeys.add(key);
                    expectedValues.add(value);
                });
                assertEquals(count, expectedKeys.size());
                sortedByText(expectedKeys);
                sortedByText(expectedValues);
                assertEquals(expectedKeys, sortedByText(keysOf(map.keyStream())));
                assertEquals(expectedKeys, sortedByText(keysOf(map.keyStream().parallel())));
                assertEquals(expectedValues, sortedByText(valuesOf(map.valueStream())));
                assertEquals(expectedValues, sortedByText(valuesOf(map.valueStream().parallel())));
            });
        }
    }

    @Test
    void anIntermediateOperationOnTheKeyStreamStillGivesTheEnhancedType() {
        implementations().forEach(map -> {
            map.put(1, value(1, 0));
            final EnhancedLongStream filtered = map.keyStream().filter(key -> true);
            assertInstanceOf(EnhancedLongStream.class, filtered);
            assertEquals(1, filtered.count());
        });
    }

    @Test
    void anIntermediateOperationOnTheValueStreamStillGivesTheEnhancedType() {
        implementations().forEach(map -> {
            map.put(1, value(1, 0));
            final EnhancedDoubleStream filtered = map.valueStream().filter(value -> true);
            assertInstanceOf(EnhancedDoubleStream.class, filtered);
            assertEquals(1, filtered.count());
        });
    }

    @Test
    void theSumOfTheKeyStreamIsTheSumOfTheKeysSequentialAndParallel() {
        implementations().forEach(map -> {
            for (int key = 1; key <= PRESENT.length; key++) {
                map.put(key, value(key, 0));
            }
            assertEquals(6, map.keyStream().sum());
            assertEquals(6, map.keyStream().parallel().sum());
        });
    }

    @Test
    void aStreamObtainedBeforeALaterPutDoesNotThrowAndHoldsTheEntriesPresentThroughout() {
        implementations().forEach(map -> {
            for (final int key : PRESENT) {
                map.put(key, value(key, 0));
            }
            final EnhancedLongStream keys = map.keyStream();
            map.put(100, value(100, 0));
            final long visitedKeys = keys.count();
            assertTrue(visitedKeys >= PRESENT.length && visitedKeys <= PRESENT.length + 1, "visited " + visitedKeys);
        });
    }

    private static List<Object> describedBy(Stream<String> stream) {
        return new ArrayList<>(stream.collect(Collectors.toList()));
    }

    private static void fill(LongDoubleMap map, int count) {
        for (int key = 0; key < count; key++) {
            map.put(key * 3, value(key, 0));
        }
    }

    private static void assertTheMappedStreamHoldsWhatForEachGivesThroughTheSameFunction(boolean parallel) {
        for (final int count : STREAM_SIZES) {
            implementations().forEach(map -> {
                fill(map, count);
                final List<Object> expected = new ArrayList<>();
                map.forEach((key, value) -> expected.add(key + "=" + value));
                assertEquals(count, expected.size());
                final Stream<String> mapped = map.stream((key, value) -> key + "=" + value);
                assertEquals(sortedByText(expected), sortedByText(describedBy(parallel ? mapped.parallel() : mapped)));
            });
        }
    }

    @Test
    void theMappedStreamHoldsWhatForEachGivesThroughTheSameFunctionSequential() {
        assertTheMappedStreamHoldsWhatForEachGivesThroughTheSameFunction(false);
    }

    @Test
    void theMappedStreamHoldsWhatForEachGivesThroughTheSameFunctionParallel() {
        assertTheMappedStreamHoldsWhatForEachGivesThroughTheSameFunction(true);
    }

    @Test
    void aNullResultOfTheMapperIsAnElementOfTheMappedStream() {
        implementations().forEach(map -> {
            fill(map, PRESENT.length);
            final List<Object> elements = describedBy(map.stream((key, value) -> null));
            assertEquals(PRESENT.length, elements.size());
            assertEquals(PRESENT.length, elements.stream().filter(element -> element == null).count());
        });
    }

    @Test
    void aNullMapperIsRefusedByStreamItselfAndNamed() {
        implementations().forEach(map -> {
            final NullPointerException refused = assertThrows(NullPointerException.class,
                    () -> map.stream(NULL_MAPPER));
            assertTrue(String.valueOf(refused.getMessage()).contains("mapper"), "message: " + refused.getMessage());
        });
    }

    @Test
    void theMapperIsNotCalledBeforeTheTerminalOperation() {
        implementations().forEach(map -> {
            fill(map, PRESENT.length);
            final AtomicInteger calls = new AtomicInteger();
            final Stream<String> mapped = map.stream((key, value) -> {
                calls.incrementAndGet();
                return key + "=" + value;
            });
            assertEquals(0, calls.get());
            assertEquals(PRESENT.length, describedBy(mapped).size());
            assertEquals(PRESENT.length, calls.get());
        });
    }

    private static void fillWith(LongDoubleMap map, int... keys) {
        for (final int key : keys) {
            map.put(key, value(key, 0));
        }
    }

    private static void assertSizeAndEmptiness(LongDoubleMap map, int expectedSize) {
        assertEquals(expectedSize, map.size());
        assertEquals(expectedSize == 0, map.isEmpty());
    }

    @Test
    void theSizeFallsByOneForEachPresentKeyRemovedAndStaysForAnAbsentKey() {
        implementations().forEach(map -> {
            fillWith(map, 1, 2, 3, 4);
            assertSizeAndEmptiness(map, 4);
            assertTrue(map.remove(1));
            assertFalse(map.remove(1));
            assertFalse(map.remove(99));
            assertSizeAndEmptiness(map, 3);
            map.remove(2);
            assertSizeAndEmptiness(map, 2);
            map.remove(3);
            map.remove(4);
            assertSizeAndEmptiness(map, 0);
            map.remove(4);
            assertSizeAndEmptiness(map, 0);
        });
    }

    @Test
    void theSizeAfterRemoveOrDefaultFallsOnlyWhenTheKeyWasPresent() {
        implementations().forEach(map -> {
            final double absent = value(99, 9);
            fillWith(map, 1, 2, 3);
            assertEquals(value(1, 0), map.removeOrDefault(1, absent));
            assertSizeAndEmptiness(map, 2);
            assertEquals(absent, map.removeOrDefault(1, absent));
            assertEquals(absent, map.removeOrDefault(98, absent));
            assertSizeAndEmptiness(map, 2);
            assertEquals(value(2, 0), map.removeOrDefault(2, absent));
            assertEquals(value(3, 0), map.removeOrDefault(3, absent));
            assertSizeAndEmptiness(map, 0);
            assertEquals(absent, map.removeOrDefault(3, absent));
            assertSizeAndEmptiness(map, 0);
        });
    }

    @Test
    void theSizeAfterTheConditionalRemoveFallsOnlyWhenTheKeyHeldTheValue() {
        implementations().forEach(map -> {
            fillWith(map, 1, 2, 3);
            assertFalse(map.remove(1, value(1, 1)));
            assertFalse(map.remove(98, value(98, 0)));
            assertSizeAndEmptiness(map, 3);
            assertTrue(map.remove(1, value(1, 0)));
            assertSizeAndEmptiness(map, 2);
            assertFalse(map.remove(1, value(1, 0)));
            assertSizeAndEmptiness(map, 2);
            assertTrue(map.remove(2, value(2, 0)));
            assertTrue(map.remove(3, value(3, 0)));
            assertSizeAndEmptiness(map, 0);
        });
    }

    @Test
    void theSizeAfterRemoveIfIsTheNumberOfMappingsTheFilterRejected() {
        implementations().forEach(map -> {
            fillWith(map, 1, 2, 3, 4, 5);
            assertTrue(map.removeIf((mapKey, current) -> mapKey > 3));
            assertSizeAndEmptiness(map, 3);
            assertFalse(map.removeIf((mapKey, current) -> mapKey > 3));
            assertSizeAndEmptiness(map, 3);
            assertTrue(map.removeIf((mapKey, current) -> true));
            assertSizeAndEmptiness(map, 0);
            assertFalse(map.removeIf((mapKey, current) -> true));
            assertSizeAndEmptiness(map, 0);
        });
    }

    @Test
    void theSizeAfterARemovalThroughTheComputeFamilyFallsByOneAndAbsentKeysStayAbsent() {
        implementations().forEach(map -> {
            fillWith(map, 1, 2, 3, 4);
            final double absent = value(99, 9);
            map.compute(1, absent, (mapKey, current) -> absent);
            assertSizeAndEmptiness(map, 3);
            map.computeIfPresent(2, absent, (mapKey, current) -> absent);
            assertSizeAndEmptiness(map, 2);
            map.computeOptional(3, (mapKey, current) -> OptionalDouble.empty());
            assertSizeAndEmptiness(map, 1);
            map.compute(97, absent, (mapKey, current) -> absent);
            map.computeIfPresent(98, absent, (mapKey, current) -> absent);
            map.computeOptional(96, (mapKey, current) -> OptionalDouble.empty());
            assertSizeAndEmptiness(map, 1);
            map.remove(4);
            assertSizeAndEmptiness(map, 0);
        });
    }

    @Test
    void clearLeavesNoMappingAndTheMapCountsCorrectlyWhenFilledAgain() {
        implementations().forEach(map -> {
            fillWith(map, 1, 2, 3, 4);
            assertSizeAndEmptiness(map, 4);
            map.clear();
            assertSizeAndEmptiness(map, 0);
            assertFalse(map.containsKey(1));
            map.clear();
            assertSizeAndEmptiness(map, 0);
            fillWith(map, 1, 2, 2);
            assertSizeAndEmptiness(map, 2);
            map.remove(1);
            assertSizeAndEmptiness(map, 1);
        });
    }

    @Test
    void theSizeAfterPutAndPutIfAbsentGrowsOnlyForAnAbsentKey() {
        implementations().forEach(map -> {
            map.put(1, value(1, 0));
            assertSizeAndEmptiness(map, 1);
            map.put(1, value(1, 1));
            assertSizeAndEmptiness(map, 1);
            map.putIfAbsent(1, value(1, 2));
            assertSizeAndEmptiness(map, 1);
            map.putIfAbsent(2, value(2, 0));
            assertSizeAndEmptiness(map, 2);
            final double absent = value(99, 9);
            map.putOrDefault(2, value(2, 1), absent);
            assertSizeAndEmptiness(map, 2);
            map.putOrDefault(3, value(3, 0), absent);
            assertSizeAndEmptiness(map, 3);
            map.putIfAbsentOrDefault(3, value(3, 1), absent);
            assertSizeAndEmptiness(map, 3);
            map.putIfAbsentOrDefault(4, value(4, 0), absent);
            assertSizeAndEmptiness(map, 4);
        });
    }

    @Test
    void theSizeAfterEveryPutAllFormGrowsByTheNumberOfAbsentKeysOnly() {
        implementations().forEach(map -> {
            map.putAll(keyArray(1, 2, 3), valuesWithVariants(new int[] {1, 2, 3}, 0, 0, 0));
            assertSizeAndEmptiness(map, 3);
            map.putAll(keyArray(2, 3, 4), valuesWithVariants(new int[] {2, 3, 4}, 1, 1, 1));
            assertSizeAndEmptiness(map, 4);
            map.putAll(sourceOf(4, 5));
            assertSizeAndEmptiness(map, 5);
            map.putAll(sourceOf(NO_KEYS));
            assertSizeAndEmptiness(map, 5);
            map.putAll(boxedWithValues(1, 5, 6, 7));
            assertSizeAndEmptiness(map, 7);
            map.putAll(boxedWithValues(1, 5, 6, 7));
            assertSizeAndEmptiness(map, 7);
        });
    }

    @Test
    void theSizeAfterComputeIfAbsentAndMergeGrowsOnlyForAnAbsentKey() {
        implementations().forEach(map -> {
            fillWith(map, 1, 2);
            map.computeIfAbsent(1, ignored -> value(1, 1));
            assertSizeAndEmptiness(map, 2);
            map.computeIfAbsent(3, ignored -> value(3, 0));
            assertSizeAndEmptiness(map, 3);
            map.merge(1, value(1, 2), (current, added) -> added);
            assertSizeAndEmptiness(map, 3);
            map.merge(4, value(4, 0), (current, added) -> added);
            assertSizeAndEmptiness(map, 4);
        });
    }

    @Test
    void theSizeAfterTheComputeFamilyGrowsOnlyForAnAbsentKeyOfComputeAndComputeOptional() {
        implementations().forEach(map -> {
            final double absent = value(99, 9);
            fillWith(map, 1, 2);
            map.compute(1, absent, (mapKey, current) -> value(1, 1));
            assertSizeAndEmptiness(map, 2);
            map.compute(3, absent, (mapKey, current) -> value(3, 0));
            assertSizeAndEmptiness(map, 3);
            map.computeIfPresent(1, absent, (mapKey, current) -> value(1, 2));
            assertSizeAndEmptiness(map, 3);
            map.computeIfPresent(98, absent, (mapKey, current) -> value(98, 0));
            assertSizeAndEmptiness(map, 3);
            map.computeOptional(1, (mapKey, current) -> OptionalDouble.of(value(1, 3)));
            assertSizeAndEmptiness(map, 3);
            map.computeOptional(4, (mapKey, current) -> OptionalDouble.of(value(4, 0)));
            assertSizeAndEmptiness(map, 4);
        });
    }

    @Test
    void theSizeAfterAddAndGetGetAndAddAndUpdateValueGrowsOnlyForAnAbsentKey() {
        implementations().forEach(map -> {
            fillWith(map, 1);
            map.addAndGet(1, value(1, 1));
            assertSizeAndEmptiness(map, 1);
            map.addAndGet(2, value(2, 1));
            assertSizeAndEmptiness(map, 2);
            map.getAndAdd(2, value(2, 2));
            assertSizeAndEmptiness(map, 2);
            map.getAndAdd(3, value(3, 1));
            assertSizeAndEmptiness(map, 3);
            map.updateValue(3, value(3, 0), (mapKey, current) -> value(3, 2));
            assertSizeAndEmptiness(map, 3);
            map.updateValue(4, value(4, 0), (mapKey, current) -> value(4, 2));
            assertSizeAndEmptiness(map, 4);
        });
    }
}
