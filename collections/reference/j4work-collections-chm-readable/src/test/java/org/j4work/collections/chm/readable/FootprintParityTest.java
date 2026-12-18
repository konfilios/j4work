package org.j4work.collections.chm.readable;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.AbstractMap;
import org.j4work.collections.chm.TablePolicy;
import org.junit.Test;
import org.openjdk.jol.datamodel.Model64_Lilliput;
import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.info.FieldLayout;
import org.openjdk.jol.info.GraphLayout;
import org.openjdk.jol.layouters.HotSpotLayouter;
import org.openjdk.jol.vm.VM;

/**
 * The readable map costs what the verbatim extraction costs, less the two reference fields that the extraction inherits
 * from {@code AbstractMap} and never uses ({@code keySet} and {@code values}; the readable map does not extend
 * {@code AbstractMap}), plus the one reference field {@code policy} that holds its {@link TablePolicy}, with the result
 * rounded up to the object alignment: the instance size when empty, and the total size from the map down, at 0, 1, 4,
 * 16 and 1000 entries, both offset by exactly those fields. A policy object is one per policy and shared by every table
 * built with it (a custom policy costs its 40 bytes once per JVM under the default header, 32 under compact headers,
 * not per table) and is not counted in a table's total (see {@link SharedPolicyBytes}). With compressed references an
 * empty extraction is 64 bytes and an empty readable map is 64 too: the extraction's 64 less the 8 bytes of the two
 * fields and plus the 4 bytes of one is 60, which the alignment of 8 rounds up to 64. (Before the policy field the
 * readable map was 56 bytes.) The offsets are computed from the layouts of {@code AbstractMap} and of the readable map,
 * not written down.
 */
public class FootprintParityTest {

    /**
     * The bytes of the fields {@code AbstractMap} declares: what the extraction carries and the readable map does not.
     */
    private static long abstractMapFieldBytes() {
        long bytes = 0;
        for (FieldLayout field : ClassLayout.parseClass(AbstractMap.class).fields()) {
            if (field.classShortName().equals("AbstractMap")) {
                bytes += field.size();
            }
        }
        return bytes;
    }

    /**
     * The bytes of the field {@code policy} that the readable map's layout reports.
     */
    private static long policyFieldBytes() {
        long bytes = 0;
        for (FieldLayout field : ClassLayout.parseClass(ObjectObjectConcurrentHashMap.class).fields()) {
            if (field.name().equals("policy")) {
                bytes += field.size();
            }
        }
        return bytes;
    }

    /**
     * The size of an instance whose fields take {@code unaligned} bytes, rounded up to the object alignment.
     */
    private static long aligned(long unaligned) {
        final long alignment = VM.current().objectAlignment();
        return (unaligned + alignment - 1) / alignment * alignment;
    }

    /**
     * The extraction's instance size, less the {@code AbstractMap} fields, plus the policy field, aligned.
     */
    private static long expectedInstanceBytes() {
        long extracted = ClassLayout.parseClass(org.j4work.collections.reference.chm.ConcurrentHashMap.class)
                .instanceSize();
        return aligned(extracted - abstractMapFieldBytes() + policyFieldBytes());
    }

    @Test
    public void instanceSizeOfAnEmptyMapIsTheExtractionsLessTheAbstractMapFieldsPlusThePolicyField() {
        long readable = ClassLayout.parseClass(ObjectObjectConcurrentHashMap.class).instanceSize();
        assertTrue("the readable map has the field policy", policyFieldBytes() > 0);
        assertEquals("instance size of the map object", expectedInstanceBytes(), readable);
    }

    @Test
    public void totalSizeFromTheMapDownIsTheExtractionsLessTheAbstractMapFieldsPlusThePolicyFieldAtEverySize() {
        // the map object's own bytes differ from the extraction's by the fields and the alignment; the table, the nodes
        // and the counter cells below it must be the extraction's byte for byte
        long extractedInstance = ClassLayout.parseClass(
                org.j4work.collections.reference.chm.ConcurrentHashMap.class).instanceSize();
        long mapObjectDelta = expectedInstanceBytes() - extractedInstance;
        for (int entries : new int[] {0, 1, 4, 16, 1000}) {
            ObjectObjectConcurrentHashMap<Integer, Integer> readable = new ObjectObjectConcurrentHashMap<>();
            org.j4work.collections.reference.chm.ConcurrentHashMap<Integer, Integer> extracted =
                    new org.j4work.collections.reference.chm.ConcurrentHashMap<>();
            for (int key = 0; key < entries; key++) {
                readable.put(key, key);
                extracted.put(key, key);
            }
            // the boxed keys and values are shared small objects or equal in number, so compare only what the maps own
            long readableTotal = SharedPolicyBytes.totalWithoutPolicy(readable);
            long extractedTotal = GraphLayout.parseInstance(extracted).totalSize();
            assertEquals("total size at " + entries + " entries", extractedTotal + mapObjectDelta, readableTotal);
        }
    }

    /**
     * A policy object holds its seven values: 12 bytes of header, 24 of numbers and one boolean are 37, which the
     * alignment of 8 rounds up to 40 under the default header; under compact headers 8 and 25 are 33, which rounds up
     * to 40 as well. Before shrink on clear it was six values, 40 bytes under the default header (36 rounded up) and 32
     * under compact headers (8 and 24); before the initial table length, 32 under both. A policy is one per policy and
     * shared, so no table, map, set or primitive collection pays the byte: their own size tests are unchanged.
     */
    @Test
    public void aPolicyObjectIsFortyBytesUnderTheDefaultAndUnderCompactHeaders() {
        assertEquals(40, ClassLayout.parseClass(TablePolicy.class).instanceSize());
        final ClassLayout compact = ClassLayout.parseClass(TablePolicy.class,
                new HotSpotLayouter(new Model64_Lilliput(true, 8, false), 21));
        assertEquals(40, compact.instanceSize());
    }
}
