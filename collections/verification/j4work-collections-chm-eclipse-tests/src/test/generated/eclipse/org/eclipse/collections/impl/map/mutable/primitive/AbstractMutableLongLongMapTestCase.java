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

import org.eclipse.collections.api.block.function.primitive.LongToLongFunction;
import org.eclipse.collections.api.block.function.primitive.LongFunction;
import org.eclipse.collections.api.block.function.primitive.LongFunction0;
import org.eclipse.collections.api.iterator.MutableLongIterator;
import org.eclipse.collections.api.map.primitive.MutableLongLongMap;
import org.eclipse.collections.api.list.primitive.MutableLongList;
import org.eclipse.collections.api.set.primitive.LongSet;
import org.eclipse.collections.api.tuple.primitive.LongLongPair;
import org.eclipse.collections.impl.factory.Iterables;
import org.eclipse.collections.impl.factory.primitive.LongLists;
import org.eclipse.collections.impl.list.mutable.primitive.LongArrayList;
import org.eclipse.collections.impl.map.primitive.AbstractLongLongMapTestCase;
import org.eclipse.collections.impl.set.mutable.primitive.LongHashSet;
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
public abstract class AbstractMutableLongLongMapTestCase extends AbstractLongLongMapTestCase
{
    @Override
    protected abstract MutableLongLongMap classUnderTest();

    @Override
    protected abstract MutableLongLongMap newWithKeysValues(long key1, long value1);

    @Override
    protected abstract MutableLongLongMap newWithKeysValues(long key1, long value1, long key2, long value2);

    @Override
    protected abstract MutableLongLongMap newWithKeysValues(long key1, long value1, long key2, long value2, long key3, long value3);

    @Override
    protected abstract MutableLongLongMap newWithKeysValues(long key1, long value1, long key2, long value2, long key3, long value3, long key4, long value4);

    @Override
    protected abstract MutableLongLongMap getEmptyMap();

    @Override
    @Test
    public void get()
    {
        super.get();
        MutableLongLongMap map1 = this.classUnderTest();
        map1.put(0L, 1L);
        assertEquals(1L, map1.get(0L));

        map1.put(0L, 0L);
        assertEquals(0L, map1.get(0L));

        map1.put(5L, 5L);
        assertEquals(5L, map1.get(5L));

        map1.put(35L, 35L);
        assertEquals(35L, map1.get(35L));
    }

    @Override
    @Test
    public void getOrThrow()
    {
        super.getOrThrow();
        MutableLongLongMap map1 = this.classUnderTest();
        map1.removeKey(0L);
        assertThrows(IllegalStateException.class, () -> map1.getOrThrow(0L));
        map1.put(0L, 1L);
        assertEquals(1L, map1.getOrThrow(0L));

        map1.put(1L, 1L);
        assertEquals(1L, map1.getOrThrow(1L));

        map1.put(5L, 5L);
        assertEquals(5L, map1.getOrThrow(5L));

        map1.put(35L, 35L);
        assertEquals(35L, map1.getOrThrow(35L));
    }

    @Override
    @Test
    public void getIfAbsent()
    {
        super.getIfAbsent();
        MutableLongLongMap map1 = this.classUnderTest();
        map1.removeKey(0L);
        assertEquals(5L, map1.getIfAbsent(0L, 5L));

        assertEquals(6L, map1.getIfAbsent(1L, 6L));
        assertEquals(6L, map1.getIfAbsent(33L, 6L));

        map1.put(0L, 1L);
        assertEquals(1L, map1.getIfAbsent(0L, 5L));

        map1.put(1L, 1L);
        assertEquals(1L, map1.getIfAbsent(1L, 5L));

        map1.put(5L, 5L);
        assertEquals(5L, map1.getIfAbsent(5L, 6L));

        map1.put(35L, 35L);
        assertEquals(35L, map1.getIfAbsent(35L, 5L));
    }

    @Override
    @Test
    public void containsKey()
    {
        super.containsKey();
        MutableLongLongMap map1 = this.classUnderTest();
        map1.removeKey(0L);
        assertFalse(map1.containsKey(0L));
        assertEquals(0L, map1.get(0L));
        map1.removeKey(0L);
        assertFalse(map1.containsKey(0L));
        assertEquals(0L, map1.get(0L));

        map1.removeKey(1L);
        assertFalse(map1.containsKey(1L));
        assertEquals(0L, map1.get(1L));

        map1.removeKey(31L);
        assertFalse(map1.containsKey(31L));
        assertEquals(0L, map1.get(31L));

        map1.removeKey(32L);
        assertFalse(map1.containsKey(32L));
        assertEquals(0L, map1.get(32L));
    }

