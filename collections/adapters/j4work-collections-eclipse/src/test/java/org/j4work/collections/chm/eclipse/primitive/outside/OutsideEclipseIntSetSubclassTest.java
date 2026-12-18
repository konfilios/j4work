// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.outside;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.eclipse.collections.api.factory.primitive.IntSets;
import org.eclipse.collections.api.iterator.MutableIntIterator;
import org.eclipse.collections.api.set.primitive.MutableIntSet;
import org.eclipse.collections.impl.set.mutable.primitive.IntHashSet;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * A subclass written outside the package of the adapter compiles against its public and protected members only, and
 * behaves as the adapter: the operations, the equality with Eclipse's sets, the methods that return the set itself,
 * and the copies that are Eclipse's own sets.
 */
class OutsideEclipseIntSetSubclassTest {

    private static final int ELEMENT_COUNT = 200;

    private static OutsideEclipseIntSetSubclass filled() {
        final OutsideEclipseIntSetSubclass set = new OutsideEclipseIntSetSubclass();
        for (int element = 0; element < ELEMENT_COUNT; element++) {
            set.add(element);
        }
        return set;
    }

    @Test
    void everyConstructorBuildsASetThatWorks() {
        final IntHashSet source = IntHashSet.newSetWith(1, 2, 3);
        assertTrue(new OutsideEclipseIntSetSubclass().isEmpty());
        assertTrue(new OutsideEclipseIntSetSubclass(100).isEmpty());
        assertEquals(TablePolicy.DEFAULT, new OutsideEclipseIntSetSubclass().policy());
        assertTrue(new OutsideEclipseIntSetSubclass(TablePolicy.DEFAULT).isEmpty());
        assertEquals(source, new OutsideEclipseIntSetSubclass(source));
    }

    @Test
    void theOperationsWorkAndTheSetEqualsEclipsesSetWithTheSameElements() {
        final OutsideEclipseIntSetSubclass set = filled();
        final IntHashSet reference = new IntHashSet();
        for (int element = 0; element < ELEMENT_COUNT; element++) {
            reference.add(element);
        }
        assertEquals(reference, set);
        assertEquals(set, reference);
        assertEquals(reference.hashCode(), set.hashCode());
        assertTrue(set.remove(5));
        assertFalse(set.remove(5));
        assertFalse(set.contains(5));
        assertEquals(ELEMENT_COUNT - 1, set.size());
        assertEquals(reference.sum() - 5, set.sum());
    }

    @Test
    void theIteratorOfTheSubclassRemovesTheElementsItReturned() {
        final OutsideEclipseIntSetSubclass set = filled();
        final MutableIntIterator iterator = set.intIterator();
        final List<Integer> removed = new ArrayList<>();
        while (iterator.hasNext()) {
            final int element = iterator.next();
            if (element % 2 == 0) {
                iterator.remove();
                removed.add(element);
            }
        }
        assertEquals(ELEMENT_COUNT / 2, removed.size());
        assertEquals(ELEMENT_COUNT / 2, set.size());
        assertTrue(set.noneSatisfy(element -> element % 2 == 0));
    }

    @Test
    void theMethodsThatChangeTheSetReturnTheSubclassInstanceItself() {
        final OutsideEclipseIntSetSubclass set = new OutsideEclipseIntSetSubclass();
        assertSame(set, set.with(1));
        assertSame(set, set.withAll(IntSets.mutable.of(2, 3)));
        assertSame(set, set.without(1));
        assertSame(set, set.withoutAll(IntSets.mutable.of(2)));
        assertEquals(IntSets.mutable.of(3), set);
    }

    @Test
    void theCopiesAreEclipsesOwnSetsAndLeaveTheSubclassAlone() {
        final OutsideEclipseIntSetSubclass set = filled();
        final MutableIntSet selected = set.select(element -> element < 10);
        assertEquals(10, selected.size());
        assertEquals(IntHashSet.class, selected.getClass());
        selected.clear();
        assertEquals(ELEMENT_COUNT, set.size());
        assertEquals(IntHashSet.class, set.toSet().getClass());
        assertEquals(ELEMENT_COUNT, set.toSet().size());
    }
}
