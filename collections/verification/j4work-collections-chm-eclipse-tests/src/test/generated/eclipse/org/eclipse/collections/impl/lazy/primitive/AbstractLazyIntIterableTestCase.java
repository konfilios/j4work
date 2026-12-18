/*
 * Copyright (c) 2024 Goldman Sachs and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.impl.lazy.primitive;

import java.util.Arrays;
import java.util.NoSuchElementException;

import org.eclipse.collections.api.LazyIntIterable;
import org.eclipse.collections.api.iterator.IntIterator;
import org.eclipse.collections.impl.bag.mutable.primitive.IntHashBag;
import org.eclipse.collections.impl.block.factory.primitive.IntPredicates;
import org.eclipse.collections.impl.factory.Lists;
import org.eclipse.collections.impl.factory.primitive.BooleanLists;
import org.eclipse.collections.impl.factory.primitive.ByteLists;
import org.eclipse.collections.impl.factory.primitive.CharLists;
import org.eclipse.collections.impl.factory.primitive.DoubleLists;
import org.eclipse.collections.impl.factory.primitive.FloatLists;
import org.eclipse.collections.impl.factory.primitive.IntLists;
import org.eclipse.collections.impl.factory.primitive.LongLists;
import org.eclipse.collections.impl.factory.primitive.ShortLists;
import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;
import org.eclipse.collections.impl.set.mutable.primitive.IntHashSet;
import org.eclipse.collections.impl.string.immutable.CharAdapter;
import org.eclipse.collections.impl.test.Verify;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

/**
 * Abstract JUnit test for {@link LazyIntIterable}.
 * This file was automatically generated from template file abstractLazyPrimitiveIterableTestCase.stg.
 */
public abstract class AbstractLazyIntIterableTestCase
{
    protected abstract LazyIntIterable classUnderTest();

    protected abstract LazyIntIterable getEmptyIterable();

    protected abstract LazyIntIterable newWith(int element1, int element2);

    @Test
    public void intIterator()
    {
        long sum = 0L;
        for (IntIterator iterator = this.classUnderTest().intIterator(); iterator.hasNext(); )
        {
            sum += iterator.next();
        }
        assertEquals(6L, sum);
    }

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
    public void forEach()
    {
        long[] sum = new long[1];
        this.classUnderTest().forEach(each -> sum[0] += each);
        assertEquals(6L, sum[0]);
    }

    @Test
    public void size()
    {
        Verify.assertSize(3, this.classUnderTest());
    }

    @Test
    public void isEmpty()
    {
        Verify.assertEmpty(this.getEmptyIterable());
        Verify.assertNotEmpty(this.classUnderTest());
    }

    @Test
    public void notEmpty()
    {
        assertFalse(this.getEmptyIterable().notEmpty());
        assertTrue(this.classUnderTest().notEmpty());
    }

    @Test
    public void count()
    {
        assertEquals(1L, this.classUnderTest().count(IntPredicates.lessThan(2)));
        assertEquals(0L, this.classUnderTest().count(IntPredicates.lessThan(0)));
        assertEquals(2L, this.newWith(0, 1).count(IntPredicates.lessThan(2)));
        assertEquals(2L, this.newWith(32, 33).count(IntPredicates.lessThan(34)));
        assertEquals(0L, this.newWith(32, 33).count(IntPredicates.lessThan(0)));
    }

    @Test
    public void anySatisfy()
    {
        assertTrue(this.classUnderTest().anySatisfy(IntPredicates.lessThan(2)));
        assertFalse(this.classUnderTest().anySatisfy(IntPredicates.greaterThan(4)));
        assertTrue(this.newWith(0, 1).anySatisfy(IntPredicates.lessThan(2)));
        assertFalse(this.newWith(0, 1).anySatisfy(IntPredicates.lessThan(0)));
        assertFalse(this.newWith(32, 33).anySatisfy(IntPredicates.lessThan(0)));
        assertTrue(this.newWith(32, 33).anySatisfy(IntPredicates.lessThan(33)));
    }

