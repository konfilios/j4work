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

import org.eclipse.collections.impl.map.mutable.primitive.AbstractMutableIntDoubleMapTestCase;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntDoubleConcurrentHashMap;

/**
 * Runs the abstract map test chain of Eclipse Collections for a int-to-double map, ending in
 * {@code AbstractMutableIntDoubleMapTestCase}, against {@link EclipseIntDoubleConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete {@code IntDoubleHashMapTest}, which tests Eclipse's
 * {@code IntDoubleHashMap} and is not copied. It supplies the factories of that class with the same keys and
 * values in {@code classUnderTest()} and overrides no inherited test.
 */
public class EclipseIntDoubleConcurrentHashMapTest extends AbstractMutableIntDoubleMapTestCase {

    @Override
    protected EclipseIntDoubleConcurrentHashMap classUnderTest() {
        return EclipseIntDoubleConcurrentHashMap.newWithKeysValues(
                (int) 0, (double) 0, (int) 31, (double) 31, (int) 32, (double) 32);
    }

    @Override
    protected EclipseIntDoubleConcurrentHashMap newWithKeysValues(int key1, double value1) {
        return EclipseIntDoubleConcurrentHashMap.newWithKeysValues(key1, value1);
    }

    @Override
    protected EclipseIntDoubleConcurrentHashMap newWithKeysValues(
            int key1, double value1, int key2, double value2) {
        return EclipseIntDoubleConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2);
    }

    @Override
    protected EclipseIntDoubleConcurrentHashMap newWithKeysValues(
            int key1, double value1, int key2, double value2, int key3, double value3) {
        return EclipseIntDoubleConcurrentHashMap.newWithKeysValues(
                key1, value1, key2, value2, key3, value3);
    }

    @Override
    protected EclipseIntDoubleConcurrentHashMap newWithKeysValues(
            int key1, double value1, int key2, double value2, int key3, double value3,
            int key4, double value4) {
        return EclipseIntDoubleConcurrentHashMap.newWithKeysValues(
                key1, value1, key2, value2, key3, value3, key4, value4);
    }

    @Override
    protected EclipseIntDoubleConcurrentHashMap getEmptyMap() {
        return new EclipseIntDoubleConcurrentHashMap();
    }
}
