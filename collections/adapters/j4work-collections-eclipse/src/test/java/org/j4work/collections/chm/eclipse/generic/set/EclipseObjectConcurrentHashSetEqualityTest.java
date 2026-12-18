package org.j4work.collections.chm.eclipse.generic.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.impl.set.mutable.UnifiedSet;
import org.j4work.collections.chm.TablePolicy;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The set is equal to every {@code java.util.Set} that holds the same elements, from both sides and with the same hash
 * code, whether the other is Eclipse's {@code UnifiedSet}, a {@code HashSet}, a {@code LinkedHashSet} or another set
 * of this class, for an empty set, for a set with elements and for a set with a null element. It is not equal to a
 * list with the same elements or to a set of another size or with other elements, and the text of a set that holds
 * itself shows {@code (this Collection)} for that element.
 */
class EclipseObjectConcurrentHashSetEqualityTest {

    private static final List<List<@Nullable Integer>> ELEMENT_LISTS = List.of(
            List.of(), List.of(1, 2, 3), Arrays.asList(1, null, 3), Arrays.asList((Integer) null));

    private static EclipseObjectConcurrentHashSet<@Nullable Integer> adapterOf(List<@Nullable Integer> elements) {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = new EclipseObjectConcurrentHashSet<>();
        set.addAll(elements);
        return set;
    }

    private static List<Set<@Nullable Integer>> otherSetsOf(List<@Nullable Integer> elements) {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> otherAdapter =
                new EclipseObjectConcurrentHashSet<>(TablePolicy.DEFAULT);
        otherAdapter.addAll(elements);
        return List.of(UnifiedSet.newSet(elements), new HashSet<>(elements), new LinkedHashSet<>(elements),
                otherAdapter, Sets.mutable.withAll(elements));
    }

    @Test
    void theSetIsEqualWithTheSameHashCodeFromBothSidesToEverySetOfTheSameElements() {
        for (List<@Nullable Integer> elements : ELEMENT_LISTS) {
            final EclipseObjectConcurrentHashSet<@Nullable Integer> adapter = adapterOf(elements);
            for (Set<@Nullable Integer> other : otherSetsOf(elements)) {
                final String where = elements + " against " + other.getClass().getSimpleName();
                assertEquals(other, adapter, where + ": other.equals(adapter)");
                assertEquals(adapter, other, where + ": adapter.equals(other)");
                assertEquals(other.hashCode(), adapter.hashCode(), where + ": hashCode");
            }
        }
    }

    @Test
    void aNullElementCountsAsZeroInTheHashCode() {
        assertEquals(0, adapterOf(Arrays.asList((Integer) null)).hashCode());
        assertEquals(1 + 3, adapterOf(Arrays.asList(1, null, 3)).hashCode());
        assertEquals(0, adapterOf(List.of()).hashCode());
    }

    @Test
    void theSetIsNotEqualToASetOfAnotherSizeOrOtherElementsFromEitherSide() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> adapter = adapterOf(Arrays.asList(1, null, 3));
        final List<Set<@Nullable Integer>> others = new ArrayList<>();
        others.addAll(otherSetsOf(List.of()));
        others.addAll(otherSetsOf(Arrays.asList(1, null)));
        others.addAll(otherSetsOf(Arrays.asList(1, null, 3, 4)));
        others.addAll(otherSetsOf(Arrays.asList(1, 2, 3)));
        others.addAll(otherSetsOf(Arrays.asList(1, null, 4)));
        for (Set<@Nullable Integer> other : others) {
            final String where = other + " of " + other.getClass().getSimpleName();
            assertNotEquals(other, adapter, where + ": other.equals(adapter)");
            assertNotEquals(adapter, other, where + ": adapter.equals(other)");
        }
    }

    @Test
    void theSetIsNotEqualToAListWithTheSameElementsToNullOrToAnotherKindOfObject() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> adapter = adapterOf(Arrays.asList(1, 2, 3));
        final List<Integer> list = Arrays.asList(1, 2, 3);
        assertNotEquals(list, adapter);
        assertNotEquals(adapter, list);
        assertFalse(adapter.equals(null));
        assertFalse(adapter.equals("[1, 2, 3]"));
        assertNotEquals(adapterOf(List.of()), new ArrayList<Integer>());
        assertNotEquals(new ArrayList<Integer>(), adapterOf(List.of()));
    }

    @Test
    void theSetIsEqualToItselfAndToACopy() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> adapter = adapterOf(Arrays.asList(1, null, 3));
        assertEquals(adapter, adapter);
        assertEquals(adapter, adapter.clone());
        assertEquals(adapter.clone(), adapter);
        assertEquals(adapter.hashCode(), adapter.clone().hashCode());
    }

    @Test
    void theTextOfASetShowsANullElementAsNullAndTheSetInItselfAsThisCollection() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> adapter = adapterOf(Arrays.asList(1, null));
        final String text = adapter.toString();
        assertTrue(text.equals("[1, null]") || text.equals("[null, 1]"), text);
        assertEquals("[]", adapterOf(List.of()).toString());
        final EclipseObjectConcurrentHashSet<Object> holder = new EclipseObjectConcurrentHashSet<>();
        holder.add(holder);
        assertTrue(holder.toString().contains("(this Collection)"), holder.toString());
        assertEquals(1, holder.size());
    }
}
