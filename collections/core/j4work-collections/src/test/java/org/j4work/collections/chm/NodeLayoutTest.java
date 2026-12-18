package org.j4work.collections.chm;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.junit.Test;
import org.openjdk.jol.datamodel.Model64;
import org.openjdk.jol.datamodel.Model64_Lilliput;
import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.info.FieldLayout;
import org.openjdk.jol.layouters.HotSpotLayouter;
import org.openjdk.jol.layouters.Layouter;

/**
 * The node layout gate (see docs/contributing/node-layout.md): every node class has a pinned instance size and a pinned
 * offset for every field, own and inherited, under four object layouts: {current 12-byte header, simulated compact
 * 8-byte header} x {compressed references, wide references}. A change to a node's fields, or to the fields of a node
 * it extends, fails here until the table below is re-pinned on purpose.
 *
 * <p>Two losses are told apart. An <em>internal hole</em> (bytes between two fields) must be zero under the two
 * compressed-reference models, except for the classes in {@link #HOLE_ALLOW_LIST}, which is a policy table and not a
 * suppression. Under wide references the hole is pinned as measured: it is structural (a 4-byte int ahead of 8-byte
 * references that must start 8-aligned). <em>Free tail bytes</em> (the padding after the last field up to the 8-byte
 * alignment) are never asserted to be zero; they are pinned as a design input, because a field of up to that many
 * bytes added to the class costs nothing on that model.
 */
public class NodeLayoutTest {

    /**
     * Instance size of {@code SetNode} under the current layout; also used by the footprint test.
     */
    public static final long SET_NODE_CURRENT_BYTES = 24;
    /**
     * Instance size of {@code MapNode} under the current layout; also used by the footprint test.
     */
    public static final long MAP_NODE_CURRENT_BYTES = 32;
    /**
     * Instance size of {@code SetNode} under simulated compact headers.
     */
    public static final long SET_NODE_COMPACT_BYTES = 24;
    /**
     * Instance size of {@code MapNode} under simulated compact headers.
     */
    public static final long MAP_NODE_COMPACT_BYTES = 24;
    /**
     * Instance size of {@code SetNode} with wide (uncompressed) references, under either header.
     */
    public static final long SET_NODE_WIDE_BYTES = 32;
    /**
     * Instance size of {@code MapNode} with wide (uncompressed) references, under either header.
     */
    public static final long MAP_NODE_WIDE_BYTES = 40;

    private static final String PREFIX = "org.j4work.collections.";

    // Same layouter as HeaderModel.COMPACT in j4work-collections-benchmarks (scorecard); that module is not on this
    // module's test classpath, so the three constants are repeated here once: 8-byte alignment, the shipped
    // 8-byte-header experiment (third argument false), JDK 21 field-layout rules.
    private static final int ALIGNMENT_BYTES = 8;
    private static final int JDK_VERSION = 21;


    /**
     * Policy table of internal holes that are ruled in: class, hole bytes under the current header, hole bytes under
     * compact headers (both compressed-reference models, each asserted exactly), cause, status. Any other hole fails.
     * The tree-node family places a 1-byte flag after the superclass fields and HotSpot aligns the next reference.
     * Status: ruled 2026-11, keep the boolean for oracle parity; the 3-byte hole is accepted and pinned.
     * The long-keyed base node is abstract and measured alone: its 8-byte key starts 8-aligned after the 4-byte hash
     * and the reference, leaving 4 bytes that a subclass fills (LongObjectNode puts its value there, so the object
     * node has no hole, and so has LongIntNode); LongSetNode adds no field and so keeps the hole (measured, ruled
     * 2026-11-09), and so do LongLongNode and LongDoubleNode, whose 8-byte value starts after the key (ruled
     * 2026-11-09).
     * IntLongNode and IntDoubleNode have the mirror image, 0 under the current header and 4 under compact headers:
     * the superclass fields hash, next and the int key end at 20 and the 8-byte value starts at 24, and nothing else
     * can fill the gap (ruled 2026-11-09).
     */
    private static final String[][] HOLE_ALLOW_LIST = {
        {"chm.internal.table.TreeNode", "3", "3"},
        {"chm.generic.map.MapTreeNode", "3", "3"},
        {"chm.generic.set.SetTreeNode", "3", "3"},
        {"chm.internal.primitive.LongKeyedNode", "4", "0"},
        {"chm.primitive.set.LongSetNode", "4", "0"},
        {"chm.primitive.map.LongLongNode", "4", "0"},
        {"chm.primitive.map.LongDoubleNode", "4", "0"},
        {"chm.primitive.map.IntLongNode", "0", "4"},
        {"chm.primitive.map.IntDoubleNode", "0", "4"},
    };

