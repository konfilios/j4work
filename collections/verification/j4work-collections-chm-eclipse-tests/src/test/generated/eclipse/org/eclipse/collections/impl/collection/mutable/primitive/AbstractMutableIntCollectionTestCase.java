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

import org.eclipse.collections.api.collection.primitive.MutableIntCollection;
import org.eclipse.collections.api.iterator.MutableIntIterator;
import org.eclipse.collections.impl.bag.mutable.primitive.IntHashBag;
import org.eclipse.collections.impl.block.factory.primitive.IntPredicates;
import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;
import org.eclipse.collections.impl.test.Verify;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotSame;

/**
 * Abstract JUnit test for {@link MutableIntCollection}s
 * This file was automatically generated from template file abstractMutablePrimitiveCollectionTestCase.stg.
 */
public abstract class AbstractMutableIntCollectionTestCase extends AbstractIntIterableTestCase
{
    @Override
    protected abstract MutableIntCollection classUnderTest();

    @Override
    protected abstract MutableIntCollection newWith(int... elements);

    @Override
    protected abstract MutableIntCollection newMutableCollectionWith(int... elements);

    @Test
    public void clear()
    {
        MutableIntCollection emptyCollection = this.newWith();
        emptyCollection.clear();
        Verify.assertSize(0, emptyCollection);

        MutableIntCollection collection = this.classUnderTest();
        collection.clear();
        Verify.assertEmpty(collection);
        Verify.assertSize(0, collection);
        assertFalse(collection.contains(0));
        assertFalse(collection.contains(1));
        assertFalse(collection.contains(2));
        assertFalse(collection.contains(3));

        MutableIntCollection collection1 = this.newWith(0, 1, 31, 32);
        collection1.clear();
        Verify.assertEmpty(collection1);
        Verify.assertSize(0, collection1);
        assertFalse(collection1.contains(0));
        assertFalse(collection1.contains(1));
        assertFalse(collection1.contains(31));
        assertFalse(collection1.contains(32));

        MutableIntCollection collection2 = this.newWith(0, 1, 1, 2, 2, 2);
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
        MutableIntCollection collection = this.newWith(14, 2, 30, 31, 32, 35, 0, 1);
        assertFalse(collection.contains(29));
        assertFalse(collection.contains(49));

        int[] numbers = {14, 2, 30, 31, 32, 35, 0, 1};
        for (int number : numbers)
        {
            assertTrue(collection.contains(number));
            assertTrue(collection.remove(number));
            assertFalse(collection.contains(number));
        }

        assertFalse(collection.contains(-1));
        assertFalse(collection.contains(29));
        assertFalse(collection.contains(49));
    }

    @Test
    public void add()
    {
        MutableIntCollection emptyCollection = this.newWith();
        assertTrue(emptyCollection.add(1));
        assertEquals(this.newMutableCollectionWith(1), emptyCollection);
        MutableIntCollection collection = this.classUnderTest();
        assertTrue(collection.add(4));
        assertEquals(this.newMutableCollectionWith(1, 2, 3, 4), collection);
    }

    @Test
    public void addAllArray()
    {
        MutableIntCollection collection = this.classUnderTest();
        assertFalse(collection.addAll());
        assertTrue(collection.addAll(4, 5, 6));
        assertEquals(this.newMutableCollectionWith(1, 2, 3, 4, 5, 6), collection);
    }

    @Test
    public void addAllIterable()
    {
        MutableIntCollection collection = this.classUnderTest();
        assertFalse(collection.addAll(this.newMutableCollectionWith()));
        assertTrue(collection.addAll(this.newMutableCollectionWith(4, 5, 6)));
        assertEquals(this.newMutableCollectionWith(1, 2, 3, 4, 5, 6), collection);
    }

    @Test
    public void remove()
    {
        MutableIntCollection collection = this.classUnderTest();
        assertFalse(collection.remove(-1));
        assertEquals(this.newMutableCollectionWith(1, 2, 3), collection);
        assertTrue(collection.remove(3));
        assertEquals(this.newMutableCollectionWith(1, 2), collection);
    }

