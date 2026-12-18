/*
 * Copyright (c) 2024 Goldman Sachs and others.
 * Copyright (c) 2026 the j4work-collections authors.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.j4work.collections.chm.eclipse.tests.generic.set;

import java.util.HashSet;
import java.util.Iterator;
import java.util.concurrent.Executors;

import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.Pool;
import org.eclipse.collections.impl.block.factory.Comparators;
import org.eclipse.collections.impl.block.factory.Procedures;
import org.eclipse.collections.impl.list.Interval;
import org.eclipse.collections.impl.list.mutable.FastList;
import org.eclipse.collections.impl.set.mutable.AbstractMutableSetTestCase;
import org.eclipse.collections.impl.set.mutable.UnifiedSet;
import org.eclipse.collections.impl.test.ClassComparer;
import org.eclipse.collections.impl.test.Verify;
import org.eclipse.collections.impl.test.domain.Key;
import org.eclipse.collections.impl.utility.ArrayIterate;
import org.j4work.collections.chm.eclipse.generic.set.EclipseObjectConcurrentHashSet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the abstract set test chain of Eclipse Collections, ending in {@code AbstractMutableSetTestCase}, against
 * {@link EclipseObjectConcurrentHashSet}.
 *
 * <p>The class stands in for Eclipse's own concrete {@code UnifiedSetTest}, which tests {@code UnifiedSet} and is not
 * copied. Every inherited test that {@code UnifiedSetTest} overrides is overridden here with the same body, and every
 * test that {@code UnifiedSetTest} adds is repeated with the same body, under one change: where the body builds the
 * set under test through a constructor or a static factory of {@code UnifiedSet}, it uses the member of
 * {@code EclipseObjectConcurrentHashSet} with the same name and parameters, and the declared type of that variable is
 * the adapter. A {@code UnifiedSet} that serves as the value to compare with stays a {@code UnifiedSet}. Each
 * repeated member cites the lines it repeats. The tests that assert the order of the elements inside a collision
 * chain of {@code UnifiedSet} ({@code toArray}, {@code getFirst}, {@code getLast}, {@code iterator_remove}) are
 * repeated as written, and nothing is weakened.
 *
 * <p>Three tests of {@code UnifiedSetTest} are not repeated, because they use what the adapter does not have, as its
 * design page says:
 *
 * <ul>
 * <li>{@code newSet} reads the private field {@code table} of {@code UnifiedSet} by reflection;
 * <li>{@code batchForEach} calls {@code batchForEach} and {@code getBatchCount} of {@code BatchIterable}, which the
 * adapter does not implement;
 * <li>{@code trimToSize} calls {@code trimToSize()}, which the adapter does not have.
 * </ul>
 *
 * <p>No test is disabled, no assumption is made and the pom excludes nothing. A test that fails against the adapter is
 * a finding about the adapter.
 */
public class EclipseObjectConcurrentHashSetTest extends AbstractMutableSetTestCase
{
    // As Eclipse's UnifiedSetTest, lines 50-54.
    @Override
    protected <T> EclipseObjectConcurrentHashSet<T> newWith(T... littleElements)
    {
        return EclipseObjectConcurrentHashSet.newSetWith(littleElements);
    }

    // As Eclipse's UnifiedSetTest, lines 56-78.
    @Override
    @Test
    public void with()
    {
        Verify.assertEqualsAndHashCode(
                UnifiedSet.newSetWith("1"),
                EclipseObjectConcurrentHashSet.newSet().with("1"));
        Verify.assertEqualsAndHashCode(
                UnifiedSet.newSetWith("1", "2"),
                EclipseObjectConcurrentHashSet.newSet().with("1", "2"));
        Verify.assertEqualsAndHashCode(
                UnifiedSet.newSetWith("1", "2", "3"),
                EclipseObjectConcurrentHashSet.newSet().with("1", "2", "3"));
        Verify.assertEqualsAndHashCode(
                UnifiedSet.newSetWith("1", "2", "3", "4"),
                EclipseObjectConcurrentHashSet.newSet().with("1", "2", "3", "4"));

        MutableSet<String> list = EclipseObjectConcurrentHashSet.<String>newSet().with("A")
                .withAll(Lists.fixedSize.of("1", "2"))
                .withAll(Lists.fixedSize.of())
                .withAll(Sets.fixedSize.of("3", "4"));
        Verify.assertEqualsAndHashCode(UnifiedSet.newSetWith("A", "1", "2", "3", "4"), list);
    }

