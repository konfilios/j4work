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

import org.eclipse.collections.api.LazyIntIterable;
import org.eclipse.collections.api.iterator.IntIterator;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.primitive.MutableIntSet;
import org.eclipse.collections.impl.bag.mutable.primitive.IntHashBag;
import org.eclipse.collections.impl.block.factory.primitive.IntPredicates;
import org.eclipse.collections.impl.collection.mutable.primitive.AbstractMutableIntCollectionTestCase;
import org.eclipse.collections.impl.factory.primitive.IntSets;
import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;
import org.eclipse.collections.impl.set.mutable.UnifiedSet;
import org.eclipse.collections.impl.test.Verify;
import org.eclipse.collections.impl.tuple.primitive.PrimitiveTuples;
import org.eclipse.collections.api.tuple.primitive.IntIntPair;
import org.eclipse.collections.impl.factory.Sets;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

/**
 * Abstract JUnit test for {@link MutableIntSet}.
 * This file was automatically generated from template file abstractPrimitiveSetTestCase.stg.
 */
public abstract class AbstractIntSetTestCase extends AbstractMutableIntCollectionTestCase
{
    public static IntArrayList generateCollisions1()
    {
        IntArrayList collisions = new IntArrayList();
        IntHashSet set = new IntHashSet();
        for (int i = 32; collisions.size() <= 10; i++)
        {
            if (set.spreadAndMask(i) == set.spreadAndMask(32))
            {
                collisions.add(i);
            }
        }
        return collisions;
    }

    private static IntArrayList generateNonCollisions()
    {
        IntArrayList collisions = new IntArrayList();
        IntHashSet set = new IntHashSet();
        for (int i = 32; collisions.size() <= 10; i++)
        {
            if (set.spreadAndMask(i) != set.spreadAndMask(32))
            {
                collisions.add(i);
            }
        }
        return collisions;
    }

    @Override
    protected abstract MutableIntSet classUnderTest();

    @Override
    protected abstract MutableIntSet newWith(int... elements);

    @Override
    protected MutableIntSet newMutableCollectionWith(int... elements)
    {
        return IntHashSet.newSetWith(elements);
    }

    @Override
    protected MutableSet<Integer> newObjectCollectionWith(Integer... elements)
    {
        return UnifiedSet.newSetWith(elements);
    }