    // class, then per model (in the order of MODEL_LABELS): instance size, free tail bytes, internal hole bytes,
    // offsets
    private static final String[][] PINNED = {
        {"chm.internal.table.HashNode",
            "24", "4", "0",
            "hash=12,next=16",
            "16", "0", "0",
            "hash=8,next=12",
            "24", "0", "0",
            "hash=12,next=16",
            "24", "0", "4",
            "hash=8,next=16"},
        {"chm.internal.table.KeyedNode",
            "24", "0", "0",
            "hash=12,next=16,key=20",
            "24", "4", "0",
            "hash=8,next=12,key=16",
            "32", "0", "0",
            "hash=12,next=16,key=24",
            "32", "0", "4",
            "hash=8,next=16,key=24"},
        {"chm.internal.table.TreeNode",
            "48", "4", "3",
            "hash=12,next=16,key=20,red=24,parent=28,left=32,right=36,prev=40",
            "40", "0", "3",
            "hash=8,next=12,key=16,red=20,parent=24,left=28,right=32,prev=36",
            "72", "0", "7",
            "hash=12,next=16,key=24,red=32,parent=40,left=48,right=56,prev=64",
            "64", "0", "3",
            "hash=8,red=12,next=16,key=24,parent=32,left=40,right=48,prev=56"},
        {"chm.generic.map.MapNode",
            "32", "4", "0",
            "hash=12,next=16,key=20,value=24",
            "24", "0", "0",
            "hash=8,next=12,key=16,value=20",
            "40", "0", "0",
            "hash=12,next=16,key=24,value=32",
            "40", "0", "4",
            "hash=8,next=16,key=24,value=32"},
        {"chm.generic.map.MapTreeNode",
            "48", "0", "3",
            "hash=12,next=16,key=20,red=24,parent=28,left=32,right=36,prev=40,value=44",
            "48", "4", "3",
            "hash=8,next=12,key=16,red=20,parent=24,left=28,right=32,prev=36,value=40",
            "80", "0", "7",
            "hash=12,next=16,key=24,red=32,parent=40,left=48,right=56,prev=64,value=72",
            "72", "0", "3",
            "hash=8,red=12,next=16,key=24,parent=32,left=40,right=48,prev=56,value=64"},
        {"chm.generic.set.SetNode",
            "24", "0", "0",
            "hash=12,next=16,key=20",
            "24", "4", "0",
            "hash=8,next=12,key=16",
            "32", "0", "0",
            "hash=12,next=16,key=24",
            "32", "0", "4",
            "hash=8,next=16,key=24"},
        {"chm.generic.set.SetTreeNode",
            "48", "4", "3",
            "hash=12,next=16,key=20,red=24,parent=28,left=32,right=36,prev=40",
            "40", "0", "3",
            "hash=8,next=12,key=16,red=20,parent=24,left=28,right=32,prev=36",
            "72", "0", "7",
            "hash=12,next=16,key=24,red=32,parent=40,left=48,right=56,prev=64",
            "64", "0", "3",
            "hash=8,red=12,next=16,key=24,parent=32,left=40,right=48,prev=56"},
        {"chm.internal.bin.ForwardingNode",
            "24", "0", "0",
            "hash=12,next=16,nextTable=20",
            "24", "4", "0",
            "hash=8,next=12,nextTable=16",
            "32", "0", "0",
            "hash=12,next=16,nextTable=24",
            "32", "0", "4",
            "hash=8,next=16,nextTable=24"},
        {"chm.internal.bin.ReservationNode",
            "24", "4", "0",
            "hash=12,next=16",
            "16", "0", "0",
            "hash=8,next=12",
            "24", "0", "0",
            "hash=12,next=16",
            "24", "0", "4",
            "hash=8,next=16"},
        {"chm.internal.bin.TreeBin",
            "40", "4", "0",
            "hash=12,next=16,lockState=20,root=24,first=28,waiter=32",
            "32", "0", "0",
            "hash=8,next=12,lockState=16,root=20,first=24,waiter=28",
            "56", "0", "4",
            "hash=12,next=16,lockState=24,root=32,first=40,waiter=48",
            "48", "0", "0",
            "hash=8,lockState=12,next=16,root=24,first=32,waiter=40"},
        {"chm.internal.primitive.IntKeyedNode",
            "24", "0", "0",
            "hash=12,next=16,key=20",
            "24", "4", "0",
            "hash=8,next=12,key=16",
            "32", "4", "0",
            "hash=12,next=16,key=24",
            "24", "0", "0",
            "hash=8,key=12,next=16"},
        {"chm.primitive.map.IntObjectNode",
            "32", "4", "0",
            "hash=12,next=16,key=20,value=24",
            "24", "0", "0",
            "hash=8,next=12,key=16,value=20",
            "40", "0", "4",
            "hash=12,next=16,key=24,value=32",
            "32", "0", "0",
            "hash=8,key=12,next=16,value=24"},
        {"chm.internal.primitive.LongKeyedNode",
            "32", "0", "4",
            "hash=12,next=16,key=24",
            "24", "0", "0",
            "hash=8,next=12,key=16",
            "32", "0", "0",
            "hash=12,next=16,key=24",
            "32", "0", "4",
            "hash=8,next=16,key=24"},
        {"chm.primitive.map.LongObjectNode",
            "32", "0", "0",
            "hash=12,next=16,value=20,key=24",
            "32", "4", "0",
            "hash=8,next=12,key=16,value=24",
            "40", "0", "0",
            "hash=12,next=16,key=24,value=32",
            "40", "0", "4",
            "hash=8,next=16,key=24,value=32"},
        {"chm.primitive.map.IntIntNode",
            "32", "4", "0",
            "hash=12,next=16,key=20,value=24",
            "24", "0", "0",
            "hash=8,next=12,key=16,value=20",
            "32", "0", "0",
            "hash=12,next=16,key=24,value=28",
            "32", "4", "0",
            "hash=8,key=12,next=16,value=24"},
        {"chm.primitive.map.LongIntNode",
            "32", "0", "0",
            "hash=12,next=16,value=20,key=24",
            "32", "4", "0",
            "hash=8,next=12,key=16,value=24",
            "40", "4", "0",
            "hash=12,next=16,key=24,value=32",
            "32", "0", "0",
            "hash=8,value=12,next=16,key=24"},
        {"chm.primitive.map.LongLongNode",
            "40", "0", "4",
            "hash=12,next=16,key=24,value=32",
            "32", "0", "0",
            "hash=8,next=12,key=16,value=24",
            "40", "0", "0",
            "hash=12,next=16,key=24,value=32",
            "40", "0", "4",
            "hash=8,next=16,key=24,value=32"},
        {"chm.primitive.map.LongDoubleNode",
            "40", "0", "4",
            "hash=12,next=16,key=24,value=32",
            "32", "0", "0",
            "hash=8,next=12,key=16,value=24",
            "40", "0", "0",
            "hash=12,next=16,key=24,value=32",
            "40", "0", "4",
            "hash=8,next=16,key=24,value=32"},
        {"chm.primitive.map.IntLongNode",
            "32", "0", "0",
            "hash=12,next=16,key=20,value=24",
            "32", "0", "4",
            "hash=8,next=12,key=16,value=24",
            "40", "0", "4",
            "hash=12,next=16,key=24,value=32",
            "32", "0", "0",
            "hash=8,key=12,next=16,value=24"},
        {"chm.primitive.map.IntDoubleNode",
            "32", "0", "0",
            "hash=12,next=16,key=20,value=24",
            "32", "0", "4",
            "hash=8,next=12,key=16,value=24",
            "40", "0", "4",
            "hash=12,next=16,key=24,value=32",
            "32", "0", "0",
            "hash=8,key=12,next=16,value=24"},
        {"chm.primitive.set.IntSetNode",
            "24", "0", "0",
            "hash=12,next=16,key=20",
            "24", "4", "0",
            "hash=8,next=12,key=16",
            "32", "4", "0",
            "hash=12,next=16,key=24",
            "24", "0", "0",
            "hash=8,key=12,next=16"},
        {"chm.primitive.set.LongSetNode",
            "32", "0", "4",
            "hash=12,next=16,key=24",
            "24", "0", "0",
            "hash=8,next=12,key=16",
            "32", "0", "0",
            "hash=12,next=16,key=24",
            "32", "0", "4",
            "hash=8,next=16,key=24"},
    };

