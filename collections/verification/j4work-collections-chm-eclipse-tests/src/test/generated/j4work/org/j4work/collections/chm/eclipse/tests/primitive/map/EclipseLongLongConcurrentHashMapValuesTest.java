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

import org.eclipse.collections.api.LongIterable;
import org.eclipse.collections.api.bag.Bag;
import org.eclipse.collections.api.block.function.primitive.LongToObjectFunction;
import org.eclipse.collections.api.collection.primitive.MutableLongCollection;
import org.eclipse.collections.api.iterator.LongIterator;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.impl.bag.mutable.HashBag;
import org.eclipse.collections.impl.block.factory.primitive.LongPredicates;
import org.eclipse.collections.impl.collection.mutable.primitive.AbstractMutableLongCollectionTestCase;
import org.eclipse.collections.impl.collection.mutable.primitive.SynchronizedLongCollection;
import org.eclipse.collections.impl.collection.mutable.primitive.UnmodifiableLongCollection;
import org.eclipse.collections.impl.factory.Lists;
import org.eclipse.collections.impl.factory.primitive.LongBags;
import org.eclipse.collections.impl.list.mutable.primitive.LongArrayList;
import org.eclipse.collections.impl.test.Verify;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongLongConcurrentHashMap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Runs the abstract test chain of Eclipse Collections for the values of a long-to-long map, ending in
 * {@code AbstractMutableLongCollectionTestCase}, against
 * {@link EclipseLongLongConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete
 * {@code LongLongHashMapValuesTest}, which tests Eclipse's map class and is not copied.
 * It supplies the factories of that class with the same elements and repeats every inherited test that
 * the Eclipse class overrides, each with the lines of its template.
 */
public class EclipseLongLongConcurrentHashMapValuesTest extends AbstractMutableLongCollectionTestCase {

    @Override
    protected MutableLongCollection classUnderTest() {
        return EclipseLongLongConcurrentHashMap.newWithKeysValues((long) 1, (long) 1, (long) 2, (long) 2,
                (long) 3, (long) 3).values();
    }

    @Override
    protected MutableLongCollection newWith(long... elements) {
        EclipseLongLongConcurrentHashMap map = new EclipseLongLongConcurrentHashMap();
        for (int i = 0; i < elements.length; i++) {
            map.put(i, elements[i]);
        }
        return map.values();
    }

    @Override
    protected MutableLongCollection newMutableCollectionWith(long... elements) {
        return this.newWith(elements);
    }

    @Override
    protected Bag<Long> newObjectCollectionWith(Long... elements) {
        return HashBag.newBagWith(elements);
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 85-101.
    @Override
    @Test
    public void longIterator() {
        MutableLongCollection bag = this.newWith((long) 0, (long) 1, (long) 2, (long) 3);
        LongArrayList list = LongArrayList.newListWith((long) 0, (long) 1, (long) 2, (long) 3);
        LongIterator iterator = bag.longIterator();
        for (int i = 0; i < 4; i++) {
            assertTrue(iterator.hasNext());
            assertTrue(list.remove(iterator.next()));
        }
        Verify.assertEmpty(list);
        assertFalse(iterator.hasNext());

        assertThrows(NoSuchElementException.class, iterator::next);
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 103-108.
    @Override
    @Test
    public void addAllIterable() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().addAll(new LongArrayList()));
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 110-115.
    @Override
    @Test
    public void add() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().add((long) 0));
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 118-123.
    @Override
    @Test
    public void addAllArray() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().addAll((long) 0, (long) 1));
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 125-130.
    @Override
    @Test
    public void with() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().with((long) 0));
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 132-137.
    @Override
    @Test
    public void without() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().without((long) 0));
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 139-144.
    @Override
    @Test
    public void withAll() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().withAll(new LongArrayList()));
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 146-151.
    @Override
    @Test
    public void withoutAll() {
        assertThrows(UnsupportedOperationException.class,
                () -> this.classUnderTest().withoutAll(new LongArrayList()));
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 153-166.
    @Override
    @Test
    public void remove() {
        EclipseLongLongConcurrentHashMap map = EclipseLongLongConcurrentHashMap.newWithKeysValues((long) 1,
                (long) 1, (long) 2, (long) 2, (long) 3, (long) 3);
        MutableLongCollection collection = map.values();
        assertTrue(collection.remove((long) 3));
        assertFalse(collection.contains((long) 3));
        assertTrue(collection.contains((long) 1));
        assertTrue(collection.contains((long) 2));
        assertFalse(map.contains((long) 3));
        assertTrue(map.contains((long) 1));
        assertTrue(map.contains((long) 2));
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 168-182.
    @Override
    @Test
    public void removeIf() {
        EclipseLongLongConcurrentHashMap map = EclipseLongLongConcurrentHashMap.newWithKeysValues((long) 1,
                (long) 1, (long) 2, (long) 2, (long) 3, (long) 3);
        MutableLongCollection collection = map.values();
        assertTrue(collection.removeIf(LongPredicates.equal((long) 3)));
        assertFalse(collection.contains((long) 3));
        assertTrue(collection.contains((long) 1));
        assertTrue(collection.contains((long) 2));
        assertFalse(map.contains((long) 3));
        assertTrue(map.contains((long) 1));
        assertTrue(map.contains((long) 2));
        assertFalse(collection.removeIf(LongPredicates.equal((long) 3)));
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 187-194.
    @Override
    @Test
    public void asSynchronized() {
        MutableLongCollection collection = this.classUnderTest();
        Verify.assertInstanceOf(SynchronizedLongCollection.class, collection.asSynchronized());
        assertTrue(collection.asSynchronized().containsAll(this.classUnderTest()));
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 196-203.
    @Override
    @Test
    public void asUnmodifiable() {
        MutableLongCollection collection = this.classUnderTest();
        Verify.assertInstanceOf(UnmodifiableLongCollection.class, collection.asUnmodifiable());
        assertTrue(collection.asUnmodifiable().containsAll(this.classUnderTest()));
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 205-243.
    @Override
    @Test
    public void removeAll() {
        assertFalse(this.newWith().removeAll());
        assertFalse(this.newWith().removeAll((long) 1));

        EclipseLongLongConcurrentHashMap map = EclipseLongLongConcurrentHashMap.newWithKeysValues((long) 1,
                (long) 1, (long) 2, (long) 2, (long) 3, (long) 3);
        MutableLongCollection collection = map.values();
        assertFalse(collection.removeAll());

        assertTrue(collection.removeAll((long) 1, (long) 5));
        assertFalse(collection.contains((long) 1));
        assertTrue(collection.contains((long) 2));
        assertTrue(collection.contains((long) 3));
        assertFalse(map.contains((long) 1));
        assertTrue(map.contains((long) 2));
        assertTrue(map.contains((long) 3));

        assertTrue(collection.removeAll((long) 3, (long) 2));
        assertTrue(collection.isEmpty());
        assertFalse(collection.contains((long) 1));
        assertFalse(collection.contains((long) 2));
        assertFalse(collection.contains((long) 3));
        assertFalse(map.contains((long) 1));
        assertFalse(map.contains((long) 2));
        assertFalse(map.contains((long) 3));
        assertTrue(map.isEmpty());

        map = EclipseLongLongConcurrentHashMap.newWithKeysValues((long) 0, (long) 0, (long) 2, (long) 2, (long) 3,
                (long) 3);
        collection = map.values();
        assertTrue(collection.removeAll((long) 0, (long) 5));
        assertFalse(collection.contains((long) 0));
        assertTrue(collection.contains((long) 2));
        assertTrue(collection.contains((long) 3));
        assertFalse(map.contains((long) 0));
        assertTrue(map.contains((long) 2));
        assertTrue(map.contains((long) 3));
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 245-273.
    @Override
    @Test
    public void removeAll_iterable() {
        assertFalse(this.newWith().removeAll(new LongArrayList()));
        assertFalse(this.newWith().removeAll(LongArrayList.newListWith((long) 1)));

        EclipseLongLongConcurrentHashMap map = EclipseLongLongConcurrentHashMap.newWithKeysValues((long) 1,
                (long) 1, (long) 2, (long) 2, (long) 3, (long) 3);
        MutableLongCollection collection = map.values();
        assertFalse(collection.removeAll());

        assertTrue(collection.removeAll(LongArrayList.newListWith((long) 1, (long) 5)));
        assertFalse(collection.contains((long) 1));
        assertTrue(collection.contains((long) 2));
        assertTrue(collection.contains((long) 3));
        assertFalse(map.contains((long) 1));
        assertTrue(map.contains((long) 2));
        assertTrue(map.contains((long) 3));

        assertTrue(collection.removeAll(LongArrayList.newListWith((long) 3, (long) 2)));
        assertTrue(collection.isEmpty());
        assertFalse(collection.contains((long) 1));
        assertFalse(collection.contains((long) 2));
        assertFalse(collection.contains((long) 3));
        assertFalse(map.contains((long) 1));
        assertFalse(map.contains((long) 2));
        assertFalse(map.contains((long) 3));
        assertTrue(map.isEmpty());
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 275-335.
    @Override
    @Test
    public void retainAll() {
        assertFalse(this.newWith().retainAll());
        assertFalse(this.newWith().retainAll((long) 1));

        EclipseLongLongConcurrentHashMap map = EclipseLongLongConcurrentHashMap.newWithKeysValues((long) 0,
                (long) 0, (long) 1, (long) 1, (long) 2, (long) 2, (long) 3, (long) 3);
        MutableLongCollection collection = map.values();
        assertFalse(collection.retainAll((long) 0, (long) 1, (long) 2, (long) 3));

        assertTrue(collection.retainAll((long) 0, (long) 2, (long) 3, (long) 5));
        assertTrue(collection.contains((long) 0));
        assertFalse(collection.contains((long) 1));
        assertTrue(collection.contains((long) 2));
        assertTrue(collection.contains((long) 3));
        assertFalse(collection.contains((long) 5));
        assertTrue(map.contains((long) 0));
        assertFalse(map.contains((long) 1));
        assertTrue(map.contains((long) 2));
        assertTrue(map.contains((long) 3));
        assertFalse(map.contains((long) 5));

        assertTrue(collection.retainAll((long) 2, (long) 3, (long) 5));
        assertFalse(collection.contains((long) 0));
        assertFalse(collection.contains((long) 1));
        assertTrue(collection.contains((long) 2));
        assertTrue(collection.contains((long) 3));
        assertFalse(collection.contains((long) 5));
        assertFalse(map.contains((long) 0));
        assertFalse(map.contains((long) 1));
        assertTrue(map.contains((long) 2));
        assertTrue(map.contains((long) 3));
        assertFalse(map.contains((long) 5));

        assertTrue(collection.retainAll((long) 3, (long) 5));
        assertFalse(collection.contains((long) 0));
        assertFalse(collection.contains((long) 1));
        assertFalse(collection.contains((long) 2));
        assertTrue(collection.contains((long) 3));
        assertFalse(collection.contains((long) 5));
        assertFalse(map.contains((long) 0));
        assertFalse(map.contains((long) 1));
        assertFalse(map.contains((long) 2));
        assertTrue(map.contains((long) 3));
        assertFalse(map.contains((long) 5));

        assertTrue(collection.retainAll((long) 0, (long) 0, (long) 1));
        assertTrue(collection.isEmpty());
        assertFalse(collection.contains((long) 0));
        assertFalse(collection.contains((long) 1));
        assertFalse(collection.contains((long) 2));
        assertFalse(collection.contains((long) 3));
        assertFalse(collection.contains((long) 5));
        assertFalse(map.contains((long) 0));
        assertFalse(map.contains((long) 1));
        assertFalse(map.contains((long) 2));
        assertFalse(map.contains((long) 3));
        assertFalse(map.contains((long) 5));
        assertTrue(map.isEmpty());
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 337-397.
    @Override
    @Test
    public void retainAll_iterable() {
        assertFalse(this.newWith().retainAll(new LongArrayList()));
        assertFalse(this.newWith().retainAll(LongArrayList.newListWith((long) 1)));

        EclipseLongLongConcurrentHashMap map = EclipseLongLongConcurrentHashMap.newWithKeysValues((long) 0,
                (long) 0, (long) 1, (long) 1, (long) 2, (long) 2, (long) 3, (long) 3);
        MutableLongCollection collection = map.values();
        assertFalse(collection.retainAll(LongArrayList.newListWith((long) 0, (long) 1, (long) 2, (long) 3)));

        assertTrue(collection.retainAll(LongArrayList.newListWith((long) 0, (long) 2, (long) 3, (long) 5)));
        assertTrue(collection.contains((long) 0));
        assertFalse(collection.contains((long) 1));
        assertTrue(collection.contains((long) 2));
        assertTrue(collection.contains((long) 3));
        assertFalse(collection.contains((long) 5));
        assertTrue(map.contains((long) 0));
        assertFalse(map.contains((long) 1));
        assertTrue(map.contains((long) 2));
        assertTrue(map.contains((long) 3));
        assertFalse(map.contains((long) 5));

        assertTrue(collection.retainAll(LongArrayList.newListWith((long) 2, (long) 3, (long) 5)));
        assertFalse(collection.contains((long) 0));
        assertFalse(collection.contains((long) 1));
        assertTrue(collection.contains((long) 2));
        assertTrue(collection.contains((long) 3));
        assertFalse(collection.contains((long) 5));
        assertFalse(map.contains((long) 0));
        assertFalse(map.contains((long) 1));
        assertTrue(map.contains((long) 2));
        assertTrue(map.contains((long) 3));
        assertFalse(map.contains((long) 5));

        assertTrue(collection.retainAll(LongArrayList.newListWith((long) 3, (long) 5)));
        assertFalse(collection.contains((long) 0));
        assertFalse(collection.contains((long) 1));
        assertFalse(collection.contains((long) 2));
        assertTrue(collection.contains((long) 3));
        assertFalse(collection.contains((long) 5));
        assertFalse(map.contains((long) 0));
        assertFalse(map.contains((long) 1));
        assertFalse(map.contains((long) 2));
        assertTrue(map.contains((long) 3));
        assertFalse(map.contains((long) 5));

        assertTrue(collection.retainAll(LongArrayList.newListWith((long) 0, (long) 0, (long) 1)));
        assertTrue(collection.isEmpty());
        assertFalse(collection.contains((long) 0));
        assertFalse(collection.contains((long) 1));
        assertFalse(collection.contains((long) 2));
        assertFalse(collection.contains((long) 3));
        assertFalse(collection.contains((long) 5));
        assertFalse(map.contains((long) 0));
        assertFalse(map.contains((long) 1));
        assertFalse(map.contains((long) 2));
        assertFalse(map.contains((long) 3));
        assertFalse(map.contains((long) 5));
        assertTrue(map.isEmpty());
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 399-430.
    @Override
    @Test
    public void clear() {
        MutableLongCollection emptyCollection = this.newWith();
        emptyCollection.clear();
        Verify.assertSize(0, emptyCollection);

        EclipseLongLongConcurrentHashMap map = EclipseLongLongConcurrentHashMap.newWithKeysValues((long) 1,
                (long) 1, (long) 2, (long) 2, (long) 3, (long) 3);
        MutableLongCollection collection = map.values();
        collection.clear();
        Verify.assertEmpty(collection);
        Verify.assertEmpty(map);
        Verify.assertSize(0, collection);
        assertFalse(collection.contains((long) 0));
        assertFalse(collection.contains((long) 1));
        assertFalse(collection.contains((long) 2));
        assertFalse(collection.contains((long) 3));

        MutableLongCollection collection1 = this.newWith((long) 0, (long) 1, (long) 31, (long) 32);
        collection1.clear();
        Verify.assertEmpty(collection1);
        Verify.assertSize(0, collection1);
        assertFalse(collection1.contains((long) 0));
        assertFalse(collection1.contains((long) 1));
        assertFalse(collection1.contains((long) 31));
        assertFalse(collection1.contains((long) 32));

        MutableLongCollection collection2 = this.newWith((long) 0, (long) 1, (long) 2);
        collection2.clear();
        Verify.assertSize(0, collection2);
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 432-450.
    @Override
    @Test
    public void contains() {
        MutableLongCollection collection = this.newWith((long) 14, (long) 2, (long) 30, (long) 31,
                (long) 32, (long) 35, (long) 0, (long) 1);
        assertFalse(collection.contains((long) 29));
        assertFalse(collection.contains((long) 49));

        long[] numbers = {(long) 14, (long) 2, (long) 30, (long) 31, (long) 32, (long) 35, (long) 0,
                (long) 1};
        for (long number : numbers) {
            assertTrue(collection.contains(number));
            assertTrue(collection.remove(number));
            assertFalse(collection.contains(number));
        }

        assertFalse(collection.contains((long) 29));
        assertFalse(collection.contains((long) 49));
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 452-459.
    @Override
    @Test
    public void reject() {
        LongIterable iterable = this.classUnderTest();
        Verify.assertSize(0, iterable.reject(LongPredicates.lessThan((long) 4)));
        Verify.assertSize(1, iterable.reject(LongPredicates.lessThan((long) 3)));
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 461-468.
    @Override
    @Test
    public void select() {
        LongIterable iterable = this.classUnderTest();
        Verify.assertSize(3, iterable.select(LongPredicates.lessThan((long) 4)));
        Verify.assertSize(2, iterable.select(LongPredicates.lessThan((long) 3)));
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 470-480.
    @Override
    @Test
    public void collect() {
        LongToObjectFunction<Long> function = (long parameter) -> parameter - 1;
        assertEquals(this.newObjectCollectionWith((long) 0, (long) 1, (long) 2).toBag(), this.newWith((long) 1,
                (long) 2, (long) 3).collect(function).toBag());
        LongIterable iterable = this.newWith((long) 1, (long) 2, (long) 3);
        assertEquals(this.newObjectCollectionWith((long) 0, (long) 1, (long) 2).toBag(),
                iterable.collect(function).toBag());
        assertEquals(this.newObjectCollectionWith(), this.newWith().collect(function));
        assertEquals(this.newObjectCollectionWith((long) 2), this.newWith((long) 3).collect(function));
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 482-526.
    @Override
    @Test
    public void makeString() {
        assertEquals("1", this.newWith((long) 1).makeString("/"));
        assertEquals("31", this.newWith((long) 31).makeString());
        assertEquals("32", this.newWith((long) 32).makeString());
        assertEquals("", this.newWith().makeString());
        assertEquals("", this.newWith().makeString("/"));
        assertEquals("[]", this.newWith().makeString("[", ", ", "]"));

        LongIterable iterable1 = this.newWith((long) 0, (long) 31);
        assertTrue(
                iterable1.makeString().equals("0, 31")
                        || iterable1.makeString().equals("31, 0"), iterable1.makeString());

        LongIterable iterable2 = this.newWith((long) 31, (long) 32);
        assertTrue(
                iterable2.makeString("[", "/", "]").equals("[31/32]")
                        || iterable2.makeString("[", "/", "]").equals("[32/31]"), iterable2.makeString("[", "/", "]"));

        LongIterable iterable3 = this.newWith((long) 32, (long) 33);
        assertTrue(
                iterable3.makeString("/").equals("32/33")
                        || iterable3.makeString("/").equals("33/32"), iterable3.makeString("/"));

        LongIterable iterable4 = this.newWith((long) 1, (long) 2);
        assertTrue("1, 2".equals(iterable4.makeString())
                || "2, 1".equals(iterable4.makeString()));
        assertTrue("1/2".equals(iterable4.makeString("/"))
                || "2/1".equals(iterable4.makeString("/")));
        assertTrue("[1/2]".equals(iterable4.makeString("[", "/", "]"))
                || "[2/1]".equals(iterable4.makeString("[", "/", "]")));

        LongIterable iterable5 = this.newWith((long) 0, (long) 1);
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

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 528-592.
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
        this.newWith((long) 1).appendString(appendable1);
        assertEquals("1", appendable1.toString());
        StringBuilder appendable2 = new StringBuilder();

        LongIterable iterable = this.newWith((long) 1, (long) 2);
        iterable.appendString(appendable2);
        assertTrue("1, 2".equals(appendable2.toString())
                || "2, 1".equals(appendable2.toString()));
        StringBuilder appendable3 = new StringBuilder();
        iterable.appendString(appendable3, "/");
        assertTrue("1/2".equals(appendable3.toString())
                || "2/1".equals(appendable3.toString()));

        StringBuilder appendable5 = new StringBuilder();
        this.newWith((long) 31).appendString(appendable5);
        assertEquals("31", appendable5.toString());

        StringBuilder appendable6 = new StringBuilder();
        this.newWith((long) 32).appendString(appendable6);
        assertEquals("32", appendable6.toString());

        StringBuilder appendable7 = new StringBuilder();
        LongIterable iterable1 = this.newWith((long) 0, (long) 31);
        iterable1.appendString(appendable7);
        assertTrue("0, 31".equals(appendable7.toString())
                || "31, 0".equals(appendable7.toString()), appendable7.toString());

        StringBuilder appendable8 = new StringBuilder();
        LongIterable iterable2 = this.newWith((long) 31, (long) 32);
        iterable2.appendString(appendable8, "/");
        assertTrue("31/32".equals(appendable8.toString())
                || "32/31".equals(appendable8.toString()), appendable8.toString());

        StringBuilder appendable9 = new StringBuilder();
        LongIterable iterable4 = this.newWith((long) 32, (long) 33);
        iterable4.appendString(appendable9, "[", "/", "]");
        assertTrue("[32/33]".equals(appendable9.toString())
                || "[33/32]".equals(appendable9.toString()), appendable9.toString());

        StringBuilder appendable10 = new StringBuilder();
        LongIterable iterable5 = this.newWith((long) 0, (long) 1);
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

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 594-599.
    @Override
    @Test
    public void testEquals() {
        //Testing equals() is not applicable for MutableLongCollection.
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 601-605.
    @Override
    public void testToString() {
        //Testing toString() is not applicable for MutableLongCollection.
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 607-611.
    @Override
    public void testHashCode() {
        //Testing hashCode() is not applicable for MutableLongCollection.
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 613-617.
    @Override
    public void newCollection() {
        //Testing newCollection() is not applicable for MutableLongCollection.
    }

    // As Eclipse's LongLongHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 619-653.
    @Override
    @Test
    public void chunk() {
        LongIterable iterable = this.classUnderTest();
        assertEquals(
                Lists.mutable.with(
                        LongBags.mutable.with((long) 1),
                        LongBags.mutable.with((long) 2),
                        LongBags.mutable.with((long) 3)).toSet(),
                iterable.chunk(1).toSet());

        MutableSet<LongIterable> chunked = iterable.chunk(2).toSet();
        assertTrue(
                Lists.mutable.with(
                        LongBags.mutable.with((long) 1, (long) 2),
                        LongBags.mutable.with((long) 3)).toSet().equals(chunked)
                || Lists.mutable.with(
                        LongBags.mutable.with((long) 2, (long) 3),
                        LongBags.mutable.with((long) 1)).toSet().equals(chunked)
                || Lists.mutable.with(
                        LongBags.mutable.with((long) 1, (long) 3),
                        LongBags.mutable.with((long) 2)).toSet().equals(chunked));

        assertEquals(
                Lists.mutable.with(
                        LongBags.mutable.with((long) 1, (long) 2, (long) 3)).toSet(),
                iterable.chunk(3).toSet());
        assertEquals(
                Lists.mutable.with(LongBags.mutable.with((long) 1, (long) 2, (long) 3)).toSet(),
                iterable.chunk(4).toSet());

        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(0));
        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(-1));
    }


}
