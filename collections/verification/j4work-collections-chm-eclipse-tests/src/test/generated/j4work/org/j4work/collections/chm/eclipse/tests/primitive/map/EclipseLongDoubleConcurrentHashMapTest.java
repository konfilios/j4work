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

import org.eclipse.collections.impl.map.mutable.primitive.AbstractMutableLongDoubleMapTestCase;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongDoubleConcurrentHashMap;

/**
 * Runs the abstract map test chain of Eclipse Collections for a long-to-double map, ending in
 * {@code AbstractMutableLongDoubleMapTestCase}, against {@link EclipseLongDoubleConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete {@code LongDoubleHashMapTest}, which tests Eclipse's
 * {@code LongDoubleHashMap} and is not copied. It supplies the factories of that class with the same keys and
 * values in {@code classUnderTest()} and overrides no inherited test.
 */
public class EclipseLongDoubleConcurrentHashMapTest extends AbstractMutableLongDoubleMapTestCase {

    @Override
    protected EclipseLongDoubleConcurrentHashMap classUnderTest() {
        return EclipseLongDoubleConcurrentHashMap.newWithKeysValues(
                (long) 0, (double) 0, (long) 31, (double) 31, (long) 32, (double) 32);
    }

    @Override
    protected EclipseLongDoubleConcurrentHashMap newWithKeysValues(long key1, double value1) {
        return EclipseLongDoubleConcurrentHashMap.newWithKeysValues(key1, value1);
    }

    @Override
    protected EclipseLongDoubleConcurrentHashMap newWithKeysValues(
            long key1, double value1, long key2, double value2) {
        return EclipseLongDoubleConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2);
    }

    @Override
    protected EclipseLongDoubleConcurrentHashMap newWithKeysValues(
            long key1, double value1, long key2, double value2, long key3, double value3) {
        return EclipseLongDoubleConcurrentHashMap.newWithKeysValues(
                key1, value1, key2, value2, key3, value3);
    }

    @Override
    protected EclipseLongDoubleConcurrentHashMap newWithKeysValues(
            long key1, double value1, long key2, double value2, long key3, double value3,
            long key4, double value4) {
        return EclipseLongDoubleConcurrentHashMap.newWithKeysValues(
                key1, value1, key2, value2, key3, value3, key4, value4);
    }

    @Override
    protected EclipseLongDoubleConcurrentHashMap getEmptyMap() {
        return new EclipseLongDoubleConcurrentHashMap();
    }
}
