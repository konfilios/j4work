/*
 * Copyright (c) 2024 Goldman Sachs and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.eclipse.collections.impl.set.mutable.primitive;

import java.util.NoSuchElementException;

import org.eclipse.collections.api.LazyLongIterable;
import org.eclipse.collections.api.iterator.LongIterator;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.impl.bag.mutable.primitive.LongHashBag;
import org.eclipse.collections.impl.block.factory.primitive.LongPredicates;
import org.eclipse.collections.impl.collection.mutable.primitive.AbstractMutableLongCollectionTestCase;
import org.eclipse.collections.impl.factory.primitive.LongSets;
import org.eclipse.collections.impl.list.mutable.primitive.LongArrayList;
import org.eclipse.collections.impl.set.mutable.UnifiedSet;
import org.eclipse.collections.impl.test.Verify;
import org.eclipse.collections.impl.tuple.primitive.PrimitiveTuples;
import org.eclipse.collections.api.tuple.primitive.LongLongPair;
import org.eclipse.collections.impl.factory.Sets;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

/**
 * Abstract JUnit test for {@link MutableLongSet}.
 * This file was automatically generated from template file abstractPrimitiveSetTestCase.stg.
 */
public abstract class AbstractLongSetTestCase extends AbstractMutableLongCollectionTestCase
{
    public static LongArrayList generateCollisions1()
    {
        LongArrayList collisions = new LongArrayList();
        LongHashSet set = new LongHashSet();
        for (long i = 32L; collisions.size() <= 10; i++)
        {
            if (set.spreadAndMask(i) == set.spreadAndMask(32L))
            {
                collisions.add(i);
            }
        }
        return collisions;
    }

    private static LongArrayList generateNonCollisions()
    {
        LongArrayList collisions = new LongArrayList();
        LongHashSet set = new LongHashSet();
        for (long i = 32L; collisions.size() <= 10; i++)
        {
            if (set.spreadAndMask(i) != set.spreadAndMask(32L))
            {
                collisions.add(i);
            }
        }
        return collisions;
    }

    @Override
    protected abstract MutableLongSet classUnderTest();

    @Override
    protected abstract MutableLongSet newWith(long... elements);

    @Override
    protected MutableLongSet newMutableCollectionWith(long... elements)
    {
        return LongHashSet.newSetWith(elements);
    }

    @Override
    protected MutableSet<Long> newObjectCollectionWith(Long... elements)
    {
        return UnifiedSet.newSetWith(elements);
    }

