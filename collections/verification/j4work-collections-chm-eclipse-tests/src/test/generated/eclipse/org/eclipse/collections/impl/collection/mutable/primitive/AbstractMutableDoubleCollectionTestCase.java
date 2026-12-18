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

import org.eclipse.collections.api.collection.primitive.MutableDoubleCollection;
import org.eclipse.collections.api.iterator.MutableDoubleIterator;
import org.eclipse.collections.impl.bag.mutable.primitive.DoubleHashBag;
import org.eclipse.collections.impl.block.factory.primitive.DoublePredicates;
import org.eclipse.collections.impl.list.mutable.primitive.DoubleArrayList;
import org.eclipse.collections.impl.test.Verify;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotSame;

/**
 * Abstract JUnit test for {@link MutableDoubleCollection}s
 * This file was automatically generated from template file abstractMutablePrimitiveCollectionTestCase.stg.
 */
public abstract class AbstractMutableDoubleCollectionTestCase extends AbstractDoubleIterableTestCase
{
    @Override
    protected abstract MutableDoubleCollection classUnderTest();

    @Override
    protected abstract MutableDoubleCollection newWith(double... elements);

    @Override
    protected abstract MutableDoubleCollection newMutableCollectionWith(double... elements);

    @Test
    public void clear()
    {
        MutableDoubleCollection emptyCollection = this.newWith();
        emptyCollection.clear();
        Verify.assertSize(0, emptyCollection);

        MutableDoubleCollection collection = this.classUnderTest();
        collection.clear();
        Verify.assertEmpty(collection);
        Verify.assertSize(0, collection);
        assertFalse(collection.contains(0.0));
        assertFalse(collection.contains(1.0));
        assertFalse(collection.contains(2.0));
        assertFalse(collection.contains(3.0));

        MutableDoubleCollection collection1 = this.newWith(0.0, 1.0, 31.0, 32.0);
        collection1.clear();
        Verify.assertEmpty(collection1);
        Verify.assertSize(0, collection1);
        assertFalse(collection1.contains(0.0));
        assertFalse(collection1.contains(1.0));
        assertFalse(collection1.contains(31.0));
        assertFalse(collection1.contains(32.0));

        MutableDoubleCollection collection2 = this.newWith(0.0, 1.0, 1.0, 2.0, 2.0, 2.0);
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
        MutableDoubleCollection collection = this.newWith(14.0, 2.0, 30.0, 31.0, 32.0, 35.0, 0.0, 1.0);
        assertFalse(collection.contains(29.0));
        assertFalse(collection.contains(49.0));

        double[] numbers = {14.0, 2.0, 30.0, 31.0, 32.0, 35.0, 0.0, 1.0};
        for (double number : numbers)
        {
            assertTrue(collection.contains(number));
            assertTrue(collection.remove(number));
            assertFalse(collection.contains(number));
        }

        assertFalse(collection.contains(-1.0));
        assertFalse(collection.contains(29.0));
        assertFalse(collection.contains(49.0));
    }

