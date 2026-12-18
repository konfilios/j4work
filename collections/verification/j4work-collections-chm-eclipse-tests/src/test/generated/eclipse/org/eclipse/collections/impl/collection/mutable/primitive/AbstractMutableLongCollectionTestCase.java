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

import java.util.NoSuchElementException;

import org.eclipse.collections.api.collection.primitive.MutableLongCollection;
import org.eclipse.collections.api.iterator.MutableLongIterator;
import org.eclipse.collections.impl.bag.mutable.primitive.LongHashBag;
import org.eclipse.collections.impl.block.factory.primitive.LongPredicates;
import org.eclipse.collections.impl.list.mutable.primitive.LongArrayList;
import org.eclipse.collections.impl.test.Verify;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotSame;

/**
 * Abstract JUnit test for {@link MutableLongCollection}s
 * This file was automatically generated from template file abstractMutablePrimitiveCollectionTestCase.stg.
 */
public abstract class AbstractMutableLongCollectionTestCase extends AbstractLongIterableTestCase
{
    @Override
    protected abstract MutableLongCollection classUnderTest();

    @Override
    protected abstract MutableLongCollection newWith(long... elements);

    @Override
    protected abstract MutableLongCollection newMutableCollectionWith(long... elements);

    @Test
    public void clear()
    {
        MutableLongCollection emptyCollection = this.newWith();
        emptyCollection.clear();
        Verify.assertSize(0, emptyCollection);

        MutableLongCollection collection = this.classUnderTest();
        collection.clear();
        Verify.assertEmpty(collection);
        Verify.assertSize(0, collection);
        assertFalse(collection.contains(0L));
        assertFalse(collection.contains(1L));
        assertFalse(collection.contains(2L));
        assertFalse(collection.contains(3L));

        MutableLongCollection collection1 = this.newWith(0L, 1L, 31L, 32L);
        collection1.clear();
        Verify.assertEmpty(collection1);
        Verify.assertSize(0, collection1);
        assertFalse(collection1.contains(0L));
        assertFalse(collection1.contains(1L));
        assertFalse(collection1.contains(31L));
        assertFalse(collection1.contains(32L));

        MutableLongCollection collection2 = this.newWith(0L, 1L, 1L, 2L, 2L, 2L);
        collection2.clear();
        Verify.assertSize(0, collection2);
        assertEquals(this.newMutableCollectionWith(), collection2);
    }

    @Override
    @Test
    public void testEquals()
    {
        super.testEquals();
        Verify.assertPostSerializedEqualsAndHashCode(this.newWith());
    }

    @Override
    @Test
    public void contains()
    {
        super.contains();
        MutableLongCollection collection = this.newWith(14L, 2L, 30L, 31L, 32L, 35L, 0L, 1L);
        assertFalse(collection.contains(29L));
        assertFalse(collection.contains(49L));

        long[] numbers = {14L, 2L, 30L, 31L, 32L, 35L, 0L, 1L};
        for (long number : numbers)
        {
            assertTrue(collection.contains(number));
            assertTrue(collection.remove(number));
            assertFalse(collection.contains(number));
        }

        assertFalse(collection.contains(-1L));
        assertFalse(collection.contains(29L));
        assertFalse(collection.contains(49L));
    }

