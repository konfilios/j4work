// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.j4work.collections.primitive.set.ConcurrentLongSet;
import org.j4work.collections.primitive.set.LongSet;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.junit.jupiter.api.Test;

/**
 * The contract of {@code LongSet} and {@code ConcurrentLongSet} that the class {@code LongConcurrentSkipListSet}
 * keeps, tried against a second implementation of the interface that shares no code with it: {@code equals} and
 * {@code hashCode} hold between two implementations in both directions and never between a set and an object of
 * another kind, the copy constructor and the four bulk operations take any implementation as their argument, and the
 * class can be used through the concurrent interface alone.
 */
class LongSetInterfaceTest {

    private static final int[] NO_ELEMENTS = {};
    private static final int MANY = 1_000;
    private static final int[] STREAM_SIZES = {0, 1, 5, MANY};
    private static final long[] NULL_ARRAY = null;
    private static final Collection<Long> NULL_COLLECTION = null;

    private static ConcurrentLongSet ours(int... elements) {
        final LongConcurrentSkipListSet set = new LongConcurrentSkipListSet();
        for (final int element : elements) {
            set.add(element);
        }
        return set;
    }

    private static BoxedLongSet boxed(int... elements) {
        final BoxedLongSet set = new BoxedLongSet();
        for (final int element : elements) {
            set.add(element);
        }
        return set;
    }

    private static Object boxedOfTheOtherElementType(int... elements) {
        final BoxedIntSet set = new BoxedIntSet();
        for (final int element : elements) {
            set.add(element);
        }
        return set;
    }

    private static Object javaUtilSetWithTheSameContent(int... elements) {
        final Set<Object> set = new HashSet<>();
        for (final int element : elements) {
            set.add(element);
        }
        return set;
    }

    private static long[] array(int... elements) {
        final long[] result = new long[elements.length];
        for (int index = 0; index < elements.length; index++) {
            result[index] = elements[index];
        }
        return result;
    }

    private static List<Long> boxedList(int... elements) {
        final List<Long> list = new ArrayList<>();
        for (final int element : elements) {
            list.add(Long.valueOf(element));
        }
        return list;
    }

    private static List<Long> boxedListWithANullAfter(int element) {
        final List<Long> list = boxedList(element);
        list.add(null);
        list.add(Long.valueOf(element + 1));
        return list;
    }

    private static List<LongSet> implementations() {
        final List<LongSet> sets = new ArrayList<>();
        sets.add(new LongConcurrentSkipListSet());
        sets.add(new BoxedLongSet());
        return sets;
    }

    private static Object anotherObject() {
        return "not a set";
    }

    @Test
    void equalContentIsEqualInBothDirectionsWithTheSameHashCode() {
        assertTrue(ours(1, 2, 3).equals(boxed(1, 2, 3)));
        assertTrue(boxed(1, 2, 3).equals(ours(1, 2, 3)));
        assertEquals(boxed(1, 2, 3).hashCode(), ours(1, 2, 3).hashCode());
        assertTrue(ours(NO_ELEMENTS).equals(boxed(NO_ELEMENTS)));
        assertTrue(boxed(NO_ELEMENTS).equals(ours(NO_ELEMENTS)));
        assertEquals(boxed(NO_ELEMENTS).hashCode(), ours(NO_ELEMENTS).hashCode());
    }

    @Test
    void otherElementsAreNotEqualInEitherDirection() {
        assertFalse(ours(1, 2, 3).equals(boxed(1, 2, 4)));
        assertFalse(boxed(1, 2, 4).equals(ours(1, 2, 3)));
    }

    @Test
    void aLargerOrSmallerSetIsNotEqualInEitherDirection() {
        assertFalse(ours(1, 2, 3).equals(boxed(1, 2)));
        assertFalse(boxed(1, 2).equals(ours(1, 2, 3)));
        assertFalse(ours(1, 2).equals(boxed(1, 2, 3)));
        assertFalse(boxed(1, 2, 3).equals(ours(1, 2)));
    }

