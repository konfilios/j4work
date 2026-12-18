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

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicInteger;

import org.eclipse.collections.api.BooleanIterable;
import org.eclipse.collections.api.ByteIterable;
import org.eclipse.collections.api.CharIterable;
import org.eclipse.collections.api.DoubleIterable;
import org.eclipse.collections.api.FloatIterable;
import org.eclipse.collections.api.IntIterable;
import org.eclipse.collections.api.LongIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.ShortIterable;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.block.function.Function0;
import org.eclipse.collections.api.block.function.Function2;
import org.eclipse.collections.api.block.procedure.Procedure2;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.bag.sorted.MutableSortedBag;
import org.eclipse.collections.impl.bag.sorted.mutable.TreeBag;
import org.eclipse.collections.api.map.MapIterable;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.api.map.primitive.IntLongMap;
import org.eclipse.collections.api.map.sorted.MutableSortedMap;
import org.eclipse.collections.api.multimap.Multimap;
import org.eclipse.collections.api.partition.PartitionIterable;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.sorted.MutableSortedSet;
import org.eclipse.collections.api.tuple.Pair;
import org.eclipse.collections.api.tuple.primitive.IntLongPair;
import org.eclipse.collections.impl.bag.mutable.HashBag;
import org.eclipse.collections.impl.bag.mutable.primitive.BooleanHashBag;
import org.eclipse.collections.impl.bag.mutable.primitive.ByteHashBag;
import org.eclipse.collections.impl.bag.mutable.primitive.CharHashBag;
import org.eclipse.collections.impl.bag.mutable.primitive.DoubleHashBag;
import org.eclipse.collections.impl.bag.mutable.primitive.FloatHashBag;
import org.eclipse.collections.impl.bag.mutable.primitive.IntHashBag;
import org.eclipse.collections.impl.bag.mutable.primitive.LongHashBag;
import org.eclipse.collections.impl.bag.mutable.primitive.ShortHashBag;
import org.eclipse.collections.impl.block.factory.Comparators;
import org.eclipse.collections.impl.block.factory.Functions0;
import org.eclipse.collections.impl.block.factory.Predicates;
import org.eclipse.collections.impl.block.factory.Predicates2;
import org.eclipse.collections.impl.block.procedure.CollectionAddProcedure;
import org.eclipse.collections.impl.factory.Bags;
import org.eclipse.collections.impl.factory.Lists;
import org.eclipse.collections.impl.list.Interval;
import org.eclipse.collections.impl.list.mutable.FastList;
import org.eclipse.collections.impl.map.mutable.UnifiedMap;
import org.eclipse.collections.impl.map.sorted.mutable.TreeSortedMap;
import org.eclipse.collections.impl.set.mutable.UnifiedSet;
import org.eclipse.collections.impl.set.sorted.mutable.TreeSortedSet;
import org.eclipse.collections.impl.test.Verify;
import org.eclipse.collections.impl.tuple.Tuples;
import org.eclipse.collections.impl.tuple.primitive.PrimitiveTuples;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Abstract JUnit test for {@link IntLongMap#keyValuesView()}.
 * This file was automatically generated from template file abstractPrimitivePrimitiveMapKeyValuesViewTestCase.stg.
 */
public abstract class AbstractIntLongMapKeyValuesViewTestCase
{
    public abstract IntLongMap newWithKeysValues(int key1, long value1, int key2, long value2, int key3, long value3);

    public abstract IntLongMap newWithKeysValues(int key1, long value1, int key2, long value2);

    public abstract IntLongMap newWithKeysValues(int key1, long value1);

    public abstract IntLongMap newEmpty();

    public RichIterable<IntLongPair> newWith()
    {
        return this.newEmpty().keyValuesView();
    }

    public RichIterable<IntLongPair> newWith(int key1, long value1)
    {
        return this.newWithKeysValues(key1, value1).keyValuesView();
    }

    public RichIterable<IntLongPair> newWith(int key1, long value1, int key2, long value2)
    {
        return this.newWithKeysValues(key1, value1, key2, value2).keyValuesView();
    }

    public RichIterable<IntLongPair> newWith(int key1, long value1, int key2, long value2, int key3, long value3)
    {
        return this.newWithKeysValues(key1, value1, key2, value2, key3, value3).keyValuesView();
    }

    @Test
    public void containsAllIterable()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L, 3, 4L);
        assertTrue(collection.containsAllIterable(FastList.newListWith(PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(2, 3L))));
        assertFalse(collection.containsAllIterable(FastList.newListWith(PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(1, 5L))));
    }

    @Test
    public void containsAllArray()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L, 3, 4L);
        assertTrue(collection.containsAllArguments(PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(2, 3L)));
        assertFalse(collection.containsAllArguments(PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(1, 5L)));
    }

    @Test
    public void forEach()
    {
        MutableList<IntLongPair> result = Lists.mutable.of();
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L, 3, 4L);
        collection.forEach(CollectionAddProcedure.on(result));
        Verify.assertSize(3, result);
        Verify.assertContainsAll(result, PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(2, 3L), PrimitiveTuples.pair(3, 4L));

        MutableList<IntLongPair> result2 = Lists.mutable.of();
        RichIterable<IntLongPair> collection2 = this.newWith(0, 2L, 2, 3L, 3, 4L);
        collection2.forEach(CollectionAddProcedure.on(result2));
        Verify.assertSize(3, result2);
        Verify.assertContainsAll(result2, PrimitiveTuples.pair(0, 2L), PrimitiveTuples.pair(2, 3L), PrimitiveTuples.pair(3, 4L));
    }

    @Test
    public void forEachWith()
    {
        MutableBag<IntLongPair> result = Bags.mutable.of();
        MutableBag<Integer> result2 = Bags.mutable.of();
        RichIterable<IntLongPair> collection = this.newWith(1, 0L, 2, 3L, 3, 4L);
        collection.forEachWith((IntLongPair argument1, Integer argument2) ->
        {
            result.add(argument1);
            result2.add(argument2);
        }, 0);

        assertEquals(Bags.immutable.of(PrimitiveTuples.pair(1, 0L), PrimitiveTuples.pair(2, 3L), PrimitiveTuples.pair(3, 4L)), result);
        assertEquals(Bags.immutable.of(0, 0, 0), result2);

        MutableBag<IntLongPair> result3 = Bags.mutable.of();
        MutableBag<Integer> result4 = Bags.mutable.of();
        RichIterable<IntLongPair> collection2 = this.newWith(2, 5L, 6, 3L, 3, 4L);
        collection2.forEachWith((IntLongPair argument1, Integer argument2) ->
        {
            result3.add(argument1);
            result4.add(argument2);
        }, 0);

        assertEquals(Bags.immutable.of(PrimitiveTuples.pair(2, 5L), PrimitiveTuples.pair(6, 3L), PrimitiveTuples.pair(3, 4L)), result3);
        assertEquals(Bags.immutable.of(0, 0, 0), result4);
    }

    @Test
    public void forEachWithIndex()
    {
        MutableBag<IntLongPair> elements = Bags.mutable.of();
        MutableBag<Integer> indexes = Bags.mutable.of();
        RichIterable<IntLongPair> collection = this.newWith(2, 2L, 6, 3L, 3, 4L);
        collection.forEachWithIndex((IntLongPair object, int index) ->
        {
            elements.add(object);
            indexes.add(index);
        });
        assertEquals(Bags.mutable.of(PrimitiveTuples.pair(2, 2L), PrimitiveTuples.pair(6, 3L), PrimitiveTuples.pair(3, 4L)), elements);
        assertEquals(Bags.mutable.of(0, 1, 2), indexes);

        MutableBag<IntLongPair> elements2 = Bags.mutable.of();
        MutableBag<Integer> indexes2 = Bags.mutable.of();
        RichIterable<IntLongPair> collection2 = this.newWith(0, 1L, 2, 3L, 3, 4L);
        collection2.forEachWithIndex((IntLongPair object, int index) ->
        {
            elements2.add(object);
            indexes2.add(index);
        });
        assertEquals(Bags.mutable.of(PrimitiveTuples.pair(0, 1L), PrimitiveTuples.pair(2, 3L), PrimitiveTuples.pair(3, 4L)), elements2);
        assertEquals(Bags.mutable.of(0, 1, 2), indexes2);
    }

    @Test
    public void select()
    {
        MutableList<IntLongPair> result = this.newWith(1, 2L, 2, 3L, 3, 4L).select(PrimitiveTuples.pair(2, 3L)::equals).toList();
        Verify.assertContains(PrimitiveTuples.pair(2, 3L), result);
        Verify.assertNotContains(PrimitiveTuples.pair(1, 2L), result);
        Verify.assertNotContains(PrimitiveTuples.pair(3, 4L), result);
    }

    @Test
    public void selectWith()
    {
        MutableList<IntLongPair> result = this.newWith(1, 2L, 2, 3L, 3, 4L).selectWith(Object::equals, PrimitiveTuples.pair(2, 3L)).toList();
        Verify.assertContains(PrimitiveTuples.pair(2, 3L), result);
        Verify.assertNotContains(PrimitiveTuples.pair(1, 2L), result);
        Verify.assertNotContains(PrimitiveTuples.pair(3, 4L), result);
    }

    @Test
    public void selectWith_target()
    {
        HashBag<IntLongPair> result = this.newWith(1, 2L, 2, 3L, 3, 4L).selectWith(Predicates2.notEqual(), PrimitiveTuples.pair(2, 3L), HashBag.<IntLongPair>newBag());
        assertEquals(Bags.immutable.of(PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(3, 4L)), result);
    }

    @Test
    public void reject()
    {
        MutableList<IntLongPair> result = this.newWith(1, 2L, 2, 3L, 3, 4L).reject(Predicates.notEqual(PrimitiveTuples.pair(2, 3L))).toList();
        Verify.assertContains(PrimitiveTuples.pair(2, 3L), result);
        Verify.assertNotContains(PrimitiveTuples.pair(1, 2L), result);
        Verify.assertNotContains(PrimitiveTuples.pair(3, 4L), result);
    }

    @Test
    public void rejectWith()
    {
        MutableList<IntLongPair> result = this.newWith(1, 2L, 2, 3L, 3, 4L).rejectWith(Predicates2.notEqual(), PrimitiveTuples.pair(2, 3L)).toList();
        Verify.assertContains(PrimitiveTuples.pair(2, 3L), result);
        Verify.assertNotContains(PrimitiveTuples.pair(1, 2L), result);
        Verify.assertNotContains(PrimitiveTuples.pair(3, 4L), result);
    }

    @Test
    public void rejectWith_target()
    {
        HashBag<IntLongPair> result = this.newWith(1, 2L, 2, 3L, 3, 4L).rejectWith(Object::equals, PrimitiveTuples.pair(2, 3L), HashBag.<IntLongPair>newBag());
        assertEquals(Bags.immutable.of(PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(3, 4L)), result);
    }

    @Test
    public void selectInstancesOf()
    {
        RichIterable<IntLongPair> pairs = this.newWith(1, 2L, 2, 3L, 3, 4L);
        Verify.assertIterableEmpty(pairs.selectInstancesOf(Integer.class));
        Verify.assertContainsAll(pairs.selectInstancesOf(IntLongPair.class), PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(3, 4L), PrimitiveTuples.pair(2, 3L));
    }

    @Test
    public void collect()
    {
        RichIterable<Integer> result1 =
                this.newWith(1, 2L, 2, 3L, 3, 4L).collect((IntLongPair object) -> (int) object.getOne());
        assertEquals(Bags.immutable.of(1, 2, 3), result1.toBag());
        RichIterable<Long> result2 =
                this.newWith(1, 2L, 2, 3L, 3, 4L).collect((IntLongPair object) -> (long) object.getTwo());
        assertEquals(Bags.immutable.of(2L, 3L, 4L), result2.toBag());
    }

    @Test
    public void collectBoolean()
    {
        BooleanIterable result = this.newWith(1, 2L, 2, 3L, 3, 4L).collectBoolean((IntLongPair each) -> (each.getOne() % 2) == 0);
        assertEquals(BooleanHashBag.newBagWith(true, false, false), result.toBag());
    }

    @Test
    public void collectByte()
    {
        ByteIterable result = this.newWith(1, 2L, 2, 3L, 3, 4L).collectByte((IntLongPair anObject) -> (byte) anObject.getOne());
        assertEquals(ByteHashBag.newBagWith((byte) 1, (byte) 2, (byte) 3), result.toBag());
    }

    @Test
    public void collectChar()
    {
        CharIterable result = this.newWith(1, 2L, 2, 3L, 3, 4L).collectChar((IntLongPair anObject) -> (char) anObject.getOne());
        assertEquals(CharHashBag.newBagWith((char) 1, (char) 2, (char) 3), result.toBag());
    }

    @Test
    public void collectDouble()
    {
        DoubleIterable result = this.newWith(1, 2L, 2, 3L, 3, 4L).collectDouble((IntLongPair anObject) -> (double) anObject.getOne());
        assertEquals(DoubleHashBag.newBagWith(1.0, 2.0, 3.0), result.toBag());
    }

    @Test
    public void collectFloat()
    {
        FloatIterable result = this.newWith(1, 2L, 2, 3L, 3, 4L).collectFloat((IntLongPair anObject) -> (float) anObject.getOne());
        assertEquals(FloatHashBag.newBagWith(1.0f, 2.0f, 3.0f), result.toBag());
    }

    @Test
    public void collectInt()
    {
        IntIterable result = this.newWith(1, 2L, 2, 3L, 3, 4L).collectInt((IntLongPair anObject) -> (int) anObject.getOne());
        assertEquals(IntHashBag.newBagWith(1, 2, 3), result.toBag());
    }

    @Test
    public void collectLong()
    {
        LongIterable result = this.newWith(1, 2L, 2, 3L, 3, 4L).collectLong((IntLongPair anObject) -> (long) anObject.getOne());
        assertEquals(LongHashBag.newBagWith(1L, 2L, 3L), result.toBag());
    }

    @Test
    public void collectShort()
    {
        ShortIterable result = this.newWith(1, 2L, 2, 3L, 3, 4L).collectShort((IntLongPair anObject) -> (short) anObject.getOne());
        assertEquals(ShortHashBag.newBagWith((short) 1, (short) 2, (short) 3), result.toBag());
    }

    @Test
    public void flatCollect()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L, 3, 4L);
        Function<IntLongPair, MutableList<String>> function = (IntLongPair object) -> FastList.newListWith(String.valueOf(object));

        Verify.assertListsEqual(
                FastList.newListWith("1:2", "2:3", "3:4"),
                collection.flatCollect(function).toSortedList());

        Verify.assertSetsEqual(
                UnifiedSet.newSetWith("1:2", "2:3", "3:4"),
                collection.flatCollect(function, UnifiedSet.<String>newSet()));
    }

    @Test
    public void detect()
    {
        assertEquals(PrimitiveTuples.pair(2, 3L), this.newWith(1, 2L, 2, 3L, 3, 4L).detect(PrimitiveTuples.pair(2, 3L)::equals));
        assertNull(this.newWith(1, 2L, 2, 3L, 3, 4L).detect(PrimitiveTuples.pair(2, 4L)::equals));
    }

    @Test
    public void min_empty_throws()
    {
        assertThrows(NoSuchElementException.class, () -> this.newWith().min(Comparators.naturalOrder()));
    }

    @Test
    public void max_empty_throws()
    {
        assertThrows(NoSuchElementException.class, () -> this.newWith().max(Comparators.naturalOrder()));
    }

    @Test
    public void min()
    {
        assertEquals(PrimitiveTuples.pair(1, 2L), this.newWith(1, 2L, 2, 3L, 3, 4L).min(Comparators.naturalOrder()));
    }

    @Test
    public void max()
    {
        assertEquals(PrimitiveTuples.pair(3, 4L), this.newWith(1, 2L, 2, 3L, 3, 4L).max(Comparators.naturalOrder()));
    }

    @Test
    public void min_without_comparator()
    {
        assertEquals(PrimitiveTuples.pair(1, 2L), this.newWith(1, 2L, 2, 3L, 3, 4L).min(Comparators.naturalOrder()));
    }

    @Test
    public void max_without_comparator()
    {
        assertEquals(PrimitiveTuples.pair(3, 4L), this.newWith(1, 2L, 2, 3L, 3, 4L).max(Comparators.naturalOrder()));
    }

    @Test
    public void minBy()
    {
        assertEquals(PrimitiveTuples.pair(2, 3L), this.newWith(1, 2L, 2, 3L, 3, 4L).minBy((IntLongPair object) -> (int) object.getOne() & 1));
    }

    @Test
    public void maxBy()
    {
        assertEquals(PrimitiveTuples.pair(1, 2L), this.newWith(1, 2L, 2, 3L, 4, 5L).maxBy((IntLongPair object) -> (int) object.getOne() & 1));
    }

    @Test
    public void detectWith()
    {
        assertEquals(PrimitiveTuples.pair(2, 3L), this.newWith(1, 2L, 2, 3L, 3, 4L).detectWith(Object::equals, PrimitiveTuples.pair(2, 3L)));
        assertNull(this.newWith(1, 2L, 2, 3L, 3, 4L).detectWith(Object::equals, PrimitiveTuples.pair(2, 4L)));
    }

    @Test
    public void detectIfNone()
    {
        Function0<IntLongPair> function = Functions0.value(PrimitiveTuples.pair(5, 6L));
        assertEquals(PrimitiveTuples.pair(2, 3L), this.newWith(1, 2L, 2, 3L, 3, 4L).detectIfNone(PrimitiveTuples.pair(2, 3L)::equals, function));
        assertEquals(PrimitiveTuples.pair(5, 6L), this.newWith(1, 2L, 2, 3L, 3, 4L).detectIfNone(PrimitiveTuples.pair(2, 4L)::equals, function));
    }

    @Test
    public void detectWithIfNoneBlock()
    {
        Function0<IntLongPair> function = Functions0.value(PrimitiveTuples.pair(5, 6L));
        assertEquals(
                PrimitiveTuples.pair(2, 3L),
                this.newWith(1, 2L, 2, 3L, 3, 4L).detectWithIfNone(
                        Object::equals,
                        PrimitiveTuples.pair(2, 3L),
                        function));
        assertEquals(
                PrimitiveTuples.pair(5, 6L),
                this.newWith(1, 2L, 2, 3L, 3, 4L).detectWithIfNone(
                        Object::equals,
                        PrimitiveTuples.pair(2, 4L),
                        function));
    }

    @Test
    public void allSatisfy()
    {
        assertTrue(this.newWith(1, 2L, 2, 3L, 3, 4L).allSatisfy(IntLongPair.class::isInstance));
        assertFalse(this.newWith(1, 2L, 2, 3L, 3, 4L).allSatisfy(PrimitiveTuples.pair(2, 3L)::equals));
    }

    @Test
    public void allSatisfyWith()
    {
        assertTrue(this.newWith(1, 2L, 2, 3L, 3, 4L).allSatisfyWith(Predicates2.instanceOf(), IntLongPair.class));
        assertFalse(this.newWith(1, 2L, 2, 3L, 3, 4L).allSatisfyWith(Object::equals, PrimitiveTuples.pair(2, 3L)));
    }

    @Test
    public void noneSatisfy()
    {
        assertTrue(this.newWith(1, 2L, 2, 3L, 3, 4L).noneSatisfy(Boolean.class::isInstance));
        assertFalse(this.newWith(1, 2L, 2, 3L, 3, 4L).noneSatisfy(PrimitiveTuples.pair(2, 3L)::equals));
    }

    @Test
    public void noneSatisfyWith()
    {
        assertTrue(this.newWith(1, 2L, 2, 3L, 3, 4L).noneSatisfyWith(Predicates2.instanceOf(), Boolean.class));
        assertFalse(this.newWith(1, 2L, 2, 3L, 3, 4L).noneSatisfyWith(Object::equals, PrimitiveTuples.pair(2, 3L)));
    }

    @Test
    public void anySatisfy()
    {
        assertTrue(this.newWith(1, 2L, 2, 3L, 3, 4L).anySatisfy(PrimitiveTuples.pair(2, 3L)::equals));
        assertFalse(this.newWith(1, 2L, 2, 3L, 3, 4L).anySatisfy(PrimitiveTuples.pair(2, 5L)::equals));
    }

    @Test
    public void anySatisfyWith()
    {
        assertTrue(this.newWith(1, 2L, 2, 3L, 3, 4L).anySatisfyWith(Object::equals, PrimitiveTuples.pair(2, 3L)));
        assertFalse(this.newWith(1, 2L, 2, 3L, 3, 4L).anySatisfyWith(Object::equals, PrimitiveTuples.pair(2, 5L)));
    }

    @Test
    public void count()
    {
        assertEquals(0, this.newWith(1, 2L, 2, 3L, 3, 4L).count(Boolean.class::isInstance));
        assertEquals(3, this.newWith(1, 2L, 2, 3L, 3, 4L).count(IntLongPair.class::isInstance));
        assertEquals(1, this.newWith(1, 2L, 2, 3L, 3, 4L).count(PrimitiveTuples.pair(2, 3L)::equals));
    }

    @Test
    public void countWith()
    {
        assertEquals(0, this.newWith(1, 2L, 2, 3L, 3, 4L).countWith(Predicates2.instanceOf(), Boolean.class));
        assertEquals(3, this.newWith(1, 2L, 2, 3L, 3, 4L).countWith(Predicates2.instanceOf(), IntLongPair.class));
        assertEquals(1, this.newWith(1, 2L, 2, 3L, 3, 4L).countWith(Object::equals, PrimitiveTuples.pair(2, 3L)));
    }

    @Test
    public void collectIf()
    {
        Verify.assertContainsAll(
                this.newWith(1, 2L, 2, 3L, 3, 4L).collectIf(
                        IntLongPair.class::isInstance,
                        String::valueOf),
                "1:2", "2:3", "3:4");
        Verify.assertContainsAll(
                this.newWith(1, 2L, 2, 3L, 3, 4L).collectIf(
                        IntLongPair.class::isInstance,
                        String::valueOf,
                        UnifiedSet.<String>newSet()),
                "1:2", "2:3", "3:4");
    }

    @Test
    public void collectWith()
    {
        assertEquals(
                Bags.mutable.of(4L, 6L, 8L),
                this.newWith(1, 2L, 2, 3L, 3, 4L).collectWith((IntLongPair argument1, Long argument2) -> (long) (argument1.getOne() + argument1.getTwo() + argument2), 1L).toBag());
    }

    @Test
    public void collectWith_target()
    {
        assertEquals(
                Bags.mutable.of(4L, 6L, 8L),
                this.newWith(1, 2L, 2, 3L, 3, 4L).collectWith((IntLongPair argument1, Long argument2) -> (long) (argument1.getOne() + argument1.getTwo() + argument2), 1L, HashBag.<Long>newBag()));
    }

    @Test
    public void getFirst()
    {
        IntLongPair first = this.newWith(1, 2L, 2, 3L, 3, 4L).getFirst();
        assertTrue(PrimitiveTuples.pair(1, 2L).equals(first)
                || PrimitiveTuples.pair(2, 3L).equals(first)
                || PrimitiveTuples.pair(3, 4L).equals(first));
        assertEquals(PrimitiveTuples.pair(1, 2L), this.newWith(1, 2L).getFirst());
    }

    @Test
    public void getLast()
    {
        IntLongPair last = this.newWith(1, 2L, 2, 3L, 3, 4L).getLast();
        assertTrue(PrimitiveTuples.pair(1, 2L).equals(last)
                || PrimitiveTuples.pair(2, 3L).equals(last)
                || PrimitiveTuples.pair(3, 4L).equals(last));
        assertEquals(PrimitiveTuples.pair(1, 2L), this.newWith(1, 2L).getLast());
    }

    @Test
    public void isEmpty()
    {
        Verify.assertIterableEmpty(this.newWith());
        Verify.assertIterableNotEmpty(this.newWith(1, 2L));
        assertTrue(this.newWith(1, 2L).notEmpty());
    }

    @Test
    public void iterator()
    {
        RichIterable<IntLongPair> objects = this.newWith(1, 2L, 0, 3L, 3, 4L);
        MutableBag<IntLongPair> actual = Bags.mutable.of();
        Iterator<IntLongPair> iterator = objects.iterator();
        for (int i = objects.size(); i-- > 0; )
        {
            assertTrue(iterator.hasNext());
            actual.add(iterator.next());
        }
        assertFalse(iterator.hasNext());
        assertEquals(objects.toBag(), actual);
    }

    @Test
    public void iterator_no_sentinels()
    {
        RichIterable<IntLongPair> objects = this.newWith(2, 3L, 4, 3L, 3, 4L);
        MutableBag<IntLongPair> actual = Bags.mutable.of();
        Iterator<IntLongPair> iterator = objects.iterator();
        for (int i = objects.size(); i-- > 0; )
        {
            assertTrue(iterator.hasNext());
            actual.add(iterator.next());
        }
        assertFalse(iterator.hasNext());
        assertEquals(objects.toBag(), actual);
    }

    @Test
    public void iterator_next_throws()
    {
        RichIterable<IntLongPair> objects = this.newWith(1, 2L, 2, 3L, 3, 4L);
        Iterator<IntLongPair> iterator = objects.iterator();
        for (int i = objects.size(); i-- > 0; )
        {
            assertTrue(iterator.hasNext());
            iterator.next();
        }
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, () -> iterator.next());
    }

    @Test
    public void iterator_remove_throws()
    {
        RichIterable<IntLongPair> objects = this.newWith(1, 2L, 2, 3L, 3, 4L);
        Iterator<IntLongPair> iterator = objects.iterator();
        assertThrows(UnsupportedOperationException.class, () -> iterator.remove());
    }

    @Test
    public void injectInto()
    {
        RichIterable<IntLongPair> objects = this.newWith(1, 2L, 2, 3L, 3, 4L);
        Long result = objects.injectInto(1L, (Long argument1, IntLongPair argument2) -> (long) (argument1 + argument2.getOne() + argument2.getTwo()));
        assertEquals(Long.valueOf(16), result);
    }

    @Test
    public void injectIntoInt()
    {
        RichIterable<IntLongPair> objects = this.newWith(1, 2L, 2, 3L, 3, 4L);
        int result = objects.injectInto(1, (int intParameter, IntLongPair argument2) -> (int) (intParameter + argument2.getOne() + argument2.getTwo()));
        assertEquals(16, result);
    }

    @Test
    public void injectIntoLong()
    {
        RichIterable<IntLongPair> objects = this.newWith(1, 2L, 2, 3L, 3, 4L);
        long result = objects.injectInto(1L, (long parameter, IntLongPair argument2) -> (long) (parameter + argument2.getOne() + argument2.getTwo()));
        assertEquals(16, result);
    }

    @Test
    public void injectIntoDouble()
    {
        RichIterable<IntLongPair> objects = this.newWith(1, 2L, 2, 3L, 3, 4L);
        double result = objects.injectInto(1.0, (double parameter, IntLongPair argument2) -> (double) (parameter + argument2.getOne() + argument2.getTwo()));
        assertEquals(16.0, result, 0.0);
    }

    @Test
    public void injectIntoFloat()
    {
        RichIterable<IntLongPair> objects = this.newWith(1, 2L, 2, 3L, 3, 4L);
        float result = objects.injectInto(1.0f, (float parameter, IntLongPair argument2) -> (float) (parameter + argument2.getOne() + argument2.getTwo()));
        assertEquals(16.0, result, 0.0);
    }

    @Test
    public void sumFloat()
    {
        RichIterable<IntLongPair> objects = this.newWith(1, 2L, 2, 3L, 3, 4L);
        double actual = objects.sumOfFloat((IntLongPair each) -> (float) (each.getOne() + each.getTwo()));
        assertEquals(15.0, actual, 0.0);
    }

    @Test
    public void sumDouble()
    {
        RichIterable<IntLongPair> objects = this.newWith(1, 2L, 2, 3L, 3, 4L);
        double actual = objects.sumOfDouble((IntLongPair each) -> (double) (each.getOne() + each.getTwo()));
        assertEquals(15.0, actual, 0.0);
    }

    @Test
    public void sumInteger()
    {
        RichIterable<IntLongPair> objects = this.newWith(1, 2L, 2, 3L, 3, 4L);
        long actual = objects.sumOfInt((IntLongPair each) -> (int) (each.getOne() + each.getTwo()));
        assertEquals(15, actual);
    }

    @Test
    public void sumLong()
    {
        RichIterable<IntLongPair> objects = this.newWith(1, 2L, 2, 3L, 3, 4L);
        long actual = objects.sumOfLong((IntLongPair each) -> (long) (each.getOne() + each.getTwo()));
        assertEquals(15, actual);
    }

    @Test
    public void toArray()
    {
        RichIterable<IntLongPair> objects = this.newWith(1, 2L, 2, 3L, 3, 4L);
        Object[] array = objects.toArray();
        Verify.assertSize(3, array);
        IntLongPair[] array2 = objects.toArray(new IntLongPair[3]);
        Verify.assertSize(3, array2);
    }

    @Test
    public void partition()
    {
        PartitionIterable<IntLongPair> result = this.newWith(1, 2L, 2, 3L, 3, 4L).partition(PrimitiveTuples.pair(2, 3L)::equals);
        Verify.assertContains(PrimitiveTuples.pair(2, 3L), result.getSelected().toList());
        Verify.assertIterableSize(1, result.getSelected());
        Verify.assertContains(PrimitiveTuples.pair(1, 2L), result.getRejected().toList());
        Verify.assertContains(PrimitiveTuples.pair(3, 4L), result.getRejected().toList());
        Verify.assertIterableSize(2, result.getRejected());
    }

    @Test
    public void toList()
    {
        MutableList<IntLongPair> list = this.newWith(1, 2L, 2, 3L, 3, 4L).toList();
        Verify.assertContainsAll(list, PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(2, 3L), PrimitiveTuples.pair(3, 4L));
    }

    @Test
    public void toBag()
    {
        MutableBag<IntLongPair> bag = this.newWith(1, 2L, 2, 3L, 3, 4L).toBag();
        Verify.assertContainsAll(bag, PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(2, 3L), PrimitiveTuples.pair(3, 4L));
    }

    @Test
    public void toSortedList_natural_ordering()
    {
        RichIterable<IntLongPair> pairs = this.newWith(2, 3L, 1, 2L, 3, 4L);
        MutableList<IntLongPair> list = pairs.toSortedList();
        assertEquals(Lists.mutable.of(PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(2, 3L), PrimitiveTuples.pair(3, 4L)), list);
    }

    @Test
    public void toSortedList_with_comparator()
    {
        RichIterable<IntLongPair> pairs = this.newWith(2, 3L, 1, 2L, 3, 4L);
        MutableList<IntLongPair> list = pairs.toSortedList(Comparators.reverseNaturalOrder());
        assertEquals(Lists.mutable.of(PrimitiveTuples.pair(3, 4L), PrimitiveTuples.pair(2, 3L), PrimitiveTuples.pair(1, 2L)), list);
    }

    @Test
    public void toSortedListBy()
    {
        RichIterable<IntLongPair> pairs = this.newWith(2, 3L, 1, 2L, 3, 4L);
        MutableList<IntLongPair> list = pairs.toSortedListBy(String::valueOf);
        assertEquals(Lists.mutable.of(PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(2, 3L), PrimitiveTuples.pair(3, 4L)), list);
    }

    @Test
    public void toSortedBag_natural_ordering()
    {
        RichIterable<IntLongPair> pairs = this.newWith(2, 3L, 1, 2L, 3, 4L);
        MutableSortedBag<IntLongPair> bag = pairs.toSortedBag();
        Verify.assertSortedBagsEqual(TreeBag.newBagWith(PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(2, 3L), PrimitiveTuples.pair(3, 4L)), bag);
    }

    @Test
    public void toSortedBag_with_comparator()
    {
        RichIterable<IntLongPair> pairs = this.newWith(2, 3L, 1, 2L, 3, 4L);
        MutableSortedBag<IntLongPair> bag = pairs.toSortedBag(Comparators.reverseNaturalOrder());
        Verify.assertSortedBagsEqual(TreeBag.newBagWith(Comparators.reverseNaturalOrder(), PrimitiveTuples.pair(3, 4L), PrimitiveTuples.pair(2, 3L), PrimitiveTuples.pair(1, 2L)), bag);
    }

    @Test
    public void toSortedBagBy()
    {
        RichIterable<IntLongPair> pairs = this.newWith(2, 3L, 1, 2L, 3, 4L);
        MutableSortedBag<IntLongPair> bag = pairs.toSortedBagBy(String::valueOf);
        Verify.assertSortedBagsEqual(TreeBag.newBagWith(PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(2, 3L), PrimitiveTuples.pair(3, 4L)), bag);
    }

    @Test
    public void toSortedSet_natural_ordering()
    {
        RichIterable<IntLongPair> pairs = this.newWith(2, 3L, 1, 2L, 3, 4L);
        MutableSortedSet<IntLongPair> set = pairs.toSortedSet();
        Verify.assertSortedSetsEqual(TreeSortedSet.newSetWith(PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(2, 3L), PrimitiveTuples.pair(3, 4L)), set);
    }

    @Test
    public void toSortedSet_with_comparator()
    {
        RichIterable<IntLongPair> pairs = this.newWith(2, 3L, 1, 2L, 3, 4L);
        MutableSortedSet<IntLongPair> set = pairs.toSortedSet(Comparators.reverseNaturalOrder());
        Verify.assertSortedSetsEqual(TreeSortedSet.newSetWith(Comparators.reverseNaturalOrder(),
                PrimitiveTuples.pair(3, 4L),
                PrimitiveTuples.pair(2, 3L),
                PrimitiveTuples.pair(1, 2L)),
                set);
    }

    @Test
    public void toSortedSetBy()
    {
        RichIterable<IntLongPair> pairs = this.newWith(2, 3L, 1, 2L, 3, 4L);
        MutableSortedSet<IntLongPair> set = pairs.toSortedSetBy(String::valueOf);
        Verify.assertSortedSetsEqual(TreeSortedSet.newSetWith(PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(2, 3L), PrimitiveTuples.pair(3, 4L)), set);
    }

    @Test
    public void toSet()
    {
        RichIterable<IntLongPair> pairs = this.newWith(1, 2L, 2, 3L, 3, 4L);
        MutableSet<IntLongPair> set = pairs.toSet();
        Verify.assertContainsAll(set, PrimitiveTuples.pair(1, 2L), PrimitiveTuples.pair(2, 3L), PrimitiveTuples.pair(3, 4L));
    }

    @Test
    public void toMap()
    {
        RichIterable<IntLongPair> pairs = this.newWith(1, 2L, 2, 3L, 3, 4L);
        MutableMap<String, String> map =
                pairs.toMap(String::valueOf, String::valueOf);
        assertEquals(UnifiedMap.newWithKeysValues("1:2", "1:2", "2:3", "2:3", "3:4", "3:4"), map);
    }

    @Test
    public void toSortedMap()
    {
        RichIterable<IntLongPair> pairs = this.newWith(1, 2L, 2, 3L, 3, 4L);
        MutableSortedMap<String, String> map =
                pairs.toSortedMap(String::valueOf, String::valueOf);
        assertEquals(TreeSortedMap.newMapWith("1:2", "1:2", "2:3", "2:3", "3:4", "3:4"), map);
    }

    @Test
    public void toSortedMap_with_comparator()
    {
        RichIterable<IntLongPair> pairs = this.newWith(1, 2L, 2, 3L, 3, 4L);
        MutableSortedMap<String, String> map =
                pairs.toSortedMap(Comparators.reverseNaturalOrder(), String::valueOf, String::valueOf);
        assertEquals(TreeSortedMap.newMapWith(Comparators.reverseNaturalOrder(), "1:2", "1:2", "2:3", "2:3", "3:4", "3:4"), map);
    }

    @Test
    public void toSortedMapBy()
    {
        RichIterable<IntLongPair> pairs = this.newWith(1, 2L, 2, 3L, 3, 4L);
        MutableSortedMap<String, String> map =
                pairs.toSortedMapBy(String::valueOf, String::valueOf, String::valueOf);
        assertEquals(TreeSortedMap.newMapWith(Comparators.naturalOrder(), "1:2", "1:2", "2:3", "2:3", "3:4", "3:4"), map);
    }

    @Test
    public void testToString()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L);
        assertTrue("[1:2, 2:3]".equals(collection.toString())
                || "[2:3, 1:2]".equals(collection.toString()));
    }

    @Test
    public void makeString()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L, 3, 4L);
        assertEquals(collection.toString(), '[' + collection.makeString() + ']');
    }

    @Test
    public void makeStringWithSeparator()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L, 3, 4L);
        assertEquals(collection.toString(), '[' + collection.makeString(", ") + ']');
    }

    @Test
    public void makeStringWithSeparatorAndStartAndEnd()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L, 3, 4L);
        assertEquals(collection.toString(), collection.makeString("[", ", ", "]"));
    }

    @Test
    public void appendString()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L, 3, 4L);
        Appendable builder = new StringBuilder();
        collection.appendString(builder);
        assertEquals(collection.toString(), '[' + builder.toString() + ']');
    }

    @Test
    public void appendStringWithSeparator()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L, 3, 4L);
        Appendable builder = new StringBuilder();
        collection.appendString(builder, ", ");
        assertEquals(collection.toString(), '[' + builder.toString() + ']');
    }

    @Test
    public void appendStringWithSeparatorAndStartAndEnd()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L, 3, 4L);
        Appendable builder = new StringBuilder();
        collection.appendString(builder, "[", ", ", "]");
        assertEquals(collection.toString(), builder.toString());
    }

    @Test
    public void groupBy()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L, 3, 4L);
        Function<IntLongPair, Boolean> function = (IntLongPair object) -> PrimitiveTuples.pair(1, 2L).equals(object);

        Multimap<Boolean, IntLongPair> multimap = collection.groupBy(function);
        assertEquals(3, multimap.size());
        assertTrue(multimap.containsKeyAndValue(Boolean.TRUE, PrimitiveTuples.pair(1, 2L)));
        assertTrue(multimap.containsKeyAndValue(Boolean.FALSE, PrimitiveTuples.pair(2, 3L)));
        assertTrue(multimap.containsKeyAndValue(Boolean.FALSE, PrimitiveTuples.pair(3, 4L)));
    }

    @Test
    public void groupByEach()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L, 3, 4L);
        Function<IntLongPair, MutableList<Boolean>> function = (IntLongPair object) -> Lists.mutable.of(PrimitiveTuples.pair(1, 2L).equals(object));

        Multimap<Boolean, IntLongPair> multimap = collection.groupByEach(function);
        assertEquals(3, multimap.size());
        assertTrue(multimap.containsKeyAndValue(Boolean.TRUE, PrimitiveTuples.pair(1, 2L)));
        assertTrue(multimap.containsKeyAndValue(Boolean.FALSE, PrimitiveTuples.pair(2, 3L)));
        assertTrue(multimap.containsKeyAndValue(Boolean.FALSE, PrimitiveTuples.pair(3, 4L)));
    }

    @Test
    public void zip()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L);
        RichIterable<Pair<IntLongPair, Integer>> result = collection.zip(Interval.oneTo(5));

        assertTrue(Bags.mutable.of(Tuples.pair(PrimitiveTuples.pair(1, 2L), 1), Tuples.pair(PrimitiveTuples.pair(2, 3L), 2)).equals(result.toBag())
                || Bags.mutable.of(Tuples.pair(PrimitiveTuples.pair(2, 3L), 1), Tuples.pair(PrimitiveTuples.pair(1, 2L), 2)).equals(result.toBag()));
    }

    @Test
    public void zipWithIndex()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L);
        RichIterable<Pair<IntLongPair, Integer>> result = collection.zipWithIndex();
        assertTrue(Bags.mutable.of(Tuples.pair(PrimitiveTuples.pair(1, 2L), 0), Tuples.pair(PrimitiveTuples.pair(2, 3L), 1)).equals(result.toBag())
                || Bags.mutable.of(Tuples.pair(PrimitiveTuples.pair(2, 3L), 0), Tuples.pair(PrimitiveTuples.pair(1, 2L), 1)).equals(result.toBag()));
    }

    @Test
    public void chunk()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L, 3, 4L);
        assertEquals(Bags.immutable.of(FastList.newListWith(PrimitiveTuples.pair(1, 2L)),
                FastList.newListWith(PrimitiveTuples.pair(2, 3L)),
                FastList.newListWith(PrimitiveTuples.pair(3, 4L))),
                collection.chunk(1).toBag());
    }

    @Test
    public void chunk_zero_throws()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L, 3, 4L);
        assertThrows(IllegalArgumentException.class, () -> collection.chunk(0));
    }

    @Test
    public void chunk_large_size()
    {
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L, 3, 4L);
        Verify.assertIterableSize(3, collection.chunk(10).getFirst());
    }

    @Test
    public void empty()
    {
        Verify.assertIterableEmpty(this.newWith());
        assertTrue(this.newWith().isEmpty());
        assertFalse(this.newWith().notEmpty());
    }

    @Test
    public void notEmpty()
    {
        RichIterable<IntLongPair> notEmpty = this.newWith(1, 2L);
        Verify.assertIterableNotEmpty(notEmpty);
    }

    @Test
    public void aggregateByMutating()
    {
        Function0<AtomicInteger> valueCreator = Functions0.zeroAtomicInteger();
        Procedure2<AtomicInteger, IntLongPair> sumAggregator = (AtomicInteger aggregate, IntLongPair value) -> aggregate.addAndGet((int) value.getOne());
        RichIterable<IntLongPair> collection = this.newWith(1, 2L, 2, 3L, 3, 4L);
        MapIterable<String, AtomicInteger> aggregation = collection.aggregateInPlaceBy(String::valueOf, valueCreator, sumAggregator);
        assertEquals(3, aggregation.get("3:4").intValue());
        assertEquals(2, aggregation.get("2:3").intValue());
        assertEquals(1, aggregation.get("1:2").intValue());
    }

    @Test
    public void aggregateByNonMutating()
    {
        Function0<Integer> valueCreator = Functions0.value(0);
        Function2<Integer, IntLongPair, Integer> sumAggregator = (Integer aggregate, IntLongPair value) -> (int) (aggregate + value.getOne());
        RichIterable<IntLongPair> collection = this.newWith(1, 1L, 1, 2L, 2, 3L);
        MapIterable<String, Integer> aggregation = collection.aggregateBy(String::valueOf, valueCreator, sumAggregator);
        assertEquals(2, aggregation.get("2:3").intValue());
        assertEquals(1, aggregation.get("1:2").intValue());
    }
}
