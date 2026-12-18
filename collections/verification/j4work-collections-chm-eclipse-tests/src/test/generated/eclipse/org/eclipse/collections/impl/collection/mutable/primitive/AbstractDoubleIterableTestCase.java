/*
 * Copyright (c) 2024 Goldman Sachs and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.impl.collection.mutable.primitive;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

import org.eclipse.collections.api.DoubleIterable;
import org.eclipse.collections.api.LazyDoubleIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.block.function.primitive.DoubleToObjectFunction;
import org.eclipse.collections.api.iterator.DoubleIterator;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.list.primitive.MutableDoubleList;
import org.eclipse.collections.impl.bag.mutable.primitive.DoubleHashBag;
import org.eclipse.collections.impl.block.factory.Comparators;
import org.eclipse.collections.impl.block.factory.primitive.DoublePredicates;
import org.eclipse.collections.impl.factory.Bags;
import org.eclipse.collections.impl.factory.Lists;
import org.eclipse.collections.impl.factory.Sets;
import org.eclipse.collections.impl.factory.primitive.BooleanLists;
import org.eclipse.collections.impl.factory.primitive.BooleanSets;
import org.eclipse.collections.impl.factory.primitive.ByteLists;
import org.eclipse.collections.impl.factory.primitive.ByteSets;
import org.eclipse.collections.impl.factory.primitive.CharLists;
import org.eclipse.collections.impl.factory.primitive.CharSets;
import org.eclipse.collections.impl.factory.primitive.DoubleLists;
import org.eclipse.collections.impl.factory.primitive.DoubleSets;
import org.eclipse.collections.impl.factory.primitive.FloatLists;
import org.eclipse.collections.impl.factory.primitive.FloatSets;
import org.eclipse.collections.impl.factory.primitive.IntLists;
import org.eclipse.collections.impl.factory.primitive.IntSets;
import org.eclipse.collections.impl.factory.primitive.LongLists;
import org.eclipse.collections.impl.factory.primitive.LongSets;
import org.eclipse.collections.impl.factory.primitive.ShortLists;
import org.eclipse.collections.impl.factory.primitive.ShortSets;
import org.eclipse.collections.impl.list.Interval;
import org.eclipse.collections.impl.list.mutable.primitive.DoubleArrayList;
import org.eclipse.collections.impl.set.mutable.primitive.DoubleHashSet;
import org.eclipse.collections.impl.test.Verify;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

/**
 * Abstract JUnit test for {@link DoubleIterable}s
 * This file was automatically generated from template file abstractPrimitiveIterableTestCase.stg.
 */
public abstract class AbstractDoubleIterableTestCase
{
    protected abstract DoubleIterable classUnderTest();

    protected abstract DoubleIterable newWith(double... elements);

    protected abstract DoubleIterable newMutableCollectionWith(double... elements);

    protected abstract RichIterable<Double> newObjectCollectionWith(Double... elements);

    @Test
    public void newCollectionWith()
    {
        DoubleIterable iterable = this.newWith(1.0, 2.0, 3.0);
        Verify.assertSize(3, iterable);
        Verify.assertSize(4, this.newWith(0.0, 1.0, 31.0, 32.0));
        assertTrue(iterable.containsAll(1.0, 2.0, 3.0));

        DoubleIterable iterable1 = this.newWith();
        Verify.assertEmpty(iterable1);
        assertFalse(iterable1.containsAll(1.0, 2.0, 3.0));

        DoubleIterable iterable2 = this.newWith(1.0);
        Verify.assertSize(1, iterable2);
        assertFalse(iterable2.containsAll(1.0, 2.0, 3.0));
    }