    @Override
    @Test
    public void size()
    {
        super.size();
        Verify.assertSize(5, this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1)));
    }

    @Override
    @Test
    public void isEmpty()
    {
        super.isEmpty();
        assertFalse(this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1)).isEmpty());
    }

    @Override
    @Test
    public void notEmpty()
    {
        assertTrue(this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1)).notEmpty());
    }

    @Override
    @Test
    public void clear()
    {
        super.clear();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        set.clear();
        Verify.assertSize(0, set);
        assertFalse(set.contains(0));
        assertFalse(set.contains(31));
        assertFalse(set.contains(1));
        assertFalse(set.contains(AbstractIntSetTestCase.generateCollisions1().getFirst()));
        assertFalse(set.contains(AbstractIntSetTestCase.generateCollisions1().get(1)));
    }

    @Override
    @Test
    public void add()
    {
        super.add();
        MutableIntSet set = this.newWith();
        assertTrue(set.add(14));
        assertFalse(set.add(14));
        assertTrue(set.add(2));
        assertFalse(set.add(2));
        assertTrue(set.add(35));
        assertFalse(set.add(35));
        assertTrue(set.add(31));
        assertFalse(set.add(31));
        assertTrue(set.add(32));
        assertFalse(set.add(32));
        assertTrue(set.add(0));
        assertFalse(set.add(0));
        assertTrue(set.add(1));
        assertFalse(set.add(1));
    }

    @Override
    @Test
    public void addAllIterable()
    {
        super.addAllIterable();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        assertFalse(set.addAll(new IntArrayList()));
        assertFalse(set.addAll(IntArrayList.newListWith(31, AbstractIntSetTestCase.generateCollisions1().get(0), AbstractIntSetTestCase.generateCollisions1().get(1))));
        assertEquals(IntHashSet.newSetWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1)), set);

        assertTrue(set.addAll(IntHashSet.newSetWith(0, 1, 2, 30, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(4))));
        assertEquals(IntHashSet.newSetWith(0, 1, 2, 30, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1), AbstractIntSetTestCase.generateCollisions1().get(4)), set);

        assertTrue(set.addAll(IntHashSet.newSetWith(5)));
        assertEquals(IntHashSet.newSetWith(0, 1, 2, 5, 30, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1), AbstractIntSetTestCase.generateCollisions1().get(4)), set);

        assertTrue(set.addAll(IntHashSet.newSetWith(AbstractIntSetTestCase.generateCollisions1().get(5))));
        assertEquals(IntHashSet.newSetWith(0, 1, 2, 5, 30, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1), AbstractIntSetTestCase.generateCollisions1().get(4), AbstractIntSetTestCase.generateCollisions1().get(5)), set);

        IntHashSet set1 = new IntHashSet();
        assertTrue(set1.addAll(2, 35));
        assertEquals(IntHashSet.newSetWith(2, 35), set1);
    }

    @Test
    public void testOfAllFactory()
    {
        assertEquals(
                IntHashSet.newSetWith(0, 1, 2, 5, 30, 31),
                IntSets.mutable.ofAll(IntHashBag.newBagWith(0, 1, 2, 5, 30, 31, 0, 1, 2, 5, 30, 31)));
    }

    @Override
    @Test
    public void remove()
    {
        super.remove();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        assertFalse(this.newWith().remove(15));
        assertFalse(set.remove(15));
        assertTrue(set.remove(0));
        assertEquals(IntHashSet.newSetWith(1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1)), set);
        assertFalse(set.remove(AbstractIntSetTestCase.generateNonCollisions().getFirst()));
        assertFalse(set.remove(AbstractIntSetTestCase.generateCollisions1().get(3)));
        assertTrue(set.remove(AbstractIntSetTestCase.generateCollisions1().get(1)));
        assertEquals(IntHashSet.newSetWith(1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst()), set);
        assertTrue(set.remove(AbstractIntSetTestCase.generateCollisions1().getFirst()));
        assertEquals(IntHashSet.newSetWith(1, 31), set);
        assertTrue(set.remove(31));
        assertEquals(IntHashSet.newSetWith(1), set);
        assertTrue(set.remove(1));
        assertEquals(IntHashSet.newSetWith(), set);
    }

    @Override
    @Test
    public void removeAll()
    {
        super.removeAll();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        assertFalse(set.removeAll());
        assertFalse(set.removeAll(15, AbstractIntSetTestCase.generateCollisions1().get(2), AbstractIntSetTestCase.generateCollisions1().get(3)));
        assertEquals(IntHashSet.newSetWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1)), set);
        assertTrue(set.removeAll(0, 31, AbstractIntSetTestCase.generateCollisions1().get(3)));
        assertEquals(IntHashSet.newSetWith(1, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1)), set);
        assertTrue(set.removeAll(1, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1)));
        assertEquals(new IntHashSet(), set);
        assertFalse(set.removeAll(1));
        assertEquals(new IntHashSet(), set);
    }

    @Override
    @Test
    public void removeAll_iterable()
    {
        super.removeAll_iterable();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        assertFalse(set.removeAll(new IntArrayList()));
        assertFalse(set.removeAll(IntArrayList.newListWith(15, AbstractIntSetTestCase.generateCollisions1().get(2), AbstractIntSetTestCase.generateCollisions1().get(3))));
        assertEquals(IntHashSet.newSetWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1)), set);
        assertTrue(set.removeAll(IntHashSet.newSetWith(0, 31, AbstractIntSetTestCase.generateCollisions1().get(4))));
        assertEquals(IntHashSet.newSetWith(1, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1)), set);
        assertTrue(set.removeAll(IntHashSet.newSetWith(1, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1))));
        assertEquals(new IntHashSet(), set);
        assertFalse(set.removeAll(IntHashSet.newSetWith(1)));
        assertEquals(new IntHashSet(), set);
    }

    @Override
    @Test
    public void retainAll()
    {
        super.retainAll();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        assertFalse(set.retainAll(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1)));
        assertEquals(IntHashSet.newSetWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1)), set);
        assertTrue(set.retainAll(0, 31, AbstractIntSetTestCase.generateCollisions1().get(4), AbstractIntSetTestCase.generateCollisions1().get(1)));
        assertEquals(IntHashSet.newSetWith(0, 31, AbstractIntSetTestCase.generateCollisions1().get(1)), set);
        assertTrue(set.retainAll(1, AbstractIntSetTestCase.generateCollisions1().getFirst()));
        assertEquals(new IntHashSet(), set);
        assertFalse(set.retainAll(1));
        assertEquals(new IntHashSet(), set);
    }

    @Override
    @Test
    public void retainAll_iterable()
    {
        super.retainAll_iterable();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        assertFalse(set.retainAll(IntHashSet.newSetWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1))));
        assertEquals(IntHashSet.newSetWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1)), set);
        assertTrue(set.retainAll(IntHashSet.newSetWith(0, 31, AbstractIntSetTestCase.generateCollisions1().get(4), AbstractIntSetTestCase.generateCollisions1().get(1))));
        assertEquals(IntHashSet.newSetWith(0, 31, AbstractIntSetTestCase.generateCollisions1().get(1)), set);
        assertTrue(set.retainAll(IntHashSet.newSetWith(1, AbstractIntSetTestCase.generateCollisions1().getFirst())));
        assertEquals(new IntHashSet(), set);
        assertFalse(set.retainAll(IntHashSet.newSetWith(1)));
        assertEquals(new IntHashSet(), set);
    }

    @Override
    @Test
    public void intIterator()
    {
        MutableSet<Integer> expected = UnifiedSet.newSetWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        MutableSet<Integer> actual = UnifiedSet.newSet();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        IntIterator iterator = set.intIterator();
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
    public void intIterator_throws()
    {
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        IntIterator iterator = set.intIterator();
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

        MutableIntSet set = this.newWith(0, 2, 31);
        Integer sum = set.injectInto(Integer.valueOf(0), (Integer result, int value) -> Integer.valueOf((int) (result + value)));
        assertEquals(Integer.valueOf(33), sum);
    }

    @Override
    @Test
    public void forEach()
    {
        super.forEach();
        long[] sum = new long[1];
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        set.forEach((int each) -> sum[0] += each);

        assertEquals(32L + AbstractIntSetTestCase.generateCollisions1().getFirst() + AbstractIntSetTestCase.generateCollisions1().get(1), sum[0]);
    }

    @Override
    @Test
    public void count()
    {
        super.count();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        assertEquals(4L, set.count(IntPredicates.greaterThan(0)));
        assertEquals(3L, set.count(IntPredicates.lessThan(32)));
        assertEquals(1L, set.count(IntPredicates.greaterThan(32)));
    }

    @Override
    @Test
    public void select()
    {
        super.select();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        Verify.assertSize(3, set.select(IntPredicates.lessThan(32)));
        Verify.assertSize(4, set.select(IntPredicates.greaterThan(0)));
    }

    @Override
    @Test
    public void reject()
    {
        super.reject();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        Verify.assertSize(1, set.reject(IntPredicates.greaterThan(0)));
        Verify.assertSize(2, set.reject(IntPredicates.lessThan(32)));
    }

    @Override
    @Test
    public void detectIfNone()
    {
        super.detectIfNone();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        assertEquals(0, set.detectIfNone(IntPredicates.lessThan(1), 9));
        assertEquals(AbstractIntSetTestCase.generateCollisions1().get(1), set.detectIfNone(IntPredicates.greaterThan(AbstractIntSetTestCase.generateCollisions1().getFirst()), 9));
        assertEquals(9, set.detectIfNone(IntPredicates.greaterThan(AbstractIntSetTestCase.generateCollisions1().get(1)), 9));
    }

    @Override
    @Test
    public void collect()
    {
        super.collect();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        assertEquals(
                UnifiedSet.newSetWith(-1, 0, 30, AbstractIntSetTestCase.generateCollisions1().getFirst() - 1, AbstractIntSetTestCase.generateCollisions1().get(1) - 1),
                set.collect((int byteParameter) -> byteParameter - 1));
    }

    @Override
    @Test
    public void toSortedArray()
    {
        super.toSortedArray();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        assertArrayEquals(new int[]{0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1)}, set.toSortedArray());
    }

    @Override
    @Test
    public void testEquals()
    {
        super.testEquals();
        MutableIntSet set1 = this.newWith(1, 31, 32);
        MutableIntSet set2 = this.newWith(32, 31, 1);
        MutableIntSet set3 = this.newWith(32, 32, 31, 1);
        MutableIntSet set4 = this.newWith(32, 32, 31, 1, 1);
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
        MutableIntSet set1 = this.newWith(1, 31, 32);
        MutableIntSet set2 = this.newWith(32, 31, 1);
        assertEquals(set1.hashCode(), set2.hashCode());
    }

    @Override
    @Test
    public void toBag()
    {
        assertEquals(IntHashBag.newBagWith(1, 2, 3), this.classUnderTest().toBag());
        assertEquals(IntHashBag.newBagWith(0, 1, 31), this.newWith(0, 1, 31).toBag());
        assertEquals(IntHashBag.newBagWith(0, 1, 31, 32), this.newWith(0, 1, 31, 32).toBag());
    }

    @Override
    @Test
    public void asLazy()
    {
        super.asLazy();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        assertEquals(set.toSet(), set.asLazy().toSet());
        Verify.assertInstanceOf(LazyIntIterable.class, set.asLazy());
    }

    @Override
    @Test
    public void asSynchronized()
    {
        super.asSynchronized();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        Verify.assertInstanceOf(SynchronizedIntSet.class, set.asSynchronized());
        assertEquals(new SynchronizedIntSet(set), set.asSynchronized());
    }

    @Override
    @Test
    public void asUnmodifiable()
    {
        super.asUnmodifiable();
        MutableIntSet set = this.newWith(0, 1, 31, AbstractIntSetTestCase.generateCollisions1().getFirst(), AbstractIntSetTestCase.generateCollisions1().get(1));
        Verify.assertInstanceOf(UnmodifiableIntSet.class, set.asUnmodifiable());
        assertEquals(new UnmodifiableIntSet(set), set.asUnmodifiable());
    }

    @Test
    public void union()
    {
        this.assertUnion(
                this.newWith(1, 2, 3),
                this.newWith(3, 4, 5),
                this.newWith(1, 2, 3, 4, 5));

        this.assertUnion(
                this.newWith(1, 2, 3, 6),
                this.newWith(3, 4, 5),
                this.newWith(1, 2, 3, 4, 5, 6));

        this.assertUnion(
                this.newWith(1, 2, 3),
                this.newWith(3, 4, 5, 6),
                this.newWith(1, 2, 3, 4, 5, 6));

        this.assertUnion(
                this.newWith(),
                this.newWith(),
                this.newWith());

        this.assertUnion(
                this.newWith(),
                this.newWith(3, 4, 5),
                this.newWith(3, 4, 5));

        this.assertUnion(
                this.newWith(1, 2, 3),
                this.newWith(),
                this.newWith(1, 2, 3));
    }

    private void assertUnion(MutableIntSet set1, MutableIntSet set2, MutableIntSet expected)
    {
        MutableIntSet actual = set1.union(set2);
        assertEquals(expected, actual);
    }

    @Test
    public void intersect()
    {
        this.assertIntersect(
                this.newWith(1, 2, 3),
                this.newWith(3, 4, 5),
                this.newWith(3));

        this.assertIntersect(
                this.newWith(1, 2, 3, 6),
                this.newWith(3, 4, 5),
                this.newWith(3));

        this.assertIntersect(
                this.newWith(1, 2, 3),
                this.newWith(3, 4, 5, 6),
                this.newWith(3));

        this.assertIntersect(
                this.newWith(),
                this.newWith(),
                this.newWith());

        this.assertIntersect(
                this.newWith(),
                this.newWith(3, 4, 5),
                this.newWith());

        this.assertIntersect(
                this.newWith(1, 2, 3),
                this.newWith(),
                this.newWith());
    }

    private void assertIntersect(MutableIntSet set1, MutableIntSet set2, MutableIntSet expected)
    {
        MutableIntSet actual = set1.intersect(set2);
        assertEquals(expected, actual);
    }

    @Test
    public void difference()
    {
        this.assertDifference(
                this.newWith(1, 2, 3),
                this.newWith(3, 4, 5),
                this.newWith(1, 2));

        this.assertDifference(
                this.newWith(1, 2, 3),
                this.newWith(1, 2, 3),
                this.newWith());

        this.assertDifference(
                this.newWith(),
                this.newWith(),
                this.newWith());

        this.assertDifference(
                this.newWith(),
                this.newWith(3, 4, 5),
                this.newWith());

        this.assertDifference(
                this.newWith(1, 2, 3),
                this.newWith(),
                this.newWith(1, 2, 3));
    }

    private void assertDifference(MutableIntSet set1, MutableIntSet set2, MutableIntSet expected)
    {
        MutableIntSet actual = set1.difference(set2);
        assertEquals(expected, actual);
    }

    @Test
    public void symmetricDifference()
    {
        this.assertSymmetricDifference(
                this.newWith(1, 2, 3),
                this.newWith(2, 3, 4),
                this.newWith(1, 4));

        this.assertSymmetricDifference(
                this.newWith(1, 2, 3),
                this.newWith(1, 2, 3),
                this.newWith());

        this.assertSymmetricDifference(
                this.newWith(),
                this.newWith(),
                this.newWith());

        this.assertSymmetricDifference(
                this.newWith(),
                this.newWith(3, 4, 5),
                this.newWith(3, 4, 5));

        this.assertSymmetricDifference(
                this.newWith(1, 2, 3),
                this.newWith(),
                this.newWith(1, 2, 3));
    }

    private void assertSymmetricDifference(MutableIntSet set1, MutableIntSet set2, MutableIntSet expected)
    {
        MutableIntSet actual = set1.symmetricDifference(set2);
        assertEquals(expected, actual);
    }

    @Test
    public void isSubsetOf()
    {
        this.assertIsSubsetOf(
                this.newWith(1, 2),
                this.newWith(1, 2, 3),
                true);

        this.assertIsSubsetOf(
                this.newWith(1, 4),
                this.newWith(1, 2, 3),
                false);

        this.assertIsSubsetOf(
                this.newWith(1, 2, 3),
                this.newWith(1, 2, 3),
                true);

        this.assertIsSubsetOf(
                this.newWith(),
                this.newWith(),
                true);

        this.assertIsSubsetOf(
                this.newWith(),
                this.newWith(3, 4, 5),
                true);

        this.assertIsSubsetOf(
                this.newWith(1, 2, 3),
                this.newWith(),
                false);
    }

    private void assertIsSubsetOf(MutableIntSet set1, MutableIntSet set2, boolean expected)
    {
        boolean actual = set1.isSubsetOf(set2);
        assertEquals(expected, actual);
    }

    @Test
    public void isProperSubsetOf()
    {
        this.assertIsProperSubsetOf(
                this.newWith(1, 2),
                this.newWith(1, 2, 3),
                true);

        this.assertIsProperSubsetOf(
                this.newWith(1, 4),
                this.newWith(1, 2, 3),
                false);

        this.assertIsProperSubsetOf(
                this.newWith(1, 2, 3),
                this.newWith(1, 2, 3),
                false);

        this.assertIsProperSubsetOf(
                this.newWith(),
                this.newWith(),
                false);

        this.assertIsProperSubsetOf(
                this.newWith(),
                this.newWith(3, 4, 5),
                true);

        this.assertIsProperSubsetOf(
                this.newWith(1, 2, 3),
                this.newWith(),
                false);
    }

    private void assertIsProperSubsetOf(MutableIntSet set1, MutableIntSet set2, boolean expected)
    {
        boolean actual = set1.isProperSubsetOf(set2);
        assertEquals(expected, actual);
    }

    @Test
    public void cartesianProduct()
    {
        this.assertCartesianProduct(
                this.newWith(1, 2),
                this.newWith(3, 4),
                Sets.mutable.with(
                        PrimitiveTuples.pair(1, 3),
                        PrimitiveTuples.pair(1, 4),
                        PrimitiveTuples.pair(2, 3),
                        PrimitiveTuples.pair(2, 4)));

        this.assertCartesianProduct(
                this.newWith(1, 2),
                this.newWith(1, 2),
                Sets.mutable.with(
                        PrimitiveTuples.pair(1, 1),
                        PrimitiveTuples.pair(1, 2),
                        PrimitiveTuples.pair(2, 1),
                        PrimitiveTuples.pair(2, 2)));

        this.assertCartesianProduct(
                this.newWith(1, 2),
                this.newWith(),
                Sets.mutable.empty());

        this.assertCartesianProduct(
                this.newWith(),
                this.newWith(1, 2),
                Sets.mutable.empty());
    }

    private void assertCartesianProduct(MutableIntSet set1, MutableIntSet set2, MutableSet<IntIntPair> expected)
    {
        MutableSet<IntIntPair> actual = set1.cartesianProduct(set2).toSet();
        assertEquals(expected, actual);
    }
}