    @Override
    @Test
    public void containsValue()
    {
        super.containsValue();
        MutableLongLongMap map1 = this.classUnderTest();

        map1.put(35L, 35L);
        assertTrue(map1.containsValue(35L));

        map1.removeKey(0L);
        assertFalse(map1.containsValue(0L));
    }

    @Override
    @Test
    public void contains()
    {
        super.contains();
        MutableLongLongMap map1 = this.classUnderTest();

        map1.put(35L, 35L);
        assertTrue(map1.contains(35L));

        map1.removeKey(0L);
        assertFalse(map1.contains(0L));
    }

    @Override
    @Test
    public void size()
    {
        super.size();
        MutableLongLongMap hashMap1 = this.newWithKeysValues(1L, 1L, 0L, 0L);
        assertEquals(2, hashMap1.size());
        hashMap1.removeKey(1L);
        assertEquals(1, hashMap1.size());
        hashMap1.removeKey(0L);
        assertEquals(0, hashMap1.size());

        MutableLongLongMap hashMap = this.newWithKeysValues(6L, 6L, 5L, 5L);
        hashMap.removeKey(5L);
        assertEquals(1, hashMap.size());
    }

    protected static LongArrayList generateCollisions()
    {
        LongArrayList collisions = new LongArrayList();
        LongLongHashMap hashMap = new LongLongHashMap();
        for (long each = 2L; collisions.size() <= 10; each++)
        {
            if (hashMap.spreadAndMask(each) == hashMap.spreadAndMask(2L))
            {
                collisions.add(each);
            }
        }
        return collisions;
    }

    @Test
    public void clear()
    {
        MutableLongLongMap map1 = this.classUnderTest();
        map1.clear();
        assertEquals(new LongLongHashMap(), map1);

        map1.put(1L, 0L);
        assertEquals(LongLongHashMap.newWithKeysValues(1L, 0L), map1);
        map1.clear();
        assertEquals(new LongLongHashMap(), map1);

        map1.put(33L, 0L);
        assertEquals(LongLongHashMap.newWithKeysValues(33L, 0L), map1);
        map1.clear();
        assertEquals(new LongLongHashMap(), map1);
    }