    @Test
    void aSetOfAnotherKindOrAnObjectThatIsNoPrimitiveSetIsNotEqual() {
        assertFalse(ours(1, 2).equals(boxedOfTheOtherElementType(1, 2)));
        assertFalse(boxedOfTheOtherElementType(1, 2).equals(ours(1, 2)));
        assertFalse(ours(1, 2).equals(javaUtilSetWithTheSameContent(1, 2)));
        assertFalse(ours(1, 2).equals(anotherObject()));
        assertFalse(boxed(1, 2).equals(anotherObject()));
    }

    @Test
    void theCopyConstructorTakesAnotherImplementationAndCopiesItsContent() {
        assertTrue(new LongConcurrentSkipListSet(boxed(1, 2, 3)).equals(boxed(1, 2, 3)));
        assertTrue(boxed(1, 2, 3).equals(new LongConcurrentSkipListSet(boxed(1, 2, 3))));
        assertEquals(3, new LongConcurrentSkipListSet(boxed(1, 2, 3)).size());
        assertEquals(boxed(1, 2, 3).hashCode(), new LongConcurrentSkipListSet(boxed(1, 2, 3)).hashCode());
        assertEquals(0, new LongConcurrentSkipListSet(boxed(NO_ELEMENTS)).size());
    }

    @Test
    void theCopyConstructorCopiesASetMuchLargerThanTheDefaultTable() {
        final int[] elements = new int[MANY];
        for (int index = 0; index < MANY; index++) {
            elements[index] = index * 3;
        }
        assertEquals(MANY, new LongConcurrentSkipListSet(boxed(elements)).size());
        assertTrue(new LongConcurrentSkipListSet(boxed(elements)).equals(boxed(elements)));
    }

    @Test
    void containsAllTakesAnotherImplementation() {
        assertTrue(ours(1, 2, 3).containsAll(boxed(1, 3)));
        assertTrue(ours(1, 2, 3).containsAll(boxed(1, 2, 3)));
        assertTrue(ours(1, 2, 3).containsAll(boxed(NO_ELEMENTS)));
        assertFalse(ours(1, 2, 3).containsAll(boxed(1, 4)));
        assertFalse(ours(1, 2).containsAll(boxed(1, 2, 3)));
    }

    @Test
    void addAllTakesAnotherImplementationAndReportsWhetherTheSetChanged() {
        final ConcurrentLongSet set = ours(1, 2);

        assertTrue(set.addAll(boxed(2, 3)));
        assertTrue(set.equals(boxed(1, 2, 3)));
        assertFalse(set.addAll(boxed(1, 3)));
        assertFalse(set.addAll(boxed(NO_ELEMENTS)));
        assertTrue(set.equals(boxed(1, 2, 3)));
    }

    @Test
    void removeAllTakesAnotherImplementationAndReportsWhetherTheSetChanged() {
        final ConcurrentLongSet set = ours(1, 2, 3);

        assertTrue(set.removeAll(boxed(2, 4)));
        assertTrue(set.equals(boxed(1, 3)));
        assertFalse(set.removeAll(boxed(2, 4)));
        assertFalse(set.removeAll(boxed(NO_ELEMENTS)));
        assertTrue(set.equals(boxed(1, 3)));
    }

    @Test
    void removingASetFromItselfEmptiesIt() {
        final ConcurrentLongSet set = ours(1, 2, 3);

        assertTrue(set.removeAll(set));
        assertTrue(set.isEmpty());
    }

    @Test
    void retainAllTakesAnotherImplementationAndReportsWhetherTheSetChanged() {
        final ConcurrentLongSet set = ours(1, 2, 3);

        assertTrue(set.retainAll(boxed(2, 3, 4)));
        assertTrue(set.equals(boxed(2, 3)));
        assertFalse(set.retainAll(boxed(2, 3, 4)));
        assertTrue(set.retainAll(boxed(NO_ELEMENTS)));
        assertTrue(set.isEmpty());
    }

