/*
 * Copyright (c) 2024 Goldman Sachs and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.impl.map.primitive;

import java.util.Arrays;
import java.util.NoSuchElementException;

import org.eclipse.collections.api.IntIterable;
import org.eclipse.collections.api.LazyIntIterable;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.block.function.primitive.IntToObjectFunction;
import org.eclipse.collections.api.factory.primitive.LongIntMaps;
import org.eclipse.collections.api.iterator.IntIterator;
import org.eclipse.collections.api.map.primitive.LongIntMap;
import org.eclipse.collections.api.map.primitive.ImmutableLongIntMap;
import org.eclipse.collections.api.map.primitive.MutableLongIntMap;
import org.eclipse.collections.api.set.primitive.MutableIntSet;
import org.eclipse.collections.api.tuple.primitive.LongIntPair;
import org.eclipse.collections.impl.bag.mutable.primitive.IntHashBag;
import org.eclipse.collections.impl.block.factory.primitive.IntPredicates;
import org.eclipse.collections.impl.factory.Bags;
import org.eclipse.collections.impl.factory.Lists;
import org.eclipse.collections.impl.factory.primitive.IntBags;
import org.eclipse.collections.impl.list.mutable.primitive.LongArrayList;
import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;
import org.eclipse.collections.impl.map.mutable.UnifiedMap;
import org.eclipse.collections.impl.map.mutable.primitive.LongIntHashMap;
import org.eclipse.collections.impl.set.mutable.primitive.IntHashSet;
import org.eclipse.collections.impl.set.mutable.primitive.LongHashSet;
import org.eclipse.collections.impl.test.Verify;
import org.eclipse.collections.impl.tuple.primitive.PrimitiveTuples;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * This file was automatically generated from template file abstractPrimitivePrimitiveMapTestCase.stg.
 */
public abstract class AbstractLongIntMapTestCase
{
    protected final LongIntMap map = this.classUnderTest();

    protected abstract LongIntMap classUnderTest();

    protected abstract LongIntMap newWithKeysValues(long key1, int value1);

    protected abstract LongIntMap newWithKeysValues(long key1, int value1, long key2, int value2);

    protected abstract LongIntMap newWithKeysValues(long key1, int value1, long key2, int value2, long key3, int value3);

    protected abstract LongIntMap newWithKeysValues(long key1, int value1, long key2, int value2, long key3, int value3, long key4, int value4);

    protected abstract LongIntMap getEmptyMap();

    @Test
    public void keySet()
    {
        Verify.assertEmpty(this.getEmptyMap().keySet());
        assertEquals(LongHashSet.newSetWith(0L), this.newWithKeysValues(0L, 0).keySet());
        assertEquals(LongHashSet.newSetWith(0L, 31L, 32L),
                this.newWithKeysValues(0L, 0, 31L, 31, 32L, 32).keySet());
    }

    @Test
    public void values()
    {
        Verify.assertEmpty(this.getEmptyMap().values());

        LongIntMap map = this.newWithKeysValues(0L, 0);
        Verify.assertSize(1, map.values());
        assertTrue(map.values().contains(0));

        LongIntMap map1 = this.newWithKeysValues(0L, 0, 31L, 31, 32L, 32);
        Verify.assertSize(3, map1.values());
        assertTrue(map1.values().contains(0));
        assertTrue(map1.values().contains(31));
        assertTrue(map1.values().contains(32));
    }

    @Test
    public void get()
    {
        assertEquals(0L, this.map.get(0L));
        assertEquals(31L, this.map.get(31L));
        assertEquals(32L, this.map.get(32L));

        assertEquals(0L, this.map.get(1L));
        assertEquals(0L, this.map.get(33L));
    }

    @Test
    public void getIfAbsent()
    {
        assertEquals(0L, this.map.getIfAbsent(0L, 5));
        assertEquals(31L, this.map.getIfAbsent(31L, 5));
        assertEquals(32L, this.map.getIfAbsent(32L, 5));
    }

    @Test
    public void getOrThrow()
    {
        assertEquals(0L, this.map.getOrThrow(0L));
        assertEquals(31L, this.map.getOrThrow(31L));
        assertEquals(32L, this.map.getOrThrow(32L));

        assertThrows(IllegalStateException.class, () -> this.map.getOrThrow(1L));
        assertThrows(IllegalStateException.class, () -> this.map.getOrThrow(33L));
    }

    @Test
    public void containsKey()
    {
        assertTrue(this.map.containsKey(0L));
        assertTrue(this.map.containsKey(31L));
        assertTrue(this.map.containsKey(32L));
        assertFalse(this.map.containsKey(1L));
        assertFalse(this.map.containsKey(5L));
        assertFalse(this.map.containsKey(35L));
    }