    @Test
    public void allSatisfy()
    {
        assertTrue(this.classUnderTest().allSatisfy(IntPredicates.greaterThan(0)));
        assertFalse(this.classUnderTest().allSatisfy(IntPredicates.lessThan(2)));
        assertFalse(this.classUnderTest().allSatisfy(IntPredicates.lessThan(1)));
        assertTrue(this.classUnderTest().allSatisfy(IntPredicates.lessThan(4)));
        assertTrue(this.newWith(0, 1).allSatisfy(IntPredicates.lessThan(2)));
        assertFalse(this.newWith(0, 1).allSatisfy(IntPredicates.lessThan(1)));
        assertFalse(this.newWith(0, 1).allSatisfy(IntPredicates.lessThan(0)));
        assertFalse(this.newWith(32, 33).allSatisfy(IntPredicates.lessThan(1)));
        assertFalse(this.newWith(32, 33).allSatisfy(IntPredicates.lessThan(33)));
        assertTrue(this.newWith(32, 33).allSatisfy(IntPredicates.lessThan(34)));
    }

    @Test
    public void noneSatisfy()
    {
        assertTrue(this.classUnderTest().noneSatisfy(IntPredicates.lessThan(0)));
        assertFalse(this.classUnderTest().noneSatisfy(IntPredicates.lessThan(2)));
        assertTrue(this.classUnderTest().noneSatisfy(IntPredicates.lessThan(1)));
        assertTrue(this.classUnderTest().noneSatisfy(IntPredicates.greaterThan(4)));
        assertFalse(this.newWith(0, 1).noneSatisfy(IntPredicates.lessThan(2)));
        assertTrue(this.newWith(0, 1).noneSatisfy(IntPredicates.lessThan(0)));
        assertTrue(this.newWith(32, 33).noneSatisfy(IntPredicates.lessThan(0)));
        assertFalse(this.newWith(32, 33).noneSatisfy(IntPredicates.lessThan(33)));
    }

    @Test
    public void select()
    {
        Verify.assertSize(2, this.classUnderTest().select(IntPredicates.greaterThan(1)));
        Verify.assertEmpty(this.classUnderTest().select(IntPredicates.lessThan(0)));
        Verify.assertSize(2, this.newWith(0, 1).select(IntPredicates.lessThan(2)));
        Verify.assertEmpty(this.newWith(32, 33).select(IntPredicates.lessThan(2)));
        Verify.assertSize(2, this.newWith(32, 33).select(IntPredicates.lessThan(34)));
    }

    @Test
    public void reject()
    {
        Verify.assertSize(1, this.classUnderTest().reject(IntPredicates.greaterThan(1)));
        Verify.assertEmpty(this.classUnderTest().reject(IntPredicates.greaterThan(0)));
        Verify.assertEmpty(this.newWith(0, 1).reject(IntPredicates.lessThan(2)));
        Verify.assertEmpty(this.newWith(32, 33).reject(IntPredicates.lessThan(34)));
        Verify.assertSize(2, this.newWith(32, 33).reject(IntPredicates.lessThan(2)));
    }

    @Test
    public void detectIfNone()
    {
        assertEquals(1L, this.classUnderTest().detectIfNone(IntPredicates.lessThan(4), 0));
        assertEquals(0L, this.classUnderTest().detectIfNone(IntPredicates.greaterThan(3), 0));
        assertEquals(0L, this.newWith(0, 1).detectIfNone(IntPredicates.lessThan(2), 1));
        assertEquals(33L, this.newWith(32, 33).detectIfNone(IntPredicates.equal(33), 1));
        assertEquals(32L, this.newWith(0, 1).detectIfNone(IntPredicates.equal(33), 32));
        assertEquals(32L, this.newWith(34, 35).detectIfNone(IntPredicates.equal(33), 32));
    }

    @Test
    public void collect()
    {
        Verify.assertIterableSize(3, this.classUnderTest().collect(String::valueOf));
    }

