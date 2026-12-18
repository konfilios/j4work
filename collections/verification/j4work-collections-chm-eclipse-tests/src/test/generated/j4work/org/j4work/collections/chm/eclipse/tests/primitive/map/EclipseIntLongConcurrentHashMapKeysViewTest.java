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

import org.eclipse.collections.api.LazyIntIterable;
import org.eclipse.collections.impl.lazy.primitive.AbstractLazyIntIterableTestCase;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntLongConcurrentHashMap;

/**
 * Runs the abstract test chain of Eclipse Collections for the keys view of a int-to-long map, ending in
 * {@code AbstractLazyIntIterableTestCase}, against
 * {@link EclipseIntLongConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete
 * {@code IntLongHashMapKeysViewTest}, which tests Eclipse's map class and is not copied.
 * It supplies the factories of that class with the same elements and repeats every inherited test that
 * the Eclipse class overrides, each with the lines of its template.
 */
public class EclipseIntLongConcurrentHashMapKeysViewTest extends AbstractLazyIntIterableTestCase {

    @Override
    protected LazyIntIterable classUnderTest() {
        return EclipseIntLongConcurrentHashMap.newWithKeysValues((int) 1, (long) 1, (int) 2, (long) 2,
                (int) 3, (long) 3).keysView();
    }

    @Override
    protected LazyIntIterable getEmptyIterable() {
        return new EclipseIntLongConcurrentHashMap().keysView();
    }

    @Override
    protected LazyIntIterable newWith(int element1, int element2) {
        return EclipseIntLongConcurrentHashMap.newWithKeysValues(element1, (long) 1, element2,
                (long) 2).keysView();
    }

}
