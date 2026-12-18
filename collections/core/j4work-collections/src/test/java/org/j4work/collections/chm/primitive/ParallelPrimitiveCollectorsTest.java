package org.j4work.collections.chm.primitive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.IntStream;
import java.util.stream.LongStream;
import org.j4work.collections.primitive.map.ConcurrentIntLongMap;
import org.j4work.collections.primitive.set.ConcurrentLongSet;
import org.j4work.collections.primitive.stream.EnhancedIntStream;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.junit.jupiter.api.Test;

/**
 * The collectors of {@link PrimitiveCollectors} on parallel enhanced streams, which accumulate into one shared
 * collection: every element of 100,000 distinct keys arrives, and a duplicate key is refused as on an object stream.
 */
class ParallelPrimitiveCollectorsTest {

    private static final int KEY_COUNT = 100_000;

    private static final int DUPLICATE_PERIOD = 50_000;

    @Test
    void aParallelStreamOfDistinctKeysFillsTheMapWithAllOfThem() {
        final ConcurrentIntLongMap map = EnhancedIntStream.of(IntStream.range(0, KEY_COUNT).parallel())
                .collect(PrimitiveCollectors.toIntLongMap(key -> key * 2L));

        assertEquals(KEY_COUNT, map.size());
        for (int key = 0; key < KEY_COUNT; key++) {
            assertEquals(key * 2L, map.getOrDefault(key, -1L), "the value of key " + key);
        }
    }

    @Test
    void aParallelStreamOfDistinctElementsFillsTheSetWithAllOfThem() {
        final ConcurrentLongSet set = EnhancedLongStream.of(LongStream.range(0, KEY_COUNT).parallel())
                .collect(PrimitiveCollectors.toLongSet());

        assertEquals(KEY_COUNT, set.size());
        for (long element = 0; element < KEY_COUNT; element++) {
            assertTrue(set.contains(element), "the set lacks " + element);
        }
    }

    @Test
    void aParallelStreamWithADuplicateKeyIsRefusedAsAnObjectStreamIs() {
        final EnhancedIntStream twice = EnhancedIntStream.of(
                IntStream.range(0, KEY_COUNT).map(key -> key % DUPLICATE_PERIOD).parallel());

        CollectorChecks.assertDuplicateKeyReported(
                () -> twice.collect(PrimitiveCollectors.toIntLongMap(key -> key * 2L)), "Duplicate key ");
    }
}