    @Test
    public void removeKey()
    {
        MutableLongLongMap map0 = this.newWithKeysValues(0L, 0L, 1L, 1L);
        map0.removeKey(1L);
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 0L), map0);
        map0.removeKey(0L);
        assertEquals(new LongLongHashMap(), map0);

        MutableLongLongMap map1 = this.newWithKeysValues(0L, 0L, 1L, 1L);
        map1.removeKey(0L);
        assertEquals(LongLongHashMap.newWithKeysValues(1L, 1L), map1);
        map1.removeKey(1L);
        assertEquals(new LongLongHashMap(), map1);

        MutableLongLongMap map2 = this.classUnderTest();
        map2.removeKey(5L);
        map2.removeKey(50L);
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 0L, 31L, 31L, 32L, 32L), map2);
        map2.removeKey(0L);
        assertEquals(LongLongHashMap.newWithKeysValues(31L, 31L, 32L, 32L), map2);
        map2.removeKey(31L);
        assertEquals(LongLongHashMap.newWithKeysValues(32L, 32L), map2);
        map2.removeKey(32L);
        assertEquals(new LongLongHashMap(), map2);
        map2.removeKey(0L);
        map2.removeKey(31L);
        map2.removeKey(32L);
        assertEquals(new LongLongHashMap(), map2);
        Verify.assertEmpty(map2);

        map2.put(AbstractMutableLongLongMapTestCase.generateCollisions().get(0), 1L);
        map2.put(AbstractMutableLongLongMapTestCase.generateCollisions().get(1), 2L);

        assertEquals(1L, map2.get(AbstractMutableLongLongMapTestCase.generateCollisions().get(0)));
        map2.removeKey(AbstractMutableLongLongMapTestCase.generateCollisions().get(0));
        assertEquals(0L, map2.get(AbstractMutableLongLongMapTestCase.generateCollisions().get(0)));

        assertEquals(2L, map2.get(AbstractMutableLongLongMapTestCase.generateCollisions().get(1)));
        map2.removeKey(AbstractMutableLongLongMapTestCase.generateCollisions().get(1));
        assertEquals(0L, map2.get(AbstractMutableLongLongMapTestCase.generateCollisions().get(1)));
    }

    @Test
    public void remove()
    {
        MutableLongLongMap map0 = this.newWithKeysValues(0L, 0L, 1L, 1L);
        map0.remove(1L);
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 0L), map0);
        map0.remove(0L);
        assertEquals(new LongLongHashMap(), map0);

        MutableLongLongMap map1 = this.newWithKeysValues(0L, 0L, 1L, 1L);
        map1.remove(0L);
        assertEquals(LongLongHashMap.newWithKeysValues(1L, 1L), map1);
        map1.remove(1L);
        assertEquals(new LongLongHashMap(), map1);

        MutableLongLongMap map2 = this.classUnderTest();
        map2.remove(5L);
        map2.remove(50L);
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 0L, 31L, 31L, 32L, 32L), map2);
        map2.remove(0L);
        assertEquals(LongLongHashMap.newWithKeysValues(31L, 31L, 32L, 32L), map2);
        map2.remove(31L);
        assertEquals(LongLongHashMap.newWithKeysValues(32L, 32L), map2);
        map2.remove(32L);
        assertEquals(new LongLongHashMap(), map2);
        map2.remove(0L);
        map2.remove(31L);
        map2.remove(32L);
        assertEquals(new LongLongHashMap(), map2);
        Verify.assertEmpty(map2);

        map2.put(AbstractMutableLongLongMapTestCase.generateCollisions().get(0), 1L);
        map2.put(AbstractMutableLongLongMapTestCase.generateCollisions().get(1), 2L);

        assertEquals(1L, map2.get(AbstractMutableLongLongMapTestCase.generateCollisions().get(0)));
        map2.remove(AbstractMutableLongLongMapTestCase.generateCollisions().get(0));
        assertEquals(0L, map2.get(AbstractMutableLongLongMapTestCase.generateCollisions().get(0)));

        assertEquals(2L, map2.get(AbstractMutableLongLongMapTestCase.generateCollisions().get(1)));
        map2.remove(AbstractMutableLongLongMapTestCase.generateCollisions().get(1));
        assertEquals(0L, map2.get(AbstractMutableLongLongMapTestCase.generateCollisions().get(1)));
    }

    @Test
    public void removeKeyIfAbsent()
    {
        MutableLongLongMap map0 = this.newWithKeysValues(0L, 0L, 1L, 1L);
        assertEquals(1L, map0.removeKeyIfAbsent(1L, 100L));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 0L), map0);
        assertEquals(0L, map0.removeKeyIfAbsent(0L, 100L));
        assertEquals(new LongLongHashMap(), map0);
        assertEquals(100L, map0.removeKeyIfAbsent(1L, 100L));
        assertEquals(100L, map0.removeKeyIfAbsent(0L, 100L));

        MutableLongLongMap map1 = this.newWithKeysValues(0L, 0L, 1L, 1L);
        assertEquals(0L, map1.removeKeyIfAbsent(0L, 100L));
        assertEquals(LongLongHashMap.newWithKeysValues(1L, 1L), map1);
        assertEquals(1L, map1.removeKeyIfAbsent(1L, 100L));
        assertEquals(new LongLongHashMap(), map1);
        assertEquals(100L, map1.removeKeyIfAbsent(0L, 100L));
        assertEquals(100L, map1.removeKeyIfAbsent(1L, 100L));

        MutableLongLongMap map2 = this.classUnderTest();
        assertEquals(100L, map2.removeKeyIfAbsent(5L, 100L));
        assertEquals(100L, map2.removeKeyIfAbsent(50L, 100L));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 0L, 31L, 31L, 32L, 32L), map2);
        assertEquals(0L, map2.removeKeyIfAbsent(0L, 100L));
        assertEquals(LongLongHashMap.newWithKeysValues(31L, 31L, 32L, 32L), map2);
        assertEquals(31L, map2.removeKeyIfAbsent(31L, 100L));
        assertEquals(LongLongHashMap.newWithKeysValues(32L, 32L), map2);
        assertEquals(32L, map2.removeKeyIfAbsent(32L, 100L));
        assertEquals(new LongLongHashMap(), map2);
        assertEquals(100L, map2.removeKeyIfAbsent(0L, 100L));
        assertEquals(100L, map2.removeKeyIfAbsent(31L, 100L));
        assertEquals(100L, map2.removeKeyIfAbsent(32L, 100L));
        assertEquals(new LongLongHashMap(), map2);
        Verify.assertEmpty(map2);

        map2.put(AbstractMutableLongLongMapTestCase.generateCollisions().get(0), 1L);
        map2.put(AbstractMutableLongLongMapTestCase.generateCollisions().get(1), 2L);

        assertEquals(1L, map2.get(AbstractMutableLongLongMapTestCase.generateCollisions().get(0)));
        assertEquals(1L, map2.removeKeyIfAbsent(AbstractMutableLongLongMapTestCase.generateCollisions().get(0), 100L));
        assertEquals(0L, map2.get(AbstractMutableLongLongMapTestCase.generateCollisions().get(0)));

        assertEquals(2L, map2.get(AbstractMutableLongLongMapTestCase.generateCollisions().get(1)));
        assertEquals(2L, map2.removeKeyIfAbsent(AbstractMutableLongLongMapTestCase.generateCollisions().get(1), 100L));
        assertEquals(0L, map2.get(AbstractMutableLongLongMapTestCase.generateCollisions().get(1)));
    }

    @Test
    public void put()
    {
        MutableLongLongMap map1 = this.classUnderTest();
        map1.put(0L, 1L);
        map1.put(31L, 32L);
        map1.put(32L, 33L);
        LongLongHashMap expected = LongLongHashMap.newWithKeysValues(0L, 1L, 31L, 32L, 32L, 33L);
        assertEquals(expected, map1);

        map1.put(1L, 2L);
        expected.put(1L, 2L);
        assertEquals(expected, map1);

        map1.put(33L, 34L);
        expected.put(33L, 34L);
        assertEquals(expected, map1);

        map1.put(30L, 31L);
        expected.put(30L, 31L);
        assertEquals(expected, map1);
    }

    @Test
    public void getAndPut()
    {
        MutableLongLongMap map1 = this.classUnderTest();
        assertEquals(0, map1.getAndPut(0L, 25L, 50L));
        assertEquals(25, map1.getAndPut(0L, 35L, 50L));
        assertEquals(35, map1.getAndPut(0L, 45L, 55L));
        assertEquals(100, map1.getAndPut(10L, 25L, 100L));
        assertEquals(25, map1.getAndPut(10L, 25L, 30L));
        map1.removeKey(10L);
        assertEquals(101, map1.getAndPut(10L, 25L, 101L));
        assertEquals(25, map1.getAndPut(10L, 27L, 105L));
    }

    @Test
    public void putPair()
    {
        MutableLongLongMap map1 = this.classUnderTest();
        map1.putPair(PrimitiveTuples.pair(0L, 1L));
        map1.putPair(PrimitiveTuples.pair(31L, 32L));
        map1.putPair(PrimitiveTuples.pair(32L, 33L));
        LongLongHashMap expected = LongLongHashMap.newWithKeysValues(0L, 1L, 31L, 32L, 32L, 33L);
        assertEquals(expected, map1);

        map1.putPair(PrimitiveTuples.pair(1L, 2L));
        expected.put(1L, 2L);
        assertEquals(expected, map1);

        map1.putPair(PrimitiveTuples.pair(33L, 34L));
        expected.put(33L, 34L);
        assertEquals(expected, map1);

        map1.putPair(PrimitiveTuples.pair(30L, 31L));
        expected.put(30L, 31L);
        assertEquals(expected, map1);
    }

    @Test
    public void updateValues()
    {
        MutableLongLongMap map1 = this.newWithKeysValues(0L, 11L, 1L, 12L, 2L, 13L);
        map1.updateValues((k, v) -> v);
        MutableLongLongMap expected1 = this.newWithKeysValues(0L, 11L, 1L, 12L, 2L, 13L);
        assertEquals(expected1, map1);

        MutableLongLongMap map2 = this.newWithKeysValues(0L, 11L, 1L, 12L, 2L, 13L);
        map2.updateValues((k, v) -> v + 1L);
        MutableLongLongMap expected2 = this.newWithKeysValues(0L, 12L, 1L, 13L, 2L, 14L);
        assertEquals(expected2, map2);

        MutableLongLongMap map3 = this.newWithKeysValues(0L, 11L, 1L, 12L, 2L, 13L);
        map3.updateValues((k, v) -> k == 0L ? 10L : v);
        MutableLongLongMap expected3 = this.newWithKeysValues(0L, 10L, 1L, 12L, 2L, 13L);
        assertEquals(expected3, map3);
    }

    @Test
    public void addToValue()
    {
        MutableLongLongMap map1 = this.getEmptyMap();
        assertEquals(1L, map1.addToValue(0L, 1L));
        assertEquals(32L, map1.addToValue(31L, 32L));
        assertEquals(3L, map1.addToValue(1L, 3L));
        assertEquals(11L, map1.addToValue(0L, 10L));
        assertEquals(12L, map1.addToValue(1L, 9L));
        assertEquals(37L, map1.addToValue(31L, 5L));
        assertEquals(33L, map1.addToValue(32L, 33L));
        LongLongHashMap expected = LongLongHashMap.newWithKeysValues(0L, 11L, 1L, 12L, 31L, 37L, 32L, 33L);
        assertEquals(expected, map1);

        map1.removeKey(0L);
        map1.removeKey(1L);
        map1.removeKey(31L);
        map1.removeKey(32L);
        assertEquals(5L, map1.addToValue(31L, 5L));
        assertEquals(37L, map1.addToValue(31L, 32L));
        assertEquals(33L, map1.addToValue(32L, 33L));
        assertEquals(3L, map1.addToValue(1L, 3L));
        assertEquals(1L, map1.addToValue(0L, 1L));
        assertEquals(12L, map1.addToValue(1L, 9L));
        assertEquals(11L, map1.addToValue(0L, 10L));
        assertEquals(expected, map1);

        MutableLongLongMap map2 = this.getEmptyMap();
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
            long k = each;
            long v = each + index;
            assertEquals(v, map2.addToValue(k, v), "Key:" + k);
        });
    }

    @Test
    public void put_every_slot()
    {
        LongLongHashMap hashMap = new LongLongHashMap();
        for (int i = 2; i < 100; i++)
        {
            assertEquals(0L, hashMap.get((long) i));
            hashMap.put((long) i, (long) i);
            assertEquals((long) i, hashMap.get((long) i));
            hashMap.remove((long) i);
            assertEquals(0L, hashMap.get((long) i));
        }
    }

    @Test
    public void putDuplicateWithRemovedSlot()
    {
        long collision1 = AbstractMutableLongLongMapTestCase.generateCollisions().getFirst();
        long collision2 = AbstractMutableLongLongMapTestCase.generateCollisions().get(1);
        long collision3 = AbstractMutableLongLongMapTestCase.generateCollisions().get(2);
        long collision4 = AbstractMutableLongLongMapTestCase.generateCollisions().get(3);

        MutableLongLongMap hashMap = this.getEmptyMap();
        hashMap.put(collision1, 1L);
        hashMap.put(collision2, 2L);
        hashMap.put(collision3, 3L);
        assertEquals(2L, hashMap.get(collision2));
        hashMap.removeKey(collision2);
        hashMap.put(collision4, 4L);
        assertEquals(LongLongHashMap.newWithKeysValues(collision1, 1L, collision3, 3L, collision4, 4L), hashMap);

        MutableLongLongMap hashMap1 = this.getEmptyMap();
        hashMap1.put(collision1, 1L);
        hashMap1.put(collision2, 2L);
        hashMap1.put(collision3, 3L);
        assertEquals(1L, hashMap1.get(collision1));
        hashMap1.removeKey(collision1);
        hashMap1.put(collision4, 4L);
        assertEquals(LongLongHashMap.newWithKeysValues(collision2, 2L, collision3, 3L, collision4, 4L), hashMap1);

        MutableLongLongMap hashMap2 = this.getEmptyMap();
        hashMap2.put(collision1, 1L);
        hashMap2.put(collision2, 2L);
        hashMap2.put(collision3, 3L);
        assertEquals(3L, hashMap2.get(collision3));
        hashMap2.removeKey(collision3);
        hashMap2.put(collision4, 4L);
        assertEquals(LongLongHashMap.newWithKeysValues(collision1, 1L, collision2, 2L, collision4, 4L), hashMap2);
    }

    @Test
    public void getIfAbsentPut()
    {
        MutableLongLongMap map1 = this.getEmptyMap();
        assertEquals(50L, map1.getIfAbsentPut(0L, 50L));
        assertEquals(50L, map1.getIfAbsentPut(0L, 100L));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 50L), map1);
        assertEquals(50L, map1.getIfAbsentPut(1L, 50L));
        assertEquals(50L, map1.getIfAbsentPut(1L, 100L));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 50L, 1L, 50L), map1);

        MutableLongLongMap map2 = this.getEmptyMap();
        assertEquals(50L, map2.getIfAbsentPut(1L, 50L));
        assertEquals(50L, map2.getIfAbsentPut(1L, 100L));
        assertEquals(LongLongHashMap.newWithKeysValues(1L, 50L), map2);
        assertEquals(50L, map2.getIfAbsentPut(0L, 50L));
        assertEquals(50L, map2.getIfAbsentPut(0L, 100L));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 50L, 1L, 50L), map2);

        MutableLongLongMap map3 = this.getEmptyMap();
        assertEquals(50L, map3.getIfAbsentPut(32L, 50L));
        assertEquals(50L, map3.getIfAbsentPut(32L, 100L));
        assertEquals(LongLongHashMap.newWithKeysValues(32L, 50L), map3);

        MutableLongLongMap map4 = this.getEmptyMap();
        assertEquals(50L, map4.getIfAbsentPut(33L, 50L));
        assertEquals(50L, map4.getIfAbsentPut(33L, 100L));
        assertEquals(LongLongHashMap.newWithKeysValues(33L, 50L), map4);
    }

    @Test
    public void getIfAbsentPut_Function()
    {
        LongFunction0 factory = () -> 100L;
        LongFunction0 factoryThrows = () ->
        {
            throw new AssertionError();
        };

        MutableLongLongMap map1 = this.getEmptyMap();
        assertEquals(100L, map1.getIfAbsentPut(0L, factory));
        assertEquals(100L, map1.getIfAbsentPut(0L, factoryThrows));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 100L), map1);
        assertEquals(100L, map1.getIfAbsentPut(1L, factory));
        assertEquals(100L, map1.getIfAbsentPut(1L, factoryThrows));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 100L, 1L, 100L), map1);

        MutableLongLongMap map2 = this.getEmptyMap();
        assertEquals(100L, map2.getIfAbsentPut(1L, factory));
        assertEquals(100L, map2.getIfAbsentPut(1L, factoryThrows));
        assertEquals(LongLongHashMap.newWithKeysValues(1L, 100L), map2);
        assertEquals(100L, map2.getIfAbsentPut(0L, factory));
        assertEquals(100L, map2.getIfAbsentPut(0L, factoryThrows));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 100L, 1L, 100L), map2);

        MutableLongLongMap map3 = this.getEmptyMap();
        assertEquals(100L, map3.getIfAbsentPut(32L, factory));
        assertEquals(100L, map3.getIfAbsentPut(32L, factoryThrows));
        assertEquals(LongLongHashMap.newWithKeysValues(32L, 100L), map3);

        MutableLongLongMap map4 = this.getEmptyMap();
        assertEquals(100L, map4.getIfAbsentPut(33L, factory));
        assertEquals(100L, map4.getIfAbsentPut(33L, factoryThrows));
        assertEquals(LongLongHashMap.newWithKeysValues(33L, 100L), map4);
    }

    @Test
    public void getIfAbsentPutWith()
    {
        LongFunction<String> functionLength = (String string) -> (long) string.length();
        LongFunction<String> functionThrows = (String string) ->
        {
            throw new AssertionError();
        };

        MutableLongLongMap map1 = this.getEmptyMap();
        assertEquals(9L, map1.getIfAbsentPutWith(0L, functionLength, "123456789"));
        assertEquals(9L, map1.getIfAbsentPutWith(0L, functionThrows, "unused"));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 9L), map1);
        assertEquals(9L, map1.getIfAbsentPutWith(1L, functionLength, "123456789"));
        assertEquals(9L, map1.getIfAbsentPutWith(1L, functionThrows, "unused"));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 9L, 1L, 9L), map1);

        MutableLongLongMap map2 = this.getEmptyMap();
        assertEquals(9L, map2.getIfAbsentPutWith(1L, functionLength, "123456789"));
        assertEquals(9L, map2.getIfAbsentPutWith(1L, functionThrows, "unused"));
        assertEquals(LongLongHashMap.newWithKeysValues(1L, 9L), map2);
        assertEquals(9L, map2.getIfAbsentPutWith(0L, functionLength, "123456789"));
        assertEquals(9L, map2.getIfAbsentPutWith(0L, functionThrows, "unused"));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 9L, 1L, 9L), map2);

        MutableLongLongMap map3 = this.getEmptyMap();
        assertEquals(9L, map3.getIfAbsentPutWith(32L, functionLength, "123456789"));
        assertEquals(9L, map3.getIfAbsentPutWith(32L, functionThrows, "unused"));
        assertEquals(LongLongHashMap.newWithKeysValues(32L, 9L), map3);

        MutableLongLongMap map4 = this.getEmptyMap();
        assertEquals(9L, map4.getIfAbsentPutWith(33L, functionLength, "123456789"));
        assertEquals(9L, map4.getIfAbsentPutWith(33L, functionThrows, "unused"));
        assertEquals(LongLongHashMap.newWithKeysValues(33L, 9L), map4);
    }

    @Test
    public void getIfAbsentPutWithKey()
    {
        LongToLongFunction function = (long longParameter) -> (long) longParameter;
        LongToLongFunction functionThrows = (long longParameter) ->
        {
            throw new AssertionError();
        };

        MutableLongLongMap map1 = this.getEmptyMap();
        assertEquals(0L, map1.getIfAbsentPutWithKey(0L, function));
        assertEquals(0L, map1.getIfAbsentPutWithKey(0L, functionThrows));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 0L), map1);
        assertEquals(1L, map1.getIfAbsentPutWithKey(1L, function));
        assertEquals(1L, map1.getIfAbsentPutWithKey(1L, functionThrows));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 0L, 1L, 1L), map1);

        MutableLongLongMap map2 = this.getEmptyMap();
        assertEquals(1L, map2.getIfAbsentPutWithKey(1L, function));
        assertEquals(1L, map2.getIfAbsentPutWithKey(1L, functionThrows));
        assertEquals(LongLongHashMap.newWithKeysValues(1L, 1L), map2);
        assertEquals(0L, map2.getIfAbsentPutWithKey(0L, function));
        assertEquals(0L, map2.getIfAbsentPutWithKey(0L, functionThrows));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 0L, 1L, 1L), map2);

        MutableLongLongMap map3 = this.getEmptyMap();
        assertEquals(32L, map3.getIfAbsentPutWithKey(32L, function));
        assertEquals(32L, map3.getIfAbsentPutWithKey(32L, functionThrows));
        assertEquals(LongLongHashMap.newWithKeysValues(32L, 32L), map3);

        MutableLongLongMap map4 = this.getEmptyMap();
        assertEquals(33L, map4.getIfAbsentPutWithKey(33L, function));
        assertEquals(33L, map4.getIfAbsentPutWithKey(33L, functionThrows));
        assertEquals(LongLongHashMap.newWithKeysValues(33L, 33L), map4);
    }

    @Test
    public void updateValue()
    {
        LongToLongFunction incrementFunction = (long value) -> value + 1L;

        MutableLongLongMap map1 = this.getEmptyMap();
        assertEquals(1L, map1.updateValue(0L, 0L, incrementFunction));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 1L), map1);
        assertEquals(2L, map1.updateValue(0L, 0L, incrementFunction));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 2L), map1);
        assertEquals(1L, map1.updateValue(1L, 0L, incrementFunction));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 2L, 1L, 1L), map1);
        assertEquals(2L, map1.updateValue(1L, 0L, incrementFunction));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 2L, 1L, 2L), map1);

        MutableLongLongMap map2 = this.getEmptyMap();
        assertEquals(1L, map2.updateValue(1L, 0L, incrementFunction));
        assertEquals(LongLongHashMap.newWithKeysValues(1L, 1L), map2);
        assertEquals(2L, map2.updateValue(1L, 0L, incrementFunction));
        assertEquals(LongLongHashMap.newWithKeysValues(1L, 2L), map2);
        assertEquals(1L, map2.updateValue(0L, 0L, incrementFunction));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 1L, 1L, 2L), map2);
        assertEquals(2L, map2.updateValue(0L, 0L, incrementFunction));
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 2L, 1L, 2L), map2);

        MutableLongLongMap map3 = this.getEmptyMap();
        assertEquals(1L, map3.updateValue(33L, 0L, incrementFunction));
        assertEquals(LongLongHashMap.newWithKeysValues(33L, 1L), map3);
        assertEquals(2L, map3.updateValue(33L, 0L, incrementFunction));
        assertEquals(LongLongHashMap.newWithKeysValues(33L, 2L), map3);
    }

    @Test
    public void freeze()
    {
        MutableLongLongMap mutableLongLongMap = this.classUnderTest();
        LongSet frozenSet = mutableLongLongMap.keySet().freeze();
        LongSet frozenSetCopy = LongHashSet.newSetWith(mutableLongLongMap.keySet().toArray());
        assertEquals(frozenSet, frozenSetCopy);
        assertEquals(frozenSetCopy, mutableLongLongMap.keySet().freeze());
        for (int i = 0; i < 32; i++)
        {
            mutableLongLongMap.put((long) i, (long) i);
            assertEquals(frozenSet, frozenSetCopy);
        }

        LongSet frozenSetForRemove = mutableLongLongMap.keySet().freeze();
        LongSet frozenSetCopyForRemove = LongHashSet.newSetWith(mutableLongLongMap.keySet().toArray());
        assertEquals(frozenSetForRemove, frozenSetCopyForRemove);
        assertEquals(frozenSetCopyForRemove, mutableLongLongMap.keySet().freeze());
        for (int i = 0; i < 32; i++)
        {
            mutableLongLongMap.remove((long) i);
            assertEquals(frozenSetForRemove, frozenSetCopyForRemove);
        }

        MutableLongLongMap mutableLongLongMapForClear = this.classUnderTest();
        LongSet frozenSetForClear = mutableLongLongMapForClear.keySet().freeze();
        LongSet frozenSetCopyForClear = LongHashSet.newSetWith(mutableLongLongMapForClear.keySet().toArray());
        mutableLongLongMapForClear.clear();
        assertEquals(frozenSetForClear, frozenSetCopyForClear);
    }

    @Test
    public void withoutKey()
    {
        MutableLongLongMap map = this.newWithKeysValues(0L, 0L, 1L, 1L, 31L, 31L, 32L, 32L);
        MutableLongLongMap mapWithout = map.withoutKey(32L);
        assertSame(map, mapWithout);
        assertEquals(LongLongHashMap.newWithKeysValues(0L, 0L, 1L, 1L, 31L, 31L), mapWithout);
    }

    @Test
    public void withoutAllKeys()
    {
        MutableLongLongMap map = this.newWithKeysValues(0L, 0L, 1L, 1L, 31L, 31L, 32L, 32L);
        MutableLongLongMap mapWithout = map.withoutAllKeys(LongArrayList.newListWith(0L, 32L));
        assertSame(map, mapWithout);
        assertEquals(LongLongHashMap.newWithKeysValues(1L, 1L, 31L, 31L), mapWithout);
    }

    @Test
    public void withKeysValues()
    {
        MutableLongLongMap hashMap = this.getEmptyMap();
        assertSame(hashMap.withKeyValue(1L, 1L), hashMap);
        assertEquals(LongLongHashMap.newWithKeysValues(1L, 1L), hashMap);
    }

    @Test
    public void withAllKeyValues()
    {
        MutableLongLongMap emptyMap = this.getEmptyMap();
        MutableLongLongMap partialMap = this.newWithKeysValues(1L, 1L, 3L, 3L);
        MutableLongLongMap completeMap = this.newWithKeysValues(1L, 1L, 2L, 2L, 3L, 3L, 4L, 4L);
        Iterable<LongLongPair> emptyIterable = Iterables.iList();
        Iterable<LongLongPair> partialIterable = Iterables.iList(PrimitiveTuples.pair(1L, 1L), PrimitiveTuples.pair(3L, 3L));
        Iterable<LongLongPair> completeIterable = Iterables.iList(PrimitiveTuples.pair(1L, 1L), PrimitiveTuples.pair(2L, 2L), PrimitiveTuples.pair(3L, 3L), PrimitiveTuples.pair(4L, 4L));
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
        Verify.assertInstanceOf(SynchronizedLongLongMap.class, this.classUnderTest().asSynchronized());
        assertEquals(new SynchronizedLongLongMap(this.classUnderTest()), this.classUnderTest().asSynchronized());
    }

    @Test
    public void asUnmodifiable()
    {
        Verify.assertInstanceOf(UnmodifiableLongLongMap.class, this.classUnderTest().asUnmodifiable());
        assertEquals(new UnmodifiableLongLongMap(this.classUnderTest()), this.classUnderTest().asUnmodifiable());
    }

    @Test
    public void longIterator_with_remove()
    {
        MutableLongLongMap mutableMap = this.classUnderTest();
        MutableLongIterator iterator = mutableMap.longIterator();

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
        MutableLongIterator iterator = this.classUnderTest().longIterator();
        assertTrue(iterator.hasNext());
        assertThrows(IllegalStateException.class, iterator::remove);
    }

    @Test
    public void iterator_throws_on_consecutive_invocation_of_remove()
    {
        MutableLongIterator iterator = this.classUnderTest().longIterator();
        assertTrue(iterator.hasNext());
        iterator.next();
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
    }

    @Test
    public void flipUniqueValues()
    {
        MutableLongLongMap map = this.newWithKeysValues(1L, 2L, 2L, 3L, 3L, 4L, 4L, 5L);
        assertEquals(
                LongLongHashMap.newWithKeysValues(2L, 1L, 3L, 2L, 4L, 3L, 5L, 4L),
                map.flipUniqueValues());
        assertThrows(
                IllegalStateException.class,
                () -> this.newWithKeysValues(1L, 1L, 2L, 1L).flipUniqueValues());
    }

    @Test
    public void serialize()
    {
        MutableLongLongMap map = this.newWithKeysValues(1L, 2L, 2L, 3L, 3L, 4L, 4L, 5L);
        MutableLongLongMap map2 = SerializeTestHelper.serializeDeserialize(map);
        assertEquals(map, map2);
    }

    @Test
    public void serializeKeySet()
    {
        MutableLongLongMap map = this.newWithKeysValues(1L, 2L, 2L, 3L, 3L, 4L, 4L, 5L);
        LongSet set = SerializeTestHelper.serializeDeserialize(map.keySet());
        assertEquals(map.keySet(), set);
    }
}
