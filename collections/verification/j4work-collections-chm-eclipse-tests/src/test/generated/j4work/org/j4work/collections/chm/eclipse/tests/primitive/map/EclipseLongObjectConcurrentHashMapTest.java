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

import org.eclipse.collections.impl.map.mutable.primitive.AbstractMutableLongObjectMapTestCase;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongObjectConcurrentHashMap;

/**
 * Runs the abstract map test chain of Eclipse Collections for a long-to-object map, ending in
 * {@code AbstractMutableLongObjectMapTestCase}, against {@link EclipseLongObjectConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete {@code LongObjectHashMapTest}, which tests Eclipse's
 * {@code LongObjectHashMap} and is not copied. It supplies the factories of that class with the same keys and
 * values in {@code classUnderTest()} and overrides no inherited test.
 */
public class EclipseLongObjectConcurrentHashMapTest extends AbstractMutableLongObjectMapTestCase {

    @Override
    protected EclipseLongObjectConcurrentHashMap<String> classUnderTest() {
        return EclipseLongObjectConcurrentHashMap.newWithKeysValues(
                (long) 0, "zero", (long) 31, "thirtyOne", (long) 32, "thirtyTwo");
    }

    @Override
    protected <T> EclipseLongObjectConcurrentHashMap<T> newWithKeysValues(long key1, T value1) {
        return EclipseLongObjectConcurrentHashMap.newWithKeysValues(key1, value1);
    }

    @Override
    protected <T> EclipseLongObjectConcurrentHashMap<T> newWithKeysValues(
            long key1, T value1, long key2, T value2) {
        return EclipseLongObjectConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2);
    }

    @Override
    protected <T> EclipseLongObjectConcurrentHashMap<T> newWithKeysValues(
            long key1, T value1, long key2, T value2, long key3, T value3) {
        return EclipseLongObjectConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2, key3, value3);
    }

    @Override
    protected <T> EclipseLongObjectConcurrentHashMap<T> getEmptyMap() {
        return new EclipseLongObjectConcurrentHashMap<>();
    }
}