    @Test
    void theBulkOperationsWorkOnASetMuchLargerThanTheDefaultTable() {
        final int[] elements = new int[MANY];
        for (int index = 0; index < MANY; index++) {
            elements[index] = index;
        }
        final ConcurrentLongSet set = ours();

        assertTrue(set.addAll(boxed(elements)));
        assertEquals(MANY, set.size());
        assertTrue(set.containsAll(boxed(elements)));
        assertTrue(set.retainAll(boxed(0, 1, 2)));
        assertEquals(3, set.size());
        assertTrue(set.removeAll(boxed(0, 1, 2)));
        assertTrue(set.isEmpty());
    }

    @Test
    void theClassCanBeUsedThroughTheConcurrentInterfaceAlone() {
        final ConcurrentLongSet set = ours();

        assertTrue(set.add(42));
        assertTrue(set.contains(42));
        assertFalse(set.add(42));
        assertArrayEquals(new long[] {42}, set.toArray());
        assertTrue(set.remove(42));
        assertTrue(set.isEmpty());
    }

    @Test
    void addAllOfACollectionEntersEveryElementAndReportsWhetherTheSetChanged() {
        implementations().forEach(set -> {
            set.add(1);
            assertTrue(set.addAll(boxedList(2, 3)));
            assertTrue(set.equals(boxed(1, 2, 3)));
            assertFalse(set.addAll(boxedList(1, 3)));
            assertFalse(set.addAll(boxedList(NO_ELEMENTS)));
            assertTrue(set.addAll(boxedList(4, 4)));
            assertTrue(set.equals(boxed(1, 2, 3, 4)));
        });
    }

    @Test
    void addAllOfACollectionRefusesWhatItCannotUseNamesItAndKeepsTheEarlierElements() {
        implementations().forEach(set -> {
            assertEquals("elements",
                    assertThrows(NullPointerException.class, () -> set.addAll(NULL_COLLECTION)).getMessage());
            assertEquals("elements holds a null element",
                    assertThrows(NullPointerException.class, () -> set.addAll(boxedListWithANullAfter(5)))
                            .getMessage());
            assertTrue(set.equals(boxed(5)));
        });
    }

    @Test
    void theConstructorOfAnArrayEqualsASetFilledByAdd() {
        assertTrue(new LongConcurrentSkipListSet(array(1, 2, 3)).equals(ours(1, 2, 3)));
        assertTrue(new LongConcurrentSkipListSet(array(1, 2, 3)).equals(boxed(1, 2, 3)));
        assertTrue(new LongConcurrentSkipListSet(array(1, 2, 2, 1)).equals(boxed(1, 2)));
        assertEquals(2, new LongConcurrentSkipListSet(array(1, 2, 2, 1)).size());
        assertTrue(new LongConcurrentSkipListSet(array(NO_ELEMENTS)).isEmpty());
    }

    @Test
    void theConstructorOfACollectionEqualsASetFilledByAdd() {
        assertTrue(new LongConcurrentSkipListSet(boxedList(1, 2, 3)).equals(ours(1, 2, 3)));
        assertTrue(new LongConcurrentSkipListSet(boxedList(1, 2, 3)).equals(boxed(1, 2, 3)));
        assertEquals(2, new LongConcurrentSkipListSet(boxedList(1, 2, 2, 1)).size());
        assertTrue(new LongConcurrentSkipListSet(boxedList(NO_ELEMENTS)).isEmpty());
    }

    @Test
    void ofEntersTheElementsGivenAndTakesNoneAtAll() {
        assertTrue(LongConcurrentSkipListSet.of(1, 2, 3).equals(boxed(1, 2, 3)));
        assertTrue(LongConcurrentSkipListSet.of(1, 2, 1).equals(boxed(1, 2)));
        assertTrue(LongConcurrentSkipListSet.of().isEmpty());
        assertTrue(LongConcurrentSkipListSet.of(array(1, 2)).equals(boxed(1, 2)));
    }

