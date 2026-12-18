package org.j4work.collections.chm.eclipse.generic.map;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.eclipse.collections.api.map.MutableMap;
import org.j4work.collections.chm.eclipse.primitive.map.TraversalChecker;
import org.j4work.collections.chm.eclipse.primitive.map.TraversalUnderWrites;
import org.junit.jupiter.api.Test;

/**
 * What the class comment of the adapter promises about traversals under concurrent writes: while four threads put,
 * remove and update keys in a range that makes the table resize several times, one thread per family of traversals
 * (the map's own iteration and {@code forEachKeyValue}, the key set, values and entry set iterators, the lazy views, a
 * whole-map copy, the unmodifiable wrapper) traverses repeatedly. No traversal throws, shows a key outside the range
 * or shows a key twice, and each shows every key that was put before it began and that no writer removes.
 */
class EclipseObjectObjectConcurrentHashMapTraversalUnderWritesTest {

    private static void drain(Iterator<Integer> iterator, Consumer<Integer> each) {
        while (iterator.hasNext()) {
            each.accept(iterator.next());
        }
    }

    private static Map<String, Consumer<TraversalChecker>> families(MutableMap<Integer, Integer> map) {
        final Map<String, Consumer<TraversalChecker>> families = new LinkedHashMap<>();
        families.put("forEachKeyValue", checker -> map.forEachKeyValue(checker::see));
        families.put("forEachKey", checker -> map.forEachKey(checker::see));
        families.put("iterator", checker -> drain(map.iterator(), checker::see));
        families.put("keySet().iterator", checker -> drain(map.keySet().iterator(), checker::see));
        families.put("values().iterator", checker -> drain(map.values().iterator(), checker::see));
        families.put("entrySet().iterator", checker -> {
            for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
                checker.see(entry.getKey(), entry.getValue());
            }
        });
        families.put("keysView().each", checker -> map.keysView().each(checker::see));
        families.put("valuesView().each", checker -> map.valuesView().each(checker::see));
        families.put("keyValuesView().each",
                checker -> map.keyValuesView().each(pair -> checker.see(pair.getOne(), pair.getTwo())));
        families.put("toImmutable().forEachKeyValue", checker -> map.toImmutable().forEachKeyValue(checker::see));
        families.put("select(...).forEachKeyValue",
                checker -> map.select((key, value) -> true).forEachKeyValue(checker::see));
        families.put("asUnmodifiable().forEachKeyValue",
                checker -> map.asUnmodifiable().forEachKeyValue(checker::see));
        families.put("asUnmodifiable().keySet().iterator",
                checker -> drain(map.asUnmodifiable().keySet().iterator(), checker::see));
        return families;
    }

    @Test
    void everyFamilyOfTraversalsHoldsItsPromisesWhileWritersResizeTheTable() throws InterruptedException {
        for (int trial = 0; trial < TraversalUnderWrites.TRIALS; trial++) {
            final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map =
                    new EclipseObjectObjectConcurrentHashMap<>();
            final List<String> failures = TraversalUnderWrites.run(
                    (key, value) -> map.put(key, value), map::removeKey, families(map));
            assertEquals(List.of(), failures, "trial " + trial);
        }
    }
}
