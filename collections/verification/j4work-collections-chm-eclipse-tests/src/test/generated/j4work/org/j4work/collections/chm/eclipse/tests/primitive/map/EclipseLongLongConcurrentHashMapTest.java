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

import org.eclipse.collections.impl.map.mutable.primitive.AbstractMutableLongLongMapTestCase;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongLongConcurrentHashMap;

/**
 * Runs the abstract map test chain of Eclipse Collections for a long-to-long map, ending in
 * {@code AbstractMutableLongLongMapTestCase}, against {@link EclipseLongLongConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete {@code LongLongHashMapTest}, which tests Eclipse's
 * {@code LongLongHashMap} and is not copied. It supplies the factories of that class with the same keys and
 * values in {@code classUnderTest()} and overrides no inherited test.
 */
public class EclipseLongLongConcurrentHashMapTest extends AbstractMutableLongLongMapTestCase {

    @Override
    protected EclipseLongLongConcurrentHashMap classUnderTest() {
        return EclipseLongLongConcurrentHashMap.newWithKeysValues(
                (long) 0, (long) 0, (long) 31, (long) 31, (long) 32, (long) 32);
    }

    @Override
    protected EclipseLongLongConcurrentHashMap newWithKeysValues(long key1, long value1) {
        return EclipseLongLongConcurrentHashMap.newWithKeysValues(key1, value1);
    }

    @Override
    protected EclipseLongLongConcurrentHashMap newWithKeysValues(
            long key1, long value1, long key2, long value2) {
        return EclipseLongLongConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2);
    }

    @Override
    protected EclipseLongLongConcurrentHashMap newWithKeysValues(
            long key1, long value1, long key2, long value2, long key3, long value3) {
        return EclipseLongLongConcurrentHashMap.newWithKeysValues(
                key1, value1, key2, value2, key3, value3);
    }

    @Override
    protected EclipseLongLongConcurrentHashMap newWithKeysValues(
            long key1, long value1, long key2, long value2, long key3, long value3,
            long key4, long value4) {
        return EclipseLongLongConcurrentHashMap.newWithKeysValues(
                key1, value1, key2, value2, key3, value3, key4, value4);
    }

    @Override
    protected EclipseLongLongConcurrentHashMap getEmptyMap() {
        return new EclipseLongLongConcurrentHashMap();
    }
}
