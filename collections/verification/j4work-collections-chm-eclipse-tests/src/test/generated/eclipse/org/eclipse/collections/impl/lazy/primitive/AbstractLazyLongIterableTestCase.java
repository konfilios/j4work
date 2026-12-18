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

import org.eclipse.collections.api.LazyLongIterable;
import org.eclipse.collections.api.iterator.LongIterator;
import org.eclipse.collections.impl.bag.mutable.primitive.LongHashBag;
import org.eclipse.collections.impl.block.factory.primitive.LongPredicates;
import org.eclipse.collections.impl.factory.Lists;
import org.eclipse.collections.impl.factory.primitive.BooleanLists;
import org.eclipse.collections.impl.factory.primitive.ByteLists;
import org.eclipse.collections.impl.factory.primitive.CharLists;
import org.eclipse.collections.impl.factory.primitive.DoubleLists;
import org.eclipse.collections.impl.factory.primitive.FloatLists;
import org.eclipse.collections.impl.factory.primitive.IntLists;
import org.eclipse.collections.impl.factory.primitive.LongLists;
import org.eclipse.collections.impl.factory.primitive.ShortLists;
import org.eclipse.collections.impl.list.mutable.primitive.LongArrayList;
import org.eclipse.collections.impl.set.mutable.primitive.LongHashSet;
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
 * Abstract JUnit test for {@link LazyLongIterable}.
 * This file was automatically generated from template file abstractLazyPrimitiveIterableTestCase.stg.
 */
public abstract class AbstractLazyLongIterableTestCase
{
    protected abstract LazyLongIterable classUnderTest();

    protected abstract LazyLongIterable getEmptyIterable();

    protected abstract LazyLongIterable newWith(long element1, long element2);

