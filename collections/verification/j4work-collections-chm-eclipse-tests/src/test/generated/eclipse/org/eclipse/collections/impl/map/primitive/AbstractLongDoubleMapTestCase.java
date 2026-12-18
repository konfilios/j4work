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

import org.eclipse.collections.api.DoubleIterable;
import org.eclipse.collections.api.LazyDoubleIterable;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.block.function.primitive.DoubleToObjectFunction;
import org.eclipse.collections.api.factory.primitive.LongDoubleMaps;
import org.eclipse.collections.api.iterator.DoubleIterator;
import org.eclipse.collections.api.map.primitive.LongDoubleMap;
import org.eclipse.collections.api.map.primitive.ImmutableLongDoubleMap;
import org.eclipse.collections.api.map.primitive.MutableLongDoubleMap;
import org.eclipse.collections.api.set.primitive.MutableDoubleSet;
import org.eclipse.collections.api.tuple.primitive.LongDoublePair;
import org.eclipse.collections.impl.bag.mutable.primitive.DoubleHashBag;
import org.eclipse.collections.impl.block.factory.primitive.DoublePredicates;
import org.eclipse.collections.impl.factory.Bags;
import org.eclipse.collections.impl.factory.Lists;
import org.eclipse.collections.impl.factory.primitive.DoubleBags;
import org.eclipse.collections.impl.list.mutable.primitive.LongArrayList;
import org.eclipse.collections.impl.list.mutable.primitive.DoubleArrayList;
import org.eclipse.collections.impl.map.mutable.UnifiedMap;
import org.eclipse.collections.impl.map.mutable.primitive.LongDoubleHashMap;
import org.eclipse.collections.impl.set.mutable.primitive.DoubleHashSet;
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
public abstract class AbstractLongDoubleMapTestCase
{
    protected final LongDoubleMap map = this.classUnderTest();

    protected abstract LongDoubleMap classUnderTest();

    protected abstract LongDoubleMap newWithKeysValues(long key1, double value1);

    protected abstract LongDoubleMap newWithKeysValues(long key1, double value1, long key2, double value2);

    protected abstract LongDoubleMap newWithKeysValues(long key1, double value1, long key2, double value2, long key3, double value3);

    protected abstract LongDoubleMap newWithKeysValues(long key1, double value1, long key2, double value2, long key3, double value3, long key4, double value4);

    protected abstract LongDoubleMap getEmptyMap();

    @Test
    public void keySet()
    {
        Verify.assertEmpty(this.getEmptyMap().keySet());
        assertEquals(LongHashSet.newSetWith(0L), this.newWithKeysValues(0L, 0.0).keySet());
        assertEquals(LongHashSet.newSetWith(0L, 31L, 32L),
                this.newWithKeysValues(0L, 0.0, 31L, 31.0, 32L, 32.0).keySet());
    }

    @Test
    public void values()
    {
        Verify.assertEmpty(this.getEmptyMap().values());

        LongDoubleMap map = this.newWithKeysValues(0L, 0.0);
        Verify.assertSize(1, map.values());
        assertTrue(map.values().contains(0.0));

        LongDoubleMap map1 = this.newWithKeysValues(0L, 0.0, 31L, 31.0, 32L, 32.0);
        Verify.assertSize(3, map1.values());
        assertTrue(map1.values().contains(0.0));
        assertTrue(map1.values().contains(31.0));
        assertTrue(map1.values().contains(32.0));
    }

    @Test
    public void get()
    {
        assertEquals(0.0, this.map.get(0L), 0.0);
        assertEquals(31.0, this.map.get(31L), 0.0);
        assertEquals(32.0, this.map.get(32L), 0.0);

        assertEquals(0.0, this.map.get(1L), 0.0);
        assertEquals(0.0, this.map.get(33L), 0.0);
    }

    @Test
    public void getIfAbsent()
    {
        assertEquals(0.0, this.map.getIfAbsent(0L, 5.0), 0.0);
        assertEquals(31.0, this.map.getIfAbsent(31L, 5.0), 0.0);
        assertEquals(32.0, this.map.getIfAbsent(32L, 5.0), 0.0);
    }

    @Test
    public void getOrThrow()
    {
        assertEquals(0.0, this.map.getOrThrow(0L), 0.0);
        assertEquals(31.0, this.map.getOrThrow(31L), 0.0);
        assertEquals(32.0, this.map.getOrThrow(32L), 0.0);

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
        assertTrue(this.map.containsValue(0.0));
        assertTrue(this.map.containsValue(31.0));
        assertTrue(this.map.containsValue(32.0));
    }

    @Test
    public void contains()
    {
        assertTrue(this.map.contains(0.0));
        assertTrue(this.map.contains(31.0));
        assertTrue(this.map.contains(32.0));
    }

