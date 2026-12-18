package org.j4work.collections.chm.internal.table;

import static org.j4work.collections.chm.internal.bin.TableAccess.newTable;
import static org.j4work.collections.chm.internal.bin.TableAccess.setNodeAt;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.j4work.collections.chm.internal.bin.ForwardingNode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * A forwarding node to a table shorter than the one it stands in marks a cleared bucket: a traverser reads it as an
 * empty bucket and does not follow it. The tables are built by hand, so no thread and no timing is involved.
 */
class TraverserShorterTableTest {

    private static final int OLD_LENGTH = 16;
    private static final int SHORT_LENGTH = 2;
    /**
     * A key that lives in the short table and must never be returned by a traversal of the old one.
     */
    private static final int SHORT_TABLE_KEY = 100;

    private static HashNode[] shortTableHolding(int... keys) {
        final HashNode[] shortTable = newTable(SHORT_LENGTH);
        for (int key : keys) {
            setNodeAt(shortTable, key & (SHORT_LENGTH - 1), new HandBuiltNode(key));
        }
        return shortTable;
    }

    private static List<Integer> keysOf(Traverser traverser) {
        final List<Integer> keys = new ArrayList<>();
        for (ElementNode node = traverser.advance(); node != null; node = traverser.advance()) {
            keys.add(((HandBuiltNode) node).key);
        }
        return keys;
    }

    /**
     * Buckets {@code 0..clearedUpTo-1} of a 16-bucket table forward to {@code shortTable}; the rest hold one node.
     */
    private static HashNode[] oldTableCleared(int clearedUpTo, HashNode[] shortTable) {
        final HashNode[] old = newTable(OLD_LENGTH);
        final ForwardingNode forwarding = new ForwardingNode(shortTable);
        for (int index = 0; index < OLD_LENGTH; index++) {
            setNodeAt(old, index, index < clearedUpTo ? forwarding : new HandBuiltNode(index));
        }
        return old;
    }

    private static void assertOnceEach(List<Integer> expected, List<Integer> actual) {
        assertEquals(actual.size(), new HashSet<>(actual).size(), "a key was returned twice: " + actual);
        assertEquals(Set.copyOf(expected), Set.copyOf(actual));
    }

    @Test
    void lowerHalfClearedReturnsOnlyTheRemainingNodesAndNothingFromTheShortTable() {
        final HashNode[] old = oldTableCleared(8, shortTableHolding(SHORT_TABLE_KEY, SHORT_TABLE_KEY + 1));

        final List<Integer> keys = keysOf(new Traverser(old, OLD_LENGTH, 0, OLD_LENGTH));

        assertOnceEach(List.of(8, 9, 10, 11, 12, 13, 14, 15), keys);
    }

    @Test
    void everyBucketClearedReturnsNothingAndTerminates() {
        final HashNode[] old = oldTableCleared(OLD_LENGTH, shortTableHolding(SHORT_TABLE_KEY));

        final Traverser traverser = new Traverser(old, OLD_LENGTH, 0, OLD_LENGTH);

        assertNull(traverser.advance());
        assertNull(traverser.advance());
        assertSame(old, traverser.currentTable(), "the traverser never left the table it started in");
    }

    @Test
    void clearedBucketsInsideAGrownTableAreSkippedAndTheTraverserReturnsToItsPlace() {
        // a table of 4 grew to 8 (every bucket forwards to it); in the table of 8 some buckets were then cleared
        final HashNode[] grown = newTable(8);
        final ForwardingNode cleared = new ForwardingNode(shortTableHolding(SHORT_TABLE_KEY));
        setNodeAt(grown, 0, cleared);
        setNodeAt(grown, 1, new HandBuiltNode(1));
        setNodeAt(grown, 2, new HandBuiltNode(2));
        setNodeAt(grown, 3, cleared);
        setNodeAt(grown, 4, new HandBuiltNode(4));
        setNodeAt(grown, 5, cleared);
        setNodeAt(grown, 6, new HandBuiltNode(6));
        setNodeAt(grown, 7, new HandBuiltNode(7));
        final HashNode[] original = newTable(4);
        final ForwardingNode growth = new ForwardingNode(grown);
        for (int index = 0; index < 4; index++) {
            setNodeAt(original, index, growth);
        }

        final List<Integer> keys = keysOf(new Traverser(original, 4, 0, 4));

        assertOnceEach(List.of(1, 2, 4, 6, 7), keys);
    }

    @Test
    void aRangeSplitOverAClearedTableCoversTheRemainingNodesOnceAcrossTheHalves() {
        final HashNode[] old = oldTableCleared(8, shortTableHolding(SHORT_TABLE_KEY));
        final Traverser lower = new Traverser(old, OLD_LENGTH, 0, OLD_LENGTH);
        final int upperEnd = lower.splitRange();
        final Traverser upper = new Traverser(old, OLD_LENGTH, lower.rangeEnd(), upperEnd);

        final List<Integer> together = keysOf(lower);
        together.addAll(keysOf(upper));

        assertOnceEach(List.of(8, 9, 10, 11, 12, 13, 14, 15), together);
    }

    @Test
    void aRangeSplitIntoQuartersOverInterleavedClearedBucketsIsDisjointAndComplete() {
        final HashNode[] old = newTable(OLD_LENGTH);
        final ForwardingNode cleared = new ForwardingNode(shortTableHolding(SHORT_TABLE_KEY));
        for (int index = 0; index < OLD_LENGTH; index++) {
            setNodeAt(old, index, index % 2 == 0 ? cleared : new HandBuiltNode(index));
        }
        final List<Traverser> parts = new ArrayList<>();
        parts.add(new Traverser(old, OLD_LENGTH, 0, OLD_LENGTH));
        for (int round = 0; round < 2; round++) {
            for (Traverser part : List.copyOf(parts)) {
                final int end = part.splitRange();
                parts.add(new Traverser(old, OLD_LENGTH, part.rangeEnd(), end));
            }
        }

        final List<Integer> together = new ArrayList<>();
        for (Traverser part : parts) {
            together.addAll(keysOf(part));
        }

        assertEquals(4, parts.size());
        assertOnceEach(List.of(1, 3, 5, 7, 9, 11, 13, 15), together);
    }

    @Test
    void findThroughAForwardingNodeToAShorterTableUsesTheShortTablesOwnIndex() {
        final ForwardingNode forwarding = new ForwardingNode(shortTableHolding(101));

        final ElementNode found = forwarding.find(101, 101);

        assertNotNull(found);
        assertEquals(101, ((HandBuiltNode) found).key);
        assertNull(forwarding.find(103, 103), "a key that shares the short bucket but is absent");
        assertNull(forwarding.find(100, 100), "a key whose short bucket is empty");
    }
}
