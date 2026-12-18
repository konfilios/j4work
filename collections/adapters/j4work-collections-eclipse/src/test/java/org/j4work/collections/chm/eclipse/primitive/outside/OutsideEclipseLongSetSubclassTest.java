// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.outside;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.eclipse.collections.api.factory.primitive.LongSets;
import org.eclipse.collections.api.iterator.MutableLongIterator;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.impl.set.mutable.primitive.LongHashSet;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * A subclass written outside the package of the adapter compiles against its public and protected members only, and
 * behaves as the adapter: the operations, the equality with Eclipse's sets, the methods that return the set itself,
 * and the copies that are Eclipse's own sets.
 */
class OutsideEclipseLongSetSubclassTest {

    private static final int ELEMENT_COUNT = 200;

    private static OutsideEclipseLongSetSubclass filled() {
        final OutsideEclipseLongSetSubclass set = new OutsideEclipseLongSetSubclass();
        for (int element = 0; element < ELEMENT_COUNT; element++) {
            set.add(element);
        }
        return set;
    }

    @Test
    void everyConstructorBuildsASetThatWorks() {
        final LongHashSet source = LongHashSet.newSetWith(1, 2, 3);
        assertTrue(new OutsideEclipseLongSetSubclass().isEmpty());
        assertTrue(new OutsideEclipseLongSetSubclass(100).isEmpty());
        assertEquals(TablePolicy.DEFAULT, new OutsideEclipseLongSetSubclass().policy());
        assertTrue(new OutsideEclipseLongSetSubclass(TablePolicy.DEFAULT).isEmpty());
        assertEquals(source, new OutsideEclipseLongSetSubclass(source));
    }

    @Test
    void theOperationsWorkAndTheSetEqualsEclipsesSetWithTheSameElements() {
        final OutsideEclipseLongSetSubclass set = filled();
        final LongHashSet reference = new LongHashSet();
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
        final OutsideEclipseLongSetSubclass set = filled();
        final MutableLongIterator iterator = set.longIterator();
        final List<Long> removed = new ArrayList<>();
        while (iterator.hasNext()) {
            final long element = iterator.next();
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
        final OutsideEclipseLongSetSubclass set = new OutsideEclipseLongSetSubclass();
        assertSame(set, set.with(1));
        assertSame(set, set.withAll(LongSets.mutable.of(2, 3)));
        assertSame(set, set.without(1));
        assertSame(set, set.withoutAll(LongSets.mutable.of(2)));
        assertEquals(LongSets.mutable.of(3), set);
    }

    @Test
    void theCopiesAreEclipsesOwnSetsAndLeaveTheSubclassAlone() {
        final OutsideEclipseLongSetSubclass set = filled();
        final MutableLongSet selected = set.select(element -> element < 10);
        assertEquals(10, selected.size());
        assertEquals(LongHashSet.class, selected.getClass());
        selected.clear();
        assertEquals(ELEMENT_COUNT, set.size());
        assertEquals(LongHashSet.class, set.toSet().getClass());
        assertEquals(ELEMENT_COUNT, set.toSet().size());
    }
}
