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

import org.eclipse.collections.api.iterator.MutableIntIterator;
import org.eclipse.collections.api.set.primitive.MutableIntSet;
import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;
import org.eclipse.collections.impl.set.mutable.primitive.AbstractIntSetTestCase;
import org.eclipse.collections.impl.test.Verify;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseIntConcurrentHashSet;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the abstract test chain of Eclipse Collections for a mutable int set, ending in
 * {@code AbstractIntSetTestCase}, against {@link EclipseIntConcurrentHashSet}.
 *
 * <p>The class stands in for Eclipse's own concrete {@code IntHashSetTest}, which tests Eclipse's set class. It
 * supplies the factories of that class with the same elements, repeats the one inherited test that the Eclipse class
 * overrides, and copies those tests the Eclipse class adds that use only the public operations of the set, with the
 * adapter in place of Eclipse's class. The tests that read the private fields of Eclipse's table are not copied, nor
 * is {@code classIsNonInstantiable}, which tests Eclipse's factory class and no set at all.
 */
public class EclipseIntConcurrentHashSetTest extends AbstractIntSetTestCase {

    // As Eclipse's IntHashSetTest, template primitiveHashSetTest.stg lines 39-43.
    @Override
    protected EclipseIntConcurrentHashSet classUnderTest() {
        return EclipseIntConcurrentHashSet.newSetWith((int) 1, (int) 2, (int) 3);
    }

    // As Eclipse's IntHashSetTest, template primitiveHashSetTest.stg lines 45-49.
    @Override
    protected EclipseIntConcurrentHashSet newWith(int... elements) {
        return EclipseIntConcurrentHashSet.newSetWith(elements);
    }

    // As Eclipse's IntHashSetTest, template primitiveHashSetTest.stg lines 78-88.
    @Override
    @Test
    public void newCollection() {
        super.newCollection();
        final EclipseIntConcurrentHashSet set = EclipseIntConcurrentHashSet.newSetWith((int) 0, (int) 1,
                (int) 31, AbstractIntSetTestCase.generateCollisions1().getFirst(),
                AbstractIntSetTestCase.generateCollisions1().get(1));
        final EclipseIntConcurrentHashSet hashSetFromList = EclipseIntConcurrentHashSet.newSet(
                IntArrayList.newListWith((int) 0, (int) 0, (int) 1, (int) 31,
                        AbstractIntSetTestCase.generateCollisions1().getFirst(),
                        AbstractIntSetTestCase.generateCollisions1().get(1)));
        final EclipseIntConcurrentHashSet hashSetFromSet = EclipseIntConcurrentHashSet.newSet(set);
        assertEquals(set, hashSetFromList);
        assertEquals(set, hashSetFromSet);
    }

    // Copied from Eclipse's IntHashSetTest, template primitiveHashSetTest.stg lines 72-76, with the adapter.
    @Test
    public void newWithInitialCapacity_negative_throws() {
        assertThrows(IllegalArgumentException.class, () -> new EclipseIntConcurrentHashSet(-1));
    }

    // Copied from Eclipse's IntHashSetTest, template primitiveHashSetTest.stg lines 190-221, with the adapter in
    // the two lines that build the sets.
    @Test
    public void iterator_remove() {
        final MutableIntSet set1 = new EclipseIntConcurrentHashSet();

        final int max = 100_000;
        for (Integer i = 0; i < max; i++) {
            set1.add(i.intValue());
        }

        // set2 to verify copyTable()
        final MutableIntSet set2 = EclipseIntConcurrentHashSet.newSet(set1);
        set2.freeze();

        this.assertIteratorRemove(set1, max);
        this.assertIteratorRemove(set2, max);
    }

    private void assertIteratorRemove(MutableIntSet set, int max) {
        Verify.assertSize(max, set);
        final MutableIntIterator iterator = set.intIterator();
        assertThrows(IllegalStateException.class, () -> iterator.remove());

        while (iterator.hasNext()) {
            iterator.next();
            iterator.remove();
            Verify.assertSize(--max, set);
        }
    }

    // Copied from Eclipse's IntHashSetTest, template primitiveHashSetTest.stg lines 223-241, with the adapter.
    @Test
    public void addEverySlot() {
        this.addAndRemoveData(new EclipseIntConcurrentHashSet());
        this.addAndRemoveData(new EclipseIntConcurrentHashSet(4));
        this.addAndRemoveData(new EclipseIntConcurrentHashSet(2));
        this.addAndRemoveData(new EclipseIntConcurrentHashSet(1));
        this.addAndRemoveData(new EclipseIntConcurrentHashSet(0));
    }

    private void addAndRemoveData(EclipseIntConcurrentHashSet hashSet) {
        for (int element = (int) 100; element < (int) 200; element++) {
            assertFalse(hashSet.contains(element));
            assertTrue(hashSet.add(element));
            assertTrue(hashSet.remove(element));
        }
    }

