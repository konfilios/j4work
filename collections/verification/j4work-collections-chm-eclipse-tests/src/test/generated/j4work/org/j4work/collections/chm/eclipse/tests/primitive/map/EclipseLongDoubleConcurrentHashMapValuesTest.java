// Generated; do not edit by hand.

/*
 * Copyright (c) 2026 the j4work-collections authors.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.j4work.collections.chm.eclipse.tests.primitive.map;

import java.util.NoSuchElementException;

import org.eclipse.collections.api.DoubleIterable;
import org.eclipse.collections.api.bag.Bag;
import org.eclipse.collections.api.block.function.primitive.DoubleToObjectFunction;
import org.eclipse.collections.api.collection.primitive.MutableDoubleCollection;
import org.eclipse.collections.api.iterator.DoubleIterator;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.impl.bag.mutable.HashBag;
import org.eclipse.collections.impl.block.factory.primitive.DoublePredicates;
import org.eclipse.collections.impl.collection.mutable.primitive.AbstractMutableDoubleCollectionTestCase;
import org.eclipse.collections.impl.collection.mutable.primitive.SynchronizedDoubleCollection;
import org.eclipse.collections.impl.collection.mutable.primitive.UnmodifiableDoubleCollection;
import org.eclipse.collections.impl.factory.Lists;
import org.eclipse.collections.impl.factory.primitive.DoubleBags;
import org.eclipse.collections.impl.list.mutable.primitive.DoubleArrayList;
import org.eclipse.collections.impl.test.Verify;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongDoubleConcurrentHashMap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Runs the abstract test chain of Eclipse Collections for the values of a long-to-double map, ending in
 * {@code AbstractMutableDoubleCollectionTestCase}, against
 * {@link EclipseLongDoubleConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete
 * {@code LongDoubleHashMapValuesTest}, which tests Eclipse's map class and is not copied.
 * It supplies the factories of that class with the same elements and repeats every inherited test that
 * the Eclipse class overrides, each with the lines of its template.
 */
public class EclipseLongDoubleConcurrentHashMapValuesTest extends AbstractMutableDoubleCollectionTestCase {

    @Override
    protected MutableDoubleCollection classUnderTest() {
        return EclipseLongDoubleConcurrentHashMap.newWithKeysValues((long) 1, (double) 1, (long) 2, (double) 2,
                (long) 3, (double) 3).values();
    }

    @Override
    protected MutableDoubleCollection newWith(double... elements) {
        EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap();
        for (int i = 0; i < elements.length; i++) {
            map.put(i, elements[i]);
        }
        return map.values();
    }

    @Override
    protected MutableDoubleCollection newMutableCollectionWith(double... elements) {
        return this.newWith(elements);
    }