    @Test
    public void newCollection()
    {
        assertEquals(this.newMutableCollectionWith(), this.newWith());
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0), this.newWith(1.0, 2.0, 3.0));
        assertEquals(this.newMutableCollectionWith(0.0, 1.0, 31.0, 32.0), this.newWith(0.0, 1.0, 31.0, 32.0));
    }

    @Test
    public void isEmpty()
    {
        Verify.assertEmpty(this.newWith());
        Verify.assertNotEmpty(this.classUnderTest());
        Verify.assertNotEmpty(this.newWith(0.0, 1.0, 31.0, 32.0));
        Verify.assertNotEmpty(this.newWith(0.0, 1.0, 2.0));
        Verify.assertNotEmpty(this.newWith(0.0, 31.0));
        Verify.assertNotEmpty(this.newWith(31.0, 32.0));
        Verify.assertNotEmpty(this.newWith(32.0, 33.0));
    }

    @Test
    public void notEmpty()
    {
        assertFalse(this.newWith().notEmpty());
        assertTrue(this.classUnderTest().notEmpty());
        assertTrue(this.newWith(0.0, 1.0, 31.0, 32.0).notEmpty());
        assertTrue(this.newWith(0.0, 1.0, 2.0).notEmpty());
        assertTrue(this.newWith(0.0, 31.0).notEmpty());
        assertTrue(this.newWith(31.0, 32.0).notEmpty());
        assertTrue(this.newWith(32.0, 33.0).notEmpty());
    }

    @Test
    public void tap()
    {
        MutableDoubleList tapResult = DoubleLists.mutable.empty();
        DoubleIterable collection = this.newWith(14.0, 2.0, 30.0, 31.0, 32.0, 35.0, 0.0, 1.0);
        assertSame(collection, collection.tap(tapResult::add));
        assertEquals(collection.toList(), tapResult);
    }

    @Test
    public void contains()
    {
        DoubleIterable iterable = this.newWith(14.0, 2.0, 30.0, 31.0, 32.0, 35.0, 0.0, 1.0);
        assertFalse(iterable.contains(29.0));
        assertFalse(iterable.contains(49.0));

        double[] numbers = {14.0, 2.0, 30.0, 31.0, 32.0, 35.0, 0.0, 1.0};
        for (double number : numbers)
        {
            assertTrue(iterable.contains(number));
        }

        assertFalse(iterable.contains(-1.0));
        assertFalse(iterable.contains(29.0));
        assertFalse(iterable.contains(49.0));

        DoubleIterable iterable1 = this.newWith(0.0, 1.0, 1.0, 2.0, 2.0, 2.0);
        assertTrue(iterable1.contains(0.0));
        assertTrue(iterable1.contains(1.0));
        assertTrue(iterable1.contains(2.0));
        assertFalse(iterable1.contains(3.0));

        DoubleIterable iterable2 = this.classUnderTest();
        for (double each = 1; each <= iterable2.size(); each++)
        {
            assertTrue(iterable2.contains(each));
        }
        assertFalse(iterable2.contains(iterable2.size() + 1));
    }

    @Test
    public void contains_NaN()
    {
        DoubleIterable primitiveIterable = this.newWith(Double.NaN);
        Set<Double> hashSet = new HashSet<>();
        assertTrue(hashSet.add(Double.NaN));
        assertTrue(hashSet.contains(Double.NaN));
        assertTrue(primitiveIterable.contains(Double.NaN));
    }

    @Test
    public void contains_NEGATIVE_INFINITY()
    {
        DoubleIterable primitiveIterable = this.newWith(Double.NEGATIVE_INFINITY);
        Set<Double> hashSet = new HashSet<>();
        assertTrue(hashSet.add(Double.NEGATIVE_INFINITY));
        assertTrue(hashSet.contains(Double.NEGATIVE_INFINITY));
        assertTrue(primitiveIterable.contains(Double.NEGATIVE_INFINITY));
    }

    @Test
    public void contains_POSITIVE_INFINITY()
    {
        DoubleIterable primitiveIterable = this.newWith(Double.POSITIVE_INFINITY);
        Set<Double> hashSet = new HashSet<>();
        assertTrue(hashSet.add(Double.POSITIVE_INFINITY));
        assertTrue(hashSet.contains(Double.POSITIVE_INFINITY));
        assertTrue(primitiveIterable.contains(Double.POSITIVE_INFINITY));
    }

    @Test
    public void contains_zero()
    {
        DoubleIterable iterable = this.newWith(0.0);
        Set<Double> hashSet = new HashSet<>();
        hashSet.add(0.0);

        assertTrue(hashSet.contains(0.0));
        assertFalse(hashSet.contains(-0.0));
        assertTrue(iterable.contains(0.0));
        assertFalse(iterable.contains(-0.0));
    }

    @Test
    public void testEquals_NaN()
    {
        DoubleIterable iterable1 = this.newWith(Double.NaN);
        Set<Double> hashSet1 = new HashSet<>();
        hashSet1.add(Double.NaN);
        DoubleIterable iterable2 = this.newWith(Double.NaN);
        Set<Double> hashSet2 = new HashSet<>();
        hashSet2.add(Double.NaN);
        DoubleIterable iterable3 = this.newWith(Double.POSITIVE_INFINITY);
        Set<Double> hashSet3 = new HashSet<>();
        hashSet3.add(Double.POSITIVE_INFINITY);
        DoubleIterable iterable4 = this.newWith(Double.POSITIVE_INFINITY);
        Set<Double> hashSet4 = new HashSet<>();
        hashSet4.add(Double.POSITIVE_INFINITY);
        DoubleIterable iterable5 = this.newWith(Double.NEGATIVE_INFINITY);
        Set<Double> hashSet5 = new HashSet<>();
        hashSet5.add(Double.NEGATIVE_INFINITY);
        DoubleIterable iterable6 = this.newWith(Double.NEGATIVE_INFINITY);
        Set<Double> hashSet6 = new HashSet<>();
        hashSet6.add(Double.NEGATIVE_INFINITY);

        assertEquals(hashSet1, hashSet2);
        assertEquals(iterable1, iterable2);
        assertEquals(hashSet3, hashSet4);
        assertEquals(iterable3, iterable4);
        assertEquals(hashSet5, hashSet6);
        assertEquals(iterable5, iterable6);

        assertNotEquals(hashSet1, hashSet3);
        assertNotEquals(iterable1, iterable3);
        assertNotEquals(hashSet3, hashSet5);
        assertNotEquals(iterable3, iterable5);
        assertNotEquals(hashSet5, hashSet1);
        assertNotEquals(iterable5, iterable1);
    }

    @Test
    public void contains_different_NaNs()
    {
        long nan1 = 0x7ff0000000000001L;
        DoubleIterable primitiveIterable = this.newWith(Double.longBitsToDouble(nan1));
        Set<Double> hashSet = new HashSet<>();
        hashSet.add(Double.longBitsToDouble(nan1));
        long nan2 = 0xfff0000000000001L;
        assertEquals(hashSet.contains(Double.longBitsToDouble(nan2)), primitiveIterable.contains(Double.longBitsToDouble(nan2)));
    }

    @Test
    public void containsAllArray()
    {
        assertTrue(this.classUnderTest().containsAll(this.classUnderTest().toArray()));
        assertFalse(this.classUnderTest().containsAll(this.classUnderTest().size() + 1));

        DoubleIterable iterable = this.newWith(1.0, 2.0, 3.0);
        assertTrue(iterable.containsAll(1.0));
        assertTrue(iterable.containsAll(1.0, 2.0, 3.0));
        assertFalse(iterable.containsAll(1.0, 2.0, 3.0, 4.0));
        assertFalse(iterable.containsAll(1.0, 2.0, 4.0));
        assertFalse(iterable.containsAll(4.0, 5.0, 6.0));

        DoubleIterable iterable1 = this.newWith(14.0, 2.0, 30.0, 32.0, 35.0, 0.0, 1.0);
        assertTrue(iterable1.containsAll(14.0));
        assertTrue(iterable1.containsAll(35.0));
        assertFalse(iterable1.containsAll(-1.0));
        assertTrue(iterable1.containsAll(14.0, 1.0, 30.0));
        assertTrue(iterable1.containsAll(14.0, 1.0, 32.0));
        assertTrue(iterable1.containsAll(14.0, 1.0, 35.0));
        assertFalse(iterable1.containsAll(0.0, 2.0, 35.0, -1.0));
        assertFalse(iterable1.containsAll(31.0, -1.0));

        DoubleIterable iterable2 = this.newWith(0.0, 1.0, 1.0, 2.0, 2.0, 2.0);
        assertTrue(iterable2.containsAll(0.0));
        assertTrue(iterable2.containsAll(0.0, 0.0, 0.0));
        assertTrue(iterable2.containsAll(0.0, 1.0, 1.0));
        assertTrue(iterable2.containsAll(0.0, 1.0, 2.0));
        assertFalse(iterable2.containsAll(0.0, 1.0, 2.0, 3.0, 4.0));
        assertFalse(iterable2.containsAll(3.0, 4.0));

        int size = 33;
        double[] array = new double[size];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
        }

        DoubleIterable iterable3 = this.newWith(array);
        assertTrue(iterable3.containsAll(1.0, 2.0, 3.0));
        assertTrue(iterable3.containsAll());
        assertFalse(iterable3.containsAll(3.0, 4.0, 5.0, 33.0, 34.0));
        assertTrue(iterable3.containsAll(array));

        DoubleIterable iterable4 = DoubleSets.mutable.with(array);
        assertTrue(iterable4.containsAll(1.0, 2.0, 3.0));
        assertTrue(iterable4.containsAll());
        assertFalse(iterable4.containsAll(3.0, 4.0, 5.0, 33.0, 34.0));
        assertTrue(iterable4.containsAll(array));
    }

    @Test
    public void containsAllIterable()
    {
        DoubleIterable source = this.classUnderTest();
        assertTrue(source.containsAll(this.classUnderTest()));
        assertFalse(source.containsAll(DoubleArrayList.newListWith(source.size() + 1)));

        DoubleIterable iterable = this.newWith(1.0, 2.0, 3.0);
        assertTrue(this.newWith().containsAll(new DoubleArrayList()));
        assertFalse(this.newWith().containsAll(DoubleArrayList.newListWith(1.0)));
        assertTrue(iterable.containsAll(DoubleArrayList.newListWith(1.0)));
        assertTrue(iterable.containsAll(DoubleArrayList.newListWith(1.0, 2.0, 3.0)));
        assertFalse(iterable.containsAll(DoubleArrayList.newListWith(1.0, 2.0, 3.0, 4.0)));
        assertFalse(iterable.containsAll(DoubleArrayList.newListWith(1.0, 2.0, 4.0)));
        assertFalse(iterable.containsAll(DoubleArrayList.newListWith(4.0, 5.0, 6.0)));

        DoubleIterable iterable1 = this.newWith(14.0, 2.0, 30.0, 32.0, 35.0, 0.0, 1.0);
        assertTrue(iterable1.containsAll(DoubleHashSet.newSetWith(14.0)));
        assertTrue(iterable1.containsAll(DoubleHashSet.newSetWith(35.0)));
        assertFalse(iterable1.containsAll(DoubleHashSet.newSetWith(-1.0)));
        assertTrue(iterable1.containsAll(DoubleHashSet.newSetWith(14.0, 1.0, 30.0)));
        assertTrue(iterable1.containsAll(DoubleHashSet.newSetWith(14.0, 1.0, 32.0)));
        assertTrue(iterable1.containsAll(DoubleHashSet.newSetWith(14.0, 1.0, 35.0)));
        assertFalse(iterable1.containsAll(DoubleHashSet.newSetWith(0.0, 2.0, 35.0, -1.0)));
        assertFalse(iterable1.containsAll(DoubleHashSet.newSetWith(31.0, -1.0)));

        DoubleIterable iterable2 = this.newWith(0.0, 1.0, 1.0, 2.0, 2.0, 2.0);
        assertTrue(iterable2.containsAll(DoubleArrayList.newListWith(0.0)));
        assertTrue(iterable2.containsAll(DoubleArrayList.newListWith(0.0, 0.0, 0.0)));
        assertTrue(iterable2.containsAll(DoubleArrayList.newListWith(0.0, 1.0, 1.0)));
        assertTrue(iterable2.containsAll(DoubleArrayList.newListWith(0.0, 1.0, 2.0)));
        assertFalse(iterable2.containsAll(DoubleArrayList.newListWith(0.0, 1.0, 2.0, 3.0, 4.0)));
        assertFalse(iterable2.containsAll(DoubleArrayList.newListWith(3.0, 4.0)));

        int size = 33;
        double[] array = new double[size];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
        }

        DoubleIterable iterable3 = this.newWith(array);
        assertTrue(iterable3.containsAll(DoubleLists.immutable.with(1.0, 2.0, 3.0)));
        assertTrue(iterable3.containsAll(DoubleLists.mutable.empty()));
        assertFalse(iterable3.containsAll(DoubleLists.mutable.with(3.0, 4.0, 5.0, 33.0, 34.0)));
        assertTrue(iterable3.containsAll(DoubleLists.immutable.with(array)));

        DoubleIterable iterable4 = DoubleSets.mutable.with(array);
        assertTrue(iterable4.containsAll(DoubleLists.immutable.with(1.0, 2.0, 3.0)));
        assertTrue(iterable4.containsAll(DoubleLists.mutable.empty()));
        assertFalse(iterable4.containsAll(DoubleLists.mutable.with(3.0, 4.0, 5.0, 33.0, 34.0)));
        assertTrue(iterable4.containsAll(DoubleLists.immutable.with(array)));
    }

    @Test
    public void containsAnyArray()
    {
        DoubleIterable iterable = this.newWith(1.0, 2.0, 3.0, 4.0, 5.0);
        assertTrue(iterable.containsAny(1.0, 1.0, 1.0));
        assertFalse(iterable.containsAny());
        assertTrue(iterable.containsAny(1.0, 2.0, 3.0));
        assertFalse(iterable.containsAny(6.0, 7.0, 8.0));

        DoubleIterable iterable2 = this.newWith(0.0, 1.0, 3.0, 7.0);
        assertTrue(iterable2.containsAny(3.0, 3.0, 1.0, 9.0));
        assertFalse(iterable2.containsAny());
        assertTrue(iterable2.containsAny(-1.0, 3.0, 5.0));
        assertFalse(iterable2.containsAny(2.0, 4.0, 6.0));

        int size = 33;
        double[] array = new double[size];
        double[] unmatched = new double[size];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
            unmatched[i] = i + 34;
        }
        DoubleIterable iterable3 = this.newWith(array);
        assertTrue(iterable3.containsAny(array));
        assertFalse(iterable3.containsAny(unmatched));

        DoubleIterable iterable4 = DoubleSets.mutable.with(array);
        assertTrue(iterable4.containsAny(array));
        assertFalse(iterable4.containsAny(unmatched));

        DoubleIterable emptyIterable = this.newWith();
        assertFalse(emptyIterable.containsAny());
        assertFalse(emptyIterable.containsAny(0.0, 0.0));
        assertFalse(emptyIterable.containsAny(-1.0));
        assertFalse(emptyIterable.containsAny(1.0, 2.0, 3.0));
    }

    @Test
    public void containsAnyIterable()
    {
        DoubleIterable iterable = this.newWith(1.0, 2.0, 3.0, 4.0, 5.0);
        assertTrue(iterable.containsAny(DoubleLists.immutable.with(1.0, 1.0, 1.0)));
        assertFalse(iterable.containsAny(DoubleLists.mutable.empty()));
        assertTrue(iterable.containsAny(DoubleLists.immutable.with(1.0, 2.0, 3.0)));
        assertFalse(iterable.containsAny(DoubleLists.mutable.with(6.0, 7.0, 8.0)));

        DoubleIterable iterable2 = this.newWith(0.0, 1.0, 3.0, 7.0);
        assertTrue(iterable2.containsAny(DoubleSets.immutable.with(3.0, 3.0, 1.0, 9.0)));
        assertFalse(iterable2.containsAny(DoubleSets.mutable.empty()));
        assertTrue(iterable2.containsAny(DoubleSets.immutable.with(-1.0, 3.0, 5.0)));
        assertFalse(iterable2.containsAny(DoubleSets.mutable.with(2.0, 4.0, 6.0)));

        DoubleIterable emptyIterable = this.newWith();
        assertFalse(emptyIterable.containsAny(DoubleLists.mutable.empty()));
        assertFalse(emptyIterable.containsAny(DoubleLists.immutable.with(0.0, 0.0)));
        assertFalse(emptyIterable.containsAny(DoubleLists.mutable.with(-1.0)));
        assertFalse(emptyIterable.containsAny(DoubleLists.immutable.with(1.0, 2.0, 3.0)));

        int size = 33;
        double[] array = new double[size];
        double[] unmatched = new double[size];
        double[] bigger = new double[size + 1];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
            bigger[i] = i + 1;
            unmatched[i] = i + 34;
        }
        bigger[size - 1] = 33.0;

        DoubleIterable iterable3 = this.newWith(array);
        assertTrue(iterable3.containsAny(DoubleLists.immutable.with(array)));
        assertFalse(iterable3.containsAny(DoubleLists.mutable.with(unmatched)));
        assertFalse(iterable3.containsAny(DoubleSets.mutable.with(unmatched)));
        assertTrue(iterable3.containsAny(DoubleSets.mutable.with(bigger)));

        DoubleIterable iterable4 = DoubleSets.mutable.with(array);
        assertTrue(iterable4.containsAny(DoubleLists.immutable.with(array)));
        assertFalse(iterable4.containsAny(DoubleLists.mutable.with(unmatched)));
        assertTrue(iterable4.containsAny(DoubleSets.immutable.with(array)));
        assertTrue(iterable4.containsAny(DoubleSets.immutable.with(bigger)));
    }

    @Test
    public void containsNoneArray()
    {
        DoubleIterable iterable = this.newWith(1.0, 2.0, 3.0);
        assertFalse(iterable.containsNone(1.0, 1.0));
        assertTrue(iterable.containsNone());
        assertFalse(iterable.containsNone(3.0, 4.0, 5.0, 6.0));
        assertTrue(iterable.containsNone(7.0, 8.0, 11.0));

        DoubleIterable iterable2 = this.newWith(0.0, 1.0, 3.0, 7.0);
        assertTrue(iterable2.containsNone(2.0, 4.0, 6.0));
        assertTrue(iterable2.containsNone());
        assertFalse(iterable2.containsNone(-1.0, 1.0, 3.0));
        assertFalse(iterable2.containsNone(7.0, 3.0, 1.0, 0.0));

        int size = 33;
        double[] array = new double[size];
        double[] unmatched = new double[size];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
            unmatched[i] = i + 34;
        }
        DoubleIterable iterable3 = this.newWith(array);
        assertFalse(iterable3.containsNone(array));
        assertTrue(iterable3.containsNone(unmatched));

        DoubleIterable iterable4 = DoubleSets.mutable.with(array);
        assertFalse(iterable4.containsNone(array));
        assertTrue(iterable4.containsNone(unmatched));

        DoubleIterable emptyIterable = this.newWith();
        assertTrue(emptyIterable.containsNone(1.0, 2.0, 3.0));
        assertTrue(emptyIterable.containsNone());
        assertTrue(emptyIterable.containsNone(-1.0, 5.0));
        assertTrue(emptyIterable.containsNone(0.0));
    }

    @Test
    public void containsNoneIterable()
    {
        DoubleIterable iterable = this.newWith(1.0, 2.0, 3.0);
        assertFalse(iterable.containsNone(DoubleLists.immutable.with(1.0, 1.0)));
        assertTrue(iterable.containsNone(DoubleLists.mutable.empty()));
        assertFalse(iterable.containsNone(DoubleLists.mutable.with(3.0, 4.0, 5.0, 6.0)));
        assertTrue(iterable.containsNone(DoubleLists.immutable.with(7.0, 8.0, 11.0)));

        DoubleIterable iterable2 = this.newWith(0.0, 1.0, 3.0, 7.0);
        assertTrue(iterable2.containsNone(DoubleSets.immutable.with(2.0, 4.0, 6.0)));
        assertTrue(iterable2.containsNone(DoubleSets.mutable.empty()));
        assertFalse(iterable2.containsNone(DoubleSets.immutable.with(-1.0, 1.0, 3.0)));
        assertFalse(iterable2.containsNone(DoubleSets.mutable.with(7.0, 3.0, 1.0, 0.0)));

        DoubleIterable emptyIterable = this.newWith();
        assertTrue(emptyIterable.containsNone(DoubleLists.immutable.with(1.0, 2.0, 3.0)));
        assertTrue(emptyIterable.containsNone(DoubleLists.mutable.empty()));
        assertTrue(emptyIterable.containsNone(DoubleLists.immutable.with(-1.0, 5.0)));
        assertTrue(emptyIterable.containsNone(DoubleLists.mutable.with(0.0)));

        int size = 33;
        double[] array = new double[size];
        double[] unmatched = new double[size];
        double[] bigger = new double[size + 1];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
            bigger[i] = i + 1;
            unmatched[i] = i + 34;
        }
        bigger[size - 1] = 33.0;

        DoubleIterable iterable3 = this.newWith(array);
        assertFalse(iterable3.containsNone(DoubleLists.immutable.with(array)));
        assertTrue(iterable3.containsNone(DoubleLists.mutable.with(unmatched)));
        assertTrue(iterable3.containsNone(DoubleSets.mutable.with(unmatched)));
        assertFalse(iterable3.containsNone(DoubleSets.mutable.with(bigger)));

        DoubleIterable iterable4 = DoubleSets.mutable.with(array);
        assertFalse(iterable4.containsNone(DoubleLists.immutable.with(array)));
        assertTrue(iterable4.containsNone(DoubleLists.mutable.with(unmatched)));
        assertFalse(iterable4.containsNone(DoubleSets.immutable.with(array)));
        assertFalse(iterable4.containsNone(DoubleSets.immutable.with(bigger)));
    }

    @Test
    public abstract void doubleIterator();

    @Test
    public void doubleIterator_throws()
    {
        DoubleIterator iterator = this.classUnderTest().doubleIterator();
        while (iterator.hasNext())
        {
            iterator.next();
        }
        assertThrows(NoSuchElementException.class, () -> iterator.next());
    }

    @Test
    public void doubleIterator_throws_non_empty_collection()
    {
        DoubleIterable iterable = this.newWith(1.0, 2.0, 3.0);
        DoubleIterator iterator = iterable.doubleIterator();
        while (iterator.hasNext())
        {
            iterator.next();
        }
        assertThrows(NoSuchElementException.class, () -> iterator.next());
    }

    @Test
    public void forEach()
    {
        double[] sum = new double[1];
        this.classUnderTest().forEach(each -> sum[0] += each);

        int size = this.classUnderTest().size();
        long sum1 = (long) ((size * (size + 1)) / 2);
        assertEquals(sum1, sum[0], 0.0);
    }

    @Test
    public void size()
    {
        Verify.assertSize(0, this.newWith());
        Verify.assertSize(1, this.newWith(3.0));
        Verify.assertSize(3, this.newWith(1.0, 2.0, 3.0));
    }

    @Test
    public void count()
    {
        DoubleIterable iterable = this.classUnderTest();
        int size = iterable.size();
        assertEquals(size >= 3 ? 3 : size, iterable.count(DoublePredicates.lessThan(4.0)));
        assertEquals(2L, this.newWith(1.0, 0.0, 2.0).count(DoublePredicates.greaterThan(0.0)));

        assertEquals(1, this.newWith(1.0).count(DoublePredicates.alwaysTrue()));
        assertEquals(0, this.newWith(1.0).count(DoublePredicates.alwaysFalse()));
    }

    @Test
    public void anySatisfy()
    {
        assertTrue(this.newWith(1.0, -1.0, 2.0).anySatisfy(DoublePredicates.greaterThan(0.0)));
        assertFalse(this.newWith(1.0, -1.0, 2.0).anySatisfy(DoublePredicates.equal(0.0)));
        assertTrue(this.newWith(-1.0, -1.0, -2.0, 31.0, 32.0).anySatisfy(DoublePredicates.greaterThan(0.0)));
        assertTrue(this.newWith(2.0, -1.0, -2.0, 31.0, 32.0).anySatisfy(DoublePredicates.greaterThan(0.0)));
        assertFalse(this.newWith(1.0, -1.0, 31.0, 32.0).anySatisfy(DoublePredicates.equal(0.0)));
        assertTrue(this.newWith(32.0).anySatisfy(DoublePredicates.greaterThan(0.0)));
        DoubleIterable iterable = this.newWith(0.0, 1.0, 2.0);
        assertTrue(iterable.anySatisfy(value -> Double.compare(value, 3.0) < 0));
        assertFalse(iterable.anySatisfy(DoublePredicates.greaterThan(3.0)));

        DoubleIterable iterable1 = this.classUnderTest();
        int size = iterable1.size();
        assertEquals(size > 3, iterable1.anySatisfy(DoublePredicates.greaterThan(3.0)));
        assertEquals(size != 0, iterable1.anySatisfy(DoublePredicates.lessThan(3.0)));
    }

    @Test
    public void allSatisfy()
    {
        assertFalse(this.newWith(1.0, 0.0, 2.0).allSatisfy(DoublePredicates.greaterThan(0.0)));
        assertTrue(this.newWith(1.0, 2.0, 3.0).allSatisfy(DoublePredicates.greaterThan(0.0)));
        assertFalse(this.newWith(1.0, 0.0, 31.0, 32.0).allSatisfy(DoublePredicates.greaterThan(0.0)));
        assertFalse(this.newWith(1.0, 0.0, 31.0, 32.0).allSatisfy(DoublePredicates.greaterThan(0.0)));
        assertTrue(this.newWith(1.0, 2.0, 31.0, 32.0).allSatisfy(DoublePredicates.greaterThan(0.0)));
        assertFalse(this.newWith(32.0).allSatisfy(DoublePredicates.equal(33.0)));
        assertFalse(this.newWith(-32.0).allSatisfy(DoublePredicates.equal(33.0)));
        DoubleIterable iterable = this.newWith(0.0, 1.0, 2.0);
        assertFalse(iterable.allSatisfy(value -> Double.compare(3.0, value) < 0));
        assertTrue(iterable.allSatisfy(DoublePredicates.lessThan(3.0)));

        DoubleIterable iterable1 = this.classUnderTest();
        int size = iterable1.size();
        assertEquals(size == 0, iterable1.allSatisfy(DoublePredicates.greaterThan(3.0)));
        assertEquals(size < 3, iterable1.allSatisfy(DoublePredicates.lessThan(3.0)));
    }

    @Test
    public void noneSatisfy()
    {
        assertFalse(this.newWith(1.0, 0.0, 2.0).noneSatisfy(DoublePredicates.greaterThan(0.0)));
        assertFalse(this.newWith(1.0, 0.0, 2.0).noneSatisfy(DoublePredicates.equal(0.0)));
        assertTrue(this.newWith(1.0, 2.0, 3.0).noneSatisfy(DoublePredicates.greaterThan(3.0)));
        assertFalse(this.newWith(1.0, 0.0, 31.0, 32.0).noneSatisfy(DoublePredicates.greaterThan(0.0)));
        assertFalse(this.newWith(1.0, 0.0, 31.0, 32.0).noneSatisfy(DoublePredicates.greaterThan(0.0)));
        assertTrue(this.newWith(1.0, 2.0, 31.0, 32.0).noneSatisfy(DoublePredicates.lessThan(0.0)));
        assertFalse(this.newWith(32.0).noneSatisfy(DoublePredicates.greaterThan(0.0)));
        DoubleIterable iterable = this.newWith(0.0, 1.0, 2.0);
        assertFalse(iterable.noneSatisfy(value -> Double.compare(1.0, value) < 0));
        assertTrue(iterable.noneSatisfy(DoublePredicates.greaterThan(3.0)));

        DoubleIterable iterable1 = this.classUnderTest();
        int size = iterable1.size();
        assertEquals(size <= 3, iterable1.noneSatisfy(DoublePredicates.greaterThan(3.0)));
        assertEquals(size == 0, iterable1.noneSatisfy(DoublePredicates.lessThan(3.0)));
    }

    @Test
    public void collect()
    {
        DoubleToObjectFunction<Double> function = parameter -> parameter - 1;
        assertEquals(this.newObjectCollectionWith(0.0, 1.0, 2.0), this.newWith(1.0, 2.0, 3.0).collect(function));
        DoubleIterable iterable = this.newWith(1.0, 2.0, 2.0, 3.0, 3.0, 3.0);
        assertEquals(this.newObjectCollectionWith(0.0, 1.0, 1.0, 2.0, 2.0, 2.0), iterable.collect(function));
        assertEquals(this.newObjectCollectionWith(), this.newWith().collect(function));
        assertEquals(this.newObjectCollectionWith(2.0), this.newWith(3.0).collect(function));
    }

    @Test
    public void collectWithTarget()
    {
        DoubleToObjectFunction<Double> function = parameter -> parameter - 1;
        assertEquals(Bags.mutable.with(0.0, 1.0, 2.0), this.newWith(1.0, 2.0, 3.0).collect(function, Bags.mutable.empty()));
        DoubleIterable iterable = this.newWith(1.0, 2.0, 2.0, 3.0, 3.0, 3.0);
        assertEquals(Sets.mutable.with(0.0, 1.0, 2.0), iterable.collect(function, Sets.mutable.empty()));
        assertEquals(Lists.mutable.empty(), this.newWith().collect(function, Lists.mutable.empty()));
        assertEquals(Lists.mutable.with(2.0), this.newWith(3.0).collect(function, Lists.mutable.empty()));
    }

    @Test
    public void flatCollectWithTarget()
    {
        DoubleToObjectFunction<List<Double>> function = parameter -> Lists.mutable.with(parameter - 1);
        assertEquals(Bags.mutable.with(0.0, 1.0, 2.0), this.newWith(1.0, 2.0, 3.0).flatCollect(function, Bags.mutable.empty()));
        DoubleIterable iterable = this.newWith(1.0, 2.0, 2.0, 3.0, 3.0, 3.0);
        assertEquals(Sets.mutable.with(0.0, 1.0, 2.0), iterable.flatCollect(function, Sets.mutable.empty()));
        assertEquals(Lists.mutable.empty(), this.newWith().flatCollect(function, Lists.mutable.empty()));
        assertEquals(Lists.mutable.with(2.0), this.newWith(3.0).flatCollect(function, Lists.mutable.empty()));
    }

    @Test
    public void flatCollectIterableWithTarget()
    {
        DoubleToObjectFunction<Iterable<Double>> function = parameter -> Lists.mutable.with(parameter - 1).asLazy();
        assertEquals(Bags.mutable.with(0.0, 1.0, 2.0), this.newWith(1.0, 2.0, 3.0).flatCollect(function, Bags.mutable.empty()));
        DoubleIterable iterable = this.newWith(1.0, 2.0, 2.0, 3.0, 3.0, 3.0);
        assertEquals(Sets.mutable.with(0.0, 1.0, 2.0), iterable.flatCollect(function, Sets.mutable.empty()));
        assertEquals(Lists.mutable.empty(), this.newWith().flatCollect(function, Lists.mutable.empty()));
        assertEquals(Lists.mutable.with(2.0), this.newWith(3.0).flatCollect(function, Lists.mutable.empty()));
    }

    @Test
    public void collectPrimitivesToLists()
    {
        DoubleIterable iterable = this.newWith(1.0, 2.0);
        assertEquals(
                BooleanLists.mutable.with(true, true),
                iterable.collectBoolean(each -> true, BooleanLists.mutable.empty()));
        assertEquals(
                ByteLists.mutable.with((byte) 1, (byte) 1),
                iterable.collectByte(each -> (byte) 1, ByteLists.mutable.empty()));
        assertEquals(
                CharLists.mutable.with('a', 'a'),
                iterable.collectChar(each -> 'a', CharLists.mutable.empty()));
        assertEquals(
                ShortLists.mutable.with((short) 1, (short) 1),
                iterable.collectShort(each -> (short) 1, ShortLists.mutable.empty()));
        assertEquals(
                IntLists.mutable.with(1, 1),
                iterable.collectInt(each -> 1, IntLists.mutable.empty()));
        assertEquals(
                FloatLists.mutable.with(1.0f, 1.0f),
                iterable.collectFloat(each -> 1.0f, FloatLists.mutable.empty()));
        assertEquals(
                LongLists.mutable.with(1L, 1L),
                iterable.collectLong(each -> 1L, LongLists.mutable.empty()));
        assertEquals(
                DoubleLists.mutable.with(1.0d, 1.0d),
                iterable.collectDouble(each -> 1.0d, DoubleLists.mutable.empty()));
    }

    @Test
    public void collectPrimitivesToSets()
    {
        DoubleIterable iterable = this.newWith(1.0, 2.0);
        assertEquals(
                BooleanSets.mutable.with(false),
                iterable.collectBoolean(each -> false, BooleanSets.mutable.empty()));
        assertEquals(
                ByteSets.mutable.with((byte) 2),
                iterable.collectByte(each -> (byte) 2, ByteSets.mutable.empty()));
        assertEquals(
                CharSets.mutable.with('b'),
                iterable.collectChar(each -> 'b', CharSets.mutable.empty()));
        assertEquals(
                ShortSets.mutable.with((short) 2),
                iterable.collectShort(each -> (short) 2, ShortSets.mutable.empty()));
        assertEquals(
                IntSets.mutable.with(2),
                iterable.collectInt(each -> 2, IntSets.mutable.empty()));
        assertEquals(
                FloatSets.mutable.with(2.0f),
                iterable.collectFloat(each -> 2.0f, FloatSets.mutable.empty()));
        assertEquals(
                LongSets.mutable.with(2L),
                iterable.collectLong(each -> 2L, LongSets.mutable.empty()));
        assertEquals(
                DoubleSets.mutable.with(2.0d),
                iterable.collectDouble(each -> 2.0d, DoubleSets.mutable.empty()));
    }

    @Test
    public void select()
    {
        DoubleIterable iterable = this.classUnderTest();
        int size = iterable.size();
        Verify.assertSize(size >= 3 ? 3 : size, iterable.select(DoublePredicates.lessThan(4.0)));
        Verify.assertSize(size >= 2 ? 2 : size, iterable.select(DoublePredicates.lessThan(3.0)));
        DoubleIterable iterable1 = this.newWith(0.0, 1.0, 2.0, 2.0, 3.0, 3.0, 3.0);
        assertEquals(this.newMutableCollectionWith(0.0, 1.0), iterable1.select(DoublePredicates.lessThan(2.0)));
        assertEquals(this.newMutableCollectionWith(2.0, 2.0, 3.0, 3.0, 3.0), iterable1.select(DoublePredicates.greaterThan(1.0)));

        DoubleIterable iterable2 = this.newWith(0.0);
        Verify.assertSize(iterable2.size() == 1 ? 1 : 0, iterable2.select(DoublePredicates.alwaysTrue()));
        Verify.assertSize(0, iterable2.select(DoublePredicates.alwaysFalse()));
    }

    @Test
    public void selectWithTarget()
    {
        DoubleIterable iterable = this.classUnderTest();
        int size = iterable.size();
        Verify.assertSize(size >= 3 ? 3 : size, iterable.select(DoublePredicates.lessThan(4.0), DoubleSets.mutable.empty()));
        Verify.assertSize(size >= 2 ? 2 : size, iterable.select(DoublePredicates.lessThan(3.0), DoubleSets.mutable.empty()));
        DoubleIterable iterable1 = this.newWith(0.0, 1.0, 2.0, 2.0, 3.0, 3.0, 3.0);
        assertEquals(DoubleSets.mutable.with(0.0, 1.0), iterable1.select(DoublePredicates.lessThan(2.0), DoubleSets.mutable.empty()));
        assertEquals(DoubleSets.mutable.with(2.0, 3.0), iterable1.select(DoublePredicates.greaterThan(1.0), DoubleSets.mutable.empty()));
    }

    @Test
    public void reject()
    {
        DoubleIterable iterable = this.classUnderTest();
        int size = iterable.size();
        Verify.assertSize(size <= 3 ? 0 : size - 3, iterable.reject(DoublePredicates.lessThan(4.0)));
        Verify.assertSize(size <= 2 ? 0 : size - 2, iterable.reject(DoublePredicates.lessThan(3.0)));
        DoubleIterable iterable1 = this.newWith(0.0, 1.0, 2.0, 2.0, 3.0, 3.0, 3.0);
        assertEquals(this.newMutableCollectionWith(2.0, 2.0, 3.0, 3.0, 3.0), iterable1.reject(DoublePredicates.lessThan(2.0)));
        assertEquals(this.newMutableCollectionWith(0.0, 1.0), iterable1.reject(DoublePredicates.greaterThan(1.0)));

        DoubleIterable iterable2 = this.newWith(0.0);
        Verify.assertSize(iterable2.size() == 1 ? 1 : 0, iterable2.reject(DoublePredicates.alwaysFalse()));
        Verify.assertSize(0, iterable2.reject(DoublePredicates.alwaysTrue()));
    }

    @Test
    public void rejectWithTarget()
    {
        DoubleIterable iterable = this.classUnderTest();
        int size = iterable.size();
        Verify.assertSize(size <= 3 ? 0 : size - 3, iterable.reject(DoublePredicates.lessThan(4.0), DoubleSets.mutable.empty()));
        Verify.assertSize(size <= 2 ? 0 : size - 2, iterable.reject(DoublePredicates.lessThan(3.0), DoubleSets.mutable.empty()));
        DoubleIterable iterable1 = this.newWith(0.0, 1.0, 2.0, 2.0, 3.0, 3.0, 3.0);
        assertEquals(DoubleSets.mutable.with(2.0, 3.0), iterable1.reject(DoublePredicates.lessThan(2.0), DoubleSets.mutable.empty()));
        assertEquals(DoubleSets.mutable.with(0.0, 1.0), iterable1.reject(DoublePredicates.greaterThan(1.0), DoubleSets.mutable.empty()));
    }

    @Test
    public void detectIfNone()
    {
        DoubleIterable iterable = this.classUnderTest();
        int size = iterable.size();
        assertEquals(size >= 4 ? 4.0 : 0.0, iterable.detectIfNone(DoublePredicates.equal(4.0), 0.0), 0.0);
        assertEquals(size >= 2 ? 2.0 : 0.0, iterable.detectIfNone(DoublePredicates.equal(2.0), 0.0), 0.0);
        assertEquals(size > 0 ? 1.0 : 0.0, iterable.detectIfNone(DoublePredicates.lessThan(2.0), 0.0), 0.0);
        assertEquals(size > 3 ? 4.0 : 0.0, iterable.detectIfNone(DoublePredicates.greaterThan(3.0), 0.0), 0.0);

        DoubleIterable iterable1 = this.newWith(0.0, 1.0, 2.0, 2.0, 3.0, 3.0, 3.0);
        assertEquals(0.0, iterable1.detectIfNone(DoublePredicates.lessThan(1.0), 4.0), 0.0);
        assertEquals(3.0, iterable1.detectIfNone(DoublePredicates.greaterThan(2.0), 4.0), 0.0);
        assertEquals(4.0, iterable1.detectIfNone(DoublePredicates.greaterThan(4.0), 4.0), 0.0);
    }

    @Test
    public void max()
    {
        assertEquals(9.0, this.newWith(-1.0, -2.0, 9.0).max(), 0.0);
        assertEquals(-1.0, this.newWith(-1.0, -2.0, -9.0).max(), 0.0);
        assertEquals(32.0, this.newWith(1.0, 0.0, 9.0, 30.0, 31.0, 32.0).max(), 0.0);
        assertEquals(32.0, this.newWith(-1.0, 0.0, 9.0, 30.0, 31.0, 32.0).max(), 0.0);
        assertEquals(31.0, this.newWith(31.0, 0.0, 30.0).max(), 0.0);
        assertEquals(39.0, this.newWith(32.0, 39.0, 35.0).max(), 0.0);
        assertEquals(this.classUnderTest().size(), this.classUnderTest().max(), 0.0);
        assertEquals(32.5, this.newWith(-1.5, 31.8, 32.5).max(), 0.0);
        assertEquals(-1.5, this.newWith(-1.5, -31.8, -32.5).max(), 0.0);
        assertEquals(Double.POSITIVE_INFINITY, this.newWith(-1.5, 31.8, 32.5, Double.POSITIVE_INFINITY).max(), 0.0);
        assertEquals(Double.NaN, this.newWith(-1.5, 31.8, 32.5, Double.NaN, 31.5f).max(), 0.0);
        assertEquals(32.5, this.newWith(-1.5, 31.8, 32.5, Double.NEGATIVE_INFINITY, 31.5f).max(), 0.0);
    }

    @Test
    public void max_throws_emptyCollection()
    {
        assertThrows(NoSuchElementException.class, () -> this.newWith().max());
    }

    @Test
    public void min()
    {
        assertEquals(-2.0, this.newWith(-1.0, -2.0, 9.0).min(), 0.0);
        assertEquals(0.0, this.newWith(1.0, 0.0, 9.0, 30.0, 31.0, 32.0).min(), 0.0);
        assertEquals(-1.0, this.newWith(-1.0, 0.0, 9.0, 30.0, 31.0, 32.0).min(), 0.0);
        assertEquals(31.0, this.newWith(31.0, 32.0, 33.0).min(), 0.0);
        assertEquals(32.0, this.newWith(32.0, 39.0, 35.0).min(), 0.0);
        assertEquals(1.0, this.classUnderTest().min(), 0.0);
        assertEquals(-1.5, this.newWith(-1.5, 31.5, 32.5).min(), 0.0);
        assertEquals(1.5, this.newWith(1.5, 31.0, 30.0, Double.POSITIVE_INFINITY).min(), 0.0);
        assertEquals(31.5, this.newWith(31.5, 32.5, Double.NaN).min(), 0.0);
        assertEquals(Double.NEGATIVE_INFINITY, this.newWith(-1.5, 31.5, 32.5, Double.NEGATIVE_INFINITY, 31.5f).min(), 0.0);
    }

    @Test
    public void min_throws_emptyCollection()
    {
        assertThrows(NoSuchElementException.class, () -> this.newWith().min());
    }

    @Test
    public void minIfEmpty()
    {
        assertEquals(5.0, this.newWith().minIfEmpty(5.0), 0.0);
        assertEquals(0.0, this.newWith().minIfEmpty(0.0), 0.0);
        assertEquals(0.0, this.newWith(1.0, 0.0, 9.0, 7.0).minIfEmpty(5.0), 0.0);
        int size = this.classUnderTest().size();
        assertEquals(size == 0 ? 5.0 : 1.0, this.classUnderTest().minIfEmpty(5.0), 0.0);
    }

    @Test
    public void maxIfEmpty()
    {
        assertEquals(5.0, this.newWith().maxIfEmpty(5.0), 0.0);
        assertEquals(0.0, this.newWith().maxIfEmpty(0.0), 0.0);
        assertEquals(9.0, this.newWith(1.0, 0.0, 9.0, 7.0).maxIfEmpty(5.0), 0.0);
        int size = this.classUnderTest().size();
        assertEquals(size == 0 ? 5.0 : size, this.classUnderTest().maxIfEmpty(5.0), 0.0);
    }

    @Test
    public void sum()
    {
        int size = this.classUnderTest().size();
        long sum = (long) ((size * (size + 1)) / 2);
        assertEquals(sum, this.classUnderTest().sum(), 0.0);
        assertEquals(10.0, this.newWith(0.0, 1.0, 2.0, 3.0, 4.0).sum(), 0.0);
        assertEquals(93.0, this.newWith(30.0, 31.0, 32.0).sum(), 0.0);
    }

    @Test
    public void summaryStatistics()
    {
        int size = this.classUnderTest().size();
        long sum = (long) ((size * (size + 1)) / 2);
        assertEquals(sum, this.classUnderTest().summaryStatistics().getSum(), 0.0);
        assertEquals(10.0, this.newWith(0.0, 1.0, 2.0, 3.0, 4.0).summaryStatistics().getSum(), 0.0);
        assertEquals(93.0, this.newWith(30.0, 31.0, 32.0).summaryStatistics().getSum(), 0.0);
    }

    @Test
    public void sumConsistentRounding()
    {
        DoubleIterable iterable = this.newWith(Interval.oneTo(100_000)
                .toList()
                .shuffleThis()
                .collectDouble(i -> 1.0 / (i.doubleValue() * i.doubleValue() * i.doubleValue() * i.doubleValue()))
                .toArray());

        assertEquals(
                1.082323233711138,
                iterable.sum(),
                1.0e-15);
    }

    @Test
    public void average()
    {
        int size = this.classUnderTest().size();
        long sum = (long) ((size * (size + 1)) / 2);
        double average = sum / size;
        assertEquals(average, this.classUnderTest().average(), 0.0);
        assertEquals(2.5, this.newWith(1.0, 2.0, 3.0, 4.0).average(), 0.0);
        assertEquals(2.5, this.newWith(1.0, 2.0, 3.0, 4.0).average(), 0.0);
        assertEquals(31.0, this.newWith(30.0, 30.0, 31.0, 31.0, 32.0, 32.0).average(), 0.0);
    }

    @Test
    public void averageThrowsOnEmpty()
    {
        assertThrows(ArithmeticException.class, () -> this.newWith().average());
    }

    /**
     * @since 9.0
     */
    @Test
    public void averageIfEmpty()
    {
        assertEquals(2.5, this.newWith().averageIfEmpty(2.5), 0.0);
        int size = this.classUnderTest().size();
        long sum = (long) ((size * (size + 1)) / 2);
        double average = sum / size;
        assertEquals(average, this.classUnderTest().averageIfEmpty(0.0), 0.0);
        assertEquals(2.5, this.newWith(1.0, 2.0, 3.0, 4.0).averageIfEmpty(0.0), 0.0);
        assertEquals(2.5, this.newWith(1.0, 2.0, 3.0, 4.0).averageIfEmpty(0.0), 0.0);
        assertEquals(31.0, this.newWith(30.0, 30.0, 31.0, 31.0, 32.0, 32.0).averageIfEmpty(0.0), 0.0);
    }

    @Test
    public void median()
    {
        assertEquals(1.0, this.newWith(1.0).median(), 0.0);
        assertEquals(2.5, this.newWith(1.0, 2.0, 3.0, 4.0).median(), 0.0);
        assertEquals(3.0, this.newWith(1.0, 2.0, 3.0, 4.0, 5.0).median(), 0.0);
        assertEquals(31.0, this.newWith(30.0, 30.0, 31.0, 31.0, 32.0).median(), 0.0);
        assertEquals(30.5, this.newWith(1.0, 30.0, 30.0, 31.0, 31.0, 32.0).median(), 0.0);
    }

    @Test
    public void medianThrowsOnEmpty()
    {
        assertThrows(ArithmeticException.class, () -> this.newWith().median());
    }

    /**
     * @since 9.0
     */
    @Test
    public void medianIfEmpty()
    {
        assertEquals(2.5, this.newWith().medianIfEmpty(2.5), 0.0);
        assertEquals(1.0, this.newWith(1.0).medianIfEmpty(0.0), 0.0);
        assertEquals(2.5, this.newWith(1.0, 2.0, 3.0, 4.0).medianIfEmpty(0.0), 0.0);
        assertEquals(3.0, this.newWith(1.0, 2.0, 3.0, 4.0, 5.0).medianIfEmpty(0.0), 0.0);
        assertEquals(31.0, this.newWith(30.0, 30.0, 31.0, 31.0, 32.0).medianIfEmpty(0.0), 0.0);
        assertEquals(30.5, this.newWith(1.0, 30.0, 30.0, 31.0, 31.0, 32.0).medianIfEmpty(0.0), 0.0);
    }

    @Test
    public void toArray()
    {
        assertEquals(this.classUnderTest().size(), this.classUnderTest().toArray().length);
        DoubleIterable iterable = this.newWith(1.0, 2.0);
        assertTrue(Arrays.equals(new double[]{1.0, 2.0}, iterable.toArray())
                || Arrays.equals(new double[]{2.0, 1.0}, iterable.toArray()));
        assertTrue(Arrays.equals(new double[]{0.0, 1.0}, this.newWith(0.0, 1.0).toArray())
                || Arrays.equals(new double[]{1.0, 0.0}, this.newWith(0.0, 1.0).toArray()));
        assertTrue(Arrays.equals(new double[]{1.0, 31.0}, this.newWith(1.0, 31.0).toArray())
                || Arrays.equals(new double[]{31.0, 1.0}, this.newWith(1.0, 31.0).toArray()));
        assertTrue(Arrays.equals(new double[]{31.0, 35.0}, this.newWith(31.0, 35.0).toArray())
                || Arrays.equals(new double[]{35.0, 31.0}, this.newWith(31.0, 35.0).toArray()));
        assertArrayEquals(new double[]{}, this.newWith().toArray(), 0.0);
        assertArrayEquals(new double[]{32.0}, this.newWith(32.0).toArray(), 0.0);
    }

    @Test
    public void toArrayWithTargetArray()
    {
        double[] originalAsSortedArray = this.classUnderTest().toSortedArray();

        double[] target = new double[this.classUnderTest().size()];

        assertSame(target, this.classUnderTest().toArray(target));
        Arrays.sort(target);
        assertTrue(Arrays.equals(originalAsSortedArray, target));

        if (this.classUnderTest().size() > 0)
        {
            double[] targetTooSmall = new double[this.classUnderTest().size() - 1];
            double[] result = this.classUnderTest().toArray(targetTooSmall);
            assertNotSame(targetTooSmall, result);
            Arrays.sort(result);
            assertTrue(Arrays.equals(this.classUnderTest().toSortedArray(), result));
        }

        double[] targetTooBig = new double[this.classUnderTest().size() + 1];
        double[] bigResult = this.classUnderTest().toArray(targetTooBig);
        assertSame(targetTooBig, bigResult);
        Arrays.sort(targetTooBig);
        for (int i = 0; i < originalAsSortedArray.length; i++)
        {
            assertEquals(originalAsSortedArray[i], bigResult[i + 1], 0.0);
        }
    }

    @Test
    public void toSortedArray()
    {
        DoubleIterable iterable = this.classUnderTest();
        int size = iterable.size();
        double[] array = new double[size];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
        }

        assertArrayEquals(array, iterable.toSortedArray(), 0.0);
        assertArrayEquals(new double[]{1.0, 3.0, 7.0, 9.0},
                this.newWith(3.0, 1.0, 9.0, 7.0).toSortedArray(), 0.0);
    }

    @Test
    public void testEquals()
    {
        DoubleIterable iterable1 = this.newWith(1.0, 2.0, 3.0, 4.0);
        DoubleIterable iterable2 = this.newWith(1.0, 2.0, 3.0, 4.0);
        DoubleIterable iterable3 = this.newWith(5.0, 6.0, 7.0, 8.0);
        DoubleIterable iterable4 = this.newWith(5.0, 6.0, 7.0);
        DoubleIterable iterable5 = this.newWith(0.0, 1.0, 1.0, 2.0, 2.0, 2.0);
        DoubleIterable iterable6 = this.newWith(1.0, 31.0, 32.0);
        DoubleIterable iterable7 = this.newWith(35.0, 31.0, 1.0);
        DoubleIterable iterable8 = this.newWith(32.0, 31.0, 1.0, 50.0);
        DoubleIterable iterable9 = this.newWith(0.0, 1.0, 2.0);
        DoubleIterable iterable10 = this.newWith(0.0, 1.0, 3.0);
        DoubleIterable iterable11 = this.newWith(3.0, 1.0, 2.0);
        DoubleIterable iterable12 = this.newWith(3.0);

        Verify.assertEqualsAndHashCode(iterable1, iterable2);
        Verify.assertPostSerializedEqualsAndHashCode(iterable1);
        Verify.assertPostSerializedEqualsAndHashCode(iterable12);
        Verify.assertPostSerializedEqualsAndHashCode(iterable5);
        Verify.assertPostSerializedEqualsAndHashCode(iterable6);
        assertNotEquals(iterable12, iterable11);
        assertNotEquals(iterable1, iterable3);
        assertNotEquals(iterable1, iterable4);
        assertNotEquals(iterable6, iterable7);
        assertNotEquals(iterable6, iterable8);
        assertNotEquals(iterable9, iterable10);
        assertNotEquals(iterable9, iterable11);
        assertNotEquals(this.newWith(), this.newWith(100.0));
    }

    @Test
    public void testHashCode()
    {
        assertEquals(this.newObjectCollectionWith(1.0, 2.0, 3.0).hashCode(), this.newWith(1.0, 2.0, 3.0).hashCode());
        assertEquals(this.newObjectCollectionWith(0.0, 1.0, 31.0).hashCode(), this.newWith(0.0, 1.0, 31.0).hashCode());
        assertEquals(this.newObjectCollectionWith(32.0).hashCode(), this.newWith(32.0).hashCode());
        assertNotEquals(this.newObjectCollectionWith(32.0).hashCode(), this.newWith(0.0).hashCode());
        assertEquals(this.newObjectCollectionWith(31.0, 32.0, 50.0).hashCode(), this.newWith(31.0, 32.0, 50.0).hashCode());
        assertEquals(this.newObjectCollectionWith(32.0, 50.0, 60.0).hashCode(), this.newWith(32.0, 50.0, 60.0).hashCode());
        assertEquals(this.newObjectCollectionWith().hashCode(), this.newWith().hashCode());
    }

    @Test
    public void testToString()
    {
        assertEquals("[]", this.newWith().toString());
        assertEquals("[1.0]", this.newWith(1.0).toString());
        assertEquals("[31.0]", this.newWith(31.0).toString());
        assertEquals("[32.0]", this.newWith(32.0).toString());

        DoubleIterable iterable = this.newWith(1.0, 2.0);
        assertTrue("[1.0, 2.0]".equals(iterable.toString())
                || "[2.0, 1.0]".equals(iterable.toString()));

        DoubleIterable iterable1 = this.newWith(0.0, 31.0);
        assertTrue(
                iterable1.toString().equals("[0.0, 31.0]")
                        || iterable1.toString().equals("[31.0, 0.0]"), iterable1.toString());

        DoubleIterable iterable2 = this.newWith(31.0, 32.0);
        assertTrue(
                iterable2.toString().equals("[31.0, 32.0]")
                        || iterable2.toString().equals("[32.0, 31.0]"), iterable2.toString());

        DoubleIterable iterable3 = this.newWith(32.0, 33.0);
        assertTrue(
                iterable3.toString().equals("[32.0, 33.0]")
                        || iterable3.toString().equals("[33.0, 32.0]"), iterable3.toString());

        DoubleIterable iterable4 = this.newWith(0.0, 1.0);
        assertTrue(
                iterable4.toString().equals("[0.0, 1.0]")
                        || iterable4.toString().equals("[1.0, 0.0]"), iterable4.toString());
    }

    @Test
    public void makeString()
    {
        DoubleIterable iterable = this.classUnderTest();
        assertEquals("1.0", this.newWith(1.0).makeString("/"));
        assertEquals("31.0", this.newWith(31.0).makeString());
        assertEquals("32.0", this.newWith(32.0).makeString());
        assertEquals(iterable.toString(), iterable.makeString("[", ", ", "]"));
        assertEquals("", this.newWith().makeString());
        assertEquals("", this.newWith().makeString("/"));
        assertEquals("[]", this.newWith().makeString("[", ", ", "]"));

        DoubleIterable iterable1 = this.newWith(0.0, 31.0);
        assertTrue(
                iterable1.makeString().equals("0.0, 31.0")
                        || iterable1.makeString().equals("31.0, 0.0"), iterable1.makeString());

        DoubleIterable iterable2 = this.newWith(31.0, 32.0);
        assertTrue(
                iterable2.makeString("[", "/", "]").equals("[31.0/32.0]")
                        || iterable2.makeString("[", "/", "]").equals("[32.0/31.0]"), iterable2.makeString("[", "/", "]"));

        DoubleIterable iterable3 = this.newWith(32.0, 33.0);
        assertTrue(
                iterable3.makeString("/").equals("32.0/33.0")
                        || iterable3.makeString("/").equals("33.0/32.0"), iterable3.makeString("/"));

        DoubleIterable iterable4 = this.newWith(1.0, 2.0);
        assertTrue("1.0, 2.0".equals(iterable4.makeString())
                || "2.0, 1.0".equals(iterable4.makeString()));
        assertTrue("1.0/2.0".equals(iterable4.makeString("/"))
                || "2.0/1.0".equals(iterable4.makeString("/")));
        assertTrue("[1.0/2.0]".equals(iterable4.makeString("[", "/", "]"))
                || "[2.0/1.0]".equals(iterable4.makeString("[", "/", "]")));

        DoubleIterable iterable5 = this.newWith(0.0, 1.0);
        assertTrue(
                iterable5.makeString().equals("0.0, 1.0")
                        || iterable5.makeString().equals("1.0, 0.0"), iterable5.makeString());
        assertTrue(
                iterable5.makeString("[", "/", "]").equals("[0.0/1.0]")
                        || iterable5.makeString("[", "/", "]").equals("[1.0/0.0]"), iterable5.makeString("[", "/", "]"));
        assertTrue(
                iterable5.makeString("/").equals("0.0/1.0")
                        || iterable5.makeString("/").equals("1.0/0.0"), iterable5.makeString("/"));
    }

    @Test
    public void appendString()
    {
        StringBuilder appendable = new StringBuilder();
        this.newWith().appendString(appendable);
        assertEquals("", appendable.toString());
        this.newWith().appendString(appendable, "/");
        assertEquals("", appendable.toString());
        this.newWith().appendString(appendable, "[", ", ", "]");
        assertEquals("[]", appendable.toString());
        StringBuilder appendable1 = new StringBuilder();
        this.newWith(1.0).appendString(appendable1);
        assertEquals("1.0", appendable1.toString());
        StringBuilder appendable2 = new StringBuilder();

        DoubleIterable iterable = this.newWith(1.0, 2.0);
        iterable.appendString(appendable2);
        assertTrue("1.0, 2.0".equals(appendable2.toString())
                || "2.0, 1.0".equals(appendable2.toString()));
        StringBuilder appendable3 = new StringBuilder();
        iterable.appendString(appendable3, "/");
        assertTrue("1.0/2.0".equals(appendable3.toString())
                || "2.0/1.0".equals(appendable3.toString()));
        StringBuilder appendable4 = new StringBuilder();
        iterable.appendString(appendable4, "[", ", ", "]");
        assertEquals(iterable.toString(), appendable4.toString());

        StringBuilder appendable5 = new StringBuilder();
        this.newWith(31.0).appendString(appendable5);
        assertEquals("31.0", appendable5.toString());

        StringBuilder appendable6 = new StringBuilder();
        this.newWith(32.0).appendString(appendable6);
        assertEquals("32.0", appendable6.toString());

        StringBuilder appendable7 = new StringBuilder();
        DoubleIterable iterable1 = this.newWith(0.0, 31.0);
        iterable1.appendString(appendable7);
        assertTrue("0.0, 31.0".equals(appendable7.toString())
                || "31.0, 0.0".equals(appendable7.toString()), appendable7.toString());

        StringBuilder appendable8 = new StringBuilder();
        DoubleIterable iterable2 = this.newWith(31.0, 32.0);
        iterable2.appendString(appendable8, "/");
        assertTrue("31.0/32.0".equals(appendable8.toString())
                || "32.0/31.0".equals(appendable8.toString()), appendable8.toString());

        StringBuilder appendable9 = new StringBuilder();
        DoubleIterable iterable4 = this.newWith(32.0, 33.0);
        iterable4.appendString(appendable9, "[", "/", "]");
        assertTrue("[32.0/33.0]".equals(appendable9.toString())
                || "[33.0/32.0]".equals(appendable9.toString()), appendable9.toString());

        StringBuilder appendable10 = new StringBuilder();
        DoubleIterable iterable5 = this.newWith(0.0, 1.0);
        iterable5.appendString(appendable10);
        assertTrue("0.0, 1.0".equals(appendable10.toString())
                || "1.0, 0.0".equals(appendable10.toString()), appendable10.toString());
        StringBuilder appendable11 = new StringBuilder();
        iterable5.appendString(appendable11, "/");
        assertTrue("0.0/1.0".equals(appendable11.toString())
                || "1.0/0.0".equals(appendable11.toString()), appendable11.toString());
        StringBuilder appendable12 = new StringBuilder();
        iterable5.appendString(appendable12, "[", "/", "]");
        assertTrue("[0.0/1.0]".equals(appendable12.toString())
                || "[1.0/0.0]".equals(appendable12.toString()), appendable12.toString());
    }

    @Test
    public void toList()
    {
        DoubleIterable iterable = this.newWith(31.0, 32.0);
        assertTrue(DoubleArrayList.newListWith(31.0, 32.0).equals(iterable.toList())
                || DoubleArrayList.newListWith(32.0, 31.0).equals(iterable.toList()));
        assertEquals(DoubleArrayList.newListWith(0.0), this.newWith(0.0).toList());
        assertEquals(DoubleArrayList.newListWith(31.0), this.newWith(31.0).toList());
        assertEquals(DoubleArrayList.newListWith(32.0), this.newWith(32.0).toList());
        assertEquals(new DoubleArrayList(), this.newWith().toList());
    }

    @Test
    public void toSortedList()
    {
        assertEquals(DoubleArrayList.newListWith(), this.newWith().toSortedList());
        assertEquals(DoubleArrayList.newListWith(1.0), this.newWith(1.0).toSortedList());
        assertEquals(DoubleArrayList.newListWith(0.0, 1.0, 31.0), this.newWith(0.0, 31.0, 1.0).toSortedList());
        assertEquals(DoubleArrayList.newListWith(0.0, 1.0, 31.0, 32.0), this.newWith(0.0, 31.0, 32.0, 1.0).toSortedList());
    }

    @Test
    public void toSortedListByComparator()
    {
        DoubleIterable iterable = this.newWith(0.0, 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0);

        MutableDoubleList result = iterable.toSortedList((a, b) -> (int) ((int) ((int) a & 1) - ((int) b & 1))); // odd/even comparator

        assertNotSame(iterable, result);

        result
                .collectBoolean(e -> e % 2 == 0, BooleanLists.mutable.of())
                .forEachWithIndex((e, i) -> assertEquals(i < 5, e, "index " + i));
    }

    @Test
    public void toSortedListByFunctionNaturalOrder()
    {
        MutableList<String> list = Lists.mutable.of("Foo", "Bar", "Baz", "Waldo", "Qux");
        DoubleIterable index = this.newMutableCollectionWith(0.0, 1.0, 2.0, 3.0, 4.0);

        MutableDoubleList result = index.toSortedListBy(i -> list.get((int) i));

        assertNotSame(index, result);
        assertEquals(DoubleArrayList.newListWith(1.0, 2.0, 0.0, 4.0, 3.0), result);
    }

    @Test
    public void toSortedListByFunctionWithComparator()
    {
        MutableList<String> list = Lists.mutable.of("Foo", "Bar", "Baz", "Waldo", "Qux");
        DoubleIterable index = this.newMutableCollectionWith(0.0, 1.0, 2.0, 3.0, 4.0);

        MutableDoubleList result = index.toSortedListBy(i -> list.get((int) i), Comparators.naturalOrder().reversed());

        assertNotSame(index, result);
        assertEquals(DoubleArrayList.newListWith(3.0, 4.0, 0.0, 2.0, 1.0), result);
    }

    @Test
    public void toSet()
    {
        assertEquals(DoubleHashSet.newSetWith(), this.newWith().toSet());
        assertEquals(DoubleHashSet.newSetWith(1.0), this.newWith(1.0).toSet());
        assertEquals(DoubleHashSet.newSetWith(1.0, 2.0, 3.0), this.newWith(1.0, 2.0, 3.0).toSet());
        assertEquals(DoubleHashSet.newSetWith(0.0, 1.0, 31.0), this.newWith(0.0, 1.0, 31.0).toSet());
        assertEquals(DoubleHashSet.newSetWith(0.0, 1.0, 31.0, 32.0), this.newWith(0.0, 1.0, 31.0, 32.0).toSet());
        assertEquals(DoubleHashSet.newSetWith(1.0, 2.0, 3.0), this.newWith(1.0, 2.0, 2.0, 3.0, 3.0, 3.0).toSet());
    }

    @Test
    public void toBag()
    {
        assertEquals(new DoubleHashBag(), this.newWith().toBag());
        assertEquals(DoubleHashBag.newBagWith(1.0), this.newWith(1.0).toBag());
        assertEquals(DoubleHashBag.newBagWith(1.0, 2.0, 3.0), this.newWith(1.0, 2.0, 3.0).toBag());
        assertEquals(DoubleHashBag.newBagWith(1.0, 2.0, 2.0, 3.0, 3.0, 3.0), this.newWith(1.0, 2.0, 2.0, 3.0, 3.0, 3.0).toBag());
        assertEquals(DoubleHashBag.newBagWith(0.0, 1.0, 31.0, 32.0), this.newWith(0.0, 1.0, 31.0, 32.0).toBag());
    }

    @Test
    public void asLazy()
    {
        DoubleIterable iterable = this.classUnderTest();
        assertEquals(iterable.toBag(), iterable.asLazy().toBag());
        Verify.assertInstanceOf(LazyDoubleIterable.class, iterable.asLazy());

        DoubleIterable iterable1 = this.newWith(1.0, 2.0, 2.0, 3.0, 3.0, 3.0);
        assertEquals(iterable1.toBag(), iterable1.asLazy().toBag());
        Verify.assertInstanceOf(LazyDoubleIterable.class, iterable1.asLazy());

        DoubleIterable iterable2 = this.newWith(1.0, 2.0, 2.0, 3.0, 3.0, 3.0);
        assertEquals(iterable2.toBag(), iterable2.asLazy().toBag());
        Verify.assertInstanceOf(LazyDoubleIterable.class, iterable2.asLazy());

        DoubleIterable iterable3 = this.newWith();
        assertEquals(iterable3.toBag(), iterable3.asLazy().toBag());
        Verify.assertInstanceOf(LazyDoubleIterable.class, iterable3.asLazy());

        DoubleIterable iterable4 = this.newWith(1.0);
        assertEquals(iterable4.toBag(), iterable4.asLazy().toBag());
        Verify.assertInstanceOf(LazyDoubleIterable.class, iterable4.asLazy());
    }

    @Test
    public void injectInto()
    {
        DoubleIterable iterable1 = this.newWith(0.0, 2.0, 31.0);
        Double sum1 = iterable1.injectInto(Double.valueOf(0.0), (Double result, double value) -> Double.valueOf((double) (result + value + 1)));
        assertEquals(Double.valueOf(36.0), sum1);

        DoubleIterable iterable2 = this.newWith(1.0, 2.0, 31.0);
        Double sum2 = iterable2.injectInto(Double.valueOf(0.0), (Double result, double value) -> Double.valueOf((double) (result + value + 1)));
        assertEquals(Double.valueOf(37.0), sum2);

        DoubleIterable iterable3 = this.newWith(0.0, 1.0, 2.0, 31.0);
        Double sum3 = iterable3.injectInto(Double.valueOf(0.0), (Double result, double value) -> Double.valueOf((double) (result + value + 1)));
        assertEquals(Double.valueOf(38.0), sum3);
    }

    @Test
    public void injectIntoBoolean()
    {
        DoubleIterable iterable1 = this.newWith(0.0, 2.0, 31.0);
        boolean sum1 = iterable1.injectIntoBoolean(false, (boolean result, double value) -> (boolean) (result || value == 0.0));
        assertEquals(true, sum1);

        DoubleIterable iterable2 = this.newWith(1.0, 2.0, 31.0);
        boolean sum2 = iterable2.injectIntoBoolean(false, (boolean result, double value) -> (boolean) (result || value == 0.0));
        assertEquals(false, sum2);
    }

    @Test
    public void injectIntoByte()
    {
        DoubleIterable iterable1 = this.newWith(0.0, 2.0, 31.0);
        byte sum1 = iterable1.injectIntoByte((byte) 0, (byte result, double value) -> (byte) (result + value + 1));
        assertEquals((byte) 36, sum1);

        DoubleIterable iterable2 = this.newWith(1.0, 2.0, 31.0);
        byte sum2 = iterable2.injectIntoByte((byte) 0, (byte result, double value) -> (byte) (result + value + 1));
        assertEquals((byte) 37, sum2);

        DoubleIterable iterable3 = this.newWith(0.0, 1.0, 2.0, 31.0);
        byte sum3 = iterable3.injectIntoByte((byte) 0, (byte result, double value) -> (byte) (result + value + 1));
        assertEquals((byte) 38, sum3);
    }

    @Test
    public void injectIntoChar()
    {
        DoubleIterable iterable1 = this.newWith(0.0, 2.0, 31.0);
        char sum1 = iterable1.injectIntoChar((char) 0, (char result, double value) -> (char) (result + value + 1));
        assertEquals((char) 36, sum1);

        DoubleIterable iterable2 = this.newWith(1.0, 2.0, 31.0);
        char sum2 = iterable2.injectIntoChar((char) 0, (char result, double value) -> (char) (result + value + 1));
        assertEquals((char) 37, sum2);

        DoubleIterable iterable3 = this.newWith(0.0, 1.0, 2.0, 31.0);
        char sum3 = iterable3.injectIntoChar((char) 0, (char result, double value) -> (char) (result + value + 1));
        assertEquals((char) 38, sum3);
    }

    @Test
    public void injectIntoShort()
    {
        DoubleIterable iterable1 = this.newWith(0.0, 2.0, 31.0);
        short sum1 = iterable1.injectIntoShort((short) 0, (short result, double value) -> (short) (result + value + 1));
        assertEquals((short) 36, sum1);

        DoubleIterable iterable2 = this.newWith(1.0, 2.0, 31.0);
        short sum2 = iterable2.injectIntoShort((short) 0, (short result, double value) -> (short) (result + value + 1));
        assertEquals((short) 37, sum2);

        DoubleIterable iterable3 = this.newWith(0.0, 1.0, 2.0, 31.0);
        short sum3 = iterable3.injectIntoShort((short) 0, (short result, double value) -> (short) (result + value + 1));
        assertEquals((short) 38, sum3);
    }

    @Test
    public void injectIntoInt()
    {
        DoubleIterable iterable1 = this.newWith(0.0, 2.0, 31.0);
        int sum1 = iterable1.injectIntoInt(0, (int result, double value) -> (int) (result + value + 1));
        assertEquals(36, sum1);

        DoubleIterable iterable2 = this.newWith(1.0, 2.0, 31.0);
        int sum2 = iterable2.injectIntoInt(0, (int result, double value) -> (int) (result + value + 1));
        assertEquals(37, sum2);

        DoubleIterable iterable3 = this.newWith(0.0, 1.0, 2.0, 31.0);
        int sum3 = iterable3.injectIntoInt(0, (int result, double value) -> (int) (result + value + 1));
        assertEquals(38, sum3);
    }

    @Test
    public void injectIntoFloat()
    {
        DoubleIterable iterable1 = this.newWith(0.0, 2.0, 31.0);
        float sum1 = iterable1.injectIntoFloat(0.0f, (float result, double value) -> (float) (result + value + 1));
        assertEquals(36.0f, sum1, 0.001);

        DoubleIterable iterable2 = this.newWith(1.0, 2.0, 31.0);
        float sum2 = iterable2.injectIntoFloat(0.0f, (float result, double value) -> (float) (result + value + 1));
        assertEquals(37.0f, sum2, 0.001);

        DoubleIterable iterable3 = this.newWith(0.0, 1.0, 2.0, 31.0);
        float sum3 = iterable3.injectIntoFloat(0.0f, (float result, double value) -> (float) (result + value + 1));
        assertEquals(38.0f, sum3, 0.001);
    }

    @Test
    public void injectIntoLong()
    {
        DoubleIterable iterable1 = this.newWith(0.0, 2.0, 31.0);
        long sum1 = iterable1.injectIntoLong(0L, (long result, double value) -> (long) (result + value + 1));
        assertEquals(36L, sum1);

        DoubleIterable iterable2 = this.newWith(1.0, 2.0, 31.0);
        long sum2 = iterable2.injectIntoLong(0L, (long result, double value) -> (long) (result + value + 1));
        assertEquals(37L, sum2);

        DoubleIterable iterable3 = this.newWith(0.0, 1.0, 2.0, 31.0);
        long sum3 = iterable3.injectIntoLong(0L, (long result, double value) -> (long) (result + value + 1));
        assertEquals(38L, sum3);
    }

    @Test
    public void injectIntoDouble()
    {
        DoubleIterable iterable1 = this.newWith(0.0, 2.0, 31.0);
        double sum1 = iterable1.injectIntoDouble(0.0, (double result, double value) -> (double) (result + value + 1));
        assertEquals(36.0, sum1, 0.001);

        DoubleIterable iterable2 = this.newWith(1.0, 2.0, 31.0);
        double sum2 = iterable2.injectIntoDouble(0.0, (double result, double value) -> (double) (result + value + 1));
        assertEquals(37.0, sum2, 0.001);

        DoubleIterable iterable3 = this.newWith(0.0, 1.0, 2.0, 31.0);
        double sum3 = iterable3.injectIntoDouble(0.0, (double result, double value) -> (double) (result + value + 1));
        assertEquals(38.0, sum3, 0.001);
    }

    @Test
    public void reduceOnEmptyThrows()
    {
        assertThrows(
                NoSuchElementException.class,
                () -> this.newWith().reduce((double result, double value) -> result + value + 1.0));
    }

    @Test
    public void reduce()
    {
        DoubleIterable iterable1 = this.newWith(0.0, 2.0, 31.0);
        double sum1 = iterable1.reduce((double result, double value) -> result + value + 1.0);
        assertEquals(35.0, sum1, 0.001);

        DoubleIterable iterable2 = this.newWith(1.0, 2.0, 31.0);
        double sum2 = iterable2.reduce((double result, double value) -> result + value + 1.0);
        assertEquals(36.0, sum2, 0.001);

        DoubleIterable iterable3 = this.newWith(0.0, 1.0, 2.0, 31.0);
        double sum3 = iterable3.reduce((double result, double value) -> result + value + 1.0);
        assertEquals(37.0, sum3, 0.001);
    }

    @Test
    public void reduceIfEmpty()
    {
        double empty1 = this.newWith().reduceIfEmpty((double result, double value) -> result + value + 1.0, 1.0);
        assertEquals(1.0, empty1, 0.001);
        double empty2 = this.newWith().reduceIfEmpty((double result, double value) -> result + value + 1.0, 0.0);
        assertEquals(0.0, empty2, 0.001);

        DoubleIterable iterable1 = this.newWith(0.0, 2.0, 31.0);
        double sum1 = iterable1.reduceIfEmpty((double result, double value) -> result + value + 1.0, 0.0);
        assertEquals(35.0, sum1, 0.001);

        DoubleIterable iterable2 = this.newWith(1.0, 2.0, 31.0);
        double sum2 = iterable2.reduceIfEmpty((double result, double value) -> result + value + 1.0, 0.0);
        assertEquals(36.0, sum2, 0.001);

        DoubleIterable iterable3 = this.newWith(0.0, 1.0, 2.0, 31.0);
        double sum3 = iterable3.reduceIfEmpty((double result, double value) -> result + value + 1.0, 0.0);
        assertEquals(37.0, sum3, 0.001);
    }

    @Test
    public void chunk()
    {
        DoubleIterable iterable = this.newWith(0.0, 1.0, 2.0, 3.0, 4.0, 5.0);
        assertEquals(
                Lists.mutable.with(
                        this.newMutableCollectionWith(0.0),
                        this.newMutableCollectionWith(1.0),
                        this.newMutableCollectionWith(2.0),
                        this.newMutableCollectionWith(3.0),
                        this.newMutableCollectionWith(4.0),
                        this.newMutableCollectionWith(5.0)).toSet(),
                iterable.chunk(1).toSet());
        assertEquals(
                Lists.mutable.with(
                        this.newMutableCollectionWith(0.0, 1.0),
                        this.newMutableCollectionWith(2.0, 3.0),
                        this.newMutableCollectionWith(4.0, 5.0)).toSet(),
                iterable.chunk(2).toSet());
        assertEquals(
                Lists.mutable.with(
                        this.newMutableCollectionWith(0.0, 1.0, 2.0),
                        this.newMutableCollectionWith(3.0, 4.0, 5.0)).toSet(),
                iterable.chunk(3).toSet());
        assertEquals(
                Lists.mutable.with(
                        this.newMutableCollectionWith(0.0, 1.0, 2.0, 3.0),
                        this.newMutableCollectionWith(4.0, 5.0)).toSet(),
                iterable.chunk(4).toSet());
        assertEquals(
                Lists.mutable.with(this.newMutableCollectionWith(0.0, 1.0, 2.0, 3.0, 4.0, 5.0)).toSet(),
                iterable.chunk(6).toSet());
        assertEquals(
                Lists.mutable.with(this.newMutableCollectionWith(0.0, 1.0, 2.0, 3.0, 4.0, 5.0)).toSet(),
                iterable.chunk(7).toSet());
        assertEquals(Lists.mutable.with(), this.newWith().chunk(1));
        assertEquals(Lists.mutable.with(this.newMutableCollectionWith(0.0)), this.newWith(0.0).chunk(1));
        assertEquals(Lists.mutable.with(), this.newWith().chunk(1));

        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(0));
        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(-1));
        assertThrows(IllegalArgumentException.class, () -> this.newMutableCollectionWith().chunk(-1));
    }
}
