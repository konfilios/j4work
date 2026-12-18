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

import org.eclipse.collections.impl.map.primitive.AbstractLongDoubleMapKeyValuesViewTestCase;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongDoubleConcurrentHashMap;

/**
 * Runs the abstract test chain of Eclipse Collections for the key-values view of a long-to-double map, ending in
 * {@code AbstractLongDoubleMapKeyValuesViewTestCase}, against
 * {@link EclipseLongDoubleConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete
 * {@code LongDoubleHashMapKeyValuesViewTest}, which tests Eclipse's map class and is not copied.
 * It supplies the factories of that class with the same elements and repeats every inherited test that
 * the Eclipse class overrides, each with the lines of its template.
 */
public class EclipseLongDoubleConcurrentHashMapKeyValuesViewTest extends AbstractLongDoubleMapKeyValuesViewTestCase {

    @Override
    public EclipseLongDoubleConcurrentHashMap newWithKeysValues(long key1, double value1, long key2, double value2,
            long key3, double value3) {
        return EclipseLongDoubleConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2, key3, value3);
    }

    @Override
    public EclipseLongDoubleConcurrentHashMap newWithKeysValues(long key1, double value1, long key2, double value2) {
        return EclipseLongDoubleConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2);
    }

    @Override
    public EclipseLongDoubleConcurrentHashMap newWithKeysValues(long key1, double value1) {
        return EclipseLongDoubleConcurrentHashMap.newWithKeysValues(key1, value1);
    }

    @Override
    public EclipseLongDoubleConcurrentHashMap newEmpty() {
        return new EclipseLongDoubleConcurrentHashMap();
    }

}