    @Test
    public void containsValue()
    {
        assertTrue(this.map.containsValue(0));
        assertTrue(this.map.containsValue(31));
        assertTrue(this.map.containsValue(32));
    }

    @Test
    public void contains()
    {
        assertTrue(this.map.contains(0));
        assertTrue(this.map.contains(31));
        assertTrue(this.map.contains(32));
    }

    @Test
    public void containsAll()
    {
        assertTrue(this.map.containsAll(0, 31, 32));
        assertFalse(this.map.containsAll(0, 31, 35));
        assertTrue(this.map.containsAll());
    }

    @Test
    public void containsAll_Iterable()
    {
        assertTrue(this.map.containsAll(IntArrayList.newListWith(0, 31, 32)));
        assertFalse(this.map.containsAll(IntArrayList.newListWith(0, 31, 35)));
        assertTrue(this.map.containsAll(new IntArrayList()));
    }

    @Test
    public void size()
    {
        assertEquals(0, this.getEmptyMap().size());
        assertEquals(1, this.newWithKeysValues(0L, 0).size());
        assertEquals(1, this.newWithKeysValues(1L, 1).size());

        assertEquals(2, this.newWithKeysValues(1L, 1, 5L, 5).size());
        assertEquals(2, this.newWithKeysValues(0L, 0, 5L, 5).size());
        assertEquals(3, this.newWithKeysValues(1L, 1, 0L, 0, 5L, 5).size());
        assertEquals(2, this.newWithKeysValues(6L, 6, 5L, 5).size());
    }

    @Test
    public void isEmpty()
    {
        assertTrue(this.getEmptyMap().isEmpty());
        assertFalse(this.map.isEmpty());
        assertFalse(this.newWithKeysValues(1L, 1).isEmpty());
        assertFalse(this.newWithKeysValues(0L, 0).isEmpty());
        assertFalse(this.newWithKeysValues(50L, 50).isEmpty());
    }

    @Test
    public void notEmpty()
    {
        assertFalse(this.getEmptyMap().notEmpty());
        assertTrue(this.map.notEmpty());
        assertTrue(this.newWithKeysValues(1L, 1).notEmpty());
        assertTrue(this.newWithKeysValues(0L, 0).notEmpty());
        assertTrue(this.newWithKeysValues(50L, 50).notEmpty());
    }

    @Test
    public void testEquals()
    {
        LongIntMap map1 = this.newWithKeysValues(0L, 0, 1L, 1, 32L, 32);
        LongIntMap map2 = this.newWithKeysValues(32L, 32, 0L, 0, 1L, 1);
        LongIntMap map3 = this.newWithKeysValues(0L, 0, 1L, 2, 32L, 32);
        LongIntMap map4 = this.newWithKeysValues(0L, 1, 1L, 1, 32L, 32);
        LongIntMap map5 = this.newWithKeysValues(0L, 0, 1L, 1, 32L, 33);
        LongIntMap map6 = this.newWithKeysValues(50L, 0, 60L, 1, 70L, 33);
        LongIntMap map7 = this.newWithKeysValues(50L, 0, 60L, 1);
        LongIntMap map8 = this.newWithKeysValues(0L, 0, 1L, 1);
        LongIntMap map9 = this.newWithKeysValues(0L, 0);

        Verify.assertEqualsAndHashCode(map1, map2);
        Verify.assertPostSerializedEqualsAndHashCode(map1);
        Verify.assertPostSerializedEqualsAndHashCode(map6);
        Verify.assertPostSerializedEqualsAndHashCode(map8);
        Verify.assertPostSerializedEqualsAndHashCode(this.getEmptyMap());
        assertNotEquals(map1, map3);
        assertNotEquals(this.getEmptyMap(), map3);
        assertNotEquals(map9, this.getEmptyMap());
        assertNotEquals(this.getEmptyMap(), map9);
        assertNotEquals(IntArrayList.newListWith(0), map9);
        assertNotEquals(map1, map4);
        assertNotEquals(map1, map5);
        assertNotEquals(map7, map6);
        assertNotEquals(map7, map8);

        assertEquals(map1, LongIntMaps.mutable.ofAll(map1));
        assertEquals(map1, LongIntMaps.immutable.ofAll(map1));
    }

