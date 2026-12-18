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

import org.eclipse.collections.api.LongIterable;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.impl.block.factory.primitive.LongPredicates;
import org.eclipse.collections.impl.factory.Lists;
import org.eclipse.collections.impl.factory.primitive.LongSets;
import org.eclipse.collections.impl.list.mutable.primitive.LongArrayList;
import org.eclipse.collections.impl.set.mutable.primitive.AbstractLongSetTestCase;
import org.eclipse.collections.impl.test.Verify;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongObjectConcurrentHashMap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Runs the abstract test chain of Eclipse Collections for the key set of a long-to-object map, ending in
 * {@code AbstractLongSetTestCase}, against
 * {@link EclipseLongObjectConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete
 * {@code LongObjectHashMapKeySetTest}, which tests Eclipse's map class and is not copied.
 * It supplies the factories of that class with the same elements and repeats every inherited test that
 * the Eclipse class overrides, each with the lines of its template.
 */
public class EclipseLongObjectConcurrentHashMapKeySetTest extends AbstractLongSetTestCase {

    @Override
    protected MutableLongSet classUnderTest() {
        return EclipseLongObjectConcurrentHashMap.newWithKeysValues((long) 1, 1, (long) 2, 2, (long) 3, 3).keySet();
    }

    @Override
    protected MutableLongSet newWith(long... elements) {
        EclipseLongObjectConcurrentHashMap<Integer> map = new EclipseLongObjectConcurrentHashMap<>();
        for (int i = 0; i < elements.length; i++) {
            map.put(elements[i], i);
        }
        return map.keySet();
    }

    // As Eclipse's LongObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 64-69.
    @Override
    @Test
    public void addAllIterable() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().addAll(new LongArrayList()));
    }

    // As Eclipse's LongObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 71-76.
    @Override
    @Test
    public void add() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().add((long) 0));
    }

    // As Eclipse's LongObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 79-84.
    @Override
    @Test
    public void addAllArray() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().addAll((long) 0, (long) 1));
    }

    // As Eclipse's LongObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 86-91.
    @Override
    @Test
    public void with() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().with((long) 0));
    }

    // As Eclipse's LongObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 93-98.
    @Override
    @Test
    public void without() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().without((long) 0));
    }

    // As Eclipse's LongObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 100-105.
    @Override
    @Test
    public void withAll() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().withAll(new LongArrayList()));
    }

    // As Eclipse's LongObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 107-112.
    @Override
    @Test
    public void withoutAll() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().withoutAll(new LongArrayList()));
    }

    // As Eclipse's LongObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 114-128.
    @Override
    @Test
    public void testEquals() {
        MutableLongSet set1 = this.newWith((long) 1, (long) 31, (long) 32);
        MutableLongSet set2 = this.newWith((long) 32, (long) 31, (long) 1);
        MutableLongSet set3 = this.newWith((long) 32, (long) 32, (long) 31, (long) 1);
        MutableLongSet set4 = this.newWith((long) 32, (long) 32, (long) 31, (long) 1, (long) 1);
        MutableLongSet set5 = this.newWith((long) 32, (long) 1);
        Verify.assertEqualsAndHashCode(set1, set2);
        Verify.assertEqualsAndHashCode(set1, set3);
        Verify.assertEqualsAndHashCode(set1, set4);
        Verify.assertEqualsAndHashCode(set2, set3);
        Verify.assertEqualsAndHashCode(set2, set4);
        assertNotEquals(set1, set5);
    }

    // As Eclipse's LongObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 130-136.
    @Override
    @Test
    public void noneSatisfy() {
        super.noneSatisfy();
        assertFalse(this.newWith((long) 0, (long) 1, (long) 2).noneSatisfy(LongPredicates.equal((long) 0)));
    }

    // As Eclipse's LongObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 138-144.
    @Override
    @Test
    public void sum() {
        super.sum();
        assertEquals(3L, this.newWith((long) 0, (long) 1, (long) 2).sum());
    }

    // As Eclipse's LongObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 146-153.
    @Override
    @Test
    public void testHashCode() {
        MutableLongSet set1 = this.newWith((long) 0, (long) 1, (long) 31, (long) 32);
        MutableLongSet set2 = this.newWith((long) 32, (long) 31, (long) 1, (long) 0);
        assertEquals(set1.hashCode(), set2.hashCode());
        assertEquals(this.newObjectCollectionWith((long) 0, (long) 1, (long) 31, (long) 32).hashCode(),
                set1.hashCode());
    }

    // As Eclipse's LongObjectHashMapKeySetTest, template primitiveObjectHashMapKeySetTest.stg lines 155-189.
    @Override
    @Test
    public void chunk() {
        LongIterable iterable = this.classUnderTest();
        assertEquals(
                Lists.mutable.with(
                        LongSets.mutable.with((long) 1),
                        LongSets.mutable.with((long) 2),
                        LongSets.mutable.with((long) 3)).toSet(),
                iterable.chunk(1).toSet());

        MutableSet<LongIterable> chunked = iterable.chunk(2).toSet();
        assertTrue(
                Lists.mutable.with(
                        LongSets.mutable.with((long) 1, (long) 2),
                        LongSets.mutable.with((long) 3)).toSet().equals(chunked)
                || Lists.mutable.with(
                        LongSets.mutable.with((long) 2, (long) 3),
                        LongSets.mutable.with((long) 1)).toSet().equals(chunked)
                || Lists.mutable.with(
                        LongSets.mutable.with((long) 1, (long) 3),
                        LongSets.mutable.with((long) 2)).toSet().equals(chunked));

        assertEquals(
                Lists.mutable.with(
                        LongSets.mutable.with((long) 1, (long) 2, (long) 3)).toSet(),
                iterable.chunk(3).toSet());
        assertEquals(
                Lists.mutable.with(LongSets.mutable.with((long) 1, (long) 2, (long) 3)).toSet(),
                iterable.chunk(4).toSet());

        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(0));
        assertThrows(IllegalArgumentException.class, () -> iterable.chunk(-1));
    }

}
