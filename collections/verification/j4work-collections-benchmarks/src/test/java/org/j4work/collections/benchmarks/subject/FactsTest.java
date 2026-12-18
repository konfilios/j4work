package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.IterationSemantics;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.benchmarks.footprint.HeaderModel;
import org.j4work.collections.benchmarks.footprint.ObjectGraphMeter;
import org.j4work.collections.measurement.format.BaselineFact;
import org.j4work.collections.measurement.format.BaselineFacts;
import org.j4work.collections.measurement.format.IterationOrder;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.openjdk.jol.info.ClassLayout;

/**
 * Proves the testable spec facts of docs/measurements/scorecard/scorecard-facts.md for every JDK baseline row. The
 * expectations are the {@link BaselineFacts} table that the page is rendered from; a wrong expectation fails here.
 */
class FactsTest {

    private static final int ORIGINALS = 40;
    private static final int GROWN = 4_040;
    private static final int SHUFFLE_SEED = 20_261_107;
    private static final int MODIFIED_CONTAINER_SIZE = 10;
    private static final int WRITER_ENTRIES = 5_000;
    private static final int FILL_BEFORE_CLEAR = 1000;
    private static final int RESIDUE_LIMIT_BYTES = 256;
    private static final int TWO_COMPRESSED_REFERENCES = 8;

    static Stream<BaselineFact> facts() {
        return BaselineFacts.all().stream();
    }

    private static Row rowOf(BaselineFact fact) {
        return RowCatalog.byKey(RowMetadata.keyOf(Implementation.JDK.label(), fact.rowName()));
    }

    private static KeyKind kindOf(Row row) {
        return row.metadata().kinds().contains(KeyKind.ENUM) ? KeyKind.ENUM : KeyKind.OBJECT;
    }

    private static Object emptyContainer(Row row) {
        return row.builder().apply(Keys.create(kindOf(row), 0));
    }

    private static long structureBytes(Object container) {
        return new ObjectGraphMeter().measure(container, Collections.emptySet()).get(HeaderModel.CURRENT)
                .totalBytes();
    }