    private static final String[] MODEL_LABELS = {
        "the current layout (12-byte header, compressed references)",
        "compact headers (8-byte header, compressed references)",
        "the current layout with wide references (12-byte header)",
        "compact headers with wide references (8-byte header)",
    };

    private static final int COLUMNS_PER_MODEL = 4;

    private static Layouter[] layouters() {
        return new Layouter[] {
            null, // the live VM: ClassLayout.parseClass(type) with no layouter
            new HotSpotLayouter(new Model64_Lilliput(true, ALIGNMENT_BYTES, false), JDK_VERSION),
            new HotSpotLayouter(new Model64(false, true, ALIGNMENT_BYTES), JDK_VERSION),
            new HotSpotLayouter(new Model64_Lilliput(false, ALIGNMENT_BYTES, false), JDK_VERSION),
        };
    }

    private static List<FieldLayout> byOffset(final ClassLayout layout) {
        final List<FieldLayout> fields = new ArrayList<>(layout.fields());
        fields.sort(Comparator.comparingLong(FieldLayout::offset));
        return fields;
    }

    private static String offsets(final List<FieldLayout> fields) {
        final StringBuilder text = new StringBuilder();
        for (final FieldLayout field : fields) {
            if (text.length() > 0) {
                text.append(',');
            }
            text.append(field.name()).append('=').append(field.offset());
        }
        return text.toString();
    }

