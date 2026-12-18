/*
 * Copyright (c) 2024 Goldman Sachs and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.impl.map.mutable.primitive;

import java.util.NoSuchElementException;

import org.eclipse.collections.api.block.function.primitive.IntToIntFunction;
import org.eclipse.collections.api.block.function.primitive.IntFunction;
import org.eclipse.collections.api.block.function.primitive.IntFunction0;
import org.eclipse.collections.api.iterator.MutableIntIterator;
import org.eclipse.collections.api.map.primitive.MutableIntIntMap;
import org.eclipse.collections.api.list.primitive.MutableLongList;
import org.eclipse.collections.api.set.primitive.IntSet;
import org.eclipse.collections.api.tuple.primitive.IntIntPair;
import org.eclipse.collections.impl.factory.Iterables;
import org.eclipse.collections.impl.factory.primitive.LongLists;
import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;
import org.eclipse.collections.impl.map.primitive.AbstractIntIntMapTestCase;
import org.eclipse.collections.impl.set.mutable.primitive.IntHashSet;
import org.eclipse.collections.impl.test.Verify;
import org.eclipse.collections.impl.test.SerializeTestHelper;
import org.eclipse.collections.impl.tuple.primitive.PrimitiveTuples;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * This file was automatically generated from template file abstractMutablePrimitivePrimitiveMapTestCase.stg.
 */
public abstract class AbstractMutableIntIntMapTestCase extends AbstractIntIntMapTestCase
{
    @Override
    protected abstract MutableIntIntMap classUnderTest();

    @Override
    protected abstract MutableIntIntMap newWithKeysValues(int key1, int value1);

    @Override
    protected abstract MutableIntIntMap newWithKeysValues(int key1, int value1, int key2, int value2);

    @Override
    protected abstract MutableIntIntMap newWithKeysValues(int key1, int value1, int key2, int value2, int key3, int value3);

    @Override
    protected abstract MutableIntIntMap newWithKeysValues(int key1, int value1, int key2, int value2, int key3, int value3, int key4, int value4);

    @Override
    protected abstract MutableIntIntMap getEmptyMap();

    @Override
    @Test
    public void get()
    {
        super.get();
        MutableIntIntMap map1 = this.classUnderTest();
        map1.put(0, 1);
        assertEquals(1, map1.get(0));

        map1.put(0, 0);
        assertEquals(0, map1.get(0));

        map1.put(5, 5);
        assertEquals(5, map1.get(5));

        map1.put(35, 35);
        assertEquals(35, map1.get(35));
    }

    @Override
    @Test
    public void getOrThrow()
    {
        super.getOrThrow();
        MutableIntIntMap map1 = this.classUnderTest();
        map1.removeKey(0);
        assertThrows(IllegalStateException.class, () -> map1.getOrThrow(0));
        map1.put(0, 1);
        assertEquals(1, map1.getOrThrow(0));

        map1.put(1, 1);
        assertEquals(1, map1.getOrThrow(1));

        map1.put(5, 5);
        assertEquals(5, map1.getOrThrow(5));

        map1.put(35, 35);
        assertEquals(35, map1.getOrThrow(35));
    }

    @Override
    @Test
    public void getIfAbsent()
    {
        super.getIfAbsent();
        MutableIntIntMap map1 = this.classUnderTest();
        map1.removeKey(0);
        assertEquals(5, map1.getIfAbsent(0, 5));

        assertEquals(6, map1.getIfAbsent(1, 6));
        assertEquals(6, map1.getIfAbsent(33, 6));

        map1.put(0, 1);
        assertEquals(1, map1.getIfAbsent(0, 5));

        map1.put(1, 1);
        assertEquals(1, map1.getIfAbsent(1, 5));

        map1.put(5, 5);
        assertEquals(5, map1.getIfAbsent(5, 6));

        map1.put(35, 35);
        assertEquals(35, map1.getIfAbsent(35, 5));
    }

    @Override
    @Test
    public void containsKey()
    {
        super.containsKey();
        MutableIntIntMap map1 = this.classUnderTest();
        map1.removeKey(0);
        assertFalse(map1.containsKey(0));
        assertEquals(0, map1.get(0));
        map1.removeKey(0);
        assertFalse(map1.containsKey(0));
        assertEquals(0, map1.get(0));

        map1.removeKey(1);
        assertFalse(map1.containsKey(1));
        assertEquals(0, map1.get(1));

        map1.removeKey(31);
        assertFalse(map1.containsKey(31));
        assertEquals(0, map1.get(31));

        map1.removeKey(32);
        assertFalse(map1.containsKey(32));
        assertEquals(0, map1.get(32));
    }

