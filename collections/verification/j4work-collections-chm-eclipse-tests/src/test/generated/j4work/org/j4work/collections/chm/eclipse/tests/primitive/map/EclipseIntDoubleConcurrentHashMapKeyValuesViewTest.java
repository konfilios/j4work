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

import org.eclipse.collections.impl.map.primitive.AbstractIntDoubleMapKeyValuesViewTestCase;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntDoubleConcurrentHashMap;

/**
 * Runs the abstract test chain of Eclipse Collections for the key-values view of a int-to-double map, ending in
 * {@code AbstractIntDoubleMapKeyValuesViewTestCase}, against
 * {@link EclipseIntDoubleConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete
 * {@code IntDoubleHashMapKeyValuesViewTest}, which tests Eclipse's map class and is not copied.
 * It supplies the factories of that class with the same elements and repeats every inherited test that
 * the Eclipse class overrides, each with the lines of its template.
 */
public class EclipseIntDoubleConcurrentHashMapKeyValuesViewTest extends AbstractIntDoubleMapKeyValuesViewTestCase {

    @Override
    public EclipseIntDoubleConcurrentHashMap newWithKeysValues(int key1, double value1, int key2, double value2,
            int key3, double value3) {
        return EclipseIntDoubleConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2, key3, value3);
    }

    @Override
    public EclipseIntDoubleConcurrentHashMap newWithKeysValues(int key1, double value1, int key2, double value2) {
        return EclipseIntDoubleConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2);
    }

    @Override
    public EclipseIntDoubleConcurrentHashMap newWithKeysValues(int key1, double value1) {
        return EclipseIntDoubleConcurrentHashMap.newWithKeysValues(key1, value1);
    }

    @Override
    public EclipseIntDoubleConcurrentHashMap newEmpty() {
        return new EclipseIntDoubleConcurrentHashMap();
    }

}