    @Override
    protected Bag<Double> newObjectCollectionWith(Double... elements) {
        return HashBag.newBagWith(elements);
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 85-101.
    @Override
    @Test
    public void doubleIterator() {
        MutableDoubleCollection bag = this.newWith((double) 0, (double) 1, (double) 2, (double) 3);
        DoubleArrayList list = DoubleArrayList.newListWith((double) 0, (double) 1, (double) 2, (double) 3);
        DoubleIterator iterator = bag.doubleIterator();
        for (int i = 0; i < 4; i++) {
            assertTrue(iterator.hasNext());
            assertTrue(list.remove(iterator.next()));
        }
        Verify.assertEmpty(list);
        assertFalse(iterator.hasNext());

        assertThrows(NoSuchElementException.class, iterator::next);
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 103-108.
    @Override
    @Test
    public void addAllIterable() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().addAll(new DoubleArrayList()));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 110-115.
    @Override
    @Test
    public void add() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().add((double) 0));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 118-123.
    @Override
    @Test
    public void addAllArray() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().addAll((double) 0, (double) 1));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 125-130.
    @Override
    @Test
    public void with() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().with((double) 0));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 132-137.
    @Override
    @Test
    public void without() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().without((double) 0));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 139-144.
    @Override
    @Test
    public void withAll() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().withAll(new DoubleArrayList()));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 146-151.
    @Override
    @Test
    public void withoutAll() {
        assertThrows(UnsupportedOperationException.class,
                () -> this.classUnderTest().withoutAll(new DoubleArrayList()));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 153-166.
    @Override
    @Test
    public void remove() {
        EclipseLongDoubleConcurrentHashMap map = EclipseLongDoubleConcurrentHashMap.newWithKeysValues((long) 1,
                (double) 1, (long) 2, (double) 2, (long) 3, (double) 3);
        MutableDoubleCollection collection = map.values();
        assertTrue(collection.remove((double) 3));
        assertFalse(collection.contains((double) 3));
        assertTrue(collection.contains((double) 1));
        assertTrue(collection.contains((double) 2));
        assertFalse(map.contains((double) 3));
        assertTrue(map.contains((double) 1));
        assertTrue(map.contains((double) 2));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 168-182.
    @Override
    @Test
    public void removeIf() {
        EclipseLongDoubleConcurrentHashMap map = EclipseLongDoubleConcurrentHashMap.newWithKeysValues((long) 1,
                (double) 1, (long) 2, (double) 2, (long) 3, (double) 3);
        MutableDoubleCollection collection = map.values();
        assertTrue(collection.removeIf(DoublePredicates.equal((double) 3)));
        assertFalse(collection.contains((double) 3));
        assertTrue(collection.contains((double) 1));
        assertTrue(collection.contains((double) 2));
        assertFalse(map.contains((double) 3));
        assertTrue(map.contains((double) 1));
        assertTrue(map.contains((double) 2));
        assertFalse(collection.removeIf(DoublePredicates.equal((double) 3)));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 187-194.
    @Override
    @Test
    public void asSynchronized() {
        MutableDoubleCollection collection = this.classUnderTest();
        Verify.assertInstanceOf(SynchronizedDoubleCollection.class, collection.asSynchronized());
        assertTrue(collection.asSynchronized().containsAll(this.classUnderTest()));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 196-203.
    @Override
    @Test
    public void asUnmodifiable() {
        MutableDoubleCollection collection = this.classUnderTest();
        Verify.assertInstanceOf(UnmodifiableDoubleCollection.class, collection.asUnmodifiable());
        assertTrue(collection.asUnmodifiable().containsAll(this.classUnderTest()));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 205-243.
    @Override
    @Test
    public void removeAll() {
        assertFalse(this.newWith().removeAll());
        assertFalse(this.newWith().removeAll((double) 1));

        EclipseLongDoubleConcurrentHashMap map = EclipseLongDoubleConcurrentHashMap.newWithKeysValues((long) 1,
                (double) 1, (long) 2, (double) 2, (long) 3, (double) 3);
        MutableDoubleCollection collection = map.values();
        assertFalse(collection.removeAll());

        assertTrue(collection.removeAll((double) 1, (double) 5));
        assertFalse(collection.contains((double) 1));
        assertTrue(collection.contains((double) 2));
        assertTrue(collection.contains((double) 3));
        assertFalse(map.contains((double) 1));
        assertTrue(map.contains((double) 2));
        assertTrue(map.contains((double) 3));

        assertTrue(collection.removeAll((double) 3, (double) 2));
        assertTrue(collection.isEmpty());
        assertFalse(collection.contains((double) 1));
        assertFalse(collection.contains((double) 2));
        assertFalse(collection.contains((double) 3));
        assertFalse(map.contains((double) 1));
        assertFalse(map.contains((double) 2));
        assertFalse(map.contains((double) 3));
        assertTrue(map.isEmpty());

        map = EclipseLongDoubleConcurrentHashMap.newWithKeysValues((long) 0, (double) 0, (long) 2, (double) 2, (long) 3,
                (double) 3);
        collection = map.values();
        assertTrue(collection.removeAll((double) 0, (double) 5));
        assertFalse(collection.contains((double) 0));
        assertTrue(collection.contains((double) 2));
        assertTrue(collection.contains((double) 3));
        assertFalse(map.contains((double) 0));
        assertTrue(map.contains((double) 2));
        assertTrue(map.contains((double) 3));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 245-273.
    @Override
    @Test
    public void removeAll_iterable() {
        assertFalse(this.newWith().removeAll(new DoubleArrayList()));
        assertFalse(this.newWith().removeAll(DoubleArrayList.newListWith((double) 1)));

        EclipseLongDoubleConcurrentHashMap map = EclipseLongDoubleConcurrentHashMap.newWithKeysValues((long) 1,
                (double) 1, (long) 2, (double) 2, (long) 3, (double) 3);
        MutableDoubleCollection collection = map.values();
        assertFalse(collection.removeAll());

        assertTrue(collection.removeAll(DoubleArrayList.newListWith((double) 1, (double) 5)));
        assertFalse(collection.contains((double) 1));
        assertTrue(collection.contains((double) 2));
        assertTrue(collection.contains((double) 3));
        assertFalse(map.contains((double) 1));
        assertTrue(map.contains((double) 2));
        assertTrue(map.contains((double) 3));

        assertTrue(collection.removeAll(DoubleArrayList.newListWith((double) 3, (double) 2)));
        assertTrue(collection.isEmpty());
        assertFalse(collection.contains((double) 1));
        assertFalse(collection.contains((double) 2));
        assertFalse(collection.contains((double) 3));
        assertFalse(map.contains((double) 1));
        assertFalse(map.contains((double) 2));
        assertFalse(map.contains((double) 3));
        assertTrue(map.isEmpty());
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 275-335.
    @Override
    @Test
    public void retainAll() {
        assertFalse(this.newWith().retainAll());
        assertFalse(this.newWith().retainAll((double) 1));

        EclipseLongDoubleConcurrentHashMap map = EclipseLongDoubleConcurrentHashMap.newWithKeysValues((long) 0,
                (double) 0, (long) 1, (double) 1, (long) 2, (double) 2, (long) 3, (double) 3);
        MutableDoubleCollection collection = map.values();
        assertFalse(collection.retainAll((double) 0, (double) 1, (double) 2, (double) 3));

        assertTrue(collection.retainAll((double) 0, (double) 2, (double) 3, (double) 5));
        assertTrue(collection.contains((double) 0));
        assertFalse(collection.contains((double) 1));
        assertTrue(collection.contains((double) 2));
        assertTrue(collection.contains((double) 3));
        assertFalse(collection.contains((double) 5));
        assertTrue(map.contains((double) 0));
        assertFalse(map.contains((double) 1));
        assertTrue(map.contains((double) 2));
        assertTrue(map.contains((double) 3));
        assertFalse(map.contains((double) 5));

        assertTrue(collection.retainAll((double) 2, (double) 3, (double) 5));
        assertFalse(collection.contains((double) 0));
        assertFalse(collection.contains((double) 1));
        assertTrue(collection.contains((double) 2));
        assertTrue(collection.contains((double) 3));
        assertFalse(collection.contains((double) 5));
        assertFalse(map.contains((double) 0));
        assertFalse(map.contains((double) 1));
        assertTrue(map.contains((double) 2));
        assertTrue(map.contains((double) 3));
        assertFalse(map.contains((double) 5));

        assertTrue(collection.retainAll((double) 3, (double) 5));
        assertFalse(collection.contains((double) 0));
        assertFalse(collection.contains((double) 1));
        assertFalse(collection.contains((double) 2));
        assertTrue(collection.contains((double) 3));
        assertFalse(collection.contains((double) 5));
        assertFalse(map.contains((double) 0));
        assertFalse(map.contains((double) 1));
        assertFalse(map.contains((double) 2));
        assertTrue(map.contains((double) 3));
        assertFalse(map.contains((double) 5));

        assertTrue(collection.retainAll((double) 0, (double) 0, (double) 1));
        assertTrue(collection.isEmpty());
        assertFalse(collection.contains((double) 0));
        assertFalse(collection.contains((double) 1));
        assertFalse(collection.contains((double) 2));
        assertFalse(collection.contains((double) 3));
        assertFalse(collection.contains((double) 5));
        assertFalse(map.contains((double) 0));
        assertFalse(map.contains((double) 1));
        assertFalse(map.contains((double) 2));
        assertFalse(map.contains((double) 3));
        assertFalse(map.contains((double) 5));
        assertTrue(map.isEmpty());
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 337-397.
    @Override
    @Test
    public void retainAll_iterable() {
        assertFalse(this.newWith().retainAll(new DoubleArrayList()));
        assertFalse(this.newWith().retainAll(DoubleArrayList.newListWith((double) 1)));

        EclipseLongDoubleConcurrentHashMap map = EclipseLongDoubleConcurrentHashMap.newWithKeysValues((long) 0,
                (double) 0, (long) 1, (double) 1, (long) 2, (double) 2, (long) 3, (double) 3);
        MutableDoubleCollection collection = map.values();
        assertFalse(collection.retainAll(DoubleArrayList.newListWith((double) 0, (double) 1, (double) 2, (double) 3)));

        assertTrue(collection.retainAll(DoubleArrayList.newListWith((double) 0, (double) 2, (double) 3, (double) 5)));
        assertTrue(collection.contains((double) 0));
        assertFalse(collection.contains((double) 1));
        assertTrue(collection.contains((double) 2));
        assertTrue(collection.contains((double) 3));
        assertFalse(collection.contains((double) 5));
        assertTrue(map.contains((double) 0));
        assertFalse(map.contains((double) 1));
        assertTrue(map.contains((double) 2));
        assertTrue(map.contains((double) 3));
        assertFalse(map.contains((double) 5));

        assertTrue(collection.retainAll(DoubleArrayList.newListWith((double) 2, (double) 3, (double) 5)));
        assertFalse(collection.contains((double) 0));
        assertFalse(collection.contains((double) 1));
        assertTrue(collection.contains((double) 2));
        assertTrue(collection.contains((double) 3));
        assertFalse(collection.contains((double) 5));
        assertFalse(map.contains((double) 0));
        assertFalse(map.contains((double) 1));
        assertTrue(map.contains((double) 2));
        assertTrue(map.contains((double) 3));
        assertFalse(map.contains((double) 5));

        assertTrue(collection.retainAll(DoubleArrayList.newListWith((double) 3, (double) 5)));
        assertFalse(collection.contains((double) 0));
        assertFalse(collection.contains((double) 1));
        assertFalse(collection.contains((double) 2));
        assertTrue(collection.contains((double) 3));
        assertFalse(collection.contains((double) 5));
        assertFalse(map.contains((double) 0));
        assertFalse(map.contains((double) 1));
        assertFalse(map.contains((double) 2));
        assertTrue(map.contains((double) 3));
        assertFalse(map.contains((double) 5));

        assertTrue(collection.retainAll(DoubleArrayList.newListWith((double) 0, (double) 0, (double) 1)));
        assertTrue(collection.isEmpty());
        assertFalse(collection.contains((double) 0));
        assertFalse(collection.contains((double) 1));
        assertFalse(collection.contains((double) 2));
        assertFalse(collection.contains((double) 3));
        assertFalse(collection.contains((double) 5));
        assertFalse(map.contains((double) 0));
        assertFalse(map.contains((double) 1));
        assertFalse(map.contains((double) 2));
        assertFalse(map.contains((double) 3));
        assertFalse(map.contains((double) 5));
        assertTrue(map.isEmpty());
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 399-430.
    @Override
    @Test
    public void clear() {
        MutableDoubleCollection emptyCollection = this.newWith();
        emptyCollection.clear();
        Verify.assertSize(0, emptyCollection);

        EclipseLongDoubleConcurrentHashMap map = EclipseLongDoubleConcurrentHashMap.newWithKeysValues((long) 1,
                (double) 1, (long) 2, (double) 2, (long) 3, (double) 3);
        MutableDoubleCollection collection = map.values();
        collection.clear();
        Verify.assertEmpty(collection);
        Verify.assertEmpty(map);
        Verify.assertSize(0, collection);
        assertFalse(collection.contains((double) 0));
        assertFalse(collection.contains((double) 1));
        assertFalse(collection.contains((double) 2));
        assertFalse(collection.contains((double) 3));

        MutableDoubleCollection collection1 = this.newWith((double) 0, (double) 1, (double) 31, (double) 32);
        collection1.clear();
        Verify.assertEmpty(collection1);
        Verify.assertSize(0, collection1);
        assertFalse(collection1.contains((double) 0));
        assertFalse(collection1.contains((double) 1));
        assertFalse(collection1.contains((double) 31));
        assertFalse(collection1.contains((double) 32));

        MutableDoubleCollection collection2 = this.newWith((double) 0, (double) 1, (double) 2);
        collection2.clear();
        Verify.assertSize(0, collection2);
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 432-450.
    @Override
    @Test
    public void contains() {
        MutableDoubleCollection collection = this.newWith((double) 14, (double) 2, (double) 30, (double) 31,
                (double) 32, (double) 35, (double) 0, (double) 1);
        assertFalse(collection.contains((double) 29));
        assertFalse(collection.contains((double) 49));

        double[] numbers = {(double) 14, (double) 2, (double) 30, (double) 31, (double) 32, (double) 35, (double) 0,
                (double) 1};
        for (double number : numbers) {
            assertTrue(collection.contains(number));
            assertTrue(collection.remove(number));
            assertFalse(collection.contains(number));
        }

        assertFalse(collection.contains((double) 29));
        assertFalse(collection.contains((double) 49));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 452-459.
    @Override
    @Test
    public void reject() {
        DoubleIterable iterable = this.classUnderTest();
        Verify.assertSize(0, iterable.reject(DoublePredicates.lessThan((double) 4)));
        Verify.assertSize(1, iterable.reject(DoublePredicates.lessThan((double) 3)));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 461-468.
    @Override
    @Test
    public void select() {
        DoubleIterable iterable = this.classUnderTest();
        Verify.assertSize(3, iterable.select(DoublePredicates.lessThan((double) 4)));
        Verify.assertSize(2, iterable.select(DoublePredicates.lessThan((double) 3)));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 470-480.
    @Override
    @Test
    public void collect() {
        DoubleToObjectFunction<Double> function = (double parameter) -> parameter - 1;
        assertEquals(this.newObjectCollectionWith((double) 0, (double) 1, (double) 2).toBag(), this.newWith((double) 1,
                (double) 2, (double) 3).collect(function).toBag());
        DoubleIterable iterable = this.newWith((double) 1, (double) 2, (double) 3);
        assertEquals(this.newObjectCollectionWith((double) 0, (double) 1, (double) 2).toBag(),
                iterable.collect(function).toBag());
        assertEquals(this.newObjectCollectionWith(), this.newWith().collect(function));
        assertEquals(this.newObjectCollectionWith((double) 2), this.newWith((double) 3).collect(function));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 482-526.
    @Override
    @Test
    public void makeString() {
        assertEquals("1.0", this.newWith((double) 1).makeString("/"));
        assertEquals("31.0", this.newWith((double) 31).makeString());
        assertEquals("32.0", this.newWith((double) 32).makeString());
        assertEquals("", this.newWith().makeString());
        assertEquals("", this.newWith().makeString("/"));
        assertEquals("[]", this.newWith().makeString("[", ", ", "]"));

        DoubleIterable iterable1 = this.newWith((double) 0, (double) 31);
        assertTrue(
                iterable1.makeString().equals("0.0, 31.0")
                        || iterable1.makeString().equals("31.0, 0.0"), iterable1.makeString());

        DoubleIterable iterable2 = this.newWith((double) 31, (double) 32);
        assertTrue(
                iterable2.makeString("[", "/", "]").equals("[31.0/32.0]")
                        || iterable2.makeString("[", "/", "]").equals("[32.0/31.0]"), iterable2.makeString("[", "/",
                                "]"));

        DoubleIterable iterable3 = this.newWith((double) 32, (double) 33);
        assertTrue(
                iterable3.makeString("/").equals("32.0/33.0")
                        || iterable3.makeString("/").equals("33.0/32.0"), iterable3.makeString("/"));

        DoubleIterable iterable4 = this.newWith((double) 1, (double) 2);
        assertTrue("1.0, 2.0".equals(iterable4.makeString())
                || "2.0, 1.0".equals(iterable4.makeString()));
        assertTrue("1.0/2.0".equals(iterable4.makeString("/"))
                || "2.0/1.0".equals(iterable4.makeString("/")));
        assertTrue("[1.0/2.0]".equals(iterable4.makeString("[", "/", "]"))
                || "[2.0/1.0]".equals(iterable4.makeString("[", "/", "]")));

        DoubleIterable iterable5 = this.newWith((double) 0, (double) 1);
        assertTrue(
                iterable5.makeString().equals("0.0, 1.0")
                        || iterable5.makeString().equals("1.0, 0.0"), iterable5.makeString());
        assertTrue(
                iterable5.makeString("[", "/", "]").equals("[0.0/1.0]")
                        || iterable5.makeString("[", "/", "]").equals("[1.0/0.0]"), iterable5.makeString("[", "/",
                                "]"));
        assertTrue(
                iterable5.makeString("/").equals("0.0/1.0")
                        || iterable5.makeString("/").equals("1.0/0.0"), iterable5.makeString("/"));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 528-592.
    @Override
    @Test
    public void appendString() {
        StringBuilder appendable = new StringBuilder();
        this.newWith().appendString(appendable);
        assertEquals("", appendable.toString());
        this.newWith().appendString(appendable, "/");
        assertEquals("", appendable.toString());
        this.newWith().appendString(appendable, "[", ", ", "]");
        assertEquals("[]", appendable.toString());
        StringBuilder appendable1 = new StringBuilder();
        this.newWith((double) 1).appendString(appendable1);
        assertEquals("1.0", appendable1.toString());
        StringBuilder appendable2 = new StringBuilder();

        DoubleIterable iterable = this.newWith((double) 1, (double) 2);
        iterable.appendString(appendable2);
        assertTrue("1.0, 2.0".equals(appendable2.toString())
                || "2.0, 1.0".equals(appendable2.toString()));
        StringBuilder appendable3 = new StringBuilder();
        iterable.appendString(appendable3, "/");
        assertTrue("1.0/2.0".equals(appendable3.toString())
                || "2.0/1.0".equals(appendable3.toString()));

        StringBuilder appendable5 = new StringBuilder();
        this.newWith((double) 31).appendString(appendable5);
        assertEquals("31.0", appendable5.toString());

        StringBuilder appendable6 = new StringBuilder();
        this.newWith((double) 32).appendString(appendable6);
        assertEquals("32.0", appendable6.toString());

        StringBuilder appendable7 = new StringBuilder();
        DoubleIterable iterable1 = this.newWith((double) 0, (double) 31);
        iterable1.appendString(appendable7);
        assertTrue("0.0, 31.0".equals(appendable7.toString())
                || "31.0, 0.0".equals(appendable7.toString()), appendable7.toString());

        StringBuilder appendable8 = new StringBuilder();
        DoubleIterable iterable2 = this.newWith((double) 31, (double) 32);
        iterable2.appendString(appendable8, "/");
        assertTrue("31.0/32.0".equals(appendable8.toString())
                || "32.0/31.0".equals(appendable8.toString()), appendable8.toString());

        StringBuilder appendable9 = new StringBuilder();
        DoubleIterable iterable4 = this.newWith((double) 32, (double) 33);
        iterable4.appendString(appendable9, "[", "/", "]");
        assertTrue("[32.0/33.0]".equals(appendable9.toString())
                || "[33.0/32.0]".equals(appendable9.toString()), appendable9.toString());

        StringBuilder appendable10 = new StringBuilder();
        DoubleIterable iterable5 = this.newWith((double) 0, (double) 1);
        iterable5.appendString(appendable10);
        assertTrue("0.0, 1.0".equals(appendable10.toString())
                || "1.0, 0.0".equals(appendable10.toString()), appendable10.toString());
        StringBuilder appendable11 = new StringBuilder();
        iterable5.appendString(appendable11, "/");
        assertTrue("0.0/1.0".equals(appendable11.toString())
                || "1.0/0.0".equals(appendable11.toString()), appendable11.toString());
        StringBuilder appendable12 = new StringBuilder();
        iterable5.appendString(appendable12, "[", "/", "]");
        assertTrue("[0.0/1.0]".equals(appendable12.toString())
                || "[1.0/0.0]".equals(appendable12.toString()), appendable12.toString());
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 594-599.
    @Override
    @Test
    public void testEquals() {
        //Testing equals() is not applicable for MutableDoubleCollection.
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 601-605.
    @Override
    public void testToString() {
        //Testing toString() is not applicable for MutableDoubleCollection.
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 607-611.
    @Override
    public void testHashCode() {
        //Testing hashCode() is not applicable for MutableDoubleCollection.
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 613-617.
    @Override
    public void newCollection() {
        //Testing newCollection() is not applicable for MutableDoubleCollection.
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 619-653.
    @Override
    @Test
    public void chunk() {
        DoubleIterable iterable = this.classUnderTest();
        assertEquals(
                Lists.mutable.with(
                        DoubleBags.mutable.with((double) 1),
                        DoubleBags.mutable.with((double) 2),
                        DoubleBags.mutable.with((double) 3)).toSet(),
                iterable.chunk(1).toSet());

        MutableSet<DoubleIterable> chunked = iterable.chunk(2).toSet();
        assertTrue(
                Lists.mutable.with(
                        DoubleBags.mutable.with((double) 1, (double) 2),
                        DoubleBags.mutable.with((double) 3)).toSet().equals(chunked)
                || Lists.mutable.with(
                        DoubleBags.mutable.with((double) 2, (double) 3),
                        DoubleBags.mutable.with((double) 1)).toSet().equals(chunked)
                || Lists.mutable.with(
                        DoubleBags.mutable.with((double) 1, (double) 3),
                        DoubleBags.mutable.with((double) 2)).toSet().equals(chunked));

        assertEquals(
                Lists.mutable.with(
                        DoubleBags.mutable.with((double) 1, (double) 2, (double) 3)).toSet(),
                iterable.chunk(3).toSet());
        assertEquals(
                Lists.mutable.with(DoubleBags.mutable.with((double) 1, (double) 2, (double) 3)).toSet(),
                iterable.chunk(4).toSet());

        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(0));
        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(-1));
    }

    // As Eclipse's LongDoubleHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 663-668.
    @Override
    @Test
    public void testEquals_NaN() {
        //Testing equals() is not applicable for MutableDoubleCollection.
    }

}
