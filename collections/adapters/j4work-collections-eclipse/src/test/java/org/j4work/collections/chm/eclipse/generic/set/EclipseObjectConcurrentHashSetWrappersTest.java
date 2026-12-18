package org.j4work.collections.chm.eclipse.generic.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.set.ImmutableSet;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.impl.set.mutable.SynchronizedMutableSet;
import org.eclipse.collections.impl.set.mutable.UnmodifiableMutableSet;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * What is ours in the wrappers that {@code asUnmodifiable()} and {@code asSynchronized()} of the set return and in the
 * immutable copies: the read-only wrapper is Eclipse's own class, throws on every write and leaves the set as it was,
 * and shows the writes made to the set afterwards; the synchronized wrapper is Eclipse's own class and writes through;
 * {@code toImmutable()} of the set and of both wrappers copies and never fails while another thread adds and removes;
 * and {@code toArray()} is one traversal of the table, which the immutable copy and a copy by {@code ArrayList} rely
 * on to see no size that changed between two steps. The methods of Eclipse's wrappers that only forward are Eclipse's
 * to test.
 */
class EclipseObjectConcurrentHashSetWrappersTest {

    private static final int ITERATIONS = 20000;
    private static final int FIRST_CHURNING = 7;
    private static final int SECOND_CHURNING = 8;
    private static final int LARGEST_COPY = 4;