    @Test
    public void tap()
    {
        StringBuilder tapStringBuilder = new StringBuilder();
        StringBuilder eachStringBuilder = new StringBuilder();
        LazyIntIterable lazy = this.classUnderTest().tap(tapStringBuilder::append);
        assertEquals(lazy.makeString(""), tapStringBuilder.toString());
        lazy.tap(eachStringBuilder::append).forEach(eachStringBuilder::append);
        assertEquals(CharAdapter.adapt(eachStringBuilder.toString()).toBag(), CharAdapter.adapt(tapStringBuilder.toString()).toBag());
    }

    @Test
    public void flatCollect()
    {
        Verify.assertIterableSize(3, this.classUnderTest().flatCollect(Lists.mutable::with));
    }

    @Test
    public void lazyCollectPrimitives()
    {
        assertEquals(BooleanLists.immutable.of(false, true, false), this.classUnderTest().collectBoolean(e -> e % 2 == 0).toList());
        assertEquals(CharLists.immutable.of((char) 2, (char) 3, (char) 4), this.classUnderTest().asLazy().collectChar(e -> (char) (e + 1)).toList());
        assertEquals(ByteLists.immutable.of((byte) 2, (byte) 3, (byte) 4), this.classUnderTest().asLazy().collectByte(e -> (byte) (e + 1)).toList());
        assertEquals(ShortLists.immutable.of((short) 2, (short) 3, (short) 4), this.classUnderTest().asLazy().collectShort(e -> (short) (e + 1)).toList());
        assertEquals(IntLists.immutable.of(2, 3, 4), this.classUnderTest().asLazy().collectInt(e -> (int) (e + 1)).toList());
        assertEquals(FloatLists.immutable.of(2.0f, 3.0f, 4.0f), this.classUnderTest().asLazy().collectFloat(e -> (float) (e + 1)).toList());
        assertEquals(LongLists.immutable.of(2L, 3L, 4L), this.classUnderTest().asLazy().collectLong(e -> (long) (e + 1)).toList());
        assertEquals(DoubleLists.immutable.of(2.0, 3.0, 4.0), this.classUnderTest().asLazy().collectDouble(e -> (double) (e + 1)).toList());
    }

    @Test
    public void sum()
    {
        assertEquals(6L, this.classUnderTest().sum());
        assertEquals(1L, this.newWith(0, 1).sum());
        assertEquals(33L, this.newWith(0, 33).sum());
    }

    @Test
    public void max_throws_emptyIterable()
    {
        assertThrows(NoSuchElementException.class, () -> this.getEmptyIterable().max());
    }

    @Test
    public void min_throws_emptyIterable()
    {
        assertThrows(NoSuchElementException.class, () -> this.getEmptyIterable().min());
    }

    @Test
    public void max()
    {
        assertEquals(3, this.classUnderTest().max());
        assertEquals(33, this.newWith(33, 0).max());
        assertEquals(100, this.newWith(100, 1).max());
        assertEquals(2, this.newWith(1, 2).max());
    }

    @Test
    public void min()
    {
        assertEquals(1, this.classUnderTest().min());
        assertEquals(0, this.newWith(33, 0).min());
        assertEquals(1, this.newWith(100, 1).min());
        assertEquals(1, this.newWith(2, 1).min());
    }

    @Test
    public void minIfEmpty()
    {
        assertEquals(5, this.getEmptyIterable().minIfEmpty(5));
        assertEquals(1, this.classUnderTest().minIfEmpty(0));
        assertEquals(
                0,
                this.classUnderTest().select(IntPredicates.lessThan(0)).minIfEmpty(0));
    }

    @Test
    public void maxIfEmpty()
    {
        assertEquals(5, this.getEmptyIterable().maxIfEmpty(5));
        assertEquals(3, this.classUnderTest().maxIfEmpty(0));
        assertEquals(
                0,
                this.classUnderTest().select(IntPredicates.lessThan(0)).maxIfEmpty(0));
    }

