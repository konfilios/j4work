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

import org.eclipse.collections.impl.map.mutable.primitive.AbstractMutableLongIntMapTestCase;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongIntConcurrentHashMap;

/**
 * Runs the abstract map test chain of Eclipse Collections for a long-to-int map, ending in
 * {@code AbstractMutableLongIntMapTestCase}, against {@link EclipseLongIntConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete {@code LongIntHashMapTest}, which tests Eclipse's
 * {@code LongIntHashMap} and is not copied. It supplies the factories of that class with the same keys and
 * values in {@code classUnderTest()} and overrides no inherited test.
 */
public class EclipseLongIntConcurrentHashMapTest extends AbstractMutableLongIntMapTestCase {

    @Override
    protected EclipseLongIntConcurrentHashMap classUnderTest() {
        return EclipseLongIntConcurrentHashMap.newWithKeysValues(
                (long) 0, (int) 0, (long) 31, (int) 31, (long) 32, (int) 32);
    }

    @Override
    protected EclipseLongIntConcurrentHashMap newWithKeysValues(long key1, int value1) {
        return EclipseLongIntConcurrentHashMap.newWithKeysValues(key1, value1);
    }

    @Override
    protected EclipseLongIntConcurrentHashMap newWithKeysValues(
            long key1, int value1, long key2, int value2) {
        return EclipseLongIntConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2);
    }

    @Override
    protected EclipseLongIntConcurrentHashMap newWithKeysValues(
            long key1, int value1, long key2, int value2, long key3, int value3) {
        return EclipseLongIntConcurrentHashMap.newWithKeysValues(
                key1, value1, key2, value2, key3, value3);
    }

    @Override
    protected EclipseLongIntConcurrentHashMap newWithKeysValues(
            long key1, int value1, long key2, int value2, long key3, int value3,
            long key4, int value4) {
        return EclipseLongIntConcurrentHashMap.newWithKeysValues(
                key1, value1, key2, value2, key3, value3, key4, value4);
    }

    @Override
    protected EclipseLongIntConcurrentHashMap getEmptyMap() {
        return new EclipseLongIntConcurrentHashMap();
    }
}