    @Test
    public void testHashCode()
    {
        assertEquals(
                UnifiedMap.newWithKeysValues(0L, 0, 1L, 1, 32L, 32).hashCode(),
                this.newWithKeysValues(32L, 32, 0L, 0, 1L, 1).hashCode());
        assertEquals(
                UnifiedMap.newWithKeysValues(50L, 0, 60L, 1, 70L, 33).hashCode(),
                this.newWithKeysValues(50L, 0, 60L, 1, 70L, 33).hashCode());
        assertEquals(UnifiedMap.newMap().hashCode(), this.getEmptyMap().hashCode());
        assertEquals(UnifiedMap.newWithKeysValues(1L, 2).hashCode(), this.newWithKeysValues(1L, 2).hashCode());
    }

    @Test
    public void testToString()
    {
        assertEquals("{}", this.getEmptyMap().toString());
        assertEquals("{0=0}", this.newWithKeysValues(0L, 0).toString());
        assertEquals("{1=1}", this.newWithKeysValues(1L, 1).toString());
        assertEquals("{5=5}", this.newWithKeysValues(5L, 5).toString());

        LongIntMap map1 = this.newWithKeysValues(0L, 0, 1L, 1);
        assertTrue(
                "{0=0, 1=1}".equals(map1.toString())
                        || "{1=1, 0=0}".equals(map1.toString()), map1.toString());

        LongIntMap map2 = this.newWithKeysValues(1L, 1, 32L, 32);
        assertTrue(
                "{1=1, 32=32}".equals(map2.toString())
                        || "{32=32, 1=1}".equals(map2.toString()), map2.toString());

        LongIntMap map3 = this.newWithKeysValues(0L, 0, 32L, 32);
        assertTrue(
                "{0=0, 32=32}".equals(map3.toString())
                        || "{32=32, 0=0}".equals(map3.toString()), map3.toString());

        LongIntMap map4 = this.newWithKeysValues(32L, 32, 33L, 33);
        assertTrue(
                "{32=32, 33=33}".equals(map4.toString())
                        || "{33=33, 32=32}".equals(map4.toString()), map4.toString());
    }

    @Test
    public void forEach()
    {
        LongIntMap map0 = this.newWithKeysValues(0L, 1, 3L, 4);
        int[] sum0 = new int[1];
        map0.forEach(each -> sum0[0] += each);
        assertEquals(5L, sum0[0]);

        LongIntMap map1 = this.newWithKeysValues(1L, 2, 3L, 4);
        int[] sum1 = new int[1];
        map1.forEach(each -> sum1[0] += each);
        assertEquals(6L, sum1[0]);

        LongIntMap map01 = this.newWithKeysValues(0L, 1, 1L, 2);
        int[] sum01 = new int[1];
        map01.forEach(each -> sum01[0] += each);
        assertEquals(3L, sum01[0]);

        LongIntMap map = this.newWithKeysValues(3L, 4, 4L, 5);
        int[] sum = new int[1];
        map.forEach(each -> sum[0] += each);
        assertEquals(9L, sum[0]);

        LongIntMap map2 = this.getEmptyMap();
        int[] sum2 = new int[1];
        map2.forEach(each -> sum2[0] += each);
        assertEquals(0L, sum2[0]);

        LongIntMap map3 = this.newWithKeysValues(1L, 2);
        int[] sum3 = new int[1];
        map3.forEach(each -> sum3[0] += each);
        assertEquals(2L, sum3[0]);
    }

    @Test
    public void forEachValue()
    {
        LongIntMap map0 = this.newWithKeysValues(0L, 1, 3L, 4);
        int[] sum0 = new int[1];
        map0.forEachValue(each -> sum0[0] += each);
        assertEquals(5L, sum0[0]);

        LongIntMap map1 = this.newWithKeysValues(1L, 2, 3L, 4);
        int[] sum1 = new int[1];
        map1.forEachValue(each -> sum1[0] += each);
        assertEquals(6L, sum1[0]);

        LongIntMap map01 = this.newWithKeysValues(0L, 1, 1L, 2);
        int[] sum01 = new int[1];
        map01.forEachValue(each -> sum01[0] += each);
        assertEquals(3L, sum01[0]);

        LongIntMap map = this.newWithKeysValues(3L, 4, 4L, 5);
        int[] sum = new int[1];
        map.forEachValue(each -> sum[0] += each);
        assertEquals(9L, sum[0]);

        LongIntMap map2 = this.getEmptyMap();
        int[] sum2 = new int[1];
        map2.forEachValue(each -> sum2[0] += each);
        assertEquals(0L, sum2[0]);

        LongIntMap map3 = this.newWithKeysValues(1L, 2);
        int[] sum3 = new int[1];
        map3.forEachValue(each -> sum3[0] += each);
        assertEquals(2L, sum3[0]);
    }

