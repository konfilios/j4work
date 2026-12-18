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
import org.eclipse.collections.api.block.function.primitive.IntToObjectFunction;
import org.eclipse.collections.api.map.primitive.MutableIntObjectMap;
import org.eclipse.collections.api.set.primitive.IntSet;
import org.eclipse.collections.api.tuple.primitive.IntObjectPair;
import org.eclipse.collections.impl.block.factory.Functions0;
import org.eclipse.collections.impl.block.factory.StringFunctions;
import org.eclipse.collections.impl.block.function.AddFunction;
import org.eclipse.collections.impl.factory.Iterables;
import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;
import org.eclipse.collections.impl.map.primitive.AbstractIntObjectMapTestCase;
import org.eclipse.collections.impl.set.mutable.primitive.IntHashSet;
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
public abstract class AbstractMutableIntObjectMapTestCase extends AbstractIntObjectMapTestCase
{
    private final MutableIntObjectMap<String> map = this.classUnderTest();

    @Override
    protected abstract MutableIntObjectMap<String> classUnderTest();

    @Override
    protected abstract <T> MutableIntObjectMap<T> newWithKeysValues(int key1, T value1);

    @Override
    protected abstract <T> MutableIntObjectMap<T> newWithKeysValues(int key1, T value1, int key2, T value2);

    @Override
    protected abstract <T> MutableIntObjectMap<T> newWithKeysValues(int key1, T value1, int key2, T value2, int key3, T value3);

    @Override
    protected abstract <T> MutableIntObjectMap<T> getEmptyMap();

    protected static IntArrayList generateCollisions()
    {
        IntArrayList collisions = new IntArrayList();
        IntObjectHashMap<?> hashMap = new IntObjectHashMap<>();
        for (int i = 2; collisions.size() <= 10; i++)
        {
            if (hashMap.spreadAndMask(i) == hashMap.spreadAndMask(2))
            {
                collisions.add(i);
            }
        }
        return collisions;
    }

    @Test
    public void clear()
    {
        MutableIntObjectMap<Object> hashMap = this.getEmptyMap();
        hashMap.put(0, new Object());
        hashMap.clear();
        assertEquals(new IntObjectHashMap<>(), hashMap);

        hashMap.put(1, new Object());
        hashMap.clear();
        assertEquals(new IntObjectHashMap<>(), hashMap);

        hashMap.put(33, new Object());
        hashMap.clear();
        assertEquals(new IntObjectHashMap<>(), hashMap);
    }