    @Override
    @Test
    public void containsValue()
    {
        super.containsValue();
        MutableIntIntMap map1 = this.classUnderTest();

        map1.put(35, 35);
        assertTrue(map1.containsValue(35));

        map1.removeKey(0);
        assertFalse(map1.containsValue(0));
    }

    @Override
    @Test
    public void contains()
    {
        super.contains();
        MutableIntIntMap map1 = this.classUnderTest();

        map1.put(35, 35);
        assertTrue(map1.contains(35));

        map1.removeKey(0);
        assertFalse(map1.contains(0));
    }

    @Override
    @Test
    public void size()
    {
        super.size();
        MutableIntIntMap hashMap1 = this.newWithKeysValues(1, 1, 0, 0);
        assertEquals(2, hashMap1.size());
        hashMap1.removeKey(1);
        assertEquals(1, hashMap1.size());
        hashMap1.removeKey(0);
        assertEquals(0, hashMap1.size());

        MutableIntIntMap hashMap = this.newWithKeysValues(6, 6, 5, 5);
        hashMap.removeKey(5);
        assertEquals(1, hashMap.size());
    }

    protected static IntArrayList generateCollisions()
    {
        IntArrayList collisions = new IntArrayList();
        IntIntHashMap hashMap = new IntIntHashMap();
        for (int each = 2; collisions.size() <= 10; each++)
        {
            if (hashMap.spreadAndMask(each) == hashMap.spreadAndMask(2))
            {
                collisions.add(each);
            }
        }
        return collisions;
    }

    @Test
    public void clear()
    {
        MutableIntIntMap map1 = this.classUnderTest();
        map1.clear();
        assertEquals(new IntIntHashMap(), map1);

        map1.put(1, 0);
        assertEquals(IntIntHashMap.newWithKeysValues(1, 0), map1);
        map1.clear();
        assertEquals(new IntIntHashMap(), map1);

        map1.put(33, 0);
        assertEquals(IntIntHashMap.newWithKeysValues(33, 0), map1);
        map1.clear();
        assertEquals(new IntIntHashMap(), map1);
    }

    @Test
    public void removeKey()
    {
        MutableIntIntMap map0 = this.newWithKeysValues(0, 0, 1, 1);
        map0.removeKey(1);
        assertEquals(IntIntHashMap.newWithKeysValues(0, 0), map0);
        map0.removeKey(0);
        assertEquals(new IntIntHashMap(), map0);

        MutableIntIntMap map1 = this.newWithKeysValues(0, 0, 1, 1);
        map1.removeKey(0);
        assertEquals(IntIntHashMap.newWithKeysValues(1, 1), map1);
        map1.removeKey(1);
        assertEquals(new IntIntHashMap(), map1);

        MutableIntIntMap map2 = this.classUnderTest();
        map2.removeKey(5);
        map2.removeKey(50);
        assertEquals(IntIntHashMap.newWithKeysValues(0, 0, 31, 31, 32, 32), map2);
        map2.removeKey(0);
        assertEquals(IntIntHashMap.newWithKeysValues(31, 31, 32, 32), map2);
        map2.removeKey(31);
        assertEquals(IntIntHashMap.newWithKeysValues(32, 32), map2);
        map2.removeKey(32);
        assertEquals(new IntIntHashMap(), map2);
        map2.removeKey(0);
        map2.removeKey(31);
        map2.removeKey(32);
        assertEquals(new IntIntHashMap(), map2);
        Verify.assertEmpty(map2);

        map2.put(AbstractMutableIntIntMapTestCase.generateCollisions().get(0), 1);
        map2.put(AbstractMutableIntIntMapTestCase.generateCollisions().get(1), 2);

        assertEquals(1, map2.get(AbstractMutableIntIntMapTestCase.generateCollisions().get(0)));
        map2.removeKey(AbstractMutableIntIntMapTestCase.generateCollisions().get(0));
        assertEquals(0, map2.get(AbstractMutableIntIntMapTestCase.generateCollisions().get(0)));

        assertEquals(2L, map2.get(AbstractMutableIntIntMapTestCase.generateCollisions().get(1)));
        map2.removeKey(AbstractMutableIntIntMapTestCase.generateCollisions().get(1));
        assertEquals(0L, map2.get(AbstractMutableIntIntMapTestCase.generateCollisions().get(1)));
    }

