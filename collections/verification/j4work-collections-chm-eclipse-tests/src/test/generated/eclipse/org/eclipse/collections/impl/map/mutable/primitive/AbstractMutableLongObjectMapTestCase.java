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

import java.util.Iterator;

import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.block.function.Function0;
import org.eclipse.collections.api.block.function.Function2;
import org.eclipse.collections.api.block.function.primitive.LongToObjectFunction;
import org.eclipse.collections.api.map.primitive.MutableLongObjectMap;
import org.eclipse.collections.api.set.primitive.LongSet;
import org.eclipse.collections.api.tuple.primitive.LongObjectPair;
import org.eclipse.collections.impl.block.factory.Functions0;
import org.eclipse.collections.impl.block.factory.StringFunctions;
import org.eclipse.collections.impl.block.function.AddFunction;
import org.eclipse.collections.impl.factory.Iterables;
import org.eclipse.collections.impl.list.mutable.primitive.LongArrayList;
import org.eclipse.collections.impl.map.primitive.AbstractLongObjectMapTestCase;
import org.eclipse.collections.impl.set.mutable.primitive.LongHashSet;
import org.eclipse.collections.impl.test.Verify;
import org.eclipse.collections.impl.tuple.primitive.PrimitiveTuples;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * This file was automatically generated from template file abstractMutablePrimitiveObjectMapTestCase.stg.
 */
public abstract class AbstractMutableLongObjectMapTestCase extends AbstractLongObjectMapTestCase
{
    private final MutableLongObjectMap<String> map = this.classUnderTest();

    @Override
    protected abstract MutableLongObjectMap<String> classUnderTest();

    @Override
    protected abstract <T> MutableLongObjectMap<T> newWithKeysValues(long key1, T value1);

    @Override
    protected abstract <T> MutableLongObjectMap<T> newWithKeysValues(long key1, T value1, long key2, T value2);

    @Override
    protected abstract <T> MutableLongObjectMap<T> newWithKeysValues(long key1, T value1, long key2, T value2, long key3, T value3);

    @Override
    protected abstract <T> MutableLongObjectMap<T> getEmptyMap();

    protected static LongArrayList generateCollisions()
    {
        LongArrayList collisions = new LongArrayList();
        LongObjectHashMap<?> hashMap = new LongObjectHashMap<>();
        for (long i = 2L; collisions.size() <= 10; i++)
        {
            if (hashMap.spreadAndMask(i) == hashMap.spreadAndMask(2L))
            {
                collisions.add(i);
            }
        }
        return collisions;
    }

    @Test
    public void clear()
    {
        MutableLongObjectMap<Object> hashMap = this.getEmptyMap();
        hashMap.put(0L, new Object());
        hashMap.clear();
        assertEquals(new LongObjectHashMap<>(), hashMap);

        hashMap.put(1L, new Object());
        hashMap.clear();
        assertEquals(new LongObjectHashMap<>(), hashMap);

        hashMap.put(33L, new Object());
        hashMap.clear();
        assertEquals(new LongObjectHashMap<>(), hashMap);
    }

