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
import java.util.List;
import java.util.NoSuchElementException;

import org.eclipse.collections.api.LongIterable;
import org.eclipse.collections.api.LazyLongIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.block.function.primitive.LongToObjectFunction;
import org.eclipse.collections.api.iterator.LongIterator;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.list.primitive.MutableLongList;
import org.eclipse.collections.impl.bag.mutable.primitive.LongHashBag;
import org.eclipse.collections.impl.block.factory.Comparators;
import org.eclipse.collections.impl.block.factory.primitive.LongPredicates;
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
import org.eclipse.collections.impl.list.mutable.primitive.LongArrayList;
import org.eclipse.collections.impl.set.mutable.primitive.LongHashSet;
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
 * Abstract JUnit test for {@link LongIterable}s
 * This file was automatically generated from template file abstractPrimitiveIterableTestCase.stg.
 */
public abstract class AbstractLongIterableTestCase
{
    protected abstract LongIterable classUnderTest();

    protected abstract LongIterable newWith(long... elements);

    protected abstract LongIterable newMutableCollectionWith(long... elements);

    protected abstract RichIterable<Long> newObjectCollectionWith(Long... elements);

    @Test
    public void newCollectionWith()
    {
        LongIterable iterable = this.newWith(1L, 2L, 3L);
        Verify.assertSize(3, iterable);
        Verify.assertSize(4, this.newWith(0L, 1L, 31L, 32L));
        assertTrue(iterable.containsAll(1L, 2L, 3L));

        LongIterable iterable1 = this.newWith();
        Verify.assertEmpty(iterable1);
        assertFalse(iterable1.containsAll(1L, 2L, 3L));

        LongIterable iterable2 = this.newWith(1L);
        Verify.assertSize(1, iterable2);
        assertFalse(iterable2.containsAll(1L, 2L, 3L));
    }

