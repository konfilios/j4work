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

import org.eclipse.collections.impl.map.primitive.AbstractIntObjectMapKeyValuesViewTestCase;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntObjectConcurrentHashMap;

/**
 * Runs the abstract test chain of Eclipse Collections for the key-values view of a int-to-object map, ending in
 * {@code AbstractIntObjectMapKeyValuesViewTestCase}, against
 * {@link EclipseIntObjectConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete
 * {@code IntObjectHashMapKeyValuesViewTest}, which tests Eclipse's map class and is not copied.
 * It supplies the factories of that class with the same elements and repeats every inherited test that
 * the Eclipse class overrides, each with the lines of its template.
 */
public class EclipseIntObjectConcurrentHashMapKeyValuesViewTest extends AbstractIntObjectMapKeyValuesViewTestCase {

    @Override
    public EclipseIntObjectConcurrentHashMap<Integer> newWithKeysValues(int key1, int value1, int key2, int value2,
            int key3, int value3) {
        return EclipseIntObjectConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2, key3, value3);
    }

    @Override
    public EclipseIntObjectConcurrentHashMap<Integer> newWithKeysValues(int key1, int value1, int key2, int value2) {
        return EclipseIntObjectConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2);
    }

    @Override
    public EclipseIntObjectConcurrentHashMap<Integer> newWithKeysValues(int key1, int value1) {
        return EclipseIntObjectConcurrentHashMap.newWithKeysValues(key1, value1);
    }

    @Override
    public EclipseIntObjectConcurrentHashMap<Integer> newEmpty() {
        return EclipseIntObjectConcurrentHashMap.newMap();
    }

}