    @Test
    public void forEachKey()
    {
        LongIntMap map0 = this.newWithKeysValues(0L, 1, 3L, 4);
        long[] sum0 = new long[1];
        map0.forEachKey(each -> sum0[0] += each);
        assertEquals(3L, sum0[0]);

        LongIntMap map1 = this.newWithKeysValues(1L, 2, 3L, 4);
        long[] sum1 = new long[1];
        map1.forEachKey(each -> sum1[0] += each);
        assertEquals(4L, sum1[0]);

        LongIntMap map01 = this.newWithKeysValues(0L, 1, 1L, 2);
        long[] sum01 = new long[1];
        map01.forEachKey(each -> sum01[0] += each);
        assertEquals(1L, sum01[0]);

        LongIntMap map = this.newWithKeysValues(3L, 4, 4L, 5);
        long[] sum = new long[1];
        map.forEachKey(each -> sum[0] += each);
        assertEquals(7L, sum[0]);

        LongIntMap map2 = this.getEmptyMap();
        long[] sum2 = new long[1];
        map2.forEachKey(each -> sum2[0] += each);
        assertEquals(0L, sum2[0]);

        LongIntMap map3 = this.newWithKeysValues(1L, 1);
        long[] sum3 = new long[1];
        map3.forEachKey(each -> sum3[0] += each);
        assertEquals(1L, sum3[0]);
    }

    @Test
    public void forEachKeyValue()
    {
        LongIntMap map0 = this.newWithKeysValues(0L, 1, 3L, 4);
        long[] sumKey0 = new long[1];
        int[] sumValue0 = new int[1];
        map0.forEachKeyValue((long eachKey, int eachValue) ->
        {
            sumKey0[0] += eachKey;
            sumValue0[0] += eachValue;
        });
        assertEquals(3L, sumKey0[0]);
        assertEquals(5L, sumValue0[0]);

        LongIntMap map1 = this.newWithKeysValues(1L, 2, 3L, 4);
        long[] sumKey1 = new long[1];
        int[] sumValue1 = new int[1];
        map1.forEachKeyValue((long eachKey, int eachValue) ->
        {
            sumKey1[0] += eachKey;
            sumValue1[0] += eachValue;
        });
        assertEquals(4L, sumKey1[0]);
        assertEquals(6L, sumValue1[0]);

        LongIntMap map01 = this.newWithKeysValues(0L, 1, 1L, 2);
        long[] sumKey01 = new long[1];
        int[] sumValue01 = new int[1];
        map01.forEachKeyValue((long eachKey, int eachValue) ->
        {
            sumKey01[0] += eachKey;
            sumValue01[0] += eachValue;
        });
        assertEquals(1L, sumKey01[0]);
        assertEquals(3L, sumValue01[0]);

        LongIntMap map = this.newWithKeysValues(3L, 4, 4L, 5);
        long[] sumKey = new long[1];
        int[] sumValue = new int[1];
        map.forEachKeyValue((long eachKey, int eachValue) ->
        {
            sumKey[0] += eachKey;
            sumValue[0] += eachValue;
        });
        assertEquals(7L, sumKey[0]);
        assertEquals(9L, sumValue[0]);

        LongIntMap map2 = this.getEmptyMap();
        long[] sumKey2 = new long[1];
        int[] sumValue2 = new int[1];
        map2.forEachKeyValue((long eachKey, int eachValue) ->
        {
            sumKey2[0] += eachKey;
            sumValue2[0] += eachValue;
        });
        assertEquals(0L, sumKey2[0]);
        assertEquals(0L, sumValue2[0]);

        LongIntMap map3 = this.newWithKeysValues(3L, 5);
        long[] sumKey3 = new long[1];
        int[] sumValue3 = new int[1];
        map3.forEachKeyValue((long eachKey, int eachValue) ->
        {
            sumKey3[0] += eachKey;
            sumValue3[0] += eachValue;
        });
        assertEquals(3L, sumKey3[0]);
        assertEquals(5L, sumValue3[0]);
    }

    @Test
    public void injectIntoKeyValue()
    {
        LongIntMap map0 = this.newWithKeysValues(0L, 1, 3L, 4);

        Long sum0 = map0.injectIntoKeyValue(Long.valueOf(0), (Long sum, long eachKey, int eachValue) ->
        {
            return Long.valueOf((long) (sum + eachKey + eachValue));
        });
        assertEquals(Long.valueOf(8), sum0);

        LongIntMap copy = map0.injectIntoKeyValue(LongIntMaps.mutable.empty(), MutableLongIntMap::withKeyValue);
        assertEquals(map0, copy);
    }