    // As Eclipse's UnifiedSetTest, lines 80-87.
    @Test
    public void newSet_throws()
    {
        assertThrows(IllegalArgumentException.class, () -> new EclipseObjectConcurrentHashSet<Integer>(-1, 0.5f));
        assertThrows(IllegalArgumentException.class, () -> new EclipseObjectConcurrentHashSet<Integer>(1, -0.5f));
        assertThrows(IllegalArgumentException.class, () -> new EclipseObjectConcurrentHashSet<Integer>(1, 0.0f));
        assertThrows(IllegalArgumentException.class, () -> new EclipseObjectConcurrentHashSet<Integer>(1, 1.5f));
    }

    // As Eclipse's UnifiedSetTest, lines 89-94.
    @Test
    public void newSetWithIterable()
    {
        MutableSet<Integer> integers = EclipseObjectConcurrentHashSet.newSet(Interval.oneTo(3));
        assertEquals(UnifiedSet.newSetWith(1, 2, 3), integers);
    }

    // As Eclipse's UnifiedSetTest, lines 96-100, with the adapter in place of UnifiedSet.class.
    @Test
    public void unifiedSetProperSuperSetOfHashSet()
    {
        assertTrue(ClassComparer.isProperSupersetOfInstance(EclipseObjectConcurrentHashSet.class, HashSet.class));
    }

    // As Eclipse's UnifiedSetTest, lines 102-148.
    @Override
    @Test
    public void add()
    {
        super.add();

        // force rehashing at each step of adding a new colliding entry
        for (int i = 0; i < COLLISIONS.size(); i++)
        {
            EclipseObjectConcurrentHashSet<Integer> unifiedSet =
                    EclipseObjectConcurrentHashSet.<Integer>newSet(i, 0.75f).withAll(COLLISIONS.subList(0, i));
            if (i == 2)
            {
                unifiedSet.add(Integer.valueOf(1));
            }
            if (i == 4)
            {
                unifiedSet.add(Integer.valueOf(1));
                unifiedSet.add(Integer.valueOf(2));
            }
            Integer value = COLLISIONS.get(i);
            assertTrue(unifiedSet.add(value));
        }

        // Rehashing Case A: a bucket with only one entry and a low capacity forcing a rehash, where the triggering
        // element goes in the bucket
        // set up a chained bucket
        EclipseObjectConcurrentHashSet<Integer> caseA =
                EclipseObjectConcurrentHashSet.<Integer>newSet(2).with(COLLISION_1, COLLISION_2);
        // clear the bucket to one element
        caseA.remove(COLLISION_2);
        // increase the occupied count to the threshold
        caseA.add(Integer.valueOf(1));
        caseA.add(Integer.valueOf(2));

        // add the colliding value back and force the rehash
        assertTrue(caseA.add(COLLISION_2));

        // Rehashing Case B: a bucket with only one entry and a low capacity forcing a rehash, where the triggering
        // element is not in the chain
        // set up a chained bucket
        EclipseObjectConcurrentHashSet<Integer> caseB =
                EclipseObjectConcurrentHashSet.<Integer>newSet(2).with(COLLISION_1, COLLISION_2);
        // clear the bucket to one element
        caseB.remove(COLLISION_2);
        // increase the occupied count to the threshold
        caseB.add(Integer.valueOf(1));
        caseB.add(Integer.valueOf(2));

        // add a new value and force the rehash
        assertTrue(caseB.add(3));
    }

