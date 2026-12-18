package org.j4work.function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * Compile-time check of every signature: one lambda is assigned to each of the 30 interfaces, so a mistake in a
 * method name, a parameter type or the return type of any of them fails the compilation of this class. The lambdas are
 * then called, so that they are not dead code.
 */
class LambdaAssignmentTest {

    @Test
    void everyInterfaceTakesALambdaOfItsShape() {
        final IntObjectConsumer<String> intObjectConsumer = (key, value) -> assertEquals(key + "", value);
        final IntIntConsumer intIntConsumer = (key, value) -> assertEquals(1, key - value + 1);
        final IntLongConsumer intLongConsumer = (key, value) -> assertEquals(1L, key - value + 1L);
        final IntDoubleConsumer intDoubleConsumer = (key, value) -> assertEquals(1.0, key - value + 1.0);
        final LongObjectConsumer<String> longObjectConsumer = (key, value) -> assertEquals(key + "", value);
        final LongIntConsumer longIntConsumer = (key, value) -> assertEquals(1L, key - value + 1L);
        final LongLongConsumer longLongConsumer = (key, value) -> assertEquals(1L, key - value + 1L);
        final LongDoubleConsumer longDoubleConsumer = (key, value) -> assertEquals(1.0, key - value + 1.0);
        intObjectConsumer.accept(0, "0");
        intIntConsumer.accept(0, 0);
        intLongConsumer.accept(0, 0L);
        intDoubleConsumer.accept(0, 0.0);
        longObjectConsumer.accept(0L, "0");
        longIntConsumer.accept(0L, 0);
        longLongConsumer.accept(0L, 0L);
        longDoubleConsumer.accept(0L, 0.0);
    }

    @Test
    void everyPredicateTakesALambdaOfItsShape() {
        final IntObjectPredicate<String> intObject = (key, value) -> value.length() == key;
        final IntIntPredicate intInt = (key, value) -> key == value;
        final IntLongPredicate intLong = (key, value) -> key == value;
        final IntDoublePredicate intDouble = (key, value) -> key == value;
        final LongObjectPredicate<String> longObject = (key, value) -> value.length() == key;
        final LongIntPredicate longInt = (key, value) -> key == value;
        final LongLongPredicate longLong = (key, value) -> key == value;
        final LongDoublePredicate longDouble = (key, value) -> key == value;
        assertTrue(intObject.test(1, "a"));
        assertTrue(intInt.test(1, 1));
        assertTrue(intLong.test(1, 1L));
        assertTrue(intDouble.test(1, 1.0));
        assertFalse(longObject.test(2L, "a"));
        assertFalse(longInt.test(2L, 1));
        assertFalse(longLong.test(2L, 1L));
        assertFalse(longDouble.test(2L, 1.0));
    }

    @Test
    void everyFunctionTakesALambdaOfItsShape() {
        final IntObjectToObjectFunction<String, Integer> intObject =
            (key, value) -> key + value.length();
        final IntIntToIntFunction intInt = (key, value) -> key + value;
        final IntLongToLongFunction intLong = (key, value) -> key + value;
        final IntDoubleToDoubleFunction intDouble = (key, value) -> key + value;
        final LongObjectToObjectFunction<String, Long> longObject =
            (key, value) -> key + value.length();
        final LongIntToIntFunction longInt = (key, value) -> (int) key + value;
        final LongLongToLongFunction longLong = (key, value) -> key + value;
        final LongDoubleToDoubleFunction longDouble = (key, value) -> key + value;
        final IntObjectToObjectFunction<@Nullable String, @Nullable Integer> nullableIntObject =
                (key, value) -> value == null ? null : key + value.length();
        final LongObjectToObjectFunction<@Nullable String, @Nullable Long> nullableLongObject =
                (key, value) -> value == null ? null : key + value.length();
        assertEquals(2, nullableIntObject.apply(1, "a"));
        assertNull(nullableIntObject.apply(1, null));
        assertEquals(2L, nullableLongObject.apply(1L, "a"));
        assertNull(nullableLongObject.apply(1L, null));
        assertEquals(2, intObject.apply(1, "a"));
        assertEquals(3, intInt.applyAsInt(1, 2));
        assertEquals(3L, intLong.applyAsLong(1, 2L));
        assertEquals(3.0, intDouble.applyAsDouble(1, 2.0));
        assertEquals(2L, longObject.apply(1L, "a"));
        assertEquals(3, longInt.applyAsInt(1L, 2));
        assertEquals(3L, longLong.applyAsLong(1L, 2L));
        assertEquals(3.0, longDouble.applyAsDouble(1L, 2.0));
    }

    @Test
    void everyKeyValueToObjectFunctionTakesALambdaOfItsShape() {
        final IntIntToObjectFunction<String> intInt = (key, value) -> key + ":" + value;
        final IntLongToObjectFunction<String> intLong = (key, value) -> key + ":" + value;
        final IntDoubleToObjectFunction<String> intDouble = (key, value) -> key + ":" + value;
        final LongIntToObjectFunction<String> longInt = (key, value) -> key + ":" + value;
        final LongLongToObjectFunction<String> longLong = (key, value) -> key + ":" + value;
        final LongDoubleToObjectFunction<String> longDouble = (key, value) -> key + ":" + value;
        final IntDoubleToObjectFunction<@Nullable String> nullable = (key, value) -> value < 0 ? null : "kept";
        assertEquals("1:2", intInt.apply(1, 2));
        assertEquals("1:2", intLong.apply(1, 2L));
        assertEquals("1:2.0", intDouble.apply(1, 2.0));
        assertEquals("1:2", longInt.apply(1L, 2));
        assertEquals("1:2", longLong.apply(1L, 2L));
        assertEquals("1:2.0", longDouble.apply(1L, 2.0));
        assertNull(nullable.apply(1, -1.0));
        assertEquals("kept", nullable.apply(1, 1.0));
    }
}
