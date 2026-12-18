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

import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.impl.block.factory.primitive.LongPredicates;
import org.eclipse.collections.impl.list.mutable.primitive.LongArrayList;
import org.eclipse.collections.impl.set.mutable.primitive.AbstractLongSetTestCase;
import org.eclipse.collections.impl.test.Verify;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongDoubleConcurrentHashMap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Runs the abstract test chain of Eclipse Collections for the key set of a long-to-double map, ending in
 * {@code AbstractLongSetTestCase}, against
 * {@link EclipseLongDoubleConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete
 * {@code LongDoubleHashMapKeySetTest}, which tests Eclipse's map class and is not copied.
 * It supplies the factories of that class with the same elements and repeats every inherited test that
 * the Eclipse class overrides, each with the lines of its template.
 */
public class EclipseLongDoubleConcurrentHashMapKeySetTest extends AbstractLongSetTestCase {

    @Override
    protected MutableLongSet classUnderTest() {
        return EclipseLongDoubleConcurrentHashMap.newWithKeysValues((long) 1, (double) 1, (long) 2, (double) 2,
                (long) 3, (double) 3).keySet();
    }

    @Override
    protected MutableLongSet newWith(long... elements) {
        EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap();
        for (int i = 0; i < elements.length; i++) {
            map.put(elements[i], i);
        }
        return map.keySet();
    }

    // As Eclipse's LongDoubleHashMapKeySetTest, template primitivePrimitiveHashMapKeySetTest.stg lines 61-66.
    @Override
    @Test
    public void addAllIterable() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().addAll(new LongArrayList()));
    }

    // As Eclipse's LongDoubleHashMapKeySetTest, template primitivePrimitiveHashMapKeySetTest.stg lines 68-73.
    @Override
    @Test
    public void add() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().add((long) 0));
    }

    // As Eclipse's LongDoubleHashMapKeySetTest, template primitivePrimitiveHashMapKeySetTest.stg lines 76-81.
    @Override
    @Test
    public void addAllArray() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().addAll((long) 0, (long) 1));
    }

    // As Eclipse's LongDoubleHashMapKeySetTest, template primitivePrimitiveHashMapKeySetTest.stg lines 83-88.
    @Override
    @Test
    public void with() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().with((long) 0));
    }

    // As Eclipse's LongDoubleHashMapKeySetTest, template primitivePrimitiveHashMapKeySetTest.stg lines 90-95.
    @Override
    @Test
    public void without() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().without((long) 0));
    }

    // As Eclipse's LongDoubleHashMapKeySetTest, template primitivePrimitiveHashMapKeySetTest.stg lines 97-102.
    @Override
    @Test
    public void withAll() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().withAll(new LongArrayList()));
    }

    // As Eclipse's LongDoubleHashMapKeySetTest, template primitivePrimitiveHashMapKeySetTest.stg lines 104-109.
    @Override
    @Test
    public void withoutAll() {
        assertThrows(UnsupportedOperationException.class, () -> this.classUnderTest().withoutAll(new LongArrayList()));
    }

    // As Eclipse's LongDoubleHashMapKeySetTest, template primitivePrimitiveHashMapKeySetTest.stg lines 111-125.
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

    // As Eclipse's LongDoubleHashMapKeySetTest, template primitivePrimitiveHashMapKeySetTest.stg lines 127-133.
    @Override
    @Test
    public void noneSatisfy() {
        super.noneSatisfy();
        assertFalse(this.newWith((long) 0, (long) 1, (long) 2).noneSatisfy(LongPredicates.equal((long) 0)));
    }

    // As Eclipse's LongDoubleHashMapKeySetTest, template primitivePrimitiveHashMapKeySetTest.stg lines 135-141.
    @Override
    @Test
    public void sum() {
        super.sum();
        assertEquals(3L, this.newWith((long) 0, (long) 1, (long) 2).sum());
    }

    // As Eclipse's LongDoubleHashMapKeySetTest, template primitivePrimitiveHashMapKeySetTest.stg lines 143-150.
    @Override
    @Test
    public void testHashCode() {
        MutableLongSet set1 = this.newWith((long) 0, (long) 1, (long) 31, (long) 32);
        MutableLongSet set2 = this.newWith((long) 32, (long) 31, (long) 1, (long) 0);
        assertEquals(set1.hashCode(), set2.hashCode());
        assertEquals(this.newObjectCollectionWith((long) 0, (long) 1, (long) 31, (long) 32).hashCode(),
                set1.hashCode());
    }

}
