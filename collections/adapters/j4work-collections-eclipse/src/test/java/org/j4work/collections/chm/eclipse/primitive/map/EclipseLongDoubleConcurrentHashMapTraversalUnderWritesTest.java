// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.LongConsumer;
import org.eclipse.collections.api.iterator.DoubleIterator;
import org.eclipse.collections.api.iterator.LongIterator;
import org.eclipse.collections.api.map.primitive.MutableLongDoubleMap;
import org.junit.jupiter.api.Test;

/**
 * What the class comment of the adapter promises about traversals under concurrent writes: while four threads put,
 * remove and update keys in a range that makes the table resize several times, one thread per family of traversals
 * (the map's own iteration, {@code forEachKeyValue}, the key set and values iterators, the lazy views, a whole-map
 * copy, the unmodifiable wrapper) traverses repeatedly. No traversal throws, shows a key outside the range or shows a
 * key twice, and each shows every key that was put before it began and that no writer removes.
 */
class EclipseLongDoubleConcurrentHashMapTraversalUnderWritesTest {

    private static void drain(DoubleIterator iterator, DoubleConsumer each) {
        while (iterator.hasNext()) {
            each.accept(iterator.next());
        }
    }

    private static void drain(LongIterator iterator, LongConsumer each) {
        while (iterator.hasNext()) {
            each.accept(iterator.next());
        }
    }

    private static Map<String, Consumer<TraversalChecker>> families(MutableLongDoubleMap map) {
        final Map<String, Consumer<TraversalChecker>> families = new LinkedHashMap<>();
        families.put("forEachKeyValue", checker -> map.forEachKeyValue(checker::see));
        families.put("forEachKey", checker -> map.forEachKey(checker::see));
        families.put("doubleIterator", checker -> drain(map.doubleIterator(), checker::see));
        families.put("keySet().longIterator", checker -> drain(map.keySet().longIterator(), checker::see));
        families.put("values().doubleIterator", checker -> drain(map.values().doubleIterator(), checker::see));
        families.put("keysView().each", checker -> map.keysView().each(checker::see));
        families.put("keyValuesView().each",
                checker -> map.keyValuesView().each(pair -> checker.see(pair.getOne(), pair.getTwo())));
        families.put("toImmutable().forEachKeyValue", checker -> map.toImmutable().forEachKeyValue(checker::see));
        families.put("select(...).forEachKeyValue",
                checker -> map.select((key, value) -> true).forEachKeyValue(checker::see));
        families.put("asUnmodifiable().forEachKeyValue",
                checker -> map.asUnmodifiable().forEachKeyValue(checker::see));
        families.put("asUnmodifiable().keySet().longIterator",
                checker -> drain(map.asUnmodifiable().keySet().longIterator(), checker::see));
        return families;
    }

    @Test
    void everyFamilyOfTraversalsHoldsItsPromisesWhileWritersResizeTheTable() throws InterruptedException {
        for (int trial = 0; trial < TraversalUnderWrites.TRIALS; trial++) {
            final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap();
            final List<String> failures = TraversalUnderWrites.run(
                    (key, value) -> map.put(key, value), map::removeKey, families(map));
            assertEquals(List.of(), failures, "trial " + trial);
        }
    }
}
