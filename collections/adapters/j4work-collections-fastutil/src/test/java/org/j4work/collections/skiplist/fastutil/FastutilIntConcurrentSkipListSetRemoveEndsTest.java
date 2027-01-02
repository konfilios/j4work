// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.SortedSet;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import org.j4work.collections.chm.fastutil.ParallelRun;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledForJreRange;
import org.junit.jupiter.api.condition.JRE;

/**
 * {@code removeFirst} and {@code removeLast} of the set and of its views: called through {@code SortedSet} by several
 * threads they return every element exactly once; one thread at a time they answer as reading an end of fastutil's
 * tree set and removing it does; and the classes hold the bridge methods that make the call through {@code SortedSet}
 * reach them.
 */
class FastutilIntConcurrentSkipListSetRemoveEndsTest {

    private static final int THREADS = 8;
    private static final int ELEMENT_COUNT = 2000;
    private static final int ROUNDS = 20;
    private static final int SEEDS = 50;
    private static final int VIEW_START = 200;
    private static final int VIEW_END = 1800;
    private static final String FROM_21 = "SortedSet declares removeFirst and removeLast from Java 21";

    private static FastutilIntConcurrentSkipListSet filled() {
        final FastutilIntConcurrentSkipListSet set = new FastutilIntConcurrentSkipListSet();
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            set.add((int) index);
        }
        return set;
    }

    /**
     * Calls the method through {@code SortedSet} once; returns whether it gave an element, which is counted.
     */
    private static boolean removedOne(Method method, IntSortedSet target, AtomicIntegerArray counts) {
        try {
            final Object removed = method.invoke(target);
            if (!(removed instanceof Integer element)) {
                throw new AssertionError(method.getName() + " returned " + removed);
            }
            counts.incrementAndGet(element.intValue());
            return true;
        } catch (InvocationTargetException thrown) {
            if (thrown.getCause() instanceof NoSuchElementException) {
                return false;
            }
            throw new AssertionError(method.getName() + " threw", thrown.getCause());
        } catch (IllegalAccessException refused) {
            throw new AssertionError(method.getName() + " cannot be called", refused);
        }
    }

    private static void assertEveryElementOnce(
            String methodName, UnaryOperator<IntSortedSet> scope, int firstElement, int endElement)
            throws NoSuchMethodException {
        final Method method = SortedSet.class.getMethod(methodName);
        for (int round = 0; round < ROUNDS; round++) {
            final FastutilIntConcurrentSkipListSet set = filled();
            final IntSortedSet target = scope.apply(set);
            final AtomicIntegerArray counts = new AtomicIntegerArray(ELEMENT_COUNT);
            ParallelRun.run(THREADS, thread -> {
                boolean more = true;
                while (more) {
                    more = removedOne(method, target, counts);
                }
            });
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                final int expected = index >= firstElement && index < endElement ? 1 : 0;
                assertEquals(expected, counts.get(index), methodName + " returned element " + index);
            }
            assertTrue(target.isEmpty());
            assertEquals(ELEMENT_COUNT - (endElement - firstElement), set.size());
        }
    }

    @Test
    @EnabledForJreRange(min = JRE.JAVA_21, disabledReason = FROM_21)
    void concurrentRemoveFirstOfTheSetThroughSortedSetReturnsEveryElementOnce() throws NoSuchMethodException {
        assertEveryElementOnce("removeFirst", set -> set, 0, ELEMENT_COUNT);
    }

    @Test
    @EnabledForJreRange(min = JRE.JAVA_21, disabledReason = FROM_21)
    void concurrentRemoveLastOfTheSetThroughSortedSetReturnsEveryElementOnce() throws NoSuchMethodException {
        assertEveryElementOnce("removeLast", set -> set, 0, ELEMENT_COUNT);
    }

    @Test
    @EnabledForJreRange(min = JRE.JAVA_21, disabledReason = FROM_21)
    void concurrentRemoveFirstOfAViewThroughSortedSetReturnsEveryElementOfItsRangeOnce()
            throws NoSuchMethodException {
        assertEveryElementOnce("removeFirst", set -> set.subSet(VIEW_START, VIEW_END), 200, 1800);
    }

    @Test
    @EnabledForJreRange(min = JRE.JAVA_21, disabledReason = FROM_21)
    void concurrentRemoveLastOfAViewThroughSortedSetReturnsEveryElementOfItsRangeOnce()
            throws NoSuchMethodException {
        assertEveryElementOnce("removeLast", set -> set.subSet(VIEW_START, VIEW_END), 200, 1800);
    }

    private static Object removedFirstByHand(IntSortedSet reference) {
        final int element = reference.firstInt();
        reference.remove(element);
        return element;
    }

    private static Object removedLastByHand(IntSortedSet reference) {
        final int element = reference.lastInt();
        reference.remove(element);
        return element;
    }

    /**
     * Removes one end of both, chosen at random, and returns whether there was an element to remove.
     */
    private static boolean removeSameEnd(IntSortedSet view, IntSortedSet reference, Random random, String where) {
        final RemovableEnds<?> ends = (RemovableEnds<?>) view;
        final boolean first = random.nextBoolean();
        final Supplier<Object> mine = first ? ends::removeFirst : ends::removeLast;
        final Supplier<Object> theirs =
                first ? () -> removedFirstByHand(reference) : () -> removedLastByHand(reference);
        final Object expected = IntSortedSetData.attempt(theirs);
        assertEquals(expected, IntSortedSetData.attempt(mine), where);
        return !(expected instanceof Class<?>);
    }

    @Test
    void theSetAndEveryViewAnswerAsReadingAnEndOfTheTreeSetAndRemovingIt() {
        for (final String name : IntSortedSetData.scopes().keySet()) {
            for (int seed = 0; seed < SEEDS; seed++) {
                final Random random = new Random(seed);
                final int[] values = IntSortedSetData.someValues(random);
                final IntSortedSet set = new FastutilIntConcurrentSkipListSet(values);
                final IntSortedSet reference = new IntRBTreeSet(values);
                final IntSortedSet view = IntSortedSetData.scope(name).apply(set);
                final IntSortedSet referenceView = IntSortedSetData.scope(name).apply(reference);
                final String where = name + ", seed " + seed;
                boolean more = true;
                while (more) {
                    more = removeSameEnd(view, referenceView, random, where);
                    assertEquals(IntSortedSetData.contents(reference), IntSortedSetData.contents(set), where);
                }
            }
        }
    }

    private static List<String> bridgesOf(Class<?> type) {
        final List<String> found = new ArrayList<>();
        for (final Method method : type.getDeclaredMethods()) {
            if (method.getReturnType() == Object.class && method.getName().startsWith("remove")
                    && method.getParameterCount() == 0) {
                found.add(method.getName());
            }
        }
        found.sort(null);
        return found;
    }

    @Test
    void theSetAndItsViewsHoldTheBridgesThatOverrideTheDefaultsOfSortedSet() {
        final FastutilIntConcurrentSkipListSet set = new FastutilIntConcurrentSkipListSet();
        final List<String> expected = List.of("removeFirst", "removeLast");
        assertEquals(expected, bridgesOf(FastutilIntConcurrentSkipListSet.class));
        assertEquals(expected, bridgesOf(set.headSet(VIEW_END).getClass()));
    }
}