    // As Eclipse's UnifiedSetTest, lines 150-163.
    @Override
    @Test
    public void addAllIterable()
    {
        super.addAllIterable();

        // test adding a fully populated chained bucket
        MutableSet<Integer> expected = UnifiedSet.newSetWith(
                COLLISION_1, COLLISION_2, COLLISION_3, COLLISION_4, COLLISION_5, COLLISION_6, COLLISION_7);
        assertTrue(EclipseObjectConcurrentHashSet.<Integer>newSet().addAllIterable(expected));

        // add an odd-sized collection to a set with a small max to ensure that its capacity is maintained after the
        // operation.
        EclipseObjectConcurrentHashSet<Integer> tiny = EclipseObjectConcurrentHashSet.newSet(0);
        assertTrue(tiny.addAllIterable(FastList.newListWith(COLLISION_1)));
    }

    // As Eclipse's UnifiedSetTest, lines 165-189.
    @Test
    public void get()
    {
        EclipseObjectConcurrentHashSet<Integer> set =
                EclipseObjectConcurrentHashSet.<Integer>newSet(SIZE).withAll(COLLISIONS);
        set.removeAll(COLLISIONS);
        for (Integer integer : COLLISIONS)
        {
            assertNull(set.get(integer));
            assertNull(set.get(null));
            set.add(integer);
            //noinspection UnnecessaryBoxing,CachedNumberConstructorCall,BoxingBoxedValue
            assertSame(integer, set.get(new Integer(integer)));
        }
        assertEquals(COLLISIONS.toSet(), set);

        // the pool interface supports getting null keys
        EclipseObjectConcurrentHashSet<Integer> chainedWithNull =
                EclipseObjectConcurrentHashSet.newSetWith(null, COLLISION_1);
        Verify.assertContains(null, chainedWithNull);
        assertNull(chainedWithNull.get(null));

        // getting a non-existent from a chain with one slot should short-circuit to return null
        EclipseObjectConcurrentHashSet<Integer> chainedWithOneSlot =
                EclipseObjectConcurrentHashSet.newSetWith(COLLISION_1, COLLISION_2);
        chainedWithOneSlot.remove(COLLISION_2);
        assertNull(chainedWithOneSlot.get(COLLISION_2));
    }

    // As Eclipse's UnifiedSetTest, lines 191-246.
    @Test
    public void put()
    {
        int size = MORE_COLLISIONS.size();
        for (int i = 1; i <= size; i++)
        {
            Pool<Integer> unifiedSet =
                    EclipseObjectConcurrentHashSet.<Integer>newSet(1).withAll(MORE_COLLISIONS.subList(0, i - 1));
            Integer newValue = MORE_COLLISIONS.get(i - 1);

            assertSame(newValue, unifiedSet.put(newValue));
            //noinspection UnnecessaryBoxing,CachedNumberConstructorCall,BoxingBoxedValue
            assertSame(newValue, unifiedSet.put(new Integer(newValue)));
        }

        // assert that all redundant puts into each position of chain bucket return the original element added
        Pool<Integer> set = EclipseObjectConcurrentHashSet.<Integer>newSet(4)
                .with(COLLISION_1, COLLISION_2, COLLISION_3, COLLISION_4);
        for (int i = 0; i < set.size(); i++)
        {
            Integer value = COLLISIONS.get(i);
            assertSame(value, set.put(value));
        }

        // force rehashing at each step of putting a new colliding entry
        for (int i = 0; i < COLLISIONS.size(); i++)
        {
            Pool<Integer> pool = EclipseObjectConcurrentHashSet.<Integer>newSet(i).withAll(COLLISIONS.subList(0, i));
            if (i == 2)
            {
                pool.put(Integer.valueOf(1));
            }
            if (i == 4)
            {
                pool.put(Integer.valueOf(1));
                pool.put(Integer.valueOf(2));
            }
            Integer value = COLLISIONS.get(i);
            assertSame(value, pool.put(value));
        }

        // cover one case not covered in the above: a bucket with only one entry and a low capacity forcing a rehash
        // set up a chained bucket
        Pool<Integer> pool = EclipseObjectConcurrentHashSet.<Integer>newSet(2).with(COLLISION_1, COLLISION_2);
        // clear the bucket to one element
        pool.removeFromPool(COLLISION_2);
        // increase the occupied count to the threshold
        pool.put(Integer.valueOf(1));
        pool.put(Integer.valueOf(2));

        // put the colliding value back and force the rehash
        assertSame(COLLISION_2, pool.put(COLLISION_2));

        // put chained items into a pool without causing a rehash
        Pool<Integer> olympicPool = EclipseObjectConcurrentHashSet.newSet();
        assertSame(COLLISION_1, olympicPool.put(COLLISION_1));
        assertSame(COLLISION_2, olympicPool.put(COLLISION_2));
    }