    @Test
    public void add()
    {
        MutableLongCollection emptyCollection = this.newWith();
        assertTrue(emptyCollection.add(1L));
        assertEquals(this.newMutableCollectionWith(1L), emptyCollection);
        MutableLongCollection collection = this.classUnderTest();
        assertTrue(collection.add(4L));
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L, 4L), collection);
    }

    @Test
    public void addAllArray()
    {
        MutableLongCollection collection = this.classUnderTest();
        assertFalse(collection.addAll());
        assertTrue(collection.addAll(4L, 5L, 6L));
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L, 4L, 5L, 6L), collection);
    }

    @Test
    public void addAllIterable()
    {
        MutableLongCollection collection = this.classUnderTest();
        assertFalse(collection.addAll(this.newMutableCollectionWith()));
        assertTrue(collection.addAll(this.newMutableCollectionWith(4L, 5L, 6L)));
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L, 4L, 5L, 6L), collection);
    }

    @Test
    public void remove()
    {
        MutableLongCollection collection = this.classUnderTest();
        assertFalse(collection.remove(-1L));
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L), collection);
        assertTrue(collection.remove(3L));
        assertEquals(this.newMutableCollectionWith(1L, 2L), collection);
    }

    @Test
    public void removeIf()
    {
        MutableLongCollection collection = this.classUnderTest();
        assertFalse(collection.removeIf(LongPredicates.equal(-1L)));
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L), collection);
        assertTrue(collection.removeIf(LongPredicates.equal(2L)));
        assertEquals(this.newMutableCollectionWith(1L, 3L), collection);
        assertTrue(collection.removeIf(LongPredicates.greaterThan(1L)));
        assertEquals(this.newMutableCollectionWith(1L), collection);
        assertFalse(collection.removeIf(LongPredicates.greaterThan(1L)));
        assertEquals(this.newMutableCollectionWith(1L), collection);
        assertTrue(collection.removeIf(LongPredicates.alwaysTrue()));
        assertTrue(collection.isEmpty());
        assertFalse(collection.removeIf(LongPredicates.alwaysTrue()));
        assertTrue(collection.isEmpty());

        collection = this.classUnderTest();
        assertTrue(collection.removeIf(LongPredicates.alwaysTrue()));
        assertTrue(collection.isEmpty());

        collection = this.classUnderTest();
        assertFalse(collection.removeIf(LongPredicates.alwaysFalse()));
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L), collection);

        collection = this.classUnderTest();
        assertTrue(collection.removeIf(LongPredicates.greaterThan(1L)));
        assertEquals(this.newMutableCollectionWith(1L), collection);

        collection = this.classUnderTest();
        assertTrue(collection.removeIf(LongPredicates.lessThan(3L)));
        assertEquals(this.newMutableCollectionWith(3L), collection);

        collection = this.classUnderTest();
        MutableLongCollection remove = this.newMutableCollectionWith(1L, 3L);
        assertTrue(collection.removeIf(remove::contains));
        assertEquals(this.newMutableCollectionWith(2L), collection);

        collection = this.classUnderTest();
        remove = this.newMutableCollectionWith(2L);
        assertTrue(collection.removeIf(remove::contains));
        assertEquals(this.newMutableCollectionWith(1L, 3L), collection);

        collection = this.newMutableCollectionWith(1L, 3L, 2L, 5L, 6L, 4L);
        remove = this.newMutableCollectionWith(2L, 4L, 6L);
        assertTrue(collection.removeIf(remove::contains));
        assertEquals(this.newMutableCollectionWith(1L, 3L, 5L), collection);

        collection = this.newMutableCollectionWith(1L, 3L, 2L, 5L, 6L, 4L);
        remove = this.newMutableCollectionWith(1L, 3L, 5L);
        assertTrue(collection.removeIf(remove::contains));
        assertEquals(this.newMutableCollectionWith(2L, 6L, 4L), collection);
    }

    @Test
    public void removeAll()
    {
        assertFalse(this.newWith().removeAll());
        assertFalse(this.newWith().removeAll(1L));

        MutableLongCollection collection = this.classUnderTest();
        assertFalse(collection.removeAll());
        assertFalse(collection.removeAll(-1L));
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L), collection);
        assertTrue(collection.removeAll(1L, 5L));
        assertEquals(this.newMutableCollectionWith(2L, 3L), collection);
        assertTrue(collection.removeAll(3L, 2L));
        assertEquals(this.newMutableCollectionWith(), collection);

        MutableLongCollection collection1 = this.newWith(0L, 1L, 1L, 2L, 2L, 2L);
        assertFalse(collection1.removeAll());
        assertTrue(collection1.removeAll(0L, 1L));
        assertEquals(this.newMutableCollectionWith(2L, 2L, 2L), collection1);
    }

    @Test
    public void removeAll_iterable()
    {
        MutableLongCollection collection = this.classUnderTest();
        assertFalse(collection.removeAll(this.newMutableCollectionWith()));
        assertFalse(collection.removeAll(this.newMutableCollectionWith(-1L)));
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L), collection);
        assertTrue(collection.removeAll(this.newMutableCollectionWith(1L, 5L)));
        assertEquals(this.newMutableCollectionWith(2L, 3L), collection);
        MutableLongCollection collection1 = this.classUnderTest();
        assertTrue(collection1.removeAll(this.newMutableCollectionWith(3L, 2L)));
        assertEquals(this.newMutableCollectionWith(1L), collection1);

        MutableLongCollection collection2 = this.newWith(0L, 1L, 1L, 2L, 2L, 2L, 3L);
        assertFalse(collection2.removeAll(new LongArrayList()));
        assertTrue(collection2.removeAll(LongArrayList.newListWith(0L, 1L)));
        assertEquals(this.newMutableCollectionWith(2L, 2L, 2L, 3L), collection2);
        assertFalse(collection2.removeAll(LongArrayList.newListWith(0L)));
        assertTrue(collection2.removeAll(LongArrayList.newListWith(2L)));
        assertEquals(this.newMutableCollectionWith(3L), collection2);

        MutableLongCollection collection3 = this.newWith(0L, 1L, 1L, 2L, 2L, 2L);
        assertTrue(collection3.removeAll(LongHashBag.newBagWith(0L, 1L, 1L)));
        assertEquals(this.newMutableCollectionWith(2L, 2L, 2L), collection3);
    }

    @Test
    public void retainAll()
    {
        MutableLongCollection collection = this.classUnderTest();
        assertFalse(collection.retainAll(1L, 2L, 3L));
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L), collection);
        assertTrue(collection.retainAll(1L, 2L, 5L));
        assertEquals(this.newMutableCollectionWith(1L, 2L), collection);

        MutableLongCollection collection1 = this.classUnderTest();
        assertTrue(collection1.retainAll(-3L, 1L));
        assertEquals(this.newMutableCollectionWith(1L), collection1);
        assertTrue(collection1.retainAll(-1L));
        Verify.assertEmpty(collection1);

        MutableLongCollection collection2 = this.newWith(0L, 1L, 1L, 2L, 2L, 2L, 3L, 3L, 3L);
        assertFalse(collection2.retainAll(0L, 1L, 2L, 3L));
        assertTrue(collection2.retainAll(0L, 1L, 3L));
        assertEquals(this.newMutableCollectionWith(0L, 1L, 1L, 3L, 3L, 3L), collection2);
        assertFalse(collection2.retainAll(0L, 1L, 3L));
        assertTrue(collection2.retainAll(5L, 3L));
        assertEquals(this.newMutableCollectionWith(3L, 3L, 3L), collection2);

        MutableLongCollection collection3 = this.newWith(0L, 1L, 1L, 2L, 2L, 2L);
        assertTrue(collection3.retainAll(2L, 8L, 8L, 2L));
        assertEquals(this.newMutableCollectionWith(2L, 2L, 2L), collection3);

        MutableLongCollection collection4 = this.classUnderTest();
        assertTrue(collection4.retainAll());
        Verify.assertEmpty(collection4);
    }

    @Test
    public void retainAll_iterable()
    {
        MutableLongCollection collection = this.classUnderTest();
        assertFalse(collection.retainAll(this.newMutableCollectionWith(1L, 2L, 3L)));
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L), collection);
        assertTrue(collection.retainAll(this.newMutableCollectionWith(1L, 2L, 5L)));
        assertEquals(this.newMutableCollectionWith(1L, 2L), collection);

        MutableLongCollection collection1 = this.classUnderTest();
        assertTrue(collection1.retainAll(this.newMutableCollectionWith(-3L, 1L)));
        assertEquals(this.newMutableCollectionWith(1L), collection1);
        assertTrue(collection1.retainAll(this.newMutableCollectionWith(-1L)));
        Verify.assertEmpty(collection1);

        MutableLongCollection collection2 = this.newWith(0L, 1L, 1L, 2L, 2L, 2L, 3L, 3L, 3L);
        assertFalse(collection2.retainAll(this.newMutableCollectionWith(0L, 1L, 2L, 3L)));
        assertTrue(collection2.retainAll(LongArrayList.newListWith(0L, 1L, 3L)));
        assertEquals(this.newMutableCollectionWith(0L, 1L, 1L, 3L, 3L, 3L), collection2);
        assertFalse(collection2.retainAll(LongArrayList.newListWith(0L, 1L, 3L)));
        assertTrue(collection2.retainAll(LongArrayList.newListWith(5L, 3L)));
        assertEquals(this.newMutableCollectionWith(3L, 3L, 3L), collection2);

        MutableLongCollection collection3 = this.newWith(0L, 1L, 1L, 2L, 2L, 2L);
        assertTrue(collection3.retainAll(LongHashBag.newBagWith(2L, 8L, 8L, 2L)));
        assertEquals(this.newMutableCollectionWith(2L, 2L, 2L), collection3);

        MutableLongCollection collection4 = this.classUnderTest();
        assertTrue(collection4.retainAll(new LongArrayList()));
        Verify.assertEmpty(collection4);
    }

    @Test
    public void with()
    {
        MutableLongCollection emptyCollection = this.newWith();
        MutableLongCollection collection = emptyCollection.with(1L);
        MutableLongCollection collection0 = this.newWith().with(1L).with(2L);
        MutableLongCollection collection1 = this.newWith().with(1L).with(2L).with(3L);
        MutableLongCollection collection2 = this.newWith().with(1L).with(2L).with(3L).with(4L);
        MutableLongCollection collection3 = this.newWith().with(1L).with(2L).with(3L).with(4L).with(5L);
        assertSame(emptyCollection, collection);
        assertEquals(this.newMutableCollectionWith(1L), collection);
        assertEquals(this.newMutableCollectionWith(1L, 2L), collection0);
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L), collection1);
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L, 4L), collection2);
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L, 4L, 5L), collection3);
    }

    @Test
    public void withAll()
    {
        MutableLongCollection emptyCollection = this.newWith();
        MutableLongCollection collection = emptyCollection.withAll(this.newMutableCollectionWith(1L));
        MutableLongCollection collection0 = this.newWith().withAll(this.newMutableCollectionWith(1L, 2L));
        MutableLongCollection collection1 = this.newWith().withAll(this.newMutableCollectionWith(1L, 2L, 3L));
        MutableLongCollection collection2 = this.newWith().withAll(this.newMutableCollectionWith(1L, 2L, 3L, 4L));
        MutableLongCollection collection3 = this.newWith().withAll(this.newMutableCollectionWith(1L, 2L, 3L, 4L, 5L));
        assertSame(emptyCollection, collection);
        assertEquals(this.newMutableCollectionWith(1L), collection);
        assertEquals(this.newMutableCollectionWith(1L, 2L), collection0);
        assertEquals(this.classUnderTest(), collection1);
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L, 4L), collection2);
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L, 4L, 5L), collection3);
    }

    @Test
    public void without()
    {
        MutableLongCollection collection = this.newWith(1L, 2L, 3L, 4L, 5L);
        assertSame(collection, collection.without(9L));
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L, 4L, 5L), collection.without(9L));
        assertEquals(this.newMutableCollectionWith(2L, 3L, 4L, 5L), collection.without(1L));
        assertEquals(this.newMutableCollectionWith(3L, 4L, 5L), collection.without(2L));
        assertEquals(this.newMutableCollectionWith(4L, 5L), collection.without(3L));
        assertEquals(this.newMutableCollectionWith(5L), collection.without(4L));
        assertEquals(this.newMutableCollectionWith(), collection.without(5L));
        assertEquals(this.newMutableCollectionWith(), collection.without(6L));
    }

    @Test
    public void withoutAll()
    {
        MutableLongCollection collection = this.newWith(1L, 2L, 3L, 4L, 5L);
        assertSame(collection, collection.withoutAll(this.newMutableCollectionWith(8L, 9L)));
        assertEquals(this.newMutableCollectionWith(1L, 2L, 3L, 4L, 5L), collection.withoutAll(this.newMutableCollectionWith(8L, 9L)));
        assertEquals(this.newMutableCollectionWith(2L, 3L, 4L), collection.withoutAll(this.newMutableCollectionWith(1L, 5L)));
        assertEquals(this.newMutableCollectionWith(3L, 4L), collection.withoutAll(this.newMutableCollectionWith(2L, 20L)));
        assertEquals(this.newMutableCollectionWith(), collection.withoutAll(this.newMutableCollectionWith(3L, 4L)));
        assertEquals(this.newMutableCollectionWith(), collection.withoutAll(this.newMutableCollectionWith(9L)));

        MutableLongCollection collection1 = this.newWith(0L, 1L, 1L, 2L, 2L, 2L);
        assertEquals(this.newMutableCollectionWith(2L, 2L, 2L), collection1.withoutAll(LongHashBag.newBagWith(0L, 1L)));
    }

    @Test
    public void asSynchronized()
    {
        MutableLongCollection collection = this.classUnderTest();
        assertEquals(collection, collection.asSynchronized());
        Verify.assertInstanceOf(this.newWith(1L, 2L, 3L).asSynchronized().getClass(), this.classUnderTest().asSynchronized());

        MutableLongCollection collection1 = this.newWith(1L, 2L, 2L, 3L, 3L, 3L);
        MutableLongCollection synchronizedCollection = this.newWith(1L, 2L, 2L, 3L, 3L, 3L).asSynchronized();
        Verify.assertInstanceOf(synchronizedCollection.getClass(), collection1.asSynchronized());
        assertEquals(synchronizedCollection, collection1.asSynchronized());
    }

    @Test
    public void asUnmodifiable()
    {
        Verify.assertInstanceOf(this.newWith(1L, 2L, 3L).asUnmodifiable().getClass(), this.classUnderTest().asUnmodifiable());
        assertEquals(this.newWith(1L, 2L, 3L).asUnmodifiable(), this.classUnderTest().asUnmodifiable());

        MutableLongCollection collection = this.newWith(1L, 2L, 2L, 3L, 3L, 3L);
        MutableLongCollection unmodifiableCollection = this.newWith(1L, 2L, 2L, 3L, 3L, 3L).asUnmodifiable();
        Verify.assertInstanceOf(unmodifiableCollection.getClass(), collection.asUnmodifiable());
        assertEquals(unmodifiableCollection, collection.asUnmodifiable());
    }

    @Test
    public void longIterator_with_remove()
    {
        MutableLongCollection longIterable = this.newWith(0L, 1L, 31L, 32L);
        MutableLongIterator iterator = longIterable.longIterator();
        while (iterator.hasNext())
        {
            iterator.next();
            iterator.remove();
        }
        Verify.assertEmpty(longIterable);
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    @Test
    public void longIterator_throws_for_remove_before_next()
    {
        MutableLongCollection longIterable = this.classUnderTest();
        MutableLongIterator iterator = longIterable.longIterator();
        assertTrue(iterator.hasNext());
        assertThrows(IllegalStateException.class, iterator::remove);
    }

    @Test
    public void longIterator_throws_for_consecutive_remove()
    {
        MutableLongCollection longIterable = this.classUnderTest();
        MutableLongIterator iterator = longIterable.longIterator();
        assertTrue(iterator.hasNext());
        iterator.next();
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
    }

    /**
     * @since 9.2.
     */
    @Test
    public void newEmpty()
    {
        assertTrue(this.classUnderTest().newEmpty().isEmpty());
        assertNotSame(this.classUnderTest(), this.classUnderTest().newEmpty());
    }
}
