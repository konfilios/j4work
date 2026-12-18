package org.j4work.collections.benchmarks.jmh.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Every form of every operation computes the loop form's result, which is the independently derived value.
 */
class EagerOperationsBenchmarkTest {

    private static final List<String> COLLECTIONS = List.of("ArrayList", "LinkedList", "HashSet",
            "jdk ConcurrentHashMap keySet", "j4work ObjectObjectConcurrentHashMap keySet",
            "j4work ObjectObjectConcurrentHashMap values");
    private static final int[] SIZES = {0, 1, 4, 16, 256};
    private static final List<String> FORMS = List.of("stream", "loop", "indexed", "eclipse");

    private static EagerOperationsBenchmark prepared(String collection, int size, String form) {
        final EagerOperationsBenchmark benchmark = new EagerOperationsBenchmark();
        benchmark.collection = collection;
        benchmark.size = size;
        benchmark.form = form;
        benchmark.setUp();
        return benchmark;
    }

    @Test
    void everyFormEqualsTheLoopAndTheExpectedValue() {
        for (String collection : COLLECTIONS) {
            for (int size : SIZES) {
                final EagerOperationsBenchmark loop = prepared(collection, size, "loop");
                final long expectedSum = (long) size * (size - 1) / 2;
                final Integer expectedLast = size == 0 ? null : size - 1;
                for (String form : FORMS) {
                    if ("indexed".equals(form) && !"ArrayList".equals(collection)) {
                        continue;
                    }
                    final String where = collection + " " + size + " " + form;
                    final EagerOperationsBenchmark bench = prepared(collection, size, form);
                    assertEquals(false, bench.anyMatchMiss(), where + " anyMatchMiss");
                    assertEquals(loop.anyMatchMiss(), bench.anyMatchMiss(), where + " anyMatchMiss vs loop");
                    assertEquals(size > 0, bench.anyMatchFirst(), where + " anyMatchFirst");
                    assertEquals(loop.anyMatchFirst(), bench.anyMatchFirst(), where + " anyMatchFirst vs loop");
                    assertEquals(true, bench.allMatch(), where + " allMatch");
                    assertEquals(loop.allMatch(), bench.allMatch(), where + " allMatch vs loop");
                    assertEquals((size + 1) / 2, bench.count(), where + " count");
                    assertEquals(loop.count(), bench.count(), where + " count vs loop");
                    assertEquals(expectedLast, bench.findFirst(), where + " findFirst");
                    assertEquals(loop.findFirst(), bench.findFirst(), where + " findFirst vs loop");
                    assertEquals(expectedSum, bench.forEachSum(), where + " forEachSum");
                    assertEquals(loop.forEachSum(), bench.forEachSum(), where + " forEachSum vs loop");
                    // a second call: the stream and eclipse sums reset their accumulator
                    assertEquals(expectedSum, bench.forEachSum(), where + " forEachSum again");
                }
            }
        }
    }

    @Test
    void indexedIsRejectedForEveryCollectionButArrayList() {
        for (String collection : COLLECTIONS) {
            if ("ArrayList".equals(collection)) {
                continue;
            }
            final IllegalArgumentException thrown =
                    assertThrows(IllegalArgumentException.class, () -> prepared(collection, 4, "indexed"));
            assertEquals("form indexed is valid for collection ArrayList only, got " + collection,
                    thrown.getMessage());
        }
    }
}