    // As Eclipse's UnifiedSetTest, lines 248-283.
    @Test
    public void removeFromPool()
    {
        Pool<Integer> unifiedSet = EclipseObjectConcurrentHashSet.<Integer>newSet(8).withAll(COLLISIONS);
        COLLISIONS.reverseForEach(each -> {
            assertNull(unifiedSet.removeFromPool(null));
            assertSame(each, unifiedSet.removeFromPool(each));
            assertNull(unifiedSet.removeFromPool(each));
            assertNull(unifiedSet.removeFromPool(null));
            assertNull(unifiedSet.removeFromPool(COLLISION_10));
        });

        assertEquals(UnifiedSet.<Integer>newSet(), unifiedSet);

        COLLISIONS.forEach(Procedures.cast(each -> {
            Pool<Integer> unifiedSet2 = EclipseObjectConcurrentHashSet.<Integer>newSet(8).withAll(COLLISIONS);

            assertNull(unifiedSet2.removeFromPool(null));
            assertSame(each, unifiedSet2.removeFromPool(each));
            assertNull(unifiedSet2.removeFromPool(each));
            assertNull(unifiedSet2.removeFromPool(null));
            assertNull(unifiedSet2.removeFromPool(COLLISION_10));
        }));

        // search a chain for a non-existent element
        Pool<Integer> chain =
                EclipseObjectConcurrentHashSet.newSetWith(COLLISION_1, COLLISION_2, COLLISION_3, COLLISION_4);
        assertNull(chain.removeFromPool(COLLISION_5));

        // search a deep chain for a non-existent element
        Pool<Integer> deepChain = EclipseObjectConcurrentHashSet.newSetWith(
                COLLISION_1, COLLISION_2, COLLISION_3, COLLISION_4, COLLISION_5, COLLISION_6, COLLISION_7);
        assertNull(deepChain.removeFromPool(COLLISION_8));

        // search for a non-existent element
        Pool<Integer> empty = EclipseObjectConcurrentHashSet.newSetWith(COLLISION_1);
        assertNull(empty.removeFromPool(COLLISION_2));
    }

    // As Eclipse's UnifiedSetTest, lines 285-303.
    @Test
    public void serialization()
    {
        int size = COLLISIONS.size();
        for (int i = 1; i < size; i++)
        {
            MutableSet<Integer> set =
                    EclipseObjectConcurrentHashSet.<Integer>newSet(SIZE).withAll(COLLISIONS.subList(0, i));
            Verify.assertPostSerializedEqualsAndHashCode(set);

            set.add(null);
            Verify.assertPostSerializedEqualsAndHashCode(set);
        }

        EclipseObjectConcurrentHashSet<Integer> nullBucketZero =
                EclipseObjectConcurrentHashSet.newSetWith(null, COLLISION_1, COLLISION_2);
        Verify.assertPostSerializedEqualsAndHashCode(nullBucketZero);

        EclipseObjectConcurrentHashSet<Integer> simpleSetWithNull =
                EclipseObjectConcurrentHashSet.newSetWith(null, 1, 2);
        Verify.assertPostSerializedEqualsAndHashCode(simpleSetWithNull);
    }

