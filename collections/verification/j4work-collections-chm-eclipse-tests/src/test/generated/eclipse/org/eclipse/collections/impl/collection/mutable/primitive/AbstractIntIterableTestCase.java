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

import org.eclipse.collections.api.IntIterable;
import org.eclipse.collections.api.LazyIntIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.block.function.primitive.IntToObjectFunction;
import org.eclipse.collections.api.iterator.IntIterator;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.list.primitive.MutableIntList;
import org.eclipse.collections.impl.bag.mutable.primitive.IntHashBag;
import org.eclipse.collections.impl.block.factory.Comparators;
import org.eclipse.collections.impl.block.factory.primitive.IntPredicates;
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
import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;
import org.eclipse.collections.impl.set.mutable.primitive.IntHashSet;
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
 * Abstract JUnit test for {@link IntIterable}s
 * This file was automatically generated from template file abstractPrimitiveIterableTestCase.stg.
 */
public abstract class AbstractIntIterableTestCase
{
    protected abstract IntIterable classUnderTest();

    protected abstract IntIterable newWith(int... elements);

    protected abstract IntIterable newMutableCollectionWith(int... elements);

    protected abstract RichIterable<Integer> newObjectCollectionWith(Integer... elements);

    @Test
    public void newCollectionWith()
    {
        IntIterable iterable = this.newWith(1, 2, 3);
        Verify.assertSize(3, iterable);
        Verify.assertSize(4, this.newWith(0, 1, 31, 32));
        assertTrue(iterable.containsAll(1, 2, 3));

        IntIterable iterable1 = this.newWith();
        Verify.assertEmpty(iterable1);
        assertFalse(iterable1.containsAll(1, 2, 3));

        IntIterable iterable2 = this.newWith(1);
        Verify.assertSize(1, iterable2);
        assertFalse(iterable2.containsAll(1, 2, 3));
    }

    @Test
    public void newCollection()
    {
        assertEquals(this.newMutableCollectionWith(), this.newWith());
        assertEquals(this.newMutableCollectionWith(1, 2, 3), this.newWith(1, 2, 3));
        assertEquals(this.newMutableCollectionWith(0, 1, 31, 32), this.newWith(0, 1, 31, 32));
    }

    @Test
    public void isEmpty()
    {
        Verify.assertEmpty(this.newWith());
        Verify.assertNotEmpty(this.classUnderTest());
        Verify.assertNotEmpty(this.newWith(0, 1, 31, 32));
        Verify.assertNotEmpty(this.newWith(0, 1, 2));
        Verify.assertNotEmpty(this.newWith(0, 31));
        Verify.assertNotEmpty(this.newWith(31, 32));
        Verify.assertNotEmpty(this.newWith(32, 33));
    }

    @Test
    public void notEmpty()
    {
        assertFalse(this.newWith().notEmpty());
        assertTrue(this.classUnderTest().notEmpty());
        assertTrue(this.newWith(0, 1, 31, 32).notEmpty());
        assertTrue(this.newWith(0, 1, 2).notEmpty());
        assertTrue(this.newWith(0, 31).notEmpty());
        assertTrue(this.newWith(31, 32).notEmpty());
        assertTrue(this.newWith(32, 33).notEmpty());
    }

    @Test
    public void tap()
    {
        MutableIntList tapResult = IntLists.mutable.empty();
        IntIterable collection = this.newWith(14, 2, 30, 31, 32, 35, 0, 1);
        assertSame(collection, collection.tap(tapResult::add));
        assertEquals(collection.toList(), tapResult);
    }

    @Test
    public void contains()
    {
        IntIterable iterable = this.newWith(14, 2, 30, 31, 32, 35, 0, 1);
        assertFalse(iterable.contains(29));
        assertFalse(iterable.contains(49));

        int[] numbers = {14, 2, 30, 31, 32, 35, 0, 1};
        for (int number : numbers)
        {
            assertTrue(iterable.contains(number));
        }

        assertFalse(iterable.contains(-1));
        assertFalse(iterable.contains(29));
        assertFalse(iterable.contains(49));

        IntIterable iterable1 = this.newWith(0, 1, 1, 2, 2, 2);
        assertTrue(iterable1.contains(0));
        assertTrue(iterable1.contains(1));
        assertTrue(iterable1.contains(2));
        assertFalse(iterable1.contains(3));

        IntIterable iterable2 = this.classUnderTest();
        for (int each = 1; each <= iterable2.size(); each++)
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

        IntIterable iterable = this.newWith(1, 2, 3);
        assertTrue(iterable.containsAll(1));
        assertTrue(iterable.containsAll(1, 2, 3));
        assertFalse(iterable.containsAll(1, 2, 3, 4));
        assertFalse(iterable.containsAll(1, 2, 4));
        assertFalse(iterable.containsAll(4, 5, 6));

        IntIterable iterable1 = this.newWith(14, 2, 30, 32, 35, 0, 1);
        assertTrue(iterable1.containsAll(14));
        assertTrue(iterable1.containsAll(35));
        assertFalse(iterable1.containsAll(-1));
        assertTrue(iterable1.containsAll(14, 1, 30));
        assertTrue(iterable1.containsAll(14, 1, 32));
        assertTrue(iterable1.containsAll(14, 1, 35));
        assertFalse(iterable1.containsAll(0, 2, 35, -1));
        assertFalse(iterable1.containsAll(31, -1));

        IntIterable iterable2 = this.newWith(0, 1, 1, 2, 2, 2);
        assertTrue(iterable2.containsAll(0));
        assertTrue(iterable2.containsAll(0, 0, 0));
        assertTrue(iterable2.containsAll(0, 1, 1));
        assertTrue(iterable2.containsAll(0, 1, 2));
        assertFalse(iterable2.containsAll(0, 1, 2, 3, 4));
        assertFalse(iterable2.containsAll(3, 4));

        int size = 33;
        int[] array = new int[size];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
        }

        IntIterable iterable3 = this.newWith(array);
        assertTrue(iterable3.containsAll(1, 2, 3));
        assertTrue(iterable3.containsAll());
        assertFalse(iterable3.containsAll(3, 4, 5, 33, 34));
        assertTrue(iterable3.containsAll(array));

