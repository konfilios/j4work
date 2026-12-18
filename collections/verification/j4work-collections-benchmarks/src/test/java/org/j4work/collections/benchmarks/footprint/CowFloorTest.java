package org.j4work.collections.benchmarks.footprint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.SizeClass;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CowFloorTest {

    private final CowFloor floor = new CowFloor();

    @Test
    void anEmptyFloorIsTheHolderAlone() {
        final Map<HeaderModel, GraphSize> reference = floor.floor("set", KeyKind.OBJECT, false, 0, false);
        final Map<HeaderModel, GraphSize> object = floor.floor("set", KeyKind.OBJECT, false, 0, true);

        assertEquals(4, reference.get(HeaderModel.CURRENT).structureBytes());
        assertEquals(16, object.get(HeaderModel.CURRENT).structureBytes());
        assertEquals(0, reference.get(HeaderModel.CURRENT).structureObjects());
    }

    @Test
    void oneObjectKeyCostsAReferenceAnArrayHeaderAndAlignmentUnderEachModel() {
        final Map<HeaderModel, GraphSize> sizes = floor.floor("set", KeyKind.OBJECT, false, 1, false);

        // current: 16-byte array header + one 4-byte reference = 20, aligned to 24; plus the 4-byte holder
        assertEquals(24 + 4, sizes.get(HeaderModel.CURRENT).structureBytes());
        // compact: 12-byte array header + 4 = 16, already aligned; plus the holder
        assertEquals(16 + 4, sizes.get(HeaderModel.COMPACT).structureBytes());
    }

    @Test
    void aListFloorIsTheSetFloorBecauseBothAreOneExactSizeObjectArray() {
        for (final int count : new int[] {0, 1, 4, 16, 256}) {
            for (final HeaderModel model : HeaderModel.values()) {
                assertEquals(floor.floor("set", KeyKind.OBJECT, false, count, false).get(model).structureBytes(),
                        floor.floor("list", KeyKind.OBJECT, false, count, false).get(model).structureBytes(),
                        model + " at " + count);
            }
        }
    }

    @Test
    void aMapInterleavesKeysAndValuesAndAPrimitiveMapAddsAValueArray() {
        final long objectMap = floor.floor("map", KeyKind.OBJECT, false, 16, false).get(HeaderModel.CURRENT)
                .structureBytes();
        final long intMap = floor.floor("map", KeyKind.INT, true, 16, false).get(HeaderModel.CURRENT)
                .structureBytes();

        assertEquals(4 + 16 + 4 * 2 * 16, objectMap);
        assertEquals(4 + (16 + 4 * 16) + (16 + 4 * 16), intMap);
    }

    @Test
    void aBoxedIntFloorIsTheReferenceFloorAndOnlyAPrimitiveFloorUsesIntArrays() {
        final long boxed = floor.floor("set", KeyKind.INT, false, 16, false).get(HeaderModel.CURRENT).structureBytes();
        final long primitive = floor.floor("set", KeyKind.INT, true, 16, false).get(HeaderModel.CURRENT)
                .structureBytes();

        assertEquals(floor.floor("set", KeyKind.OBJECT, false, 16, false).get(HeaderModel.CURRENT).structureBytes(),
                boxed);
        assertEquals(4 + 16 + 4 * 16, boxed);
        assertEquals(4 + 16 + 4 * 16, primitive);
        assertEquals(4 + 16 + 8 * 16, floor.floor("set", KeyKind.LONG, true, 16, false).get(HeaderModel.CURRENT)
                .structureBytes());
    }

    @Test
    void theFloorStopsAtMediumAndSkipsEnumKeys() {
        assertTrue(CowFloor.covers(KeyKind.OBJECT, SizeClass.MEDIUM));
        assertFalse(CowFloor.covers(KeyKind.OBJECT, SizeClass.LARGE));
        assertFalse(CowFloor.covers(KeyKind.ENUM, SizeClass.ONE));
    }
}