    @Test
    public void removeKey()
    {
        assertNull(this.map.removeKey(5));
        assertNull(this.map.removeKey(50));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "zero", 31, "thirtyOne", 32, "thirtyTwo"), this.map);
        assertEquals("zero", this.map.removeKey(0));
        assertEquals(IntObjectHashMap.newWithKeysValues(31, "thirtyOne", 32, "thirtyTwo"), this.map);
        assertEquals("thirtyOne", this.map.removeKey(31));
        assertEquals(IntObjectHashMap.newWithKeysValues(32, "thirtyTwo"), this.map);
        assertEquals("thirtyTwo", this.map.removeKey(32));
        assertEquals(new IntObjectHashMap<String>(), this.map);
        assertNull(this.map.removeKey(0));
        assertNull(this.map.removeKey(1));
        assertNull(this.map.removeKey(31));
        assertNull(this.map.removeKey(32));
        assertEquals(new IntObjectHashMap<String>(), this.map);
        assertTrue(this.map.isEmpty());

        assertNull(this.map.put(1, null));
        assertTrue(this.map.containsValue(null));
        assertNull(this.map.removeKey(1));
        assertFalse(this.map.containsValue(null));

        assertNull(this.map.put(0, null));
        assertTrue(this.map.containsValue(null));
        assertNull(this.map.removeKey(0));
        assertFalse(this.map.containsValue(null));

        assertNull(this.map.put(35, null));
        assertTrue(this.map.containsValue(null));
        assertNull(this.map.removeKey(35));
        assertFalse(this.map.containsValue(null));

        assertNull(this.map.put(AbstractMutableIntObjectMapTestCase.generateCollisions().getFirst(), "collision1"));
        assertNull(this.map.put(AbstractMutableIntObjectMapTestCase.generateCollisions().get(1), "collision2"));
        assertEquals("collision2", this.map.removeKey(AbstractMutableIntObjectMapTestCase.generateCollisions().get(1)));
        assertEquals("collision1", this.map.removeKey(AbstractMutableIntObjectMapTestCase.generateCollisions().getFirst()));

        MutableIntObjectMap<String> map1 = this.newWithKeysValues(0, "zero", 1, "one");
        assertEquals("zero", map1.removeKey(0));
        assertEquals(IntObjectHashMap.newWithKeysValues(1, "one"), map1);
        assertEquals("one", map1.removeKey(1));
        assertEquals(IntObjectHashMap.newMap(), map1);
    }

    @Test
    public void remove()
    {
        assertNull(this.map.remove(5));
        assertNull(this.map.remove(50));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "zero", 31, "thirtyOne", 32, "thirtyTwo"), this.map);
        assertEquals("zero", this.map.remove(0));
        assertEquals(IntObjectHashMap.newWithKeysValues(31, "thirtyOne", 32, "thirtyTwo"), this.map);
        assertEquals("thirtyOne", this.map.remove(31));
        assertEquals(IntObjectHashMap.newWithKeysValues(32, "thirtyTwo"), this.map);
        assertEquals("thirtyTwo", this.map.remove(32));
        assertEquals(new IntObjectHashMap<String>(), this.map);
        assertNull(this.map.remove(0));
        assertNull(this.map.remove(1));
        assertNull(this.map.remove(31));
        assertNull(this.map.remove(32));
        assertEquals(new IntObjectHashMap<String>(), this.map);
        assertTrue(this.map.isEmpty());

        assertNull(this.map.put(1, null));
        assertTrue(this.map.containsValue(null));
        assertNull(this.map.remove(1));
        assertFalse(this.map.containsValue(null));

        assertNull(this.map.put(0, null));
        assertTrue(this.map.containsValue(null));
        assertNull(this.map.remove(0));
        assertFalse(this.map.containsValue(null));

        assertNull(this.map.put(35, null));
        assertTrue(this.map.containsValue(null));
        assertNull(this.map.remove(35));
        assertFalse(this.map.containsValue(null));

        assertNull(this.map.put(AbstractMutableIntObjectMapTestCase.generateCollisions().getFirst(), "collision1"));
        assertNull(this.map.put(AbstractMutableIntObjectMapTestCase.generateCollisions().get(1), "collision2"));
        assertEquals("collision2", this.map.remove(AbstractMutableIntObjectMapTestCase.generateCollisions().get(1)));
        assertEquals("collision1", this.map.remove(AbstractMutableIntObjectMapTestCase.generateCollisions().getFirst()));

        MutableIntObjectMap<String> map1 = this.newWithKeysValues(0, "zero", 1, "one");
        assertEquals("zero", map1.remove(0));
        assertEquals(IntObjectHashMap.newWithKeysValues(1, "one"), map1);
        assertEquals("one", map1.remove(1));
        assertEquals(IntObjectHashMap.newMap(), map1);
    }

    @Test
    public void put()
    {
        assertEquals("zero", this.map.put(0, "one"));
        assertEquals("thirtyOne", this.map.put(31, "thirtyTwo"));
        assertEquals("thirtyTwo", this.map.put(32, "thirtyThree"));
        IntObjectHashMap<String> expected = IntObjectHashMap.newWithKeysValues(0, "one", 31, "thirtyTwo", 32, "thirtyThree");
        assertEquals(expected, this.map);

        assertNull(this.map.put(1, "two"));
        assertEquals("two", this.map.put(1, "two"));
        expected.put(1, "two");
        assertEquals(expected, this.map);

        assertNull(this.map.put(33, "thirtyFour"));
        expected.put(33, "thirtyFour");
        assertEquals(expected, this.map);

        assertNull(this.map.put(30, "thirtyOne"));
        expected.put(30, "thirtyOne");
        assertEquals(expected, this.map);

        assertNull(this.map.put(5, null));
        expected.put(5, null);
        assertEquals(expected, this.map);

        assertNull(this.map.put(50, null));
        expected.put(50, null);
        assertEquals(expected, this.map);

        MutableIntObjectMap<String> emptyMap = IntObjectHashMap.newMap();
        assertNull(emptyMap.put(0, "zero"));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "zero"), emptyMap);
        MutableIntObjectMap<String> emptyMap1 = IntObjectHashMap.newMap();
        assertNull(emptyMap1.put(1, "one"));
        assertEquals(IntObjectHashMap.newWithKeysValues(1, "one"), emptyMap1);
        assertNull(emptyMap1.put(0, "zero"));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "zero", 1, "one"), emptyMap1);
    }

    @Test
    public void putPair()
    {
        assertEquals("zero", this.map.putPair(PrimitiveTuples.pair(0, "one")));
        assertEquals("thirtyOne", this.map.putPair(PrimitiveTuples.pair(31, "thirtyTwo")));
        assertEquals("thirtyTwo", this.map.putPair(PrimitiveTuples.pair(32, "thirtyThree")));
        IntObjectHashMap<String> expected = IntObjectHashMap.newWithKeysValues(0, "one", 31, "thirtyTwo", 32, "thirtyThree");
        assertEquals(expected, this.map);

        assertNull(this.map.putPair(PrimitiveTuples.pair(1, "two")));
        assertEquals("two", this.map.putPair(PrimitiveTuples.pair(1, "two")));
        expected.put(1, "two");
        assertEquals(expected, this.map);

        assertNull(this.map.putPair(PrimitiveTuples.pair(33, "thirtyFour")));
        expected.put(33, "thirtyFour");
        assertEquals(expected, this.map);

        assertNull(this.map.putPair(PrimitiveTuples.pair(30, "thirtyOne")));
        expected.put(30, "thirtyOne");
        assertEquals(expected, this.map);

        assertNull(this.map.putPair(PrimitiveTuples.pair(5, null)));
        expected.put(5, null);
        assertEquals(expected, this.map);

        assertNull(this.map.putPair(PrimitiveTuples.pair(50, null)));
        expected.put(50, null);
        assertEquals(expected, this.map);

        MutableIntObjectMap<String> emptyMap = IntObjectHashMap.newMap();
        assertNull(emptyMap.putPair(PrimitiveTuples.pair(0, "zero")));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "zero"), emptyMap);
        MutableIntObjectMap<String> emptyMap1 = IntObjectHashMap.newMap();
        assertNull(emptyMap1.putPair(PrimitiveTuples.pair(1, "one")));
        assertEquals(IntObjectHashMap.newWithKeysValues(1, "one"), emptyMap1);
        assertNull(emptyMap1.putPair(PrimitiveTuples.pair(0, "zero")));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "zero", 1, "one"), emptyMap1);
    }

    @Test
    public void putDuplicateWithRemovedSlot()
    {
        int collision1 = AbstractMutableIntObjectMapTestCase.generateCollisions().getFirst();
        int collision2 = AbstractMutableIntObjectMapTestCase.generateCollisions().get(1);
        int collision3 = AbstractMutableIntObjectMapTestCase.generateCollisions().get(2);
        int collision4 = AbstractMutableIntObjectMapTestCase.generateCollisions().get(3);

        MutableIntObjectMap<String> hashMap = IntObjectHashMap.newMap();
        assertNull(hashMap.put(collision1, "collision1"));
        assertNull(hashMap.put(collision2, "collision2"));
        assertNull(hashMap.put(collision3, "collision3"));
        assertEquals("collision2", hashMap.removeKey(collision2));
        assertNull(hashMap.put(collision4, "collision4"));
        assertEquals(IntObjectHashMap.newWithKeysValues(collision1, "collision1", collision3, "collision3", collision4, "collision4"), hashMap);

        MutableIntObjectMap<String> hashMap1 = IntObjectHashMap.newMap();
        assertNull(hashMap1.put(collision1, "collision1"));
        assertNull(hashMap1.put(collision2, "collision2"));
        assertNull(hashMap1.put(collision3, "collision3"));
        assertEquals("collision1", hashMap1.removeKey(collision1));
        assertNull(hashMap1.put(collision4, "collision4"));
        assertEquals(IntObjectHashMap.newWithKeysValues(collision2, "collision2", collision3, "collision3", collision4, "collision4"), hashMap1);

        MutableIntObjectMap<String> hashMap2 = IntObjectHashMap.newMap();
        assertNull(hashMap2.put(collision1, "collision1"));
        assertNull(hashMap2.put(collision2, "collision2"));
        assertNull(hashMap2.put(collision3, "collision3"));
        assertEquals("collision3", hashMap2.removeKey(collision3));
        assertNull(hashMap2.put(collision4, "collision4"));
        assertEquals(IntObjectHashMap.newWithKeysValues(collision1, "collision1", collision2, "collision2", collision4, "collision4"), hashMap2);
    }

    @Test
    public void putAll()
    {
        MutableIntObjectMap<String> hashMap = this.getEmptyMap();
        MutableIntObjectMap<String> copyMap = IntObjectHashMap.newMap();

        for (int i = 1; i < 10; i++)
        {
            assertFalse(copyMap.containsKey(i));
            copyMap.put(i, String.valueOf(i));
        }

        assertEquals(9, copyMap.size());
        assertEquals(0, hashMap.size());

        hashMap.putAll(copyMap);
        assertEquals(9, hashMap.size());

        for (int i = 1; i < 10; i++)
        {
            assertTrue(hashMap.containsKey(i));
        }

        assertEquals(hashMap, copyMap);
    }

    @Test
    public void getIfAbsentPut_Value()
    {
        assertEquals("zero", this.map.getIfAbsentPut(0, "zeroValue"));
        MutableIntObjectMap<String> expected = IntObjectHashMap.newWithKeysValues(0, "zero", 31, "thirtyOne", 32, "thirtyTwo");
        assertEquals(expected, this.map);

        assertEquals("oneValue", this.map.getIfAbsentPut(1, "oneValue"));
        expected.put(1, "oneValue");
        assertEquals(expected, this.map);

        assertNull(this.map.getIfAbsentPut(2, () -> null));
        expected.put(2, null);
        assertEquals(expected, this.map);

        assertEquals("thirtyTwo", this.map.getIfAbsentPut(32, "thirtyTwoValue"));
        assertEquals(expected, this.map);

        assertEquals("thirtyThreeValue", this.map.getIfAbsentPut(33, "thirtyThreeValue"));
        expected.put(33, "thirtyThreeValue");
        assertEquals(expected, this.map);

        assertNull(this.map.getIfAbsentPut(34, () -> null));
        expected.put(34, null);
        assertEquals(expected, this.map);

        MutableIntObjectMap<String> emptyMap = IntObjectHashMap.newMap();
        assertEquals("zeroValue", emptyMap.getIfAbsentPut(0, "zeroValue"));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "zeroValue"), emptyMap);

        assertEquals("oneValue", emptyMap.getIfAbsentPut(1, "oneValue"));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "zeroValue", 1, "oneValue"), emptyMap);

        assertEquals("oneValue", emptyMap.getIfAbsentPut(1, "twoValue"));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "zeroValue", 1, "oneValue"), emptyMap);
        assertEquals("zeroValue", emptyMap.removeKey(0));
        assertEquals(IntObjectHashMap.newWithKeysValues(1, "oneValue"), emptyMap);
        assertEquals("zeroValue", emptyMap.getIfAbsentPut(0, "zeroValue"));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "zeroValue", 1, "oneValue"), emptyMap);

        MutableIntObjectMap<String> emptyMap1 = IntObjectHashMap.newMap();
        assertEquals("oneValue", emptyMap1.getIfAbsentPut(1, "oneValue"));
        assertEquals(IntObjectHashMap.newWithKeysValues(1, "oneValue"), emptyMap1);
    }

    @Test
    public void getIfAbsentPut_Function()
    {
        assertEquals("zero", this.map.getIfAbsentPut(0, () -> "zeroValue"));
        MutableIntObjectMap<String> expected = IntObjectHashMap.newWithKeysValues(0, "zero", 31, "thirtyOne", 32, "thirtyTwo");
        assertEquals(expected, this.map);

        assertEquals("oneValue", this.map.getIfAbsentPut(1, () -> "oneValue"));
        expected.put(1, "oneValue");
        assertEquals(expected, this.map);

        assertNull(this.map.getIfAbsentPut(2, () -> null));
        expected.put(2, null);
        assertEquals(expected, this.map);

        assertEquals("thirtyTwo", this.map.getIfAbsentPut(32, () -> "thirtyTwoValue"));
        assertEquals(expected, this.map);

        assertEquals("thirtyThreeValue", this.map.getIfAbsentPut(33, () -> "thirtyThreeValue"));
        expected.put(33, "thirtyThreeValue");
        assertEquals(expected, this.map);

        assertNull(this.map.getIfAbsentPut(34, () -> null));
        expected.put(34, null);
        assertEquals(expected, this.map);

        MutableIntObjectMap<String> emptyMap = IntObjectHashMap.newMap();
        assertEquals("zeroValue", emptyMap.getIfAbsentPut(0, () -> "zeroValue"));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "zeroValue"), emptyMap);

        assertEquals("oneValue", emptyMap.getIfAbsentPut(1, () -> "oneValue"));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "zeroValue", 1, "oneValue"), emptyMap);

        assertEquals("oneValue", emptyMap.getIfAbsentPut(1, () -> "twoValue"));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "zeroValue", 1, "oneValue"), emptyMap);
        assertEquals("zeroValue", emptyMap.removeKey(0));
        assertEquals(IntObjectHashMap.newWithKeysValues(1, "oneValue"), emptyMap);
        assertEquals("zeroValue", emptyMap.getIfAbsentPut(0, () -> "zeroValue"));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "zeroValue", 1, "oneValue"), emptyMap);

        MutableIntObjectMap<String> emptyMap1 = IntObjectHashMap.newMap();
        assertEquals("oneValue", emptyMap1.getIfAbsentPut(1, () -> "oneValue"));
        assertEquals(IntObjectHashMap.newWithKeysValues(1, "oneValue"), emptyMap1);
    }

    @Test
    public void getIfAbsentPutWith()
    {
        Function<String, String> toUpperCase = StringFunctions.toUpperCase();
        assertEquals("zero", this.map.getIfAbsentPutWith(0, toUpperCase, "zeroValue"));
        IntObjectHashMap<String> expected = IntObjectHashMap.newWithKeysValues(0, "zero", 31, "thirtyOne", 32, "thirtyTwo");
        assertEquals(expected, this.map);

        assertEquals("ONEVALUE", this.map.getIfAbsentPutWith(1, toUpperCase, "oneValue"));
        expected.put(1, "ONEVALUE");
        assertEquals(expected, this.map);

        assertNull(this.map.getIfAbsentPutWith(2, string -> null, ""));
        expected.put(2, null);
        assertEquals(expected, this.map);

        assertEquals("thirtyTwo", this.map.getIfAbsentPutWith(32, toUpperCase, "thirtyTwoValue"));
        assertEquals(expected, this.map);

        assertEquals("THIRTYTHREEVALUE", this.map.getIfAbsentPutWith(33, toUpperCase, "thirtyThreeValue"));
        expected.put(33, "THIRTYTHREEVALUE");
        assertEquals(expected, this.map);

        assertNull(this.map.getIfAbsentPutWith(34, string -> null, ""));
        expected.put(34, null);
        assertEquals(expected, this.map);

        MutableIntObjectMap<String> emptyMap = IntObjectHashMap.newMap();
        assertEquals("ZEROVALUE", emptyMap.getIfAbsentPutWith(0, toUpperCase, "zeroValue"));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "ZEROVALUE"), emptyMap);

        assertEquals("ONEVALUE", emptyMap.getIfAbsentPutWith(1, toUpperCase, "oneValue"));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "ZEROVALUE", 1, "ONEVALUE"), emptyMap);

        assertEquals("ONEVALUE", emptyMap.getIfAbsentPutWith(1, toUpperCase, "twoValue"));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "ZEROVALUE", 1, "ONEVALUE"), emptyMap);

        assertEquals("ZEROVALUE", emptyMap.removeKey(0));
        assertEquals(IntObjectHashMap.newWithKeysValues(1, "ONEVALUE"), emptyMap);

        assertEquals("ZEROVALUE", emptyMap.getIfAbsentPutWith(0, toUpperCase, "zeroValue"));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "ZEROVALUE", 1, "ONEVALUE"), emptyMap);

        MutableIntObjectMap<String> emptyMap1 = IntObjectHashMap.newMap();
        assertEquals("ONEVALUE", emptyMap1.getIfAbsentPutWith(1, toUpperCase, "oneValue"));
        assertEquals(IntObjectHashMap.newWithKeysValues(1, "ONEVALUE"), emptyMap1);
    }

    @Test
    public void getIfAbsentPutWithKey()
    {
        IntToObjectFunction<String> toString = String::valueOf;

        assertEquals("zero", this.map.getIfAbsentPutWithKey(0, toString));
        IntObjectHashMap<String> expected = IntObjectHashMap.newWithKeysValues(0, "zero", 31, "thirtyOne", 32, "thirtyTwo");
        assertEquals(expected, this.map);

        assertEquals("1", this.map.getIfAbsentPutWithKey(1, toString));
        expected.put(1, "1");
        assertEquals(expected, this.map);

        assertNull(this.map.getIfAbsentPutWithKey(2, (int intParameter) -> null));
        expected.put(2, null);
        assertEquals(expected, this.map);

        assertEquals("thirtyTwo", this.map.getIfAbsentPutWithKey(32, toString));
        assertEquals(expected, this.map);

        assertEquals("33", this.map.getIfAbsentPutWithKey(33, toString));
        expected.put(33, "33");
        assertEquals(expected, this.map);

        assertNull(this.map.getIfAbsentPutWithKey(34, (int intParameter) -> null));
        expected.put(34, null);
        assertEquals(expected, this.map);

        MutableIntObjectMap<String> emptyMap = IntObjectHashMap.newMap();
        assertEquals("0", emptyMap.getIfAbsentPutWithKey(0, toString));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "0"), emptyMap);

        assertEquals("1", emptyMap.getIfAbsentPutWithKey(1, toString));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "0", 1, "1"), emptyMap);

        assertEquals("1", emptyMap.getIfAbsentPutWithKey(1, toString));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "0", 1, "1"), emptyMap);

        assertEquals("0", emptyMap.removeKey(0));
        assertEquals(IntObjectHashMap.newWithKeysValues(1, "1"), emptyMap);
        assertEquals("0", emptyMap.getIfAbsentPutWithKey(0, toString));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "0", 1, "1"), emptyMap);

        MutableIntObjectMap<String> emptyMap1 = IntObjectHashMap.newMap();
        assertEquals("1", emptyMap1.getIfAbsentPutWithKey(1, toString));
        assertEquals(IntObjectHashMap.newWithKeysValues(1, "1"), emptyMap1);
    }

    @Test
    public void removeIf()
    {
        this.map.removeIf((k, v) -> true);
        assertTrue(this.map.isEmpty());

        MutableIntObjectMap<String> testMap = this.classUnderTest();
        testMap.put(1, "one");
        testMap.removeIf((k, v) -> true);
        assertTrue(testMap.isEmpty());

        testMap = this.classUnderTest();
        testMap.put(1, "one");
        testMap.removeIf((k, v) -> k % 2 == 0);
        assertEquals(2, testMap.size());
    }

    @Test
    public void updateValue()
    {
        Function<Integer, Integer> incrementFunction = integer -> integer + 1;
        Function0<Integer> zeroFactory = Functions0.value(0);

        MutableIntObjectMap<Integer> map1 = this.getEmptyMap();
        assertEquals(Integer.valueOf(1), map1.updateValue(0, zeroFactory, incrementFunction));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, 1), map1);
        assertEquals(Integer.valueOf(2), map1.updateValue(0, zeroFactory, incrementFunction));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, 2), map1);
        assertEquals(Integer.valueOf(1), map1.updateValue(1, zeroFactory, incrementFunction));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, 2, 1, 1), map1);
        assertEquals(Integer.valueOf(2), map1.updateValue(1, zeroFactory, incrementFunction));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, 2, 1, 2), map1);

        MutableIntObjectMap<Integer> map2 = this.getEmptyMap();
        assertEquals(Integer.valueOf(1), map2.updateValue(1, zeroFactory, incrementFunction));
        assertEquals(IntObjectHashMap.newWithKeysValues(1, 1), map2);
        assertEquals(Integer.valueOf(2), map2.updateValue(1, zeroFactory, incrementFunction));
        assertEquals(IntObjectHashMap.newWithKeysValues(1, 2), map2);
        assertEquals(Integer.valueOf(1), map2.updateValue(0, zeroFactory, incrementFunction));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, 1, 1, 2), map2);
        assertEquals(Integer.valueOf(2), map2.updateValue(0, zeroFactory, incrementFunction));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, 2, 1, 2), map2);

        MutableIntObjectMap<Integer> map3 = this.getEmptyMap();
        assertEquals(Integer.valueOf(1), map3.updateValue(33, zeroFactory, incrementFunction));
        assertEquals(IntObjectHashMap.newWithKeysValues(33, 1), map3);
        assertEquals(Integer.valueOf(2), map3.updateValue(33, zeroFactory, incrementFunction));
        assertEquals(IntObjectHashMap.newWithKeysValues(33, 2), map3);
    }

    @Test
    public void updateValueWith()
    {
        Function2<Integer, Integer, Integer> incrementFunction = AddFunction.INTEGER;
        Function0<Integer> zeroFactory = Functions0.value(0);

        MutableIntObjectMap<Integer> map1 = this.getEmptyMap();
        assertEquals(Integer.valueOf(1), map1.updateValueWith(0, zeroFactory, incrementFunction, 1));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, 1), map1);
        assertEquals(Integer.valueOf(2), map1.updateValueWith(0, zeroFactory, incrementFunction, 1));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, 2), map1);
        assertEquals(Integer.valueOf(1), map1.updateValueWith(1, zeroFactory, incrementFunction, 1));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, 2, 1, 1), map1);
        assertEquals(Integer.valueOf(2), map1.updateValueWith(1, zeroFactory, incrementFunction, 1));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, 2, 1, 2), map1);

        MutableIntObjectMap<Integer> map2 = this.getEmptyMap();
        assertEquals(Integer.valueOf(1), map2.updateValueWith(1, zeroFactory, incrementFunction, 1));
        assertEquals(IntObjectHashMap.newWithKeysValues(1, 1), map2);
        assertEquals(Integer.valueOf(2), map2.updateValueWith(1, zeroFactory, incrementFunction, 1));
        assertEquals(IntObjectHashMap.newWithKeysValues(1, 2), map2);
        assertEquals(Integer.valueOf(1), map2.updateValueWith(0, zeroFactory, incrementFunction, 1));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, 1, 1, 2), map2);
        assertEquals(Integer.valueOf(2), map2.updateValueWith(0, zeroFactory, incrementFunction, 1));
        assertEquals(IntObjectHashMap.newWithKeysValues(0, 2, 1, 2), map2);

        MutableIntObjectMap<Integer> map3 = this.getEmptyMap();
        assertEquals(Integer.valueOf(1), map3.updateValueWith(33, zeroFactory, incrementFunction, 1));
        assertEquals(IntObjectHashMap.newWithKeysValues(33, 1), map3);
        assertEquals(Integer.valueOf(2), map3.updateValueWith(33, zeroFactory, incrementFunction, 1));
        assertEquals(IntObjectHashMap.newWithKeysValues(33, 2), map3);
    }

    @Test
    public void freeze()
    {
        MutableIntObjectMap<String> mutableIntObjectMap = this.classUnderTest();
        IntSet frozenSet = mutableIntObjectMap.keySet().freeze();
        IntSet frozenSetCopy = IntHashSet.newSetWith(mutableIntObjectMap.keySet().toArray());
        assertEquals(frozenSet, frozenSetCopy);
        assertEquals(frozenSetCopy, mutableIntObjectMap.keySet().freeze());
        for (int i = 0; i < 32; i++)
        {
            mutableIntObjectMap.put((int) i, "!");
            assertEquals(frozenSet, frozenSetCopy);
        }

        IntSet frozenSetForRemove = mutableIntObjectMap.keySet().freeze();
        IntSet frozenSetCopyForRemove = IntHashSet.newSetWith(mutableIntObjectMap.keySet().toArray());
        assertEquals(frozenSetForRemove, frozenSetCopyForRemove);
        assertEquals(frozenSetCopyForRemove, mutableIntObjectMap.keySet().freeze());
        for (int i = 0; i < 32; i++)
        {
            mutableIntObjectMap.remove((int) i);
            assertEquals(frozenSetForRemove, frozenSetCopyForRemove);
        }

        MutableIntObjectMap<String> mutableIntObjectMapForClear = this.classUnderTest();
        IntSet frozenSetForClear = mutableIntObjectMapForClear.keySet().freeze();
        IntSet frozenSetCopyForClear = IntHashSet.newSetWith(mutableIntObjectMapForClear.keySet().toArray());
        mutableIntObjectMapForClear.clear();
        assertEquals(frozenSetForClear, frozenSetCopyForClear);
    }

    @Test
    public void withoutKey()
    {
        MutableIntObjectMap<String> actual = this.map.withoutKey(55);
        assertSame(this.map, actual);
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "zero", 31, "thirtyOne", 32, "thirtyTwo"), actual);
        assertEquals(IntObjectHashMap.newWithKeysValues(31, "thirtyOne", 32, "thirtyTwo"), this.map.withoutKey(0));
        assertEquals(IntObjectHashMap.newWithKeysValues(32, "thirtyTwo"), this.map.withoutKey(31));
        assertEquals(IntObjectHashMap.newMap(), this.map.withoutKey(32));
        assertEquals(IntObjectHashMap.newMap(), this.map.withoutKey(1));
    }

    @Test
    public void withoutAllKeys()
    {
        MutableIntObjectMap<String> actual = this.map.withoutAllKeys(IntArrayList.newListWith(55, 1));
        assertSame(this.map, actual);
        assertEquals(IntObjectHashMap.newWithKeysValues(0, "zero", 31, "thirtyOne", 32, "thirtyTwo"), actual);
        assertEquals(IntObjectHashMap.newWithKeysValues(32, "thirtyTwo"), this.map.withoutAllKeys(IntArrayList.newListWith(0, 31)));
        assertEquals(IntObjectHashMap.newMap(), this.map.withoutAllKeys(IntArrayList.newListWith(31, 32)));
        assertEquals(IntObjectHashMap.newMap(), this.map.withoutAllKeys(IntArrayList.newListWith(1)));
    }

    @Test
    public void withAllKeyValues()
    {
        MutableIntObjectMap<String> emptyMap = this.getEmptyMap();
        MutableIntObjectMap<String> partialMap = this.newWithKeysValues(1, "one", 3, "three");
        MutableIntObjectMap<String> completeMap = this.newWithKeysValues(1, "one", 2, "two", 3, "three");
        Iterable<IntObjectPair<String>> emptyIterable = Iterables.iList();
        Iterable<IntObjectPair<String>> partialIterable = Iterables.iList(PrimitiveTuples.pair(1, "one"), PrimitiveTuples.pair(3, "three"));
        Iterable<IntObjectPair<String>> completeIterable = Iterables.iList(PrimitiveTuples.pair(1, "one"), PrimitiveTuples.pair(2, "two"), PrimitiveTuples.pair(3, "three"));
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

        assertEquals("zero", this.map.put(0, "one"));
        assertEquals("one", this.map.get(0));

        assertNull(this.map.put(5, "five"));
        assertEquals("five", this.map.get(5));

        assertNull(this.map.put(35, "thirtyFive"));
        assertEquals("thirtyFive", this.map.get(35));

        assertNull(this.map.put(6, null));
        assertNull(this.map.get(6));

        assertNull(this.map.put(36, null));
        assertNull(this.map.get(36));
    }

    @Override
    @Test
    public void getIfAbsent()
    {
        super.getIfAbsent();

        Function0<String> ifAbsent = () -> "ifAbsent";

        assertEquals("zero", this.map.put(0, "one"));
        assertEquals("one", this.map.getIfAbsent(0, ifAbsent));

        assertNull(this.map.put(5, "five"));
        assertEquals("five", this.map.getIfAbsent(5, ifAbsent));

        assertNull(this.map.put(35, "thirtyFive"));
        assertEquals("thirtyFive", this.map.getIfAbsent(35, ifAbsent));

        assertNull(this.map.put(6, null));
        assertNull(this.map.getIfAbsent(6, ifAbsent));

        assertNull(this.map.put(36, null));
        assertNull(this.map.getIfAbsent(36, ifAbsent));
    }

    @Override
    @Test
    public void containsKey()
    {
        super.containsKey();

        assertEquals("zero", this.map.removeKey(0));
        assertFalse(this.map.containsKey(0));
        assertEquals("thirtyOne", this.map.removeKey(31));
        assertFalse(this.map.containsKey(31));
        assertEquals("thirtyTwo", this.map.removeKey(32));
        assertFalse(this.map.containsKey(32));
    }

    @Override
    @Test
    public void containsValue()
    {
        super.containsValue();

        assertNull(this.map.put(5, null));
        assertTrue(this.map.containsValue(null));

        assertNull(this.map.removeKey(5));
        assertNull(this.map.put(35, null));
        assertTrue(this.map.containsValue(null));
    }

    @Override
    @Test
    public void size()
    {
        super.size();
        assertEquals(0, this.getEmptyMap().size());
        assertEquals(1, this.getEmptyMap().withKeyValue(0, "zero").size());
        assertEquals(1, this.getEmptyMap().withKeyValue(1, "one").size());

        MutableIntObjectMap<String> hashMap1 = this.newWithKeysValues(1, "one", 0, "zero");
        assertEquals(2, hashMap1.size());
        hashMap1.removeKey(1);
        assertEquals(1, hashMap1.size());
        hashMap1.removeKey(0);
        assertEquals(0, hashMap1.size());

        MutableIntObjectMap<String> hashMap = this.newWithKeysValues(6, "six", 5, "five");
        hashMap.removeKey(5);
        assertEquals(1, hashMap.size());
    }

    @Override
    @Test
    public void contains()
    {
        super.contains();
        assertNull(this.map.put(1, null));
        assertTrue(this.map.contains(null));

        assertNull(this.map.removeKey(5));
        assertNull(this.map.put(35, null));
        assertTrue(this.map.contains(null));
    }

    @Test
    public void withKeysValues()
    {
        MutableIntObjectMap<String> emptyMap = this.getEmptyMap();
        MutableIntObjectMap<String> hashMap = emptyMap.withKeyValue(1, "one");
        assertEquals(IntObjectHashMap.newWithKeysValues(1, "one"), hashMap);
        assertSame(emptyMap, hashMap);
    }

    @Override
    @Test
    public void iterator()
    {
        super.iterator();

        MutableIntObjectMap<String> map1 = this.newWithKeysValues(0, "zero", 1, "one");
        Iterator<String> iterator1 = map1.iterator();
        assertThrows(IllegalStateException.class, iterator1::remove);
        iterator1.next();
        iterator1.remove();
        assertTrue(IntObjectHashMap.newWithKeysValues(0, "zero").equals(map1)
                || IntObjectHashMap.newWithKeysValues(1, "one").equals(map1), map1.toString());
        iterator1.next();
        iterator1.remove();
        assertEquals(IntObjectHashMap.newMap(), map1);
        assertThrows(IllegalStateException.class, iterator1::remove);

        MutableIntObjectMap<String> map2 = this.newWithKeysValues(0, "zero", 9, "nine");
        Iterator<String> iterator2 = map2.iterator();
        assertThrows(IllegalStateException.class, iterator2::remove);
        iterator2.next();
        iterator2.remove();
        assertTrue(IntObjectHashMap.newWithKeysValues(0, "zero").equals(map2)
                || IntObjectHashMap.newWithKeysValues(9, "nine").equals(map2), map2.toString());
        iterator2.next();
        iterator2.remove();
        assertEquals(IntObjectHashMap.newMap(), map2);

        MutableIntObjectMap<String> map3 = this.newWithKeysValues(8, "eight", 9, "nine");
        Iterator<String> iterator3 = map3.iterator();
        assertThrows(IllegalStateException.class, iterator3::remove);
        iterator3.next();
        iterator3.remove();
        assertTrue(IntObjectHashMap.newWithKeysValues(8, "eight").equals(map3)
                || IntObjectHashMap.newWithKeysValues(9, "nine").equals(map3), map3.toString());
        iterator3.next();
        iterator3.remove();
        assertEquals(IntObjectHashMap.newMap(), map3);
    }

    @Test
    public void asUnmodifiable()
    {
        Verify.assertInstanceOf(UnmodifiableIntObjectMap.class, this.map.asUnmodifiable());
        assertEquals(new UnmodifiableIntObjectMap<>(this.map), this.map.asUnmodifiable());
    }

    @Test
    public void asSynchronized()
    {
        Verify.assertInstanceOf(SynchronizedIntObjectMap.class, this.map.asSynchronized());
        assertEquals(new SynchronizedIntObjectMap<>(this.map), this.map.asSynchronized());
    }

    @Test
    public void flipUniqueValues()
    {
        MutableIntObjectMap<String> map = this.newWithKeysValues(1, "2", 2, "3");
        assertEquals(
                ObjectIntHashMap.newWithKeysValues("2", 1, "3", 2),
                map.flipUniqueValues());
        assertThrows(
                IllegalStateException.class,
                () -> this.newWithKeysValues(1, "1", 2, "1").flipUniqueValues());
    }
}
