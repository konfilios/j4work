package org.j4work.collections.chm.eclipse.generic.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Spliterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import org.j4work.collections.chm.eclipse.primitive.map.TraversalChecker;
import org.j4work.collections.chm.eclipse.primitive.map.TraversalUnderWrites;
import org.junit.jupiter.api.Test;

/**
 * What the class comment of the set promises about traversals under concurrent writes: while four threads add and
 * remove integers in a range that makes the table resize several times, one thread per family of traversals (the
 * iterator, {@code each}, both forms of {@code toArray}, the spliterator whole and split, and the parallel iterable
 * with batches of 64 and of 1,024) traverses repeatedly. No traversal throws, shows an element outside the
 * range or shows an element twice, and each shows every element that was added before it began and that no writer
 * removes.
 */
class EclipseObjectConcurrentHashSetTraversalUnderWritesTest {

    private static final int EXECUTOR_THREADS = 4;
    private static final int SMALL_BATCH = 64;
    private static final int LARGE_BATCH = 1024;

    private static void drain(Iterator<Integer> iterator, Consumer<Integer> each) {
        while (iterator.hasNext()) {
            each.accept(iterator.next());
        }
    }

    private static void splitOnce(Spliterator<Integer> whole, Consumer<Integer> each) {
        final Spliterator<Integer> prefix = whole.trySplit();
        if (prefix != null) {
            prefix.forEachRemaining(each);
        }
        whole.forEachRemaining(each);
    }

    private static Map<String, Consumer<TraversalChecker>> families(
            EclipseObjectConcurrentHashSet<Integer> set, ExecutorService executor) {
        final Map<String, Consumer<TraversalChecker>> families = new LinkedHashMap<>();
        families.put("iterator", checker -> drain(set.iterator(), checker::see));
        families.put("each", checker -> set.each(checker::see));
        families.put("toArray()", checker -> {
            for (Object element : set.toArray()) {
                checker.see(assertInstanceOf(Integer.class, element));
            }
        });
        families.put("toArray(Integer[])", checker -> {
            for (Integer element : set.toArray(new Integer[0])) {
                checker.see(element);
            }
        });
        families.put("spliterator().forEachRemaining",
                checker -> set.spliterator().forEachRemaining(checker::see));
        families.put("spliterator().trySplit", checker -> splitOnce(set.spliterator(), checker::see));
        families.put("asParallel(64).toList()",
                checker -> set.asParallel(executor, SMALL_BATCH).toList().each(checker::see));
        families.put("asParallel(1024).toList()",
                checker -> set.asParallel(executor, LARGE_BATCH).toList().each(checker::see));
        families.put("asParallel(1024).toArray()", checker -> {
            for (Object element : set.asParallel(executor, LARGE_BATCH).toArray()) {
                checker.see(assertInstanceOf(Integer.class, element));
            }
        });
        return families;
    }

    @Test
    void everyFamilyOfTraversalsHoldsItsPromisesWhileWritersResizeTheTable() throws InterruptedException {
        final ExecutorService executor = Executors.newFixedThreadPool(EXECUTOR_THREADS);
        try {
            for (int trial = 0; trial < TraversalUnderWrites.TRIALS; trial++) {
                final EclipseObjectConcurrentHashSet<Integer> set = new EclipseObjectConcurrentHashSet<>();
                final List<String> failures = TraversalUnderWrites.run(
                        (key, value) -> set.add(key), key -> set.remove(key), families(set, executor));
                assertEquals(List.of(), failures, "trial " + trial);
            }
        } finally {
            executor.shutdownNow();
        }
    }
}