    @Test
    public void removeIf()
    {
        MutableIntCollection collection = this.classUnderTest();
        assertFalse(collection.removeIf(IntPredicates.equal(-1)));
        assertEquals(this.newMutableCollectionWith(1, 2, 3), collection);
        assertTrue(collection.removeIf(IntPredicates.equal(2)));
        assertEquals(this.newMutableCollectionWith(1, 3), collection);
        assertTrue(collection.removeIf(IntPredicates.greaterThan(1)));
        assertEquals(this.newMutableCollectionWith(1), collection);
        assertFalse(collection.removeIf(IntPredicates.greaterThan(1)));
        assertEquals(this.newMutableCollectionWith(1), collection);
        assertTrue(collection.removeIf(IntPredicates.alwaysTrue()));
        assertTrue(collection.isEmpty());
        assertFalse(collection.removeIf(IntPredicates.alwaysTrue()));
        assertTrue(collection.isEmpty());

        collection = this.classUnderTest();
        assertTrue(collection.removeIf(IntPredicates.alwaysTrue()));
        assertTrue(collection.isEmpty());

        collection = this.classUnderTest();
        assertFalse(collection.removeIf(IntPredicates.alwaysFalse()));
        assertEquals(this.newMutableCollectionWith(1, 2, 3), collection);

        collection = this.classUnderTest();
        assertTrue(collection.removeIf(IntPredicates.greaterThan(1)));
        assertEquals(this.newMutableCollectionWith(1), collection);

        collection = this.classUnderTest();
        assertTrue(collection.removeIf(IntPredicates.lessThan(3)));
        assertEquals(this.newMutableCollectionWith(3), collection);

        collection = this.classUnderTest();
        MutableIntCollection remove = this.newMutableCollectionWith(1, 3);
        assertTrue(collection.removeIf(remove::contains));
        assertEquals(this.newMutableCollectionWith(2), collection);

        collection = this.classUnderTest();
        remove = this.newMutableCollectionWith(2);
        assertTrue(collection.removeIf(remove::contains));
        assertEquals(this.newMutableCollectionWith(1, 3), collection);

        collection = this.newMutableCollectionWith(1, 3, 2, 5, 6, 4);
        remove = this.newMutableCollectionWith(2, 4, 6);
        assertTrue(collection.removeIf(remove::contains));
        assertEquals(this.newMutableCollectionWith(1, 3, 5), collection);

        collection = this.newMutableCollectionWith(1, 3, 2, 5, 6, 4);
        remove = this.newMutableCollectionWith(1, 3, 5);
        assertTrue(collection.removeIf(remove::contains));
        assertEquals(this.newMutableCollectionWith(2, 6, 4), collection);
    }

    @Test
    public void removeAll()
    {
        assertFalse(this.newWith().removeAll());
        assertFalse(this.newWith().removeAll(1));

        MutableIntCollection collection = this.classUnderTest();
        assertFalse(collection.removeAll());
        assertFalse(collection.removeAll(-1));
        assertEquals(this.newMutableCollectionWith(1, 2, 3), collection);
        assertTrue(collection.removeAll(1, 5));
        assertEquals(this.newMutableCollectionWith(2, 3), collection);
        assertTrue(collection.removeAll(3, 2));
        assertEquals(this.newMutableCollectionWith(), collection);

        MutableIntCollection collection1 = this.newWith(0, 1, 1, 2, 2, 2);
        assertFalse(collection1.removeAll());
        assertTrue(collection1.removeAll(0, 1));
        assertEquals(this.newMutableCollectionWith(2, 2, 2), collection1);
    }

    @Test
    public void removeAll_iterable()
    {
        MutableIntCollection collection = this.classUnderTest();
        assertFalse(collection.removeAll(this.newMutableCollectionWith()));
        assertFalse(collection.removeAll(this.newMutableCollectionWith(-1)));
        assertEquals(this.newMutableCollectionWith(1, 2, 3), collection);
        assertTrue(collection.removeAll(this.newMutableCollectionWith(1, 5)));
        assertEquals(this.newMutableCollectionWith(2, 3), collection);
        MutableIntCollection collection1 = this.classUnderTest();
        assertTrue(collection1.removeAll(this.newMutableCollectionWith(3, 2)));
        assertEquals(this.newMutableCollectionWith(1), collection1);

        MutableIntCollection collection2 = this.newWith(0, 1, 1, 2, 2, 2, 3);
        assertFalse(collection2.removeAll(new IntArrayList()));
        assertTrue(collection2.removeAll(IntArrayList.newListWith(0, 1)));
        assertEquals(this.newMutableCollectionWith(2, 2, 2, 3), collection2);
        assertFalse(collection2.removeAll(IntArrayList.newListWith(0)));
        assertTrue(collection2.removeAll(IntArrayList.newListWith(2)));
        assertEquals(this.newMutableCollectionWith(3), collection2);

        MutableIntCollection collection3 = this.newWith(0, 1, 1, 2, 2, 2);
        assertTrue(collection3.removeAll(IntHashBag.newBagWith(0, 1, 1)));
        assertEquals(this.newMutableCollectionWith(2, 2, 2), collection3);
    }

