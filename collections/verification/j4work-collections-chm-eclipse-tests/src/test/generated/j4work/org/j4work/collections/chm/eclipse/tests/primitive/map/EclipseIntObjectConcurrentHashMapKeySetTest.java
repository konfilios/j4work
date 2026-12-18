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

import org.eclipse.collections.api.IntIterable;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.primitive.MutableIntSet;
import org.eclipse.collections.impl.block.factory.primitive.IntPredicates;
import org.eclipse.collections.impl.factory.Lists;
import org.eclipse.collections.impl.factory.primitive.IntSets;
import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;
import org.eclipse.collections.impl.set.mutable.primitive.AbstractIntSetTestCase;
import org.eclipse.collections.impl.test.Verify;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntObjectConcurrentHashMap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Runs the abstract test chain of Eclipse Collections for the key set of a int-to-object map, ending in
 * {@code AbstractIntSetTestCase}, against
 * {@link EclipseIntObjectConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete
 * {@code IntObjectHashMapKeySetTest}, which tests Eclipse's map class and is not copied.
 * It supplies the factories of that class with the same elements and repeats every inherited test that
 * the Eclipse class overrides, each with the lines of its template.
 */
public class EclipseIntObjectConcurrentHashMapKeySetTest extends AbstractIntSetTestCase {

    @Override
    protected MutableIntSet classUnderTest() {
        return EclipseIntObjectConcurrentHashMap.newWithKeysValues((int) 1, 1, (int) 2, 2, (int) 3, 3).keySet();
    }

    @Override
    protected MutableIntSet newWith(int... elements) {
        EclipseIntObjectConcurrentHashMap<Integer> map = new EclipseIntObjectConcurrentHashMap<>();
        for (int i = 0; i < elements.length; i++) {
            map.put(elements[i], i);
        }
        return map.keySet();
    }

    // As Eclipse's IntObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 64-69.
    @Override
    @Test
    public void addAllIterable() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().addAll(new IntArrayList()));
    }

    // As Eclipse's IntObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 71-76.
    @Override
    @Test
    public void add() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().add((int) 0));
    }

    // As Eclipse's IntObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 79-84.
    @Override
    @Test
    public void addAllArray() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().addAll((int) 0, (int) 1));
    }

    // As Eclipse's IntObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 86-91.
    @Override
    @Test
    public void with() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().with((int) 0));
    }

    // As Eclipse's IntObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 93-98.
    @Override
    @Test
    public void without() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().without((int) 0));
    }

    // As Eclipse's IntObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 100-105.
    @Override
    @Test
    public void withAll() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().withAll(new IntArrayList()));
    }

    // As Eclipse's IntObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 107-112.
    @Override
    @Test
    public void withoutAll() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().withoutAll(new IntArrayList()));
    }

    // As Eclipse's IntObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 114-128.
    @Override
    @Test
    public void testEquals() {
        MutableIntSet set1 = this.newWith((int) 1, (int) 31, (int) 32);
        MutableIntSet set2 = this.newWith((int) 32, (int) 31, (int) 1);
        MutableIntSet set3 = this.newWith((int) 32, (int) 32, (int) 31, (int) 1);
        MutableIntSet set4 = this.newWith((int) 32, (int) 32, (int) 31, (int) 1, (int) 1);
        MutableIntSet set5 = this.newWith((int) 32, (int) 1);
        Verify.assertEqualsAndHashCode(set1, set2);
        Verify.assertEqualsAndHashCode(set1, set3);
        Verify.assertEqualsAndHashCode(set1, set4);
        Verify.assertEqualsAndHashCode(set2, set3);
        Verify.assertEqualsAndHashCode(set2, set4);
        assertNotEquals(set1, set5);
    }

    // As Eclipse's IntObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 130-136.
    @Override
    @Test
    public void noneSatisfy() {
        super.noneSatisfy();
        assertFalse(this.newWith((int) 0, (int) 1, (int) 2).noneSatisfy(IntPredicates.equal((int) 0)));
    }

    // As Eclipse's IntObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 138-144.
    @Override
    @Test
    public void sum() {
        super.sum();
        assertEquals(3L, this.newWith((int) 0, (int) 1, (int) 2).sum());
    }

    // As Eclipse's IntObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 146-153.
    @Override
    @Test
    public void testHashCode() {
        MutableIntSet set1 = this.newWith((int) 0, (int) 1, (int) 31, (int) 32);
        MutableIntSet set2 = this.newWith((int) 32, (int) 31, (int) 1, (int) 0);
        assertEquals(set1.hashCode(), set2.hashCode());
        assertEquals(this.newObjectCollectionWith((int) 0, (int) 1, (int) 31, (int) 32).hashCode(),
                set1.hashCode());
    }

    // As Eclipse's IntObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 155-189.
    @Override
    @Test
    public void chunk() {
        IntIterable iterable = this.classUnderTest();
        assertEquals(
                Lists.mutable.with(
                        IntSets.mutable.with((int) 1),
                        IntSets.mutable.with((int) 2),
                        IntSets.mutable.with((int) 3)).toSet(),
                iterable.chunk(1).toSet());

        MutableSet<IntIterable> chunked = iterable.chunk(2).toSet();
        assertTrue(
                Lists.mutable.with(
                        IntSets.mutable.with((int) 1, (int) 2),
                        IntSets.mutable.with((int) 3)).toSet().equals(chunked)
                || Lists.mutable.with(
                        IntSets.mutable.with((int) 2, (int) 3),
                        IntSets.mutable.with((int) 1)).toSet().equals(chunked)
                || Lists.mutable.with(
                        IntSets.mutable.with((int) 1, (int) 3),
                        IntSets.mutable.with((int) 2)).toSet().equals(chunked));

        assertEquals(
                Lists.mutable.with(
                        IntSets.mutable.with((int) 1, (int) 2, (int) 3)).toSet(),
                iterable.chunk(3).toSet());
        assertEquals(
                Lists.mutable.with(IntSets.mutable.with((int) 1, (int) 2, (int) 3)).toSet(),
                iterable.chunk(4).toSet());

        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(0));
        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(-1));
    }

}