    @Test
    public void remove()
    {
        MutableIntIntMap map0 = this.newWithKeysValues(0, 0, 1, 1);
        map0.remove(1);
        assertEquals(IntIntHashMap.newWithKeysValues(0, 0), map0);
        map0.remove(0);
        assertEquals(new IntIntHashMap(), map0);

        MutableIntIntMap map1 = this.newWithKeysValues(0, 0, 1, 1);
        map1.remove(0);
        assertEquals(IntIntHashMap.newWithKeysValues(1, 1), map1);
        map1.remove(1);
        assertEquals(new IntIntHashMap(), map1);

        MutableIntIntMap map2 = this.classUnderTest();
        map2.remove(5);
        map2.remove(50);
        assertEquals(IntIntHashMap.newWithKeysValues(0, 0, 31, 31, 32, 32), map2);
        map2.remove(0);
        assertEquals(IntIntHashMap.newWithKeysValues(31, 31, 32, 32), map2);
        map2.remove(31);
        assertEquals(IntIntHashMap.newWithKeysValues(32, 32), map2);
        map2.remove(32);
        assertEquals(new IntIntHashMap(), map2);
        map2.remove(0);
        map2.remove(31);
        map2.remove(32);
        assertEquals(new IntIntHashMap(), map2);
        Verify.assertEmpty(map2);

        map2.put(AbstractMutableIntIntMapTestCase.generateCollisions().get(0), 1);
        map2.put(AbstractMutableIntIntMapTestCase.generateCollisions().get(1), 2);

        assertEquals(1, map2.get(AbstractMutableIntIntMapTestCase.generateCollisions().get(0)));
        map2.remove(AbstractMutableIntIntMapTestCase.generateCollisions().get(0));
        assertEquals(0, map2.get(AbstractMutableIntIntMapTestCase.generateCollisions().get(0)));

        assertEquals(2L, map2.get(AbstractMutableIntIntMapTestCase.generateCollisions().get(1)));
        map2.remove(AbstractMutableIntIntMapTestCase.generateCollisions().get(1));
        assertEquals(0L, map2.get(AbstractMutableIntIntMapTestCase.generateCollisions().get(1)));
    }