    private static EclipseObjectConcurrentHashSet<@Nullable Integer> filled() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = new EclipseObjectConcurrentHashSet<>();
        set.add(1);
        set.add(2);
        return set;
    }

    @Test
    void theReadOnlyWrapperIsEclipsesClassAndFollowsTheSet() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = filled();
        final MutableSet<@Nullable Integer> view = set.asUnmodifiable();
        assertEquals(UnmodifiableMutableSet.class, view.getClass());
        set.add(3);
        set.add(null);
        set.remove(1);
        final Set<@Nullable Integer> expected = Sets.mutable.of(2, 3, null);
        assertEquals(expected, view);
        assertEquals(3, view.size());
        assertTrue(view.contains(null));
        assertFalse(view.contains(1));
        assertTrue(view.anySatisfy(each -> each != null && each == 3));
    }

    @Test
    void everyWriteThroughTheReadOnlyWrapperThrowsAndLeavesTheSetAsItWas() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = filled();
        final MutableSet<@Nullable Integer> view = set.asUnmodifiable();
        final Iterator<@Nullable Integer> iterator = view.iterator();
        assertThrows(UnsupportedOperationException.class, () -> view.add(3));
        assertThrows(UnsupportedOperationException.class, () -> view.remove(1));
        assertThrows(UnsupportedOperationException.class, view::clear);
        assertThrows(UnsupportedOperationException.class, () -> view.addAll(Set.of(3, 4)));
        assertThrows(UnsupportedOperationException.class, () -> view.removeAll(Set.of(1)));
        assertThrows(UnsupportedOperationException.class, () -> view.retainAll(Set.of(1)));
        assertThrows(UnsupportedOperationException.class, () -> view.removeIf(each -> true));
        assertThrows(UnsupportedOperationException.class, () -> view.with(3));
        assertThrows(UnsupportedOperationException.class, () -> view.without(1));
        assertThrows(UnsupportedOperationException.class, () -> {
            iterator.next();
            iterator.remove();
        });
        assertEquals(Set.of(1, 2), set);
    }

    @Test
    void theSynchronizedWrapperIsEclipsesClassAndWritesThrough() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = filled();
        final MutableSet<@Nullable Integer> wrapper = set.asSynchronized();
        assertEquals(SynchronizedMutableSet.class, wrapper.getClass());
        assertTrue(wrapper.add(3));
        assertTrue(wrapper.add(null));
        assertFalse(wrapper.add(3));
        assertTrue(set.contains(3));
        assertTrue(set.contains(null));
        assertTrue(wrapper.remove(1));
        assertFalse(set.contains(1));
        assertTrue(wrapper.addAll(Set.of(4, 5)));
        assertEquals(Sets.mutable.of(2, 3, null, 4, 5), set);
        wrapper.clear();
        assertTrue(set.isEmpty());
    }

    @Test
    void toImmutableOfTheSetAndOfBothWrappersHasTheContents() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = filled();
        set.add(null);
        final Set<@Nullable Integer> expected = Sets.mutable.of(1, 2, null);
        assertEquals(expected, set.toImmutable().toSet());
        assertEquals(expected, set.asUnmodifiable().toImmutable().toSet());
        assertEquals(expected, set.asSynchronized().toImmutable().toSet());
        final ImmutableSet<@Nullable Integer> copy = set.toImmutable();
        set.add(3);
        assertEquals(3, copy.size());
        assertEquals(4, set.toImmutable().size());
    }

    @Test
    void toImmutableOfTheSetAndOfBothWrappersNeverFailsWhileAnotherThreadAddsAndRemoves()
            throws InterruptedException {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = filled();
        final ConcurrentLinkedQueue<Throwable> failures = new ConcurrentLinkedQueue<>();
        final Thread writer = new Thread(() -> {
            for (int round = 0; round < ITERATIONS; round++) {
                set.add(FIRST_CHURNING);
                set.add(SECOND_CHURNING);
                set.remove(FIRST_CHURNING);
                set.remove(SECOND_CHURNING);
            }
        });
        final Thread reader = new Thread(() -> {
            try {
                for (int round = 0; round < ITERATIONS; round++) {
                    assertCopyOfTheChurningSet(set.toImmutable());
                    assertCopyOfTheChurningSet(set.asUnmodifiable().toImmutable());
                    assertCopyOfTheChurningSet(set.asSynchronized().toImmutable());
                }
            } catch (RuntimeException | Error thrown) {
                failures.add(thrown);
            }
        });
        writer.start();
        reader.start();
        writer.join();
        reader.join();
        assertEquals(0, failures.size(), "a copy failed while the set was written: " + failures.peek());
    }

    /**
     * Holds what is true of a copy of the set at every interleaving: both elements that no writer removes are in it,
     * and no element other than the four that any writer adds.
     */
    private static void assertCopyOfTheChurningSet(ImmutableSet<@Nullable Integer> copy) {
        assertTrue(copy.contains(1), "element 1 is missing from " + copy);
        assertTrue(copy.contains(2), "element 2 is missing from " + copy);
        assertTrue(copy.size() <= LARGEST_COPY, "a copy of more than four elements: " + copy);
        assertTrue(Sets.mutable.of(1, 2, FIRST_CHURNING, SECOND_CHURNING).containsAllIterable(copy),
                "an element that no writer adds is in " + copy);
    }

    @Test
    void toArrayIsOneTraversalOfTheTableInEveryFormAndThroughEveryWrapperAndCopy() {
        final ElementIteratorCountingSet<@Nullable Integer> set = new ElementIteratorCountingSet<>();
        set.add(1);
        set.add(2);
        set.add(null);
        set.resetIteratorCount();
        assertEquals(3, set.toArray().length);
        assertEquals(1, set.iteratorCount(), "toArray()");
        set.resetIteratorCount();
        assertEquals(3, set.toArray(new Integer[0]).length);
        assertEquals(1, set.iteratorCount(), "toArray(array that is too small)");
        set.resetIteratorCount();
        assertEquals(3, set.toArray(new Integer[3]).length);
        assertEquals(1, set.iteratorCount(), "toArray(array that fits)");
        set.resetIteratorCount();
        assertEquals(3, set.asUnmodifiable().toArray().length);
        assertEquals(1, set.iteratorCount(), "asUnmodifiable().toArray()");
        set.resetIteratorCount();
        assertEquals(3, set.asSynchronized().toArray().length);
        assertEquals(1, set.iteratorCount(), "asSynchronized().toArray()");
        set.resetIteratorCount();
        assertEquals(3, new ArrayList<>(set).size());
        assertEquals(1, set.iteratorCount(), "new ArrayList<>(set)");
        set.resetIteratorCount();
        assertEquals(3, set.toImmutable().size());
        assertEquals(1, set.iteratorCount(), "toImmutable()");
        set.resetIteratorCount();
        assertEquals(3, set.asUnmodifiable().toImmutable().size());
        assertEquals(1, set.iteratorCount(), "asUnmodifiable().toImmutable()");
        set.resetIteratorCount();
        assertEquals(3, set.asSynchronized().toImmutable().size());
        assertEquals(1, set.iteratorCount(), "asSynchronized().toImmutable()");
    }
}
