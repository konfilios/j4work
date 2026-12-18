// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.eclipse.collections.api.iterator.LongIterator;
import org.eclipse.collections.api.map.primitive.MutableLongObjectMap;
import org.j4work.collections.chm.eclipse.StoredNullGuard;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * What the class comment of the object-valued adapter promises about traversals under concurrent writes: while four
 * threads put, remove and update keys in a range that makes the table resize several times, one thread per family of
 * traversals (the map's own iteration, {@code forEachKeyValue}, {@code forEachValue}, the key set and values
 * iterators, the lazy views, a whole-map copy, the unmodifiable wrapper) traverses repeatedly. No traversal throws,
 * shows a key outside the range or shows a key twice, each shows every key that was put before it began and that no
 * writer removes, and none shows the stand-in for a null: every value that a traversal hands out is passed through
 * {@link StoredNullGuard}. Every churned key whose number is divisible by {@value #NULL_STEP} holds a null, so that the
 * writers put and remove nulls while the traversals run.
 */
class EclipseLongObjectConcurrentHashMapTraversalUnderWritesTest {

    private static final int NULL_STEP = 5;

    /**
     * The value that the writers put for the key and the number the traversals read back from it: null for a key that
     * is divisible by {@value #NULL_STEP} and is not one of the keys that no writer removes.
     */
    @Nullable
    private static Integer valueFor(int key, int number) {
        final boolean permanent = key % TraversalUnderWrites.PERMANENT_STEP == 0;
        return !permanent && key % NULL_STEP == 0 ? null : number;
    }

    private static void seeEntry(TraversalChecker checker, long key, @Nullable Integer value) {
        StoredNullGuard.check(value);
        if (value == null) {
            checker.see(key);
        } else {
            checker.see(key, value.intValue());
        }
    }

    private static void seeValue(TraversalChecker checker, @Nullable Integer value) {
        StoredNullGuard.check(value);
        if (value != null) {
            checker.see(value.intValue());
        }
    }

    private static void drainKeys(LongIterator iterator, TraversalChecker checker) {
        while (iterator.hasNext()) {
            checker.see(iterator.next());
        }
    }

    private static void drainValues(Iterator<@Nullable Integer> iterator, TraversalChecker checker) {
        while (iterator.hasNext()) {
            seeValue(checker, iterator.next());
        }
    }

    private static Map<String, Consumer<TraversalChecker>> families(MutableLongObjectMap<@Nullable Integer> map) {
        final Map<String, Consumer<TraversalChecker>> families = new LinkedHashMap<>();
        families.put("forEachKeyValue", checker -> map.forEachKeyValue((key, value) -> seeEntry(checker, key, value)));
        families.put("forEachKey", checker -> map.forEachKey(checker::see));
        families.put("forEachValue", checker -> map.forEachValue(value -> seeValue(checker, value)));
        families.put("iterator", checker -> drainValues(map.iterator(), checker));
        families.put("keySet().longIterator", checker -> drainKeys(map.keySet().longIterator(), checker));
        families.put("values().iterator", checker -> drainValues(map.values().iterator(), checker));
        families.put("keysView().each", checker -> map.keysView().each(checker::see));
        families.put("keyValuesView().each", checker -> map.keyValuesView()
                .each(pair -> seeEntry(checker, pair.getOne(), pair.getTwo())));
        families.put("asLazy().each", checker -> map.asLazy().each(value -> seeValue(checker, value)));
        families.put("toImmutable().forEachKeyValue",
                checker -> map.toImmutable().forEachKeyValue((key, value) -> seeEntry(checker, key, value)));
        families.put("select(...).forEachKeyValue", checker -> map.select((key, value) -> true)
                .forEachKeyValue((key, value) -> seeEntry(checker, key, value)));
        families.put("asUnmodifiable().forEachKeyValue", checker -> map.asUnmodifiable()
                .forEachKeyValue((key, value) -> seeEntry(checker, key, value)));
        families.put("asUnmodifiable().keySet().longIterator",
                checker -> drainKeys(map.asUnmodifiable().keySet().longIterator(), checker));
        return families;
    }

    @Test
    void everyFamilyOfTraversalsHoldsItsPromisesWhileWritersResizeTheTableAndPutNulls() throws InterruptedException {
        for (int trial = 0; trial < TraversalUnderWrites.TRIALS; trial++) {
            final EclipseLongObjectConcurrentHashMap<@Nullable Integer> map =
                    new EclipseLongObjectConcurrentHashMap<>();
            final List<String> failures = TraversalUnderWrites.run(
                    (key, value) -> map.put(key, valueFor(key, value)), map::removeKey, families(map));
            assertEquals(List.of(), failures, "trial " + trial);
        }
    }
}
