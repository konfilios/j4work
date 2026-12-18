package org.j4work.collections.chm.generic.map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

/**
 * What the two maps promise about their views: {@link ViewlessConcurrentHashMap} returns the same view object on
 * every call, {@link ViewlessConcurrentHashMap} a new one (equal, for the two sets, and not identical), and for both a
 * view is a live window onto the map, whether it was made before or after the map changed.
 */
@RunWith(Parameterized.class)
public class ViewIdentityTest {

    @Parameters(name = "{0}")
    public static List<MapSibling> siblings() {
        return List.of(MapSibling.values());
    }

    private final MapSibling sibling;

    public ViewIdentityTest(MapSibling sibling) {
        this.sibling = sibling;
    }

    private AbstractJavaUtilConcurrentHashMap<String, Integer> mapOfThree() {
        final AbstractJavaUtilConcurrentHashMap<String, Integer> map = sibling.create();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        return map;
    }

    @Test
    public void theCachingMapReturnsTheSameViewObjectOnEveryCallAndTheViewlessMapANewOne() {
        final AbstractJavaUtilConcurrentHashMap<String, Integer> map = mapOfThree();
        assertNotSame(map.keySet(), map.keySet());
        assertNotSame(map.values(), map.values());
        assertNotSame(map.entrySet(), map.entrySet());
    }

    @Test
    public void theTwoSetViewsOfAnyCallAreEqualAndTheValuesViewsOfTheViewlessMapAreNotEqual() {
        final AbstractJavaUtilConcurrentHashMap<String, Integer> map = mapOfThree();
        assertEquals(map.keySet(), map.keySet());
        assertEquals(map.keySet().hashCode(), map.keySet().hashCode());
        assertEquals(map.entrySet(), map.entrySet());
        assertEquals(map.entrySet().hashCode(), map.entrySet().hashCode());
        assertEquals(Set.of("a", "b", "c"), map.keySet());
        // a Collection has no equals of its own: two values views are equal exactly when they are the same object
        assertNotEquals(map.values(), map.values());
    }

    @Test
    public void theKeySetViewWithAMappedValueIsANewObjectOnEveryCallForBothMaps() {
        final AbstractJavaUtilConcurrentHashMap<String, Integer> map = mapOfThree();
        assertNotSame(map.keySet(0), map.keySet(0));
        assertEquals(map.keySet(0), map.keySet(0));
    }

    @Test
    public void everyViewKnowsItsMapWhateverTheSibling() {
        final AbstractJavaUtilConcurrentHashMap<String, Integer> map = mapOfThree();
        assertSame(map, map.keySet().getMap());
        assertSame(map, map.keySet(7).getMap());
    }

    @Test
    public void aViewMadeBeforeTheMapChangedSeesTheChange() {
        final AbstractJavaUtilConcurrentHashMap<String, Integer> map = mapOfThree();
        final Set<String> keys = map.keySet();
        final Collection<Integer> values = map.values();
        final Set<Map.Entry<String, Integer>> entries = map.entrySet();

        map.put("d", 4);
        map.remove("a");
        map.put("b", 20);

        assertEquals(Set.of("b", "c", "d"), keys);
        assertEquals(3, values.size());
        assertTrue(values.containsAll(List.of(20, 3, 4)));
        assertFalse(values.contains(1));
        assertEquals(3, entries.size());
        assertTrue(entries.contains(Map.entry("b", 20)));
        assertFalse(entries.contains(Map.entry("a", 1)));
    }

    @Test
    public void aViewMadeAfterTheMapChangedSeesTheChangeAndAgreesWithOneMadeBefore() {
        final AbstractJavaUtilConcurrentHashMap<String, Integer> map = mapOfThree();
        final Set<String> before = map.keySet();

        map.put("d", 4);
        map.remove("a");

        assertEquals(Set.of("b", "c", "d"), map.keySet());
        assertEquals(map.keySet(), before);
        assertEquals(3, map.values().size());
        assertEquals(3, map.entrySet().size());
        assertTrue(map.entrySet().contains(Map.entry("d", 4)));
    }

    @Test
    public void removingThroughAViewRemovesFromTheMapAndAFreshViewAgrees() {
        final AbstractJavaUtilConcurrentHashMap<String, Integer> map = mapOfThree();

        assertTrue(map.keySet().remove("a"));
        assertTrue(map.values().remove(2));
        final Iterator<Map.Entry<String, Integer>> iterator = map.entrySet().iterator();
        assertEquals(Map.entry("c", 3), iterator.next());
        iterator.remove();

        assertTrue(map.isEmpty());
        assertTrue(map.keySet().isEmpty());
        assertTrue(map.values().isEmpty());
        assertTrue(map.entrySet().isEmpty());
    }

    @Test
    public void clearingThroughAViewClearsTheMap() {
        final AbstractJavaUtilConcurrentHashMap<String, Integer> map = mapOfThree();
        map.values().clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void theMapsAreEqualWhateverTheSiblingAndTheViewsAreOfTheirOwnMap() {
        final AbstractJavaUtilConcurrentHashMap<String, Integer> map = mapOfThree();
        final AbstractJavaUtilConcurrentHashMap<String, Integer> other = new ViewlessConcurrentHashMap<>(map);
        assertEquals(map, other);
        assertEquals(other, map);
        assertEquals(map.keySet(), other.keySet());
        assertEquals(map.entrySet(), other.entrySet());
    }
}
