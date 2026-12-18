/*
 * Copyright (c) 2021 Goldman Sachs.
 * Copyright (c) 2026 the j4work-collections authors.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.j4work.collections.chm.eclipse.tests.generic.set;

import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.test.IterableTestCase;
import org.eclipse.collections.test.set.mutable.MutableSetTestCase;
import org.j4work.collections.chm.eclipse.generic.set.EclipseObjectConcurrentHashSet;

/**
 * Runs the trait suite of Eclipse Collections (the interfaces of {@code unit-tests-java8} with default test methods,
 * reached through {@code MutableSetTestCase}) against {@link EclipseObjectConcurrentHashSet}.
 *
 * <p>The class stands in for Eclipse's {@code UnifiedSetTest} of that suite, which implements the same interface and
 * supplies the set through {@code newWith} and nothing else: it sets no hook and overrides no test, and this class
 * does the same. The interfaces are compiled unmodified from {@code upstream/java}. Eclipse's {@code newWith} is
 * {@code final}; here it is not, because no method of this project is made final without a recorded reason. A test of
 * the suite that fails against the adapter is a finding about the adapter; no test is disabled and the pom excludes
 * nothing.
 *
 * <p>The suite covers the one generic set only. Eclipse has no trait test for its primitive sets.
 */
public class EclipseObjectConcurrentHashSetTraitTest implements MutableSetTestCase
{
    // As Eclipse's UnifiedSetTest (unit-tests-java8), lines 19-26.
    @Override
    public <T> MutableSet<T> newWith(T... elements)
    {
        MutableSet<T> result = EclipseObjectConcurrentHashSet.newSet();
        IterableTestCase.addAllTo(elements, result);
        return result;
    }
}
