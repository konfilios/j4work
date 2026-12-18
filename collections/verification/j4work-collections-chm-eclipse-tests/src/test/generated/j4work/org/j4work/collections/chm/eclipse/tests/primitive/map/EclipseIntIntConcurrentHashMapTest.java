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

import org.eclipse.collections.impl.map.mutable.primitive.AbstractMutableIntIntMapTestCase;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntIntConcurrentHashMap;

/**
 * Runs the abstract map test chain of Eclipse Collections for a int-to-int map, ending in
 * {@code AbstractMutableIntIntMapTestCase}, against {@link EclipseIntIntConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete {@code IntIntHashMapTest}, which tests Eclipse's
 * {@code IntIntHashMap} and is not copied. It supplies the factories of that class with the same keys and
 * values in {@code classUnderTest()} and overrides no inherited test.
 */
public class EclipseIntIntConcurrentHashMapTest extends AbstractMutableIntIntMapTestCase {

    @Override
    protected EclipseIntIntConcurrentHashMap classUnderTest() {
        return EclipseIntIntConcurrentHashMap.newWithKeysValues(
                (int) 0, (int) 0, (int) 31, (int) 31, (int) 32, (int) 32);
    }

    @Override
    protected EclipseIntIntConcurrentHashMap newWithKeysValues(int key1, int value1) {
        return EclipseIntIntConcurrentHashMap.newWithKeysValues(key1, value1);
    }

    @Override
    protected EclipseIntIntConcurrentHashMap newWithKeysValues(
            int key1, int value1, int key2, int value2) {
        return EclipseIntIntConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2);
    }

    @Override
    protected EclipseIntIntConcurrentHashMap newWithKeysValues(
            int key1, int value1, int key2, int value2, int key3, int value3) {
        return EclipseIntIntConcurrentHashMap.newWithKeysValues(
                key1, value1, key2, value2, key3, value3);
    }

    @Override
    protected EclipseIntIntConcurrentHashMap newWithKeysValues(
            int key1, int value1, int key2, int value2, int key3, int value3,
            int key4, int value4) {
        return EclipseIntIntConcurrentHashMap.newWithKeysValues(
                key1, value1, key2, value2, key3, value3, key4, value4);
    }

    @Override
    protected EclipseIntIntConcurrentHashMap getEmptyMap() {
        return new EclipseIntIntConcurrentHashMap();
    }
}
