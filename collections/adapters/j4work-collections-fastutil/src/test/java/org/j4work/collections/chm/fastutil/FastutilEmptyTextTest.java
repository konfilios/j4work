package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collection;
import java.util.List;
import org.j4work.collections.skiplist.fastutil.FastutilInt2ObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilLong2ObjectConcurrentSkipListMap;
import org.junit.jupiter.api.Test;

/**
 * The string form of the collections of objects has a separator between any two elements, also after a first element
 * whose own string form is empty.
 */
class FastutilEmptyTextTest {

    private static final String EMPTY = "";

    private static List<Collection<String>> collectionsOfTwo(String first, String second) {
        final FastutilInt2ObjectConcurrentHashMap<String> intMap = new FastutilInt2ObjectConcurrentHashMap<>();
        intMap.put(1, first);
        intMap.put(2, second);
        final FastutilLong2ObjectConcurrentHashMap<String> longMap = new FastutilLong2ObjectConcurrentHashMap<>();
        longMap.put(1, first);
        longMap.put(2, second);
        final FastutilObject2ObjectConcurrentHashMap<Integer, String> map =
                new FastutilObject2ObjectConcurrentHashMap<>();
        map.put(1, first);
        map.put(2, second);
        return List.of(intMap.values(), longMap.values(), map.values(),
                new FastutilInt2ObjectConcurrentSkipListMap<>(intMap).values(),
                new FastutilLong2ObjectConcurrentSkipListMap<>(longMap).values());
    }

    @Test
    void theValuesOfTheMapsSeparateEmptyTexts() {
        for (final Collection<String> values : collectionsOfTwo(EMPTY, EMPTY)) {
            assertEquals("{, }", values.toString(), values.getClass().getName());
        }
    }

    @Test
    void theValuesOfTheMapsHaveNoSeparatorAtTheirEnds() {
        for (final Collection<String> values : collectionsOfTwo("a", "a")) {
            assertEquals("{a, a}", values.toString(), values.getClass().getName());
        }
    }

    /**
     * The hash code of the empty string is 0, so it stands in the first bucket, before the other element.
     */
    @Test
    void theObjectSetAndTheObjectKeysSeparateAnEmptyFirstElement() {
        final FastutilObjectConcurrentHashSet<String> set = new FastutilObjectConcurrentHashSet<>();
        final FastutilObject2ObjectConcurrentHashMap<String, String> map =
                new FastutilObject2ObjectConcurrentHashMap<>();
        for (final String element : List.of(EMPTY, "a")) {
            set.add(element);
            map.put(element, "value");
        }
        assertEquals("{, a}", set.toString());
        assertEquals("{, a}", map.keySet().toString());
    }
}