    @Test
    public void makeString()
    {
        assertEquals("", this.getEmptyMap().makeString());
        assertEquals("", this.getEmptyMap().makeString(", "));
        assertEquals("[]", this.getEmptyMap().makeString("[", "/", "]"));
        assertEquals("0", this.newWithKeysValues(0L, 0).makeString());
        assertEquals("0", this.newWithKeysValues(0L, 0).makeString(", "));
        assertEquals("[0]", this.newWithKeysValues(0L, 0).makeString("[", "/", "]"));
        assertEquals("1", this.newWithKeysValues(1L, 1).makeString());
        assertEquals("5", this.newWithKeysValues(5L, 5).makeString());

        LongIntMap map1 = this.newWithKeysValues(0L, 0, 1L, 1);
        assertTrue(
                "0, 1".equals(map1.makeString())
                        || "1, 0".equals(map1.makeString()), map1.makeString());

        LongIntMap map2 = this.newWithKeysValues(1L, 1, 32L, 32);
        assertTrue(
                "[1/32]".equals(map2.makeString("[", "/", "]"))
                        || "[32/1]".equals(map2.makeString("[", "/", "]")), map2.makeString("[", "/", "]"));

        LongIntMap map3 = this.newWithKeysValues(0L, 0, 32L, 32);
        assertTrue(
                "0~32".equals(map3.makeString("~"))
                        || "32~0".equals(map3.makeString("~")), map3.makeString("~"));

        LongIntMap map4 = this.newWithKeysValues(32L, 32, 33L, 33);
        assertTrue(
                "[32, 33]".equals(map4.makeString("[", ", ", "]"))
                        || "[33, 32]".equals(map4.makeString("[", ", ", "]")), map4.makeString("[", ", ", "]"));
    }

    @Test
    public void appendString()
    {
        Appendable appendable = new StringBuilder();
        this.getEmptyMap().appendString(appendable);
        assertEquals("", appendable.toString());

        this.getEmptyMap().appendString(appendable, "/");
        assertEquals("", appendable.toString());

        this.getEmptyMap().appendString(appendable, "{", "/", "}");
        assertEquals("{}", appendable.toString());

        Appendable appendable0 = new StringBuilder();
        this.newWithKeysValues(0L, 0).appendString(appendable0);
        assertEquals("0", appendable0.toString());

        Appendable appendable01 = new StringBuilder();
        this.newWithKeysValues(0L, 0).appendString(appendable01, "/");
        assertEquals("0", appendable01.toString());

        Appendable appendable02 = new StringBuilder();
        this.newWithKeysValues(0L, 0).appendString(appendable02, "{", "/", "}");
        assertEquals("{0}", appendable02.toString());

        Appendable appendable1 = new StringBuilder();
        this.newWithKeysValues(1L, 1).appendString(appendable1);
        assertEquals("1", appendable1.toString());

        Appendable appendable2 = new StringBuilder();
        this.newWithKeysValues(5L, 5).appendString(appendable2);
        assertEquals("5", appendable2.toString());

        Appendable appendable3 = new StringBuilder();
        LongIntMap map1 = this.newWithKeysValues(0L, 0, 1L, 1);
        map1.appendString(appendable3);
        assertTrue(
                "0, 1".equals(appendable3.toString())
                        || "1, 0".equals(appendable3.toString()), appendable3.toString());

        Appendable appendable4 = new StringBuilder();
        LongIntMap map2 = this.newWithKeysValues(1L, 1, 32L, 32);
        map2.appendString(appendable4, "[", "/", "]");
        assertTrue(
                "[1/32]".equals(appendable4.toString())
                        || "[32/1]".equals(appendable4.toString()), appendable4.toString());

        Appendable appendable5 = new StringBuilder();
        LongIntMap map3 = this.newWithKeysValues(1L, 1, 32L, 32);
        map3.appendString(appendable5, "[", "/", "]");
        assertTrue(
                "[1/32]".equals(appendable5.toString())
                        || "[32/1]".equals(appendable5.toString()), appendable5.toString());

        Appendable appendable6 = new StringBuilder();
        map1.appendString(appendable6, "/");
        assertTrue(
                "0/1".equals(appendable6.toString())
                        || "1/0".equals(appendable6.toString()), appendable6.toString());
    }