    // Copied from Eclipse's IntHashSetTest, template primitiveHashSetTest.stg lines 243-274, with the adapter.
    @Test
    public void addDuplicateWithRemovedSlot() {
        final int collision1 = AbstractIntSetTestCase.generateCollisions1().getFirst();
        final int collision2 = AbstractIntSetTestCase.generateCollisions1().get(1);
        final int collision3 = AbstractIntSetTestCase.generateCollisions1().get(2);
        final int collision4 = AbstractIntSetTestCase.generateCollisions1().get(3);

        final EclipseIntConcurrentHashSet hashSet = new EclipseIntConcurrentHashSet();
        assertTrue(hashSet.add(collision1));
        assertTrue(hashSet.add(collision2));
        assertTrue(hashSet.add(collision3));
        assertTrue(hashSet.remove(collision2));
        assertTrue(hashSet.add(collision4));
        assertEquals(EclipseIntConcurrentHashSet.newSetWith(collision1, collision3, collision4), hashSet);

        final EclipseIntConcurrentHashSet hashSet2 = new EclipseIntConcurrentHashSet();
        assertTrue(hashSet2.add(collision1));
        assertTrue(hashSet2.add(collision2));
        assertTrue(hashSet2.add(collision3));
        assertTrue(hashSet2.remove(collision1));
        assertTrue(hashSet2.add(collision4));
        assertEquals(EclipseIntConcurrentHashSet.newSetWith(collision2, collision3, collision4), hashSet2);

        final EclipseIntConcurrentHashSet hashSet3 = new EclipseIntConcurrentHashSet();
        assertTrue(hashSet3.add(collision1));
        assertTrue(hashSet3.add(collision2));
        assertTrue(hashSet3.add(collision3));
        assertTrue(hashSet3.remove(collision3));
        assertTrue(hashSet3.add(collision4));
        assertEquals(EclipseIntConcurrentHashSet.newSetWith(collision1, collision2, collision4), hashSet3);
    }

    // Copied from Eclipse's IntHashSetTest, template primitiveHashSetTest.stg lines 276-285, with the adapter.
    @Test
    public void addWithCollision() {
        final EclipseIntConcurrentHashSet hashSet = new EclipseIntConcurrentHashSet();
        final int collision1 = AbstractIntSetTestCase.generateCollisions1().getFirst();
        final int collision2 = AbstractIntSetTestCase.generateCollisions1().get(1);
        assertTrue(hashSet.add(collision1));
        assertTrue(hashSet.add(collision2));
        assertEquals(EclipseIntConcurrentHashSet.newSetWith(collision1, collision2), hashSet);
    }

    // Copied from Eclipse's IntHashSetTest, template primitiveHashSetTest.stg lines 287-306, with the adapter.
    @Test
    public void addWithCollisionWithRemovedSlot() {
        final int collision1 = AbstractIntSetTestCase.generateCollisions1().getFirst();
        final int collision2 = AbstractIntSetTestCase.generateCollisions1().get(1);
        final int collision3 = AbstractIntSetTestCase.generateCollisions1().get(2);
        final int collision4 = AbstractIntSetTestCase.generateCollisions1().get(3);
        final int collision5 = AbstractIntSetTestCase.generateCollisions1().get(4);

        final EclipseIntConcurrentHashSet hashSet =
                EclipseIntConcurrentHashSet.newSetWith(collision1, collision2, collision4);
        assertTrue(hashSet.remove(collision1));
        assertTrue(hashSet.add(collision3));
        assertEquals(EclipseIntConcurrentHashSet.newSetWith(collision3, collision2, collision4), hashSet);
        assertTrue(hashSet.remove(collision2));
        assertTrue(hashSet.add(collision5));
        assertEquals(EclipseIntConcurrentHashSet.newSetWith(collision3, collision5, collision4), hashSet);
        assertTrue(hashSet.remove(collision4));
        assertTrue(hashSet.add(collision1));
        assertEquals(EclipseIntConcurrentHashSet.newSetWith(collision3, collision5, collision1), hashSet);
    }

    // Copied from Eclipse's IntHashSetTest, template primitiveHashSetTest.stg lines 308-331, with the adapter.
    @Test
    public void addZeroToThirtyOne() {
        final EclipseIntConcurrentHashSet hashSet = EclipseIntConcurrentHashSet.newSetWith();
        for (int element = (int) 0; element <= (int) 31; element++) {
            assertTrue(hashSet.add(element));
            assertFalse(hashSet.add(element));
        }
        for (int element = (int) 0; element <= (int) 31; element++) {
            assertTrue(hashSet.contains(element));
        }

        for (int element = (int) 0; element <= (int) 31; element++) {
            assertTrue(hashSet.contains(element));
            assertTrue(hashSet.remove(element));
            assertFalse(hashSet.contains(element));
            assertFalse(hashSet.remove(element));
        }

        assertEquals(new EclipseIntConcurrentHashSet(), hashSet);
    }

}