    @Test
    void theConstructorsAndOfRefuseWhatTheyCannotUseAndNameIt() {
        assertEquals("elements",
                assertThrows(NullPointerException.class, () -> new LongConcurrentSkipListSet(NULL_ARRAY)).getMessage());
        assertEquals("elements", assertThrows(NullPointerException.class,
                () -> new LongConcurrentSkipListSet(NULL_COLLECTION)).getMessage());
        assertEquals("elements holds a null element", assertThrows(NullPointerException.class,
                () -> new LongConcurrentSkipListSet(boxedListWithANullAfter(5))).getMessage());
        assertEquals("elements",
                assertThrows(NullPointerException.class, () -> LongConcurrentSkipListSet.of(NULL_ARRAY)).getMessage());
    }

    @Test
    void toArrayHoldsExactlyTheElements() {
        implementations().forEach(set -> {
            set.addAll(boxedList(3, 1, 2));
            final long[] exported = set.toArray();
            Arrays.sort(exported);
            assertArrayEquals(array(1, 2, 3), exported);
        });
    }

    private static List<Object> sortedByText(List<Object> elements) {
        elements.sort(Comparator.comparing(Object::toString));
        return elements;
    }

    private static List<Object> elementsOf(EnhancedLongStream stream) {
        return new ArrayList<>(stream.boxed().collect(Collectors.toList()));
    }

    @Test
    void theStreamHoldsWhatForEachGivesSequentialAndParallel() {
        for (final int count : STREAM_SIZES) {
            implementations().forEach(set -> {
                for (int element = 0; element < count; element++) {
                    set.add(element * 3);
                }
                final List<Object> expected = new ArrayList<>();
                set.forEach(element -> expected.add(element));
                assertEquals(count, expected.size());
                sortedByText(expected);
                assertEquals(expected, sortedByText(elementsOf(set.stream())));
                assertEquals(expected, sortedByText(elementsOf(set.stream().parallel())));
            });
        }
    }

    @Test
    void anIntermediateOperationOnTheStreamStillGivesTheEnhancedType() {
        implementations().forEach(set -> {
            set.add(1);
            final EnhancedLongStream filtered = set.stream().filter(element -> true);
            assertInstanceOf(EnhancedLongStream.class, filtered);
            assertEquals(1, filtered.count());
        });
    }

    @Test
    void theSumOfTheStreamIsTheSumOfTheElementsSequentialAndParallel() {
        implementations().forEach(set -> {
            set.addAll(boxedList(1, 2, 3));
            assertEquals(6, set.stream().sum());
            assertEquals(6, set.stream().parallel().sum());
        });
    }

    @Test
    void aStreamObtainedBeforeALaterAddDoesNotThrowAndHoldsTheElementsPresentThroughout() {
        implementations().forEach(set -> {
            set.addAll(boxedList(1, 2, 3));
            final EnhancedLongStream stream = set.stream();
            set.add(100);
            final long visited = stream.count();
            assertTrue(visited >= 3 && visited <= 4, "visited " + visited);
        });
    }

    private static void assertSizeAndEmptiness(LongSet set, int expectedSize) {
        assertEquals(expectedSize, set.size());
        assertEquals(expectedSize == 0, set.isEmpty());
    }

    @Test
    void theSizeFallsByOneForEachPresentElementRemovedAndStaysForAnAbsentOne() {
        implementations().forEach(set -> {
            set.addAll(boxedList(1, 2, 3, 4));
            assertSizeAndEmptiness(set, 4);
            assertTrue(set.remove(2));
            assertSizeAndEmptiness(set, 3);
            assertFalse(set.remove(2));
            assertFalse(set.remove(99));
            assertSizeAndEmptiness(set, 3);
            assertTrue(set.remove(1));
            assertTrue(set.remove(3));
            assertTrue(set.remove(4));
            assertSizeAndEmptiness(set, 0);
            assertFalse(set.remove(4));
            assertSizeAndEmptiness(set, 0);
        });
    }

