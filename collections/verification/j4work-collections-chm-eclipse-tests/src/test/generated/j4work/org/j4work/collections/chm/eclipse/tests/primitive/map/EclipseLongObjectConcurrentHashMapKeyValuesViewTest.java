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

import org.eclipse.collections.impl.map.primitive.AbstractLongObjectMapKeyValuesViewTestCase;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongObjectConcurrentHashMap;

/**
 * Runs the abstract test chain of Eclipse Collections for the key-values view of a long-to-object map, ending in
 * {@code AbstractLongObjectMapKeyValuesViewTestCase}, against
 * {@link EclipseLongObjectConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete
 * {@code LongObjectHashMapKeyValuesViewTest}, which tests Eclipse's map class and is not copied.
 * It supplies the factories of that class with the same elements and repeats every inherited test that
 * the Eclipse class overrides, each with the lines of its template.
 */
public class EclipseLongObjectConcurrentHashMapKeyValuesViewTest extends AbstractLongObjectMapKeyValuesViewTestCase {

    @Override
    public EclipseLongObjectConcurrentHashMap<Integer> newWithKeysValues(long key1, int value1, long key2, int value2,
            long key3, int value3) {
        return EclipseLongObjectConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2, key3, value3);
    }

    @Override
    public EclipseLongObjectConcurrentHashMap<Integer> newWithKeysValues(long key1, int value1, long key2, int value2) {
        return EclipseLongObjectConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2);
    }

    @Override
    public EclipseLongObjectConcurrentHashMap<Integer> newWithKeysValues(long key1, int value1) {
        return EclipseLongObjectConcurrentHashMap.newWithKeysValues(key1, value1);
    }

    @Override
    public EclipseLongObjectConcurrentHashMap<Integer> newEmpty() {
        return EclipseLongObjectConcurrentHashMap.newMap();
    }

}