    // As Eclipse's UnifiedSetTest, lines 305-331.
    @Test
    public void null_behavior()
    {
        EclipseObjectConcurrentHashSet<Integer> unifiedSet =
                EclipseObjectConcurrentHashSet.<Integer>newSet(10).withAll(MORE_COLLISIONS);
        MORE_COLLISIONS.clone().reverseForEach(each -> {
            assertTrue(unifiedSet.add(null));
            assertFalse(unifiedSet.add(null));
            Verify.assertContains(null, unifiedSet);
            Verify.assertPostSerializedEqualsAndHashCode(unifiedSet);

            assertTrue(unifiedSet.remove(null));
            assertFalse(unifiedSet.remove(null));
            Verify.assertNotContains(null, unifiedSet);

            Verify.assertPostSerializedEqualsAndHashCode(unifiedSet);

            assertNull(unifiedSet.put(null));
            assertNull(unifiedSet.put(null));
            assertNull(unifiedSet.removeFromPool(null));
            assertNull(unifiedSet.removeFromPool(null));

            Verify.assertContains(each, unifiedSet);
            assertTrue(unifiedSet.remove(each));
            assertFalse(unifiedSet.remove(each));
            Verify.assertNotContains(each, unifiedSet);
        });
    }

    // As Eclipse's UnifiedSetTest, lines 333-347. In the four pairs of Verify.assertEqualsAndHashCode the second
    // argument is the adapter and the first stays a UnifiedSet, as in with().
    @Override
    @Test
    public void equalsAndHashCode()
    {
        super.equalsAndHashCode();

        EclipseObjectConcurrentHashSet<Integer> singleCollisionBucket =
                EclipseObjectConcurrentHashSet.newSetWith(COLLISION_1, COLLISION_2);
        singleCollisionBucket.remove(COLLISION_2);
        assertEquals(singleCollisionBucket, UnifiedSet.newSetWith(COLLISION_1));

        Verify.assertEqualsAndHashCode(
                UnifiedSet.newSetWith(null, COLLISION_1, COLLISION_2, COLLISION_3),
                EclipseObjectConcurrentHashSet.newSetWith(null, COLLISION_1, COLLISION_2, COLLISION_3));
        Verify.assertEqualsAndHashCode(
                UnifiedSet.newSetWith(COLLISION_1, null, COLLISION_2, COLLISION_3),
                EclipseObjectConcurrentHashSet.newSetWith(COLLISION_1, null, COLLISION_2, COLLISION_3));
        Verify.assertEqualsAndHashCode(
                UnifiedSet.newSetWith(COLLISION_1, COLLISION_2, null, COLLISION_3),
                EclipseObjectConcurrentHashSet.newSetWith(COLLISION_1, COLLISION_2, null, COLLISION_3));
        Verify.assertEqualsAndHashCode(
                UnifiedSet.newSetWith(COLLISION_1, COLLISION_2, COLLISION_3, null),
                EclipseObjectConcurrentHashSet.newSetWith(COLLISION_1, COLLISION_2, COLLISION_3, null));
    }

    // As Eclipse's UnifiedSetTest, lines 349-353.
    @Test
    public void constructor_from_UnifiedSet()
    {
        Verify.assertEqualsAndHashCode(
                new HashSet<>(MORE_COLLISIONS),
                EclipseObjectConcurrentHashSet.newSet(MORE_COLLISIONS));
    }

    // As Eclipse's UnifiedSetTest, lines 355-361.
    @Test
    public void copyConstructor()
    {
        // test copying a chained bucket
        MutableSet<Integer> set = UnifiedSet.newSetWith(
                COLLISION_1, COLLISION_2, COLLISION_3, COLLISION_4, COLLISION_5, COLLISION_6, COLLISION_7);
        Verify.assertEqualsAndHashCode(set, EclipseObjectConcurrentHashSet.newSet(set));
    }