    @Test
    public void select()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        LongIntMap actual1 = map.select((long key, int value) -> key == 1L || value == 3);
        assertEquals(LongIntHashMap.newWithKeysValues(1L, 1, 3L, 3), actual1);
        LongIntMap actual2 = map.select((long key, int value) -> key == 0L || value == 2);
        assertEquals(LongIntHashMap.newWithKeysValues(0L, 0, 2L, 2), actual2);
    }

    @Test
    public void reject()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        LongIntMap actual1 = map.reject((long key, int value) -> key == 1L || value == 3);
        assertEquals(LongIntHashMap.newWithKeysValues(0L, 0, 2L, 2), actual1);
        LongIntMap actual2 = map.reject((long key, int value) -> key == 0L || value == 2);
        assertEquals(LongIntHashMap.newWithKeysValues(1L, 1, 3L, 3), actual2);
    }

    @Test
    public void select_value()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        IntIterable actual1 = map.select(IntPredicates.greaterThan(1));
        assertEquals(IntBags.immutable.with(2, 3), actual1);
        IntIterable actual2 = map.select(IntPredicates.lessThan(2));
        assertEquals(IntBags.immutable.with(0, 1), actual2);
    }

    @Test
    public void reject_value()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        IntIterable actual1 = map.reject(IntPredicates.lessThan(2));
        assertEquals(IntBags.immutable.with(2, 3), actual1);
        IntIterable actual2 = map.reject(IntPredicates.greaterThan(1));
        assertEquals(IntBags.immutable.with(0, 1), actual2);
    }

    @Test
    public void collect()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);

        IntToObjectFunction<Integer> function = parameter -> parameter + 1;
        assertEquals(Bags.immutable.with(1, 2, 3, 4), map.collect(function));
        assertEquals(Bags.immutable.empty(), this.getEmptyMap().collect(function));
        assertEquals(Bags.immutable.with(2), this.newWithKeysValues(1L, 1).collect(function));
    }

    @Test
    public void count()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        assertEquals(2, map.count(IntPredicates.greaterThan(1)));
        assertEquals(2, map.count(IntPredicates.lessThan(2)));
    }

    @Test
    public void detectIfNone_value()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        int resultNotFound = map.detectIfNone(IntPredicates.greaterThan(5), 5);
        assertEquals(5, resultNotFound);

        assertEquals(5, this.getEmptyMap().detectIfNone(IntPredicates.equal(0), 5));
        assertEquals(5, this.newWithKeysValues(1L, 1).detectIfNone(IntPredicates.equal(0), 5));
        assertEquals(1, this.newWithKeysValues(1L, 1).detectIfNone(IntPredicates.equal(1), 5));
        assertEquals(0, map.detectIfNone(IntPredicates.equal(0), 5));
        assertEquals(1, map.detectIfNone(IntPredicates.equal(1), 5));
        assertEquals(2, map.detectIfNone(IntPredicates.equal(2), 5));
    }

    @Test
    public void anySatisfy()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        assertFalse(this.getEmptyMap().anySatisfy(IntPredicates.equal(0)));
        assertFalse(this.newWithKeysValues(1L, 1).anySatisfy(IntPredicates.equal(0)));
        assertTrue(this.newWithKeysValues(1L, 1).anySatisfy(IntPredicates.equal(1)));
        assertTrue(map.anySatisfy(IntPredicates.equal(0)));
        assertTrue(map.anySatisfy(IntPredicates.equal(1)));
        assertTrue(map.anySatisfy(IntPredicates.equal(2)));
        assertFalse(map.anySatisfy(IntPredicates.greaterThan(5)));
    }

    @Test
    public void allSatisfy()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        assertTrue(this.getEmptyMap().allSatisfy(IntPredicates.equal(0)));
        assertFalse(this.newWithKeysValues(1L, 1).allSatisfy(IntPredicates.equal(0)));
        assertTrue(this.newWithKeysValues(1L, 1).allSatisfy(IntPredicates.equal(1)));
        assertFalse(map.allSatisfy(IntPredicates.equal(0)));
        assertFalse(map.allSatisfy(IntPredicates.equal(1)));
        assertFalse(map.allSatisfy(IntPredicates.equal(2)));
        assertTrue(map.allSatisfy(IntPredicates.lessThan(5)));
        LongIntMap map1 = this.newWithKeysValues(2L, 2, 3L, 3);
        assertFalse(map1.allSatisfy(IntPredicates.equal(0)));
    }

    @Test
    public void allSatisfyKeyValue()
    {
        assertTrue(this.getEmptyMap().allSatisfyKeyValue((k, v) -> IntPredicates.equal(v).accept((int) k)));
        LongIntMap map1 = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        assertTrue(map1.allSatisfyKeyValue((k, v) -> IntPredicates.equal(v).accept((int) k)));
        assertFalse(map1.allSatisfyKeyValue((k, v) -> IntPredicates.lessThan(v).accept((int) k)));
        LongIntMap map2 = this.newWithKeysValues(0L, 0);
        assertTrue(map2.allSatisfyKeyValue((k, v) -> IntPredicates.equal(v).accept((int) k)));
        assertFalse(map2.allSatisfyKeyValue((k, v) -> IntPredicates.lessThan(v).accept((int) k)));
    }

    @Test
    public void noneSatisfy()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        assertTrue(this.getEmptyMap().noneSatisfy(IntPredicates.equal(0)));
        assertTrue(this.newWithKeysValues(1L, 1).noneSatisfy(IntPredicates.equal(0)));
        assertFalse(this.newWithKeysValues(1L, 1).noneSatisfy(IntPredicates.equal(1)));
        assertFalse(map.noneSatisfy(IntPredicates.equal(0)));
        assertFalse(map.noneSatisfy(IntPredicates.equal(1)));
        assertFalse(map.noneSatisfy(IntPredicates.equal(2)));
        assertTrue(map.noneSatisfy(IntPredicates.lessThan(0)));
    }

    @Test
    public void max()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        assertEquals(3, map.max());
        assertEquals(3, this.newWithKeysValues(3L, 3).max());
    }

    @Test
    public void min()
    {
        LongIntMap map = this.newWithKeysValues(1L, 1, 2L, 2, 3L, 3, 0L, 0);
        assertEquals(0, map.min());
        assertEquals(3, this.newWithKeysValues(3L, 3).min());
    }

    @Test
    public void max_empty_throws()
    {
        assertThrows(NoSuchElementException.class, () -> this.getEmptyMap().max());
    }

    @Test
    public void min_empty_throws()
    {
        assertThrows(NoSuchElementException.class, () -> this.getEmptyMap().min());
    }

    @Test
    public void minIfEmpty()
    {
        assertEquals(5L, this.getEmptyMap().minIfEmpty(5));
        assertEquals(0L, this.getEmptyMap().minIfEmpty(0));
        LongIntMap map = this.newWithKeysValues(1L, 1, 0L, 0, 9L, 9, 7L, 7);
        assertEquals(0L, map.minIfEmpty(5));
        assertEquals(3, this.newWithKeysValues(3L, 3).maxIfEmpty(5));
    }

    @Test
    public void maxIfEmpty()
    {
        assertEquals(5L, this.getEmptyMap().maxIfEmpty(5));
        assertEquals(0L, this.getEmptyMap().maxIfEmpty(0));
        LongIntMap map = this.newWithKeysValues(1L, 1, 0L, 0, 9L, 9, 7L, 7);
        assertEquals(9L, map.maxIfEmpty(5));
        assertEquals(3, this.newWithKeysValues(3L, 3).minIfEmpty(5));
    }

    @Test
    public void sum()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        assertEquals(6, map.sum());
        LongIntMap map2 = this.newWithKeysValues(2L, 2, 3L, 3, 4L, 4);
        assertEquals(9, map2.sum());
        LongIntMap map3 = this.newWithKeysValues(2L, 2);
        assertEquals(2, map3.sum());
    }

    @Test
    public void average()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        assertEquals(1.5, map.average(), 0.0);
        LongIntMap map1 = this.newWithKeysValues(1L, 1);
        assertEquals(1.0, map1.average(), 0.0);
    }

    @Test
    public void averageThrowsOnEmpty()
    {
        assertThrows(ArithmeticException.class, () -> this.getEmptyMap().average());
    }

    @Test
    public void median()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        assertEquals(1.5, map.median(), 0.0);
        LongIntMap map2 = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2);
        assertEquals(1.0, map2.median(), 0.0);
        LongIntMap map3 = this.newWithKeysValues(1L, 1);
        assertEquals(1.0, map3.median(), 0.0);
    }

    @Test
    public void medianThrowsOnEmpty()
    {
        assertThrows(ArithmeticException.class, () -> this.getEmptyMap().median());
    }

    @Test
    public void toList()
    {
        assertEquals(IntArrayList.newListWith(0), this.newWithKeysValues(0L, 0).toList());
        assertEquals(IntArrayList.newListWith(1), this.newWithKeysValues(1L, 1).toList());
        assertEquals(IntArrayList.newListWith(2), this.newWithKeysValues(2L, 2).toList());
        assertTrue(this.newWithKeysValues(2L, 2, 3L, 3).toList().equals(IntArrayList.newListWith(2, 3))
                || this.newWithKeysValues(2L, 2, 3L, 3).toList().equals(IntArrayList.newListWith(3, 2)));
    }

    @Test
    public void toSortedList()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        assertEquals(IntArrayList.newListWith(0, 1, 2, 3), map.toSortedList());
        assertEquals(IntArrayList.newListWith(), this.getEmptyMap().toSortedList());
        assertEquals(IntArrayList.newListWith(1), this.newWithKeysValues(1L, 1).toSortedList());
    }

    @Test
    public void toSet()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        assertEquals(IntHashSet.newSetWith(0, 1, 2, 3), map.toSet());
        assertEquals(IntHashSet.newSetWith(), this.getEmptyMap().toSet());
        assertEquals(IntHashSet.newSetWith(1), this.newWithKeysValues(1L, 1).toSet());
    }

    @Test
    public void toBag()
    {
        LongIntMap map = this.newWithKeysValues(0L, 0, 1L, 1, 2L, 2, 3L, 3);
        assertEquals(IntHashBag.newBagWith(0, 1, 2, 3), map.toBag());
        assertEquals(IntHashBag.newBagWith(), this.getEmptyMap().toBag());
        assertEquals(IntHashBag.newBagWith(1), this.newWithKeysValues(1L, 1).toBag());
    }

    @Test
    public void intIterator()
    {
        MutableIntSet expected = IntHashSet.newSetWith(0, 31, 32);
        MutableIntSet actual = IntHashSet.newSetWith();

        IntIterator iterator = this.map.intIterator();
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertFalse(iterator.hasNext());

        assertEquals(expected, actual);
        assertThrows(NoSuchElementException.class, iterator::next);
        assertThrows(NoSuchElementException.class, () -> this.getEmptyMap().intIterator().next());
    }

    @Test
    public void asLazy()
    {
        LazyIntIterable lazy = this.map.asLazy();
        assertTrue(lazy.toList().containsAll(0, 31, 32));
    }

    @Test
    public void keysView()
    {
        assertEquals(LongArrayList.newListWith(0L, 31L, 32L), this.map.keysView().toSortedList());
    }

    @Test
    public void keyValuesView()
    {
        MutableBag<LongIntPair> expected = Bags.mutable.of();
        this.map.forEachKeyValue((long key, int value) -> expected.add(PrimitiveTuples.pair(key, value)));
        assertEquals(expected, this.map.keyValuesView().toBag());
    }

    @Test
    public void toSortedArray()
    {
        assertTrue(Arrays.equals(new int[]{0, 31, 32}, this.map.toSortedArray()));
    }

    @Test
    public void toArray()
    {
        LongIntMap map = this.newWithKeysValues(1L, 1, 2L, 2);
        int[] array = map.toArray();
        assertTrue(Arrays.equals(new int[]{1, 2}, array)
                || Arrays.equals(new int[]{2, 1}, array));
        assertEquals(0, this.getEmptyMap().toArray().length);
        assertTrue(Arrays.equals(new int[]{1}, this.newWithKeysValues(1L, 1).toArray()));
    }

    @Test
    public void toImmutable()
    {
        assertEquals(this.classUnderTest(), this.classUnderTest().toImmutable());
        Verify.assertInstanceOf(ImmutableLongIntMap.class, this.classUnderTest().toImmutable());
    }

    @Test
    public void chunk()
    {
        IntIterable iterable = this.newWithKeysValues(1L, 1, 2L, 2, 3L, 3);
        assertEquals(
                Lists.mutable.with(
                        IntBags.mutable.with(1),
                        IntBags.mutable.with(2),
                        IntBags.mutable.with(3)).toSet(),
                iterable.chunk(1).toSet());
        assertTrue(
                Lists.mutable.with(
                        IntBags.mutable.with(1, 2),
                        IntBags.mutable.with(3)).toSet().equals(iterable.chunk(2).toSet())
                || Lists.mutable.with(
                        IntBags.mutable.with(2, 3),
                        IntBags.mutable.with(1)).toSet().equals(iterable.chunk(2).toSet())
                || Lists.mutable.with(
                        IntBags.mutable.with(1, 3),
                        IntBags.mutable.with(2)).toSet().equals(iterable.chunk(2).toSet()));
        assertEquals(
                Lists.mutable.with(
                        IntBags.mutable.with(1, 2, 3)).toSet(),
                iterable.chunk(3).toSet());
        assertEquals(
                Lists.mutable.with(IntBags.mutable.with(1, 2, 3)).toSet(),
                iterable.chunk(4).toSet());
        assertEquals(
                Lists.mutable.with(IntBags.mutable.with(1)).toSet(),
                this.newWithKeysValues(1L, 1).chunk(1).toSet());

        Verify.assertIterablesEqual(Lists.mutable.empty(), this.getEmptyMap().chunk(1));

        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(0));
        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(-1));
        assertThrows(IllegalArgumentException.class, () -> this.newWithKeysValues(1L, 1).chunk(-1));
    }
}
