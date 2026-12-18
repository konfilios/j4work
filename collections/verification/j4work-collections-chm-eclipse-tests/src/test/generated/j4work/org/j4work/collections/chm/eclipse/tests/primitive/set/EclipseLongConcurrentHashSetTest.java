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

package org.j4work.collections.chm.eclipse.tests.primitive.set;

import org.eclipse.collections.api.iterator.MutableLongIterator;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.impl.list.mutable.primitive.LongArrayList;
import org.eclipse.collections.impl.set.mutable.primitive.AbstractLongSetTestCase;
import org.eclipse.collections.impl.test.Verify;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseLongConcurrentHashSet;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the abstract test chain of Eclipse Collections for a mutable long set, ending in
 * {@code AbstractLongSetTestCase}, against {@link EclipseLongConcurrentHashSet}.
 *
 * <p>The class stands in for Eclipse's own concrete {@code LongHashSetTest}, which tests Eclipse's set class. It
 * supplies the factories of that class with the same elements, repeats the one inherited test that the Eclipse class
 * overrides, and copies those tests the Eclipse class adds that use only the public operations of the set, with the
 * adapter in place of Eclipse's class. The tests that read the private fields of Eclipse's table are not copied, nor
 * is {@code classIsNonInstantiable}, which tests Eclipse's factory class and no set at all.
 */
public class EclipseLongConcurrentHashSetTest extends AbstractLongSetTestCase {

    // As Eclipse's LongHashSetTest, template primitiveHashSetTest.stg lines 39-43.
    @Override
    protected EclipseLongConcurrentHashSet classUnderTest() {
        return EclipseLongConcurrentHashSet.newSetWith((long) 1, (long) 2, (long) 3);
    }

    // As Eclipse's LongHashSetTest, template primitiveHashSetTest.stg lines 45-49.
    @Override
    protected EclipseLongConcurrentHashSet newWith(long... elements) {
        return EclipseLongConcurrentHashSet.newSetWith(elements);
    }

    // As Eclipse's LongHashSetTest, template primitiveHashSetTest.stg lines 78-88.
    @Override
    @Test
    public void newCollection() {
        super.newCollection();
        final EclipseLongConcurrentHashSet set = EclipseLongConcurrentHashSet.newSetWith((long) 0, (long) 1,
                (long) 31, AbstractLongSetTestCase.generateCollisions1().getFirst(),
                AbstractLongSetTestCase.generateCollisions1().get(1));
        final EclipseLongConcurrentHashSet hashSetFromList = EclipseLongConcurrentHashSet.newSet(
                LongArrayList.newListWith((long) 0, (long) 0, (long) 1, (long) 31,
                        AbstractLongSetTestCase.generateCollisions1().getFirst(),
                        AbstractLongSetTestCase.generateCollisions1().get(1)));
        final EclipseLongConcurrentHashSet hashSetFromSet = EclipseLongConcurrentHashSet.newSet(set);
        assertEquals(set, hashSetFromList);
        assertEquals(set, hashSetFromSet);
    }

    // Copied from Eclipse's LongHashSetTest, template primitiveHashSetTest.stg lines 72-76, with the adapter.
    @Test
    public void newWithInitialCapacity_negative_throws() {
        assertThrows(IllegalArgumentException.class, () -> new EclipseLongConcurrentHashSet(-1));
    }

    // Copied from Eclipse's LongHashSetTest, template primitiveHashSetTest.stg lines 190-221, with the adapter in
    // the two lines that build the sets.
    @Test
    public void iterator_remove() {
        final MutableLongSet set1 = new EclipseLongConcurrentHashSet();

        final int max = 100_000;
        for (Integer i = 0; i < max; i++) {
            set1.add(i.longValue());
        }

        // set2 to verify copyTable()
        final MutableLongSet set2 = EclipseLongConcurrentHashSet.newSet(set1);
        set2.freeze();

        this.assertIteratorRemove(set1, max);
        this.assertIteratorRemove(set2, max);
    }

    private void assertIteratorRemove(MutableLongSet set, int max) {
        Verify.assertSize(max, set);
        final MutableLongIterator iterator = set.longIterator();
        assertThrows(IllegalStateException.class, () -> iterator.remove());

        while (iterator.hasNext()) {
            iterator.next();
            iterator.remove();
            Verify.assertSize(--max, set);
        }
    }

    // Copied from Eclipse's LongHashSetTest, template primitiveHashSetTest.stg lines 223-241, with the adapter.
    @Test
    public void addEverySlot() {
        this.addAndRemoveData(new EclipseLongConcurrentHashSet());
        this.addAndRemoveData(new EclipseLongConcurrentHashSet(4));
        this.addAndRemoveData(new EclipseLongConcurrentHashSet(2));
        this.addAndRemoveData(new EclipseLongConcurrentHashSet(1));
        this.addAndRemoveData(new EclipseLongConcurrentHashSet(0));
    }

    private void addAndRemoveData(EclipseLongConcurrentHashSet hashSet) {
        for (long element = (long) 100; element < (long) 200; element++) {
            assertFalse(hashSet.contains(element));
            assertTrue(hashSet.add(element));
            assertTrue(hashSet.remove(element));
        }
    }