    // As Eclipse's UnifiedSetTest, lines 458-484.
    @Override
    @Test
    public void toArray()
    {
        super.toArray();

        int size = COLLISIONS.size();
        for (int i = 1; i < size; i++)
        {
            MutableSet<Integer> set =
                    EclipseObjectConcurrentHashSet.<Integer>newSet(SIZE).withAll(COLLISIONS.subList(0, i));
            Object[] objects = set.toArray();
            assertEquals(set, UnifiedSet.newSetWith(objects));
        }

        MutableSet<Integer> deepChain = EclipseObjectConcurrentHashSet.newSetWith(
                COLLISION_1, COLLISION_2, COLLISION_3, COLLISION_4, COLLISION_5, COLLISION_6);
        assertArrayEquals(
                new Integer[]{COLLISION_1, COLLISION_2, COLLISION_3, COLLISION_4, COLLISION_5, COLLISION_6},
                deepChain.toArray());

        MutableSet<Integer> minimumChain = EclipseObjectConcurrentHashSet.newSetWith(COLLISION_1, COLLISION_2);
        minimumChain.remove(COLLISION_2);
        assertArrayEquals(new Integer[]{COLLISION_1}, minimumChain.toArray());

        MutableSet<Integer> set =
                EclipseObjectConcurrentHashSet.newSetWith(COLLISION_1, COLLISION_2, COLLISION_3, COLLISION_4);
        Integer[] target = {
                Integer.valueOf(1), Integer.valueOf(1), Integer.valueOf(1),
                Integer.valueOf(1), Integer.valueOf(1), Integer.valueOf(1)};
        Integer[] actual = set.toArray(target);
        ArrayIterate.sort(actual, actual.length, Comparators.safeNullsHigh(Integer::compareTo));
        assertArrayEquals(new Integer[]{COLLISION_1, 1, COLLISION_2, COLLISION_3, COLLISION_4, null}, actual);
    }

    // As Eclipse's UnifiedSetTest, lines 486-535.
    @Test
    public void iterator_remove()
    {
        int size = MORE_COLLISIONS.size();
        for (int i = 0; i < size; i++)
        {
            MutableSet<Integer> actual =
                    EclipseObjectConcurrentHashSet.<Integer>newSet(SIZE).withAll(MORE_COLLISIONS);
            Iterator<Integer> iterator = actual.iterator();
            for (int j = 0; j <= i; j++)
            {
                assertTrue(iterator.hasNext());
                iterator.next();
            }
            iterator.remove();

            MutableSet<Integer> expected = UnifiedSet.newSet(MORE_COLLISIONS);
            expected.remove(MORE_COLLISIONS.get(i));
            assertEquals(expected, actual);
        }

        // remove the last element from within a 2-level long chain that is fully populated
        MutableSet<Integer> set = EclipseObjectConcurrentHashSet.newSetWith(
                COLLISION_1, COLLISION_2, COLLISION_3, COLLISION_4, COLLISION_5, COLLISION_6, COLLISION_7);
        Iterator<Integer> iterator1 = set.iterator();
        for (int i = 0; i < 7; i++)
        {
            iterator1.next();
        }
        iterator1.remove();
        assertEquals(
                UnifiedSet.newSetWith(COLLISION_1, COLLISION_2, COLLISION_3, COLLISION_4, COLLISION_5, COLLISION_6),
                set);

        // remove the second-to-last element from a 2-level long chain that that has one empty slot
        Iterator<Integer> iterator2 = set.iterator();
        for (int i = 0; i < 6; i++)
        {
            iterator2.next();
        }
        iterator2.remove();
        assertEquals(UnifiedSet.newSetWith(COLLISION_1, COLLISION_2, COLLISION_3, COLLISION_4, COLLISION_5), set);

        //Testing removing the last element in a fully populated chained bucket
        MutableSet<Integer> set2 = this.newWith(COLLISION_1, COLLISION_2, COLLISION_3, COLLISION_4);
        Iterator<Integer> iterator3 = set2.iterator();
        for (int i = 0; i < 3; ++i)
        {
            iterator3.next();
        }
        iterator3.next();
        iterator3.remove();
        Verify.assertSetsEqual(UnifiedSet.newSetWith(COLLISION_1, COLLISION_2, COLLISION_3), set2);
    }