    @Test
    public void containsAll()
    {
        assertTrue(this.map.containsAll(0.0, 31.0, 32.0));
        assertFalse(this.map.containsAll(0.0, 31.0, 35.0));
        assertTrue(this.map.containsAll());
    }

    @Test
    public void containsAll_Iterable()
    {
        assertTrue(this.map.containsAll(DoubleArrayList.newListWith(0.0, 31.0, 32.0)));
        assertFalse(this.map.containsAll(DoubleArrayList.newListWith(0.0, 31.0, 35.0)));
        assertTrue(this.map.containsAll(new DoubleArrayList()));
    }

    @Test
    public void size()
    {
        assertEquals(0, this.getEmptyMap().size());
        assertEquals(1, this.newWithKeysValues(0L, 0.0).size());
        assertEquals(1, this.newWithKeysValues(1L, 1.0).size());

        assertEquals(2, this.newWithKeysValues(1L, 1.0, 5L, 5.0).size());
        assertEquals(2, this.newWithKeysValues(0L, 0.0, 5L, 5.0).size());
        assertEquals(3, this.newWithKeysValues(1L, 1.0, 0L, 0.0, 5L, 5.0).size());
        assertEquals(2, this.newWithKeysValues(6L, 6.0, 5L, 5.0).size());
    }

    @Test
    public void isEmpty()
    {
        assertTrue(this.getEmptyMap().isEmpty());
        assertFalse(this.map.isEmpty());
        assertFalse(this.newWithKeysValues(1L, 1.0).isEmpty());
        assertFalse(this.newWithKeysValues(0L, 0.0).isEmpty());
        assertFalse(this.newWithKeysValues(50L, 50.0).isEmpty());
    }

    @Test
    public void notEmpty()
    {
        assertFalse(this.getEmptyMap().notEmpty());
        assertTrue(this.map.notEmpty());
        assertTrue(this.newWithKeysValues(1L, 1.0).notEmpty());
        assertTrue(this.newWithKeysValues(0L, 0.0).notEmpty());
        assertTrue(this.newWithKeysValues(50L, 50.0).notEmpty());
    }