    @Test
    public void maxThrowsOnEmpty()
    {
        assertThrows(NoSuchElementException.class, () -> new LazyIntIterableAdapter(new IntArrayList()).max());
    }

    @Test
    public void minThrowsOnEmpty()
    {
        assertThrows(NoSuchElementException.class, () -> new LazyIntIterableAdapter(new IntArrayList()).min());
    }

    @Test
    public void average()
    {
        assertEquals(2.0d, this.classUnderTest().average(), 0.0);
    }

    @Test
    public void averageThrowsOnEmpty()
    {
        assertThrows(ArithmeticException.class, () -> this.getEmptyIterable().average());
    }

    @Test
    public void median()
    {
        assertEquals(2.0d, this.classUnderTest().median(), 0.0);
        assertEquals(16.0d, this.newWith(1, 31).median(), 0.0);
    }

    @Test
    public void medianThrowsOnEmpty()
    {
        assertThrows(ArithmeticException.class, () -> this.getEmptyIterable().median());
    }

    @Test
    public void toArray()
    {
        assertTrue(Arrays.equals(new int[]{0, 1}, this.newWith(0, 1).toArray())
                || Arrays.equals(new int[]{1, 0}, this.newWith(0, 1).toArray()));
        assertTrue(Arrays.equals(new int[]{1, 31}, this.newWith(1, 31).toArray())
                || Arrays.equals(new int[]{31, 1}, this.newWith(1, 31).toArray()));
        assertTrue(Arrays.equals(new int[]{31, 35}, this.newWith(31, 35).toArray())
                || Arrays.equals(new int[]{35, 31}, this.newWith(31, 35).toArray()));
    }

    @Test
    public void contains()
    {
        assertTrue(this.classUnderTest().contains(1));
        assertTrue(this.classUnderTest().contains(2));
        assertTrue(this.classUnderTest().contains(3));
        assertFalse(this.classUnderTest().contains(4));
    }

    @Test
    public void containsAllArray()
    {
        assertTrue(this.classUnderTest().containsAll(1));
        assertTrue(this.classUnderTest().containsAll(2));
        assertTrue(this.classUnderTest().containsAll(1, 2));
        assertTrue(this.classUnderTest().containsAll(1, 2, 3));
        assertFalse(this.classUnderTest().containsAll(1, 2, 3, 4));
        assertFalse(this.classUnderTest().containsAll(4, 5, 6));
    }

    @Test
    public void containsAllIterable()
    {
        assertTrue(this.classUnderTest().containsAll(IntArrayList.newListWith(1)));
        assertTrue(this.classUnderTest().containsAll(IntArrayList.newListWith(2)));
        assertTrue(this.classUnderTest().containsAll(IntArrayList.newListWith(1, 2)));
        assertTrue(this.classUnderTest().containsAll(IntArrayList.newListWith(1, 2, 3)));
        assertFalse(this.classUnderTest().containsAll(IntArrayList.newListWith(1, 2, 3, 4)));
        assertFalse(this.classUnderTest().containsAll(IntArrayList.newListWith(4, 5, 6)));
    }

    @Test
    public void testToString()
    {
        LazyIntIterable iterable = this.newWith(1, 2);
        assertTrue("[1, 2]".equals(iterable.toString())
                || "[2, 1]".equals(iterable.toString()));

        LazyIntIterable iterable1 = this.newWith(0, 31);
        assertTrue(
                iterable1.toString().equals("[0, 31]")
                        || iterable1.toString().equals("[31, 0]"), iterable1.toString());

        LazyIntIterable iterable2 = this.newWith(31, 32);
        assertTrue(
                iterable2.toString().equals("[31, 32]")
                        || iterable2.toString().equals("[32, 31]"), iterable2.toString());

        LazyIntIterable iterable3 = this.newWith(32, 33);
        assertTrue(
                iterable3.toString().equals("[32, 33]")
                        || iterable3.toString().equals("[33, 32]"), iterable3.toString());

        LazyIntIterable iterable4 = this.newWith(0, 1);
        assertTrue(
                iterable4.toString().equals("[0, 1]")
                        || iterable4.toString().equals("[1, 0]"), iterable4.toString());
    }

