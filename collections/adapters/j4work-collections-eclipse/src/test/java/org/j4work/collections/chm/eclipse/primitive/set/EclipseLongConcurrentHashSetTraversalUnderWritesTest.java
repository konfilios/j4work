// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.set;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.LongConsumer;
import org.eclipse.collections.api.iterator.LongIterator;
import org.j4work.collections.chm.eclipse.primitive.map.TraversalChecker;
import org.j4work.collections.chm.eclipse.primitive.map.TraversalUnderWrites;
import org.junit.jupiter.api.Test;

/**
 * What the class comment of the adapter promises about traversals under concurrent writes: while four threads add and
 * remove elements in a range that makes the table resize several times, one thread per family of traversals (the
 * iterator, {@code each}, the arrays, the copies, the lazy view, the text, the unmodifiable wrapper) traverses
 * repeatedly. No traversal throws, shows an element outside the range or shows an element twice, and each shows every
 * element that was added before it began and that no writer removes.
 */
class EclipseLongConcurrentHashSetTraversalUnderWritesTest {

    private static void drain(LongIterator iterator, LongConsumer each) {
        while (iterator.hasNext()) {
            each.accept(iterator.next());
        }
    }

    private static void seeAll(long[] elements, TraversalChecker checker) {
        for (long element : elements) {
            checker.see(element);
        }
    }

    private static void seeText(String text, TraversalChecker checker) {
        final String inner = text.substring(1, text.length() - 1);
        if (inner.isEmpty()) {
            return;
        }
        Arrays.stream(inner.split(", ")).mapToLong(Long::parseLong).forEach(checker::see);
    }

    private static Map<String, Consumer<TraversalChecker>> families(EclipseLongConcurrentHashSet set) {
        final Map<String, Consumer<TraversalChecker>> families = new LinkedHashMap<>();
        families.put("longIterator", checker -> drain(set.longIterator(), checker::see));
        families.put("each", checker -> set.each(checker::see));
        families.put("forEach", checker -> set.forEach(checker::see));
        families.put("toArray", checker -> seeAll(set.toArray(), checker));
        families.put("toSortedArray", checker -> seeAll(set.toSortedArray(), checker));
        families.put("toList().each", checker -> set.toList().each(checker::see));
        families.put("toSet().each", checker -> set.toSet().each(checker::see));
        families.put("toBag().each", checker -> set.toBag().each(checker::see));
        families.put("asLazy().each", checker -> set.asLazy().each(checker::see));
        families.put("select(...).each", checker -> set.select(element -> true).each(checker::see));
        families.put("toImmutable().each", checker -> set.toImmutable().each(checker::see));
        families.put("freeze().each", checker -> set.freeze().each(checker::see));
        families.put("toString", checker -> seeText(set.toString(), checker));
        families.put("asUnmodifiable().each", checker -> set.asUnmodifiable().each(checker::see));
        families.put("asUnmodifiable().longIterator",
                checker -> drain(set.asUnmodifiable().longIterator(), checker::see));
        return families;
    }

    @Test
    void everyFamilyOfTraversalsHoldsItsPromisesWhileWritersResizeTheTable() throws InterruptedException {
        for (int trial = 0; trial < TraversalUnderWrites.TRIALS; trial++) {
            final EclipseLongConcurrentHashSet set = new EclipseLongConcurrentHashSet();
            final List<String> failures = TraversalUnderWrites.run(
                    (key, value) -> set.add(key), key -> set.remove(key), families(set));
            assertEquals(List.of(), failures, "trial " + trial);
        }
    }
}