    @Test
    void theSizeAfterRemoveAllOfArraysAndOfSetsCountsOnlyTheElementsThatWerePresent() {
        implementations().forEach(set -> {
            set.addAll(boxedList(1, 2, 3, 4, 5, 6));
            assertTrue(set.removeAll(array(1, 2, 99)));
            assertSizeAndEmptiness(set, 4);
            assertFalse(set.removeAll(array(1, 2, 99)));
            assertSizeAndEmptiness(set, 4);
            assertTrue(set.removeAll(boxed(3, 98)));
            assertSizeAndEmptiness(set, 3);
            assertFalse(set.removeAll(boxed(NO_ELEMENTS)));
            assertSizeAndEmptiness(set, 3);
            assertTrue(set.removeAll(array(4, 5, 6)));
            assertSizeAndEmptiness(set, 0);
        });
    }

    @Test
    void theSizeAfterRetainAllOfArraysAndOfSetsIsTheNumberOfElementsKept() {
        implementations().forEach(set -> {
            set.addAll(boxedList(1, 2, 3, 4, 5, 6));
            assertTrue(set.retainAll(array(1, 2, 3, 4, 99)));
            assertSizeAndEmptiness(set, 4);
            assertFalse(set.retainAll(array(1, 2, 3, 4, 99)));
            assertSizeAndEmptiness(set, 4);
            assertTrue(set.retainAll(boxed(2, 3, 98)));
            assertSizeAndEmptiness(set, 2);
            assertFalse(set.retainAll(boxed(2, 3)));
            assertSizeAndEmptiness(set, 2);
            assertTrue(set.retainAll(array(NO_ELEMENTS)));
            assertSizeAndEmptiness(set, 0);
        });
    }

    @Test
    void theSizeAfterRemoveIfIsTheNumberOfElementsTheFilterRejected() {
        implementations().forEach(set -> {
            set.addAll(boxedList(1, 2, 3, 4, 5));
            assertTrue(set.removeIf(element -> element > 3));
            assertSizeAndEmptiness(set, 3);
            assertFalse(set.removeIf(element -> element > 3));
            assertSizeAndEmptiness(set, 3);
            assertTrue(set.removeIf(element -> true));
            assertSizeAndEmptiness(set, 0);
            assertFalse(set.removeIf(element -> true));
            assertSizeAndEmptiness(set, 0);
        });
    }

    @Test
    void clearLeavesNoElementAndTheSetCountsCorrectlyWhenFilledAgain() {
        implementations().forEach(set -> {
            set.addAll(boxedList(1, 2, 3, 4));
            assertSizeAndEmptiness(set, 4);
            set.clear();
            assertSizeAndEmptiness(set, 0);
            assertFalse(set.contains(1));
            set.clear();
            assertSizeAndEmptiness(set, 0);
            assertTrue(set.add(1));
            assertTrue(set.add(2));
            assertFalse(set.add(2));
            assertSizeAndEmptiness(set, 2);
            assertTrue(set.remove(1));
            assertSizeAndEmptiness(set, 1);
        });
    }

    @Test
    void theSizeAfterEveryAddingFormGrowsByTheNumberOfAbsentElementsOnly() {
        implementations().forEach(set -> {
            assertTrue(set.add(1));
            assertSizeAndEmptiness(set, 1);
            assertFalse(set.add(1));
            assertSizeAndEmptiness(set, 1);
            assertTrue(set.addAll(array(1, 2, 3)));
            assertSizeAndEmptiness(set, 3);
            assertFalse(set.addAll(array(1, 2, 3)));
            assertSizeAndEmptiness(set, 3);
            assertTrue(set.addAll(boxed(3, 4, 5)));
            assertSizeAndEmptiness(set, 5);
            assertFalse(set.addAll(boxed(3, 4, 5)));
            assertSizeAndEmptiness(set, 5);
            assertTrue(set.addAll(boxedList(5, 6, 6)));
            assertSizeAndEmptiness(set, 6);
            assertFalse(set.addAll(boxedList(5, 6)));
            assertSizeAndEmptiness(set, 6);
        });
    }
}