    @Test
    public void makeString()
    {
        LazyIntIterable iterable1 = this.newWith(0, 31);
        assertTrue(
                iterable1.makeString().equals("0, 31")
                        || iterable1.makeString().equals("31, 0"), iterable1.makeString());

        LazyIntIterable iterable2 = this.newWith(31, 32);
        assertTrue(
                iterable2.makeString("[", "/", "]").equals("[31/32]")
                        || iterable2.makeString("[", "/", "]").equals("[32/31]"), iterable2.makeString("[", "/", "]"));

        LazyIntIterable iterable3 = this.newWith(32, 33);
        assertTrue(
                iterable3.makeString("/").equals("32/33")
                        || iterable3.makeString("/").equals("33/32"), iterable3.makeString("/"));

        LazyIntIterable iterable4 = this.newWith(1, 2);
        assertTrue("1, 2".equals(iterable4.makeString())
                || "2, 1".equals(iterable4.makeString()));
        assertTrue("1/2".equals(iterable4.makeString("/"))
                || "2/1".equals(iterable4.makeString("/")));
        assertTrue("[1/2]".equals(iterable4.makeString("[", "/", "]"))
                || "[2/1]".equals(iterable4.makeString("[", "/", "]")));

        LazyIntIterable iterable5 = this.newWith(0, 1);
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
        StringBuilder appendable2 = new StringBuilder();
        LazyIntIterable iterable = this.newWith(1, 2);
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

        StringBuilder appendable7 = new StringBuilder();
        LazyIntIterable iterable1 = this.newWith(0, 31);
        iterable1.appendString(appendable7);
        assertTrue("0, 31".equals(appendable7.toString())
                || "31, 0".equals(appendable7.toString()), appendable7.toString());

        StringBuilder appendable8 = new StringBuilder();
        LazyIntIterable iterable2 = this.newWith(31, 32);
        iterable2.appendString(appendable8, "/");
        assertTrue("31/32".equals(appendable8.toString())
                || "32/31".equals(appendable8.toString()), appendable8.toString());

        StringBuilder appendable9 = new StringBuilder();
        LazyIntIterable iterable4 = this.newWith(32, 33);
        iterable4.appendString(appendable9, "[", "/", "]");
        assertTrue("[32/33]".equals(appendable9.toString())
                || "[33/32]".equals(appendable9.toString()), appendable9.toString());

        StringBuilder appendable10 = new StringBuilder();
        LazyIntIterable iterable5 = this.newWith(0, 1);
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
        LazyIntIterable iterable = this.newWith(31, 32);
        assertTrue(IntArrayList.newListWith(31, 32).equals(iterable.toList())
                || IntArrayList.newListWith(32, 31).equals(iterable.toList()));
    }

    @Test
    public void toSortedArray()
    {
        assertArrayEquals(new int[]{1, 2, 3}, this.classUnderTest().toSortedArray());
    }

    @Test
    public void toSortedList()
    {
        assertEquals(IntArrayList.newListWith(1, 2, 3), this.classUnderTest().toSortedList());
    }

    @Test
    public void toSet()
    {
        assertEquals(IntHashSet.newSetWith(1, 2, 3), this.classUnderTest().toSet());
    }

    @Test
    public void toBag()
    {
        assertEquals(IntHashBag.newBagWith(1, 2, 3), this.classUnderTest().toBag());
    }

    @Test
    public void asLazy()
    {
        LazyIntIterable iterable = this.classUnderTest();
        assertEquals(iterable.toSet(), iterable.asLazy().toSet());
        Verify.assertInstanceOf(LazyIntIterable.class, iterable.asLazy());
        assertSame(iterable, iterable.asLazy());
    }
}