    @Test
    public void newCollection()
    {
        assertEquals(this.newMutableCollectionWith(), this.newWith());
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L), this.newWith(1L, 2L, 3L));
        assertEquals(this.newMutableCollectionWith(0L, 1L, 31L, 32L), this.newWith(0L, 1L, 31L, 32L));
    }

    @Test
    public void isEmpty()
    {
        Verify.assertEmpty(this.newWith());
        Verify.assertNotEmpty(this.classUnderTest());
        Verify.assertNotEmpty(this.newWith(0L, 1L, 31L, 32L));
        Verify.assertNotEmpty(this.newWith(0L, 1L, 2L));
        Verify.assertNotEmpty(this.newWith(0L, 31L));
        Verify.assertNotEmpty(this.newWith(31L, 32L));
        Verify.assertNotEmpty(this.newWith(32L, 33L));
    }

    @Test
    public void notEmpty()
    {
        assertFalse(this.newWith().notEmpty());
        assertTrue(this.classUnderTest().notEmpty());
        assertTrue(this.newWith(0L, 1L, 31L, 32L).notEmpty());
        assertTrue(this.newWith(0L, 1L, 2L).notEmpty());
        assertTrue(this.newWith(0L, 31L).notEmpty());
        assertTrue(this.newWith(31L, 32L).notEmpty());
        assertTrue(this.newWith(32L, 33L).notEmpty());
    }

    @Test
    public void tap()
    {
        MutableLongList tapResult = LongLists.mutable.empty();
        LongIterable collection = this.newWith(14L, 2L, 30L, 31L, 32L, 35L, 0L, 1L);
        assertSame(collection, collection.tap(tapResult::add));
        assertEquals(collection.toList(), tapResult);
    }

    @Test
    public void contains()
    {
        LongIterable iterable = this.newWith(14L, 2L, 30L, 31L, 32L, 35L, 0L, 1L);
        assertFalse(iterable.contains(29L));
        assertFalse(iterable.contains(49L));

        long[] numbers = {14L, 2L, 30L, 31L, 32L, 35L, 0L, 1L};
        for (long number : numbers)
        {
            assertTrue(iterable.contains(number));
        }

        assertFalse(iterable.contains(-1L));
        assertFalse(iterable.contains(29L));
        assertFalse(iterable.contains(49L));

        LongIterable iterable1 = this.newWith(0L, 1L, 1L, 2L, 2L, 2L);
        assertTrue(iterable1.contains(0L));
        assertTrue(iterable1.contains(1L));
        assertTrue(iterable1.contains(2L));
        assertFalse(iterable1.contains(3L));

        LongIterable iterable2 = this.classUnderTest();
        for (long each = 1; each <= iterable2.size(); each++)
        {
            assertTrue(iterable2.contains(each));
        }
        assertFalse(iterable2.contains(iterable2.size() + 1));
    }

    @Test
    public void containsAllArray()
    {
        assertTrue(this.classUnderTest().containsAll(this.classUnderTest().toArray()));
        assertFalse(this.classUnderTest().containsAll(this.classUnderTest().size() + 1));

        LongIterable iterable = this.newWith(1L, 2L, 3L);
        assertTrue(iterable.containsAll(1L));
        assertTrue(iterable.containsAll(1L, 2L, 3L));
        assertFalse(iterable.containsAll(1L, 2L, 3L, 4L));
        assertFalse(iterable.containsAll(1L, 2L, 4L));
        assertFalse(iterable.containsAll(4L, 5L, 6L));

        LongIterable iterable1 = this.newWith(14L, 2L, 30L, 32L, 35L, 0L, 1L);
        assertTrue(iterable1.containsAll(14L));
        assertTrue(iterable1.containsAll(35L));
        assertFalse(iterable1.containsAll(-1L));
        assertTrue(iterable1.containsAll(14L, 1L, 30L));
        assertTrue(iterable1.containsAll(14L, 1L, 32L));
        assertTrue(iterable1.containsAll(14L, 1L, 35L));
        assertFalse(iterable1.containsAll(0L, 2L, 35L, -1L));
        assertFalse(iterable1.containsAll(31L, -1L));

        LongIterable iterable2 = this.newWith(0L, 1L, 1L, 2L, 2L, 2L);
        assertTrue(iterable2.containsAll(0L));
        assertTrue(iterable2.containsAll(0L, 0L, 0L));
        assertTrue(iterable2.containsAll(0L, 1L, 1L));
        assertTrue(iterable2.containsAll(0L, 1L, 2L));
        assertFalse(iterable2.containsAll(0L, 1L, 2L, 3L, 4L));
        assertFalse(iterable2.containsAll(3L, 4L));

        int size = 33;
        long[] array = new long[size];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
        }

        LongIterable iterable3 = this.newWith(array);
        assertTrue(iterable3.containsAll(1L, 2L, 3L));
        assertTrue(iterable3.containsAll());
        assertFalse(iterable3.containsAll(3L, 4L, 5L, 33L, 34L));
        assertTrue(iterable3.containsAll(array));

        LongIterable iterable4 = LongSets.mutable.with(array);
        assertTrue(iterable4.containsAll(1L, 2L, 3L));
        assertTrue(iterable4.containsAll());
        assertFalse(iterable4.containsAll(3L, 4L, 5L, 33L, 34L));
        assertTrue(iterable4.containsAll(array));
    }

    @Test
    public void containsAllIterable()
    {
        LongIterable source = this.classUnderTest();
        assertTrue(source.containsAll(this.classUnderTest()));
        assertFalse(source.containsAll(LongArrayList.newListWith(source.size() + 1)));

        LongIterable iterable = this.newWith(1L, 2L, 3L);
        assertTrue(this.newWith().containsAll(new LongArrayList()));
        assertFalse(this.newWith().containsAll(LongArrayList.newListWith(1L)));
        assertTrue(iterable.containsAll(LongArrayList.newListWith(1L)));
        assertTrue(iterable.containsAll(LongArrayList.newListWith(1L, 2L, 3L)));
        assertFalse(iterable.containsAll(LongArrayList.newListWith(1L, 2L, 3L, 4L)));
        assertFalse(iterable.containsAll(LongArrayList.newListWith(1L, 2L, 4L)));
        assertFalse(iterable.containsAll(LongArrayList.newListWith(4L, 5L, 6L)));

        LongIterable iterable1 = this.newWith(14L, 2L, 30L, 32L, 35L, 0L, 1L);
        assertTrue(iterable1.containsAll(LongHashSet.newSetWith(14L)));
        assertTrue(iterable1.containsAll(LongHashSet.newSetWith(35L)));
        assertFalse(iterable1.containsAll(LongHashSet.newSetWith(-1L)));
        assertTrue(iterable1.containsAll(LongHashSet.newSetWith(14L, 1L, 30L)));
        assertTrue(iterable1.containsAll(LongHashSet.newSetWith(14L, 1L, 32L)));
        assertTrue(iterable1.containsAll(LongHashSet.newSetWith(14L, 1L, 35L)));
        assertFalse(iterable1.containsAll(LongHashSet.newSetWith(0L, 2L, 35L, -1L)));
        assertFalse(iterable1.containsAll(LongHashSet.newSetWith(31L, -1L)));

        LongIterable iterable2 = this.newWith(0L, 1L, 1L, 2L, 2L, 2L);
        assertTrue(iterable2.containsAll(LongArrayList.newListWith(0L)));
        assertTrue(iterable2.containsAll(LongArrayList.newListWith(0L, 0L, 0L)));
        assertTrue(iterable2.containsAll(LongArrayList.newListWith(0L, 1L, 1L)));
        assertTrue(iterable2.containsAll(LongArrayList.newListWith(0L, 1L, 2L)));
        assertFalse(iterable2.containsAll(LongArrayList.newListWith(0L, 1L, 2L, 3L, 4L)));
        assertFalse(iterable2.containsAll(LongArrayList.newListWith(3L, 4L)));

        int size = 33;
        long[] array = new long[size];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
        }

        LongIterable iterable3 = this.newWith(array);
        assertTrue(iterable3.containsAll(LongLists.immutable.with(1L, 2L, 3L)));
        assertTrue(iterable3.containsAll(LongLists.mutable.empty()));
        assertFalse(iterable3.containsAll(LongLists.mutable.with(3L, 4L, 5L, 33L, 34L)));
        assertTrue(iterable3.containsAll(LongLists.immutable.with(array)));

        LongIterable iterable4 = LongSets.mutable.with(array);
        assertTrue(iterable4.containsAll(LongLists.immutable.with(1L, 2L, 3L)));
        assertTrue(iterable4.containsAll(LongLists.mutable.empty()));
        assertFalse(iterable4.containsAll(LongLists.mutable.with(3L, 4L, 5L, 33L, 34L)));
        assertTrue(iterable4.containsAll(LongLists.immutable.with(array)));
    }

    @Test
    public void containsAnyArray()
    {
        LongIterable iterable = this.newWith(1L, 2L, 3L, 4L, 5L);
        assertTrue(iterable.containsAny(1L, 1L, 1L));
        assertFalse(iterable.containsAny());
        assertTrue(iterable.containsAny(1L, 2L, 3L));
        assertFalse(iterable.containsAny(6L, 7L, 8L));

        LongIterable iterable2 = this.newWith(0L, 1L, 3L, 7L);
        assertTrue(iterable2.containsAny(3L, 3L, 1L, 9L));
        assertFalse(iterable2.containsAny());
        assertTrue(iterable2.containsAny(-1L, 3L, 5L));
        assertFalse(iterable2.containsAny(2L, 4L, 6L));

        int size = 33;
        long[] array = new long[size];
        long[] unmatched = new long[size];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
            unmatched[i] = i + 34;
        }
        LongIterable iterable3 = this.newWith(array);
        assertTrue(iterable3.containsAny(array));
        assertFalse(iterable3.containsAny(unmatched));

        LongIterable iterable4 = LongSets.mutable.with(array);
        assertTrue(iterable4.containsAny(array));
        assertFalse(iterable4.containsAny(unmatched));

        LongIterable emptyIterable = this.newWith();
        assertFalse(emptyIterable.containsAny());
        assertFalse(emptyIterable.containsAny(0L, 0L));
        assertFalse(emptyIterable.containsAny(-1L));
        assertFalse(emptyIterable.containsAny(1L, 2L, 3L));
    }

    @Test
    public void containsAnyIterable()
    {
        LongIterable iterable = this.newWith(1L, 2L, 3L, 4L, 5L);
        assertTrue(iterable.containsAny(LongLists.immutable.with(1L, 1L, 1L)));
        assertFalse(iterable.containsAny(LongLists.mutable.empty()));
        assertTrue(iterable.containsAny(LongLists.immutable.with(1L, 2L, 3L)));
        assertFalse(iterable.containsAny(LongLists.mutable.with(6L, 7L, 8L)));

        LongIterable iterable2 = this.newWith(0L, 1L, 3L, 7L);
        assertTrue(iterable2.containsAny(LongSets.immutable.with(3L, 3L, 1L, 9L)));
        assertFalse(iterable2.containsAny(LongSets.mutable.empty()));
        assertTrue(iterable2.containsAny(LongSets.immutable.with(-1L, 3L, 5L)));
        assertFalse(iterable2.containsAny(LongSets.mutable.with(2L, 4L, 6L)));

        LongIterable emptyIterable = this.newWith();
        assertFalse(emptyIterable.containsAny(LongLists.mutable.empty()));
        assertFalse(emptyIterable.containsAny(LongLists.immutable.with(0L, 0L)));
        assertFalse(emptyIterable.containsAny(LongLists.mutable.with(-1L)));
        assertFalse(emptyIterable.containsAny(LongLists.immutable.with(1L, 2L, 3L)));

        int size = 33;
        long[] array = new long[size];
        long[] unmatched = new long[size];
        long[] bigger = new long[size + 1];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
            bigger[i] = i + 1;
            unmatched[i] = i + 34;
        }
        bigger[size - 1] = 33L;

        LongIterable iterable3 = this.newWith(array);
        assertTrue(iterable3.containsAny(LongLists.immutable.with(array)));
        assertFalse(iterable3.containsAny(LongLists.mutable.with(unmatched)));
        assertFalse(iterable3.containsAny(LongSets.mutable.with(unmatched)));
        assertTrue(iterable3.containsAny(LongSets.mutable.with(bigger)));

        LongIterable iterable4 = LongSets.mutable.with(array);
        assertTrue(iterable4.containsAny(LongLists.immutable.with(array)));
        assertFalse(iterable4.containsAny(LongLists.mutable.with(unmatched)));
        assertTrue(iterable4.containsAny(LongSets.immutable.with(array)));
        assertTrue(iterable4.containsAny(LongSets.immutable.with(bigger)));
    }

    @Test
    public void containsNoneArray()
    {
        LongIterable iterable = this.newWith(1L, 2L, 3L);
        assertFalse(iterable.containsNone(1L, 1L));
        assertTrue(iterable.containsNone());
        assertFalse(iterable.containsNone(3L, 4L, 5L, 6L));
        assertTrue(iterable.containsNone(7L, 8L, 11L));

        LongIterable iterable2 = this.newWith(0L, 1L, 3L, 7L);
        assertTrue(iterable2.containsNone(2L, 4L, 6L));
        assertTrue(iterable2.containsNone());
        assertFalse(iterable2.containsNone(-1L, 1L, 3L));
        assertFalse(iterable2.containsNone(7L, 3L, 1L, 0L));

        int size = 33;
        long[] array = new long[size];
        long[] unmatched = new long[size];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
            unmatched[i] = i + 34;
        }
        LongIterable iterable3 = this.newWith(array);
        assertFalse(iterable3.containsNone(array));
        assertTrue(iterable3.containsNone(unmatched));

        LongIterable iterable4 = LongSets.mutable.with(array);
        assertFalse(iterable4.containsNone(array));
        assertTrue(iterable4.containsNone(unmatched));

        LongIterable emptyIterable = this.newWith();
        assertTrue(emptyIterable.containsNone(1L, 2L, 3L));
        assertTrue(emptyIterable.containsNone());
        assertTrue(emptyIterable.containsNone(-1L, 5L));
        assertTrue(emptyIterable.containsNone(0L));
    }

    @Test
    public void containsNoneIterable()
    {
        LongIterable iterable = this.newWith(1L, 2L, 3L);
        assertFalse(iterable.containsNone(LongLists.immutable.with(1L, 1L)));
        assertTrue(iterable.containsNone(LongLists.mutable.empty()));
        assertFalse(iterable.containsNone(LongLists.mutable.with(3L, 4L, 5L, 6L)));
        assertTrue(iterable.containsNone(LongLists.immutable.with(7L, 8L, 11L)));

        LongIterable iterable2 = this.newWith(0L, 1L, 3L, 7L);
        assertTrue(iterable2.containsNone(LongSets.immutable.with(2L, 4L, 6L)));
        assertTrue(iterable2.containsNone(LongSets.mutable.empty()));
        assertFalse(iterable2.containsNone(LongSets.immutable.with(-1L, 1L, 3L)));
        assertFalse(iterable2.containsNone(LongSets.mutable.with(7L, 3L, 1L, 0L)));

        LongIterable emptyIterable = this.newWith();
        assertTrue(emptyIterable.containsNone(LongLists.immutable.with(1L, 2L, 3L)));
        assertTrue(emptyIterable.containsNone(LongLists.mutable.empty()));
        assertTrue(emptyIterable.containsNone(LongLists.immutable.with(-1L, 5L)));
        assertTrue(emptyIterable.containsNone(LongLists.mutable.with(0L)));

        int size = 33;
        long[] array = new long[size];
        long[] unmatched = new long[size];
        long[] bigger = new long[size + 1];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
            bigger[i] = i + 1;
            unmatched[i] = i + 34;
        }
        bigger[size - 1] = 33L;

        LongIterable iterable3 = this.newWith(array);
        assertFalse(iterable3.containsNone(LongLists.immutable.with(array)));
        assertTrue(iterable3.containsNone(LongLists.mutable.with(unmatched)));
        assertTrue(iterable3.containsNone(LongSets.mutable.with(unmatched)));
        assertFalse(iterable3.containsNone(LongSets.mutable.with(bigger)));

        LongIterable iterable4 = LongSets.mutable.with(array);
        assertFalse(iterable4.containsNone(LongLists.immutable.with(array)));
        assertTrue(iterable4.containsNone(LongLists.mutable.with(unmatched)));
        assertFalse(iterable4.containsNone(LongSets.immutable.with(array)));
        assertFalse(iterable4.containsNone(LongSets.immutable.with(bigger)));
    }

    @Test
    public abstract void longIterator();

    @Test
    public void longIterator_throws()
    {
        LongIterator iterator = this.classUnderTest().longIterator();
        while (iterator.hasNext())
        {
            iterator.next();
        }
        assertThrows(NoSuchElementException.class, () -> iterator.next());
    }

    @Test
    public void longIterator_throws_non_empty_collection()
    {
        LongIterable iterable = this.newWith(1L, 2L, 3L);
        LongIterator iterator = iterable.longIterator();
        while (iterator.hasNext())
        {
            iterator.next();
        }
        assertThrows(NoSuchElementException.class, () -> iterator.next());
    }

    @Test
    public void forEach()
    {
        long[] sum = new long[1];
        this.classUnderTest().forEach(each -> sum[0] += each);

        int size = this.classUnderTest().size();
        long sum1 = (long) ((size * (size + 1)) / 2);
        assertEquals(sum1, sum[0]);
    }

    @Test
    public void size()
    {
        Verify.assertSize(0, this.newWith());
        Verify.assertSize(1, this.newWith(3L));
        Verify.assertSize(3, this.newWith(1L, 2L, 3L));
    }

    @Test
    public void count()
    {
        LongIterable iterable = this.classUnderTest();
        int size = iterable.size();
        assertEquals(size >= 3 ? 3 : size, iterable.count(LongPredicates.lessThan(4L)));
        assertEquals(2L, this.newWith(1L, 0L, 2L).count(LongPredicates.greaterThan(0L)));

        assertEquals(1, this.newWith(1L).count(LongPredicates.alwaysTrue()));
        assertEquals(0, this.newWith(1L).count(LongPredicates.alwaysFalse()));
    }

    @Test
    public void anySatisfy()
    {
        assertTrue(this.newWith(1L, -1L, 2L).anySatisfy(LongPredicates.greaterThan(0L)));
        assertFalse(this.newWith(1L, -1L, 2L).anySatisfy(LongPredicates.equal(0L)));
        assertTrue(this.newWith(-1L, -1L, -2L, 31L, 32L).anySatisfy(LongPredicates.greaterThan(0L)));
        assertTrue(this.newWith(2L, -1L, -2L, 31L, 32L).anySatisfy(LongPredicates.greaterThan(0L)));
        assertFalse(this.newWith(1L, -1L, 31L, 32L).anySatisfy(LongPredicates.equal(0L)));
        assertTrue(this.newWith(32L).anySatisfy(LongPredicates.greaterThan(0L)));
        LongIterable iterable = this.newWith(0L, 1L, 2L);
        assertTrue(iterable.anySatisfy(value -> value < 3L));
        assertFalse(iterable.anySatisfy(LongPredicates.greaterThan(3L)));

        LongIterable iterable1 = this.classUnderTest();
        int size = iterable1.size();
        assertEquals(size > 3, iterable1.anySatisfy(LongPredicates.greaterThan(3L)));
        assertEquals(size != 0, iterable1.anySatisfy(LongPredicates.lessThan(3L)));
    }

    @Test
    public void allSatisfy()
    {
        assertFalse(this.newWith(1L, 0L, 2L).allSatisfy(LongPredicates.greaterThan(0L)));
        assertTrue(this.newWith(1L, 2L, 3L).allSatisfy(LongPredicates.greaterThan(0L)));
        assertFalse(this.newWith(1L, 0L, 31L, 32L).allSatisfy(LongPredicates.greaterThan(0L)));
        assertFalse(this.newWith(1L, 0L, 31L, 32L).allSatisfy(LongPredicates.greaterThan(0L)));
        assertTrue(this.newWith(1L, 2L, 31L, 32L).allSatisfy(LongPredicates.greaterThan(0L)));
        assertFalse(this.newWith(32L).allSatisfy(LongPredicates.equal(33L)));
        assertFalse(this.newWith(-32L).allSatisfy(LongPredicates.equal(33L)));
        LongIterable iterable = this.newWith(0L, 1L, 2L);
        assertFalse(iterable.allSatisfy(value -> 3L < value));
        assertTrue(iterable.allSatisfy(LongPredicates.lessThan(3L)));

        LongIterable iterable1 = this.classUnderTest();
        int size = iterable1.size();
        assertEquals(size == 0, iterable1.allSatisfy(LongPredicates.greaterThan(3L)));
        assertEquals(size < 3, iterable1.allSatisfy(LongPredicates.lessThan(3L)));
    }

    @Test
    public void noneSatisfy()
    {
        assertFalse(this.newWith(1L, 0L, 2L).noneSatisfy(LongPredicates.greaterThan(0L)));
        assertFalse(this.newWith(1L, 0L, 2L).noneSatisfy(LongPredicates.equal(0L)));
        assertTrue(this.newWith(1L, 2L, 3L).noneSatisfy(LongPredicates.greaterThan(3L)));
        assertFalse(this.newWith(1L, 0L, 31L, 32L).noneSatisfy(LongPredicates.greaterThan(0L)));
        assertFalse(this.newWith(1L, 0L, 31L, 32L).noneSatisfy(LongPredicates.greaterThan(0L)));
        assertTrue(this.newWith(1L, 2L, 31L, 32L).noneSatisfy(LongPredicates.lessThan(0L)));
        assertFalse(this.newWith(32L).noneSatisfy(LongPredicates.greaterThan(0L)));
        LongIterable iterable = this.newWith(0L, 1L, 2L);
        assertFalse(iterable.noneSatisfy(value -> 1L < value));
        assertTrue(iterable.noneSatisfy(LongPredicates.greaterThan(3L)));

        LongIterable iterable1 = this.classUnderTest();
        int size = iterable1.size();
        assertEquals(size <= 3, iterable1.noneSatisfy(LongPredicates.greaterThan(3L)));
        assertEquals(size == 0, iterable1.noneSatisfy(LongPredicates.lessThan(3L)));
    }

    @Test
    public void collect()
    {
        LongToObjectFunction<Long> function = parameter -> parameter - 1;
        assertEquals(this.newObjectCollectionWith(0L, 1L, 2L), this.newWith(1L, 2L, 3L).collect(function));
        LongIterable iterable = this.newWith(1L, 2L, 2L, 3L, 3L, 3L);
        assertEquals(this.newObjectCollectionWith(0L, 1L, 1L, 2L, 2L, 2L), iterable.collect(function));
        assertEquals(this.newObjectCollectionWith(), this.newWith().collect(function));
        assertEquals(this.newObjectCollectionWith(2L), this.newWith(3L).collect(function));
    }

    @Test
    public void collectWithTarget()
    {
        LongToObjectFunction<Long> function = parameter -> parameter - 1;
        assertEquals(Bags.mutable.with(0L, 1L, 2L), this.newWith(1L, 2L, 3L).collect(function, Bags.mutable.empty()));
        LongIterable iterable = this.newWith(1L, 2L, 2L, 3L, 3L, 3L);
        assertEquals(Sets.mutable.with(0L, 1L, 2L), iterable.collect(function, Sets.mutable.empty()));
        assertEquals(Lists.mutable.empty(), this.newWith().collect(function, Lists.mutable.empty()));
        assertEquals(Lists.mutable.with(2L), this.newWith(3L).collect(function, Lists.mutable.empty()));
    }

    @Test
    public void flatCollectWithTarget()
    {
        LongToObjectFunction<List<Long>> function = parameter -> Lists.mutable.with(parameter - 1);
        assertEquals(Bags.mutable.with(0L, 1L, 2L), this.newWith(1L, 2L, 3L).flatCollect(function, Bags.mutable.empty()));
        LongIterable iterable = this.newWith(1L, 2L, 2L, 3L, 3L, 3L);
        assertEquals(Sets.mutable.with(0L, 1L, 2L), iterable.flatCollect(function, Sets.mutable.empty()));
        assertEquals(Lists.mutable.empty(), this.newWith().flatCollect(function, Lists.mutable.empty()));
        assertEquals(Lists.mutable.with(2L), this.newWith(3L).flatCollect(function, Lists.mutable.empty()));
    }

    @Test
    public void flatCollectIterableWithTarget()
    {
        LongToObjectFunction<Iterable<Long>> function = parameter -> Lists.mutable.with(parameter - 1).asLazy();
        assertEquals(Bags.mutable.with(0L, 1L, 2L), this.newWith(1L, 2L, 3L).flatCollect(function, Bags.mutable.empty()));
        LongIterable iterable = this.newWith(1L, 2L, 2L, 3L, 3L, 3L);
        assertEquals(Sets.mutable.with(0L, 1L, 2L), iterable.flatCollect(function, Sets.mutable.empty()));
        assertEquals(Lists.mutable.empty(), this.newWith().flatCollect(function, Lists.mutable.empty()));
        assertEquals(Lists.mutable.with(2L), this.newWith(3L).flatCollect(function, Lists.mutable.empty()));
    }

    @Test
    public void collectPrimitivesToLists()
    {
        LongIterable iterable = this.newWith(1L, 2L);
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
        LongIterable iterable = this.newWith(1L, 2L);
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
        LongIterable iterable = this.classUnderTest();
        int size = iterable.size();
        Verify.assertSize(size >= 3 ? 3 : size, iterable.select(LongPredicates.lessThan(4L)));
        Verify.assertSize(size >= 2 ? 2 : size, iterable.select(LongPredicates.lessThan(3L)));
        LongIterable iterable1 = this.newWith(0L, 1L, 2L, 2L, 3L, 3L, 3L);
        assertEquals(this.newMutableCollectionWith(0L, 1L), iterable1.select(LongPredicates.lessThan(2L)));
        assertEquals(this.newMutableCollectionWith(2L, 2L, 3L, 3L, 3L), iterable1.select(LongPredicates.greaterThan(1L)));

        LongIterable iterable2 = this.newWith(0L);
        Verify.assertSize(iterable2.size() == 1 ? 1 : 0, iterable2.select(LongPredicates.alwaysTrue()));
        Verify.assertSize(0, iterable2.select(LongPredicates.alwaysFalse()));
    }

    @Test
    public void selectWithTarget()
    {
        LongIterable iterable = this.classUnderTest();
        int size = iterable.size();
        Verify.assertSize(size >= 3 ? 3 : size, iterable.select(LongPredicates.lessThan(4L), LongSets.mutable.empty()));
        Verify.assertSize(size >= 2 ? 2 : size, iterable.select(LongPredicates.lessThan(3L), LongSets.mutable.empty()));
        LongIterable iterable1 = this.newWith(0L, 1L, 2L, 2L, 3L, 3L, 3L);
        assertEquals(LongSets.mutable.with(0L, 1L), iterable1.select(LongPredicates.lessThan(2L), LongSets.mutable.empty()));
        assertEquals(LongSets.mutable.with(2L, 3L), iterable1.select(LongPredicates.greaterThan(1L), LongSets.mutable.empty()));
    }

    @Test
    public void reject()
    {
        LongIterable iterable = this.classUnderTest();
        int size = iterable.size();
        Verify.assertSize(size <= 3 ? 0 : size - 3, iterable.reject(LongPredicates.lessThan(4L)));
        Verify.assertSize(size <= 2 ? 0 : size - 2, iterable.reject(LongPredicates.lessThan(3L)));
        LongIterable iterable1 = this.newWith(0L, 1L, 2L, 2L, 3L, 3L, 3L);
        assertEquals(this.newMutableCollectionWith(2L, 2L, 3L, 3L, 3L), iterable1.reject(LongPredicates.lessThan(2L)));
        assertEquals(this.newMutableCollectionWith(0L, 1L), iterable1.reject(LongPredicates.greaterThan(1L)));

        LongIterable iterable2 = this.newWith(0L);
        Verify.assertSize(iterable2.size() == 1 ? 1 : 0, iterable2.reject(LongPredicates.alwaysFalse()));
        Verify.assertSize(0, iterable2.reject(LongPredicates.alwaysTrue()));
    }

    @Test
    public void rejectWithTarget()
    {
        LongIterable iterable = this.classUnderTest();
        int size = iterable.size();
        Verify.assertSize(size <= 3 ? 0 : size - 3, iterable.reject(LongPredicates.lessThan(4L), LongSets.mutable.empty()));
        Verify.assertSize(size <= 2 ? 0 : size - 2, iterable.reject(LongPredicates.lessThan(3L), LongSets.mutable.empty()));
        LongIterable iterable1 = this.newWith(0L, 1L, 2L, 2L, 3L, 3L, 3L);
        assertEquals(LongSets.mutable.with(2L, 3L), iterable1.reject(LongPredicates.lessThan(2L), LongSets.mutable.empty()));
        assertEquals(LongSets.mutable.with(0L, 1L), iterable1.reject(LongPredicates.greaterThan(1L), LongSets.mutable.empty()));
    }

    @Test
    public void detectIfNone()
    {
        LongIterable iterable = this.classUnderTest();
        int size = iterable.size();
        assertEquals(size >= 4 ? 4L : 0L, iterable.detectIfNone(LongPredicates.equal(4L), 0L));
        assertEquals(size >= 2 ? 2L : 0L, iterable.detectIfNone(LongPredicates.equal(2L), 0L));
        assertEquals(size > 0 ? 1L : 0L, iterable.detectIfNone(LongPredicates.lessThan(2L), 0L));
        assertEquals(size > 3 ? 4L : 0L, iterable.detectIfNone(LongPredicates.greaterThan(3L), 0L));

        LongIterable iterable1 = this.newWith(0L, 1L, 2L, 2L, 3L, 3L, 3L);
        assertEquals(0L, iterable1.detectIfNone(LongPredicates.lessThan(1L), 4L));
        assertEquals(3L, iterable1.detectIfNone(LongPredicates.greaterThan(2L), 4L));
        assertEquals(4L, iterable1.detectIfNone(LongPredicates.greaterThan(4L), 4L));
    }

    @Test
    public void max()
    {
        assertEquals(9L, this.newWith(-1L, -2L, 9L).max());
        assertEquals(-1L, this.newWith(-1L, -2L, -9L).max());
        assertEquals(32L, this.newWith(1L, 0L, 9L, 30L, 31L, 32L).max());
        assertEquals(32L, this.newWith(-1L, 0L, 9L, 30L, 31L, 32L).max());
        assertEquals(31L, this.newWith(31L, 0L, 30L).max());
        assertEquals(39L, this.newWith(32L, 39L, 35L).max());
        assertEquals(this.classUnderTest().size(), this.classUnderTest().max());
    }

    @Test
    public void max_throws_emptyCollection()
    {
        assertThrows(NoSuchElementException.class, () -> this.newWith().max());
    }

    @Test
    public void min()
    {
        assertEquals(-2L, this.newWith(-1L, -2L, 9L).min());
        assertEquals(0L, this.newWith(1L, 0L, 9L, 30L, 31L, 32L).min());
        assertEquals(-1L, this.newWith(-1L, 0L, 9L, 30L, 31L, 32L).min());
        assertEquals(31L, this.newWith(31L, 32L, 33L).min());
        assertEquals(32L, this.newWith(32L, 39L, 35L).min());
        assertEquals(1L, this.classUnderTest().min());
    }

    @Test
    public void min_throws_emptyCollection()
    {
        assertThrows(NoSuchElementException.class, () -> this.newWith().min());
    }

    @Test
    public void minIfEmpty()
    {
        assertEquals(5L, this.newWith().minIfEmpty(5L));
        assertEquals(0L, this.newWith().minIfEmpty(0L));
        assertEquals(0L, this.newWith(1L, 0L, 9L, 7L).minIfEmpty(5L));
        int size = this.classUnderTest().size();
        assertEquals(size == 0 ? 5L : 1L, this.classUnderTest().minIfEmpty(5L));
    }

    @Test
    public void maxIfEmpty()
    {
        assertEquals(5L, this.newWith().maxIfEmpty(5L));
        assertEquals(0L, this.newWith().maxIfEmpty(0L));
        assertEquals(9L, this.newWith(1L, 0L, 9L, 7L).maxIfEmpty(5L));
        int size = this.classUnderTest().size();
        assertEquals(size == 0 ? 5L : size, this.classUnderTest().maxIfEmpty(5L));
    }

    @Test
    public void sum()
    {
        int size = this.classUnderTest().size();
        long sum = (long) ((size * (size + 1)) / 2);
        assertEquals(sum, this.classUnderTest().sum());
        assertEquals(10L, this.newWith(0L, 1L, 2L, 3L, 4L).sum());
        assertEquals(93L, this.newWith(30L, 31L, 32L).sum());
    }

    @Test
    public void summaryStatistics()
    {
        int size = this.classUnderTest().size();
        long sum = (long) ((size * (size + 1)) / 2);
        assertEquals(sum, this.classUnderTest().summaryStatistics().getSum());
        assertEquals(10L, this.newWith(0L, 1L, 2L, 3L, 4L).summaryStatistics().getSum());
        assertEquals(93L, this.newWith(30L, 31L, 32L).summaryStatistics().getSum());
    }

    @Test
    public void average()
    {
        int size = this.classUnderTest().size();
        long sum = (long) ((size * (size + 1)) / 2);
        double average = sum / size;
        assertEquals(average, this.classUnderTest().average(), 0.0);
        assertEquals(2.5, this.newWith(1L, 2L, 3L, 4L).average(), 0.0);
        assertEquals(2.5, this.newWith(1L, 2L, 3L, 4L).average(), 0.0);
        assertEquals(31.0, this.newWith(30L, 30L, 31L, 31L, 32L, 32L).average(), 0.0);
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
        assertEquals(2.5, this.newWith(1L, 2L, 3L, 4L).averageIfEmpty(0.0), 0.0);
        assertEquals(2.5, this.newWith(1L, 2L, 3L, 4L).averageIfEmpty(0.0), 0.0);
        assertEquals(31.0, this.newWith(30L, 30L, 31L, 31L, 32L, 32L).averageIfEmpty(0.0), 0.0);
    }

    @Test
    public void median()
    {
        assertEquals(1.0, this.newWith(1L).median(), 0.0);
        assertEquals(2.5, this.newWith(1L, 2L, 3L, 4L).median(), 0.0);
        assertEquals(3.0, this.newWith(1L, 2L, 3L, 4L, 5L).median(), 0.0);
        assertEquals(31.0, this.newWith(30L, 30L, 31L, 31L, 32L).median(), 0.0);
        assertEquals(30.5, this.newWith(1L, 30L, 30L, 31L, 31L, 32L).median(), 0.0);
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
        assertEquals(1.0, this.newWith(1L).medianIfEmpty(0.0), 0.0);
        assertEquals(2.5, this.newWith(1L, 2L, 3L, 4L).medianIfEmpty(0.0), 0.0);
        assertEquals(3.0, this.newWith(1L, 2L, 3L, 4L, 5L).medianIfEmpty(0.0), 0.0);
        assertEquals(31.0, this.newWith(30L, 30L, 31L, 31L, 32L).medianIfEmpty(0.0), 0.0);
        assertEquals(30.5, this.newWith(1L, 30L, 30L, 31L, 31L, 32L).medianIfEmpty(0.0), 0.0);
    }

    @Test
    public void toArray()
    {
        assertEquals(this.classUnderTest().size(), this.classUnderTest().toArray().length);
        LongIterable iterable = this.newWith(1L, 2L);
        assertTrue(Arrays.equals(new long[]{1L, 2L}, iterable.toArray())
                || Arrays.equals(new long[]{2L, 1L}, iterable.toArray()));
        assertTrue(Arrays.equals(new long[]{0L, 1L}, this.newWith(0L, 1L).toArray())
                || Arrays.equals(new long[]{1L, 0L}, this.newWith(0L, 1L).toArray()));
        assertTrue(Arrays.equals(new long[]{1L, 31L}, this.newWith(1L, 31L).toArray())
                || Arrays.equals(new long[]{31L, 1L}, this.newWith(1L, 31L).toArray()));
        assertTrue(Arrays.equals(new long[]{31L, 35L}, this.newWith(31L, 35L).toArray())
                || Arrays.equals(new long[]{35L, 31L}, this.newWith(31L, 35L).toArray()));
        assertArrayEquals(new long[]{}, this.newWith().toArray());
        assertArrayEquals(new long[]{32L}, this.newWith(32L).toArray());
    }

    @Test
    public void toArrayWithTargetArray()
    {
        long[] originalAsSortedArray = this.classUnderTest().toSortedArray();

        long[] target = new long[this.classUnderTest().size()];

        assertSame(target, this.classUnderTest().toArray(target));
        Arrays.sort(target);
        assertTrue(Arrays.equals(originalAsSortedArray, target));

        if (this.classUnderTest().size() > 0)
        {
            long[] targetTooSmall = new long[this.classUnderTest().size() - 1];
            long[] result = this.classUnderTest().toArray(targetTooSmall);
            assertNotSame(targetTooSmall, result);
            Arrays.sort(result);
            assertTrue(Arrays.equals(this.classUnderTest().toSortedArray(), result));
        }

        long[] targetTooBig = new long[this.classUnderTest().size() + 1];
        long[] bigResult = this.classUnderTest().toArray(targetTooBig);
        assertSame(targetTooBig, bigResult);
        Arrays.sort(targetTooBig);
        for (int i = 0; i < originalAsSortedArray.length; i++)
        {
            assertEquals(originalAsSortedArray[i], bigResult[i + 1]);
        }
    }

    @Test
    public void toSortedArray()
    {
        LongIterable iterable = this.classUnderTest();
        int size = iterable.size();
        long[] array = new long[size];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
        }

        assertArrayEquals(array, iterable.toSortedArray());
        assertArrayEquals(new long[]{1L, 3L, 7L, 9L},
                this.newWith(3L, 1L, 9L, 7L).toSortedArray());
    }

    @Test
    public void testEquals()
    {
        LongIterable iterable1 = this.newWith(1L, 2L, 3L, 4L);
        LongIterable iterable2 = this.newWith(1L, 2L, 3L, 4L);
        LongIterable iterable3 = this.newWith(5L, 6L, 7L, 8L);
        LongIterable iterable4 = this.newWith(5L, 6L, 7L);
        LongIterable iterable5 = this.newWith(0L, 1L, 1L, 2L, 2L, 2L);
        LongIterable iterable6 = this.newWith(1L, 31L, 32L);
        LongIterable iterable7 = this.newWith(35L, 31L, 1L);
        LongIterable iterable8 = this.newWith(32L, 31L, 1L, 50L);
        LongIterable iterable9 = this.newWith(0L, 1L, 2L);
        LongIterable iterable10 = this.newWith(0L, 1L, 3L);
        LongIterable iterable11 = this.newWith(3L, 1L, 2L);
        LongIterable iterable12 = this.newWith(3L);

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
        assertNotEquals(this.newWith(), this.newWith(100L));
    }

    @Test
    public void testHashCode()
    {
        assertEquals(this.newObjectCollectionWith(1L, 2L, 3L).hashCode(), this.newWith(1L, 2L, 3L).hashCode());
        assertEquals(this.newObjectCollectionWith(0L, 1L, 31L).hashCode(), this.newWith(0L, 1L, 31L).hashCode());
        assertEquals(this.newObjectCollectionWith(32L).hashCode(), this.newWith(32L).hashCode());
        assertNotEquals(this.newObjectCollectionWith(32L).hashCode(), this.newWith(0L).hashCode());
        assertEquals(this.newObjectCollectionWith(31L, 32L, 50L).hashCode(), this.newWith(31L, 32L, 50L).hashCode());
        assertEquals(this.newObjectCollectionWith(32L, 50L, 60L).hashCode(), this.newWith(32L, 50L, 60L).hashCode());
        assertEquals(this.newObjectCollectionWith().hashCode(), this.newWith().hashCode());
    }

    @Test
    public void testToString()
    {
        assertEquals("[]", this.newWith().toString());
        assertEquals("[1]", this.newWith(1L).toString());
        assertEquals("[31]", this.newWith(31L).toString());
        assertEquals("[32]", this.newWith(32L).toString());

        LongIterable iterable = this.newWith(1L, 2L);
        assertTrue("[1, 2]".equals(iterable.toString())
                || "[2, 1]".equals(iterable.toString()));

        LongIterable iterable1 = this.newWith(0L, 31L);
        assertTrue(
                iterable1.toString().equals("[0, 31]")
                        || iterable1.toString().equals("[31, 0]"), iterable1.toString());

        LongIterable iterable2 = this.newWith(31L, 32L);
        assertTrue(
                iterable2.toString().equals("[31, 32]")
                        || iterable2.toString().equals("[32, 31]"), iterable2.toString());

        LongIterable iterable3 = this.newWith(32L, 33L);
        assertTrue(
                iterable3.toString().equals("[32, 33]")
                        || iterable3.toString().equals("[33, 32]"), iterable3.toString());

        LongIterable iterable4 = this.newWith(0L, 1L);
        assertTrue(
                iterable4.toString().equals("[0, 1]")
                        || iterable4.toString().equals("[1, 0]"), iterable4.toString());
    }

    @Test
    public void makeString()
    {
        LongIterable iterable = this.classUnderTest();
        assertEquals("1", this.newWith(1L).makeString("/"));
        assertEquals("31", this.newWith(31L).makeString());
        assertEquals("32", this.newWith(32L).makeString());
        assertEquals(iterable.toString(), iterable.makeString("[", ", ", "]"));
        assertEquals("", this.newWith().makeString());
        assertEquals("", this.newWith().makeString("/"));
        assertEquals("[]", this.newWith().makeString("[", ", ", "]"));

        LongIterable iterable1 = this.newWith(0L, 31L);
        assertTrue(
                iterable1.makeString().equals("0, 31")
                        || iterable1.makeString().equals("31, 0"), iterable1.makeString());

        LongIterable iterable2 = this.newWith(31L, 32L);
        assertTrue(
                iterable2.makeString("[", "/", "]").equals("[31/32]")
                        || iterable2.makeString("[", "/", "]").equals("[32/31]"), iterable2.makeString("[", "/", "]"));

        LongIterable iterable3 = this.newWith(32L, 33L);
        assertTrue(
                iterable3.makeString("/").equals("32/33")
                        || iterable3.makeString("/").equals("33/32"), iterable3.makeString("/"));

        LongIterable iterable4 = this.newWith(1L, 2L);
        assertTrue("1, 2".equals(iterable4.makeString())
                || "2, 1".equals(iterable4.makeString()));
        assertTrue("1/2".equals(iterable4.makeString("/"))
                || "2/1".equals(iterable4.makeString("/")));
        assertTrue("[1/2]".equals(iterable4.makeString("[", "/", "]"))
                || "[2/1]".equals(iterable4.makeString("[", "/", "]")));

        LongIterable iterable5 = this.newWith(0L, 1L);
        assertTrue(
                iterable5.makeString().equals("0, 1")
                        || iterable5.makeString().equals("1, 0"), iterable5.makeString());
        assertTrue(
                iterable5.makeString("[", "/", "]").equals("[0/1]")
                        || iterable5.makeString("[", "/", "]").equals("[1/0]"), iterable5.makeString("[", "/", "]"));
        assertTrue(
                iterable5.makeString("/").equals("0/1")
                        || iterable5.makeString("/").equals("1/0"), iterable5.makeString("/"));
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
        this.newWith(1L).appendString(appendable1);
        assertEquals("1", appendable1.toString());
        StringBuilder appendable2 = new StringBuilder();

        LongIterable iterable = this.newWith(1L, 2L);
        iterable.appendString(appendable2);
        assertTrue("1, 2".equals(appendable2.toString())
                || "2, 1".equals(appendable2.toString()));
        StringBuilder appendable3 = new StringBuilder();
        iterable.appendString(appendable3, "/");
        assertTrue("1/2".equals(appendable3.toString())
                || "2/1".equals(appendable3.toString()));
        StringBuilder appendable4 = new StringBuilder();
        iterable.appendString(appendable4, "[", ", ", "]");
        assertEquals(iterable.toString(), appendable4.toString());

        StringBuilder appendable5 = new StringBuilder();
        this.newWith(31L).appendString(appendable5);
        assertEquals("31", appendable5.toString());

        StringBuilder appendable6 = new StringBuilder();
        this.newWith(32L).appendString(appendable6);
        assertEquals("32", appendable6.toString());

        StringBuilder appendable7 = new StringBuilder();
        LongIterable iterable1 = this.newWith(0L, 31L);
        iterable1.appendString(appendable7);
        assertTrue("0, 31".equals(appendable7.toString())
                || "31, 0".equals(appendable7.toString()), appendable7.toString());

        StringBuilder appendable8 = new StringBuilder();
        LongIterable iterable2 = this.newWith(31L, 32L);
        iterable2.appendString(appendable8, "/");
        assertTrue("31/32".equals(appendable8.toString())
                || "32/31".equals(appendable8.toString()), appendable8.toString());

        StringBuilder appendable9 = new StringBuilder();
        LongIterable iterable4 = this.newWith(32L, 33L);
        iterable4.appendString(appendable9, "[", "/", "]");
        assertTrue("[32/33]".equals(appendable9.toString())
                || "[33/32]".equals(appendable9.toString()), appendable9.toString());

        StringBuilder appendable10 = new StringBuilder();
        LongIterable iterable5 = this.newWith(0L, 1L);
        iterable5.appendString(appendable10);
        assertTrue("0, 1".equals(appendable10.toString())
                || "1, 0".equals(appendable10.toString()), appendable10.toString());
        StringBuilder appendable11 = new StringBuilder();
        iterable5.appendString(appendable11, "/");
        assertTrue("0/1".equals(appendable11.toString())
                || "1/0".equals(appendable11.toString()), appendable11.toString());
        StringBuilder appendable12 = new StringBuilder();
        iterable5.appendString(appendable12, "[", "/", "]");
        assertTrue("[0/1]".equals(appendable12.toString())
                || "[1/0]".equals(appendable12.toString()), appendable12.toString());
    }

    @Test
    public void toList()
    {
        LongIterable iterable = this.newWith(31L, 32L);
        assertTrue(LongArrayList.newListWith(31L, 32L).equals(iterable.toList())
                || LongArrayList.newListWith(32L, 31L).equals(iterable.toList()));
        assertEquals(LongArrayList.newListWith(0L), this.newWith(0L).toList());
        assertEquals(LongArrayList.newListWith(31L), this.newWith(31L).toList());
        assertEquals(LongArrayList.newListWith(32L), this.newWith(32L).toList());
        assertEquals(new LongArrayList(), this.newWith().toList());
    }

    @Test
    public void toSortedList()
    {
        assertEquals(LongArrayList.newListWith(), this.newWith().toSortedList());
        assertEquals(LongArrayList.newListWith(1L), this.newWith(1L).toSortedList());
        assertEquals(LongArrayList.newListWith(0L, 1L, 31L), this.newWith(0L, 31L, 1L).toSortedList());
        assertEquals(LongArrayList.newListWith(0L, 1L, 31L, 32L), this.newWith(0L, 31L, 32L, 1L).toSortedList());
    }

    @Test
    public void toSortedListByComparator()
    {
        LongIterable iterable = this.newWith(0L, 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L);

        MutableLongList result = iterable.toSortedList((a, b) -> (int) ((int) ((int) a & 1) - ((int) b & 1))); // odd/even comparator

        assertNotSame(iterable, result);

        result
                .collectBoolean(e -> e % 2 == 0, BooleanLists.mutable.of())
                .forEachWithIndex((e, i) -> assertEquals(i < 5, e, "index " + i));
    }

    @Test
    public void toSortedListByFunctionNaturalOrder()
    {
        MutableList<String> list = Lists.mutable.of("Foo", "Bar", "Baz", "Waldo", "Qux");
        LongIterable index = this.newMutableCollectionWith(0L, 1L, 2L, 3L, 4L);

        MutableLongList result = index.toSortedListBy(i -> list.get((int) i));

        assertNotSame(index, result);
        assertEquals(LongArrayList.newListWith(1L, 2L, 0L, 4L, 3L), result);
    }

    @Test
    public void toSortedListByFunctionWithComparator()
    {
        MutableList<String> list = Lists.mutable.of("Foo", "Bar", "Baz", "Waldo", "Qux");
        LongIterable index = this.newMutableCollectionWith(0L, 1L, 2L, 3L, 4L);

        MutableLongList result = index.toSortedListBy(i -> list.get((int) i), Comparators.naturalOrder().reversed());

        assertNotSame(index, result);
        assertEquals(LongArrayList.newListWith(3L, 4L, 0L, 2L, 1L), result);
    }

    @Test
    public void toSet()
    {
        assertEquals(LongHashSet.newSetWith(), this.newWith().toSet());
        assertEquals(LongHashSet.newSetWith(1L), this.newWith(1L).toSet());
        assertEquals(LongHashSet.newSetWith(1L, 2L, 3L), this.newWith(1L, 2L, 3L).toSet());
        assertEquals(LongHashSet.newSetWith(0L, 1L, 31L), this.newWith(0L, 1L, 31L).toSet());
        assertEquals(LongHashSet.newSetWith(0L, 1L, 31L, 32L), this.newWith(0L, 1L, 31L, 32L).toSet());
        assertEquals(LongHashSet.newSetWith(1L, 2L, 3L), this.newWith(1L, 2L, 2L, 3L, 3L, 3L).toSet());
    }

    @Test
    public void toBag()
    {
        assertEquals(new LongHashBag(), this.newWith().toBag());
        assertEquals(LongHashBag.newBagWith(1L), this.newWith(1L).toBag());
        assertEquals(LongHashBag.newBagWith(1L, 2L, 3L), this.newWith(1L, 2L, 3L).toBag());
        assertEquals(LongHashBag.newBagWith(1L, 2L, 2L, 3L, 3L, 3L), this.newWith(1L, 2L, 2L, 3L, 3L, 3L).toBag());
        assertEquals(LongHashBag.newBagWith(0L, 1L, 31L, 32L), this.newWith(0L, 1L, 31L, 32L).toBag());
    }

    @Test
    public void asLazy()
    {
        LongIterable iterable = this.classUnderTest();
        assertEquals(iterable.toBag(), iterable.asLazy().toBag());
        Verify.assertInstanceOf(LazyLongIterable.class, iterable.asLazy());

        LongIterable iterable1 = this.newWith(1L, 2L, 2L, 3L, 3L, 3L);
        assertEquals(iterable1.toBag(), iterable1.asLazy().toBag());
        Verify.assertInstanceOf(LazyLongIterable.class, iterable1.asLazy());

        LongIterable iterable2 = this.newWith(1L, 2L, 2L, 3L, 3L, 3L);
        assertEquals(iterable2.toBag(), iterable2.asLazy().toBag());
        Verify.assertInstanceOf(LazyLongIterable.class, iterable2.asLazy());

        LongIterable iterable3 = this.newWith();
        assertEquals(iterable3.toBag(), iterable3.asLazy().toBag());
        Verify.assertInstanceOf(LazyLongIterable.class, iterable3.asLazy());

        LongIterable iterable4 = this.newWith(1L);
        assertEquals(iterable4.toBag(), iterable4.asLazy().toBag());
        Verify.assertInstanceOf(LazyLongIterable.class, iterable4.asLazy());
    }

    @Test
    public void injectInto()
    {
        LongIterable iterable1 = this.newWith(0L, 2L, 31L);
        Long sum1 = iterable1.injectInto(Long.valueOf(0L), (Long result, long value) -> Long.valueOf((long) (result + value + 1)));
        assertEquals(Long.valueOf(36L), sum1);

        LongIterable iterable2 = this.newWith(1L, 2L, 31L);
        Long sum2 = iterable2.injectInto(Long.valueOf(0L), (Long result, long value) -> Long.valueOf((long) (result + value + 1)));
        assertEquals(Long.valueOf(37L), sum2);

        LongIterable iterable3 = this.newWith(0L, 1L, 2L, 31L);
        Long sum3 = iterable3.injectInto(Long.valueOf(0L), (Long result, long value) -> Long.valueOf((long) (result + value + 1)));
        assertEquals(Long.valueOf(38L), sum3);
    }

    @Test
    public void injectIntoBoolean()
    {
        LongIterable iterable1 = this.newWith(0L, 2L, 31L);
        boolean sum1 = iterable1.injectIntoBoolean(false, (boolean result, long value) -> (boolean) (result || value == 0L));
        assertEquals(true, sum1);

        LongIterable iterable2 = this.newWith(1L, 2L, 31L);
        boolean sum2 = iterable2.injectIntoBoolean(false, (boolean result, long value) -> (boolean) (result || value == 0L));
        assertEquals(false, sum2);
    }

    @Test
    public void injectIntoByte()
    {
        LongIterable iterable1 = this.newWith(0L, 2L, 31L);
        byte sum1 = iterable1.injectIntoByte((byte) 0, (byte result, long value) -> (byte) (result + value + 1));
        assertEquals((byte) 36, sum1);

        LongIterable iterable2 = this.newWith(1L, 2L, 31L);
        byte sum2 = iterable2.injectIntoByte((byte) 0, (byte result, long value) -> (byte) (result + value + 1));
        assertEquals((byte) 37, sum2);

        LongIterable iterable3 = this.newWith(0L, 1L, 2L, 31L);
        byte sum3 = iterable3.injectIntoByte((byte) 0, (byte result, long value) -> (byte) (result + value + 1));
        assertEquals((byte) 38, sum3);
    }

    @Test
    public void injectIntoChar()
    {
        LongIterable iterable1 = this.newWith(0L, 2L, 31L);
        char sum1 = iterable1.injectIntoChar((char) 0, (char result, long value) -> (char) (result + value + 1));
        assertEquals((char) 36, sum1);

        LongIterable iterable2 = this.newWith(1L, 2L, 31L);
        char sum2 = iterable2.injectIntoChar((char) 0, (char result, long value) -> (char) (result + value + 1));
        assertEquals((char) 37, sum2);

        LongIterable iterable3 = this.newWith(0L, 1L, 2L, 31L);
        char sum3 = iterable3.injectIntoChar((char) 0, (char result, long value) -> (char) (result + value + 1));
        assertEquals((char) 38, sum3);
    }

    @Test
    public void injectIntoShort()
    {
        LongIterable iterable1 = this.newWith(0L, 2L, 31L);
        short sum1 = iterable1.injectIntoShort((short) 0, (short result, long value) -> (short) (result + value + 1));
        assertEquals((short) 36, sum1);

        LongIterable iterable2 = this.newWith(1L, 2L, 31L);
        short sum2 = iterable2.injectIntoShort((short) 0, (short result, long value) -> (short) (result + value + 1));
        assertEquals((short) 37, sum2);

        LongIterable iterable3 = this.newWith(0L, 1L, 2L, 31L);
        short sum3 = iterable3.injectIntoShort((short) 0, (short result, long value) -> (short) (result + value + 1));
        assertEquals((short) 38, sum3);
    }

    @Test
    public void injectIntoInt()
    {
        LongIterable iterable1 = this.newWith(0L, 2L, 31L);
        int sum1 = iterable1.injectIntoInt(0, (int result, long value) -> (int) (result + value + 1));
        assertEquals(36, sum1);

        LongIterable iterable2 = this.newWith(1L, 2L, 31L);
        int sum2 = iterable2.injectIntoInt(0, (int result, long value) -> (int) (result + value + 1));
        assertEquals(37, sum2);

        LongIterable iterable3 = this.newWith(0L, 1L, 2L, 31L);
        int sum3 = iterable3.injectIntoInt(0, (int result, long value) -> (int) (result + value + 1));
        assertEquals(38, sum3);
    }

    @Test
    public void injectIntoFloat()
    {
        LongIterable iterable1 = this.newWith(0L, 2L, 31L);
        float sum1 = iterable1.injectIntoFloat(0.0f, (float result, long value) -> (float) (result + value + 1));
        assertEquals(36.0f, sum1, 0.001);

        LongIterable iterable2 = this.newWith(1L, 2L, 31L);
        float sum2 = iterable2.injectIntoFloat(0.0f, (float result, long value) -> (float) (result + value + 1));
        assertEquals(37.0f, sum2, 0.001);

        LongIterable iterable3 = this.newWith(0L, 1L, 2L, 31L);
        float sum3 = iterable3.injectIntoFloat(0.0f, (float result, long value) -> (float) (result + value + 1));
        assertEquals(38.0f, sum3, 0.001);
    }

    @Test
    public void injectIntoLong()
    {
        LongIterable iterable1 = this.newWith(0L, 2L, 31L);
        long sum1 = iterable1.injectIntoLong(0L, (long result, long value) -> (long) (result + value + 1));
        assertEquals(36L, sum1);

        LongIterable iterable2 = this.newWith(1L, 2L, 31L);
        long sum2 = iterable2.injectIntoLong(0L, (long result, long value) -> (long) (result + value + 1));
        assertEquals(37L, sum2);

        LongIterable iterable3 = this.newWith(0L, 1L, 2L, 31L);
        long sum3 = iterable3.injectIntoLong(0L, (long result, long value) -> (long) (result + value + 1));
        assertEquals(38L, sum3);
    }

    @Test
    public void injectIntoDouble()
    {
        LongIterable iterable1 = this.newWith(0L, 2L, 31L);
        double sum1 = iterable1.injectIntoDouble(0.0, (double result, long value) -> (double) (result + value + 1));
        assertEquals(36.0, sum1, 0.001);

        LongIterable iterable2 = this.newWith(1L, 2L, 31L);
        double sum2 = iterable2.injectIntoDouble(0.0, (double result, long value) -> (double) (result + value + 1));
        assertEquals(37.0, sum2, 0.001);

        LongIterable iterable3 = this.newWith(0L, 1L, 2L, 31L);
        double sum3 = iterable3.injectIntoDouble(0.0, (double result, long value) -> (double) (result + value + 1));
        assertEquals(38.0, sum3, 0.001);
    }

    @Test
    public void reduceOnEmptyThrows()
    {
        assertThrows(
                NoSuchElementException.class,
                () -> this.newWith().reduce((long result, long value) -> result + value + 1L));
    }

    @Test
    public void reduce()
    {
        LongIterable iterable1 = this.newWith(0L, 2L, 31L);
        long sum1 = iterable1.reduce((long result, long value) -> result + value + 1L);
        assertEquals(35L, sum1);

        LongIterable iterable2 = this.newWith(1L, 2L, 31L);
        long sum2 = iterable2.reduce((long result, long value) -> result + value + 1L);
        assertEquals(36L, sum2);

        LongIterable iterable3 = this.newWith(0L, 1L, 2L, 31L);
        long sum3 = iterable3.reduce((long result, long value) -> result + value + 1L);
        assertEquals(37L, sum3);
    }

    @Test
    public void reduceIfEmpty()
    {
        long empty1 = this.newWith().reduceIfEmpty((long result, long value) -> result + value + 1L, 1L);
        assertEquals(1L, empty1);
        long empty2 = this.newWith().reduceIfEmpty((long result, long value) -> result + value + 1L, 0L);
        assertEquals(0L, empty2);

        LongIterable iterable1 = this.newWith(0L, 2L, 31L);
        long sum1 = iterable1.reduceIfEmpty((long result, long value) -> result + value + 1L, 0L);
        assertEquals(35L, sum1);

        LongIterable iterable2 = this.newWith(1L, 2L, 31L);
        long sum2 = iterable2.reduceIfEmpty((long result, long value) -> result + value + 1L, 0L);
        assertEquals(36L, sum2);

        LongIterable iterable3 = this.newWith(0L, 1L, 2L, 31L);
        long sum3 = iterable3.reduceIfEmpty((long result, long value) -> result + value + 1L, 0L);
        assertEquals(37L, sum3);
    }

    @Test
    public void chunk()
    {
        LongIterable iterable = this.newWith(0L, 1L, 2L, 3L, 4L, 5L);
        assertEquals(
                Lists.mutable.with(
                        this.newMutableCollectionWith(0L),
                        this.newMutableCollectionWith(1L),
                        this.newMutableCollectionWith(2L),
                        this.newMutableCollectionWith(3L),
                        this.newMutableCollectionWith(4L),
                        this.newMutableCollectionWith(5L)).toSet(),
                iterable.chunk(1).toSet());
        assertEquals(
                Lists.mutable.with(
                        this.newMutableCollectionWith(0L, 1L),
                        this.newMutableCollectionWith(2L, 3L),
                        this.newMutableCollectionWith(4L, 5L)).toSet(),
                iterable.chunk(2).toSet());
        assertEquals(
                Lists.mutable.with(
                        this.newMutableCollectionWith(0L, 1L, 2L),
                        this.newMutableCollectionWith(3L, 4L, 5L)).toSet(),
                iterable.chunk(3).toSet());
        assertEquals(
                Lists.mutable.with(
                        this.newMutableCollectionWith(0L, 1L, 2L, 3L),
                        this.newMutableCollectionWith(4L, 5L)).toSet(),
                iterable.chunk(4).toSet());
        assertEquals(
                Lists.mutable.with(this.newMutableCollectionWith(0L, 1L, 2L, 3L, 4L, 5L)).toSet(),
                iterable.chunk(6).toSet());
        assertEquals(
                Lists.mutable.with(this.newMutableCollectionWith(0L, 1L, 2L, 3L, 4L, 5L)).toSet(),
                iterable.chunk(7).toSet());
        assertEquals(Lists.mutable.with(), this.newWith().chunk(1));
        assertEquals(Lists.mutable.with(this.newMutableCollectionWith(0L)), this.newWith(0L).chunk(1));
        assertEquals(Lists.mutable.with(), this.newWith().chunk(1));

        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(0));
        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(-1));
        assertThrows(IllegalArgumentException.class, () -> this.newMutableCollectionWith().chunk(-1));
    }
}
