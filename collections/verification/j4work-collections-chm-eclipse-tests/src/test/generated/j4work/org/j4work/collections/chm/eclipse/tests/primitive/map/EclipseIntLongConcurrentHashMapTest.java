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

import org.eclipse.collections.impl.map.mutable.primitive.AbstractMutableIntLongMapTestCase;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntLongConcurrentHashMap;

/**
 * Runs the abstract map test chain of Eclipse Collections for a int-to-long map, ending in
 * {@code AbstractMutableIntLongMapTestCase}, against {@link EclipseIntLongConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete {@code IntLongHashMapTest}, which tests Eclipse's
 * {@code IntLongHashMap} and is not copied. It supplies the factories of that class with the same keys and
 * values in {@code classUnderTest()} and overrides no inherited test.
 */
public class EclipseIntLongConcurrentHashMapTest extends AbstractMutableIntLongMapTestCase {

    @Override
    protected EclipseIntLongConcurrentHashMap classUnderTest() {
        return EclipseIntLongConcurrentHashMap.newWithKeysValues(
                (int) 0, (long) 0, (int) 31, (long) 31, (int) 32, (long) 32);
    }

    @Override
    protected EclipseIntLongConcurrentHashMap newWithKeysValues(int key1, long value1) {
        return EclipseIntLongConcurrentHashMap.newWithKeysValues(key1, value1);
    }

    @Override
    protected EclipseIntLongConcurrentHashMap newWithKeysValues(
            int key1, long value1, int key2, long value2) {
        return EclipseIntLongConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2);
    }

    @Override
    protected EclipseIntLongConcurrentHashMap newWithKeysValues(
            int key1, long value1, int key2, long value2, int key3, long value3) {
        return EclipseIntLongConcurrentHashMap.newWithKeysValues(
                key1, value1, key2, value2, key3, value3);
    }

    @Override
    protected EclipseIntLongConcurrentHashMap newWithKeysValues(
            int key1, long value1, int key2, long value2, int key3, long value3,
            int key4, long value4) {
        return EclipseIntLongConcurrentHashMap.newWithKeysValues(
                key1, value1, key2, value2, key3, value3, key4, value4);
    }

    @Override
    protected EclipseIntLongConcurrentHashMap getEmptyMap() {
        return new EclipseIntLongConcurrentHashMap();
    }
}
