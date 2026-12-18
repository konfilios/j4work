// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.ConcurrentLinkedQueue;
import org.eclipse.collections.api.factory.primitive.LongSets;
import org.eclipse.collections.api.set.primitive.LongSet;
import org.eclipse.collections.api.set.primitive.ImmutableLongSet;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.impl.set.mutable.primitive.SynchronizedLongSet;
import org.eclipse.collections.impl.set.mutable.primitive.UnmodifiableLongSet;
import org.junit.jupiter.api.Test;

/**
 * What is ours in the wrappers that {@code asUnmodifiable()} and {@code asSynchronized()} return: the read-only
 * wrapper and the synchronized wrapper of Eclipse over the set, live views, and the immutable copies that
 * {@code toImmutable()} and {@code freeze()} make. The methods of Eclipse's wrappers that only forward are Eclipse's
 * to test.
 */
class LiveLongSetWrappersTest {

    private static final int ITERATIONS = 20000;
    private static final int LAST_ELEMENT = 7;

    private static EclipseLongConcurrentHashSet filled() {
        return EclipseLongConcurrentHashSet.newSetWith(1, 2);
    }

    @Test
    void theWrappersAreEclipsesOwnClassesOverTheSet() {
        final EclipseLongConcurrentHashSet set = filled();
        assertInstanceOf(UnmodifiableLongSet.class, set.asUnmodifiable());
        assertInstanceOf(SynchronizedLongSet.class, set.asSynchronized());
        assertNotSame(set, set.asUnmodifiable());
        assertNotSame(set, set.asSynchronized());
    }

    @Test
    void theReadOnlyViewIsLiveAndItsToImmutableHasTheContents() {
        final EclipseLongConcurrentHashSet set = filled();
        final MutableLongSet view = set.asUnmodifiable();
        set.add(3);
        assertEquals(3, view.size());
        assertTrue(view.contains(3));
        assertEquals(LongSets.mutable.of(1, 2, 3), view.toImmutable());
        set.remove(1);
        assertFalse(view.contains(1));
        assertEquals(2, view.size());
        assertArrayEquals(new long[] {2, 3}, view.toSortedArray());
    }

    @Test
    void theSynchronizedWrapperWritesThroughAndItsToImmutableHasTheContents() {
        final EclipseLongConcurrentHashSet set = filled();
        final MutableLongSet wrapper = set.asSynchronized();
        assertTrue(wrapper.add(3));
        assertTrue(set.contains(3));
        assertTrue(wrapper.remove(1));
        assertFalse(set.contains(1));
        wrapper.clear();
        assertTrue(set.isEmpty());
        wrapper.addAll(5, 6);
        final ImmutableLongSet copy = wrapper.toImmutable();
        assertEquals(set, copy);
        assertEquals(2, copy.size());
    }

    @Test
    void everyWriteThroughTheReadOnlyFormThrowsAndLeavesTheSetAsItWas() {
        final EclipseLongConcurrentHashSet set = filled();
        final MutableLongSet view = set.asUnmodifiable();
        assertThrows(UnsupportedOperationException.class, () -> view.add(3));
        assertThrows(UnsupportedOperationException.class, () -> view.remove(1));
        assertThrows(UnsupportedOperationException.class, view::clear);
        assertThrows(UnsupportedOperationException.class, () -> view.addAll(5, 6));
        assertThrows(UnsupportedOperationException.class, () -> view.addAll(LongSets.mutable.of(5)));
        assertThrows(UnsupportedOperationException.class, () -> view.removeAll(1, 2));
        assertThrows(UnsupportedOperationException.class, () -> view.removeAll(LongSets.mutable.of(1)));
        assertThrows(UnsupportedOperationException.class, () -> view.retainAll(1));
        assertThrows(UnsupportedOperationException.class, () -> view.retainAll(LongSets.mutable.of(1)));
        assertThrows(UnsupportedOperationException.class, () -> view.removeIf(element -> true));
        assertThrows(UnsupportedOperationException.class, () -> view.with(9));
        assertThrows(UnsupportedOperationException.class, () -> view.without(1));
        assertThrows(UnsupportedOperationException.class, () -> view.withAll(LongSets.mutable.of(9)));
        assertThrows(UnsupportedOperationException.class, () -> view.withoutAll(LongSets.mutable.of(1)));
        assertThrows(UnsupportedOperationException.class, () -> view.longIterator().remove());
        assertEquals(2, set.size());
        assertTrue(set.contains(1));
        assertTrue(set.contains(2));
    }

    @Test
    void theImmutableCopiesDoNotFollowLaterWritesToTheSet() {
        final EclipseLongConcurrentHashSet set = filled();
        final ImmutableLongSet immutable = set.toImmutable();
        final LongSet frozen = set.freeze();
        set.add(3);
        set.remove(1);
        assertEquals(LongSets.mutable.of(1, 2), immutable);
        assertEquals(LongSets.mutable.of(1, 2), frozen);
        assertEquals(LongSets.mutable.of(2, 3), set);
    }

    @Test
    void theCopiesNeverFailWhileTheLastElementIsReplaced() throws InterruptedException {
        final EclipseLongConcurrentHashSet set = new EclipseLongConcurrentHashSet();
        set.add(LAST_ELEMENT);
        final ConcurrentLinkedQueue<Throwable> failures = new ConcurrentLinkedQueue<>();
        final Thread writer = new Thread(() -> {
            for (int round = 0; round < ITERATIONS; round++) {
                set.remove(LAST_ELEMENT);
                set.add(LAST_ELEMENT);
            }
        });
        final Thread reader = new Thread(() -> {
            try {
                for (int round = 0; round < ITERATIONS; round++) {
                    assertZeroOrOne(set.toImmutable().toArray());
                    assertZeroOrOne(set.freeze().toArray());
                    assertZeroOrOne(set.asUnmodifiable().toImmutable().toArray());
                    assertZeroOrOne(set.asSynchronized().toImmutable().toArray());
                    assertZeroOrOne(set.select(element -> true).toArray());
                }
            } catch (Throwable thrown) {
                failures.add(thrown);
            }
        });
        writer.start();
        reader.start();
        writer.join();
        reader.join();
        assertEquals(0, failures.size(), "a copy failed while the last element was replaced: " + failures.peek());
    }

    private static void assertZeroOrOne(long[] elements) {
        assertTrue(elements.length <= 1, "more than one element: " + elements.length);
        if (elements.length == 1) {
            assertEquals(LAST_ELEMENT, elements[0]);
        }
    }
}
