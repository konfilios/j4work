package org.j4work.collections.chm.internal.table;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.bin.TableAccess;
import org.j4work.collections.chm.internal.bin.TreeBin;
import org.j4work.collections.chm.generic.map.MapSibling;
import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.concurrent.ConcurrentMap;
import org.junit.Test;

/**
 * The table policy is part of the serial form of the map and of the set: a table that comes back from a stream is
 * built with the policy it was written with, and not with the default (which would be a silent change of behaviour).
 */
public class PolicySerializationTest {

    /**
     * The smallest thresholds, a non-default length, growth and stride: every value differs from the default.
     */
    private static final TablePolicy LOW_THRESHOLDS = TableTuning.withTransferStride(
            TableTuning.withTreeThresholds(
                    TablePolicy.DEFAULT.withInitialTableLength(4).withGrowthLoadFactor(0.5f), 4, 2, 16), 1);

    private static final TablePolicy NO_TREES = TablePolicy.DEFAULT.withoutTreeBins();

    private static final TablePolicy SHRINKING = TablePolicy.SMALL.withShrinkOnClear(true);

    /**
     * A key that collides with every other, so that a bucket holds all of them.
     */
    private static final class CollidingKey implements Comparable<CollidingKey>, Serializable {
        private static final long serialVersionUID = 1L;
        private final int id;

        CollidingKey(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 7;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof CollidingKey that && that.id == id;
        }

        @Override
        public int compareTo(CollidingKey other) {
            return Integer.compare(id, other.id);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T roundTrip(T original) throws IOException, ClassNotFoundException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(original);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (T) in.readObject();
        }
    }

    private static HashNode soleBucket(HashNode[] table) {
        HashNode sole = null;
        for (int index = 0; index < table.length; index++) {
            final HashNode node = TableAccess.nodeAt(table, index);
            if (node != null) {
                assertTrue("more than one non-empty bucket", sole == null);
                sole = node;
            }
        }
        return sole;
    }

    @Test
    public void aMapComesBackWithItsPolicy() throws Exception {
        for (final MapSibling sibling : MapSibling.values()) {
            for (final TablePolicy policy : new TablePolicy[] {TablePolicy.DEFAULT, TablePolicy.SMALL, LOW_THRESHOLDS,
                    NO_TREES, SHRINKING}) {
                final ConcurrentMap<Integer, String> map = sibling.create(policy);
                for (int key = 0; key < 100; key++) {
                    map.put(key, "v" + key);
                }

                final ConcurrentMap<Integer, String> restored = roundTrip(map);

                assertEquals(sibling.name(), policy, TableProbe.policy(restored));
                assertEquals(sibling.name(), map, restored);
                assertEquals(sibling.name(), 100, restored.size());
            }
        }
    }

    @Test
    public void anEmptyMapComesBackWithItsPolicy() throws Exception {
        for (final MapSibling sibling : MapSibling.values()) {
            final ConcurrentMap<Integer, String> restored =
                    roundTrip(sibling.<Integer, String>create(LOW_THRESHOLDS));

            assertEquals(sibling.name(), LOW_THRESHOLDS, TableProbe.policy(restored));
            assertTrue(sibling.name(), restored.isEmpty());
            restored.put(1, "one");
            assertEquals(sibling.name(), "one", restored.get(1));
        }
    }

    @Test
    public void aMapWithoutTreeBinsBuildsNoTreeWhenItComesBack() throws Exception {
        for (final MapSibling sibling : MapSibling.values()) {
            final ConcurrentMap<CollidingKey, Integer> map = sibling.create(31, 0.75f, 1, NO_TREES);
            for (int id = 1; id <= 20; id++) {
                map.put(new CollidingKey(id), id);
            }
            assertFalse(soleBucket(TableProbe.table(map)) instanceof TreeBin<?>);

            final ConcurrentMap<CollidingKey, Integer> restored = roundTrip(map);

            assertEquals(sibling.name(), NO_TREES, TableProbe.policy(restored));
            assertFalse(sibling.name() + ": the policy that forbids trees also built the restored table",
                    soleBucket(TableProbe.table(restored)) instanceof TreeBin<?>);
            assertEquals(sibling.name(), map, restored);
        }
    }

    @Test
    public void aSetComesBackWithItsPolicy() throws Exception {
        for (final TablePolicy policy : new TablePolicy[] {TablePolicy.DEFAULT, TablePolicy.SMALL, LOW_THRESHOLDS,
                NO_TREES, SHRINKING}) {
            final ObjectConcurrentHashSet<Integer> set = new ObjectConcurrentHashSet<>(policy);
            for (int element = 0; element < 100; element++) {
                set.add(element);
            }

            final ObjectConcurrentHashSet<Integer> restored = roundTrip(set);

            assertEquals(policy, TableProbe.policy(restored));
            assertEquals(set, restored);
            assertEquals(100, restored.size());
        }
    }
}
