// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ListIterator;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

/**
 * Every sequence of up to four steps and positionings, applied to a cursor of a {@code IntConcurrentSkipListSet}
 * that does not change and to the {@code java.util.ListIterator} over a sorted list of the elements within the bounds
 * of the cursor, comparing every result and every element stepped over. An operation is a number: zero is
 * {@code moveNext}, one is {@code movePrevious}, the next five are {@code positionBefore} of the five probe keys and
 * the last five {@code positionAfter} of them.
 */
class IntSkipListCursorDifferentialTest {

    private static final int LONGEST_SEQUENCE = 4;

    private static final int PROBES = 5;

    private static final int FIRST_BEFORE = 2;

    private static final int FIRST_AFTER = FIRST_BEFORE + PROBES;

    private static final int OPERATIONS = FIRST_AFTER + PROBES;

    private final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();

    private List<Integer> within = new ArrayList<>();

    private int[] probes = new int[PROBES];

    private IntSkipListCursor cursor = set.newElementCursor(Integer.MIN_VALUE, Integer.MAX_VALUE);

    private ListIterator<Integer> walk = within.listIterator();

    @Test
    void theCursorOverAnEmptySetWalksAsTheListIteratorDoes() {
        final int[] elements = {};
        probes = new int[] {0, 1, -10, 10, Integer.MAX_VALUE};
        assertEverySequence(elements, Integer.MIN_VALUE, Integer.MAX_VALUE);
        assertEverySequence(elements, -5, 5);
    }

    @Test
    void theCursorOverOneElementWalksAsTheListIteratorDoes() {
        final int[] elements = {10};
        probes = new int[] {10, 7, 4, 20, Integer.MAX_VALUE};
        assertEverySequence(elements, Integer.MIN_VALUE, Integer.MAX_VALUE);
        assertEverySequence(elements, 5, 15);
        assertEverySequence(elements, 11, 15);
    }

    @Test
    void theCursorOverFiveElementsWalksAsTheListIteratorDoes() {
        final int[] elements = {10, 20, 30, 40, 50};
        probes = new int[] {30, 35, 5, 55, Integer.MAX_VALUE};
        assertEverySequence(elements, Integer.MIN_VALUE, Integer.MAX_VALUE);
        assertEverySequence(elements, 15, 45);
    }

    @Test
    void theCursorOverTheEndsOfTheTypeWalksAsTheListIteratorDoes() {
        final int[] elements = {Integer.MIN_VALUE, Integer.MIN_VALUE + 1, 0, Integer.MAX_VALUE - 1,
            Integer.MAX_VALUE};
        probes = new int[] {0, 1, Integer.MIN_VALUE, Integer.MAX_VALUE - 1, Integer.MAX_VALUE};
        assertEverySequence(elements, Integer.MIN_VALUE, Integer.MAX_VALUE);
        assertEverySequence(elements, Integer.MIN_VALUE + 1, Integer.MAX_VALUE - 1);
    }

    /**
     * Runs every sequence of one to {@code LONGEST_SEQUENCE} operations over a set of the given elements, which are
     * ascending, with a cursor of the given bounds.
     */
    private void assertEverySequence(int[] elements, int first, int last) {
        set.clear();
        within = new ArrayList<>();
        for (final int element : elements) {
            set.add(element);
            if (element >= first && element <= last) {
                within.add(Integer.valueOf(element));
            }
        }
        int sequences = 1;
        for (int length = 1; length <= LONGEST_SEQUENCE; length++) {
            sequences *= OPERATIONS;
            for (int sequence = 0; sequence < sequences; sequence++) {
                cursor = set.newElementCursor(first, last);
                walk = within.listIterator();
                assertSequence(sequence, length);
            }
        }
    }

    private void assertSequence(int sequence, int length) {
        final int[] operations = new int[length];
        int rest = sequence;
        for (int step = 0; step < length; step++) {
            operations[step] = rest % OPERATIONS;
            rest /= OPERATIONS;
            apply(operations[step], () -> "operations " + Arrays.toString(operations) + " on " + within
                    + ", probes " + Arrays.toString(probes));
        }
    }

    private void apply(int operation, Supplier<String> trace) {
        if (operation == 0) {
            assertNextStep(trace);
        } else if (operation == 1) {
            assertPreviousStep(trace);
        } else if (operation < FIRST_AFTER) {
            final int probe = probes[operation - FIRST_BEFORE];
            cursor.positionBefore(probe);
            walk = within.listIterator(countBelow(probe));
        } else {
            final int probe = probes[operation - FIRST_AFTER];
            cursor.positionAfter(probe);
            walk = within.listIterator(countUpTo(probe));
        }
    }

    private void assertNextStep(Supplier<String> trace) {
        final boolean expected = walk.hasNext();
        assertEquals(expected, cursor.moveNext(), trace);
        if (expected) {
            assertEquals(walk.next().intValue(), cursor.element(), trace);
        }
    }

    private void assertPreviousStep(Supplier<String> trace) {
        final boolean expected = walk.hasPrevious();
        assertEquals(expected, cursor.movePrevious(), trace);
        if (expected) {
            assertEquals(walk.previous().intValue(), cursor.element(), trace);
        }
    }

    private int countBelow(int probe) {
        int count = 0;
        while (count < within.size() && within.get(count) < probe) {
            count++;
        }
        return count;
    }

    private int countUpTo(int probe) {
        int count = 0;
        while (count < within.size() && within.get(count) <= probe) {
            count++;
        }
        return count;
    }
}