    @Test
    public void add()
    {
        MutableDoubleCollection emptyCollection = this.newWith();
        assertTrue(emptyCollection.add(1.0));
        assertEquals(this.newMutableCollectionWith(1.0), emptyCollection);
        MutableDoubleCollection collection = this.classUnderTest();
        assertTrue(collection.add(4.0));
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0, 4.0), collection);
    }

    @Test
    public void addAllArray()
    {
        MutableDoubleCollection collection = this.classUnderTest();
        assertFalse(collection.addAll());
        assertTrue(collection.addAll(4.0, 5.0, 6.0));
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0, 4.0, 5.0, 6.0), collection);
    }

    @Test
    public void addAllIterable()
    {
        MutableDoubleCollection collection = this.classUnderTest();
        assertFalse(collection.addAll(this.newMutableCollectionWith()));
        assertTrue(collection.addAll(this.newMutableCollectionWith(4.0, 5.0, 6.0)));
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0, 4.0, 5.0, 6.0), collection);
    }

    @Test
    public void remove()
    {
        MutableDoubleCollection collection = this.classUnderTest();
        assertFalse(collection.remove(-1.0));
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0), collection);
        assertTrue(collection.remove(3.0));
        assertEquals(this.newMutableCollectionWith(1.0, 2.0), collection);
    }

    @Test
    public void removeIf()
    {
        MutableDoubleCollection collection = this.classUnderTest();
        assertFalse(collection.removeIf(DoublePredicates.equal(-1.0)));
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0), collection);
        assertTrue(collection.removeIf(DoublePredicates.equal(2.0)));
        assertEquals(this.newMutableCollectionWith(1.0, 3.0), collection);
        assertTrue(collection.removeIf(DoublePredicates.greaterThan(1.0)));
        assertEquals(this.newMutableCollectionWith(1.0), collection);
        assertFalse(collection.removeIf(DoublePredicates.greaterThan(1.0)));
        assertEquals(this.newMutableCollectionWith(1.0), collection);
        assertTrue(collection.removeIf(DoublePredicates.alwaysTrue()));
        assertTrue(collection.isEmpty());
        assertFalse(collection.removeIf(DoublePredicates.alwaysTrue()));
        assertTrue(collection.isEmpty());

        collection = this.classUnderTest();
        assertTrue(collection.removeIf(DoublePredicates.alwaysTrue()));
        assertTrue(collection.isEmpty());

        collection = this.classUnderTest();
        assertFalse(collection.removeIf(DoublePredicates.alwaysFalse()));
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0), collection);

        collection = this.classUnderTest();
        assertTrue(collection.removeIf(DoublePredicates.greaterThan(1.0)));
        assertEquals(this.newMutableCollectionWith(1.0), collection);

        collection = this.classUnderTest();
        assertTrue(collection.removeIf(DoublePredicates.lessThan(3.0)));
        assertEquals(this.newMutableCollectionWith(3.0), collection);

        collection = this.classUnderTest();
        MutableDoubleCollection remove = this.newMutableCollectionWith(1.0, 3.0);
        assertTrue(collection.removeIf(remove::contains));
        assertEquals(this.newMutableCollectionWith(2.0), collection);

        collection = this.classUnderTest();
        remove = this.newMutableCollectionWith(2.0);
        assertTrue(collection.removeIf(remove::contains));
        assertEquals(this.newMutableCollectionWith(1.0, 3.0), collection);

        collection = this.newMutableCollectionWith(1.0, 3.0, 2.0, 5.0, 6.0, 4.0);
        remove = this.newMutableCollectionWith(2.0, 4.0, 6.0);
        assertTrue(collection.removeIf(remove::contains));
        assertEquals(this.newMutableCollectionWith(1.0, 3.0, 5.0), collection);

        collection = this.newMutableCollectionWith(1.0, 3.0, 2.0, 5.0, 6.0, 4.0);
        remove = this.newMutableCollectionWith(1.0, 3.0, 5.0);
        assertTrue(collection.removeIf(remove::contains));
        assertEquals(this.newMutableCollectionWith(2.0, 6.0, 4.0), collection);
    }

    @Test
    public void removeAll()
    {
        assertFalse(this.newWith().removeAll());
        assertFalse(this.newWith().removeAll(1.0));

        MutableDoubleCollection collection = this.classUnderTest();
        assertFalse(collection.removeAll());
        assertFalse(collection.removeAll(-1.0));
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0), collection);
        assertTrue(collection.removeAll(1.0, 5.0));
        assertEquals(this.newMutableCollectionWith(2.0, 3.0), collection);
        assertTrue(collection.removeAll(3.0, 2.0));
        assertEquals(this.newMutableCollectionWith(), collection);

        MutableDoubleCollection collection1 = this.newWith(0.0, 1.0, 1.0, 2.0, 2.0, 2.0);
        assertFalse(collection1.removeAll());
        assertTrue(collection1.removeAll(0.0, 1.0));
        assertEquals(this.newMutableCollectionWith(2.0, 2.0, 2.0), collection1);
    }

    @Test
    public void removeAll_iterable()
    {
        MutableDoubleCollection collection = this.classUnderTest();
        assertFalse(collection.removeAll(this.newMutableCollectionWith()));
        assertFalse(collection.removeAll(this.newMutableCollectionWith(-1.0)));
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0), collection);
        assertTrue(collection.removeAll(this.newMutableCollectionWith(1.0, 5.0)));
        assertEquals(this.newMutableCollectionWith(2.0, 3.0), collection);
        MutableDoubleCollection collection1 = this.classUnderTest();
        assertTrue(collection1.removeAll(this.newMutableCollectionWith(3.0, 2.0)));
        assertEquals(this.newMutableCollectionWith(1.0), collection1);

        MutableDoubleCollection collection2 = this.newWith(0.0, 1.0, 1.0, 2.0, 2.0, 2.0, 3.0);
        assertFalse(collection2.removeAll(new DoubleArrayList()));
        assertTrue(collection2.removeAll(DoubleArrayList.newListWith(0.0, 1.0)));
        assertEquals(this.newMutableCollectionWith(2.0, 2.0, 2.0, 3.0), collection2);
        assertFalse(collection2.removeAll(DoubleArrayList.newListWith(0.0)));
        assertTrue(collection2.removeAll(DoubleArrayList.newListWith(2.0)));
        assertEquals(this.newMutableCollectionWith(3.0), collection2);

        MutableDoubleCollection collection3 = this.newWith(0.0, 1.0, 1.0, 2.0, 2.0, 2.0);
        assertTrue(collection3.removeAll(DoubleHashBag.newBagWith(0.0, 1.0, 1.0)));
        assertEquals(this.newMutableCollectionWith(2.0, 2.0, 2.0), collection3);
    }

    @Test
    public void retainAll()
    {
        MutableDoubleCollection collection = this.classUnderTest();
        assertFalse(collection.retainAll(1.0, 2.0, 3.0));
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0), collection);
        assertTrue(collection.retainAll(1.0, 2.0, 5.0));
        assertEquals(this.newMutableCollectionWith(1.0, 2.0), collection);

        MutableDoubleCollection collection1 = this.classUnderTest();
        assertTrue(collection1.retainAll(-3.0, 1.0));
        assertEquals(this.newMutableCollectionWith(1.0), collection1);
        assertTrue(collection1.retainAll(-1.0));
        Verify.assertEmpty(collection1);

        MutableDoubleCollection collection2 = this.newWith(0.0, 1.0, 1.0, 2.0, 2.0, 2.0, 3.0, 3.0, 3.0);
        assertFalse(collection2.retainAll(0.0, 1.0, 2.0, 3.0));
        assertTrue(collection2.retainAll(0.0, 1.0, 3.0));
        assertEquals(this.newMutableCollectionWith(0.0, 1.0, 1.0, 3.0, 3.0, 3.0), collection2);
        assertFalse(collection2.retainAll(0.0, 1.0, 3.0));
        assertTrue(collection2.retainAll(5.0, 3.0));
        assertEquals(this.newMutableCollectionWith(3.0, 3.0, 3.0), collection2);

        MutableDoubleCollection collection3 = this.newWith(0.0, 1.0, 1.0, 2.0, 2.0, 2.0);
        assertTrue(collection3.retainAll(2.0, 8.0, 8.0, 2.0));
        assertEquals(this.newMutableCollectionWith(2.0, 2.0, 2.0), collection3);

        MutableDoubleCollection collection4 = this.classUnderTest();
        assertTrue(collection4.retainAll());
        Verify.assertEmpty(collection4);
    }

    @Test
    public void retainAll_iterable()
    {
        MutableDoubleCollection collection = this.classUnderTest();
        assertFalse(collection.retainAll(this.newMutableCollectionWith(1.0, 2.0, 3.0)));
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0), collection);
        assertTrue(collection.retainAll(this.newMutableCollectionWith(1.0, 2.0, 5.0)));
        assertEquals(this.newMutableCollectionWith(1.0, 2.0), collection);

        MutableDoubleCollection collection1 = this.classUnderTest();
        assertTrue(collection1.retainAll(this.newMutableCollectionWith(-3.0, 1.0)));
        assertEquals(this.newMutableCollectionWith(1.0), collection1);
        assertTrue(collection1.retainAll(this.newMutableCollectionWith(-1.0)));
        Verify.assertEmpty(collection1);

        MutableDoubleCollection collection2 = this.newWith(0.0, 1.0, 1.0, 2.0, 2.0, 2.0, 3.0, 3.0, 3.0);
        assertFalse(collection2.retainAll(this.newMutableCollectionWith(0.0, 1.0, 2.0, 3.0)));
        assertTrue(collection2.retainAll(DoubleArrayList.newListWith(0.0, 1.0, 3.0)));
        assertEquals(this.newMutableCollectionWith(0.0, 1.0, 1.0, 3.0, 3.0, 3.0), collection2);
        assertFalse(collection2.retainAll(DoubleArrayList.newListWith(0.0, 1.0, 3.0)));
        assertTrue(collection2.retainAll(DoubleArrayList.newListWith(5.0, 3.0)));
        assertEquals(this.newMutableCollectionWith(3.0, 3.0, 3.0), collection2);

        MutableDoubleCollection collection3 = this.newWith(0.0, 1.0, 1.0, 2.0, 2.0, 2.0);
        assertTrue(collection3.retainAll(DoubleHashBag.newBagWith(2.0, 8.0, 8.0, 2.0)));
        assertEquals(this.newMutableCollectionWith(2.0, 2.0, 2.0), collection3);

        MutableDoubleCollection collection4 = this.classUnderTest();
        assertTrue(collection4.retainAll(new DoubleArrayList()));
        Verify.assertEmpty(collection4);
    }

    @Test
    public void with()
    {
        MutableDoubleCollection emptyCollection = this.newWith();
        MutableDoubleCollection collection = emptyCollection.with(1.0);
        MutableDoubleCollection collection0 = this.newWith().with(1.0).with(2.0);
        MutableDoubleCollection collection1 = this.newWith().with(1.0).with(2.0).with(3.0);
        MutableDoubleCollection collection2 = this.newWith().with(1.0).with(2.0).with(3.0).with(4.0);
        MutableDoubleCollection collection3 = this.newWith().with(1.0).with(2.0).with(3.0).with(4.0).with(5.0);
        assertSame(emptyCollection, collection);
        assertEquals(this.newMutableCollectionWith(1.0), collection);
        assertEquals(this.newMutableCollectionWith(1.0, 2.0), collection0);
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0), collection1);
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0, 4.0), collection2);
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0, 4.0, 5.0), collection3);
    }

    @Test
    public void withAll()
    {
        MutableDoubleCollection emptyCollection = this.newWith();
        MutableDoubleCollection collection = emptyCollection.withAll(this.newMutableCollectionWith(1.0));
        MutableDoubleCollection collection0 = this.newWith().withAll(this.newMutableCollectionWith(1.0, 2.0));
        MutableDoubleCollection collection1 = this.newWith().withAll(this.newMutableCollectionWith(1.0, 2.0, 3.0));
        MutableDoubleCollection collection2 = this.newWith().withAll(this.newMutableCollectionWith(1.0, 2.0, 3.0, 4.0));
        MutableDoubleCollection collection3 = this.newWith().withAll(this.newMutableCollectionWith(1.0, 2.0, 3.0, 4.0, 5.0));
        assertSame(emptyCollection, collection);
        assertEquals(this.newMutableCollectionWith(1.0), collection);
        assertEquals(this.newMutableCollectionWith(1.0, 2.0), collection0);
        assertEquals(this.classUnderTest(), collection1);
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0, 4.0), collection2);
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0, 4.0, 5.0), collection3);
    }

    @Test
    public void without()
    {
        MutableDoubleCollection collection = this.newWith(1.0, 2.0, 3.0, 4.0, 5.0);
        assertSame(collection, collection.without(9.0));
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0, 4.0, 5.0), collection.without(9.0));
        assertEquals(this.newMutableCollectionWith(2.0, 3.0, 4.0, 5.0), collection.without(1.0));
        assertEquals(this.newMutableCollectionWith(3.0, 4.0, 5.0), collection.without(2.0));
        assertEquals(this.newMutableCollectionWith(4.0, 5.0), collection.without(3.0));
        assertEquals(this.newMutableCollectionWith(5.0), collection.without(4.0));
        assertEquals(this.newMutableCollectionWith(), collection.without(5.0));
        assertEquals(this.newMutableCollectionWith(), collection.without(6.0));
    }

    @Test
    public void withoutAll()
    {
        MutableDoubleCollection collection = this.newWith(1.0, 2.0, 3.0, 4.0, 5.0);
        assertSame(collection, collection.withoutAll(this.newMutableCollectionWith(8.0, 9.0)));
        assertEquals(this.newMutableCollectionWith(1.0, 2.0, 3.0, 4.0, 5.0), collection.withoutAll(this.newMutableCollectionWith(8.0, 9.0)));
        assertEquals(this.newMutableCollectionWith(2.0, 3.0, 4.0), collection.withoutAll(this.newMutableCollectionWith(1.0, 5.0)));
        assertEquals(this.newMutableCollectionWith(3.0, 4.0), collection.withoutAll(this.newMutableCollectionWith(2.0, 20.0)));
        assertEquals(this.newMutableCollectionWith(), collection.withoutAll(this.newMutableCollectionWith(3.0, 4.0)));
        assertEquals(this.newMutableCollectionWith(), collection.withoutAll(this.newMutableCollectionWith(9.0)));

        MutableDoubleCollection collection1 = this.newWith(0.0, 1.0, 1.0, 2.0, 2.0, 2.0);
        assertEquals(this.newMutableCollectionWith(2.0, 2.0, 2.0), collection1.withoutAll(DoubleHashBag.newBagWith(0.0, 1.0)));
    }

    @Test
    public void asSynchronized()
    {
        MutableDoubleCollection collection = this.classUnderTest();
        assertEquals(collection, collection.asSynchronized());
        Verify.assertInstanceOf(this.newWith(1.0, 2.0, 3.0).asSynchronized().getClass(), this.classUnderTest().asSynchronized());

        MutableDoubleCollection collection1 = this.newWith(1.0, 2.0, 2.0, 3.0, 3.0, 3.0);
        MutableDoubleCollection synchronizedCollection = this.newWith(1.0, 2.0, 2.0, 3.0, 3.0, 3.0).asSynchronized();
        Verify.assertInstanceOf(synchronizedCollection.getClass(), collection1.asSynchronized());
        assertEquals(synchronizedCollection, collection1.asSynchronized());
    }

    @Test
    public void asUnmodifiable()
    {
        Verify.assertInstanceOf(this.newWith(1.0, 2.0, 3.0).asUnmodifiable().getClass(), this.classUnderTest().asUnmodifiable());
        assertEquals(this.newWith(1.0, 2.0, 3.0).asUnmodifiable(), this.classUnderTest().asUnmodifiable());

        MutableDoubleCollection collection = this.newWith(1.0, 2.0, 2.0, 3.0, 3.0, 3.0);
        MutableDoubleCollection unmodifiableCollection = this.newWith(1.0, 2.0, 2.0, 3.0, 3.0, 3.0).asUnmodifiable();
        Verify.assertInstanceOf(unmodifiableCollection.getClass(), collection.asUnmodifiable());
        assertEquals(unmodifiableCollection, collection.asUnmodifiable());
    }

    @Test
    public void doubleIterator_with_remove()
    {
        MutableDoubleCollection doubleIterable = this.newWith(0.0, 1.0, 31.0, 32.0);
        MutableDoubleIterator iterator = doubleIterable.doubleIterator();
        while (iterator.hasNext())
        {
            iterator.next();
            iterator.remove();
        }
        Verify.assertEmpty(doubleIterable);
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    @Test
    public void doubleIterator_throws_for_remove_before_next()
    {
        MutableDoubleCollection doubleIterable = this.classUnderTest();
        MutableDoubleIterator iterator = doubleIterable.doubleIterator();
        assertTrue(iterator.hasNext());
        assertThrows(IllegalStateException.class, iterator::remove);
    }

    @Test
    public void doubleIterator_throws_for_consecutive_remove()
    {
        MutableDoubleCollection doubleIterable = this.classUnderTest();
        MutableDoubleIterator iterator = doubleIterable.doubleIterator();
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