    @Override
    @Test
    public void size()
    {
        super.size();
        Verify.assertSize(5, this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1)));
    }

    @Override
    @Test
    public void isEmpty()
    {
        super.isEmpty();
        assertFalse(this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1)).isEmpty());
    }

    @Override
    @Test
    public void notEmpty()
    {
        assertTrue(this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1)).notEmpty());
    }

    @Override
    @Test
    public void clear()
    {
        super.clear();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        set.clear();
        Verify.assertSize(0, set);
        assertFalse(set.contains(0L));
        assertFalse(set.contains(31L));
        assertFalse(set.contains(1L));
        assertFalse(set.contains(AbstractLongSetTestCase.generateCollisions1().getFirst()));
        assertFalse(set.contains(AbstractLongSetTestCase.generateCollisions1().get(1)));
    }

    @Override
    @Test
    public void add()
    {
        super.add();
        MutableLongSet set = this.newWith();
        assertTrue(set.add(14L));
        assertFalse(set.add(14L));
        assertTrue(set.add(2L));
        assertFalse(set.add(2L));
        assertTrue(set.add(35L));
        assertFalse(set.add(35L));
        assertTrue(set.add(31L));
        assertFalse(set.add(31L));
        assertTrue(set.add(32L));
        assertFalse(set.add(32L));
        assertTrue(set.add(0L));
        assertFalse(set.add(0L));
        assertTrue(set.add(1L));
        assertFalse(set.add(1L));
    }

    @Override
    @Test
    public void addAllIterable()
    {
        super.addAllIterable();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        assertFalse(set.addAll(new LongArrayList()));
        assertFalse(set.addAll(LongArrayList.newListWith(31L, AbstractLongSetTestCase.generateCollisions1().get(0), AbstractLongSetTestCase.generateCollisions1().get(1))));
        assertEquals(LongHashSet.newSetWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1)), set);

        assertTrue(set.addAll(LongHashSet.newSetWith(0L, 1L, 2L, 30L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(4))));
        assertEquals(LongHashSet.newSetWith(0L, 1L, 2L, 30L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1), AbstractLongSetTestCase.generateCollisions1().get(4)), set);

        assertTrue(set.addAll(LongHashSet.newSetWith(5L)));
        assertEquals(LongHashSet.newSetWith(0L, 1L, 2L, 5L, 30L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1), AbstractLongSetTestCase.generateCollisions1().get(4)), set);

        assertTrue(set.addAll(LongHashSet.newSetWith(AbstractLongSetTestCase.generateCollisions1().get(5))));
        assertEquals(LongHashSet.newSetWith(0L, 1L, 2L, 5L, 30L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1), AbstractLongSetTestCase.generateCollisions1().get(4), AbstractLongSetTestCase.generateCollisions1().get(5)), set);

        LongHashSet set1 = new LongHashSet();
        assertTrue(set1.addAll(2L, 35L));
        assertEquals(LongHashSet.newSetWith(2L, 35L), set1);
    }

    @Test
    public void testOfAllFactory()
    {
        assertEquals(
                LongHashSet.newSetWith(0L, 1L, 2L, 5L, 30L, 31L),
                LongSets.mutable.ofAll(LongHashBag.newBagWith(0L, 1L, 2L, 5L, 30L, 31L, 0L, 1L, 2L, 5L, 30L, 31L)));
    }

    @Override
    @Test
    public void remove()
    {
        super.remove();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        assertFalse(this.newWith().remove(15L));
        assertFalse(set.remove(15L));
        assertTrue(set.remove(0L));
        assertEquals(LongHashSet.newSetWith(1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1)), set);
        assertFalse(set.remove(AbstractLongSetTestCase.generateNonCollisions().getFirst()));
        assertFalse(set.remove(AbstractLongSetTestCase.generateCollisions1().get(3)));
        assertTrue(set.remove(AbstractLongSetTestCase.generateCollisions1().get(1)));
        assertEquals(LongHashSet.newSetWith(1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst()), set);
        assertTrue(set.remove(AbstractLongSetTestCase.generateCollisions1().getFirst()));
        assertEquals(LongHashSet.newSetWith(1L, 31L), set);
        assertTrue(set.remove(31L));
        assertEquals(LongHashSet.newSetWith(1L), set);
        assertTrue(set.remove(1L));
        assertEquals(LongHashSet.newSetWith(), set);
    }

    @Override
    @Test
    public void removeAll()
    {
        super.removeAll();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        assertFalse(set.removeAll());
        assertFalse(set.removeAll(15L, AbstractLongSetTestCase.generateCollisions1().get(2), AbstractLongSetTestCase.generateCollisions1().get(3)));
        assertEquals(LongHashSet.newSetWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1)), set);
        assertTrue(set.removeAll(0L, 31L, AbstractLongSetTestCase.generateCollisions1().get(3)));
        assertEquals(LongHashSet.newSetWith(1L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1)), set);
        assertTrue(set.removeAll(1L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1)));
        assertEquals(new LongHashSet(), set);
        assertFalse(set.removeAll(1L));
        assertEquals(new LongHashSet(), set);
    }

    @Override
    @Test
    public void removeAll_iterable()
    {
        super.removeAll_iterable();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        assertFalse(set.removeAll(new LongArrayList()));
        assertFalse(set.removeAll(LongArrayList.newListWith(15L, AbstractLongSetTestCase.generateCollisions1().get(2), AbstractLongSetTestCase.generateCollisions1().get(3))));
        assertEquals(LongHashSet.newSetWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1)), set);
        assertTrue(set.removeAll(LongHashSet.newSetWith(0L, 31L, AbstractLongSetTestCase.generateCollisions1().get(4))));
        assertEquals(LongHashSet.newSetWith(1L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1)), set);
        assertTrue(set.removeAll(LongHashSet.newSetWith(1L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1))));
        assertEquals(new LongHashSet(), set);
        assertFalse(set.removeAll(LongHashSet.newSetWith(1L)));
        assertEquals(new LongHashSet(), set);
    }

    @Override
    @Test
    public void retainAll()
    {
        super.retainAll();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        assertFalse(set.retainAll(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1)));
        assertEquals(LongHashSet.newSetWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1)), set);
        assertTrue(set.retainAll(0L, 31L, AbstractLongSetTestCase.generateCollisions1().get(4), AbstractLongSetTestCase.generateCollisions1().get(1)));
        assertEquals(LongHashSet.newSetWith(0L, 31L, AbstractLongSetTestCase.generateCollisions1().get(1)), set);
        assertTrue(set.retainAll(1L, AbstractLongSetTestCase.generateCollisions1().getFirst()));
        assertEquals(new LongHashSet(), set);
        assertFalse(set.retainAll(1L));
        assertEquals(new LongHashSet(), set);
    }

    @Override
    @Test
    public void retainAll_iterable()
    {
        super.retainAll_iterable();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        assertFalse(set.retainAll(LongHashSet.newSetWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1))));
        assertEquals(LongHashSet.newSetWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1)), set);
        assertTrue(set.retainAll(LongHashSet.newSetWith(0L, 31L, AbstractLongSetTestCase.generateCollisions1().get(4), AbstractLongSetTestCase.generateCollisions1().get(1))));
        assertEquals(LongHashSet.newSetWith(0L, 31L, AbstractLongSetTestCase.generateCollisions1().get(1)), set);
        assertTrue(set.retainAll(LongHashSet.newSetWith(1L, AbstractLongSetTestCase.generateCollisions1().getFirst())));
        assertEquals(new LongHashSet(), set);
        assertFalse(set.retainAll(LongHashSet.newSetWith(1L)));
        assertEquals(new LongHashSet(), set);
    }

    @Override
    @Test
    public void longIterator()
    {
        MutableSet<Long> expected = UnifiedSet.newSetWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        MutableSet<Long> actual = UnifiedSet.newSet();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        LongIterator iterator = set.longIterator();
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertFalse(iterator.hasNext());
        assertEquals(expected, actual);
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    @Override
    @Test
    public void longIterator_throws()
    {
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        LongIterator iterator = set.longIterator();
        while (iterator.hasNext())
        {
            iterator.next();
        }

        assertThrows(NoSuchElementException.class, () -> iterator.next());
    }

    @Override
    @Test
    public void injectInto()
    {
        super.injectInto();

        MutableLongSet set = this.newWith(0L, 2L, 31L);
        Long sum = set.injectInto(Long.valueOf(0L), (Long result, long value) -> Long.valueOf((long) (result + value)));
        assertEquals(Long.valueOf(33L), sum);
    }

    @Override
    @Test
    public void forEach()
    {
        super.forEach();
        long[] sum = new long[1];
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        set.forEach((long each) -> sum[0] += each);

        assertEquals(32L + AbstractLongSetTestCase.generateCollisions1().getFirst() + AbstractLongSetTestCase.generateCollisions1().get(1), sum[0]);
    }

    @Override
    @Test
    public void count()
    {
        super.count();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        assertEquals(4L, set.count(LongPredicates.greaterThan(0L)));
        assertEquals(3L, set.count(LongPredicates.lessThan(32L)));
        assertEquals(1L, set.count(LongPredicates.greaterThan(32L)));
    }

    @Override
    @Test
    public void select()
    {
        super.select();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        Verify.assertSize(3, set.select(LongPredicates.lessThan(32L)));
        Verify.assertSize(4, set.select(LongPredicates.greaterThan(0L)));
    }

    @Override
    @Test
    public void reject()
    {
        super.reject();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        Verify.assertSize(1, set.reject(LongPredicates.greaterThan(0L)));
        Verify.assertSize(2, set.reject(LongPredicates.lessThan(32L)));
    }

    @Override
    @Test
    public void detectIfNone()
    {
        super.detectIfNone();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        assertEquals(0L, set.detectIfNone(LongPredicates.lessThan(1L), 9L));
        assertEquals(AbstractLongSetTestCase.generateCollisions1().get(1), set.detectIfNone(LongPredicates.greaterThan(AbstractLongSetTestCase.generateCollisions1().getFirst()), 9L));
        assertEquals(9L, set.detectIfNone(LongPredicates.greaterThan(AbstractLongSetTestCase.generateCollisions1().get(1)), 9L));
    }

    @Override
    @Test
    public void collect()
    {
        super.collect();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        assertEquals(
                UnifiedSet.newSetWith(-1L, 0L, 30L, AbstractLongSetTestCase.generateCollisions1().getFirst() - 1, AbstractLongSetTestCase.generateCollisions1().get(1) - 1),
                set.collect((long byteParameter) -> byteParameter - 1));
    }

    @Override
    @Test
    public void toSortedArray()
    {
        super.toSortedArray();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        assertArrayEquals(new long[]{0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1)}, set.toSortedArray());
    }

    @Override
    @Test
    public void testEquals()
    {
        super.testEquals();
        MutableLongSet set1 = this.newWith(1L, 31L, 32L);
        MutableLongSet set2 = this.newWith(32L, 31L, 1L);
        MutableLongSet set3 = this.newWith(32L, 32L, 31L, 1L);
        MutableLongSet set4 = this.newWith(32L, 32L, 31L, 1L, 1L);
        Verify.assertEqualsAndHashCode(set1, set2);
        Verify.assertEqualsAndHashCode(set1, set3);
        Verify.assertEqualsAndHashCode(set1, set4);
        Verify.assertEqualsAndHashCode(set2, set3);
        Verify.assertEqualsAndHashCode(set2, set4);
    }

    @Override
    @Test
    public void testHashCode()
    {
        super.testEquals();
        MutableLongSet set1 = this.newWith(1L, 31L, 32L);
        MutableLongSet set2 = this.newWith(32L, 31L, 1L);
        assertEquals(set1.hashCode(), set2.hashCode());
    }

    @Override
    @Test
    public void toBag()
    {
        assertEquals(LongHashBag.newBagWith(1L, 2L, 3L), this.classUnderTest().toBag());
        assertEquals(LongHashBag.newBagWith(0L, 1L, 31L), this.newWith(0L, 1L, 31L).toBag());
        assertEquals(LongHashBag.newBagWith(0L, 1L, 31L, 32L), this.newWith(0L, 1L, 31L, 32L).toBag());
    }

    @Override
    @Test
    public void asLazy()
    {
        super.asLazy();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        assertEquals(set.toSet(), set.asLazy().toSet());
        Verify.assertInstanceOf(LazyLongIterable.class, set.asLazy());
    }

    @Override
    @Test
    public void asSynchronized()
    {
        super.asSynchronized();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        Verify.assertInstanceOf(SynchronizedLongSet.class, set.asSynchronized());
        assertEquals(new SynchronizedLongSet(set), set.asSynchronized());
    }

    @Override
    @Test
    public void asUnmodifiable()
    {
        super.asUnmodifiable();
        MutableLongSet set = this.newWith(0L, 1L, 31L, AbstractLongSetTestCase.generateCollisions1().getFirst(), AbstractLongSetTestCase.generateCollisions1().get(1));
        Verify.assertInstanceOf(UnmodifiableLongSet.class, set.asUnmodifiable());
        assertEquals(new UnmodifiableLongSet(set), set.asUnmodifiable());
    }

    @Test
    public void union()
    {
        this.assertUnion(
                this.newWith(1L, 2L, 3L),
                this.newWith(3L, 4L, 5L),
                this.newWith(1L, 2L, 3L, 4L, 5L));

        this.assertUnion(
                this.newWith(1L, 2L, 3L, 6L),
                this.newWith(3L, 4L, 5L),
                this.newWith(1L, 2L, 3L, 4L, 5L, 6L));

        this.assertUnion(
                this.newWith(1L, 2L, 3L),
                this.newWith(3L, 4L, 5L, 6L),
                this.newWith(1L, 2L, 3L, 4L, 5L, 6L));

        this.assertUnion(
                this.newWith(),
                this.newWith(),
                this.newWith());

        this.assertUnion(
                this.newWith(),
                this.newWith(3L, 4L, 5L),
                this.newWith(3L, 4L, 5L));

        this.assertUnion(
                this.newWith(1L, 2L, 3L),
                this.newWith(),
                this.newWith(1L, 2L, 3L));
    }

    private void assertUnion(MutableLongSet set1, MutableLongSet set2, MutableLongSet expected)
    {
        MutableLongSet actual = set1.union(set2);
        assertEquals(expected, actual);
    }

    @Test
    public void intersect()
    {
        this.assertIntersect(
                this.newWith(1L, 2L, 3L),
                this.newWith(3L, 4L, 5L),
                this.newWith(3L));

        this.assertIntersect(
                this.newWith(1L, 2L, 3L, 6L),
                this.newWith(3L, 4L, 5L),
                this.newWith(3L));

        this.assertIntersect(
                this.newWith(1L, 2L, 3L),
                this.newWith(3L, 4L, 5L, 6L),
                this.newWith(3L));

        this.assertIntersect(
                this.newWith(),
                this.newWith(),
                this.newWith());

        this.assertIntersect(
                this.newWith(),
                this.newWith(3L, 4L, 5L),
                this.newWith());

        this.assertIntersect(
                this.newWith(1L, 2L, 3L),
                this.newWith(),
                this.newWith());
    }

    private void assertIntersect(MutableLongSet set1, MutableLongSet set2, MutableLongSet expected)
    {
        MutableLongSet actual = set1.intersect(set2);
        assertEquals(expected, actual);
    }

    @Test
    public void difference()
    {
        this.assertDifference(
                this.newWith(1L, 2L, 3L),
                this.newWith(3L, 4L, 5L),
                this.newWith(1L, 2L));

        this.assertDifference(
                this.newWith(1L, 2L, 3L),
                this.newWith(1L, 2L, 3L),
                this.newWith());

        this.assertDifference(
                this.newWith(),
                this.newWith(),
                this.newWith());

        this.assertDifference(
                this.newWith(),
                this.newWith(3L, 4L, 5L),
                this.newWith());

        this.assertDifference(
                this.newWith(1L, 2L, 3L),
                this.newWith(),
                this.newWith(1L, 2L, 3L));
    }

    private void assertDifference(MutableLongSet set1, MutableLongSet set2, MutableLongSet expected)
    {
        MutableLongSet actual = set1.difference(set2);
        assertEquals(expected, actual);
    }

    @Test
    public void symmetricDifference()
    {
        this.assertSymmetricDifference(
                this.newWith(1L, 2L, 3L),
                this.newWith(2L, 3L, 4L),
                this.newWith(1L, 4L));

        this.assertSymmetricDifference(
                this.newWith(1L, 2L, 3L),
                this.newWith(1L, 2L, 3L),
                this.newWith());

        this.assertSymmetricDifference(
                this.newWith(),
                this.newWith(),
                this.newWith());

        this.assertSymmetricDifference(
                this.newWith(),
                this.newWith(3L, 4L, 5L),
                this.newWith(3L, 4L, 5L));

        this.assertSymmetricDifference(
                this.newWith(1L, 2L, 3L),
                this.newWith(),
                this.newWith(1L, 2L, 3L));
    }

    private void assertSymmetricDifference(MutableLongSet set1, MutableLongSet set2, MutableLongSet expected)
    {
        MutableLongSet actual = set1.symmetricDifference(set2);
        assertEquals(expected, actual);
    }

    @Test
    public void isSubsetOf()
    {
        this.assertIsSubsetOf(
                this.newWith(1L, 2L),
                this.newWith(1L, 2L, 3L),
                true);

        this.assertIsSubsetOf(
                this.newWith(1L, 4L),
                this.newWith(1L, 2L, 3L),
                false);

        this.assertIsSubsetOf(
                this.newWith(1L, 2L, 3L),
                this.newWith(1L, 2L, 3L),
                true);

        this.assertIsSubsetOf(
                this.newWith(),
                this.newWith(),
                true);

        this.assertIsSubsetOf(
                this.newWith(),
                this.newWith(3L, 4L, 5L),
                true);

        this.assertIsSubsetOf(
                this.newWith(1L, 2L, 3L),
                this.newWith(),
                false);
    }

    private void assertIsSubsetOf(MutableLongSet set1, MutableLongSet set2, boolean expected)
    {
        boolean actual = set1.isSubsetOf(set2);
        assertEquals(expected, actual);
    }

    @Test
    public void isProperSubsetOf()
    {
        this.assertIsProperSubsetOf(
                this.newWith(1L, 2L),
                this.newWith(1L, 2L, 3L),
                true);

        this.assertIsProperSubsetOf(
                this.newWith(1L, 4L),
                this.newWith(1L, 2L, 3L),
                false);

        this.assertIsProperSubsetOf(
                this.newWith(1L, 2L, 3L),
                this.newWith(1L, 2L, 3L),
                false);

        this.assertIsProperSubsetOf(
                this.newWith(),
                this.newWith(),
                false);

        this.assertIsProperSubsetOf(
                this.newWith(),
                this.newWith(3L, 4L, 5L),
                true);

        this.assertIsProperSubsetOf(
                this.newWith(1L, 2L, 3L),
                this.newWith(),
                false);
    }

    private void assertIsProperSubsetOf(MutableLongSet set1, MutableLongSet set2, boolean expected)
    {
        boolean actual = set1.isProperSubsetOf(set2);
        assertEquals(expected, actual);
    }

    @Test
    public void cartesianProduct()
    {
        this.assertCartesianProduct(
                this.newWith(1L, 2L),
                this.newWith(3L, 4L),
                Sets.mutable.with(
                        PrimitiveTuples.pair(1L, 3L),
                        PrimitiveTuples.pair(1L, 4L),
                        PrimitiveTuples.pair(2L, 3L),
                        PrimitiveTuples.pair(2L, 4L)));

        this.assertCartesianProduct(
                this.newWith(1L, 2L),
                this.newWith(1L, 2L),
                Sets.mutable.with(
                        PrimitiveTuples.pair(1L, 1L),
                        PrimitiveTuples.pair(1L, 2L),
                        PrimitiveTuples.pair(2L, 1L),
                        PrimitiveTuples.pair(2L, 2L)));

        this.assertCartesianProduct(
                this.newWith(1L, 2L),
                this.newWith(),
                Sets.mutable.empty());

        this.assertCartesianProduct(
                this.newWith(),
                this.newWith(1L, 2L),
                Sets.mutable.empty());
    }

    private void assertCartesianProduct(MutableLongSet set1, MutableLongSet set2, MutableSet<LongLongPair> expected)
    {
        MutableSet<LongLongPair> actual = set1.cartesianProduct(set2).toSet();
        assertEquals(expected, actual);
    }
}
