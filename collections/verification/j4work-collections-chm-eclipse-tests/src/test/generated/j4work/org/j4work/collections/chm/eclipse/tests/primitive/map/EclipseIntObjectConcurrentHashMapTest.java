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

import org.eclipse.collections.impl.map.mutable.primitive.AbstractMutableIntObjectMapTestCase;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntObjectConcurrentHashMap;

/**
 * Runs the abstract map test chain of Eclipse Collections for a int-to-object map, ending in
 * {@code AbstractMutableIntObjectMapTestCase}, against {@link EclipseIntObjectConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete {@code IntObjectHashMapTest}, which tests Eclipse's
 * {@code IntObjectHashMap} and is not copied. It supplies the factories of that class with the same keys and
 * values in {@code classUnderTest()} and overrides no inherited test.
 */
public class EclipseIntObjectConcurrentHashMapTest extends AbstractMutableIntObjectMapTestCase {

    @Override
    protected EclipseIntObjectConcurrentHashMap<String> classUnderTest() {
        return EclipseIntObjectConcurrentHashMap.newWithKeysValues(
                (int) 0, "zero", (int) 31, "thirtyOne", (int) 32, "thirtyTwo");
    }

    @Override
    protected <T> EclipseIntObjectConcurrentHashMap<T> newWithKeysValues(int key1, T value1) {
        return EclipseIntObjectConcurrentHashMap.newWithKeysValues(key1, value1);
    }

    @Override
    protected <T> EclipseIntObjectConcurrentHashMap<T> newWithKeysValues(
            int key1, T value1, int key2, T value2) {
        return EclipseIntObjectConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2);
    }

    @Override
    protected <T> EclipseIntObjectConcurrentHashMap<T> newWithKeysValues(
            int key1, T value1, int key2, T value2, int key3, T value3) {
        return EclipseIntObjectConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2, key3, value3);
    }

    @Override
    protected <T> EclipseIntObjectConcurrentHashMap<T> getEmptyMap() {
        return new EclipseIntObjectConcurrentHashMap<>();
    }
}
