package org.j4work.collections.benchmarks.footprint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.benchmarks.subject.Keys;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.openjdk.jol.datamodel.Model64;
import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.info.GraphLayout;
import org.openjdk.jol.layouters.CurrentLayouter;
import org.openjdk.jol.layouters.HotSpotLayouter;
import org.openjdk.jol.layouters.Layouter;

class ObjectGraphMeterTest {

    private static final int ENTRIES = 100;

    private static Map<Object, Object> filledHashMap(Keys keys) {
        final Map<Object, Object> map = new HashMap<>();
        for (int index = 0; index < keys.count(); index++) {
            map.put(keys.key(index), keys.value(index));
        }
        return map;
    }

    @Test
    void theWalkAgreesWithJolsOwnTotalUnderTheDefaultModel() {
        final Keys keys = Keys.create(KeyKind.OBJECT, ENTRIES);
        final Map<Object, Object> map = filledHashMap(keys);

        final GraphSize current = new ObjectGraphMeter().measure(map, keys.payloadRoots()).get(HeaderModel.CURRENT);

        assertEquals(GraphLayout.parseInstance(map).totalSize(), current.totalBytes());
    }

    @Test
    void structureExcludesExactlyTheKeyAndValueObjects() {
        final Keys keys = Keys.create(KeyKind.INT, ENTRIES);
        final Map<Object, Object> map = filledHashMap(keys);

        final GraphSize current = new ObjectGraphMeter().measure(map, keys.payloadRoots()).get(HeaderModel.CURRENT);

        final long integerBytes = ClassLayout.parseClass(Integer.class).instanceSize();
        assertEquals(2L * ENTRIES * integerBytes, current.totalBytes() - current.structureBytes());
        assertEquals(2L * ENTRIES, current.totalObjects() - current.structureObjects());
    }

    @Test
    void compactHeadersAreSmallerThanTheDefaultForTheSameGraph() {
        final Keys keys = Keys.create(KeyKind.OBJECT, ENTRIES);
        final Map<Object, Object> map = filledHashMap(keys);

        final Map<HeaderModel, GraphSize> sizes = new ObjectGraphMeter().measure(map, keys.payloadRoots());

        assertTrue(sizes.get(HeaderModel.COMPACT).totalBytes() < sizes.get(HeaderModel.CURRENT).totalBytes());
    }

    @Test
    void theSimulatedLayouterMachineryReproducesTheRunningJvmWhenGivenTheStandardModel() {
        // negative control for the simulation: with the model of the running JVM it must equal CurrentLayouter
        final Layouter running = new CurrentLayouter();
        final Layouter simulated = new HotSpotLayouter(new Model64(true, true, 8), 21);
        final Class<?>[] samples = {HashMap.class, String.class, Integer.class, Object.class};

        for (final Class<?> sample : samples) {
            assertEquals(ClassLayout.parseClass(sample, running).instanceSize(),
                    ClassLayout.parseClass(sample, simulated).instanceSize(), sample.getName());
        }
    }
}