    private static List<Integer> shuffledIndices(int count) {
        final List<Integer> indices = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            indices.add(index);
        }
        Collections.shuffle(indices, new Random(SHUFFLE_SEED));
        return indices;
    }

    @Test
    void everyBaselineRowHasFactsAndEveryFactBelongsToARow() {
        final Set<String> expected = new HashSet<>();
        for (final Row row : JdkRows.all()) {
            final String name = row.metadata().name();
            if (!name.endsWith("(1)") && !name.startsWith("BitSet")) {
                expected.add(name);
            }
        }
        final Set<String> described = new HashSet<>();
        for (final BaselineFact fact : BaselineFacts.all()) {
            assertTrue(described.add(fact.rowName()), "duplicate facts for " + fact.rowName());
        }

        assertEquals(expected, described);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("facts")
    void iterationOrder(BaselineFact fact) {
        final Row row = rowOf(fact);
        final boolean growable = kindOf(row) != KeyKind.ENUM;
        final int count = growable ? GROWN : EnumKey.values().length;
        final Keys keys = Keys.create(kindOf(row), count);
        final int originals = growable ? ORIGINALS : count;
        final Object container = emptyContainer(row);
        final List<Object> inserted = new ArrayList<>();
        for (final int index : shuffledIndices(originals)) {
            ContainerOps.add(container, keys.key(index), keys.value(index));
            inserted.add(keys.key(index));
        }

        final List<Object> before = ContainerOps.keysInOrder(container);

        assertEquals(new HashSet<>(inserted), new HashSet<>(before), "iteration visits exactly the inserted keys");
        assertOrder(fact, inserted, before);
        if (growable) {
            assertStabilityAfterGrowth(fact, container, keys, before);
        }
        assertRemoveAndAdd(fact, container, keys, before.get(0));
    }

    private static void assertOrder(BaselineFact fact, List<Object> inserted, List<Object> iterated) {
        switch (fact.order()) {
            case INSERTION -> assertEquals(inserted, iterated);
            case SORTED -> assertEquals(sorted(inserted), iterated);
            case ORDINAL -> assertEquals(
                    inserted.stream().sorted(Comparator.comparing(key -> (EnumKey) key)).toList(), iterated);
            case HASH -> assertEquals(inserted.size(), iterated.size());
            default -> throw new IllegalStateException("unhandled order " + fact.order());
        }
    }

    private static List<Object> sorted(List<Object> keys) {
        final List<Object> copy = new ArrayList<>(keys);
        copy.sort(Comparator.comparing(key -> (String) key));
        return copy;
    }

    private static void assertStabilityAfterGrowth(BaselineFact fact, Object container, Keys keys,
            List<Object> before) {
        for (int index = ORIGINALS; index < keys.count(); index++) {
            ContainerOps.add(container, keys.key(index), keys.value(index));
        }
        final Set<Object> originals = new HashSet<>(before);
        final List<Object> after = new ArrayList<>(ContainerOps.keysInOrder(container));
        after.removeIf(key -> !originals.contains(key));

        if (fact.order() == IterationOrder.HASH) {
            if (fact.orderChangesOnResize()) {
                assertNotEquals(before, after, "hash order of the old elements changed after growth");
            }
        } else {
            assertEquals(before, after, "order of the old elements is unchanged by growth");
        }
    }

    private static void assertRemoveAndAdd(BaselineFact fact, Object container, Keys keys, Object first) {
        if (fact.order() == IterationOrder.HASH) {
            return;
        }
        final Object value = keys.value(keys.count() - 1);
        final List<Object> before = ContainerOps.keysInOrder(container);
        ContainerOps.remove(container, first);
        ContainerOps.add(container, first, value);
        final List<Object> after = ContainerOps.keysInOrder(container);

        if (fact.order() == IterationOrder.INSERTION) {
            final List<Object> expected = new ArrayList<>(before);
            expected.remove(first);
            expected.add(first);
            assertEquals(expected, after, "a removed and re-added element moves to the end");
        } else {
            assertEquals(before, after, "a removed and re-added element keeps its sorted place");
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("facts")
    void nullPolicy(BaselineFact fact) {
        final Row row = rowOf(fact);
        final Keys keys = Keys.create(kindOf(row), 1);

        assertAccepted(fact.nullKey(), () -> ContainerOps.add(emptyContainer(row), null, keys.value(0)),
                "null key or element");
        if (ContainerOps.isMap(emptyContainer(row))) {
            assertAccepted(fact.nullValue(), () -> ContainerOps.add(emptyContainer(row), keys.key(0), null),
                    "null value");
        }
    }

    private static void assertAccepted(boolean accepted, Runnable operation, String what) {
        if (accepted) {
            assertDoesNotThrow(operation::run, what + " must be accepted");
        } else {
            assertThrows(NullPointerException.class, operation::run, what + " must be rejected");
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("facts")
    void iterationUnderModification(BaselineFact fact) {
        final Row row = rowOf(fact);
        final Keys keys = Keys.create(kindOf(row), MODIFIED_CONTAINER_SIZE + 1);
        final Object container = row.builder().apply(Keys.create(kindOf(row), MODIFIED_CONTAINER_SIZE));
        final Object newKey = keys.key(MODIFIED_CONTAINER_SIZE);
        final Iterator<?> iterator = ContainerOps.iterator(container);
        iterator.next();

        ContainerOps.add(container, newKey, keys.value(MODIFIED_CONTAINER_SIZE));

        if (fact.semantics() == IterationSemantics.FAIL_FAST) {
            assertThrows(ConcurrentModificationException.class, iterator::next);
            return;
        }
        final List<Object> visited = new ArrayList<>();
        assertDoesNotThrow(() -> iterator.forEachRemaining(visited::add), "the iterator must never throw");
        if (fact.semantics() == IterationSemantics.SNAPSHOT) {
            assertEquals(MODIFIED_CONTAINER_SIZE - 1, visited.size(), "a snapshot shows nothing added after it");
            assertFalse(visited.contains(newKey));
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("facts")
    void sizeUnderOneWriter(BaselineFact fact) throws InterruptedException {
        if (!fact.concurrentSizeChecked()) {
            return;
        }
        final Row row = rowOf(fact);
        final Keys keys = Keys.create(KeyKind.OBJECT, WRITER_ENTRIES);
        final Object container = emptyContainer(row);
        final Thread writer = new Thread(() -> {
            for (int index = 0; index < WRITER_ENTRIES; index++) {
                ContainerOps.add(container, keys.key(index), keys.value(index));
            }
        });
        writer.start();

        while (writer.isAlive()) {
            final int observed = ContainerOps.size(container);
            assertTrue(observed >= 0 && observed <= WRITER_ENTRIES,
                    "size " + observed + " outside 0.." + WRITER_ENTRIES);
        }
        writer.join();

        assertEquals(WRITER_ENTRIES, ContainerOps.size(container));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("facts")
    void minimumCapacity(BaselineFact fact) {
        final Row row = rowOf(fact);
        final Object empty = emptyContainer(row);
        final Object one = row.builder().apply(Keys.create(kindOf(row), 1));

        assertEquals(fact.slotsAtOne(), row.slotCounter().applyAsLong(one), "slots with one entry");
        // EnumSet keeps its membership mask in the set object itself, so one entry costs nothing extra there
        assertTrue(structureBytes(one) >= structureBytes(empty), "one entry never costs less than none");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("facts")
    void shrinkOnClear(BaselineFact fact) {
        final Row row = rowOf(fact);
        final KeyKind kind = kindOf(row);
        final int writes = Math.min(FILL_BEFORE_CLEAR, row.metadata().maxCount());
        final Object container = row.builder().apply(Keys.create(kind, writes));
        final long slotsFull = row.slotCounter().applyAsLong(container);

        ContainerOps.clear(container);

        final long slotsAfter = row.slotCounter().applyAsLong(container);
        final long bytesAfter = structureBytes(container);
        final long bytesNeverWritten = structureBytes(emptyContainer(row));
        switch (fact.shrink()) {
            case KEEPS_TABLE -> {
                assertEquals(slotsFull, slotsAfter, "clear() keeps the table at its grown length");
                assertTrue(bytesAfter > bytesNeverWritten || slotsFull == fact.slotsAtOne());
            }
            case RELEASES_ALL -> assertEquals(bytesNeverWritten, bytesAfter, "clear() returns to the empty size");
            case KEEPS_RESIDUE -> {
                assertTrue(bytesAfter > bytesNeverWritten, "a residue of structure remains");
                assertTrue(bytesAfter - bytesNeverWritten < RESIDUE_LIMIT_BYTES, "the residue is small");
            }
            default -> throw new IllegalStateException("unhandled shrink policy " + fact.shrink());
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("facts")
    void interfaces(BaselineFact fact) {
        final Object container = emptyContainer(rowOf(fact));

        for (final Class<?> type : fact.interfaces()) {
            assertTrue(type.isInstance(container), fact.rowName() + " implements " + type.getSimpleName());
        }
        for (final Class<?> type : fact.notInterfaces()) {
            assertFalse(type.isInstance(container), fact.rowName() + " does not implement " + type.getSimpleName());
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("facts")
    void serialisableAndCloneable(BaselineFact fact) {
        final Object container = emptyContainer(rowOf(fact));

        assertEquals(fact.serializable(), container instanceof Serializable, "serialisable");
        assertEquals(fact.cloneable(), container instanceof Cloneable, "cloneable");
    }

    @Test
    void linkedEntryCostsTwoMoreReferencesThanAPlainNode() throws ClassNotFoundException {
        final Class<?> linked = Class.forName("java.util.LinkedHashMap$Entry");
        final Class<?> plain = Class.forName("java.util.HashMap$Node");

        final long difference = ClassLayout.parseClass(linked).instanceSize()
                - ClassLayout.parseClass(plain).instanceSize();

        assertEquals(TWO_COMPRESSED_REFERENCES, difference);
    }
}
