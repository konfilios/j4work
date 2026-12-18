package org.j4work.collections.chm.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.j4work.function.IntObjectToObjectFunction;
import org.j4work.function.LongObjectToObjectFunction;
import org.junit.jupiter.api.Test;

/**
 * {@code replaceAll} and {@code compute} of the object-valued primitive maps take a function over a supertype of the
 * value type, as the JDK's maps do: a map of {@code Integer} values accepts a function typed on {@code Number}. Before
 * the change the calls below did not compile. For {@code compute} the function receives null for an absent key.
 */
class ObjectValueFunctionWildcardTest {

    private static final int FIRST = 10;
    private static final int SECOND = 20;
    private static final int ABSENT_KEY = 7;

    @Test
    void anIntKeyedMapAcceptsAReplaceAllFunctionOverASupertypeOfItsValues() {
        final IntObjectConcurrentHashMap<Integer> map = new IntObjectConcurrentHashMap<>();
        map.put(FIRST, FIRST);
        map.put(SECOND, SECOND);
        final IntObjectToObjectFunction<Number, Integer> doubled = (key, number) -> number.intValue() * 2;
        map.replaceAll(doubled);
        assertEquals(FIRST * 2, map.get(FIRST));
        assertEquals(SECOND * 2, map.get(SECOND));
    }

    @Test
    void aLongKeyedMapAcceptsAReplaceAllFunctionOverASupertypeOfItsValues() {
        final LongObjectConcurrentHashMap<Integer> map = new LongObjectConcurrentHashMap<>();
        map.put(FIRST, FIRST);
        map.put(SECOND, SECOND);
        final LongObjectToObjectFunction<Number, Integer> doubled = (key, number) -> number.intValue() * 2;
        map.replaceAll(doubled);
        assertEquals(FIRST * 2, map.get(FIRST));
        assertEquals(SECOND * 2, map.get(SECOND));
    }

    @Test
    void anIntKeyedMapAcceptsAComputeFunctionOverASupertypeOfItsValues() {
        final IntObjectConcurrentHashMap<Integer> map = new IntObjectConcurrentHashMap<>();
        final IntObjectToObjectFunction<Number, Integer> increment =
                (key, number) -> number == null ? 1 : number.intValue() + 1;
        assertEquals(1, map.compute(ABSENT_KEY, increment), "the function received null for the absent key");
        assertEquals(2, map.compute(ABSENT_KEY, increment), "the function received the present value");
        assertEquals(2, map.get(ABSENT_KEY));
        final IntObjectToObjectFunction<Number, Integer> remove = (key, number) -> null;
        assertNull(map.compute(ABSENT_KEY, remove));
        assertNull(map.get(ABSENT_KEY));
    }

    @Test
    void aLongKeyedMapAcceptsAComputeFunctionOverASupertypeOfItsValues() {
        final LongObjectConcurrentHashMap<Integer> map = new LongObjectConcurrentHashMap<>();
        final LongObjectToObjectFunction<Number, Integer> increment =
                (key, number) -> number == null ? 1 : number.intValue() + 1;
        assertEquals(1, map.compute(ABSENT_KEY, increment), "the function received null for the absent key");
        assertEquals(2, map.compute(ABSENT_KEY, increment), "the function received the present value");
        assertEquals(2, map.get(ABSENT_KEY));
        final LongObjectToObjectFunction<Number, Integer> remove = (key, number) -> null;
        assertNull(map.compute(ABSENT_KEY, remove));
        assertNull(map.get(ABSENT_KEY));
    }
}