    @Test
    public void retainAll()
    {
        MutableIntCollection collection = this.classUnderTest();
        assertFalse(collection.retainAll(1, 2, 3));
        assertEquals(this.newMutableCollectionWith(1, 2, 3), collection);
        assertTrue(collection.retainAll(1, 2, 5));
        assertEquals(this.newMutableCollectionWith(1, 2), collection);

        MutableIntCollection collection1 = this.classUnderTest();
        assertTrue(collection1.retainAll(-3, 1));
        assertEquals(this.newMutableCollectionWith(1), collection1);
        assertTrue(collection1.retainAll(-1));
        Verify.assertEmpty(collection1);

        MutableIntCollection collection2 = this.newWith(0, 1, 1, 2, 2, 2, 3, 3, 3);
        assertFalse(collection2.retainAll(0, 1, 2, 3));
        assertTrue(collection2.retainAll(0, 1, 3));
        assertEquals(this.newMutableCollectionWith(0, 1, 1, 3, 3, 3), collection2);
        assertFalse(collection2.retainAll(0, 1, 3));
        assertTrue(collection2.retainAll(5, 3));
        assertEquals(this.newMutableCollectionWith(3, 3, 3), collection2);

        MutableIntCollection collection3 = this.newWith(0, 1, 1, 2, 2, 2);
        assertTrue(collection3.retainAll(2, 8, 8, 2));
        assertEquals(this.newMutableCollectionWith(2, 2, 2), collection3);

        MutableIntCollection collection4 = this.classUnderTest();
        assertTrue(collection4.retainAll());
        Verify.assertEmpty(collection4);
    }

    @Test
    public void retainAll_iterable()
    {
        MutableIntCollection collection = this.classUnderTest();
        assertFalse(collection.retainAll(this.newMutableCollectionWith(1, 2, 3)));
        assertEquals(this.newMutableCollectionWith(1, 2, 3), collection);
        assertTrue(collection.retainAll(this.newMutableCollectionWith(1, 2, 5)));
        assertEquals(this.newMutableCollectionWith(1, 2), collection);

        MutableIntCollection collection1 = this.classUnderTest();
        assertTrue(collection1.retainAll(this.newMutableCollectionWith(-3, 1)));
        assertEquals(this.newMutableCollectionWith(1), collection1);
        assertTrue(collection1.retainAll(this.newMutableCollectionWith(-1)));
        Verify.assertEmpty(collection1);

        MutableIntCollection collection2 = this.newWith(0, 1, 1, 2, 2, 2, 3, 3, 3);
        assertFalse(collection2.retainAll(this.newMutableCollectionWith(0, 1, 2, 3)));
        assertTrue(collection2.retainAll(IntArrayList.newListWith(0, 1, 3)));
        assertEquals(this.newMutableCollectionWith(0, 1, 1, 3, 3, 3), collection2);
        assertFalse(collection2.retainAll(IntArrayList.newListWith(0, 1, 3)));
        assertTrue(collection2.retainAll(IntArrayList.newListWith(5, 3)));
        assertEquals(this.newMutableCollectionWith(3, 3, 3), collection2);

        MutableIntCollection collection3 = this.newWith(0, 1, 1, 2, 2, 2);
        assertTrue(collection3.retainAll(IntHashBag.newBagWith(2, 8, 8, 2)));
        assertEquals(this.newMutableCollectionWith(2, 2, 2), collection3);

        MutableIntCollection collection4 = this.classUnderTest();
        assertTrue(collection4.retainAll(new IntArrayList()));
        Verify.assertEmpty(collection4);
    }

    @Test
    public void with()
    {
        MutableIntCollection emptyCollection = this.newWith();
        MutableIntCollection collection = emptyCollection.with(1);
        MutableIntCollection collection0 = this.newWith().with(1).with(2);
        MutableIntCollection collection1 = this.newWith().with(1).with(2).with(3);
        MutableIntCollection collection2 = this.newWith().with(1).with(2).with(3).with(4);
        MutableIntCollection collection3 = this.newWith().with(1).with(2).with(3).with(4).with(5);
        assertSame(emptyCollection, collection);
        assertEquals(this.newMutableCollectionWith(1), collection);
        assertEquals(this.newMutableCollectionWith(1, 2), collection0);
        assertEquals(this.newMutableCollectionWith(1, 2, 3), collection1);
        assertEquals(this.newMutableCollectionWith(1, 2, 3, 4), collection2);
        assertEquals(this.newMutableCollectionWith(1, 2, 3, 4, 5), collection3);
    }