    // As Eclipse's UnifiedSetTest, lines 537-559.
    @Test
    public void setKeyPreservation()
    {
        Key key = new Key("key");

        Key duplicateKey1 = new Key("key");
        MutableSet<Key> set1 = EclipseObjectConcurrentHashSet.<Key>newSet().with(key, duplicateKey1);
        Verify.assertSize(1, set1);
        Verify.assertContains(key, set1);
        assertSame(key, set1.getFirst());

        Key duplicateKey2 = new Key("key");
        MutableSet<Key> set2 = EclipseObjectConcurrentHashSet.<Key>newSet().with(key, duplicateKey1, duplicateKey2);
        Verify.assertSize(1, set2);
        Verify.assertContains(key, set2);
        assertSame(key, set2.getFirst());

        Key duplicateKey3 = new Key("key");
        MutableSet<Key> set3 =
                EclipseObjectConcurrentHashSet.<Key>newSet().with(key, new Key("not a dupe"), duplicateKey3);
        Verify.assertSize(2, set3);
        Verify.assertContainsAll(set3, key, new Key("not a dupe"));
        assertSame(key, set3.detect(key::equals));
    }

    // As Eclipse's UnifiedSetTest, lines 561-568.
    @Test
    public void withSameIfNotModified()
    {
        EclipseObjectConcurrentHashSet<Integer> integers = EclipseObjectConcurrentHashSet.newSet();
        assertEquals(UnifiedSet.newSetWith(1, 2), integers.with(1, 2));
        assertEquals(UnifiedSet.newSetWith(1, 2, 3, 4), integers.with(2, 3, 4));
        assertSame(integers, integers.with(5, 6, 7));
    }

    // As Eclipse's UnifiedSetTest, lines 570-579.
    @Override
    @Test
    public void retainAll()
    {
        super.retainAll();

        MutableSet<Object> setWithNull = this.newWith((Object) null);
        assertFalse(setWithNull.retainAll(FastList.newListWith((Object) null)));
        assertEquals(UnifiedSet.newSetWith((Object) null), setWithNull);
    }

    // As Eclipse's UnifiedSetTest, lines 581-585.
    @Test
    public void asParallelNullExecutorService()
    {
        assertThrows(
                NullPointerException.class,
                () -> this.newWith(1, 2, 3, 4, 5, 6, 7, 8, 9, 10).asParallel(null, 2));
    }

    // As Eclipse's UnifiedSetTest, lines 587-591.
    @Test
    public void asParallelLessThanOneBatchSize()
    {
        assertThrows(
                IllegalArgumentException.class,
                () -> this.newWith(1, 2, 3, 4, 5, 6, 7, 8, 9, 10).asParallel(Executors.newFixedThreadPool(10), 0));
    }

    // As Eclipse's UnifiedSetTest, lines 593-605.
    @Override
    @Test
    public void getFirst()
    {
        super.getFirst();

        int size = MORE_COLLISIONS.size();
        for (int i = 1; i <= size - 1; i++)
        {
            MutableSet<Integer> unifiedSet =
                    EclipseObjectConcurrentHashSet.<Integer>newSet(1).withAll(MORE_COLLISIONS.subList(0, i));
            assertSame(MORE_COLLISIONS.get(0), unifiedSet.getFirst());
        }
    }

    // As Eclipse's UnifiedSetTest, lines 607-623.
    @Override
    @Test
    public void getLast()
    {
        super.getLast();

        int size = MORE_COLLISIONS.size();
        for (int i = 1; i <= size - 1; i++)
        {
            MutableSet<Integer> unifiedSet =
                    EclipseObjectConcurrentHashSet.<Integer>newSet(1).withAll(MORE_COLLISIONS.subList(0, i));
            assertSame(MORE_COLLISIONS.get(i - 1), unifiedSet.getLast());
        }

        MutableSet<Integer> chainedWithOneSlot = EclipseObjectConcurrentHashSet.newSetWith(COLLISION_1, COLLISION_2);
        chainedWithOneSlot.remove(COLLISION_2);
        assertSame(COLLISION_1, chainedWithOneSlot.getLast());
    }
}
