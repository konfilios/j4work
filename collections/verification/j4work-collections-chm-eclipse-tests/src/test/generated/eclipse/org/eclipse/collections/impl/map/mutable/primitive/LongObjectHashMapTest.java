/*
 * Copyright (c) 2024 Goldman Sachs.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.impl.map.mutable.primitive;

import java.lang.reflect.Field;

import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.block.function.Function0;
import org.eclipse.collections.api.block.function.Function2;
import org.eclipse.collections.api.block.function.primitive.LongToObjectFunction;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.primitive.MutableLongObjectMap;
import org.eclipse.collections.impl.block.factory.Functions;
import org.eclipse.collections.impl.block.factory.Functions0;
import org.eclipse.collections.impl.block.factory.Functions2;
import org.eclipse.collections.impl.block.function.AddFunction;
import org.eclipse.collections.impl.factory.primitive.LongObjectMaps;
import org.eclipse.collections.impl.list.Interval;
import org.eclipse.collections.impl.test.Verify;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * JUnit test for {@link LongObjectHashMap}.
 * This file was automatically generated from template file primitiveObjectHashMapTest.stg.
 */
public class LongObjectHashMapTest extends AbstractMutableLongObjectMapTestCase
{
    @Override
    protected LongObjectHashMap<String> classUnderTest()
    {
        return LongObjectHashMap.newWithKeysValues(0L, "zero", 31L, "thirtyOne", 32L, "thirtyTwo");
    }

    @Override
    protected <T> LongObjectHashMap<T> newWithKeysValues(long key1, T value1)
    {
        return LongObjectHashMap.newWithKeysValues(key1, value1);
    }

    @Override
    protected <T> LongObjectHashMap<T> newWithKeysValues(long key1, T value1, long key2, T value2)
    {
        return LongObjectHashMap.newWithKeysValues(key1, value1, key2, value2);
    }

    @Override
    protected <T> LongObjectHashMap<T> newWithKeysValues(long key1, T value1, long key2, T value2, long key3, T value3)
    {
        return LongObjectHashMap.newWithKeysValues(key1, value1, key2, value2, key3, value3);
    }

    @Override
    protected <T> LongObjectHashMap<T> getEmptyMap()
    {
        return new LongObjectHashMap<>();
    }

    @Test
    public void defaultInitialCapacity() throws NoSuchFieldException, IllegalAccessException
    {
        Field keys = LongObjectHashMap.class.getDeclaredField("keys");
        keys.setAccessible(true);
        Field values = LongObjectHashMap.class.getDeclaredField("values");
        values.setAccessible(true);

        LongObjectHashMap<Object> hashMap = new LongObjectHashMap<>();
        assertEquals(16L, ((long[]) keys.get(hashMap)).length);
        assertEquals(16L, ((Object[]) values.get(hashMap)).length);
    }

    @Test
    public void newWithInitialCapacity() throws NoSuchFieldException, IllegalAccessException
    {
        Field keys = LongObjectHashMap.class.getDeclaredField("keys");
        keys.setAccessible(true);
        Field values = LongObjectHashMap.class.getDeclaredField("values");
        values.setAccessible(true);

        LongObjectHashMap<Object> hashMap = new LongObjectHashMap<>(3);
        assertEquals(8L, ((long[]) keys.get(hashMap)).length);
        assertEquals(8L, ((Object[]) values.get(hashMap)).length);

        LongObjectHashMap<?> hashMap2 = new LongObjectHashMap<>(15);
        assertEquals(32L, ((long[]) keys.get(hashMap2)).length);
        assertEquals(32L, ((Object[]) values.get(hashMap2)).length);
    }

    @Test
    public void newWithInitialCapacity_negative_throws()
    {
        assertThrows(IllegalArgumentException.class, () -> new LongObjectHashMap<>(-1));
    }

    @Test
    public void newMap() throws NoSuchFieldException, IllegalAccessException
    {
        Field keys = LongObjectHashMap.class.getDeclaredField("keys");
        keys.setAccessible(true);
        Field values = LongObjectHashMap.class.getDeclaredField("values");
        values.setAccessible(true);

        LongObjectHashMap<Object> hashMap = LongObjectHashMap.newMap();
        assertEquals(16L, ((long[]) keys.get(hashMap)).length);
        assertEquals(16L, ((Object[]) values.get(hashMap)).length);
        assertEquals(new LongObjectHashMap<>(), hashMap);
    }

