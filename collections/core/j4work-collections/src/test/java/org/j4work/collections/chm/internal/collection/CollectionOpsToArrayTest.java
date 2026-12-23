package org.j4work.collections.chm.internal.collection;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Both array copies, around the sizes where a chunked fill changes shape: empty, one, and each side of 1024.
 */
class CollectionOpsToArrayTest {

    private static final String SIZES_NOTE = "sizes";
    private static final String SENTINEL = "sentinel";

    private static List<String> elements(int size) {
        final List<String> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add("e" + i);
        }
        return list;
    }

    private static String[] expected(int size) {
        return elements(size).toArray(new String[0]);
    }

    // ---- Object[] overload ----

    @ParameterizedTest(name = SIZES_NOTE + " {0}")
    @ValueSource(ints = {0, 1, 1023, 1024, 1025, 2048, 5000})
    void objectsExactCount(int size) {
        assertArrayEquals(expected(size), CollectionOps.toArray(elements(size), size));
    }

    @ParameterizedTest(name = SIZES_NOTE + " {0}")
    @ValueSource(ints = {0, 1, 1023, 1024, 1025, 2048, 5000})
    void objectsCountTooSmallHalf(int size) {
        assertArrayEquals(expected(size), CollectionOps.toArray(elements(size), size / 2));
    }

    @ParameterizedTest(name = SIZES_NOTE + " {0}")
    @ValueSource(ints = {0, 1, 1023, 1024, 1025, 2048, 5000})
    void objectsCountZero(int size) {
        assertArrayEquals(expected(size), CollectionOps.toArray(elements(size), 0));
    }

    @ParameterizedTest(name = SIZES_NOTE + " {0}")
    @ValueSource(ints = {0, 1, 1023, 1024, 1025, 2048, 5000})
    void objectsCountTooLargeIsCopiedDown(int size) {
        final Object[] result = CollectionOps.toArray(elements(size), size * 2L);
        assertEquals(size, result.length);
        assertArrayEquals(expected(size), result);
    }

    @ParameterizedTest(name = SIZES_NOTE + " {0}")
    @ValueSource(ints = {0, 1, 1023, 1024, 1025, 2048, 5000})
    void objectsExactCountHasExactLength(int size) {
        assertEquals(size, CollectionOps.toArray(elements(size), size).length);
    }

    // ---- typed overload ----

    @ParameterizedTest(name = SIZES_NOTE + " {0}")
    @ValueSource(ints = {0, 1, 1023, 1024, 1025, 2048, 5000})
    void typedExactCountWithExactArrayReturnsTheSameArray(int size) {
        final String[] given = new String[size];
        final String[] result = CollectionOps.toArray(elements(size), size, given);
        assertSame(given, result);
        assertArrayEquals(expected(size), result);
    }

    @ParameterizedTest(name = SIZES_NOTE + " {0}")
    @ValueSource(ints = {0, 1, 1023, 1024, 1025, 2048, 5000})
    void typedCountTooSmallHalf(int size) {
        final String[] result = CollectionOps.toArray(elements(size), size / 2, new String[0]);
        assertEquals(String[].class, result.getClass());
        assertArrayEquals(expected(size), result);
    }

    @ParameterizedTest(name = SIZES_NOTE + " {0}")
    @ValueSource(ints = {0, 1, 1023, 1024, 1025, 2048, 5000})
    void typedCountZeroWithEmptyArray(int size) {
        assertArrayEquals(expected(size), CollectionOps.toArray(elements(size), 0, new String[0]));
    }

    @ParameterizedTest(name = SIZES_NOTE + " {0}")
    @ValueSource(ints = {0, 1, 1023, 1024, 1025, 2048, 5000})
    void typedCountTooLargeIsCopiedDown(int size) {
        final String[] result = CollectionOps.toArray(elements(size), size * 2L, new String[0]);
        assertEquals(size, result.length);
        assertArrayEquals(expected(size), result);
    }

    @ParameterizedTest(name = SIZES_NOTE + " {0}")
    @ValueSource(ints = {0, 1, 1023, 1024, 1025, 2048, 5000})
    void typedLongerArrayIsFilledNullTerminatedAndTheRestUntouched(int size) {
        final String[] given = new String[size + 3];
        Arrays.fill(given, SENTINEL);
        final String[] result = CollectionOps.toArray(elements(size), size, given);
        assertSame(given, result);
        assertArrayEquals(expected(size), Arrays.copyOf(result, size));
        assertNull(result[size]);
        assertEquals(SENTINEL, result[size + 1]);
        assertEquals(SENTINEL, result[size + 2]);
    }

    @ParameterizedTest(name = SIZES_NOTE + " {0}")
    @ValueSource(ints = {0, 1, 1023, 1024, 1025, 2048, 5000})
    void typedLongerArrayWithATooSmallCountStillFillsTheCallersArrayWhenItFits(int size) {
        final String[] given = new String[size + 3];
        Arrays.fill(given, SENTINEL);
        final String[] result = CollectionOps.toArray(elements(size), size / 2, given);
        assertSame(given, result);
        assertArrayEquals(expected(size), Arrays.copyOf(result, size));
        assertNull(result[size]);
        assertEquals(SENTINEL, result[size + 2]);
    }

    @ParameterizedTest(name = SIZES_NOTE + " {0}")
    @ValueSource(ints = {0, 1, 1023, 1024, 1025, 2048, 5000})
    void typedTooShortArrayGivesANewArrayOfTheSameComponentType(int size) {
        if (size == 0) {
            return; // an array cannot be too short for nothing
        }
        final String[] given = new String[size - 1];
        final String[] result = CollectionOps.toArray(elements(size), size, given);
        assertEquals(String[].class, result.getClass());
        assertEquals(size, result.length);
        assertArrayEquals(expected(size), result);
    }

    @ParameterizedTest(name = SIZES_NOTE + " {0}")
    @ValueSource(ints = {1, 2, 1023, 1024, 1025, 2048, 5000})
    void typedArrayAsLongAsTheCountButFewerThanTheElementsIsWrittenAndAGrownCopyIsReturned(int size) {
        final int count = size - 1;
        final String[] given = new String[count];
        final String[] result = CollectionOps.toArray(elements(size), count, given);
        assertNotSame(given, result);
        assertEquals(String[].class, result.getClass());
        assertArrayEquals(expected(size), result);
        assertArrayEquals(Arrays.copyOf(expected(size), count), given);
    }

    @ParameterizedTest(name = SIZES_NOTE + " {0}")
    @ValueSource(ints = {0, 1, 1023, 1024, 1025, 2048, 5000})
    void typedCountTooLargeWithLongerArrayIsFilledAndTerminated(int size) {
        final String[] given = new String[size * 2 + 1];
        Arrays.fill(given, SENTINEL);
        final String[] result = CollectionOps.toArray(elements(size), size * 2L, given);
        assertSame(given, result);
        assertNull(result[size]);
        if (size > 0) {
            assertEquals(SENTINEL, result[size + 1]);
        }
    }

    @ParameterizedTest(name = SIZES_NOTE + " {0}")
    @ValueSource(ints = {3, 5000})
    void typedWithTheWrongComponentTypeThrowsArrayStoreException(int size) {
        final List<String> source = elements(size);
        assertThrows(ArrayStoreException.class, () -> CollectionOps.toArray(source, size, new Integer[size]));
        assertThrows(ArrayStoreException.class, () -> CollectionOps.toArray(source, size, new Integer[0]));
    }
}