    // Copied from Eclipse's LongHashSetTest, template primitiveHashSetTest.stg lines 243-274, with the adapter.
    @Test
    public void addDuplicateWithRemovedSlot() {
        final long collision1 = AbstractLongSetTestCase.generateCollisions1().getFirst();
        final long collision2 = AbstractLongSetTestCase.generateCollisions1().get(1);
        final long collision3 = AbstractLongSetTestCase.generateCollisions1().get(2);
        final long collision4 = AbstractLongSetTestCase.generateCollisions1().get(3);

        final EclipseLongConcurrentHashSet hashSet = new EclipseLongConcurrentHashSet();
        assertTrue(hashSet.add(collision1));
        assertTrue(hashSet.add(collision2));
        assertTrue(hashSet.add(collision3));
        assertTrue(hashSet.remove(collision2));
        assertTrue(hashSet.add(collision4));
        assertEquals(EclipseLongConcurrentHashSet.newSetWith(collision1, collision3, collision4), hashSet);

        final EclipseLongConcurrentHashSet hashSet2 = new EclipseLongConcurrentHashSet();
        assertTrue(hashSet2.add(collision1));
        assertTrue(hashSet2.add(collision2));
        assertTrue(hashSet2.add(collision3));
        assertTrue(hashSet2.remove(collision1));
        assertTrue(hashSet2.add(collision4));
        assertEquals(EclipseLongConcurrentHashSet.newSetWith(collision2, collision3, collision4), hashSet2);

        final EclipseLongConcurrentHashSet hashSet3 = new EclipseLongConcurrentHashSet();
        assertTrue(hashSet3.add(collision1));
        assertTrue(hashSet3.add(collision2));
        assertTrue(hashSet3.add(collision3));
        assertTrue(hashSet3.remove(collision3));
        assertTrue(hashSet3.add(collision4));
        assertEquals(EclipseLongConcurrentHashSet.newSetWith(collision1, collision2, collision4), hashSet3);
    }

    // Copied from Eclipse's LongHashSetTest, template primitiveHashSetTest.stg lines 276-285, with the adapter.
    @Test
    public void addWithCollision() {
        final EclipseLongConcurrentHashSet hashSet = new EclipseLongConcurrentHashSet();
        final long collision1 = AbstractLongSetTestCase.generateCollisions1().getFirst();
        final long collision2 = AbstractLongSetTestCase.generateCollisions1().get(1);
        assertTrue(hashSet.add(collision1));
        assertTrue(hashSet.add(collision2));
        assertEquals(EclipseLongConcurrentHashSet.newSetWith(collision1, collision2), hashSet);
    }

    // Copied from Eclipse's LongHashSetTest, template primitiveHashSetTest.stg lines 287-306, with the adapter.
    @Test
    public void addWithCollisionWithRemovedSlot() {
        final long collision1 = AbstractLongSetTestCase.generateCollisions1().getFirst();
        final long collision2 = AbstractLongSetTestCase.generateCollisions1().get(1);
        final long collision3 = AbstractLongSetTestCase.generateCollisions1().get(2);
        final long collision4 = AbstractLongSetTestCase.generateCollisions1().get(3);
        final long collision5 = AbstractLongSetTestCase.generateCollisions1().get(4);

        final EclipseLongConcurrentHashSet hashSet =
                EclipseLongConcurrentHashSet.newSetWith(collision1, collision2, collision4);
        assertTrue(hashSet.remove(collision1));
        assertTrue(hashSet.add(collision3));
        assertEquals(EclipseLongConcurrentHashSet.newSetWith(collision3, collision2, collision4), hashSet);
        assertTrue(hashSet.remove(collision2));
        assertTrue(hashSet.add(collision5));
        assertEquals(EclipseLongConcurrentHashSet.newSetWith(collision3, collision5, collision4), hashSet);
        assertTrue(hashSet.remove(collision4));
        assertTrue(hashSet.add(collision1));
        assertEquals(EclipseLongConcurrentHashSet.newSetWith(collision3, collision5, collision1), hashSet);
    }

    // Copied from Eclipse's LongHashSetTest, template primitiveHashSetTest.stg lines 308-331, with the adapter.
    @Test
    public void addZeroToThirtyOne() {
        final EclipseLongConcurrentHashSet hashSet = EclipseLongConcurrentHashSet.newSetWith();
        for (long element = (long) 0; element <= (long) 31; element++) {
            assertTrue(hashSet.add(element));
            assertFalse(hashSet.add(element));
        }
        for (long element = (long) 0; element <= (long) 31; element++) {
            assertTrue(hashSet.contains(element));
        }

        for (long element = (long) 0; element <= (long) 31; element++) {
            assertTrue(hashSet.contains(element));
            assertTrue(hashSet.remove(element));
            assertFalse(hashSet.contains(element));
            assertFalse(hashSet.remove(element));
        }

        assertEquals(new EclipseLongConcurrentHashSet(), hashSet);
    }

}
