/*
 * J4work addition (not part of the OpenJDK TCK): runs the TCK's generic Collection tests
 * (CollectionTest, which delegates to Collection8Test) against the key-set view of the
 * ConcurrentHashMap under test, the only ConcurrentHashMap view that supports add.
 *
 * SPDX-License-Identifier: GPL-2.0-only WITH Classpath-exception-2.0
 */

package org.j4work.collections.chm.tck.j4work;

import org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap;
import org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView; // J4WORK-INDIRECTION: the key set view type of this arm
import java.util.Collection;
import java.util.Set;
import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;

public class ConcurrentHashMapViewsTest extends JSR166TestCase {
    /**
     * Collection8Test tests that are not applicable to a hash-based set. Each is excluded by
     * name; no assertion of any test is changed.
     */
    private static final Set<String> NOT_APPLICABLE = Set.of(
        // Passes a "bomb" whose hashCode() throws to contains() on an EMPTY collection and
        // expects it never to be consulted; a hash-based set must hash the key even when empty.
        "testEmptyMeansEmpty");

    public static void main(String[] args) {
        main(suite(), args);
    }

    public static Test suite() {
        class KeySetImplementation implements CollectionImplementation {
            public Class<?> klazz() { return ConcurrentHashMapKeySetView.class; }
            public Collection emptyCollection() { return ObjectObjectConcurrentHashMap.newKeySet(); }
            public Object makeElement(int i) { return i; }
            public boolean isConcurrent() { return true; }
            public boolean permitsNulls() { return false; }
        }
        return applicableOnly(CollectionTest.testSuite(new KeySetImplementation()));
    }

    private static Test applicableOnly(Test test) {
        if (test instanceof TestSuite) {
            TestSuite source = (TestSuite) test;
            TestSuite kept = new TestSuite(source.getName());
            for (int i = 0; i < source.testCount(); i++) {
                Test child = applicableOnly(source.testAt(i));
                if (child != null) kept.addTest(child);
            }
            return kept;
        }
        if (test instanceof TestCase && NOT_APPLICABLE.contains(((TestCase) test).getName()))
            return null;
        return test;
    }
}