    @Test
    public void newMapWithLongObjectMap() throws NoSuchFieldException, IllegalAccessException
    {
        Field keys = LongObjectHashMap.class.getDeclaredField("keys");
        keys.setAccessible(true);
        Field values = LongObjectHashMap.class.getDeclaredField("values");
        values.setAccessible(true);

        LongObjectHashMap<Object> map = LongObjectHashMap.newMap();

        LongObjectHashMap<Object> hashMap = LongObjectHashMap.newMap(map);
        assertEquals(16L, ((long[]) keys.get(hashMap)).length);
        assertEquals(16L, ((Object[]) values.get(hashMap)).length);
        assertEquals(new LongObjectHashMap<>(), hashMap);

        map.put(1L, "one");
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "one"), LongObjectHashMap.newMap(map));

        map.put(2L, "two");
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "one", 2L, "two"), LongObjectHashMap.newMap(map));
    }

    @Test
    public void putWithRehash() throws NoSuchFieldException, IllegalAccessException
    {
        LongObjectHashMap<String> hashMap = LongObjectHashMap.newMap();
        for (long i = 2L; i < 10L; i++)
        {
            assertNull(hashMap.put(i, String.valueOf(i)));
        }

        Field keys = LongObjectHashMap.class.getDeclaredField("keys");
        Field values = LongObjectHashMap.class.getDeclaredField("values");
        keys.setAccessible(true);
        values.setAccessible(true);
        assertEquals(16L, ((long[]) keys.get(hashMap)).length);
        assertEquals(16L, ((Object[]) values.get(hashMap)).length);
        assertEquals(8, hashMap.size());
        for (long i = 2L; i < 10L; i++)
        {
            assertTrue(hashMap.containsKey(i));
            assertTrue(hashMap.containsValue(String.valueOf(i)));
        }

        Field occupiedWithData = LongObjectHashMap.class.getDeclaredField("occupiedWithData");
        occupiedWithData.setAccessible(true);
        assertEquals(8, occupiedWithData.get(hashMap));

        assertNull(hashMap.put(10L, "10"));
        assertEquals(32L, ((long[]) keys.get(hashMap)).length);
        assertEquals(32L, ((Object[]) values.get(hashMap)).length);
        assertEquals(9, occupiedWithData.get(hashMap));
    }

    @Test
    public void removeWithRehash() throws Exception
    {
        LongObjectHashMap<Integer> hashMap = LongObjectHashMap.newMap();
        for (int i = 2; i < 10; i++)
        {
            hashMap.put((long) i, i);
        }

        Field keys = LongObjectHashMap.class.getDeclaredField("keys");
        Field values = LongObjectHashMap.class.getDeclaredField("values");
        keys.setAccessible(true);
        values.setAccessible(true);
        assertEquals(16L, ((long[]) keys.get(hashMap)).length);
        assertEquals(16L, ((Object[]) values.get(hashMap)).length);

        Field occupiedWithData = LongObjectHashMap.class.getDeclaredField("occupiedWithData");
        occupiedWithData.setAccessible(true);
        assertEquals(8, occupiedWithData.get(hashMap));

        Field occupiedWithSentinels = LongObjectHashMap.class.getDeclaredField("occupiedWithSentinels");
        occupiedWithSentinels.setAccessible(true);
        assertEquals(0, occupiedWithSentinels.get(hashMap));

        for (int i = 0; i < 4; i++)
        {
            hashMap.remove(i + 2);
            assertEquals(7 - i, occupiedWithData.get(hashMap));
            assertEquals(i + 1, occupiedWithSentinels.get(hashMap));
        }

        hashMap.remove(6L);
        assertEquals(16L, ((long[]) keys.get(hashMap)).length);
        assertEquals(16L, ((Object[]) values.get(hashMap)).length);
        assertEquals(3, occupiedWithData.get(hashMap));
        assertEquals(5, occupiedWithSentinels.get(hashMap));
    }

    @Test
    public void occupiedWithDataAndSentinelsOnClear() throws Exception
    {
        Field occupiedWithData = LongObjectHashMap.class.getDeclaredField("occupiedWithData");
        Field occupiedWithSentinels = LongObjectHashMap.class.getDeclaredField("occupiedWithSentinels");
        occupiedWithData.setAccessible(true);
        occupiedWithSentinels.setAccessible(true);
        LongObjectHashMap<Float> hashMap = LongObjectHashMap.newWithKeysValues(2L, 2.0f, 3L, 3.0f);

        assertEquals(0, occupiedWithSentinels.get(hashMap));
        assertEquals(2, occupiedWithData.get(hashMap));

        hashMap.remove(2L);
        assertEquals(1, occupiedWithSentinels.get(hashMap));
        assertEquals(1, occupiedWithData.get(hashMap));

        hashMap.clear();
        assertEquals(0, occupiedWithSentinels.get(hashMap));
        assertEquals(0, occupiedWithData.get(hashMap));
    }

    @Test
    public void occupiedWithDataAndSentinelsOnRemove() throws Exception
    {
        Field occupiedWithData = LongObjectHashMap.class.getDeclaredField("occupiedWithData");
        Field occupiedWithSentinels = LongObjectHashMap.class.getDeclaredField("occupiedWithSentinels");
        occupiedWithData.setAccessible(true);
        occupiedWithSentinels.setAccessible(true);
        LongObjectHashMap<Float> hashMap = LongObjectHashMap.newWithKeysValues(2L, 2.0f, 3L, 3.0f, 4L, 4.0f);

        assertEquals(0, occupiedWithSentinels.get(hashMap));
        assertEquals(3, occupiedWithData.get(hashMap));

        hashMap.remove(2L);
        assertEquals(1, occupiedWithSentinels.get(hashMap));
        assertEquals(2, occupiedWithData.get(hashMap));

        hashMap.remove(2L);
        assertEquals(1, occupiedWithSentinels.get(hashMap));
        assertEquals(2, occupiedWithData.get(hashMap));

        hashMap.remove(5L);
        assertEquals(1, occupiedWithSentinels.get(hashMap));
        assertEquals(2, occupiedWithData.get(hashMap));
    }

    @Test
    public void occupiedWithDataAndSentinelsOnUpdateValue() throws Exception
    {
        Field occupiedWithData = LongObjectHashMap.class.getDeclaredField("occupiedWithData");
        Field occupiedWithSentinels = LongObjectHashMap.class.getDeclaredField("occupiedWithSentinels");
        occupiedWithData.setAccessible(true);
        occupiedWithSentinels.setAccessible(true);
        LongObjectHashMap<Float> hashMap = LongObjectHashMap.newWithKeysValues(2L, 2.0f, 3L, 3.0f, 4L, 4.0f);

        assertEquals(0, occupiedWithSentinels.get(hashMap));
        assertEquals(3, occupiedWithData.get(hashMap));

        Function<Float, Float> function = Functions.getPassThru();

        Function0<Float> function0 = Functions0.value(0.0f);

        hashMap.updateValue(2L, function0, function);
        assertEquals(0, occupiedWithSentinels.get(hashMap));
        assertEquals(3, occupiedWithData.get(hashMap));

        hashMap.updateValue(5L, function0, function);
        assertEquals(0, occupiedWithSentinels.get(hashMap));
        assertEquals(4, occupiedWithData.get(hashMap));

        hashMap.remove(2L);
        assertEquals(1, occupiedWithSentinels.get(hashMap));
        assertEquals(3, occupiedWithData.get(hashMap));

        hashMap.updateValue(2L, function0, function); // putting in a slot marked REMOVED
        assertEquals(0, occupiedWithSentinels.get(hashMap));
        assertEquals(4, occupiedWithData.get(hashMap));
    }

    @Test
    public void occupiedWithDataAndSentinelsOnUpdateValueWith() throws Exception
    {
        Field occupiedWithData = LongObjectHashMap.class.getDeclaredField("occupiedWithData");
        Field occupiedWithSentinels = LongObjectHashMap.class.getDeclaredField("occupiedWithSentinels");
        occupiedWithData.setAccessible(true);
        occupiedWithSentinels.setAccessible(true);
        LongObjectHashMap<Float> hashMap = LongObjectHashMap.newWithKeysValues(2L, 2.0f, 3L, 3.0f, 4L, 4.0f);

        assertEquals(0, occupiedWithSentinels.get(hashMap));
        assertEquals(3, occupiedWithData.get(hashMap));

        Function2<Float, Float, Float> function = Functions2.fromFunction(Functions.<Float>getPassThru());

        Function0<Float> function0 = Functions0.value(0.0f);

        hashMap.updateValueWith(2L, function0, function, 0.0f);
        assertEquals(0, occupiedWithSentinels.get(hashMap));
        assertEquals(3, occupiedWithData.get(hashMap));

        hashMap.updateValueWith(5L, function0, function, 0.0f);
        assertEquals(0, occupiedWithSentinels.get(hashMap));
        assertEquals(4, occupiedWithData.get(hashMap));

        hashMap.remove(2L);
        assertEquals(1, occupiedWithSentinels.get(hashMap));
        assertEquals(3, occupiedWithData.get(hashMap));

        hashMap.updateValueWith(2L, function0, function, 0.0f); // putting in a slot marked REMOVED
        assertEquals(0, occupiedWithSentinels.get(hashMap));
        assertEquals(4, occupiedWithData.get(hashMap));
    }

    @Test
    public void occupiedWithDataAndSentinelsOnPut() throws Exception
    {
        Field occupiedWithData = LongObjectHashMap.class.getDeclaredField("occupiedWithData");
        Field occupiedWithSentinels = LongObjectHashMap.class.getDeclaredField("occupiedWithSentinels");
        occupiedWithData.setAccessible(true);
        occupiedWithSentinels.setAccessible(true);
        LongObjectHashMap<Float> hashMap = new LongObjectHashMap<>();
        assertEquals(0, occupiedWithData.get(hashMap));
        assertEquals(0, occupiedWithSentinels.get(hashMap));

        for (long i = 2; i < 10; i++)
        {
            hashMap.put((long) i, (float) i);
        }

        assertEquals(0, occupiedWithSentinels.get(hashMap));

        hashMap.remove(2L);
        assertEquals(7, occupiedWithData.get(hashMap));
        assertEquals(1, occupiedWithSentinels.get(hashMap));

        hashMap.put(2L, 9.0f); // putting in a slot marked REMOVED
        assertEquals(8, occupiedWithData.get(hashMap));
        assertEquals(0, occupiedWithSentinels.get(hashMap));
    }

    @Test
    public void occupiedWithDataAndSentinelsOnGetIfAbsentPut() throws Exception
    {
        Field occupiedWithData = LongObjectHashMap.class.getDeclaredField("occupiedWithData");
        Field occupiedWithSentinels = LongObjectHashMap.class.getDeclaredField("occupiedWithSentinels");
        occupiedWithData.setAccessible(true);
        occupiedWithSentinels.setAccessible(true);
        LongObjectHashMap<Float> hashMap = LongObjectHashMap.newWithKeysValues(2L, 2.0f, 3L, 3.0f, 4L, 4.0f);

        hashMap.getIfAbsentPut(2L, 5.0f);
        assertEquals(3, occupiedWithData.get(hashMap));
        assertEquals(0, occupiedWithSentinels.get(hashMap));

        hashMap.getIfAbsentPut(5L, 5.0f);
        assertEquals(4, occupiedWithData.get(hashMap));
        assertEquals(0, occupiedWithSentinels.get(hashMap));

        hashMap.remove(2L);
        assertEquals(3, occupiedWithData.get(hashMap));
        assertEquals(1, occupiedWithSentinels.get(hashMap));

        hashMap.getIfAbsentPut(2L, 5.0f); //putting in a slot marked REMOVED
        assertEquals(4, occupiedWithData.get(hashMap));
        assertEquals(0, occupiedWithSentinels.get(hashMap));
    }

    @Test
    public void occupiedWithDataAndSentinelsOnGetIfAbsentPutFunction() throws Exception
    {
        Field occupiedWithData = LongObjectHashMap.class.getDeclaredField("occupiedWithData");
        Field occupiedWithSentinels = LongObjectHashMap.class.getDeclaredField("occupiedWithSentinels");
        occupiedWithData.setAccessible(true);
        occupiedWithSentinels.setAccessible(true);
        LongObjectHashMap<Float> hashMap = LongObjectHashMap.newWithKeysValues(2L, 2.0f, 3L, 3.0f, 4L, 4.0f);

        Function0<Float> function = Functions0.value(5.0f);

        hashMap.getIfAbsentPut(2L, function);
        assertEquals(3, occupiedWithData.get(hashMap));
        assertEquals(0, occupiedWithSentinels.get(hashMap));

        hashMap.getIfAbsentPut(5L, function);
        assertEquals(4, occupiedWithData.get(hashMap));
        assertEquals(0, occupiedWithSentinels.get(hashMap));

        hashMap.remove(2L);
        assertEquals(3, occupiedWithData.get(hashMap));
        assertEquals(1, occupiedWithSentinels.get(hashMap));

        hashMap.getIfAbsentPut(2L, function); //putting in a slot marked REMOVED
        assertEquals(4, occupiedWithData.get(hashMap));
        assertEquals(0, occupiedWithSentinels.get(hashMap));
    }

    @Test
    public void occupiedWithDataAndSentinelsOnGetIfAbsentPutWith() throws Exception
    {
        Field occupiedWithData = LongObjectHashMap.class.getDeclaredField("occupiedWithData");
        Field occupiedWithSentinels = LongObjectHashMap.class.getDeclaredField("occupiedWithSentinels");
        occupiedWithData.setAccessible(true);
        occupiedWithSentinels.setAccessible(true);
        LongObjectHashMap<Float> hashMap = LongObjectHashMap.newWithKeysValues(2L, 2.0f, 3L, 3.0f, 4L, 4.0f);

        Function<Float, Float> function = Functions.getPassThru();

        hashMap.getIfAbsentPutWith(2L, function, Float.valueOf(5.0f));
        assertEquals(3, occupiedWithData.get(hashMap));
        assertEquals(0, occupiedWithSentinels.get(hashMap));

        hashMap.getIfAbsentPutWith(5L, function, Float.valueOf(5.0f));
        assertEquals(4, occupiedWithData.get(hashMap));
        assertEquals(0, occupiedWithSentinels.get(hashMap));

        hashMap.remove(2L);
        assertEquals(3, occupiedWithData.get(hashMap));
        assertEquals(1, occupiedWithSentinels.get(hashMap));

        hashMap.getIfAbsentPutWith(2L, function, Float.valueOf(5.0f)); //putting in a slot marked REMOVED
        assertEquals(4, occupiedWithData.get(hashMap));
        assertEquals(0, occupiedWithSentinels.get(hashMap));
    }

    @Test
    public void occupiedWithDataAndSentinelsOnGetIfAbsentPutWithKey() throws Exception
    {
        Field occupiedWithData = LongObjectHashMap.class.getDeclaredField("occupiedWithData");
        Field occupiedWithSentinels = LongObjectHashMap.class.getDeclaredField("occupiedWithSentinels");
        occupiedWithData.setAccessible(true);
        occupiedWithSentinels.setAccessible(true);
        LongObjectHashMap<Float> hashMap = LongObjectHashMap.newWithKeysValues(2L, 2.0f, 3L, 3.0f, 4L, 4.0f);

        LongToObjectFunction<Float> function = (long longParameter) -> (float) longParameter;

        hashMap.getIfAbsentPutWithKey(2L, function);
        assertEquals(3, occupiedWithData.get(hashMap));
        assertEquals(0, occupiedWithSentinels.get(hashMap));

        hashMap.getIfAbsentPutWithKey(5L, function);
        assertEquals(4, occupiedWithData.get(hashMap));
        assertEquals(0, occupiedWithSentinels.get(hashMap));

        hashMap.remove(2L);
        assertEquals(3, occupiedWithData.get(hashMap));
        assertEquals(1, occupiedWithSentinels.get(hashMap));

        hashMap.getIfAbsentPutWithKey(2L, function); //putting in a slot marked REMOVED
        assertEquals(4, occupiedWithData.get(hashMap));
        assertEquals(0, occupiedWithSentinels.get(hashMap));
    }

    @Test
    public void occupiedWithSentinelsOnPutRemovedSlot() throws Exception
    {
        Field occupiedWithData = LongObjectHashMap.class.getDeclaredField("occupiedWithData");
        Field occupiedWithSentinels = LongObjectHashMap.class.getDeclaredField("occupiedWithSentinels");
        occupiedWithData.setAccessible(true);
        occupiedWithSentinels.setAccessible(true);
        LongObjectHashMap<Float> hashMap = new LongObjectHashMap<>();
        assertEquals(0, occupiedWithData.get(hashMap));
        assertEquals(0, occupiedWithSentinels.get(hashMap));

        for (long i = 2; i < 10; i++)
        {
            hashMap.put((long) i, (float) i);
        }

        hashMap.remove(2L);
        assertEquals(1, occupiedWithSentinels.get(hashMap));
        assertEquals(7, occupiedWithData.get(hashMap));

        hashMap.put(2L, 3.0f); //putting in a slot marked as REMOVED

        assertEquals(0, occupiedWithSentinels.get(hashMap));
        assertEquals(8, occupiedWithData.get(hashMap));
    }

    @Override
    @Test
    public void withKeysValues()
    {
        super.withKeysValues();

        LongObjectHashMap<String> hashMap0 = new LongObjectHashMap<>();
        assertSame(hashMap0.withKeysValues(1L, "one", 2L, "two"), hashMap0);
        LongObjectHashMap<String> hashMap1 = new LongObjectHashMap<String>().withKeysValues(1L, "one", 2L, "two", 3L, "three");
        LongObjectHashMap<String> hashMap2 = new LongObjectHashMap<String>().withKeysValues(1L, "one", 2L, "two", 3L, "three", 4L, "four");
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "one", 2L, "two"), hashMap0);
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "one", 2L, "two", 3L, "three"), hashMap1);
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "one", 2L, "two", 3L, "three").withKeyValue(4L, "four"), hashMap2);
    }

    @Test
    public void put_every_slot()
    {
        MutableLongObjectMap<String> hashMap = this.getEmptyMap();
        for (long i = 2L; i < 100L; i++)
        {
            assertNull(hashMap.get(i));
            assertNull(hashMap.put(i, String.valueOf(i)));
            assertEquals(String.valueOf(i), hashMap.remove(i));
        }
    }

    @Test
    public void getIfAbsentPut_every_slot()
    {
        MutableLongObjectMap<String> hashMap = this.getEmptyMap();
        for (long i = 2L; i < 100L; i++)
        {
            assertNull(hashMap.get(i));
            assertEquals("value", hashMap.getIfAbsentPut(i, Functions0.value("value")));
        }
    }

    @Test
    public void getIfAbsentPutWith_every_slot()
    {
        Function<String, String> toUpperCase = String::toUpperCase;

        MutableLongObjectMap<String> hashMap = this.getEmptyMap();
        for (long each = 2L; each < 100L; each++)
        {
            assertNull(hashMap.get(each));
            assertEquals("VALUE", hashMap.getIfAbsentPutWith(each, toUpperCase, "value"));
        }
    }

    @Test
    public void getIfAbsentPutWithKey_every_slot()
    {
        MutableLongObjectMap<Long> hashMap = this.getEmptyMap();

        for (long each = 2L; each < 100L; each++)
        {
            assertNull(hashMap.get(each));
            assertEquals(Long.valueOf(each), hashMap.getIfAbsentPutWithKey(each, Long::valueOf));
        }
    }

    @Test
    public void updateValue_every_slot()
    {
        Function<Integer, Integer> incrementFunction = integer -> integer + 1;

        MutableLongObjectMap<Integer> hashMap = this.getEmptyMap();

        for (long each = 2L; each < 100L; each++)
        {
            assertNull(hashMap.get(each));
            assertEquals(1L, hashMap.updateValue(each, Functions0.value(0), incrementFunction).intValue());
        }
    }

    @Test
    public void updateValueWith_every_slot()
    {
        Function2<Integer, Integer, Integer> incrementFunction = AddFunction.INTEGER;

        MutableLongObjectMap<Integer> hashMap = this.getEmptyMap();

        for (long each = 2L; each < 100L; each++)
        {
            assertNull(hashMap.get(each));
            assertEquals(1L, hashMap.updateValueWith(each, Functions0.value(0), incrementFunction, 1).longValue());
        }
    }

    @Test
    public void classIsNonInstantiable()
    {
        Verify.assertClassNonInstantiable(LongObjectMaps.class);
    }

    @Test
    public void sumOfFloatConsistentRounding()
    {
        MutableList<Integer> randomIntegers = Interval.oneTo(100_000).toList().shuffleThis();
        final MutableLongObjectMap<Integer> hashMap = this.getEmptyMap();
        randomIntegers.each(i -> hashMap.put(i.longValue(), i));
        double result = hashMap.sumOfFloat(i -> 1.0f / (i.floatValue() * i.floatValue() * i.floatValue() * i.floatValue()));

        // The test only ensures the consistency/stability of rounding. This is not meant to test the "correctness" of the float calculation result.
        // Indeed the lower bits of this calculation result are always incorrect due to the information loss of original float values.
        assertEquals(
                1.082323233761663,
                result,
                1.0e-15);
    }

    @Test
    public void sumOfDoubleConsistentRounding()
    {
        MutableList<Integer> randomIntegers = Interval.oneTo(100_000).toList().shuffleThis();
        final MutableLongObjectMap<Integer> hashMap = this.getEmptyMap();
        randomIntegers.each(i -> hashMap.put(i.longValue(), i));
        double result = hashMap.sumOfDouble(i -> 1.0d / (i.doubleValue() * i.doubleValue() * i.doubleValue() * i.doubleValue()));

        assertEquals(
                1.082323233711138,
                result,
                1.0e-15);
    }
}
