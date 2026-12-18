/*
 * Copyright (c) 2021 Goldman Sachs and others.
 * Copyright (c) 2026 the j4work-collections authors.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.j4work.collections.chm.eclipse.tests.generic.map;

import java.util.Random;

import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.test.NoDetectOptionalNullTestCase;
import org.eclipse.collections.test.map.mutable.MutableMapTestCase;
import org.j4work.collections.chm.eclipse.generic.map.EclipseObjectObjectConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Runs the trait suite of Eclipse Collections (the interfaces of {@code unit-tests-java8} with default test methods,
 * reached through {@code MutableMapTestCase} and {@code NoDetectOptionalNullTestCase}) against
 * {@link EclipseObjectObjectConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's {@code ConcurrentMutableHashMapTest} of that suite. Eclipse has three concrete
 * classes for its concurrent maps there, and this is the one whose map, like the adapter, is built on
 * {@code java.util.concurrent.ConcurrentHashMap} and rejects null keys and null values. It therefore needs no
 * override of an inherited test: Eclipse's class has none, and this class has none. The interfaces are compiled
 * unmodified from {@code upstream/java}. A test of the suite that fails against the adapter is a finding about the
 * adapter; no test is disabled and the pom excludes nothing.
 *
 * <p>The suite covers the one generic map only. Eclipse has no trait test for the primitive maps, for their views or
 * for the {@code values()} and {@code entrySet()} views of this map.
 */
public class EclipseObjectObjectConcurrentHashMapTraitTest implements MutableMapTestCase, NoDetectOptionalNullTestCase
{
    // As Eclipse's ConcurrentMutableHashMapTest (unit-tests-java8), line 24.
    private static final long CURRENT_TIME_MILLIS = System.currentTimeMillis();

    // As Eclipse's ConcurrentMutableHashMapTest (unit-tests-java8), lines 26-36.
    @Override
    public <T> MutableMap<Object, T> newWith(T... elements)
    {
        Random random = new Random(CURRENT_TIME_MILLIS);
        MutableMap<Object, T> result = EclipseObjectObjectConcurrentHashMap.newMap();
        for (T each : elements)
        {
            assertNull(result.put(random.nextDouble(), each));
        }
        return result;
    }

    // As Eclipse's ConcurrentMutableHashMapTest (unit-tests-java8), lines 38-52.
    @Override
    public <K, V> MutableMap<K, V> newWithKeysValues(Object... elements)
    {
        if (elements.length % 2 != 0)
        {
            fail(String.valueOf(elements.length));
        }

        MutableMap<K, V> result = EclipseObjectObjectConcurrentHashMap.newMap();
        for (int i = 0; i < elements.length; i += 2)
        {
            assertNull(result.put((K) elements[i], (V) elements[i + 1]));
        }
        return result;
    }

    // As Eclipse's ConcurrentMutableHashMapTest (unit-tests-java8), lines 54-58.
    @Override
    public boolean supportsNullKeys()
    {
        return false;
    }

    // As Eclipse's ConcurrentMutableHashMapTest (unit-tests-java8), lines 60-64.
    @Override
    public boolean supportsNullValues()
    {
        return false;
    }
}