    private static long internalHoleBytes(final ClassLayout layout, final List<FieldLayout> fields) {
        long end = layout.headerSize();
        long hole = 0;
        for (final FieldLayout field : fields) {
            hole += field.offset() - end;
            end = field.offset() + field.size();
        }
        return hole;
    }

    private static long freeTailBytes(final ClassLayout layout, final List<FieldLayout> fields) {
        final FieldLayout last = fields.get(fields.size() - 1);
        return layout.instanceSize() - (last.offset() + last.size());
    }

    private static long allowedHole(final String name, final int model) {
        for (final String[] entry : HOLE_ALLOW_LIST) {
            if (entry[0].equals(name)) {
                return Long.parseLong(entry[1 + model]);
            }
        }
        return 0;
    }

    private static void check(final String name, final ClassLayout layout, final String[] row, final int model) {
        final int first = 1 + model * COLUMNS_PER_MODEL;
        final List<FieldLayout> fields = byOffset(layout);
        final String label = name + " under " + MODEL_LABELS[model];
        assertEquals(label + ": instance size", Long.parseLong(row[first]), layout.instanceSize());
        assertEquals(label + ": field offsets", row[first + 3], offsets(fields));
        assertEquals(label + ": free tail bytes", Long.parseLong(row[first + 1]), freeTailBytes(layout, fields));
        assertEquals(label + ": internal hole", Long.parseLong(row[first + 2]), internalHoleBytes(layout, fields));
        if (model < 2) {
            // compressed references: the strict rule, the only holes are the ruled-in ones, and each is ruled exactly
            assertEquals(label + ": internal hole outside the allow-list", allowedHole(name, model),
                    internalHoleBytes(layout, fields));
        }
    }

    @Test
    public void everyNodeClassMatchesItsPinnedLayoutUnderAllFourModels() throws ClassNotFoundException {
        final Layouter[] layouters = layouters();
        for (final String[] row : PINNED) {
            final Class<?> type = Class.forName(PREFIX + row[0]);
            for (int model = 0; model < layouters.length; model++) {
                final ClassLayout layout = layouters[model] == null ? ClassLayout.parseClass(type)
                        : ClassLayout.parseClass(type, layouters[model]);
                check(row[0], layout, row, model);
            }
        }
    }

    @Test
    public void theTableCoversAllPinnedNodeClasses() {
        // ten core node classes plus the nodes of the generated primitive layer (see docs/contributing/node-layout.md)
        assertEquals(22, PINNED.length);
    }

    @Test
    public void thePublishedSizeConstantsAgreeWithTheTable() {
        for (final String[] row : PINNED) {
            if ("chm.generic.set.SetNode".equals(row[0])) {
                assertEquals(SET_NODE_CURRENT_BYTES, Long.parseLong(row[1]));
                assertEquals(SET_NODE_COMPACT_BYTES, Long.parseLong(row[5]));
                assertEquals(SET_NODE_WIDE_BYTES, Long.parseLong(row[9]));
                assertEquals(SET_NODE_WIDE_BYTES, Long.parseLong(row[13]));
            }
            if ("chm.generic.map.MapNode".equals(row[0])) {
                assertEquals(MAP_NODE_CURRENT_BYTES, Long.parseLong(row[1]));
                assertEquals(MAP_NODE_COMPACT_BYTES, Long.parseLong(row[5]));
                assertEquals(MAP_NODE_WIDE_BYTES, Long.parseLong(row[9]));
                assertEquals(MAP_NODE_WIDE_BYTES, Long.parseLong(row[13]));
            }
        }
    }
}
