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
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongObjectConcurrentHashMap;

/**
 * Runs the abstract test chain of Eclipse Collections for the keys view of a long-to-object map, ending in
 * {@code AbstractLazyLongIterableTestCase}, against
 * {@link EclipseLongObjectConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete
 * {@code LongObjectHashMapKeysViewTest}, which tests Eclipse's map class and is not copied.
 * It supplies the factories of that class with the same elements and repeats every inherited test that
 * the Eclipse class overrides, each with the lines of its template.
 */
public class EclipseLongObjectConcurrentHashMapKeysViewTest extends AbstractLazyLongIterableTestCase {

    @Override
    protected LazyLongIterable classUnderTest() {
        return EclipseLongObjectConcurrentHashMap.newWithKeysValues((long) 1, 1, (long) 2, 2, (long) 3, 3).keysView();
    }

    @Override
    protected LazyLongIterable getEmptyIterable() {
        return EclipseLongObjectConcurrentHashMap.newMap().keysView();
    }

    @Override
    protected LazyLongIterable newWith(long element1, long element2) {
        return EclipseLongObjectConcurrentHashMap.newWithKeysValues(element1, 1, element2, 2).keysView();
    }

}