        IntIterable iterable4 = IntSets.mutable.with(array);
        assertTrue(iterable4.containsAll(1, 2, 3));
        assertTrue(iterable4.containsAll());
        assertFalse(iterable4.containsAll(3, 4, 5, 33, 34));
        assertTrue(iterable4.containsAll(array));
    }

    @Test
    public void containsAllIterable()
    {
        IntIterable source = this.classUnderTest();
        assertTrue(source.containsAll(this.classUnderTest()));
        assertFalse(source.containsAll(IntArrayList.newListWith(source.size() + 1)));

        IntIterable iterable = this.newWith(1, 2, 3);
        assertTrue(this.newWith().containsAll(new IntArrayList()));
        assertFalse(this.newWith().containsAll(IntArrayList.newListWith(1)));
        assertTrue(iterable.containsAll(IntArrayList.newListWith(1)));
        assertTrue(iterable.containsAll(IntArrayList.newListWith(1, 2, 3)));
        assertFalse(iterable.containsAll(IntArrayList.newListWith(1, 2, 3, 4)));
        assertFalse(iterable.containsAll(IntArrayList.newListWith(1, 2, 4)));
        assertFalse(iterable.containsAll(IntArrayList.newListWith(4, 5, 6)));

        IntIterable iterable1 = this.newWith(14, 2, 30, 32, 35, 0, 1);
        assertTrue(iterable1.containsAll(IntHashSet.newSetWith(14)));
        assertTrue(iterable1.containsAll(IntHashSet.newSetWith(35)));
        assertFalse(iterable1.containsAll(IntHashSet.newSetWith(-1)));
        assertTrue(iterable1.containsAll(IntHashSet.newSetWith(14, 1, 30)));
        assertTrue(iterable1.containsAll(IntHashSet.newSetWith(14, 1, 32)));
        assertTrue(iterable1.containsAll(IntHashSet.newSetWith(14, 1, 35)));
        assertFalse(iterable1.containsAll(IntHashSet.newSetWith(0, 2, 35, -1)));
        assertFalse(iterable1.containsAll(IntHashSet.newSetWith(31, -1)));

        IntIterable iterable2 = this.newWith(0, 1, 1, 2, 2, 2);
        assertTrue(iterable2.containsAll(IntArrayList.newListWith(0)));
        assertTrue(iterable2.containsAll(IntArrayList.newListWith(0, 0, 0)));
        assertTrue(iterable2.containsAll(IntArrayList.newListWith(0, 1, 1)));
        assertTrue(iterable2.containsAll(IntArrayList.newListWith(0, 1, 2)));
        assertFalse(iterable2.containsAll(IntArrayList.newListWith(0, 1, 2, 3, 4)));
        assertFalse(iterable2.containsAll(IntArrayList.newListWith(3, 4)));

        int size = 33;
        int[] array = new int[size];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
        }

        IntIterable iterable3 = this.newWith(array);
        assertTrue(iterable3.containsAll(IntLists.immutable.with(1, 2, 3)));
        assertTrue(iterable3.containsAll(IntLists.mutable.empty()));
        assertFalse(iterable3.containsAll(IntLists.mutable.with(3, 4, 5, 33, 34)));
        assertTrue(iterable3.containsAll(IntLists.immutable.with(array)));

        IntIterable iterable4 = IntSets.mutable.with(array);
        assertTrue(iterable4.containsAll(IntLists.immutable.with(1, 2, 3)));
        assertTrue(iterable4.containsAll(IntLists.mutable.empty()));
        assertFalse(iterable4.containsAll(IntLists.mutable.with(3, 4, 5, 33, 34)));
        assertTrue(iterable4.containsAll(IntLists.immutable.with(array)));
    }

    @Test
    public void containsAnyArray()
    {
        IntIterable iterable = this.newWith(1, 2, 3, 4, 5);
        assertTrue(iterable.containsAny(1, 1, 1));
        assertFalse(iterable.containsAny());
        assertTrue(iterable.containsAny(1, 2, 3));
        assertFalse(iterable.containsAny(6, 7, 8));

        IntIterable iterable2 = this.newWith(0, 1, 3, 7);
        assertTrue(iterable2.containsAny(3, 3, 1, 9));
        assertFalse(iterable2.containsAny());
        assertTrue(iterable2.containsAny(-1, 3, 5));
        assertFalse(iterable2.containsAny(2, 4, 6));

        int size = 33;
        int[] array = new int[size];
        int[] unmatched = new int[size];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
            unmatched[i] = i + 34;
        }
        IntIterable iterable3 = this.newWith(array);
        assertTrue(iterable3.containsAny(array));
        assertFalse(iterable3.containsAny(unmatched));

        IntIterable iterable4 = IntSets.mutable.with(array);
        assertTrue(iterable4.containsAny(array));
        assertFalse(iterable4.containsAny(unmatched));

        IntIterable emptyIterable = this.newWith();
        assertFalse(emptyIterable.containsAny());
        assertFalse(emptyIterable.containsAny(0, 0));
        assertFalse(emptyIterable.containsAny(-1));
        assertFalse(emptyIterable.containsAny(1, 2, 3));
    }

    @Test
    public void containsAnyIterable()
    {
        IntIterable iterable = this.newWith(1, 2, 3, 4, 5);
        assertTrue(iterable.containsAny(IntLists.immutable.with(1, 1, 1)));
        assertFalse(iterable.containsAny(IntLists.mutable.empty()));
        assertTrue(iterable.containsAny(IntLists.immutable.with(1, 2, 3)));
        assertFalse(iterable.containsAny(IntLists.mutable.with(6, 7, 8)));

        IntIterable iterable2 = this.newWith(0, 1, 3, 7);
        assertTrue(iterable2.containsAny(IntSets.immutable.with(3, 3, 1, 9)));
        assertFalse(iterable2.containsAny(IntSets.mutable.empty()));
        assertTrue(iterable2.containsAny(IntSets.immutable.with(-1, 3, 5)));
        assertFalse(iterable2.containsAny(IntSets.mutable.with(2, 4, 6)));

        IntIterable emptyIterable = this.newWith();
        assertFalse(emptyIterable.containsAny(IntLists.mutable.empty()));
        assertFalse(emptyIterable.containsAny(IntLists.immutable.with(0, 0)));
        assertFalse(emptyIterable.containsAny(IntLists.mutable.with(-1)));
        assertFalse(emptyIterable.containsAny(IntLists.immutable.with(1, 2, 3)));

        int size = 33;
        int[] array = new int[size];
        int[] unmatched = new int[size];
        int[] bigger = new int[size + 1];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
            bigger[i] = i + 1;
            unmatched[i] = i + 34;
        }
        bigger[size - 1] = 33;

        IntIterable iterable3 = this.newWith(array);
        assertTrue(iterable3.containsAny(IntLists.immutable.with(array)));
        assertFalse(iterable3.containsAny(IntLists.mutable.with(unmatched)));
        assertFalse(iterable3.containsAny(IntSets.mutable.with(unmatched)));
        assertTrue(iterable3.containsAny(IntSets.mutable.with(bigger)));

        IntIterable iterable4 = IntSets.mutable.with(array);
        assertTrue(iterable4.containsAny(IntLists.immutable.with(array)));
        assertFalse(iterable4.containsAny(IntLists.mutable.with(unmatched)));
        assertTrue(iterable4.containsAny(IntSets.immutable.with(array)));
        assertTrue(iterable4.containsAny(IntSets.immutable.with(bigger)));
    }

    @Test
    public void containsNoneArray()
    {
        IntIterable iterable = this.newWith(1, 2, 3);
        assertFalse(iterable.containsNone(1, 1));
        assertTrue(iterable.containsNone());
        assertFalse(iterable.containsNone(3, 4, 5, 6));
        assertTrue(iterable.containsNone(7, 8, 11));

        IntIterable iterable2 = this.newWith(0, 1, 3, 7);
        assertTrue(iterable2.containsNone(2, 4, 6));
        assertTrue(iterable2.containsNone());
        assertFalse(iterable2.containsNone(-1, 1, 3));
        assertFalse(iterable2.containsNone(7, 3, 1, 0));

        int size = 33;
        int[] array = new int[size];
        int[] unmatched = new int[size];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
            unmatched[i] = i + 34;
        }
        IntIterable iterable3 = this.newWith(array);
        assertFalse(iterable3.containsNone(array));
        assertTrue(iterable3.containsNone(unmatched));

        IntIterable iterable4 = IntSets.mutable.with(array);
        assertFalse(iterable4.containsNone(array));
        assertTrue(iterable4.containsNone(unmatched));

        IntIterable emptyIterable = this.newWith();
        assertTrue(emptyIterable.containsNone(1, 2, 3));
        assertTrue(emptyIterable.containsNone());
        assertTrue(emptyIterable.containsNone(-1, 5));
        assertTrue(emptyIterable.containsNone(0));
    }

    @Test
    public void containsNoneIterable()
    {
        IntIterable iterable = this.newWith(1, 2, 3);
        assertFalse(iterable.containsNone(IntLists.immutable.with(1, 1)));
        assertTrue(iterable.containsNone(IntLists.mutable.empty()));
        assertFalse(iterable.containsNone(IntLists.mutable.with(3, 4, 5, 6)));
        assertTrue(iterable.containsNone(IntLists.immutable.with(7, 8, 11)));

        IntIterable iterable2 = this.newWith(0, 1, 3, 7);
        assertTrue(iterable2.containsNone(IntSets.immutable.with(2, 4, 6)));
        assertTrue(iterable2.containsNone(IntSets.mutable.empty()));
        assertFalse(iterable2.containsNone(IntSets.immutable.with(-1, 1, 3)));
        assertFalse(iterable2.containsNone(IntSets.mutable.with(7, 3, 1, 0)));

        IntIterable emptyIterable = this.newWith();
        assertTrue(emptyIterable.containsNone(IntLists.immutable.with(1, 2, 3)));
        assertTrue(emptyIterable.containsNone(IntLists.mutable.empty()));
        assertTrue(emptyIterable.containsNone(IntLists.immutable.with(-1, 5)));
        assertTrue(emptyIterable.containsNone(IntLists.mutable.with(0)));

        int size = 33;
        int[] array = new int[size];
        int[] unmatched = new int[size];
        int[] bigger = new int[size + 1];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
            bigger[i] = i + 1;
            unmatched[i] = i + 34;
        }
        bigger[size - 1] = 33;

        IntIterable iterable3 = this.newWith(array);
        assertFalse(iterable3.containsNone(IntLists.immutable.with(array)));
        assertTrue(iterable3.containsNone(IntLists.mutable.with(unmatched)));
        assertTrue(iterable3.containsNone(IntSets.mutable.with(unmatched)));
        assertFalse(iterable3.containsNone(IntSets.mutable.with(bigger)));

        IntIterable iterable4 = IntSets.mutable.with(array);
        assertFalse(iterable4.containsNone(IntLists.immutable.with(array)));
        assertTrue(iterable4.containsNone(IntLists.mutable.with(unmatched)));
        assertFalse(iterable4.containsNone(IntSets.immutable.with(array)));
        assertFalse(iterable4.containsNone(IntSets.immutable.with(bigger)));
    }

    @Test
    public abstract void intIterator();

    @Test
    public void intIterator_throws()
    {
        IntIterator iterator = this.classUnderTest().intIterator();
        while (iterator.hasNext())
        {
            iterator.next();
        }
        assertThrows(NoSuchElementException.class, () -> iterator.next());
    }

    @Test
    public void intIterator_throws_non_empty_collection()
    {
        IntIterable iterable = this.newWith(1, 2, 3);
        IntIterator iterator = iterable.intIterator();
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
        Verify.assertSize(1, this.newWith(3));
        Verify.assertSize(3, this.newWith(1, 2, 3));
    }

    @Test
    public void count()
    {
        IntIterable iterable = this.classUnderTest();
        int size = iterable.size();
        assertEquals(size >= 3 ? 3 : size, iterable.count(IntPredicates.lessThan(4)));
        assertEquals(2L, this.newWith(1, 0, 2).count(IntPredicates.greaterThan(0)));

        assertEquals(1, this.newWith(1).count(IntPredicates.alwaysTrue()));
        assertEquals(0, this.newWith(1).count(IntPredicates.alwaysFalse()));
    }

    @Test
    public void anySatisfy()
    {
        assertTrue(this.newWith(1, -1, 2).anySatisfy(IntPredicates.greaterThan(0)));
        assertFalse(this.newWith(1, -1, 2).anySatisfy(IntPredicates.equal(0)));
        assertTrue(this.newWith(-1, -1, -2, 31, 32).anySatisfy(IntPredicates.greaterThan(0)));
        assertTrue(this.newWith(2, -1, -2, 31, 32).anySatisfy(IntPredicates.greaterThan(0)));
        assertFalse(this.newWith(1, -1, 31, 32).anySatisfy(IntPredicates.equal(0)));
        assertTrue(this.newWith(32).anySatisfy(IntPredicates.greaterThan(0)));
        IntIterable iterable = this.newWith(0, 1, 2);
        assertTrue(iterable.anySatisfy(value -> value < 3));
        assertFalse(iterable.anySatisfy(IntPredicates.greaterThan(3)));

        IntIterable iterable1 = this.classUnderTest();
        int size = iterable1.size();
        assertEquals(size > 3, iterable1.anySatisfy(IntPredicates.greaterThan(3)));
        assertEquals(size != 0, iterable1.anySatisfy(IntPredicates.lessThan(3)));
    }

    @Test
    public void allSatisfy()
    {
        assertFalse(this.newWith(1, 0, 2).allSatisfy(IntPredicates.greaterThan(0)));
        assertTrue(this.newWith(1, 2, 3).allSatisfy(IntPredicates.greaterThan(0)));
        assertFalse(this.newWith(1, 0, 31, 32).allSatisfy(IntPredicates.greaterThan(0)));
        assertFalse(this.newWith(1, 0, 31, 32).allSatisfy(IntPredicates.greaterThan(0)));
        assertTrue(this.newWith(1, 2, 31, 32).allSatisfy(IntPredicates.greaterThan(0)));
        assertFalse(this.newWith(32).allSatisfy(IntPredicates.equal(33)));
        assertFalse(this.newWith(-32).allSatisfy(IntPredicates.equal(33)));
        IntIterable iterable = this.newWith(0, 1, 2);
        assertFalse(iterable.allSatisfy(value -> 3 < value));
        assertTrue(iterable.allSatisfy(IntPredicates.lessThan(3)));

        IntIterable iterable1 = this.classUnderTest();
        int size = iterable1.size();
        assertEquals(size == 0, iterable1.allSatisfy(IntPredicates.greaterThan(3)));
        assertEquals(size < 3, iterable1.allSatisfy(IntPredicates.lessThan(3)));
    }

    @Test
    public void noneSatisfy()
    {
        assertFalse(this.newWith(1, 0, 2).noneSatisfy(IntPredicates.greaterThan(0)));
        assertFalse(this.newWith(1, 0, 2).noneSatisfy(IntPredicates.equal(0)));
        assertTrue(this.newWith(1, 2, 3).noneSatisfy(IntPredicates.greaterThan(3)));
        assertFalse(this.newWith(1, 0, 31, 32).noneSatisfy(IntPredicates.greaterThan(0)));
        assertFalse(this.newWith(1, 0, 31, 32).noneSatisfy(IntPredicates.greaterThan(0)));
        assertTrue(this.newWith(1, 2, 31, 32).noneSatisfy(IntPredicates.lessThan(0)));
        assertFalse(this.newWith(32).noneSatisfy(IntPredicates.greaterThan(0)));
        IntIterable iterable = this.newWith(0, 1, 2);
        assertFalse(iterable.noneSatisfy(value -> 1 < value));
        assertTrue(iterable.noneSatisfy(IntPredicates.greaterThan(3)));

        IntIterable iterable1 = this.classUnderTest();
        int size = iterable1.size();
        assertEquals(size <= 3, iterable1.noneSatisfy(IntPredicates.greaterThan(3)));
        assertEquals(size == 0, iterable1.noneSatisfy(IntPredicates.lessThan(3)));
    }

    @Test
    public void collect()
    {
        IntToObjectFunction<Integer> function = parameter -> parameter - 1;
        assertEquals(this.newObjectCollectionWith(0, 1, 2), this.newWith(1, 2, 3).collect(function));
        IntIterable iterable = this.newWith(1, 2, 2, 3, 3, 3);
        assertEquals(this.newObjectCollectionWith(0, 1, 1, 2, 2, 2), iterable.collect(function));
        assertEquals(this.newObjectCollectionWith(), this.newWith().collect(function));
        assertEquals(this.newObjectCollectionWith(2), this.newWith(3).collect(function));
    }

    @Test
    public void collectWithTarget()
    {
        IntToObjectFunction<Integer> function = parameter -> parameter - 1;
        assertEquals(Bags.mutable.with(0, 1, 2), this.newWith(1, 2, 3).collect(function, Bags.mutable.empty()));
        IntIterable iterable = this.newWith(1, 2, 2, 3, 3, 3);
        assertEquals(Sets.mutable.with(0, 1, 2), iterable.collect(function, Sets.mutable.empty()));
        assertEquals(Lists.mutable.empty(), this.newWith().collect(function, Lists.mutable.empty()));
        assertEquals(Lists.mutable.with(2), this.newWith(3).collect(function, Lists.mutable.empty()));
    }

    @Test
    public void flatCollectWithTarget()
    {
        IntToObjectFunction<List<Integer>> function = parameter -> Lists.mutable.with(parameter - 1);
        assertEquals(Bags.mutable.with(0, 1, 2), this.newWith(1, 2, 3).flatCollect(function, Bags.mutable.empty()));
        IntIterable iterable = this.newWith(1, 2, 2, 3, 3, 3);
        assertEquals(Sets.mutable.with(0, 1, 2), iterable.flatCollect(function, Sets.mutable.empty()));
        assertEquals(Lists.mutable.empty(), this.newWith().flatCollect(function, Lists.mutable.empty()));
        assertEquals(Lists.mutable.with(2), this.newWith(3).flatCollect(function, Lists.mutable.empty()));
    }

    @Test
    public void flatCollectIterableWithTarget()
    {
        IntToObjectFunction<Iterable<Integer>> function = parameter -> Lists.mutable.with(parameter - 1).asLazy();
        assertEquals(Bags.mutable.with(0, 1, 2), this.newWith(1, 2, 3).flatCollect(function, Bags.mutable.empty()));
        IntIterable iterable = this.newWith(1, 2, 2, 3, 3, 3);
        assertEquals(Sets.mutable.with(0, 1, 2), iterable.flatCollect(function, Sets.mutable.empty()));
        assertEquals(Lists.mutable.empty(), this.newWith().flatCollect(function, Lists.mutable.empty()));
        assertEquals(Lists.mutable.with(2), this.newWith(3).flatCollect(function, Lists.mutable.empty()));
    }

    @Test
    public void collectPrimitivesToLists()
    {
        IntIterable iterable = this.newWith(1, 2);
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
        IntIterable iterable = this.newWith(1, 2);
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
        IntIterable iterable = this.classUnderTest();
        int size = iterable.size();
        Verify.assertSize(size >= 3 ? 3 : size, iterable.select(IntPredicates.lessThan(4)));
        Verify.assertSize(size >= 2 ? 2 : size, iterable.select(IntPredicates.lessThan(3)));
        IntIterable iterable1 = this.newWith(0, 1, 2, 2, 3, 3, 3);
        assertEquals(this.newMutableCollectionWith(0, 1), iterable1.select(IntPredicates.lessThan(2)));
        assertEquals(this.newMutableCollectionWith(2, 2, 3, 3, 3), iterable1.select(IntPredicates.greaterThan(1)));

        IntIterable iterable2 = this.newWith(0);
        Verify.assertSize(iterable2.size() == 1 ? 1 : 0, iterable2.select(IntPredicates.alwaysTrue()));
        Verify.assertSize(0, iterable2.select(IntPredicates.alwaysFalse()));
    }

    @Test
    public void selectWithTarget()
    {
        IntIterable iterable = this.classUnderTest();
        int size = iterable.size();
        Verify.assertSize(size >= 3 ? 3 : size, iterable.select(IntPredicates.lessThan(4), IntSets.mutable.empty()));
        Verify.assertSize(size >= 2 ? 2 : size, iterable.select(IntPredicates.lessThan(3), IntSets.mutable.empty()));
        IntIterable iterable1 = this.newWith(0, 1, 2, 2, 3, 3, 3);
        assertEquals(IntSets.mutable.with(0, 1), iterable1.select(IntPredicates.lessThan(2), IntSets.mutable.empty()));
        assertEquals(IntSets.mutable.with(2, 3), iterable1.select(IntPredicates.greaterThan(1), IntSets.mutable.empty()));
    }

    @Test
    public void reject()
    {
        IntIterable iterable = this.classUnderTest();
        int size = iterable.size();
        Verify.assertSize(size <= 3 ? 0 : size - 3, iterable.reject(IntPredicates.lessThan(4)));
        Verify.assertSize(size <= 2 ? 0 : size - 2, iterable.reject(IntPredicates.lessThan(3)));
        IntIterable iterable1 = this.newWith(0, 1, 2, 2, 3, 3, 3);
        assertEquals(this.newMutableCollectionWith(2, 2, 3, 3, 3), iterable1.reject(IntPredicates.lessThan(2)));
        assertEquals(this.newMutableCollectionWith(0, 1), iterable1.reject(IntPredicates.greaterThan(1)));

        IntIterable iterable2 = this.newWith(0);
        Verify.assertSize(iterable2.size() == 1 ? 1 : 0, iterable2.reject(IntPredicates.alwaysFalse()));
        Verify.assertSize(0, iterable2.reject(IntPredicates.alwaysTrue()));
    }

    @Test
    public void rejectWithTarget()
    {
        IntIterable iterable = this.classUnderTest();
        int size = iterable.size();
        Verify.assertSize(size <= 3 ? 0 : size - 3, iterable.reject(IntPredicates.lessThan(4), IntSets.mutable.empty()));
        Verify.assertSize(size <= 2 ? 0 : size - 2, iterable.reject(IntPredicates.lessThan(3), IntSets.mutable.empty()));
        IntIterable iterable1 = this.newWith(0, 1, 2, 2, 3, 3, 3);
        assertEquals(IntSets.mutable.with(2, 3), iterable1.reject(IntPredicates.lessThan(2), IntSets.mutable.empty()));
        assertEquals(IntSets.mutable.with(0, 1), iterable1.reject(IntPredicates.greaterThan(1), IntSets.mutable.empty()));
    }

    @Test
    public void detectIfNone()
    {
        IntIterable iterable = this.classUnderTest();
        int size = iterable.size();
        assertEquals(size >= 4 ? 4L : 0L, iterable.detectIfNone(IntPredicates.equal(4), 0));
        assertEquals(size >= 2 ? 2L : 0L, iterable.detectIfNone(IntPredicates.equal(2), 0));
        assertEquals(size > 0 ? 1L : 0L, iterable.detectIfNone(IntPredicates.lessThan(2), 0));
        assertEquals(size > 3 ? 4L : 0L, iterable.detectIfNone(IntPredicates.greaterThan(3), 0));

        IntIterable iterable1 = this.newWith(0, 1, 2, 2, 3, 3, 3);
        assertEquals(0L, iterable1.detectIfNone(IntPredicates.lessThan(1), 4));
        assertEquals(3L, iterable1.detectIfNone(IntPredicates.greaterThan(2), 4));
        assertEquals(4L, iterable1.detectIfNone(IntPredicates.greaterThan(4), 4));
    }

    @Test
    public void max()
    {
        assertEquals(9L, this.newWith(-1, -2, 9).max());
        assertEquals(-1L, this.newWith(-1, -2, -9).max());
        assertEquals(32L, this.newWith(1, 0, 9, 30, 31, 32).max());
        assertEquals(32L, this.newWith(-1, 0, 9, 30, 31, 32).max());
        assertEquals(31L, this.newWith(31, 0, 30).max());
        assertEquals(39L, this.newWith(32, 39, 35).max());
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
        assertEquals(-2L, this.newWith(-1, -2, 9).min());
        assertEquals(0L, this.newWith(1, 0, 9, 30, 31, 32).min());
        assertEquals(-1L, this.newWith(-1, 0, 9, 30, 31, 32).min());
        assertEquals(31L, this.newWith(31, 32, 33).min());
        assertEquals(32L, this.newWith(32, 39, 35).min());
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
        assertEquals(5L, this.newWith().minIfEmpty(5));
        assertEquals(0L, this.newWith().minIfEmpty(0));
        assertEquals(0L, this.newWith(1, 0, 9, 7).minIfEmpty(5));
        int size = this.classUnderTest().size();
        assertEquals(size == 0 ? 5 : 1, this.classUnderTest().minIfEmpty(5));
    }

    @Test
    public void maxIfEmpty()
    {
        assertEquals(5L, this.newWith().maxIfEmpty(5));
        assertEquals(0L, this.newWith().maxIfEmpty(0));
        assertEquals(9L, this.newWith(1, 0, 9, 7).maxIfEmpty(5));
        int size = this.classUnderTest().size();
        assertEquals(size == 0 ? 5 : size, this.classUnderTest().maxIfEmpty(5));
    }

    @Test
    public void sum()
    {
        int size = this.classUnderTest().size();
        long sum = (long) ((size * (size + 1)) / 2);
        assertEquals(sum, this.classUnderTest().sum());
        assertEquals(10L, this.newWith(0, 1, 2, 3, 4).sum());
        assertEquals(93L, this.newWith(30, 31, 32).sum());
    }

    @Test
    public void summaryStatistics()
    {
        int size = this.classUnderTest().size();
        long sum = (long) ((size * (size + 1)) / 2);
        assertEquals(sum, this.classUnderTest().summaryStatistics().getSum());
        assertEquals(10L, this.newWith(0, 1, 2, 3, 4).summaryStatistics().getSum());
        assertEquals(93L, this.newWith(30, 31, 32).summaryStatistics().getSum());
    }

    @Test
    public void average()
    {
        int size = this.classUnderTest().size();
        long sum = (long) ((size * (size + 1)) / 2);
        double average = sum / size;
        assertEquals(average, this.classUnderTest().average(), 0.0);
        assertEquals(2.5, this.newWith(1, 2, 3, 4).average(), 0.0);
        assertEquals(2.5, this.newWith(1, 2, 3, 4).average(), 0.0);
        assertEquals(31.0, this.newWith(30, 30, 31, 31, 32, 32).average(), 0.0);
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
        assertEquals(2.5, this.newWith(1, 2, 3, 4).averageIfEmpty(0.0), 0.0);
        assertEquals(2.5, this.newWith(1, 2, 3, 4).averageIfEmpty(0.0), 0.0);
        assertEquals(31.0, this.newWith(30, 30, 31, 31, 32, 32).averageIfEmpty(0.0), 0.0);
    }

    @Test
    public void median()
    {
        assertEquals(1.0, this.newWith(1).median(), 0.0);
        assertEquals(2.5, this.newWith(1, 2, 3, 4).median(), 0.0);
        assertEquals(3.0, this.newWith(1, 2, 3, 4, 5).median(), 0.0);
        assertEquals(31.0, this.newWith(30, 30, 31, 31, 32).median(), 0.0);
        assertEquals(30.5, this.newWith(1, 30, 30, 31, 31, 32).median(), 0.0);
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
        assertEquals(1.0, this.newWith(1).medianIfEmpty(0.0), 0.0);
        assertEquals(2.5, this.newWith(1, 2, 3, 4).medianIfEmpty(0.0), 0.0);
        assertEquals(3.0, this.newWith(1, 2, 3, 4, 5).medianIfEmpty(0.0), 0.0);
        assertEquals(31.0, this.newWith(30, 30, 31, 31, 32).medianIfEmpty(0.0), 0.0);
        assertEquals(30.5, this.newWith(1, 30, 30, 31, 31, 32).medianIfEmpty(0.0), 0.0);
    }

    @Test
    public void toArray()
    {
        assertEquals(this.classUnderTest().size(), this.classUnderTest().toArray().length);
        IntIterable iterable = this.newWith(1, 2);
        assertTrue(Arrays.equals(new int[]{1, 2}, iterable.toArray())
                || Arrays.equals(new int[]{2, 1}, iterable.toArray()));
        assertTrue(Arrays.equals(new int[]{0, 1}, this.newWith(0, 1).toArray())
                || Arrays.equals(new int[]{1, 0}, this.newWith(0, 1).toArray()));
        assertTrue(Arrays.equals(new int[]{1, 31}, this.newWith(1, 31).toArray())
                || Arrays.equals(new int[]{31, 1}, this.newWith(1, 31).toArray()));
        assertTrue(Arrays.equals(new int[]{31, 35}, this.newWith(31, 35).toArray())
                || Arrays.equals(new int[]{35, 31}, this.newWith(31, 35).toArray()));
        assertArrayEquals(new int[]{}, this.newWith().toArray());
        assertArrayEquals(new int[]{32}, this.newWith(32).toArray());
    }

    @Test
    public void toArrayWithTargetArray()
    {
        int[] originalAsSortedArray = this.classUnderTest().toSortedArray();

        int[] target = new int[this.classUnderTest().size()];

        assertSame(target, this.classUnderTest().toArray(target));
        Arrays.sort(target);
        assertTrue(Arrays.equals(originalAsSortedArray, target));

        if (this.classUnderTest().size() > 0)
        {
            int[] targetTooSmall = new int[this.classUnderTest().size() - 1];
            int[] result = this.classUnderTest().toArray(targetTooSmall);
            assertNotSame(targetTooSmall, result);
            Arrays.sort(result);
            assertTrue(Arrays.equals(this.classUnderTest().toSortedArray(), result));
        }

        int[] targetTooBig = new int[this.classUnderTest().size() + 1];
        int[] bigResult = this.classUnderTest().toArray(targetTooBig);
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
        IntIterable iterable = this.classUnderTest();
        int size = iterable.size();
        int[] array = new int[size];
        for (int i = 0; i < size; i++)
        {
            array[i] = i + 1;
        }

        assertArrayEquals(array, iterable.toSortedArray());
        assertArrayEquals(new int[]{1, 3, 7, 9},
                this.newWith(3, 1, 9, 7).toSortedArray());
    }

    @Test
    public void testEquals()
    {
        IntIterable iterable1 = this.newWith(1, 2, 3, 4);
        IntIterable iterable2 = this.newWith(1, 2, 3, 4);
        IntIterable iterable3 = this.newWith(5, 6, 7, 8);
        IntIterable iterable4 = this.newWith(5, 6, 7);
        IntIterable iterable5 = this.newWith(0, 1, 1, 2, 2, 2);
        IntIterable iterable6 = this.newWith(1, 31, 32);
        IntIterable iterable7 = this.newWith(35, 31, 1);
        IntIterable iterable8 = this.newWith(32, 31, 1, 50);
        IntIterable iterable9 = this.newWith(0, 1, 2);
        IntIterable iterable10 = this.newWith(0, 1, 3);
        IntIterable iterable11 = this.newWith(3, 1, 2);
        IntIterable iterable12 = this.newWith(3);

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
        assertNotEquals(this.newWith(), this.newWith(100));
    }

    @Test
    public void testHashCode()
    {
        assertEquals(this.newObjectCollectionWith(1, 2, 3).hashCode(), this.newWith(1, 2, 3).hashCode());
        assertEquals(this.newObjectCollectionWith(0, 1, 31).hashCode(), this.newWith(0, 1, 31).hashCode());
        assertEquals(this.newObjectCollectionWith(32).hashCode(), this.newWith(32).hashCode());
        assertNotEquals(this.newObjectCollectionWith(32).hashCode(), this.newWith(0).hashCode());
        assertEquals(this.newObjectCollectionWith(31, 32, 50).hashCode(), this.newWith(31, 32, 50).hashCode());
        assertEquals(this.newObjectCollectionWith(32, 50, 60).hashCode(), this.newWith(32, 50, 60).hashCode());
        assertEquals(this.newObjectCollectionWith().hashCode(), this.newWith().hashCode());
    }

    @Test
    public void testToString()
    {
        assertEquals("[]", this.newWith().toString());
        assertEquals("[1]", this.newWith(1).toString());
        assertEquals("[31]", this.newWith(31).toString());
        assertEquals("[32]", this.newWith(32).toString());

        IntIterable iterable = this.newWith(1, 2);
        assertTrue("[1, 2]".equals(iterable.toString())
                || "[2, 1]".equals(iterable.toString()));

        IntIterable iterable1 = this.newWith(0, 31);
        assertTrue(
                iterable1.toString().equals("[0, 31]")
                        || iterable1.toString().equals("[31, 0]"), iterable1.toString());

        IntIterable iterable2 = this.newWith(31, 32);
        assertTrue(
                iterable2.toString().equals("[31, 32]")
                        || iterable2.toString().equals("[32, 31]"), iterable2.toString());

        IntIterable iterable3 = this.newWith(32, 33);
        assertTrue(
                iterable3.toString().equals("[32, 33]")
                        || iterable3.toString().equals("[33, 32]"), iterable3.toString());

        IntIterable iterable4 = this.newWith(0, 1);
        assertTrue(
                iterable4.toString().equals("[0, 1]")
                        || iterable4.toString().equals("[1, 0]"), iterable4.toString());
    }

    @Test
    public void makeString()
    {
        IntIterable iterable = this.classUnderTest();
        assertEquals("1", this.newWith(1).makeString("/"));
        assertEquals("31", this.newWith(31).makeString());
        assertEquals("32", this.newWith(32).makeString());
        assertEquals(iterable.toString(), iterable.makeString("[", ", ", "]"));
        assertEquals("", this.newWith().makeString());
        assertEquals("", this.newWith().makeString("/"));
        assertEquals("[]", this.newWith().makeString("[", ", ", "]"));

        IntIterable iterable1 = this.newWith(0, 31);
        assertTrue(
                iterable1.makeString().equals("0, 31")
                        || iterable1.makeString().equals("31, 0"), iterable1.makeString());

        IntIterable iterable2 = this.newWith(31, 32);
        assertTrue(
                iterable2.makeString("[", "/", "]").equals("[31/32]")
                        || iterable2.makeString("[", "/", "]").equals("[32/31]"), iterable2.makeString("[", "/", "]"));

        IntIterable iterable3 = this.newWith(32, 33);
        assertTrue(
                iterable3.makeString("/").equals("32/33")
                        || iterable3.makeString("/").equals("33/32"), iterable3.makeString("/"));

        IntIterable iterable4 = this.newWith(1, 2);
        assertTrue("1, 2".equals(iterable4.makeString())
                || "2, 1".equals(iterable4.makeString()));
        assertTrue("1/2".equals(iterable4.makeString("/"))
                || "2/1".equals(iterable4.makeString("/")));
        assertTrue("[1/2]".equals(iterable4.makeString("[", "/", "]"))
                || "[2/1]".equals(iterable4.makeString("[", "/", "]")));

        IntIterable iterable5 = this.newWith(0, 1);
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
        this.newWith(1).appendString(appendable1);
        assertEquals("1", appendable1.toString());
        StringBuilder appendable2 = new StringBuilder();

        IntIterable iterable = this.newWith(1, 2);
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
        this.newWith(31).appendString(appendable5);
        assertEquals("31", appendable5.toString());

        StringBuilder appendable6 = new StringBuilder();
        this.newWith(32).appendString(appendable6);
        assertEquals("32", appendable6.toString());

        StringBuilder appendable7 = new StringBuilder();
        IntIterable iterable1 = this.newWith(0, 31);
        iterable1.appendString(appendable7);
        assertTrue("0, 31".equals(appendable7.toString())
                || "31, 0".equals(appendable7.toString()), appendable7.toString());

        StringBuilder appendable8 = new StringBuilder();
        IntIterable iterable2 = this.newWith(31, 32);
        iterable2.appendString(appendable8, "/");
        assertTrue("31/32".equals(appendable8.toString())
                || "32/31".equals(appendable8.toString()), appendable8.toString());

        StringBuilder appendable9 = new StringBuilder();
        IntIterable iterable4 = this.newWith(32, 33);
        iterable4.appendString(appendable9, "[", "/", "]");
        assertTrue("[32/33]".equals(appendable9.toString())
                || "[33/32]".equals(appendable9.toString()), appendable9.toString());

        StringBuilder appendable10 = new StringBuilder();
        IntIterable iterable5 = this.newWith(0, 1);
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
        IntIterable iterable = this.newWith(31, 32);
        assertTrue(IntArrayList.newListWith(31, 32).equals(iterable.toList())
                || IntArrayList.newListWith(32, 31).equals(iterable.toList()));
        assertEquals(IntArrayList.newListWith(0), this.newWith(0).toList());
        assertEquals(IntArrayList.newListWith(31), this.newWith(31).toList());
        assertEquals(IntArrayList.newListWith(32), this.newWith(32).toList());
        assertEquals(new IntArrayList(), this.newWith().toList());
    }

    @Test
    public void toSortedList()
    {
        assertEquals(IntArrayList.newListWith(), this.newWith().toSortedList());
        assertEquals(IntArrayList.newListWith(1), this.newWith(1).toSortedList());
        assertEquals(IntArrayList.newListWith(0, 1, 31), this.newWith(0, 31, 1).toSortedList());
        assertEquals(IntArrayList.newListWith(0, 1, 31, 32), this.newWith(0, 31, 32, 1).toSortedList());
    }

    @Test
    public void toSortedListByComparator()
    {
        IntIterable iterable = this.newWith(0, 1, 2, 3, 4, 5, 6, 7, 8, 9);

        MutableIntList result = iterable.toSortedList((a, b) -> (int) ((int) ((int) a & 1) - ((int) b & 1))); // odd/even comparator

        assertNotSame(iterable, result);

        result
                .collectBoolean(e -> e % 2 == 0, BooleanLists.mutable.of())
                .forEachWithIndex((e, i) -> assertEquals(i < 5, e, "index " + i));
    }

    @Test
    public void toSortedListByFunctionNaturalOrder()
    {
        MutableList<String> list = Lists.mutable.of("Foo", "Bar", "Baz", "Waldo", "Qux");
        IntIterable index = this.newMutableCollectionWith(0, 1, 2, 3, 4);

        MutableIntList result = index.toSortedListBy(i -> list.get((int) i));

        assertNotSame(index, result);
        assertEquals(IntArrayList.newListWith(1, 2, 0, 4, 3), result);
    }

    @Test
    public void toSortedListByFunctionWithComparator()
    {
        MutableList<String> list = Lists.mutable.of("Foo", "Bar", "Baz", "Waldo", "Qux");
        IntIterable index = this.newMutableCollectionWith(0, 1, 2, 3, 4);

        MutableIntList result = index.toSortedListBy(i -> list.get((int) i), Comparators.naturalOrder().reversed());

        assertNotSame(index, result);
        assertEquals(IntArrayList.newListWith(3, 4, 0, 2, 1), result);
    }

    @Test
    public void toSet()
    {
        assertEquals(IntHashSet.newSetWith(), this.newWith().toSet());
        assertEquals(IntHashSet.newSetWith(1), this.newWith(1).toSet());
        assertEquals(IntHashSet.newSetWith(1, 2, 3), this.newWith(1, 2, 3).toSet());
        assertEquals(IntHashSet.newSetWith(0, 1, 31), this.newWith(0, 1, 31).toSet());
        assertEquals(IntHashSet.newSetWith(0, 1, 31, 32), this.newWith(0, 1, 31, 32).toSet());
        assertEquals(IntHashSet.newSetWith(1, 2, 3), this.newWith(1, 2, 2, 3, 3, 3).toSet());
    }

    @Test
    public void toBag()
    {
        assertEquals(new IntHashBag(), this.newWith().toBag());
        assertEquals(IntHashBag.newBagWith(1), this.newWith(1).toBag());
        assertEquals(IntHashBag.newBagWith(1, 2, 3), this.newWith(1, 2, 3).toBag());
        assertEquals(IntHashBag.newBagWith(1, 2, 2, 3, 3, 3), this.newWith(1, 2, 2, 3, 3, 3).toBag());
        assertEquals(IntHashBag.newBagWith(0, 1, 31, 32), this.newWith(0, 1, 31, 32).toBag());
    }

    @Test
    public void asLazy()
    {
        IntIterable iterable = this.classUnderTest();
        assertEquals(iterable.toBag(), iterable.asLazy().toBag());
        Verify.assertInstanceOf(LazyIntIterable.class, iterable.asLazy());

        IntIterable iterable1 = this.newWith(1, 2, 2, 3, 3, 3);
        assertEquals(iterable1.toBag(), iterable1.asLazy().toBag());
        Verify.assertInstanceOf(LazyIntIterable.class, iterable1.asLazy());

        IntIterable iterable2 = this.newWith(1, 2, 2, 3, 3, 3);
        assertEquals(iterable2.toBag(), iterable2.asLazy().toBag());
        Verify.assertInstanceOf(LazyIntIterable.class, iterable2.asLazy());

        IntIterable iterable3 = this.newWith();
        assertEquals(iterable3.toBag(), iterable3.asLazy().toBag());
        Verify.assertInstanceOf(LazyIntIterable.class, iterable3.asLazy());

        IntIterable iterable4 = this.newWith(1);
        assertEquals(iterable4.toBag(), iterable4.asLazy().toBag());
        Verify.assertInstanceOf(LazyIntIterable.class, iterable4.asLazy());
    }

    @Test
    public void injectInto()
    {
        IntIterable iterable1 = this.newWith(0, 2, 31);
        Integer sum1 = iterable1.injectInto(Integer.valueOf(0), (Integer result, int value) -> Integer.valueOf((int) (result + value + 1)));
        assertEquals(Integer.valueOf(36), sum1);

        IntIterable iterable2 = this.newWith(1, 2, 31);
        Integer sum2 = iterable2.injectInto(Integer.valueOf(0), (Integer result, int value) -> Integer.valueOf((int) (result + value + 1)));
        assertEquals(Integer.valueOf(37), sum2);

        IntIterable iterable3 = this.newWith(0, 1, 2, 31);
        Integer sum3 = iterable3.injectInto(Integer.valueOf(0), (Integer result, int value) -> Integer.valueOf((int) (result + value + 1)));
        assertEquals(Integer.valueOf(38), sum3);
    }

    @Test
    public void injectIntoBoolean()
    {
        IntIterable iterable1 = this.newWith(0, 2, 31);
        boolean sum1 = iterable1.injectIntoBoolean(false, (boolean result, int value) -> (boolean) (result || value == 0));
        assertEquals(true, sum1);

        IntIterable iterable2 = this.newWith(1, 2, 31);
        boolean sum2 = iterable2.injectIntoBoolean(false, (boolean result, int value) -> (boolean) (result || value == 0));
        assertEquals(false, sum2);
    }

    @Test
    public void injectIntoByte()
    {
        IntIterable iterable1 = this.newWith(0, 2, 31);
        byte sum1 = iterable1.injectIntoByte((byte) 0, (byte result, int value) -> (byte) (result + value + 1));
        assertEquals((byte) 36, sum1);

        IntIterable iterable2 = this.newWith(1, 2, 31);
        byte sum2 = iterable2.injectIntoByte((byte) 0, (byte result, int value) -> (byte) (result + value + 1));
        assertEquals((byte) 37, sum2);

        IntIterable iterable3 = this.newWith(0, 1, 2, 31);
        byte sum3 = iterable3.injectIntoByte((byte) 0, (byte result, int value) -> (byte) (result + value + 1));
        assertEquals((byte) 38, sum3);
    }

    @Test
    public void injectIntoChar()
    {
        IntIterable iterable1 = this.newWith(0, 2, 31);
        char sum1 = iterable1.injectIntoChar((char) 0, (char result, int value) -> (char) (result + value + 1));
        assertEquals((char) 36, sum1);

        IntIterable iterable2 = this.newWith(1, 2, 31);
        char sum2 = iterable2.injectIntoChar((char) 0, (char result, int value) -> (char) (result + value + 1));
        assertEquals((char) 37, sum2);

        IntIterable iterable3 = this.newWith(0, 1, 2, 31);
        char sum3 = iterable3.injectIntoChar((char) 0, (char result, int value) -> (char) (result + value + 1));
        assertEquals((char) 38, sum3);
    }

    @Test
    public void injectIntoShort()
    {
        IntIterable iterable1 = this.newWith(0, 2, 31);
        short sum1 = iterable1.injectIntoShort((short) 0, (short result, int value) -> (short) (result + value + 1));
        assertEquals((short) 36, sum1);

        IntIterable iterable2 = this.newWith(1, 2, 31);
        short sum2 = iterable2.injectIntoShort((short) 0, (short result, int value) -> (short) (result + value + 1));
        assertEquals((short) 37, sum2);

        IntIterable iterable3 = this.newWith(0, 1, 2, 31);
        short sum3 = iterable3.injectIntoShort((short) 0, (short result, int value) -> (short) (result + value + 1));
        assertEquals((short) 38, sum3);
    }

    @Test
    public void injectIntoInt()
    {
        IntIterable iterable1 = this.newWith(0, 2, 31);
        int sum1 = iterable1.injectIntoInt(0, (int result, int value) -> (int) (result + value + 1));
        assertEquals(36, sum1);

        IntIterable iterable2 = this.newWith(1, 2, 31);
        int sum2 = iterable2.injectIntoInt(0, (int result, int value) -> (int) (result + value + 1));
        assertEquals(37, sum2);

        IntIterable iterable3 = this.newWith(0, 1, 2, 31);
        int sum3 = iterable3.injectIntoInt(0, (int result, int value) -> (int) (result + value + 1));
        assertEquals(38, sum3);
    }

    @Test
    public void injectIntoFloat()
    {
        IntIterable iterable1 = this.newWith(0, 2, 31);
        float sum1 = iterable1.injectIntoFloat(0.0f, (float result, int value) -> (float) (result + value + 1));
        assertEquals(36.0f, sum1, 0.001);

        IntIterable iterable2 = this.newWith(1, 2, 31);
        float sum2 = iterable2.injectIntoFloat(0.0f, (float result, int value) -> (float) (result + value + 1));
        assertEquals(37.0f, sum2, 0.001);

        IntIterable iterable3 = this.newWith(0, 1, 2, 31);
        float sum3 = iterable3.injectIntoFloat(0.0f, (float result, int value) -> (float) (result + value + 1));
        assertEquals(38.0f, sum3, 0.001);
    }

    @Test
    public void injectIntoLong()
    {
        IntIterable iterable1 = this.newWith(0, 2, 31);
        long sum1 = iterable1.injectIntoLong(0L, (long result, int value) -> (long) (result + value + 1));
        assertEquals(36L, sum1);

        IntIterable iterable2 = this.newWith(1, 2, 31);
        long sum2 = iterable2.injectIntoLong(0L, (long result, int value) -> (long) (result + value + 1));
        assertEquals(37L, sum2);

        IntIterable iterable3 = this.newWith(0, 1, 2, 31);
        long sum3 = iterable3.injectIntoLong(0L, (long result, int value) -> (long) (result + value + 1));
        assertEquals(38L, sum3);
    }

    @Test
    public void injectIntoDouble()
    {
        IntIterable iterable1 = this.newWith(0, 2, 31);
        double sum1 = iterable1.injectIntoDouble(0.0, (double result, int value) -> (double) (result + value + 1));
        assertEquals(36.0, sum1, 0.001);

        IntIterable iterable2 = this.newWith(1, 2, 31);
        double sum2 = iterable2.injectIntoDouble(0.0, (double result, int value) -> (double) (result + value + 1));
        assertEquals(37.0, sum2, 0.001);

        IntIterable iterable3 = this.newWith(0, 1, 2, 31);
        double sum3 = iterable3.injectIntoDouble(0.0, (double result, int value) -> (double) (result + value + 1));
        assertEquals(38.0, sum3, 0.001);
    }

    @Test
    public void reduceOnEmptyThrows()
    {
        assertThrows(
                NoSuchElementException.class,
                () -> this.newWith().reduce((long result, int value) -> (long) result + (long) value + 1L));
    }

    @Test
    public void reduce()
    {
        IntIterable iterable1 = this.newWith(0, 2, 31);
        long sum1 = iterable1.reduce((long result, int value) -> (long) result + (long) value + 1L);
        assertEquals(35L, sum1);

        IntIterable iterable2 = this.newWith(1, 2, 31);
        long sum2 = iterable2.reduce((long result, int value) -> (long) result + (long) value + 1L);
        assertEquals(36L, sum2);

        IntIterable iterable3 = this.newWith(0, 1, 2, 31);
        long sum3 = iterable3.reduce((long result, int value) -> (long) result + (long) value + 1L);
        assertEquals(37L, sum3);
    }

    @Test
    public void reduceIfEmpty()
    {
        long empty1 = this.newWith().reduceIfEmpty((long result, int value) -> (long) result + (long) value + 1L, 1L);
        assertEquals(1L, empty1);
        long empty2 = this.newWith().reduceIfEmpty((long result, int value) -> (long) result + (long) value + 1L, 0L);
        assertEquals(0L, empty2);

        IntIterable iterable1 = this.newWith(0, 2, 31);
        long sum1 = iterable1.reduceIfEmpty((long result, int value) -> (long) result + (long) value + 1L, 0L);
        assertEquals(35L, sum1);

        IntIterable iterable2 = this.newWith(1, 2, 31);
        long sum2 = iterable2.reduceIfEmpty((long result, int value) -> (long) result + (long) value + 1L, 0L);
        assertEquals(36L, sum2);

        IntIterable iterable3 = this.newWith(0, 1, 2, 31);
        long sum3 = iterable3.reduceIfEmpty((long result, int value) -> (long) result + (long) value + 1L, 0L);
        assertEquals(37L, sum3);
    }

    @Test
    public void chunk()
    {
        IntIterable iterable = this.newWith(0, 1, 2, 3, 4, 5);
        assertEquals(
                Lists.mutable.with(
                        this.newMutableCollectionWith(0),
                        this.newMutableCollectionWith(1),
                        this.newMutableCollectionWith(2),
                        this.newMutableCollectionWith(3),
                        this.newMutableCollectionWith(4),
                        this.newMutableCollectionWith(5)).toSet(),
                iterable.chunk(1).toSet());
        assertEquals(
                Lists.mutable.with(
                        this.newMutableCollectionWith(0, 1),
                        this.newMutableCollectionWith(2, 3),
                        this.newMutableCollectionWith(4, 5)).toSet(),
                iterable.chunk(2).toSet());
        assertEquals(
                Lists.mutable.with(
                        this.newMutableCollectionWith(0, 1, 2),
                        this.newMutableCollectionWith(3, 4, 5)).toSet(),
                iterable.chunk(3).toSet());
        assertEquals(
                Lists.mutable.with(
                        this.newMutableCollectionWith(0, 1, 2, 3),
                        this.newMutableCollectionWith(4, 5)).toSet(),
                iterable.chunk(4).toSet());
        assertEquals(
                Lists.mutable.with(this.newMutableCollectionWith(0, 1, 2, 3, 4, 5)).toSet(),
                iterable.chunk(6).toSet());
        assertEquals(
                Lists.mutable.with(this.newMutableCollectionWith(0, 1, 2, 3, 4, 5)).toSet(),
                iterable.chunk(7).toSet());
        assertEquals(Lists.mutable.with(), this.newWith().chunk(1));
        assertEquals(Lists.mutable.with(this.newMutableCollectionWith(0)), this.newWith(0).chunk(1));
        assertEquals(Lists.mutable.with(), this.newWith().chunk(1));

        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(0));
        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(-1));
        assertThrows(IllegalArgumentException.class, () -> this.newMutableCollectionWith().chunk(-1));
    }
}
