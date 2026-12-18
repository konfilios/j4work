package org.j4work.collections.chm.eclipse.generic.outside;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.impl.set.mutable.UnifiedSet;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.generic.set.EclipseObjectConcurrentHashSet;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * A subclass written outside the package of the adapter compiles against its public and protected members only, and
 * behaves as the adapter: the operations, the equality with Eclipse's sets, the methods that return the set itself,
 * the iterator that removes, and the copies, which are sets of the adapter's own class.
 */
class OutsideEclipseObjectSetSubclassTest {

    private static final int ELEMENT_COUNT = 200;

    private static OutsideEclipseObjectSetSubclass<@Nullable Integer> filled() {
        final OutsideEclipseObjectSetSubclass<@Nullable Integer> set = new OutsideEclipseObjectSetSubclass<>();
        for (int element = 0; element < ELEMENT_COUNT; element++) {
            set.add(element);
        }
        set.add(null);
        return set;
    }

    @Test
    void everyConstructorBuildsASetThatWorks() {
        final List<@Nullable Integer> source = Arrays.asList(1, null, 3);
        assertTrue(new OutsideEclipseObjectSetSubclass<String>().isEmpty());
        assertTrue(new OutsideEclipseObjectSetSubclass<String>(100).isEmpty());
        assertEquals(TablePolicy.DEFAULT, new OutsideEclipseObjectSetSubclass<String>().policy());
        assertTrue(new OutsideEclipseObjectSetSubclass<String>(TablePolicy.DEFAULT).isEmpty());
        assertEquals(new HashSet<>(source), new OutsideEclipseObjectSetSubclass<>(source));
    }

    @Test
    void theOperationsWorkAndTheSetEqualsEclipsesSetWithTheSameElements() {
        final OutsideEclipseObjectSetSubclass<@Nullable Integer> set = filled();
        final UnifiedSet<@Nullable Integer> reference = new UnifiedSet<>();
        for (int element = 0; element < ELEMENT_COUNT; element++) {
            reference.add(element);
        }
        reference.add(null);
        assertEquals(reference, set);
        assertEquals(set, reference);
        assertEquals(reference.hashCode(), set.hashCode());
        assertTrue(set.remove(5));
        assertFalse(set.remove(5));
        assertFalse(set.contains(5));
        assertTrue(set.contains(null));
        assertEquals(ELEMENT_COUNT, set.size());
    }

    @Test
    void theIteratorOfTheSubclassRemovesTheElementsItReturned() {
        final OutsideEclipseObjectSetSubclass<@Nullable Integer> set = filled();
        final Iterator<@Nullable Integer> iterator = set.iterator();
        int removedCount = 0;
        while (iterator.hasNext()) {
            final Integer element = iterator.next();
            if (element == null || element % 2 == 0) {
                iterator.remove();
                removedCount++;
            }
        }
        assertEquals(ELEMENT_COUNT / 2 + 1, removedCount);
        assertEquals(ELEMENT_COUNT / 2, set.size());
        assertFalse(set.contains(null));
        assertTrue(set.noneSatisfy(element -> element == null || element % 2 == 0));
    }

    @Test
    void theMethodsThatChangeTheSetReturnTheSubclassInstanceItself() {
        final OutsideEclipseObjectSetSubclass<@Nullable Integer> set = new OutsideEclipseObjectSetSubclass<>();
        assertSame(set, set.with(1));
        assertSame(set, set.with(2, 3));
        assertSame(set, set.with(4, 5, 6));
        assertSame(set, set.with(9, 10, 11, 12));
        assertSame(set, set.withAll(Sets.mutable.of(7, 8)));
        assertSame(set, set.without(1));
        assertSame(set, set.withoutAll(Sets.mutable.of(2)));
        assertEquals(Sets.mutable.of(3, 4, 5, 6, 7, 8, 9, 10, 11, 12), set);
    }

    @Test
    void theCopiesAreSetsOfTheAdaptersOwnClassAndLeaveTheSubclassAlone() {
        final OutsideEclipseObjectSetSubclass<@Nullable Integer> set = filled();
        final MutableSet<@Nullable Integer> selected = set.select(element -> element != null && element < 10);
        assertEquals(10, selected.size());
        assertEquals(EclipseObjectConcurrentHashSet.class, selected.getClass());
        assertEquals(EclipseObjectConcurrentHashSet.class, set.newEmpty().getClass());
        assertEquals(EclipseObjectConcurrentHashSet.class, set.clone().getClass());
        assertEquals(set, set.clone());
        assertNotSame(set, set.clone());
        selected.clear();
        assertEquals(ELEMENT_COUNT + 1, set.size());
        assertEquals(ELEMENT_COUNT + 1, set.toSet().size());
    }
}