    @Test
    public void removeKeyIfAbsent()
    {
        MutableIntIntMap map0 = this.newWithKeysValues(0, 0, 1, 1);
        assertEquals(1, map0.removeKeyIfAbsent(1, 100));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 0), map0);
        assertEquals(0, map0.removeKeyIfAbsent(0, 100));
        assertEquals(new IntIntHashMap(), map0);
        assertEquals(100, map0.removeKeyIfAbsent(1, 100));
        assertEquals(100, map0.removeKeyIfAbsent(0, 100));

        MutableIntIntMap map1 = this.newWithKeysValues(0, 0, 1, 1);
        assertEquals(0, map1.removeKeyIfAbsent(0, 100));
        assertEquals(IntIntHashMap.newWithKeysValues(1, 1), map1);
        assertEquals(1, map1.removeKeyIfAbsent(1, 100));
        assertEquals(new IntIntHashMap(), map1);
        assertEquals(100, map1.removeKeyIfAbsent(0, 100));
        assertEquals(100, map1.removeKeyIfAbsent(1, 100));

        MutableIntIntMap map2 = this.classUnderTest();
        assertEquals(100, map2.removeKeyIfAbsent(5, 100));
        assertEquals(100, map2.removeKeyIfAbsent(50, 100));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 0, 31, 31, 32, 32), map2);
        assertEquals(0, map2.removeKeyIfAbsent(0, 100));
        assertEquals(IntIntHashMap.newWithKeysValues(31, 31, 32, 32), map2);
        assertEquals(31, map2.removeKeyIfAbsent(31, 100));
        assertEquals(IntIntHashMap.newWithKeysValues(32, 32), map2);
        assertEquals(32, map2.removeKeyIfAbsent(32, 100));
        assertEquals(new IntIntHashMap(), map2);
        assertEquals(100, map2.removeKeyIfAbsent(0, 100));
        assertEquals(100, map2.removeKeyIfAbsent(31, 100));
        assertEquals(100, map2.removeKeyIfAbsent(32, 100));
        assertEquals(new IntIntHashMap(), map2);
        Verify.assertEmpty(map2);

        map2.put(AbstractMutableIntIntMapTestCase.generateCollisions().get(0), 1);
        map2.put(AbstractMutableIntIntMapTestCase.generateCollisions().get(1), 2);

        assertEquals(1L, map2.get(AbstractMutableIntIntMapTestCase.generateCollisions().get(0)));
        assertEquals(1, map2.removeKeyIfAbsent(AbstractMutableIntIntMapTestCase.generateCollisions().get(0), 100));
        assertEquals(0L, map2.get(AbstractMutableIntIntMapTestCase.generateCollisions().get(0)));

        assertEquals(2L, map2.get(AbstractMutableIntIntMapTestCase.generateCollisions().get(1)));
        assertEquals(2, map2.removeKeyIfAbsent(AbstractMutableIntIntMapTestCase.generateCollisions().get(1), 100));
        assertEquals(0L, map2.get(AbstractMutableIntIntMapTestCase.generateCollisions().get(1)));
    }

    @Test
    public void put()
    {
        MutableIntIntMap map1 = this.classUnderTest();
        map1.put(0, 1);
        map1.put(31, 32);
        map1.put(32, 33);
        IntIntHashMap expected = IntIntHashMap.newWithKeysValues(0, 1, 31, 32, 32, 33);
        assertEquals(expected, map1);

        map1.put(1, 2);
        expected.put(1, 2);
        assertEquals(expected, map1);

        map1.put(33, 34);
        expected.put(33, 34);
        assertEquals(expected, map1);

        map1.put(30, 31);
        expected.put(30, 31);
        assertEquals(expected, map1);
    }

    @Test
    public void getAndPut()
    {
        MutableIntIntMap map1 = this.classUnderTest();
        assertEquals(0, map1.getAndPut(0, 25, 50));
        assertEquals(25, map1.getAndPut(0, 35, 50));
        assertEquals(35, map1.getAndPut(0, 45, 55));
        assertEquals(100, map1.getAndPut(10, 25, 100));
        assertEquals(25, map1.getAndPut(10, 25, 30));
        map1.removeKey(10);
        assertEquals(101, map1.getAndPut(10, 25, 101));
        assertEquals(25, map1.getAndPut(10, 27, 105));
    }

    @Test
    public void putPair()
    {
        MutableIntIntMap map1 = this.classUnderTest();
        map1.putPair(PrimitiveTuples.pair(0, 1));
        map1.putPair(PrimitiveTuples.pair(31, 32));
        map1.putPair(PrimitiveTuples.pair(32, 33));
        IntIntHashMap expected = IntIntHashMap.newWithKeysValues(0, 1, 31, 32, 32, 33);
        assertEquals(expected, map1);

        map1.putPair(PrimitiveTuples.pair(1, 2));
        expected.put(1, 2);
        assertEquals(expected, map1);

        map1.putPair(PrimitiveTuples.pair(33, 34));
        expected.put(33, 34);
        assertEquals(expected, map1);

        map1.putPair(PrimitiveTuples.pair(30, 31));
        expected.put(30, 31);
        assertEquals(expected, map1);
    }

    @Test
    public void updateValues()
    {
        MutableIntIntMap map1 = this.newWithKeysValues(0, 11, 1, 12, 2, 13);
        map1.updateValues((k, v) -> v);
        MutableIntIntMap expected1 = this.newWithKeysValues(0, 11, 1, 12, 2, 13);
        assertEquals(expected1, map1);

        MutableIntIntMap map2 = this.newWithKeysValues(0, 11, 1, 12, 2, 13);
        map2.updateValues((k, v) -> v + 1);
        MutableIntIntMap expected2 = this.newWithKeysValues(0, 12, 1, 13, 2, 14);
        assertEquals(expected2, map2);

        MutableIntIntMap map3 = this.newWithKeysValues(0, 11, 1, 12, 2, 13);
        map3.updateValues((k, v) -> k == 0 ? 10 : v);
        MutableIntIntMap expected3 = this.newWithKeysValues(0, 10, 1, 12, 2, 13);
        assertEquals(expected3, map3);
    }

    @Test
    public void addToValue()
    {
        MutableIntIntMap map1 = this.getEmptyMap();
        assertEquals(1L, map1.addToValue(0, 1));
        assertEquals(32L, map1.addToValue(31, 32));
        assertEquals(3L, map1.addToValue(1, 3));
        assertEquals(11L, map1.addToValue(0, 10));
        assertEquals(12L, map1.addToValue(1, 9));
        assertEquals(37L, map1.addToValue(31, 5));
        assertEquals(33L, map1.addToValue(32, 33));
        IntIntHashMap expected = IntIntHashMap.newWithKeysValues(0, 11, 1, 12, 31, 37, 32, 33);
        assertEquals(expected, map1);

        map1.removeKey(0);
        map1.removeKey(1);
        map1.removeKey(31);
        map1.removeKey(32);
        assertEquals(5L, map1.addToValue(31, 5));
        assertEquals(37L, map1.addToValue(31, 32));
        assertEquals(33L, map1.addToValue(32, 33));
        assertEquals(3L, map1.addToValue(1, 3));
        assertEquals(1L, map1.addToValue(0, 1));
        assertEquals(12L, map1.addToValue(1, 9));
        assertEquals(11L, map1.addToValue(0, 10));
        assertEquals(expected, map1);

        MutableIntIntMap map2 = this.getEmptyMap();
        MutableLongList list = LongLists.mutable.with(
                936628237L,
                4889384619L,
                8733915902L,
                2377747912L,
                277382636L,
                593670575L,
                296725141L,
                7131901003L,
                9986389012L);

        list.forEachWithIndex((each, index) ->
        {
            int k = (int) each;
            int v = (int) (each + index);
            assertEquals(v, map2.addToValue(k, v), "Key:" + k);
        });
    }

    @Test
    public void put_every_slot()
    {
        IntIntHashMap hashMap = new IntIntHashMap();
        for (int i = 2; i < 100; i++)
        {
            assertEquals(0, hashMap.get(i));
            hashMap.put(i, i);
            assertEquals(i, hashMap.get(i));
            hashMap.remove(i);
            assertEquals(0, hashMap.get(i));
        }
    }

    @Test
    public void putDuplicateWithRemovedSlot()
    {
        int collision1 = AbstractMutableIntIntMapTestCase.generateCollisions().getFirst();
        int collision2 = AbstractMutableIntIntMapTestCase.generateCollisions().get(1);
        int collision3 = AbstractMutableIntIntMapTestCase.generateCollisions().get(2);
        int collision4 = AbstractMutableIntIntMapTestCase.generateCollisions().get(3);

        MutableIntIntMap hashMap = this.getEmptyMap();
        hashMap.put(collision1, 1);
        hashMap.put(collision2, 2);
        hashMap.put(collision3, 3);
        assertEquals(2L, hashMap.get(collision2));
        hashMap.removeKey(collision2);
        hashMap.put(collision4, 4);
        assertEquals(IntIntHashMap.newWithKeysValues(collision1, 1, collision3, 3, collision4, 4), hashMap);

        MutableIntIntMap hashMap1 = this.getEmptyMap();
        hashMap1.put(collision1, 1);
        hashMap1.put(collision2, 2);
        hashMap1.put(collision3, 3);
        assertEquals(1L, hashMap1.get(collision1));
        hashMap1.removeKey(collision1);
        hashMap1.put(collision4, 4);
        assertEquals(IntIntHashMap.newWithKeysValues(collision2, 2, collision3, 3, collision4, 4), hashMap1);

        MutableIntIntMap hashMap2 = this.getEmptyMap();
        hashMap2.put(collision1, 1);
        hashMap2.put(collision2, 2);
        hashMap2.put(collision3, 3);
        assertEquals(3L, hashMap2.get(collision3));
        hashMap2.removeKey(collision3);
        hashMap2.put(collision4, 4);
        assertEquals(IntIntHashMap.newWithKeysValues(collision1, 1, collision2, 2, collision4, 4), hashMap2);
    }

    @Test
    public void getIfAbsentPut()
    {
        MutableIntIntMap map1 = this.getEmptyMap();
        assertEquals(50L, map1.getIfAbsentPut(0, 50));
        assertEquals(50L, map1.getIfAbsentPut(0, 100));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 50), map1);
        assertEquals(50L, map1.getIfAbsentPut(1, 50));
        assertEquals(50L, map1.getIfAbsentPut(1, 100));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 50, 1, 50), map1);

        MutableIntIntMap map2 = this.getEmptyMap();
        assertEquals(50L, map2.getIfAbsentPut(1, 50));
        assertEquals(50L, map2.getIfAbsentPut(1, 100));
        assertEquals(IntIntHashMap.newWithKeysValues(1, 50), map2);
        assertEquals(50L, map2.getIfAbsentPut(0, 50));
        assertEquals(50L, map2.getIfAbsentPut(0, 100));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 50, 1, 50), map2);

        MutableIntIntMap map3 = this.getEmptyMap();
        assertEquals(50L, map3.getIfAbsentPut(32, 50));
        assertEquals(50L, map3.getIfAbsentPut(32, 100));
        assertEquals(IntIntHashMap.newWithKeysValues(32, 50), map3);

        MutableIntIntMap map4 = this.getEmptyMap();
        assertEquals(50L, map4.getIfAbsentPut(33, 50));
        assertEquals(50L, map4.getIfAbsentPut(33, 100));
        assertEquals(IntIntHashMap.newWithKeysValues(33, 50), map4);
    }

    @Test
    public void getIfAbsentPut_Function()
    {
        IntFunction0 factory = () -> 100;
        IntFunction0 factoryThrows = () ->
        {
            throw new AssertionError();
        };

        MutableIntIntMap map1 = this.getEmptyMap();
        assertEquals(100L, map1.getIfAbsentPut(0, factory));
        assertEquals(100L, map1.getIfAbsentPut(0, factoryThrows));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 100), map1);
        assertEquals(100L, map1.getIfAbsentPut(1, factory));
        assertEquals(100L, map1.getIfAbsentPut(1, factoryThrows));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 100, 1, 100), map1);

        MutableIntIntMap map2 = this.getEmptyMap();
        assertEquals(100L, map2.getIfAbsentPut(1, factory));
        assertEquals(100L, map2.getIfAbsentPut(1, factoryThrows));
        assertEquals(IntIntHashMap.newWithKeysValues(1, 100), map2);
        assertEquals(100L, map2.getIfAbsentPut(0, factory));
        assertEquals(100L, map2.getIfAbsentPut(0, factoryThrows));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 100, 1, 100), map2);

        MutableIntIntMap map3 = this.getEmptyMap();
        assertEquals(100L, map3.getIfAbsentPut(32, factory));
        assertEquals(100L, map3.getIfAbsentPut(32, factoryThrows));
        assertEquals(IntIntHashMap.newWithKeysValues(32, 100), map3);

        MutableIntIntMap map4 = this.getEmptyMap();
        assertEquals(100L, map4.getIfAbsentPut(33, factory));
        assertEquals(100L, map4.getIfAbsentPut(33, factoryThrows));
        assertEquals(IntIntHashMap.newWithKeysValues(33, 100), map4);
    }

    @Test
    public void getIfAbsentPutWith()
    {
        IntFunction<String> functionLength = (String string) -> (int) string.length();
        IntFunction<String> functionThrows = (String string) ->
        {
            throw new AssertionError();
        };

        MutableIntIntMap map1 = this.getEmptyMap();
        assertEquals(9, map1.getIfAbsentPutWith(0, functionLength, "123456789"));
        assertEquals(9, map1.getIfAbsentPutWith(0, functionThrows, "unused"));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 9), map1);
        assertEquals(9, map1.getIfAbsentPutWith(1, functionLength, "123456789"));
        assertEquals(9, map1.getIfAbsentPutWith(1, functionThrows, "unused"));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 9, 1, 9), map1);

        MutableIntIntMap map2 = this.getEmptyMap();
        assertEquals(9, map2.getIfAbsentPutWith(1, functionLength, "123456789"));
        assertEquals(9, map2.getIfAbsentPutWith(1, functionThrows, "unused"));
        assertEquals(IntIntHashMap.newWithKeysValues(1, 9), map2);
        assertEquals(9, map2.getIfAbsentPutWith(0, functionLength, "123456789"));
        assertEquals(9, map2.getIfAbsentPutWith(0, functionThrows, "unused"));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 9, 1, 9), map2);

        MutableIntIntMap map3 = this.getEmptyMap();
        assertEquals(9, map3.getIfAbsentPutWith(32, functionLength, "123456789"));
        assertEquals(9, map3.getIfAbsentPutWith(32, functionThrows, "unused"));
        assertEquals(IntIntHashMap.newWithKeysValues(32, 9), map3);

        MutableIntIntMap map4 = this.getEmptyMap();
        assertEquals(9, map4.getIfAbsentPutWith(33, functionLength, "123456789"));
        assertEquals(9, map4.getIfAbsentPutWith(33, functionThrows, "unused"));
        assertEquals(IntIntHashMap.newWithKeysValues(33, 9), map4);
    }

    @Test
    public void getIfAbsentPutWithKey()
    {
        IntToIntFunction function = (int intParameter) -> (int) intParameter;
        IntToIntFunction functionThrows = (int intParameter) ->
        {
            throw new AssertionError();
        };

        MutableIntIntMap map1 = this.getEmptyMap();
        assertEquals(0L, map1.getIfAbsentPutWithKey(0, function));
        assertEquals(0L, map1.getIfAbsentPutWithKey(0, functionThrows));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 0), map1);
        assertEquals(1L, map1.getIfAbsentPutWithKey(1, function));
        assertEquals(1L, map1.getIfAbsentPutWithKey(1, functionThrows));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 0, 1, 1), map1);

        MutableIntIntMap map2 = this.getEmptyMap();
        assertEquals(1L, map2.getIfAbsentPutWithKey(1, function));
        assertEquals(1L, map2.getIfAbsentPutWithKey(1, functionThrows));
        assertEquals(IntIntHashMap.newWithKeysValues(1, 1), map2);
        assertEquals(0L, map2.getIfAbsentPutWithKey(0, function));
        assertEquals(0L, map2.getIfAbsentPutWithKey(0, functionThrows));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 0, 1, 1), map2);

        MutableIntIntMap map3 = this.getEmptyMap();
        assertEquals(32L, map3.getIfAbsentPutWithKey(32, function));
        assertEquals(32L, map3.getIfAbsentPutWithKey(32, functionThrows));
        assertEquals(IntIntHashMap.newWithKeysValues(32, 32), map3);

        MutableIntIntMap map4 = this.getEmptyMap();
        assertEquals(33L, map4.getIfAbsentPutWithKey(33, function));
        assertEquals(33L, map4.getIfAbsentPutWithKey(33, functionThrows));
        assertEquals(IntIntHashMap.newWithKeysValues(33, 33), map4);
    }

    @Test
    public void updateValue()
    {
        IntToIntFunction incrementFunction = (int value) -> value + 1;

        MutableIntIntMap map1 = this.getEmptyMap();
        assertEquals(1L, map1.updateValue(0, 0, incrementFunction));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 1), map1);
        assertEquals(2L, map1.updateValue(0, 0, incrementFunction));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 2), map1);
        assertEquals(1L, map1.updateValue(1, 0, incrementFunction));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 2, 1, 1), map1);
        assertEquals(2L, map1.updateValue(1, 0, incrementFunction));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 2, 1, 2), map1);

        MutableIntIntMap map2 = this.getEmptyMap();
        assertEquals(1L, map2.updateValue(1, 0, incrementFunction));
        assertEquals(IntIntHashMap.newWithKeysValues(1, 1), map2);
        assertEquals(2L, map2.updateValue(1, 0, incrementFunction));
        assertEquals(IntIntHashMap.newWithKeysValues(1, 2), map2);
        assertEquals(1L, map2.updateValue(0, 0, incrementFunction));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 1, 1, 2), map2);
        assertEquals(2L, map2.updateValue(0, 0, incrementFunction));
        assertEquals(IntIntHashMap.newWithKeysValues(0, 2, 1, 2), map2);

        MutableIntIntMap map3 = this.getEmptyMap();
        assertEquals(1L, map3.updateValue(33, 0, incrementFunction));
        assertEquals(IntIntHashMap.newWithKeysValues(33, 1), map3);
        assertEquals(2L, map3.updateValue(33, 0, incrementFunction));
        assertEquals(IntIntHashMap.newWithKeysValues(33, 2), map3);
    }

    @Test
    public void freeze()
    {
        MutableIntIntMap mutableIntIntMap = this.classUnderTest();
        IntSet frozenSet = mutableIntIntMap.keySet().freeze();
        IntSet frozenSetCopy = IntHashSet.newSetWith(mutableIntIntMap.keySet().toArray());
        assertEquals(frozenSet, frozenSetCopy);
        assertEquals(frozenSetCopy, mutableIntIntMap.keySet().freeze());
        for (int i = 0; i < 32; i++)
        {
            mutableIntIntMap.put((int) i, (int) i);
            assertEquals(frozenSet, frozenSetCopy);
        }

        IntSet frozenSetForRemove = mutableIntIntMap.keySet().freeze();
        IntSet frozenSetCopyForRemove = IntHashSet.newSetWith(mutableIntIntMap.keySet().toArray());
        assertEquals(frozenSetForRemove, frozenSetCopyForRemove);
        assertEquals(frozenSetCopyForRemove, mutableIntIntMap.keySet().freeze());
        for (int i = 0; i < 32; i++)
        {
            mutableIntIntMap.remove((int) i);
            assertEquals(frozenSetForRemove, frozenSetCopyForRemove);
        }

        MutableIntIntMap mutableIntIntMapForClear = this.classUnderTest();
        IntSet frozenSetForClear = mutableIntIntMapForClear.keySet().freeze();
        IntSet frozenSetCopyForClear = IntHashSet.newSetWith(mutableIntIntMapForClear.keySet().toArray());
        mutableIntIntMapForClear.clear();
        assertEquals(frozenSetForClear, frozenSetCopyForClear);
    }

    @Test
    public void withoutKey()
    {
        MutableIntIntMap map = this.newWithKeysValues(0, 0, 1, 1, 31, 31, 32, 32);
        MutableIntIntMap mapWithout = map.withoutKey(32);
        assertSame(map, mapWithout);
        assertEquals(IntIntHashMap.newWithKeysValues(0, 0, 1, 1, 31, 31), mapWithout);
    }

    @Test
    public void withoutAllKeys()
    {
        MutableIntIntMap map = this.newWithKeysValues(0, 0, 1, 1, 31, 31, 32, 32);
        MutableIntIntMap mapWithout = map.withoutAllKeys(IntArrayList.newListWith(0, 32));
        assertSame(map, mapWithout);
        assertEquals(IntIntHashMap.newWithKeysValues(1, 1, 31, 31), mapWithout);
    }

    @Test
    public void withKeysValues()
    {
        MutableIntIntMap hashMap = this.getEmptyMap();
        assertSame(hashMap.withKeyValue(1, 1), hashMap);
        assertEquals(IntIntHashMap.newWithKeysValues(1, 1), hashMap);
    }

    @Test
    public void withAllKeyValues()
    {
        MutableIntIntMap emptyMap = this.getEmptyMap();
        MutableIntIntMap partialMap = this.newWithKeysValues(1, 1, 3, 3);
        MutableIntIntMap completeMap = this.newWithKeysValues(1, 1, 2, 2, 3, 3, 4, 4);
        Iterable<IntIntPair> emptyIterable = Iterables.iList();
        Iterable<IntIntPair> partialIterable = Iterables.iList(PrimitiveTuples.pair(1, 1), PrimitiveTuples.pair(3, 3));
        Iterable<IntIntPair> completeIterable = Iterables.iList(PrimitiveTuples.pair(1, 1), PrimitiveTuples.pair(2, 2), PrimitiveTuples.pair(3, 3), PrimitiveTuples.pair(4, 4));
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

    @Test
    public void asSynchronized()
    {
        Verify.assertInstanceOf(SynchronizedIntIntMap.class, this.classUnderTest().asSynchronized());
        assertEquals(new SynchronizedIntIntMap(this.classUnderTest()), this.classUnderTest().asSynchronized());
    }

    @Test
    public void asUnmodifiable()
    {
        Verify.assertInstanceOf(UnmodifiableIntIntMap.class, this.classUnderTest().asUnmodifiable());
        assertEquals(new UnmodifiableIntIntMap(this.classUnderTest()), this.classUnderTest().asUnmodifiable());
    }

    @Test
    public void intIterator_with_remove()
    {
        MutableIntIntMap mutableMap = this.classUnderTest();
        MutableIntIterator iterator = mutableMap.intIterator();

        while (iterator.hasNext())
        {
            iterator.next();
            iterator.remove();
        }
        assertFalse(iterator.hasNext());
        Verify.assertEmpty(mutableMap);
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    @Test
    public void iterator_throws_on_invocation_of_remove_before_next()
    {
        MutableIntIterator iterator = this.classUnderTest().intIterator();
        assertTrue(iterator.hasNext());
        assertThrows(IllegalStateException.class, iterator::remove);
    }

    @Test
    public void iterator_throws_on_consecutive_invocation_of_remove()
    {
        MutableIntIterator iterator = this.classUnderTest().intIterator();
        assertTrue(iterator.hasNext());
        iterator.next();
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
    }

    @Test
    public void flipUniqueValues()
    {
        MutableIntIntMap map = this.newWithKeysValues(1, 2, 2, 3, 3, 4, 4, 5);
        assertEquals(
                IntIntHashMap.newWithKeysValues(2, 1, 3, 2, 4, 3, 5, 4),
                map.flipUniqueValues());
        assertThrows(
                IllegalStateException.class,
                () -> this.newWithKeysValues(1, 1, 2, 1).flipUniqueValues());
    }

    @Test
    public void serialize()
    {
        MutableIntIntMap map = this.newWithKeysValues(1, 2, 2, 3, 3, 4, 4, 5);
        MutableIntIntMap map2 = SerializeTestHelper.serializeDeserialize(map);
        assertEquals(map, map2);
    }

    @Test
    public void serializeKeySet()
    {
        MutableIntIntMap map = this.newWithKeysValues(1, 2, 2, 3, 3, 4, 4, 5);
        IntSet set = SerializeTestHelper.serializeDeserialize(map.keySet());
        assertEquals(map.keySet(), set);
    }
}