    @Test
    public void longIterator()
    {
        long sum = 0L;
        for (LongIterator iterator = this.classUnderTest().longIterator(); iterator.hasNext(); )
        {
            sum += iterator.next();
        }
        assertEquals(6L, sum);
    }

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
        assertEquals(1L, this.classUnderTest().count(LongPredicates.lessThan(2L)));
        assertEquals(0L, this.classUnderTest().count(LongPredicates.lessThan(0L)));
        assertEquals(2L, this.newWith(0L, 1L).count(LongPredicates.lessThan(2L)));
        assertEquals(2L, this.newWith(32L, 33L).count(LongPredicates.lessThan(34L)));
        assertEquals(0L, this.newWith(32L, 33L).count(LongPredicates.lessThan(0L)));
    }

    @Test
    public void anySatisfy()
    {
        assertTrue(this.classUnderTest().anySatisfy(LongPredicates.lessThan(2L)));
        assertFalse(this.classUnderTest().anySatisfy(LongPredicates.greaterThan(4L)));
        assertTrue(this.newWith(0L, 1L).anySatisfy(LongPredicates.lessThan(2L)));
        assertFalse(this.newWith(0L, 1L).anySatisfy(LongPredicates.lessThan(0L)));
        assertFalse(this.newWith(32L, 33L).anySatisfy(LongPredicates.lessThan(0L)));
        assertTrue(this.newWith(32L, 33L).anySatisfy(LongPredicates.lessThan(33L)));
    }

    @Test
    public void allSatisfy()
    {
        assertTrue(this.classUnderTest().allSatisfy(LongPredicates.greaterThan(0L)));
        assertFalse(this.classUnderTest().allSatisfy(LongPredicates.lessThan(2L)));
        assertFalse(this.classUnderTest().allSatisfy(LongPredicates.lessThan(1L)));
        assertTrue(this.classUnderTest().allSatisfy(LongPredicates.lessThan(4L)));
        assertTrue(this.newWith(0L, 1L).allSatisfy(LongPredicates.lessThan(2L)));
        assertFalse(this.newWith(0L, 1L).allSatisfy(LongPredicates.lessThan(1L)));
        assertFalse(this.newWith(0L, 1L).allSatisfy(LongPredicates.lessThan(0L)));
        assertFalse(this.newWith(32L, 33L).allSatisfy(LongPredicates.lessThan(1L)));
        assertFalse(this.newWith(32L, 33L).allSatisfy(LongPredicates.lessThan(33L)));
        assertTrue(this.newWith(32L, 33L).allSatisfy(LongPredicates.lessThan(34L)));
    }

    @Test
    public void noneSatisfy()
    {
        assertTrue(this.classUnderTest().noneSatisfy(LongPredicates.lessThan(0L)));
        assertFalse(this.classUnderTest().noneSatisfy(LongPredicates.lessThan(2L)));
        assertTrue(this.classUnderTest().noneSatisfy(LongPredicates.lessThan(1L)));
        assertTrue(this.classUnderTest().noneSatisfy(LongPredicates.greaterThan(4L)));
        assertFalse(this.newWith(0L, 1L).noneSatisfy(LongPredicates.lessThan(2L)));
        assertTrue(this.newWith(0L, 1L).noneSatisfy(LongPredicates.lessThan(0L)));
        assertTrue(this.newWith(32L, 33L).noneSatisfy(LongPredicates.lessThan(0L)));
        assertFalse(this.newWith(32L, 33L).noneSatisfy(LongPredicates.lessThan(33L)));
    }

    @Test
    public void select()
    {
        Verify.assertSize(2, this.classUnderTest().select(LongPredicates.greaterThan(1L)));
        Verify.assertEmpty(this.classUnderTest().select(LongPredicates.lessThan(0L)));
        Verify.assertSize(2, this.newWith(0L, 1L).select(LongPredicates.lessThan(2L)));
        Verify.assertEmpty(this.newWith(32L, 33L).select(LongPredicates.lessThan(2L)));
        Verify.assertSize(2, this.newWith(32L, 33L).select(LongPredicates.lessThan(34L)));
    }

    @Test
    public void reject()
    {
        Verify.assertSize(1, this.classUnderTest().reject(LongPredicates.greaterThan(1L)));
        Verify.assertEmpty(this.classUnderTest().reject(LongPredicates.greaterThan(0L)));
        Verify.assertEmpty(this.newWith(0L, 1L).reject(LongPredicates.lessThan(2L)));
        Verify.assertEmpty(this.newWith(32L, 33L).reject(LongPredicates.lessThan(34L)));
        Verify.assertSize(2, this.newWith(32L, 33L).reject(LongPredicates.lessThan(2L)));
    }

    @Test
    public void detectIfNone()
    {
        assertEquals(1L, this.classUnderTest().detectIfNone(LongPredicates.lessThan(4L), 0L));
        assertEquals(0L, this.classUnderTest().detectIfNone(LongPredicates.greaterThan(3L), 0L));
        assertEquals(0L, this.newWith(0L, 1L).detectIfNone(LongPredicates.lessThan(2L), 1L));
        assertEquals(33L, this.newWith(32L, 33L).detectIfNone(LongPredicates.equal(33L), 1L));
        assertEquals(32L, this.newWith(0L, 1L).detectIfNone(LongPredicates.equal(33L), 32L));
        assertEquals(32L, this.newWith(34L, 35L).detectIfNone(LongPredicates.equal(33L), 32L));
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
        LazyLongIterable lazy = this.classUnderTest().tap(tapStringBuilder::append);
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
        assertEquals(1L, this.newWith(0L, 1L).sum());
        assertEquals(33L, this.newWith(0L, 33L).sum());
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
        assertEquals(3L, this.classUnderTest().max());
        assertEquals(33L, this.newWith(33L, 0L).max());
        assertEquals(100L, this.newWith(100L, 1L).max());
        assertEquals(2L, this.newWith(1L, 2L).max());
    }

    @Test
    public void min()
    {
        assertEquals(1L, this.classUnderTest().min());
        assertEquals(0L, this.newWith(33L, 0L).min());
        assertEquals(1L, this.newWith(100L, 1L).min());
        assertEquals(1L, this.newWith(2L, 1L).min());
    }

    @Test
    public void minIfEmpty()
    {
        assertEquals(5L, this.getEmptyIterable().minIfEmpty(5L));
        assertEquals(1L, this.classUnderTest().minIfEmpty(0L));
        assertEquals(
                0L,
                this.classUnderTest().select(LongPredicates.lessThan(0L)).minIfEmpty(0L));
    }

    @Test
    public void maxIfEmpty()
    {
        assertEquals(5L, this.getEmptyIterable().maxIfEmpty(5L));
        assertEquals(3L, this.classUnderTest().maxIfEmpty(0L));
        assertEquals(
                0L,
                this.classUnderTest().select(LongPredicates.lessThan(0L)).maxIfEmpty(0L));
    }

    @Test
    public void maxThrowsOnEmpty()
    {
        assertThrows(NoSuchElementException.class, () -> new LazyLongIterableAdapter(new LongArrayList()).max());
    }

    @Test
    public void minThrowsOnEmpty()
    {
        assertThrows(NoSuchElementException.class, () -> new LazyLongIterableAdapter(new LongArrayList()).min());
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
        assertEquals(16.0d, this.newWith(1L, 31L).median(), 0.0);
    }

    @Test
    public void medianThrowsOnEmpty()
    {
        assertThrows(ArithmeticException.class, () -> this.getEmptyIterable().median());
    }

    @Test
    public void toArray()
    {
        assertTrue(Arrays.equals(new long[]{0L, 1L}, this.newWith(0L, 1L).toArray())
                || Arrays.equals(new long[]{1L, 0L}, this.newWith(0L, 1L).toArray()));
        assertTrue(Arrays.equals(new long[]{1L, 31L}, this.newWith(1L, 31L).toArray())
                || Arrays.equals(new long[]{31L, 1L}, this.newWith(1L, 31L).toArray()));
        assertTrue(Arrays.equals(new long[]{31L, 35L}, this.newWith(31L, 35L).toArray())
                || Arrays.equals(new long[]{35L, 31L}, this.newWith(31L, 35L).toArray()));
    }

    @Test
    public void contains()
    {
        assertTrue(this.classUnderTest().contains(1L));
        assertTrue(this.classUnderTest().contains(2L));
        assertTrue(this.classUnderTest().contains(3L));
        assertFalse(this.classUnderTest().contains(4L));
    }

    @Test
    public void containsAllArray()
    {
        assertTrue(this.classUnderTest().containsAll(1L));
        assertTrue(this.classUnderTest().containsAll(2L));
        assertTrue(this.classUnderTest().containsAll(1L, 2L));
        assertTrue(this.classUnderTest().containsAll(1L, 2L, 3L));
        assertFalse(this.classUnderTest().containsAll(1L, 2L, 3L, 4L));
        assertFalse(this.classUnderTest().containsAll(4L, 5L, 6L));
    }

    @Test
    public void containsAllIterable()
    {
        assertTrue(this.classUnderTest().containsAll(LongArrayList.newListWith(1L)));
        assertTrue(this.classUnderTest().containsAll(LongArrayList.newListWith(2L)));
        assertTrue(this.classUnderTest().containsAll(LongArrayList.newListWith(1L, 2L)));
        assertTrue(this.classUnderTest().containsAll(LongArrayList.newListWith(1L, 2L, 3L)));
        assertFalse(this.classUnderTest().containsAll(LongArrayList.newListWith(1L, 2L, 3L, 4L)));
        assertFalse(this.classUnderTest().containsAll(LongArrayList.newListWith(4L, 5L, 6L)));
    }

    @Test
    public void testToString()
    {
        LazyLongIterable iterable = this.newWith(1L, 2L);
        assertTrue("[1, 2]".equals(iterable.toString())
                || "[2, 1]".equals(iterable.toString()));

        LazyLongIterable iterable1 = this.newWith(0L, 31L);
        assertTrue(
                iterable1.toString().equals("[0, 31]")
                        || iterable1.toString().equals("[31, 0]"), iterable1.toString());

        LazyLongIterable iterable2 = this.newWith(31L, 32L);
        assertTrue(
                iterable2.toString().equals("[31, 32]")
                        || iterable2.toString().equals("[32, 31]"), iterable2.toString());

        LazyLongIterable iterable3 = this.newWith(32L, 33L);
        assertTrue(
                iterable3.toString().equals("[32, 33]")
                        || iterable3.toString().equals("[33, 32]"), iterable3.toString());

        LazyLongIterable iterable4 = this.newWith(0L, 1L);
        assertTrue(
                iterable4.toString().equals("[0, 1]")
                        || iterable4.toString().equals("[1, 0]"), iterable4.toString());
    }

    @Test
    public void makeString()
    {
        LazyLongIterable iterable1 = this.newWith(0L, 31L);
        assertTrue(
                iterable1.makeString().equals("0, 31")
                        || iterable1.makeString().equals("31, 0"), iterable1.makeString());

        LazyLongIterable iterable2 = this.newWith(31L, 32L);
        assertTrue(
                iterable2.makeString("[", "/", "]").equals("[31/32]")
                        || iterable2.makeString("[", "/", "]").equals("[32/31]"), iterable2.makeString("[", "/", "]"));

        LazyLongIterable iterable3 = this.newWith(32L, 33L);
        assertTrue(
                iterable3.makeString("/").equals("32/33")
                        || iterable3.makeString("/").equals("33/32"), iterable3.makeString("/"));

        LazyLongIterable iterable4 = this.newWith(1L, 2L);
        assertTrue("1, 2".equals(iterable4.makeString())
                || "2, 1".equals(iterable4.makeString()));
        assertTrue("1/2".equals(iterable4.makeString("/"))
                || "2/1".equals(iterable4.makeString("/")));
        assertTrue("[1/2]".equals(iterable4.makeString("[", "/", "]"))
                || "[2/1]".equals(iterable4.makeString("[", "/", "]")));

        LazyLongIterable iterable5 = this.newWith(0L, 1L);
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
        LazyLongIterable iterable = this.newWith(1L, 2L);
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
        LazyLongIterable iterable1 = this.newWith(0L, 31L);
        iterable1.appendString(appendable7);
        assertTrue("0, 31".equals(appendable7.toString())
                || "31, 0".equals(appendable7.toString()), appendable7.toString());

        StringBuilder appendable8 = new StringBuilder();
        LazyLongIterable iterable2 = this.newWith(31L, 32L);
        iterable2.appendString(appendable8, "/");
        assertTrue("31/32".equals(appendable8.toString())
                || "32/31".equals(appendable8.toString()), appendable8.toString());

        StringBuilder appendable9 = new StringBuilder();
        LazyLongIterable iterable4 = this.newWith(32L, 33L);
        iterable4.appendString(appendable9, "[", "/", "]");
        assertTrue("[32/33]".equals(appendable9.toString())
                || "[33/32]".equals(appendable9.toString()), appendable9.toString());

        StringBuilder appendable10 = new StringBuilder();
        LazyLongIterable iterable5 = this.newWith(0L, 1L);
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
        LazyLongIterable iterable = this.newWith(31L, 32L);
        assertTrue(LongArrayList.newListWith(31L, 32L).equals(iterable.toList())
                || LongArrayList.newListWith(32L, 31L).equals(iterable.toList()));
    }

    @Test
    public void toSortedArray()
    {
        assertArrayEquals(new long[]{1, 2, 3}, this.classUnderTest().toSortedArray());
    }

    @Test
    public void toSortedList()
    {
        assertEquals(LongArrayList.newListWith(1L, 2L, 3L), this.classUnderTest().toSortedList());
    }

    @Test
    public void toSet()
    {
        assertEquals(LongHashSet.newSetWith(1L, 2L, 3L), this.classUnderTest().toSet());
    }

    @Test
    public void toBag()
    {
        assertEquals(LongHashBag.newBagWith(1L, 2L, 3L), this.classUnderTest().toBag());
    }

    @Test
    public void asLazy()
    {
        LazyLongIterable iterable = this.classUnderTest();
        assertEquals(iterable.toSet(), iterable.asLazy().toSet());
        Verify.assertInstanceOf(LazyLongIterable.class, iterable.asLazy());
        assertSame(iterable, iterable.asLazy());
    }
}
