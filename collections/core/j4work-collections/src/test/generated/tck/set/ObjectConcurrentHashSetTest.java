/*
 * J4work addition (not part of the OpenJDK TCK): runs the TCK's generic Collection tests
 * (CollectionTest, which delegates to Collection8Test) against ObjectConcurrentHashSet, the j4work
 * set that is its own hash table. Present in the set arm only: the jdk and extracted arms
 * have no such class. The harness is proved by ConcurrentHashMapViewsTest, which runs the same
 * tests against ConcurrentHashMap.newKeySet() of every arm.
 *
 * SPDX-License-Identifier: GPL-2.0-only WITH Classpath-exception-2.0
 */

package org.j4work.collections.chm.tck.set;

import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
import java.util.Collection;
import java.util.Set;
import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;

public class ObjectConcurrentHashSetTest extends JSR166TestCase {
    /**
     * Collection8Test tests that are not applicable to a hash-based set. Each is excluded by
     * name (the same one, for the same reason, as for the key-set view); no assertion of any
     * test is changed.
     */
    private static final Set<String> NOT_APPLICABLE = Set.of(
        // Passes a "bomb" whose hashCode() throws to contains() on an EMPTY collection and
        // expects it never to be consulted; a hash-based set must hash the key even when empty.
        "testEmptyMeansEmpty");

    public static void main(String[] args) {
        main(suite(), args);
    }

    public static Test suite() {
        class SetImplementation implements CollectionImplementation {
            public Class<?> klazz() { return ObjectConcurrentHashSet.class; }
            public Collection emptyCollection() { return new ObjectConcurrentHashSet<Object>(); }
            public Object makeElement(int i) { return i; }
            public boolean isConcurrent() { return true; }
            public boolean permitsNulls() { return false; }
        }
        return applicableOnly(CollectionTest.testSuite(new SetImplementation()));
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
