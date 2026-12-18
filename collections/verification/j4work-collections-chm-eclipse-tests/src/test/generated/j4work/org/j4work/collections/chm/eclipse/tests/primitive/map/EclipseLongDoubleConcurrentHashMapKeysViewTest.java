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

import org.eclipse.collections.api.LazyLongIterable;
import org.eclipse.collections.impl.lazy.primitive.AbstractLazyLongIterableTestCase;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongDoubleConcurrentHashMap;

/**
 * Runs the abstract test chain of Eclipse Collections for the keys view of a long-to-double map, ending in
 * {@code AbstractLazyLongIterableTestCase}, against
 * {@link EclipseLongDoubleConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete
 * {@code LongDoubleHashMapKeysViewTest}, which tests Eclipse's map class and is not copied.
 * It supplies the factories of that class with the same elements and repeats every inherited test that
 * the Eclipse class overrides, each with the lines of its template.
 */
public class EclipseLongDoubleConcurrentHashMapKeysViewTest extends AbstractLazyLongIterableTestCase {

    @Override
    protected LazyLongIterable classUnderTest() {
        return EclipseLongDoubleConcurrentHashMap.newWithKeysValues((long) 1, (double) 1, (long) 2, (double) 2,
                (long) 3, (double) 3).keysView();
    }

    @Override
    protected LazyLongIterable getEmptyIterable() {
        return new EclipseLongDoubleConcurrentHashMap().keysView();
    }

    @Override
    protected LazyLongIterable newWith(long element1, long element2) {
        return EclipseLongDoubleConcurrentHashMap.newWithKeysValues(element1, (double) 1, element2,
                (double) 2).keysView();
    }

}