    @Test
    public void testEquals()
    {
        LongDoubleMap map1 = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 32L, 32.0);
        LongDoubleMap map2 = this.newWithKeysValues(32L, 32.0, 0L, 0.0, 1L, 1.0);
        LongDoubleMap map3 = this.newWithKeysValues(0L, 0.0, 1L, 2.0, 32L, 32.0);
        LongDoubleMap map4 = this.newWithKeysValues(0L, 1.0, 1L, 1.0, 32L, 32.0);
        LongDoubleMap map5 = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 32L, 33.0);
        LongDoubleMap map6 = this.newWithKeysValues(50L, 0.0, 60L, 1.0, 70L, 33.0);
        LongDoubleMap map7 = this.newWithKeysValues(50L, 0.0, 60L, 1.0);
        LongDoubleMap map8 = this.newWithKeysValues(0L, 0.0, 1L, 1.0);
        LongDoubleMap map9 = this.newWithKeysValues(0L, 0.0);

        Verify.assertEqualsAndHashCode(map1, map2);
        Verify.assertPostSerializedEqualsAndHashCode(map1);
        Verify.assertPostSerializedEqualsAndHashCode(map6);
        Verify.assertPostSerializedEqualsAndHashCode(map8);
        Verify.assertPostSerializedEqualsAndHashCode(this.getEmptyMap());
        assertNotEquals(map1, map3);
        assertNotEquals(this.getEmptyMap(), map3);
        assertNotEquals(map9, this.getEmptyMap());
        assertNotEquals(this.getEmptyMap(), map9);
        assertNotEquals(DoubleArrayList.newListWith(0.0), map9);
        assertNotEquals(map1, map4);
        assertNotEquals(map1, map5);
        assertNotEquals(map7, map6);
        assertNotEquals(map7, map8);

        assertEquals(map1, LongDoubleMaps.mutable.ofAll(map1));
        assertEquals(map1, LongDoubleMaps.immutable.ofAll(map1));
    }

    @Test
    public void testHashCode()
    {
        assertEquals(
                UnifiedMap.newWithKeysValues(0L, 0.0, 1L, 1.0, 32L, 32.0).hashCode(),
                this.newWithKeysValues(32L, 32.0, 0L, 0.0, 1L, 1.0).hashCode());
        assertEquals(
                UnifiedMap.newWithKeysValues(50L, 0.0, 60L, 1.0, 70L, 33.0).hashCode(),
                this.newWithKeysValues(50L, 0.0, 60L, 1.0, 70L, 33.0).hashCode());
        assertEquals(UnifiedMap.newMap().hashCode(), this.getEmptyMap().hashCode());
        assertEquals(UnifiedMap.newWithKeysValues(1L, 2.0).hashCode(), this.newWithKeysValues(1L, 2.0).hashCode());
    }

    @Test
    public void testToString()
    {
        assertEquals("{}", this.getEmptyMap().toString());
        assertEquals("{0=0.0}", this.newWithKeysValues(0L, 0.0).toString());
        assertEquals("{1=1.0}", this.newWithKeysValues(1L, 1.0).toString());
        assertEquals("{5=5.0}", this.newWithKeysValues(5L, 5.0).toString());

        LongDoubleMap map1 = this.newWithKeysValues(0L, 0.0, 1L, 1.0);
        assertTrue(
                "{0=0.0, 1=1.0}".equals(map1.toString())
                        || "{1=1.0, 0=0.0}".equals(map1.toString()), map1.toString());

        LongDoubleMap map2 = this.newWithKeysValues(1L, 1.0, 32L, 32.0);
        assertTrue(
                "{1=1.0, 32=32.0}".equals(map2.toString())
                        || "{32=32.0, 1=1.0}".equals(map2.toString()), map2.toString());

        LongDoubleMap map3 = this.newWithKeysValues(0L, 0.0, 32L, 32.0);
        assertTrue(
                "{0=0.0, 32=32.0}".equals(map3.toString())
                        || "{32=32.0, 0=0.0}".equals(map3.toString()), map3.toString());

        LongDoubleMap map4 = this.newWithKeysValues(32L, 32.0, 33L, 33.0);
        assertTrue(
                "{32=32.0, 33=33.0}".equals(map4.toString())
                        || "{33=33.0, 32=32.0}".equals(map4.toString()), map4.toString());
    }

    @Test
    public void forEach()
    {
        LongDoubleMap map0 = this.newWithKeysValues(0L, 1.0, 3L, 4.0);
        double[] sum0 = new double[1];
        map0.forEach(each -> sum0[0] += each);
        assertEquals(5.0, sum0[0], 0.0);

        LongDoubleMap map1 = this.newWithKeysValues(1L, 2.0, 3L, 4.0);
        double[] sum1 = new double[1];
        map1.forEach(each -> sum1[0] += each);
        assertEquals(6.0, sum1[0], 0.0);

        LongDoubleMap map01 = this.newWithKeysValues(0L, 1.0, 1L, 2.0);
        double[] sum01 = new double[1];
        map01.forEach(each -> sum01[0] += each);
        assertEquals(3.0, sum01[0], 0.0);

        LongDoubleMap map = this.newWithKeysValues(3L, 4.0, 4L, 5.0);
        double[] sum = new double[1];
        map.forEach(each -> sum[0] += each);
        assertEquals(9.0, sum[0], 0.0);

        LongDoubleMap map2 = this.getEmptyMap();
        double[] sum2 = new double[1];
        map2.forEach(each -> sum2[0] += each);
        assertEquals(0.0, sum2[0], 0.0);

        LongDoubleMap map3 = this.newWithKeysValues(1L, 2.0);
        double[] sum3 = new double[1];
        map3.forEach(each -> sum3[0] += each);
        assertEquals(2.0, sum3[0], 0.0);
    }

    @Test
    public void forEachValue()
    {
        LongDoubleMap map0 = this.newWithKeysValues(0L, 1.0, 3L, 4.0);
        double[] sum0 = new double[1];
        map0.forEachValue(each -> sum0[0] += each);
        assertEquals(5.0, sum0[0], 0.0);

        LongDoubleMap map1 = this.newWithKeysValues(1L, 2.0, 3L, 4.0);
        double[] sum1 = new double[1];
        map1.forEachValue(each -> sum1[0] += each);
        assertEquals(6.0, sum1[0], 0.0);

        LongDoubleMap map01 = this.newWithKeysValues(0L, 1.0, 1L, 2.0);
        double[] sum01 = new double[1];
        map01.forEachValue(each -> sum01[0] += each);
        assertEquals(3.0, sum01[0], 0.0);

        LongDoubleMap map = this.newWithKeysValues(3L, 4.0, 4L, 5.0);
        double[] sum = new double[1];
        map.forEachValue(each -> sum[0] += each);
        assertEquals(9.0, sum[0], 0.0);

        LongDoubleMap map2 = this.getEmptyMap();
        double[] sum2 = new double[1];
        map2.forEachValue(each -> sum2[0] += each);
        assertEquals(0.0, sum2[0], 0.0);

        LongDoubleMap map3 = this.newWithKeysValues(1L, 2.0);
        double[] sum3 = new double[1];
        map3.forEachValue(each -> sum3[0] += each);
        assertEquals(2.0, sum3[0], 0.0);
    }

    @Test
    public void forEachKey()
    {
        LongDoubleMap map0 = this.newWithKeysValues(0L, 1.0, 3L, 4.0);
        long[] sum0 = new long[1];
        map0.forEachKey(each -> sum0[0] += each);
        assertEquals(3L, sum0[0]);

        LongDoubleMap map1 = this.newWithKeysValues(1L, 2.0, 3L, 4.0);
        long[] sum1 = new long[1];
        map1.forEachKey(each -> sum1[0] += each);
        assertEquals(4L, sum1[0]);

        LongDoubleMap map01 = this.newWithKeysValues(0L, 1.0, 1L, 2.0);
        long[] sum01 = new long[1];
        map01.forEachKey(each -> sum01[0] += each);
        assertEquals(1L, sum01[0]);

        LongDoubleMap map = this.newWithKeysValues(3L, 4.0, 4L, 5.0);
        long[] sum = new long[1];
        map.forEachKey(each -> sum[0] += each);
        assertEquals(7L, sum[0]);

        LongDoubleMap map2 = this.getEmptyMap();
        long[] sum2 = new long[1];
        map2.forEachKey(each -> sum2[0] += each);
        assertEquals(0L, sum2[0]);

        LongDoubleMap map3 = this.newWithKeysValues(1L, 1.0);
        long[] sum3 = new long[1];
        map3.forEachKey(each -> sum3[0] += each);
        assertEquals(1L, sum3[0]);
    }

    @Test
    public void forEachKeyValue()
    {
        LongDoubleMap map0 = this.newWithKeysValues(0L, 1.0, 3L, 4.0);
        long[] sumKey0 = new long[1];
        double[] sumValue0 = new double[1];
        map0.forEachKeyValue((long eachKey, double eachValue) ->
        {
            sumKey0[0] += eachKey;
            sumValue0[0] += eachValue;
        });
        assertEquals(3L, sumKey0[0]);
        assertEquals(5.0, sumValue0[0], 0.0);

        LongDoubleMap map1 = this.newWithKeysValues(1L, 2.0, 3L, 4.0);
        long[] sumKey1 = new long[1];
        double[] sumValue1 = new double[1];
        map1.forEachKeyValue((long eachKey, double eachValue) ->
        {
            sumKey1[0] += eachKey;
            sumValue1[0] += eachValue;
        });
        assertEquals(4L, sumKey1[0]);
        assertEquals(6.0, sumValue1[0], 0.0);

        LongDoubleMap map01 = this.newWithKeysValues(0L, 1.0, 1L, 2.0);
        long[] sumKey01 = new long[1];
        double[] sumValue01 = new double[1];
        map01.forEachKeyValue((long eachKey, double eachValue) ->
        {
            sumKey01[0] += eachKey;
            sumValue01[0] += eachValue;
        });
        assertEquals(1L, sumKey01[0]);
        assertEquals(3.0, sumValue01[0], 0.0);

        LongDoubleMap map = this.newWithKeysValues(3L, 4.0, 4L, 5.0);
        long[] sumKey = new long[1];
        double[] sumValue = new double[1];
        map.forEachKeyValue((long eachKey, double eachValue) ->
        {
            sumKey[0] += eachKey;
            sumValue[0] += eachValue;
        });
        assertEquals(7L, sumKey[0]);
        assertEquals(9.0, sumValue[0], 0.0);

        LongDoubleMap map2 = this.getEmptyMap();
        long[] sumKey2 = new long[1];
        double[] sumValue2 = new double[1];
        map2.forEachKeyValue((long eachKey, double eachValue) ->
        {
            sumKey2[0] += eachKey;
            sumValue2[0] += eachValue;
        });
        assertEquals(0L, sumKey2[0]);
        assertEquals(0.0, sumValue2[0], 0.0);

        LongDoubleMap map3 = this.newWithKeysValues(3L, 5.0);
        long[] sumKey3 = new long[1];
        double[] sumValue3 = new double[1];
        map3.forEachKeyValue((long eachKey, double eachValue) ->
        {
            sumKey3[0] += eachKey;
            sumValue3[0] += eachValue;
        });
        assertEquals(3L, sumKey3[0]);
        assertEquals(5.0, sumValue3[0], 0.0);
    }

    @Test
    public void injectIntoKeyValue()
    {
        LongDoubleMap map0 = this.newWithKeysValues(0L, 1.0, 3L, 4.0);

        Long sum0 = map0.injectIntoKeyValue(Long.valueOf(0), (Long sum, long eachKey, double eachValue) ->
        {
            return Long.valueOf((long) (sum + eachKey + eachValue));
        });
        assertEquals(Long.valueOf(8), sum0);

        LongDoubleMap copy = map0.injectIntoKeyValue(LongDoubleMaps.mutable.empty(), MutableLongDoubleMap::withKeyValue);
        assertEquals(map0, copy);
    }

    @Test
    public void makeString()
    {
        assertEquals("", this.getEmptyMap().makeString());
        assertEquals("", this.getEmptyMap().makeString(", "));
        assertEquals("[]", this.getEmptyMap().makeString("[", "/", "]"));
        assertEquals("0.0", this.newWithKeysValues(0L, 0.0).makeString());
        assertEquals("0.0", this.newWithKeysValues(0L, 0.0).makeString(", "));
        assertEquals("[0.0]", this.newWithKeysValues(0L, 0.0).makeString("[", "/", "]"));
        assertEquals("1.0", this.newWithKeysValues(1L, 1.0).makeString());
        assertEquals("5.0", this.newWithKeysValues(5L, 5.0).makeString());

        LongDoubleMap map1 = this.newWithKeysValues(0L, 0.0, 1L, 1.0);
        assertTrue(
                "0.0, 1.0".equals(map1.makeString())
                        || "1.0, 0.0".equals(map1.makeString()), map1.makeString());

        LongDoubleMap map2 = this.newWithKeysValues(1L, 1.0, 32L, 32.0);
        assertTrue(
                "[1.0/32.0]".equals(map2.makeString("[", "/", "]"))
                        || "[32.0/1.0]".equals(map2.makeString("[", "/", "]")), map2.makeString("[", "/", "]"));

        LongDoubleMap map3 = this.newWithKeysValues(0L, 0.0, 32L, 32.0);
        assertTrue(
                "0.0~32.0".equals(map3.makeString("~"))
                        || "32.0~0.0".equals(map3.makeString("~")), map3.makeString("~"));

        LongDoubleMap map4 = this.newWithKeysValues(32L, 32.0, 33L, 33.0);
        assertTrue(
                "[32.0, 33.0]".equals(map4.makeString("[", ", ", "]"))
                        || "[33.0, 32.0]".equals(map4.makeString("[", ", ", "]")), map4.makeString("[", ", ", "]"));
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
        this.newWithKeysValues(0L, 0.0).appendString(appendable0);
        assertEquals("0.0", appendable0.toString());

        Appendable appendable01 = new StringBuilder();
        this.newWithKeysValues(0L, 0.0).appendString(appendable01, "/");
        assertEquals("0.0", appendable01.toString());

        Appendable appendable02 = new StringBuilder();
        this.newWithKeysValues(0L, 0.0).appendString(appendable02, "{", "/", "}");
        assertEquals("{0.0}", appendable02.toString());

        Appendable appendable1 = new StringBuilder();
        this.newWithKeysValues(1L, 1.0).appendString(appendable1);
        assertEquals("1.0", appendable1.toString());

        Appendable appendable2 = new StringBuilder();
        this.newWithKeysValues(5L, 5.0).appendString(appendable2);
        assertEquals("5.0", appendable2.toString());

        Appendable appendable3 = new StringBuilder();
        LongDoubleMap map1 = this.newWithKeysValues(0L, 0.0, 1L, 1.0);
        map1.appendString(appendable3);
        assertTrue(
                "0.0, 1.0".equals(appendable3.toString())
                        || "1.0, 0.0".equals(appendable3.toString()), appendable3.toString());

        Appendable appendable4 = new StringBuilder();
        LongDoubleMap map2 = this.newWithKeysValues(1L, 1.0, 32L, 32.0);
        map2.appendString(appendable4, "[", "/", "]");
        assertTrue(
                "[1.0/32.0]".equals(appendable4.toString())
                        || "[32.0/1.0]".equals(appendable4.toString()), appendable4.toString());

        Appendable appendable5 = new StringBuilder();
        LongDoubleMap map3 = this.newWithKeysValues(1L, 1.0, 32L, 32.0);
        map3.appendString(appendable5, "[", "/", "]");
        assertTrue(
                "[1.0/32.0]".equals(appendable5.toString())
                        || "[32.0/1.0]".equals(appendable5.toString()), appendable5.toString());

        Appendable appendable6 = new StringBuilder();
        map1.appendString(appendable6, "/");
        assertTrue(
                "0.0/1.0".equals(appendable6.toString())
                        || "1.0/0.0".equals(appendable6.toString()), appendable6.toString());
    }

    @Test
    public void select()
    {
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        LongDoubleMap actual1 = map.select((long key, double value) -> key == 1L || Double.compare(value, 3.0) == 0);
        assertEquals(LongDoubleHashMap.newWithKeysValues(1L, 1.0, 3L, 3.0), actual1);
        LongDoubleMap actual2 = map.select((long key, double value) -> key == 0L || Double.compare(value, 2.0) == 0);
        assertEquals(LongDoubleHashMap.newWithKeysValues(0L, 0.0, 2L, 2.0), actual2);
    }

    @Test
    public void reject()
    {
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        LongDoubleMap actual1 = map.reject((long key, double value) -> key == 1L || Double.compare(value, 3.0) == 0);
        assertEquals(LongDoubleHashMap.newWithKeysValues(0L, 0.0, 2L, 2.0), actual1);
        LongDoubleMap actual2 = map.reject((long key, double value) -> key == 0L || Double.compare(value, 2.0) == 0);
        assertEquals(LongDoubleHashMap.newWithKeysValues(1L, 1.0, 3L, 3.0), actual2);
    }

    @Test
    public void select_value()
    {
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        DoubleIterable actual1 = map.select(DoublePredicates.greaterThan(1.0));
        assertEquals(DoubleBags.immutable.with(2.0, 3.0), actual1);
        DoubleIterable actual2 = map.select(DoublePredicates.lessThan(2.0));
        assertEquals(DoubleBags.immutable.with(0.0, 1.0), actual2);
    }

    @Test
    public void reject_value()
    {
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        DoubleIterable actual1 = map.reject(DoublePredicates.lessThan(2.0));
        assertEquals(DoubleBags.immutable.with(2.0, 3.0), actual1);
        DoubleIterable actual2 = map.reject(DoublePredicates.greaterThan(1.0));
        assertEquals(DoubleBags.immutable.with(0.0, 1.0), actual2);
    }

    @Test
    public void collect()
    {
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);

        DoubleToObjectFunction<Double> function = parameter -> parameter + 1;
        assertEquals(Bags.immutable.with(1.0, 2.0, 3.0, 4.0), map.collect(function));
        assertEquals(Bags.immutable.empty(), this.getEmptyMap().collect(function));
        assertEquals(Bags.immutable.with(2.0), this.newWithKeysValues(1L, 1.0).collect(function));
    }

    @Test
    public void count()
    {
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        assertEquals(2, map.count(DoublePredicates.greaterThan(1.0)));
        assertEquals(2, map.count(DoublePredicates.lessThan(2.0)));
    }

    @Test
    public void detectIfNone_value()
    {
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        double resultNotFound = map.detectIfNone(DoublePredicates.greaterThan(5.0), 5.0);
        assertEquals(5.0, resultNotFound, 0.0);

        assertEquals(5.0, this.getEmptyMap().detectIfNone(DoublePredicates.equal(0.0), 5.0), 0.0);
        assertEquals(5.0, this.newWithKeysValues(1L, 1.0).detectIfNone(DoublePredicates.equal(0.0), 5.0), 0.0);
        assertEquals(1.0, this.newWithKeysValues(1L, 1.0).detectIfNone(DoublePredicates.equal(1.0), 5.0), 0.0);
        assertEquals(0.0, map.detectIfNone(DoublePredicates.equal(0.0), 5.0), 0.0);
        assertEquals(1.0, map.detectIfNone(DoublePredicates.equal(1.0), 5.0), 0.0);
        assertEquals(2.0, map.detectIfNone(DoublePredicates.equal(2.0), 5.0), 0.0);
    }

    @Test
    public void anySatisfy()
    {
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        assertFalse(this.getEmptyMap().anySatisfy(DoublePredicates.equal(0.0)));
        assertFalse(this.newWithKeysValues(1L, 1.0).anySatisfy(DoublePredicates.equal(0.0)));
        assertTrue(this.newWithKeysValues(1L, 1.0).anySatisfy(DoublePredicates.equal(1.0)));
        assertTrue(map.anySatisfy(DoublePredicates.equal(0.0)));
        assertTrue(map.anySatisfy(DoublePredicates.equal(1.0)));
        assertTrue(map.anySatisfy(DoublePredicates.equal(2.0)));
        assertFalse(map.anySatisfy(DoublePredicates.greaterThan(5.0)));
    }

    @Test
    public void allSatisfy()
    {
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        assertTrue(this.getEmptyMap().allSatisfy(DoublePredicates.equal(0.0)));
        assertFalse(this.newWithKeysValues(1L, 1.0).allSatisfy(DoublePredicates.equal(0.0)));
        assertTrue(this.newWithKeysValues(1L, 1.0).allSatisfy(DoublePredicates.equal(1.0)));
        assertFalse(map.allSatisfy(DoublePredicates.equal(0.0)));
        assertFalse(map.allSatisfy(DoublePredicates.equal(1.0)));
        assertFalse(map.allSatisfy(DoublePredicates.equal(2.0)));
        assertTrue(map.allSatisfy(DoublePredicates.lessThan(5.0)));
        LongDoubleMap map1 = this.newWithKeysValues(2L, 2.0, 3L, 3.0);
        assertFalse(map1.allSatisfy(DoublePredicates.equal(0.0)));
    }

    @Test
    public void allSatisfyKeyValue()
    {
        assertTrue(this.getEmptyMap().allSatisfyKeyValue((k, v) -> DoublePredicates.equal(v).accept((double) k)));
        LongDoubleMap map1 = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        assertTrue(map1.allSatisfyKeyValue((k, v) -> DoublePredicates.equal(v).accept((double) k)));
        assertFalse(map1.allSatisfyKeyValue((k, v) -> DoublePredicates.lessThan(v).accept((double) k)));
        LongDoubleMap map2 = this.newWithKeysValues(0L, 0.0);
        assertTrue(map2.allSatisfyKeyValue((k, v) -> DoublePredicates.equal(v).accept((double) k)));
        assertFalse(map2.allSatisfyKeyValue((k, v) -> DoublePredicates.lessThan(v).accept((double) k)));
    }

    @Test
    public void noneSatisfy()
    {
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        assertTrue(this.getEmptyMap().noneSatisfy(DoublePredicates.equal(0.0)));
        assertTrue(this.newWithKeysValues(1L, 1.0).noneSatisfy(DoublePredicates.equal(0.0)));
        assertFalse(this.newWithKeysValues(1L, 1.0).noneSatisfy(DoublePredicates.equal(1.0)));
        assertFalse(map.noneSatisfy(DoublePredicates.equal(0.0)));
        assertFalse(map.noneSatisfy(DoublePredicates.equal(1.0)));
        assertFalse(map.noneSatisfy(DoublePredicates.equal(2.0)));
        assertTrue(map.noneSatisfy(DoublePredicates.lessThan(0.0)));
    }

    @Test
    public void max()
    {
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        assertEquals(3.0, map.max(), 0.0);
        assertEquals(3.0, this.newWithKeysValues(3L, 3.0).max(), 0.0);
    }

    @Test
    public void min()
    {
        LongDoubleMap map = this.newWithKeysValues(1L, 1.0, 2L, 2.0, 3L, 3.0, 0L, 0.0);
        assertEquals(0.0, map.min(), 0.0);
        assertEquals(3.0, this.newWithKeysValues(3L, 3.0).min(), 0.0);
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
        assertEquals(5.0, this.getEmptyMap().minIfEmpty(5.0), 0.0);
        assertEquals(0.0, this.getEmptyMap().minIfEmpty(0.0), 0.0);
        LongDoubleMap map = this.newWithKeysValues(1L, 1.0, 0L, 0.0, 9L, 9.0, 7L, 7.0);
        assertEquals(0.0, map.minIfEmpty(5.0), 0.0);
        assertEquals(3.0, this.newWithKeysValues(3L, 3.0).maxIfEmpty(5.0), 0.0);
    }

    @Test
    public void maxIfEmpty()
    {
        assertEquals(5.0, this.getEmptyMap().maxIfEmpty(5.0), 0.0);
        assertEquals(0.0, this.getEmptyMap().maxIfEmpty(0.0), 0.0);
        LongDoubleMap map = this.newWithKeysValues(1L, 1.0, 0L, 0.0, 9L, 9.0, 7L, 7.0);
        assertEquals(9.0, map.maxIfEmpty(5.0), 0.0);
        assertEquals(3.0, this.newWithKeysValues(3L, 3.0).minIfEmpty(5.0), 0.0);
    }

    @Test
    public void sum()
    {
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        assertEquals(6.0, map.sum(), 0.0);
        LongDoubleMap map2 = this.newWithKeysValues(2L, 2.0, 3L, 3.0, 4L, 4.0);
        assertEquals(9.0, map2.sum(), 0.0);
        LongDoubleMap map3 = this.newWithKeysValues(2L, 2.0);
        assertEquals(2.0, map3.sum(), 0.0);
    }

    @Test
    public void average()
    {
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        assertEquals(1.5, map.average(), 0.0);
        LongDoubleMap map1 = this.newWithKeysValues(1L, 1.0);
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
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        assertEquals(1.5, map.median(), 0.0);
        LongDoubleMap map2 = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0);
        assertEquals(1.0, map2.median(), 0.0);
        LongDoubleMap map3 = this.newWithKeysValues(1L, 1.0);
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
        assertEquals(DoubleArrayList.newListWith(0.0), this.newWithKeysValues(0L, 0.0).toList());
        assertEquals(DoubleArrayList.newListWith(1.0), this.newWithKeysValues(1L, 1.0).toList());
        assertEquals(DoubleArrayList.newListWith(2.0), this.newWithKeysValues(2L, 2.0).toList());
        assertTrue(this.newWithKeysValues(2L, 2.0, 3L, 3.0).toList().equals(DoubleArrayList.newListWith(2.0, 3.0))
                || this.newWithKeysValues(2L, 2.0, 3L, 3.0).toList().equals(DoubleArrayList.newListWith(3.0, 2.0)));
    }

    @Test
    public void toSortedList()
    {
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        assertEquals(DoubleArrayList.newListWith(0.0, 1.0, 2.0, 3.0), map.toSortedList());
        assertEquals(DoubleArrayList.newListWith(), this.getEmptyMap().toSortedList());
        assertEquals(DoubleArrayList.newListWith(1.0), this.newWithKeysValues(1L, 1.0).toSortedList());
    }

    @Test
    public void toSet()
    {
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        assertEquals(DoubleHashSet.newSetWith(0.0, 1.0, 2.0, 3.0), map.toSet());
        assertEquals(DoubleHashSet.newSetWith(), this.getEmptyMap().toSet());
        assertEquals(DoubleHashSet.newSetWith(1.0), this.newWithKeysValues(1L, 1.0).toSet());
    }

    @Test
    public void toBag()
    {
        LongDoubleMap map = this.newWithKeysValues(0L, 0.0, 1L, 1.0, 2L, 2.0, 3L, 3.0);
        assertEquals(DoubleHashBag.newBagWith(0.0, 1.0, 2.0, 3.0), map.toBag());
        assertEquals(DoubleHashBag.newBagWith(), this.getEmptyMap().toBag());
        assertEquals(DoubleHashBag.newBagWith(1.0), this.newWithKeysValues(1L, 1.0).toBag());
    }

    @Test
    public void doubleIterator()
    {
        MutableDoubleSet expected = DoubleHashSet.newSetWith(0.0, 31.0, 32.0);
        MutableDoubleSet actual = DoubleHashSet.newSetWith();

        DoubleIterator iterator = this.map.doubleIterator();
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertFalse(iterator.hasNext());

        assertEquals(expected, actual);
        assertThrows(NoSuchElementException.class, iterator::next);
        assertThrows(NoSuchElementException.class, () -> this.getEmptyMap().doubleIterator().next());
    }

    @Test
    public void asLazy()
    {
        LazyDoubleIterable lazy = this.map.asLazy();
        assertTrue(lazy.toList().containsAll(0.0, 31.0, 32.0));
    }

    @Test
    public void keysView()
    {
        assertEquals(LongArrayList.newListWith(0L, 31L, 32L), this.map.keysView().toSortedList());
    }

    @Test
    public void keyValuesView()
    {
        MutableBag<LongDoublePair> expected = Bags.mutable.of();
        this.map.forEachKeyValue((long key, double value) -> expected.add(PrimitiveTuples.pair(key, value)));
        assertEquals(expected, this.map.keyValuesView().toBag());
    }

    @Test
    public void toSortedArray()
    {
        assertTrue(Arrays.equals(new double[]{0.0, 31.0, 32.0}, this.map.toSortedArray()));
    }

    @Test
    public void toArray()
    {
        LongDoubleMap map = this.newWithKeysValues(1L, 1.0, 2L, 2.0);
        double[] array = map.toArray();
        assertTrue(Arrays.equals(new double[]{1.0, 2.0}, array)
                || Arrays.equals(new double[]{2.0, 1.0}, array));
        assertEquals(0, this.getEmptyMap().toArray().length);
        assertTrue(Arrays.equals(new double[]{1.0}, this.newWithKeysValues(1L, 1.0).toArray()));
    }

    @Test
    public void toImmutable()
    {
        assertEquals(this.classUnderTest(), this.classUnderTest().toImmutable());
        Verify.assertInstanceOf(ImmutableLongDoubleMap.class, this.classUnderTest().toImmutable());
    }

    @Test
    public void chunk()
    {
        DoubleIterable iterable = this.newWithKeysValues(1L, 1.0, 2L, 2.0, 3L, 3.0);
        assertEquals(
                Lists.mutable.with(
                        DoubleBags.mutable.with(1.0),
                        DoubleBags.mutable.with(2.0),
                        DoubleBags.mutable.with(3.0)).toSet(),
                iterable.chunk(1).toSet());
        assertTrue(
                Lists.mutable.with(
                        DoubleBags.mutable.with(1.0, 2.0),
                        DoubleBags.mutable.with(3.0)).toSet().equals(iterable.chunk(2).toSet())
                || Lists.mutable.with(
                        DoubleBags.mutable.with(2.0, 3.0),
                        DoubleBags.mutable.with(1.0)).toSet().equals(iterable.chunk(2).toSet())
                || Lists.mutable.with(
                        DoubleBags.mutable.with(1.0, 3.0),
                        DoubleBags.mutable.with(2.0)).toSet().equals(iterable.chunk(2).toSet()));
        assertEquals(
                Lists.mutable.with(
                        DoubleBags.mutable.with(1.0, 2.0, 3.0)).toSet(),
                iterable.chunk(3).toSet());
        assertEquals(
                Lists.mutable.with(DoubleBags.mutable.with(1.0, 2.0, 3.0)).toSet(),
                iterable.chunk(4).toSet());
        assertEquals(
                Lists.mutable.with(DoubleBags.mutable.with(1.0)).toSet(),
                this.newWithKeysValues(1L, 1.0).chunk(1).toSet());

        Verify.assertIterablesEqual(Lists.mutable.empty(), this.getEmptyMap().chunk(1));

        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(0));
        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(-1));
        assertThrows(IllegalArgumentException.class, () -> this.newWithKeysValues(1L, 1.0).chunk(-1));
    }
}