    @Test
    public void withAll()
    {
        MutableIntCollection emptyCollection = this.newWith();
        MutableIntCollection collection = emptyCollection.withAll(this.newMutableCollectionWith(1));
        MutableIntCollection collection0 = this.newWith().withAll(this.newMutableCollectionWith(1, 2));
        MutableIntCollection collection1 = this.newWith().withAll(this.newMutableCollectionWith(1, 2, 3));
        MutableIntCollection collection2 = this.newWith().withAll(this.newMutableCollectionWith(1, 2, 3, 4));
        MutableIntCollection collection3 = this.newWith().withAll(this.newMutableCollectionWith(1, 2, 3, 4, 5));
        assertSame(emptyCollection, collection);
        assertEquals(this.newMutableCollectionWith(1), collection);
        assertEquals(this.newMutableCollectionWith(1, 2), collection0);
        assertEquals(this.classUnderTest(), collection1);
        assertEquals(this.newMutableCollectionWith(1, 2, 3, 4), collection2);
        assertEquals(this.newMutableCollectionWith(1, 2, 3, 4, 5), collection3);
    }

    @Test
    public void without()
    {
        MutableIntCollection collection = this.newWith(1, 2, 3, 4, 5);
        assertSame(collection, collection.without(9));
        assertEquals(this.newMutableCollectionWith(1, 2, 3, 4, 5), collection.without(9));
        assertEquals(this.newMutableCollectionWith(2, 3, 4, 5), collection.without(1));
        assertEquals(this.newMutableCollectionWith(3, 4, 5), collection.without(2));
        assertEquals(this.newMutableCollectionWith(4, 5), collection.without(3));
        assertEquals(this.newMutableCollectionWith(5), collection.without(4));
        assertEquals(this.newMutableCollectionWith(), collection.without(5));
        assertEquals(this.newMutableCollectionWith(), collection.without(6));
    }

    @Test
    public void withoutAll()
    {
        MutableIntCollection collection = this.newWith(1, 2, 3, 4, 5);
        assertSame(collection, collection.withoutAll(this.newMutableCollectionWith(8, 9)));
        assertEquals(this.newMutableCollectionWith(1, 2, 3, 4, 5), collection.withoutAll(this.newMutableCollectionWith(8, 9)));
        assertEquals(this.newMutableCollectionWith(2, 3, 4), collection.withoutAll(this.newMutableCollectionWith(1, 5)));
        assertEquals(this.newMutableCollectionWith(3, 4), collection.withoutAll(this.newMutableCollectionWith(2, 20)));
        assertEquals(this.newMutableCollectionWith(), collection.withoutAll(this.newMutableCollectionWith(3, 4)));
        assertEquals(this.newMutableCollectionWith(), collection.withoutAll(this.newMutableCollectionWith(9)));

        MutableIntCollection collection1 = this.newWith(0, 1, 1, 2, 2, 2);
        assertEquals(this.newMutableCollectionWith(2, 2, 2), collection1.withoutAll(IntHashBag.newBagWith(0, 1)));
    }

    @Test
    public void asSynchronized()
    {
        MutableIntCollection collection = this.classUnderTest();
        assertEquals(collection, collection.asSynchronized());
        Verify.assertInstanceOf(this.newWith(1, 2, 3).asSynchronized().getClass(), this.classUnderTest().asSynchronized());

        MutableIntCollection collection1 = this.newWith(1, 2, 2, 3, 3, 3);
        MutableIntCollection synchronizedCollection = this.newWith(1, 2, 2, 3, 3, 3).asSynchronized();
        Verify.assertInstanceOf(synchronizedCollection.getClass(), collection1.asSynchronized());
        assertEquals(synchronizedCollection, collection1.asSynchronized());
    }

    @Test
    public void asUnmodifiable()
    {
        Verify.assertInstanceOf(this.newWith(1, 2, 3).asUnmodifiable().getClass(), this.classUnderTest().asUnmodifiable());
        assertEquals(this.newWith(1, 2, 3).asUnmodifiable(), this.classUnderTest().asUnmodifiable());

        MutableIntCollection collection = this.newWith(1, 2, 2, 3, 3, 3);
        MutableIntCollection unmodifiableCollection = this.newWith(1, 2, 2, 3, 3, 3).asUnmodifiable();
        Verify.assertInstanceOf(unmodifiableCollection.getClass(), collection.asUnmodifiable());
        assertEquals(unmodifiableCollection, collection.asUnmodifiable());
    }

    @Test
    public void intIterator_with_remove()
    {
        MutableIntCollection intIterable = this.newWith(0, 1, 31, 32);
        MutableIntIterator iterator = intIterable.intIterator();
        while (iterator.hasNext())
        {
            iterator.next();
            iterator.remove();
        }
        Verify.assertEmpty(intIterable);
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    @Test
    public void intIterator_throws_for_remove_before_next()
    {
        MutableIntCollection intIterable = this.classUnderTest();
        MutableIntIterator iterator = intIterable.intIterator();
        assertTrue(iterator.hasNext());
        assertThrows(IllegalStateException.class, iterator::remove);
    }

    @Test
    public void intIterator_throws_for_consecutive_remove()
    {
        MutableIntCollection intIterable = this.classUnderTest();
        MutableIntIterator iterator = intIterable.intIterator();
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