    @Test
    public void removeKey()
    {
        assertNull(this.map.removeKey(5L));
        assertNull(this.map.removeKey(50L));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "zero", 31L, "thirtyOne", 32L, "thirtyTwo"), this.map);
        assertEquals("zero", this.map.removeKey(0L));
        assertEquals(LongObjectHashMap.newWithKeysValues(31L, "thirtyOne", 32L, "thirtyTwo"), this.map);
        assertEquals("thirtyOne", this.map.removeKey(31L));
        assertEquals(LongObjectHashMap.newWithKeysValues(32L, "thirtyTwo"), this.map);
        assertEquals("thirtyTwo", this.map.removeKey(32L));
        assertEquals(new LongObjectHashMap<String>(), this.map);
        assertNull(this.map.removeKey(0L));
        assertNull(this.map.removeKey(1L));
        assertNull(this.map.removeKey(31L));
        assertNull(this.map.removeKey(32L));
        assertEquals(new LongObjectHashMap<String>(), this.map);
        assertTrue(this.map.isEmpty());

        assertNull(this.map.put(1L, null));
        assertTrue(this.map.containsValue(null));
        assertNull(this.map.removeKey(1L));
        assertFalse(this.map.containsValue(null));

        assertNull(this.map.put(0L, null));
        assertTrue(this.map.containsValue(null));
        assertNull(this.map.removeKey(0L));
        assertFalse(this.map.containsValue(null));

        assertNull(this.map.put(35L, null));
        assertTrue(this.map.containsValue(null));
        assertNull(this.map.removeKey(35L));
        assertFalse(this.map.containsValue(null));

        assertNull(this.map.put(AbstractMutableLongObjectMapTestCase.generateCollisions().getFirst(), "collision1"));
        assertNull(this.map.put(AbstractMutableLongObjectMapTestCase.generateCollisions().get(1), "collision2"));
        assertEquals("collision2", this.map.removeKey(AbstractMutableLongObjectMapTestCase.generateCollisions().get(1)));
        assertEquals("collision1", this.map.removeKey(AbstractMutableLongObjectMapTestCase.generateCollisions().getFirst()));

        MutableLongObjectMap<String> map1 = this.newWithKeysValues(0L, "zero", 1L, "one");
        assertEquals("zero", map1.removeKey(0L));
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "one"), map1);
        assertEquals("one", map1.removeKey(1L));
        assertEquals(LongObjectHashMap.newMap(), map1);
    }

    @Test
    public void remove()
    {
        assertNull(this.map.remove(5L));
        assertNull(this.map.remove(50L));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "zero", 31L, "thirtyOne", 32L, "thirtyTwo"), this.map);
        assertEquals("zero", this.map.remove(0L));
        assertEquals(LongObjectHashMap.newWithKeysValues(31L, "thirtyOne", 32L, "thirtyTwo"), this.map);
        assertEquals("thirtyOne", this.map.remove(31L));
        assertEquals(LongObjectHashMap.newWithKeysValues(32L, "thirtyTwo"), this.map);
        assertEquals("thirtyTwo", this.map.remove(32L));
        assertEquals(new LongObjectHashMap<String>(), this.map);
        assertNull(this.map.remove(0L));
        assertNull(this.map.remove(1L));
        assertNull(this.map.remove(31L));
        assertNull(this.map.remove(32L));
        assertEquals(new LongObjectHashMap<String>(), this.map);
        assertTrue(this.map.isEmpty());

        assertNull(this.map.put(1L, null));
        assertTrue(this.map.containsValue(null));
        assertNull(this.map.remove(1L));
        assertFalse(this.map.containsValue(null));

        assertNull(this.map.put(0L, null));
        assertTrue(this.map.containsValue(null));
        assertNull(this.map.remove(0L));
        assertFalse(this.map.containsValue(null));

        assertNull(this.map.put(35L, null));
        assertTrue(this.map.containsValue(null));
        assertNull(this.map.remove(35L));
        assertFalse(this.map.containsValue(null));

        assertNull(this.map.put(AbstractMutableLongObjectMapTestCase.generateCollisions().getFirst(), "collision1"));
        assertNull(this.map.put(AbstractMutableLongObjectMapTestCase.generateCollisions().get(1), "collision2"));
        assertEquals("collision2", this.map.remove(AbstractMutableLongObjectMapTestCase.generateCollisions().get(1)));
        assertEquals("collision1", this.map.remove(AbstractMutableLongObjectMapTestCase.generateCollisions().getFirst()));

        MutableLongObjectMap<String> map1 = this.newWithKeysValues(0L, "zero", 1L, "one");
        assertEquals("zero", map1.remove(0L));
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "one"), map1);
        assertEquals("one", map1.remove(1L));
        assertEquals(LongObjectHashMap.newMap(), map1);
    }

    @Test
    public void put()
    {
        assertEquals("zero", this.map.put(0L, "one"));
        assertEquals("thirtyOne", this.map.put(31L, "thirtyTwo"));
        assertEquals("thirtyTwo", this.map.put(32L, "thirtyThree"));
        LongObjectHashMap<String> expected = LongObjectHashMap.newWithKeysValues(0L, "one", 31L, "thirtyTwo", 32L, "thirtyThree");
        assertEquals(expected, this.map);

        assertNull(this.map.put(1L, "two"));
        assertEquals("two", this.map.put(1L, "two"));
        expected.put(1L, "two");
        assertEquals(expected, this.map);

        assertNull(this.map.put(33L, "thirtyFour"));
        expected.put(33L, "thirtyFour");
        assertEquals(expected, this.map);

        assertNull(this.map.put(30L, "thirtyOne"));
        expected.put(30L, "thirtyOne");
        assertEquals(expected, this.map);

        assertNull(this.map.put(5L, null));
        expected.put(5L, null);
        assertEquals(expected, this.map);

        assertNull(this.map.put(50L, null));
        expected.put(50L, null);
        assertEquals(expected, this.map);

        MutableLongObjectMap<String> emptyMap = LongObjectHashMap.newMap();
        assertNull(emptyMap.put(0L, "zero"));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "zero"), emptyMap);
        MutableLongObjectMap<String> emptyMap1 = LongObjectHashMap.newMap();
        assertNull(emptyMap1.put(1L, "one"));
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "one"), emptyMap1);
        assertNull(emptyMap1.put(0L, "zero"));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "zero", 1L, "one"), emptyMap1);
    }

    @Test
    public void putPair()
    {
        assertEquals("zero", this.map.putPair(PrimitiveTuples.pair(0L, "one")));
        assertEquals("thirtyOne", this.map.putPair(PrimitiveTuples.pair(31L, "thirtyTwo")));
        assertEquals("thirtyTwo", this.map.putPair(PrimitiveTuples.pair(32L, "thirtyThree")));
        LongObjectHashMap<String> expected = LongObjectHashMap.newWithKeysValues(0L, "one", 31L, "thirtyTwo", 32L, "thirtyThree");
        assertEquals(expected, this.map);

        assertNull(this.map.putPair(PrimitiveTuples.pair(1L, "two")));
        assertEquals("two", this.map.putPair(PrimitiveTuples.pair(1L, "two")));
        expected.put(1L, "two");
        assertEquals(expected, this.map);

        assertNull(this.map.putPair(PrimitiveTuples.pair(33L, "thirtyFour")));
        expected.put(33L, "thirtyFour");
        assertEquals(expected, this.map);

        assertNull(this.map.putPair(PrimitiveTuples.pair(30L, "thirtyOne")));
        expected.put(30L, "thirtyOne");
        assertEquals(expected, this.map);

        assertNull(this.map.putPair(PrimitiveTuples.pair(5L, null)));
        expected.put(5L, null);
        assertEquals(expected, this.map);

        assertNull(this.map.putPair(PrimitiveTuples.pair(50L, null)));
        expected.put(50L, null);
        assertEquals(expected, this.map);

        MutableLongObjectMap<String> emptyMap = LongObjectHashMap.newMap();
        assertNull(emptyMap.putPair(PrimitiveTuples.pair(0L, "zero")));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "zero"), emptyMap);
        MutableLongObjectMap<String> emptyMap1 = LongObjectHashMap.newMap();
        assertNull(emptyMap1.putPair(PrimitiveTuples.pair(1L, "one")));
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "one"), emptyMap1);
        assertNull(emptyMap1.putPair(PrimitiveTuples.pair(0L, "zero")));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "zero", 1L, "one"), emptyMap1);
    }

    @Test
    public void putDuplicateWithRemovedSlot()
    {
        long collision1 = AbstractMutableLongObjectMapTestCase.generateCollisions().getFirst();
        long collision2 = AbstractMutableLongObjectMapTestCase.generateCollisions().get(1);
        long collision3 = AbstractMutableLongObjectMapTestCase.generateCollisions().get(2);
        long collision4 = AbstractMutableLongObjectMapTestCase.generateCollisions().get(3);

        MutableLongObjectMap<String> hashMap = LongObjectHashMap.newMap();
        assertNull(hashMap.put(collision1, "collision1"));
        assertNull(hashMap.put(collision2, "collision2"));
        assertNull(hashMap.put(collision3, "collision3"));
        assertEquals("collision2", hashMap.removeKey(collision2));
        assertNull(hashMap.put(collision4, "collision4"));
        assertEquals(LongObjectHashMap.newWithKeysValues(collision1, "collision1", collision3, "collision3", collision4, "collision4"), hashMap);

        MutableLongObjectMap<String> hashMap1 = LongObjectHashMap.newMap();
        assertNull(hashMap1.put(collision1, "collision1"));
        assertNull(hashMap1.put(collision2, "collision2"));
        assertNull(hashMap1.put(collision3, "collision3"));
        assertEquals("collision1", hashMap1.removeKey(collision1));
        assertNull(hashMap1.put(collision4, "collision4"));
        assertEquals(LongObjectHashMap.newWithKeysValues(collision2, "collision2", collision3, "collision3", collision4, "collision4"), hashMap1);

        MutableLongObjectMap<String> hashMap2 = LongObjectHashMap.newMap();
        assertNull(hashMap2.put(collision1, "collision1"));
        assertNull(hashMap2.put(collision2, "collision2"));
        assertNull(hashMap2.put(collision3, "collision3"));
        assertEquals("collision3", hashMap2.removeKey(collision3));
        assertNull(hashMap2.put(collision4, "collision4"));
        assertEquals(LongObjectHashMap.newWithKeysValues(collision1, "collision1", collision2, "collision2", collision4, "collision4"), hashMap2);
    }

    @Test
    public void putAll()
    {
        MutableLongObjectMap<String> hashMap = this.getEmptyMap();
        MutableLongObjectMap<String> copyMap = LongObjectHashMap.newMap();

        for (long i = 1L; i < 10L; i++)
        {
            assertFalse(copyMap.containsKey(i));
            copyMap.put(i, String.valueOf(i));
        }

        assertEquals(9, copyMap.size());
        assertEquals(0, hashMap.size());

        hashMap.putAll(copyMap);
        assertEquals(9, hashMap.size());

        for (long i = 1L; i < 10L; i++)
        {
            assertTrue(hashMap.containsKey(i));
        }

        assertEquals(hashMap, copyMap);
    }

    @Test
    public void getIfAbsentPut_Value()
    {
        assertEquals("zero", this.map.getIfAbsentPut(0L, "zeroValue"));
        MutableLongObjectMap<String> expected = LongObjectHashMap.newWithKeysValues(0L, "zero", 31L, "thirtyOne", 32L, "thirtyTwo");
        assertEquals(expected, this.map);

        assertEquals("oneValue", this.map.getIfAbsentPut(1L, "oneValue"));
        expected.put(1L, "oneValue");
        assertEquals(expected, this.map);

        assertNull(this.map.getIfAbsentPut(2L, () -> null));
        expected.put(2L, null);
        assertEquals(expected, this.map);

        assertEquals("thirtyTwo", this.map.getIfAbsentPut(32L, "thirtyTwoValue"));
        assertEquals(expected, this.map);

        assertEquals("thirtyThreeValue", this.map.getIfAbsentPut(33L, "thirtyThreeValue"));
        expected.put(33L, "thirtyThreeValue");
        assertEquals(expected, this.map);

        assertNull(this.map.getIfAbsentPut(34L, () -> null));
        expected.put(34L, null);
        assertEquals(expected, this.map);

        MutableLongObjectMap<String> emptyMap = LongObjectHashMap.newMap();
        assertEquals("zeroValue", emptyMap.getIfAbsentPut(0L, "zeroValue"));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "zeroValue"), emptyMap);

        assertEquals("oneValue", emptyMap.getIfAbsentPut(1L, "oneValue"));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "zeroValue", 1L, "oneValue"), emptyMap);

        assertEquals("oneValue", emptyMap.getIfAbsentPut(1L, "twoValue"));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "zeroValue", 1L, "oneValue"), emptyMap);
        assertEquals("zeroValue", emptyMap.removeKey(0L));
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "oneValue"), emptyMap);
        assertEquals("zeroValue", emptyMap.getIfAbsentPut(0L, "zeroValue"));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "zeroValue", 1L, "oneValue"), emptyMap);

        MutableLongObjectMap<String> emptyMap1 = LongObjectHashMap.newMap();
        assertEquals("oneValue", emptyMap1.getIfAbsentPut(1L, "oneValue"));
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "oneValue"), emptyMap1);
    }

    @Test
    public void getIfAbsentPut_Function()
    {
        assertEquals("zero", this.map.getIfAbsentPut(0L, () -> "zeroValue"));
        MutableLongObjectMap<String> expected = LongObjectHashMap.newWithKeysValues(0L, "zero", 31L, "thirtyOne", 32L, "thirtyTwo");
        assertEquals(expected, this.map);

        assertEquals("oneValue", this.map.getIfAbsentPut(1L, () -> "oneValue"));
        expected.put(1L, "oneValue");
        assertEquals(expected, this.map);

        assertNull(this.map.getIfAbsentPut(2L, () -> null));
        expected.put(2L, null);
        assertEquals(expected, this.map);

        assertEquals("thirtyTwo", this.map.getIfAbsentPut(32L, () -> "thirtyTwoValue"));
        assertEquals(expected, this.map);

        assertEquals("thirtyThreeValue", this.map.getIfAbsentPut(33L, () -> "thirtyThreeValue"));
        expected.put(33L, "thirtyThreeValue");
        assertEquals(expected, this.map);

        assertNull(this.map.getIfAbsentPut(34L, () -> null));
        expected.put(34L, null);
        assertEquals(expected, this.map);

        MutableLongObjectMap<String> emptyMap = LongObjectHashMap.newMap();
        assertEquals("zeroValue", emptyMap.getIfAbsentPut(0L, () -> "zeroValue"));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "zeroValue"), emptyMap);

        assertEquals("oneValue", emptyMap.getIfAbsentPut(1L, () -> "oneValue"));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "zeroValue", 1L, "oneValue"), emptyMap);

        assertEquals("oneValue", emptyMap.getIfAbsentPut(1L, () -> "twoValue"));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "zeroValue", 1L, "oneValue"), emptyMap);
        assertEquals("zeroValue", emptyMap.removeKey(0L));
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "oneValue"), emptyMap);
        assertEquals("zeroValue", emptyMap.getIfAbsentPut(0L, () -> "zeroValue"));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "zeroValue", 1L, "oneValue"), emptyMap);

        MutableLongObjectMap<String> emptyMap1 = LongObjectHashMap.newMap();
        assertEquals("oneValue", emptyMap1.getIfAbsentPut(1L, () -> "oneValue"));
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "oneValue"), emptyMap1);
    }

    @Test
    public void getIfAbsentPutWith()
    {
        Function<String, String> toUpperCase = StringFunctions.toUpperCase();
        assertEquals("zero", this.map.getIfAbsentPutWith(0L, toUpperCase, "zeroValue"));
        LongObjectHashMap<String> expected = LongObjectHashMap.newWithKeysValues(0L, "zero", 31L, "thirtyOne", 32L, "thirtyTwo");
        assertEquals(expected, this.map);

        assertEquals("ONEVALUE", this.map.getIfAbsentPutWith(1L, toUpperCase, "oneValue"));
        expected.put(1L, "ONEVALUE");
        assertEquals(expected, this.map);

        assertNull(this.map.getIfAbsentPutWith(2L, string -> null, ""));
        expected.put(2L, null);
        assertEquals(expected, this.map);

        assertEquals("thirtyTwo", this.map.getIfAbsentPutWith(32L, toUpperCase, "thirtyTwoValue"));
        assertEquals(expected, this.map);

        assertEquals("THIRTYTHREEVALUE", this.map.getIfAbsentPutWith(33L, toUpperCase, "thirtyThreeValue"));
        expected.put(33L, "THIRTYTHREEVALUE");
        assertEquals(expected, this.map);

        assertNull(this.map.getIfAbsentPutWith(34L, string -> null, ""));
        expected.put(34L, null);
        assertEquals(expected, this.map);

        MutableLongObjectMap<String> emptyMap = LongObjectHashMap.newMap();
        assertEquals("ZEROVALUE", emptyMap.getIfAbsentPutWith(0L, toUpperCase, "zeroValue"));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "ZEROVALUE"), emptyMap);

        assertEquals("ONEVALUE", emptyMap.getIfAbsentPutWith(1L, toUpperCase, "oneValue"));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "ZEROVALUE", 1L, "ONEVALUE"), emptyMap);

        assertEquals("ONEVALUE", emptyMap.getIfAbsentPutWith(1L, toUpperCase, "twoValue"));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "ZEROVALUE", 1L, "ONEVALUE"), emptyMap);

        assertEquals("ZEROVALUE", emptyMap.removeKey(0L));
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "ONEVALUE"), emptyMap);

        assertEquals("ZEROVALUE", emptyMap.getIfAbsentPutWith(0L, toUpperCase, "zeroValue"));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "ZEROVALUE", 1L, "ONEVALUE"), emptyMap);

        MutableLongObjectMap<String> emptyMap1 = LongObjectHashMap.newMap();
        assertEquals("ONEVALUE", emptyMap1.getIfAbsentPutWith(1L, toUpperCase, "oneValue"));
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "ONEVALUE"), emptyMap1);
    }

    @Test
    public void getIfAbsentPutWithKey()
    {
        LongToObjectFunction<String> toString = String::valueOf;

        assertEquals("zero", this.map.getIfAbsentPutWithKey(0L, toString));
        LongObjectHashMap<String> expected = LongObjectHashMap.newWithKeysValues(0L, "zero", 31L, "thirtyOne", 32L, "thirtyTwo");
        assertEquals(expected, this.map);

        assertEquals("1", this.map.getIfAbsentPutWithKey(1L, toString));
        expected.put(1L, "1");
        assertEquals(expected, this.map);

        assertNull(this.map.getIfAbsentPutWithKey(2L, (long longParameter) -> null));
        expected.put(2L, null);
        assertEquals(expected, this.map);

        assertEquals("thirtyTwo", this.map.getIfAbsentPutWithKey(32L, toString));
        assertEquals(expected, this.map);

        assertEquals("33", this.map.getIfAbsentPutWithKey(33L, toString));
        expected.put(33L, "33");
        assertEquals(expected, this.map);

        assertNull(this.map.getIfAbsentPutWithKey(34L, (long longParameter) -> null));
        expected.put(34L, null);
        assertEquals(expected, this.map);

        MutableLongObjectMap<String> emptyMap = LongObjectHashMap.newMap();
        assertEquals("0", emptyMap.getIfAbsentPutWithKey(0L, toString));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "0"), emptyMap);

        assertEquals("1", emptyMap.getIfAbsentPutWithKey(1L, toString));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "0", 1L, "1"), emptyMap);

        assertEquals("1", emptyMap.getIfAbsentPutWithKey(1L, toString));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "0", 1L, "1"), emptyMap);

        assertEquals("0", emptyMap.removeKey(0L));
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "1"), emptyMap);
        assertEquals("0", emptyMap.getIfAbsentPutWithKey(0L, toString));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "0", 1L, "1"), emptyMap);

        MutableLongObjectMap<String> emptyMap1 = LongObjectHashMap.newMap();
        assertEquals("1", emptyMap1.getIfAbsentPutWithKey(1L, toString));
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "1"), emptyMap1);
    }

    @Test
    public void removeIf()
    {
        this.map.removeIf((k, v) -> true);
        assertTrue(this.map.isEmpty());

        MutableLongObjectMap<String> testMap = this.classUnderTest();
        testMap.put(1L, "one");
        testMap.removeIf((k, v) -> true);
        assertTrue(testMap.isEmpty());

        testMap = this.classUnderTest();
        testMap.put(1L, "one");
        testMap.removeIf((k, v) -> k % 2 == 0);
        assertEquals(2, testMap.size());
    }

    @Test
    public void updateValue()
    {
        Function<Integer, Integer> incrementFunction = integer -> integer + 1;
        Function0<Integer> zeroFactory = Functions0.value(0);

        MutableLongObjectMap<Integer> map1 = this.getEmptyMap();
        assertEquals(Integer.valueOf(1), map1.updateValue(0L, zeroFactory, incrementFunction));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, 1), map1);
        assertEquals(Integer.valueOf(2), map1.updateValue(0L, zeroFactory, incrementFunction));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, 2), map1);
        assertEquals(Integer.valueOf(1), map1.updateValue(1L, zeroFactory, incrementFunction));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, 2, 1L, 1), map1);
        assertEquals(Integer.valueOf(2), map1.updateValue(1L, zeroFactory, incrementFunction));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, 2, 1L, 2), map1);

        MutableLongObjectMap<Integer> map2 = this.getEmptyMap();
        assertEquals(Integer.valueOf(1), map2.updateValue(1L, zeroFactory, incrementFunction));
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, 1), map2);
        assertEquals(Integer.valueOf(2), map2.updateValue(1L, zeroFactory, incrementFunction));
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, 2), map2);
        assertEquals(Integer.valueOf(1), map2.updateValue(0L, zeroFactory, incrementFunction));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, 1, 1L, 2), map2);
        assertEquals(Integer.valueOf(2), map2.updateValue(0L, zeroFactory, incrementFunction));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, 2, 1L, 2), map2);

        MutableLongObjectMap<Integer> map3 = this.getEmptyMap();
        assertEquals(Integer.valueOf(1), map3.updateValue(33L, zeroFactory, incrementFunction));
        assertEquals(LongObjectHashMap.newWithKeysValues(33L, 1), map3);
        assertEquals(Integer.valueOf(2), map3.updateValue(33L, zeroFactory, incrementFunction));
        assertEquals(LongObjectHashMap.newWithKeysValues(33L, 2), map3);
    }

    @Test
    public void updateValueWith()
    {
        Function2<Integer, Integer, Integer> incrementFunction = AddFunction.INTEGER;
        Function0<Integer> zeroFactory = Functions0.value(0);

        MutableLongObjectMap<Integer> map1 = this.getEmptyMap();
        assertEquals(Integer.valueOf(1), map1.updateValueWith(0L, zeroFactory, incrementFunction, 1));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, 1), map1);
        assertEquals(Integer.valueOf(2), map1.updateValueWith(0L, zeroFactory, incrementFunction, 1));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, 2), map1);
        assertEquals(Integer.valueOf(1), map1.updateValueWith(1L, zeroFactory, incrementFunction, 1));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, 2, 1L, 1), map1);
        assertEquals(Integer.valueOf(2), map1.updateValueWith(1L, zeroFactory, incrementFunction, 1));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, 2, 1L, 2), map1);

        MutableLongObjectMap<Integer> map2 = this.getEmptyMap();
        assertEquals(Integer.valueOf(1), map2.updateValueWith(1L, zeroFactory, incrementFunction, 1));
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, 1), map2);
        assertEquals(Integer.valueOf(2), map2.updateValueWith(1L, zeroFactory, incrementFunction, 1));
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, 2), map2);
        assertEquals(Integer.valueOf(1), map2.updateValueWith(0L, zeroFactory, incrementFunction, 1));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, 1, 1L, 2), map2);
        assertEquals(Integer.valueOf(2), map2.updateValueWith(0L, zeroFactory, incrementFunction, 1));
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, 2, 1L, 2), map2);

        MutableLongObjectMap<Integer> map3 = this.getEmptyMap();
        assertEquals(Integer.valueOf(1), map3.updateValueWith(33L, zeroFactory, incrementFunction, 1));
        assertEquals(LongObjectHashMap.newWithKeysValues(33L, 1), map3);
        assertEquals(Integer.valueOf(2), map3.updateValueWith(33L, zeroFactory, incrementFunction, 1));
        assertEquals(LongObjectHashMap.newWithKeysValues(33L, 2), map3);
    }

    @Test
    public void freeze()
    {
        MutableLongObjectMap<String> mutableLongObjectMap = this.classUnderTest();
        LongSet frozenSet = mutableLongObjectMap.keySet().freeze();
        LongSet frozenSetCopy = LongHashSet.newSetWith(mutableLongObjectMap.keySet().toArray());
        assertEquals(frozenSet, frozenSetCopy);
        assertEquals(frozenSetCopy, mutableLongObjectMap.keySet().freeze());
        for (int i = 0; i < 32; i++)
        {
            mutableLongObjectMap.put((long) i, "!");
            assertEquals(frozenSet, frozenSetCopy);
        }

        LongSet frozenSetForRemove = mutableLongObjectMap.keySet().freeze();
        LongSet frozenSetCopyForRemove = LongHashSet.newSetWith(mutableLongObjectMap.keySet().toArray());
        assertEquals(frozenSetForRemove, frozenSetCopyForRemove);
        assertEquals(frozenSetCopyForRemove, mutableLongObjectMap.keySet().freeze());
        for (int i = 0; i < 32; i++)
        {
            mutableLongObjectMap.remove((long) i);
            assertEquals(frozenSetForRemove, frozenSetCopyForRemove);
        }

        MutableLongObjectMap<String> mutableLongObjectMapForClear = this.classUnderTest();
        LongSet frozenSetForClear = mutableLongObjectMapForClear.keySet().freeze();
        LongSet frozenSetCopyForClear = LongHashSet.newSetWith(mutableLongObjectMapForClear.keySet().toArray());
        mutableLongObjectMapForClear.clear();
        assertEquals(frozenSetForClear, frozenSetCopyForClear);
    }

    @Test
    public void withoutKey()
    {
        MutableLongObjectMap<String> actual = this.map.withoutKey(55L);
        assertSame(this.map, actual);
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "zero", 31L, "thirtyOne", 32L, "thirtyTwo"), actual);
        assertEquals(LongObjectHashMap.newWithKeysValues(31L, "thirtyOne", 32L, "thirtyTwo"), this.map.withoutKey(0L));
        assertEquals(LongObjectHashMap.newWithKeysValues(32L, "thirtyTwo"), this.map.withoutKey(31L));
        assertEquals(LongObjectHashMap.newMap(), this.map.withoutKey(32L));
        assertEquals(LongObjectHashMap.newMap(), this.map.withoutKey(1L));
    }

    @Test
    public void withoutAllKeys()
    {
        MutableLongObjectMap<String> actual = this.map.withoutAllKeys(LongArrayList.newListWith(55L, 1L));
        assertSame(this.map, actual);
        assertEquals(LongObjectHashMap.newWithKeysValues(0L, "zero", 31L, "thirtyOne", 32L, "thirtyTwo"), actual);
        assertEquals(LongObjectHashMap.newWithKeysValues(32L, "thirtyTwo"), this.map.withoutAllKeys(LongArrayList.newListWith(0L, 31L)));
        assertEquals(LongObjectHashMap.newMap(), this.map.withoutAllKeys(LongArrayList.newListWith(31L, 32L)));
        assertEquals(LongObjectHashMap.newMap(), this.map.withoutAllKeys(LongArrayList.newListWith(1L)));
    }

    @Test
    public void withAllKeyValues()
    {
        MutableLongObjectMap<String> emptyMap = this.getEmptyMap();
        MutableLongObjectMap<String> partialMap = this.newWithKeysValues(1L, "one", 3L, "three");
        MutableLongObjectMap<String> completeMap = this.newWithKeysValues(1L, "one", 2L, "two", 3L, "three");
        Iterable<LongObjectPair<String>> emptyIterable = Iterables.iList();
        Iterable<LongObjectPair<String>> partialIterable = Iterables.iList(PrimitiveTuples.pair(1L, "one"), PrimitiveTuples.pair(3L, "three"));
        Iterable<LongObjectPair<String>> completeIterable = Iterables.iList(PrimitiveTuples.pair(1L, "one"), PrimitiveTuples.pair(2L, "two"), PrimitiveTuples.pair(3L, "three"));
        assertEquals(emptyMap, emptyMap.withAllKeyValues(emptyIterable));
        assertEquals(partialMap, emptyMap.withAllKeyValues(partialIterable));
        assertEquals(completeMap, emptyMap.withAllKeyValues(completeIterable));
        assertEquals(partialMap, partialMap.withAllKeyValues(emptyIterable));
        assertEquals(partialMap, partialMap.withAllKeyValues(partialIterable));
        assertEquals(completeMap, partialMap.withAllKeyValues(completeIterable));
        assertEquals(completeMap, completeMap.withAllKeyValues(emptyIterable));
        assertEquals(completeMap, completeMap.withAllKeyValues(partialIterable));
        assertEquals(completeMap, completeMap.withAllKeyValues(completeIterable));
    }

    @Override
    @Test
    public void get()
    {
        super.get();

        assertEquals("zero", this.map.put(0L, "one"));
        assertEquals("one", this.map.get(0L));

        assertNull(this.map.put(5L, "five"));
        assertEquals("five", this.map.get(5L));

        assertNull(this.map.put(35L, "thirtyFive"));
        assertEquals("thirtyFive", this.map.get(35L));

        assertNull(this.map.put(6L, null));
        assertNull(this.map.get(6L));

        assertNull(this.map.put(36L, null));
        assertNull(this.map.get(36L));
    }

    @Override
    @Test
    public void getIfAbsent()
    {
        super.getIfAbsent();

        Function0<String> ifAbsent = () -> "ifAbsent";

        assertEquals("zero", this.map.put(0L, "one"));
        assertEquals("one", this.map.getIfAbsent(0L, ifAbsent));

        assertNull(this.map.put(5L, "five"));
        assertEquals("five", this.map.getIfAbsent(5L, ifAbsent));

        assertNull(this.map.put(35L, "thirtyFive"));
        assertEquals("thirtyFive", this.map.getIfAbsent(35L, ifAbsent));

        assertNull(this.map.put(6L, null));
        assertNull(this.map.getIfAbsent(6L, ifAbsent));

        assertNull(this.map.put(36L, null));
        assertNull(this.map.getIfAbsent(36L, ifAbsent));
    }

    @Override
    @Test
    public void containsKey()
    {
        super.containsKey();

        assertEquals("zero", this.map.removeKey(0L));
        assertFalse(this.map.containsKey(0L));
        assertEquals("thirtyOne", this.map.removeKey(31L));
        assertFalse(this.map.containsKey(31L));
        assertEquals("thirtyTwo", this.map.removeKey(32L));
        assertFalse(this.map.containsKey(32L));
    }

    @Override
    @Test
    public void containsValue()
    {
        super.containsValue();

        assertNull(this.map.put(5L, null));
        assertTrue(this.map.containsValue(null));

        assertNull(this.map.removeKey(5L));
        assertNull(this.map.put(35L, null));
        assertTrue(this.map.containsValue(null));
    }

    @Override
    @Test
    public void size()
    {
        super.size();
        assertEquals(0, this.getEmptyMap().size());
        assertEquals(1, this.getEmptyMap().withKeyValue(0L, "zero").size());
        assertEquals(1, this.getEmptyMap().withKeyValue(1L, "one").size());

        MutableLongObjectMap<String> hashMap1 = this.newWithKeysValues(1L, "one", 0L, "zero");
        assertEquals(2, hashMap1.size());
        hashMap1.removeKey(1L);
        assertEquals(1, hashMap1.size());
        hashMap1.removeKey(0L);
        assertEquals(0, hashMap1.size());

        MutableLongObjectMap<String> hashMap = this.newWithKeysValues(6L, "six", 5L, "five");
        hashMap.removeKey(5L);
        assertEquals(1, hashMap.size());
    }

    @Override
    @Test
    public void contains()
    {
        super.contains();
        assertNull(this.map.put(1L, null));
        assertTrue(this.map.contains(null));

        assertNull(this.map.removeKey(5L));
        assertNull(this.map.put(35L, null));
        assertTrue(this.map.contains(null));
    }

    @Test
    public void withKeysValues()
    {
        MutableLongObjectMap<String> emptyMap = this.getEmptyMap();
        MutableLongObjectMap<String> hashMap = emptyMap.withKeyValue(1L, "one");
        assertEquals(LongObjectHashMap.newWithKeysValues(1L, "one"), hashMap);
        assertSame(emptyMap, hashMap);
    }

    @Override
    @Test
    public void iterator()
    {
        super.iterator();

        MutableLongObjectMap<String> map1 = this.newWithKeysValues(0L, "zero", 1L, "one");
        Iterator<String> iterator1 = map1.iterator();
        assertThrows(IllegalStateException.class, iterator1::remove);
        iterator1.next();
        iterator1.remove();
        assertTrue(LongObjectHashMap.newWithKeysValues(0L, "zero").equals(map1)
                || LongObjectHashMap.newWithKeysValues(1L, "one").equals(map1), map1.toString());
        iterator1.next();
        iterator1.remove();
        assertEquals(LongObjectHashMap.newMap(), map1);
        assertThrows(IllegalStateException.class, iterator1::remove);

        MutableLongObjectMap<String> map2 = this.newWithKeysValues(0L, "zero", 9L, "nine");
        Iterator<String> iterator2 = map2.iterator();
        assertThrows(IllegalStateException.class, iterator2::remove);
        iterator2.next();
        iterator2.remove();
        assertTrue(LongObjectHashMap.newWithKeysValues(0L, "zero").equals(map2)
                || LongObjectHashMap.newWithKeysValues(9L, "nine").equals(map2), map2.toString());
        iterator2.next();
        iterator2.remove();
        assertEquals(LongObjectHashMap.newMap(), map2);

        MutableLongObjectMap<String> map3 = this.newWithKeysValues(8L, "eight", 9L, "nine");
        Iterator<String> iterator3 = map3.iterator();
        assertThrows(IllegalStateException.class, iterator3::remove);
        iterator3.next();
        iterator3.remove();
        assertTrue(LongObjectHashMap.newWithKeysValues(8L, "eight").equals(map3)
                || LongObjectHashMap.newWithKeysValues(9L, "nine").equals(map3), map3.toString());
        iterator3.next();
        iterator3.remove();
        assertEquals(LongObjectHashMap.newMap(), map3);
    }

    @Test
    public void asUnmodifiable()
    {
        Verify.assertInstanceOf(UnmodifiableLongObjectMap.class, this.map.asUnmodifiable());
        assertEquals(new UnmodifiableLongObjectMap<>(this.map), this.map.asUnmodifiable());
    }

    @Test
    public void asSynchronized()
    {
        Verify.assertInstanceOf(SynchronizedLongObjectMap.class, this.map.asSynchronized());
        assertEquals(new SynchronizedLongObjectMap<>(this.map), this.map.asSynchronized());
    }

    @Test
    public void flipUniqueValues()
    {
        MutableLongObjectMap<String> map = this.newWithKeysValues(1L, "2", 2L, "3");
        assertEquals(
                ObjectLongHashMap.newWithKeysValues("2", 1L, "3", 2L),
                map.flipUniqueValues());
        assertThrows(
                IllegalStateException.class,
                () -> this.newWithKeysValues(1L, "1", 2L, "1").flipUniqueValues());
    }
}
