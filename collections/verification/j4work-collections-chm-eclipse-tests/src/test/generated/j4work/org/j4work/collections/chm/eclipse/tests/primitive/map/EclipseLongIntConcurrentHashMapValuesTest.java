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

import org.eclipse.collections.api.IntIterable;
import org.eclipse.collections.api.bag.Bag;
import org.eclipse.collections.api.block.function.primitive.IntToObjectFunction;
import org.eclipse.collections.api.collection.primitive.MutableIntCollection;
import org.eclipse.collections.api.iterator.IntIterator;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.impl.bag.mutable.HashBag;
import org.eclipse.collections.impl.block.factory.primitive.IntPredicates;
import org.eclipse.collections.impl.collection.mutable.primitive.AbstractMutableIntCollectionTestCase;
import org.eclipse.collections.impl.collection.mutable.primitive.SynchronizedIntCollection;
import org.eclipse.collections.impl.collection.mutable.primitive.UnmodifiableIntCollection;
import org.eclipse.collections.impl.factory.Lists;
import org.eclipse.collections.impl.factory.primitive.IntBags;
import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;
import org.eclipse.collections.impl.test.Verify;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongIntConcurrentHashMap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Runs the abstract test chain of Eclipse Collections for the values of a long-to-int map, ending in
 * {@code AbstractMutableIntCollectionTestCase}, against
 * {@link EclipseLongIntConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete
 * {@code LongIntHashMapValuesTest}, which tests Eclipse's map class and is not copied.
 * It supplies the factories of that class with the same elements and repeats every inherited test that
 * the Eclipse class overrides, each with the lines of its template.
 */
public class EclipseLongIntConcurrentHashMapValuesTest extends AbstractMutableIntCollectionTestCase {

    @Override
    protected MutableIntCollection classUnderTest() {
        return EclipseLongIntConcurrentHashMap.newWithKeysValues((long) 1, (int) 1, (long) 2, (int) 2,
                (long) 3, (int) 3).values();
    }

    @Override
    protected MutableIntCollection newWith(int... elements) {
        EclipseLongIntConcurrentHashMap map = new EclipseLongIntConcurrentHashMap();
        for (int i = 0; i < elements.length; i++) {
            map.put(i, elements[i]);
        }
        return map.values();
    }

    @Override
    protected MutableIntCollection newMutableCollectionWith(int... elements) {
        return this.newWith(elements);
    }

    @Override
    protected Bag<Integer> newObjectCollectionWith(Integer... elements) {
        return HashBag.newBagWith(elements);
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 85-101.
    @Override
    @Test
    public void intIterator() {
        MutableIntCollection bag = this.newWith((int) 0, (int) 1, (int) 2, (int) 3);
        IntArrayList list = IntArrayList.newListWith((int) 0, (int) 1, (int) 2, (int) 3);
        IntIterator iterator = bag.intIterator();
        for (int i = 0; i < 4; i++) {
            assertTrue(iterator.hasNext());
            assertTrue(list.remove(iterator.next()));
        }
        Verify.assertEmpty(list);
        assertFalse(iterator.hasNext());

        assertThrows(NoSuchElementException.class, iterator::next);
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 103-108.
    @Override
    @Test
    public void addAllIterable() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().addAll(new IntArrayList()));
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 110-115.
    @Override
    @Test
    public void add() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().add((int) 0));
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 118-123.
    @Override
    @Test
    public void addAllArray() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().addAll((int) 0, (int) 1));
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 125-130.
    @Override
    @Test
    public void with() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().with((int) 0));
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 132-137.
    @Override
    @Test
    public void without() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().without((int) 0));
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 139-144.
    @Override
    @Test
    public void withAll() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().withAll(new IntArrayList()));
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 146-151.
    @Override
    @Test
    public void withoutAll() {
        assertThrows(UnsupportedOperationException.class,
                () -> this.classUnderTest().withoutAll(new IntArrayList()));
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 153-166.
    @Override
    @Test
    public void remove() {
        EclipseLongIntConcurrentHashMap map = EclipseLongIntConcurrentHashMap.newWithKeysValues((long) 1,
                (int) 1, (long) 2, (int) 2, (long) 3, (int) 3);
        MutableIntCollection collection = map.values();
        assertTrue(collection.remove((int) 3));
        assertFalse(collection.contains((int) 3));
        assertTrue(collection.contains((int) 1));
        assertTrue(collection.contains((int) 2));
        assertFalse(map.contains((int) 3));
        assertTrue(map.contains((int) 1));
        assertTrue(map.contains((int) 2));
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 168-182.
    @Override
    @Test
    public void removeIf() {
        EclipseLongIntConcurrentHashMap map = EclipseLongIntConcurrentHashMap.newWithKeysValues((long) 1,
                (int) 1, (long) 2, (int) 2, (long) 3, (int) 3);
        MutableIntCollection collection = map.values();
        assertTrue(collection.removeIf(IntPredicates.equal((int) 3)));
        assertFalse(collection.contains((int) 3));
        assertTrue(collection.contains((int) 1));
        assertTrue(collection.contains((int) 2));
        assertFalse(map.contains((int) 3));
        assertTrue(map.contains((int) 1));
        assertTrue(map.contains((int) 2));
        assertFalse(collection.removeIf(IntPredicates.equal((int) 3)));
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 187-194.
    @Override
    @Test
    public void asSynchronized() {
        MutableIntCollection collection = this.classUnderTest();
        Verify.assertInstanceOf(SynchronizedIntCollection.class, collection.asSynchronized());
        assertTrue(collection.asSynchronized().containsAll(this.classUnderTest()));
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 196-203.
    @Override
    @Test
    public void asUnmodifiable() {
        MutableIntCollection collection = this.classUnderTest();
        Verify.assertInstanceOf(UnmodifiableIntCollection.class, collection.asUnmodifiable());
        assertTrue(collection.asUnmodifiable().containsAll(this.classUnderTest()));
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 205-243.
    @Override
    @Test
    public void removeAll() {
        assertFalse(this.newWith().removeAll());
        assertFalse(this.newWith().removeAll((int) 1));

        EclipseLongIntConcurrentHashMap map = EclipseLongIntConcurrentHashMap.newWithKeysValues((long) 1,
                (int) 1, (long) 2, (int) 2, (long) 3, (int) 3);
        MutableIntCollection collection = map.values();
        assertFalse(collection.removeAll());

        assertTrue(collection.removeAll((int) 1, (int) 5));
        assertFalse(collection.contains((int) 1));
        assertTrue(collection.contains((int) 2));
        assertTrue(collection.contains((int) 3));
        assertFalse(map.contains((int) 1));
        assertTrue(map.contains((int) 2));
        assertTrue(map.contains((int) 3));

        assertTrue(collection.removeAll((int) 3, (int) 2));
        assertTrue(collection.isEmpty());
        assertFalse(collection.contains((int) 1));
        assertFalse(collection.contains((int) 2));
        assertFalse(collection.contains((int) 3));
        assertFalse(map.contains((int) 1));
        assertFalse(map.contains((int) 2));
        assertFalse(map.contains((int) 3));
        assertTrue(map.isEmpty());

        map = EclipseLongIntConcurrentHashMap.newWithKeysValues((long) 0, (int) 0, (long) 2, (int) 2, (long) 3,
                (int) 3);
        collection = map.values();
        assertTrue(collection.removeAll((int) 0, (int) 5));
        assertFalse(collection.contains((int) 0));
        assertTrue(collection.contains((int) 2));
        assertTrue(collection.contains((int) 3));
        assertFalse(map.contains((int) 0));
        assertTrue(map.contains((int) 2));
        assertTrue(map.contains((int) 3));
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 245-273.
    @Override
    @Test
    public void removeAll_iterable() {
        assertFalse(this.newWith().removeAll(new IntArrayList()));
        assertFalse(this.newWith().removeAll(IntArrayList.newListWith((int) 1)));

        EclipseLongIntConcurrentHashMap map = EclipseLongIntConcurrentHashMap.newWithKeysValues((long) 1,
                (int) 1, (long) 2, (int) 2, (long) 3, (int) 3);
        MutableIntCollection collection = map.values();
        assertFalse(collection.removeAll());

        assertTrue(collection.removeAll(IntArrayList.newListWith((int) 1, (int) 5)));
        assertFalse(collection.contains((int) 1));
        assertTrue(collection.contains((int) 2));
        assertTrue(collection.contains((int) 3));
        assertFalse(map.contains((int) 1));
        assertTrue(map.contains((int) 2));
        assertTrue(map.contains((int) 3));

        assertTrue(collection.removeAll(IntArrayList.newListWith((int) 3, (int) 2)));
        assertTrue(collection.isEmpty());
        assertFalse(collection.contains((int) 1));
        assertFalse(collection.contains((int) 2));
        assertFalse(collection.contains((int) 3));
        assertFalse(map.contains((int) 1));
        assertFalse(map.contains((int) 2));
        assertFalse(map.contains((int) 3));
        assertTrue(map.isEmpty());
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 275-335.
    @Override
    @Test
    public void retainAll() {
        assertFalse(this.newWith().retainAll());
        assertFalse(this.newWith().retainAll((int) 1));

        EclipseLongIntConcurrentHashMap map = EclipseLongIntConcurrentHashMap.newWithKeysValues((long) 0,
                (int) 0, (long) 1, (int) 1, (long) 2, (int) 2, (long) 3, (int) 3);
        MutableIntCollection collection = map.values();
        assertFalse(collection.retainAll((int) 0, (int) 1, (int) 2, (int) 3));

        assertTrue(collection.retainAll((int) 0, (int) 2, (int) 3, (int) 5));
        assertTrue(collection.contains((int) 0));
        assertFalse(collection.contains((int) 1));
        assertTrue(collection.contains((int) 2));
        assertTrue(collection.contains((int) 3));
        assertFalse(collection.contains((int) 5));
        assertTrue(map.contains((int) 0));
        assertFalse(map.contains((int) 1));
        assertTrue(map.contains((int) 2));
        assertTrue(map.contains((int) 3));
        assertFalse(map.contains((int) 5));

        assertTrue(collection.retainAll((int) 2, (int) 3, (int) 5));
        assertFalse(collection.contains((int) 0));
        assertFalse(collection.contains((int) 1));
        assertTrue(collection.contains((int) 2));
        assertTrue(collection.contains((int) 3));
        assertFalse(collection.contains((int) 5));
        assertFalse(map.contains((int) 0));
        assertFalse(map.contains((int) 1));
        assertTrue(map.contains((int) 2));
        assertTrue(map.contains((int) 3));
        assertFalse(map.contains((int) 5));

        assertTrue(collection.retainAll((int) 3, (int) 5));
        assertFalse(collection.contains((int) 0));
        assertFalse(collection.contains((int) 1));
        assertFalse(collection.contains((int) 2));
        assertTrue(collection.contains((int) 3));
        assertFalse(collection.contains((int) 5));
        assertFalse(map.contains((int) 0));
        assertFalse(map.contains((int) 1));
        assertFalse(map.contains((int) 2));
        assertTrue(map.contains((int) 3));
        assertFalse(map.contains((int) 5));

        assertTrue(collection.retainAll((int) 0, (int) 0, (int) 1));
        assertTrue(collection.isEmpty());
        assertFalse(collection.contains((int) 0));
        assertFalse(collection.contains((int) 1));
        assertFalse(collection.contains((int) 2));
        assertFalse(collection.contains((int) 3));
        assertFalse(collection.contains((int) 5));
        assertFalse(map.contains((int) 0));
        assertFalse(map.contains((int) 1));
        assertFalse(map.contains((int) 2));
        assertFalse(map.contains((int) 3));
        assertFalse(map.contains((int) 5));
        assertTrue(map.isEmpty());
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 337-397.
    @Override
    @Test
    public void retainAll_iterable() {
        assertFalse(this.newWith().retainAll(new IntArrayList()));
        assertFalse(this.newWith().retainAll(IntArrayList.newListWith((int) 1)));

        EclipseLongIntConcurrentHashMap map = EclipseLongIntConcurrentHashMap.newWithKeysValues((long) 0,
                (int) 0, (long) 1, (int) 1, (long) 2, (int) 2, (long) 3, (int) 3);
        MutableIntCollection collection = map.values();
        assertFalse(collection.retainAll(IntArrayList.newListWith((int) 0, (int) 1, (int) 2, (int) 3)));

        assertTrue(collection.retainAll(IntArrayList.newListWith((int) 0, (int) 2, (int) 3, (int) 5)));
        assertTrue(collection.contains((int) 0));
        assertFalse(collection.contains((int) 1));
        assertTrue(collection.contains((int) 2));
        assertTrue(collection.contains((int) 3));
        assertFalse(collection.contains((int) 5));
        assertTrue(map.contains((int) 0));
        assertFalse(map.contains((int) 1));
        assertTrue(map.contains((int) 2));
        assertTrue(map.contains((int) 3));
        assertFalse(map.contains((int) 5));

        assertTrue(collection.retainAll(IntArrayList.newListWith((int) 2, (int) 3, (int) 5)));
        assertFalse(collection.contains((int) 0));
        assertFalse(collection.contains((int) 1));
        assertTrue(collection.contains((int) 2));
        assertTrue(collection.contains((int) 3));
        assertFalse(collection.contains((int) 5));
        assertFalse(map.contains((int) 0));
        assertFalse(map.contains((int) 1));
        assertTrue(map.contains((int) 2));
        assertTrue(map.contains((int) 3));
        assertFalse(map.contains((int) 5));

        assertTrue(collection.retainAll(IntArrayList.newListWith((int) 3, (int) 5)));
        assertFalse(collection.contains((int) 0));
        assertFalse(collection.contains((int) 1));
        assertFalse(collection.contains((int) 2));
        assertTrue(collection.contains((int) 3));
        assertFalse(collection.contains((int) 5));
        assertFalse(map.contains((int) 0));
        assertFalse(map.contains((int) 1));
        assertFalse(map.contains((int) 2));
        assertTrue(map.contains((int) 3));
        assertFalse(map.contains((int) 5));

        assertTrue(collection.retainAll(IntArrayList.newListWith((int) 0, (int) 0, (int) 1)));
        assertTrue(collection.isEmpty());
        assertFalse(collection.contains((int) 0));
        assertFalse(collection.contains((int) 1));
        assertFalse(collection.contains((int) 2));
        assertFalse(collection.contains((int) 3));
        assertFalse(collection.contains((int) 5));
        assertFalse(map.contains((int) 0));
        assertFalse(map.contains((int) 1));
        assertFalse(map.contains((int) 2));
        assertFalse(map.contains((int) 3));
        assertFalse(map.contains((int) 5));
        assertTrue(map.isEmpty());
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 399-430.
    @Override
    @Test
    public void clear() {
        MutableIntCollection emptyCollection = this.newWith();
        emptyCollection.clear();
        Verify.assertSize(0, emptyCollection);

        EclipseLongIntConcurrentHashMap map = EclipseLongIntConcurrentHashMap.newWithKeysValues((long) 1,
                (int) 1, (long) 2, (int) 2, (long) 3, (int) 3);
        MutableIntCollection collection = map.values();
        collection.clear();
        Verify.assertEmpty(collection);
        Verify.assertEmpty(map);
        Verify.assertSize(0, collection);
        assertFalse(collection.contains((int) 0));
        assertFalse(collection.contains((int) 1));
        assertFalse(collection.contains((int) 2));
        assertFalse(collection.contains((int) 3));

        MutableIntCollection collection1 = this.newWith((int) 0, (int) 1, (int) 31, (int) 32);
        collection1.clear();
        Verify.assertEmpty(collection1);
        Verify.assertSize(0, collection1);
        assertFalse(collection1.contains((int) 0));
        assertFalse(collection1.contains((int) 1));
        assertFalse(collection1.contains((int) 31));
        assertFalse(collection1.contains((int) 32));

        MutableIntCollection collection2 = this.newWith((int) 0, (int) 1, (int) 2);
        collection2.clear();
        Verify.assertSize(0, collection2);
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 432-450.
    @Override
    @Test
    public void contains() {
        MutableIntCollection collection = this.newWith((int) 14, (int) 2, (int) 30, (int) 31,
                (int) 32, (int) 35, (int) 0, (int) 1);
        assertFalse(collection.contains((int) 29));
        assertFalse(collection.contains((int) 49));

        int[] numbers = {(int) 14, (int) 2, (int) 30, (int) 31, (int) 32, (int) 35, (int) 0,
                (int) 1};
        for (int number : numbers) {
            assertTrue(collection.contains(number));
            assertTrue(collection.remove(number));
            assertFalse(collection.contains(number));
        }

        assertFalse(collection.contains((int) 29));
        assertFalse(collection.contains((int) 49));
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 452-459.
    @Override
    @Test
    public void reject() {
        IntIterable iterable = this.classUnderTest();
        Verify.assertSize(0, iterable.reject(IntPredicates.lessThan((int) 4)));
        Verify.assertSize(1, iterable.reject(IntPredicates.lessThan((int) 3)));
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 461-468.
    @Override
    @Test
    public void select() {
        IntIterable iterable = this.classUnderTest();
        Verify.assertSize(3, iterable.select(IntPredicates.lessThan((int) 4)));
        Verify.assertSize(2, iterable.select(IntPredicates.lessThan((int) 3)));
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 470-480.
    @Override
    @Test
    public void collect() {
        IntToObjectFunction<Integer> function = (int parameter) -> parameter - 1;
        assertEquals(this.newObjectCollectionWith((int) 0, (int) 1, (int) 2).toBag(), this.newWith((int) 1,
                (int) 2, (int) 3).collect(function).toBag());
        IntIterable iterable = this.newWith((int) 1, (int) 2, (int) 3);
        assertEquals(this.newObjectCollectionWith((int) 0, (int) 1, (int) 2).toBag(),
                iterable.collect(function).toBag());
        assertEquals(this.newObjectCollectionWith(), this.newWith().collect(function));
        assertEquals(this.newObjectCollectionWith((int) 2), this.newWith((int) 3).collect(function));
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 482-526.
    @Override
    @Test
    public void makeString() {
        assertEquals("1", this.newWith((int) 1).makeString("/"));
        assertEquals("31", this.newWith((int) 31).makeString());
        assertEquals("32", this.newWith((int) 32).makeString());
        assertEquals("", this.newWith().makeString());
        assertEquals("", this.newWith().makeString("/"));
        assertEquals("[]", this.newWith().makeString("[", ", ", "]"));

        IntIterable iterable1 = this.newWith((int) 0, (int) 31);
        assertTrue(
                iterable1.makeString().equals("0, 31")
                        || iterable1.makeString().equals("31, 0"), iterable1.makeString());

        IntIterable iterable2 = this.newWith((int) 31, (int) 32);
        assertTrue(
                iterable2.makeString("[", "/", "]").equals("[31/32]")
                        || iterable2.makeString("[", "/", "]").equals("[32/31]"), iterable2.makeString("[", "/", "]"));

        IntIterable iterable3 = this.newWith((int) 32, (int) 33);
        assertTrue(
                iterable3.makeString("/").equals("32/33")
                        || iterable3.makeString("/").equals("33/32"), iterable3.makeString("/"));

        IntIterable iterable4 = this.newWith((int) 1, (int) 2);
        assertTrue("1, 2".equals(iterable4.makeString())
                || "2, 1".equals(iterable4.makeString()));
        assertTrue("1/2".equals(iterable4.makeString("/"))
                || "2/1".equals(iterable4.makeString("/")));
        assertTrue("[1/2]".equals(iterable4.makeString("[", "/", "]"))
                || "[2/1]".equals(iterable4.makeString("[", "/", "]")));

        IntIterable iterable5 = this.newWith((int) 0, (int) 1);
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

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 528-592.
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
        this.newWith((int) 1).appendString(appendable1);
        assertEquals("1", appendable1.toString());
        StringBuilder appendable2 = new StringBuilder();

        IntIterable iterable = this.newWith((int) 1, (int) 2);
        iterable.appendString(appendable2);
        assertTrue("1, 2".equals(appendable2.toString())
                || "2, 1".equals(appendable2.toString()));
        StringBuilder appendable3 = new StringBuilder();
        iterable.appendString(appendable3, "/");
        assertTrue("1/2".equals(appendable3.toString())
                || "2/1".equals(appendable3.toString()));

        StringBuilder appendable5 = new StringBuilder();
        this.newWith((int) 31).appendString(appendable5);
        assertEquals("31", appendable5.toString());

        StringBuilder appendable6 = new StringBuilder();
        this.newWith((int) 32).appendString(appendable6);
        assertEquals("32", appendable6.toString());

        StringBuilder appendable7 = new StringBuilder();
        IntIterable iterable1 = this.newWith((int) 0, (int) 31);
        iterable1.appendString(appendable7);
        assertTrue("0, 31".equals(appendable7.toString())
                || "31, 0".equals(appendable7.toString()), appendable7.toString());

        StringBuilder appendable8 = new StringBuilder();
        IntIterable iterable2 = this.newWith((int) 31, (int) 32);
        iterable2.appendString(appendable8, "/");
        assertTrue("31/32".equals(appendable8.toString())
                || "32/31".equals(appendable8.toString()), appendable8.toString());

        StringBuilder appendable9 = new StringBuilder();
        IntIterable iterable4 = this.newWith((int) 32, (int) 33);
        iterable4.appendString(appendable9, "[", "/", "]");
        assertTrue("[32/33]".equals(appendable9.toString())
                || "[33/32]".equals(appendable9.toString()), appendable9.toString());

        StringBuilder appendable10 = new StringBuilder();
        IntIterable iterable5 = this.newWith((int) 0, (int) 1);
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

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 594-599.
    @Override
    @Test
    public void testEquals() {
        //Testing equals() is not applicable for MutableIntCollection.
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 601-605.
    @Override
    public void testToString() {
        //Testing toString() is not applicable for MutableIntCollection.
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 607-611.
    @Override
    public void testHashCode() {
        //Testing hashCode() is not applicable for MutableIntCollection.
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 613-617.
    @Override
    public void newCollection() {
        //Testing newCollection() is not applicable for MutableIntCollection.
    }

    // As Eclipse's LongIntHashMapValuesTest, template primitivePrimitiveHashMapValuesTest.stg lines 619-653.
    @Override
    @Test
    public void chunk() {
        IntIterable iterable = this.classUnderTest();
        assertEquals(
                Lists.mutable.with(
                        IntBags.mutable.with((int) 1),
                        IntBags.mutable.with((int) 2),
                        IntBags.mutable.with((int) 3)).toSet(),
                iterable.chunk(1).toSet());

        MutableSet<IntIterable> chunked = iterable.chunk(2).toSet();
        assertTrue(
                Lists.mutable.with(
                        IntBags.mutable.with((int) 1, (int) 2),
                        IntBags.mutable.with((int) 3)).toSet().equals(chunked)
                || Lists.mutable.with(
                        IntBags.mutable.with((int) 2, (int) 3),
                        IntBags.mutable.with((int) 1)).toSet().equals(chunked)
                || Lists.mutable.with(
                        IntBags.mutable.with((int) 1, (int) 3),
                        IntBags.mutable.with((int) 2)).toSet().equals(chunked));

        assertEquals(
                Lists.mutable.with(
                        IntBags.mutable.with((int) 1, (int) 2, (int) 3)).toSet(),
                iterable.chunk(3).toSet());
        assertEquals(
                Lists.mutable.with(IntBags.mutable.with((int) 1, (int) 2, (int) 3)).toSet(),
                iterable.chunk(4).toSet());

        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(0));
        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(-1));
    }


}
