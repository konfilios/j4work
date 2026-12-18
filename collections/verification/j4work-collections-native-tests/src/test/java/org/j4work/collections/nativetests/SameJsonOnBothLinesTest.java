package org.j4work.collections.nativetests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntDoubleConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntIntConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntLongConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntObjectConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongDoubleConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongIntConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongLongConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongObjectConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseIntConcurrentHashSet;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseLongConcurrentHashSet;
import org.j4work.collections.chm.primitive.map.IntDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
import org.j4work.collections.chm.primitive.set.LongConcurrentHashSet;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import tools.jackson.databind.json.JsonMapper;

/**
 * The Jackson 3 line and the Jackson 2 line of the library write the same JSON text. For one small instance of each of
 * the ten primitive kinds and of the ten Eclipse Collections adapter kinds, a Jackson 3 mapper with the 3.x modules and
 * a Jackson 2 mapper with the 2.x modules (both found by discovery) write the text, and the two texts are equal. Each
 * instance has one entry or one element, so that the order of a hash table plays no part. Both lines are on the class
 * path of this module and of no other.
 */
class SameJsonOnBothLinesTest {

    private static final long BEYOND_INT = 10_000_000_000L;

    private static final JsonMapper JACKSON_3 = JsonMapper.builder().findAndAddModules().build();

    private static final ObjectMapper JACKSON_2 = new ObjectMapper().findAndRegisterModules();

    static Stream<Arguments> kinds() {
        final List<Supplier<Object>> suppliers = List.of(
                SameJsonOnBothLinesTest::intInt, SameJsonOnBothLinesTest::intLong,
                SameJsonOnBothLinesTest::intDouble, SameJsonOnBothLinesTest::intObject,
                SameJsonOnBothLinesTest::longInt, SameJsonOnBothLinesTest::longLong,
                SameJsonOnBothLinesTest::longDouble, SameJsonOnBothLinesTest::longObject,
                SameJsonOnBothLinesTest::intSet, SameJsonOnBothLinesTest::longSet,
                SameJsonOnBothLinesTest::eclipseIntInt, SameJsonOnBothLinesTest::eclipseIntLong,
                SameJsonOnBothLinesTest::eclipseIntDouble, SameJsonOnBothLinesTest::eclipseIntObject,
                SameJsonOnBothLinesTest::eclipseLongInt, SameJsonOnBothLinesTest::eclipseLongLong,
                SameJsonOnBothLinesTest::eclipseLongDouble, SameJsonOnBothLinesTest::eclipseLongObject,
                SameJsonOnBothLinesTest::eclipseIntSet, SameJsonOnBothLinesTest::eclipseLongSet);
        return suppliers.stream().map(supplier -> Arguments.of(supplier.get().getClass().getSimpleName(), supplier));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void bothLinesWriteTheSameText(String name, Supplier<Object> supplier) throws IOException {
        final Object instance = supplier.get();
        final String jackson3Text = JACKSON_3.writeValueAsString(instance);
        final String jackson2Text = JACKSON_2.writeValueAsString(instance);
        assertEquals(jackson3Text, jackson2Text, name);
    }

    private static Object intInt() {
        final IntIntConcurrentHashMap map = new IntIntConcurrentHashMap();
        map.put(1, 10);
        return map;
    }

    private static Object intLong() {
        final IntLongConcurrentHashMap map = new IntLongConcurrentHashMap();
        map.put(1, BEYOND_INT);
        return map;
    }

    private static Object intDouble() {
        final IntDoubleConcurrentHashMap map = new IntDoubleConcurrentHashMap();
        map.put(1, 1.5);
        return map;
    }

    private static Object intObject() {
        final IntObjectConcurrentHashMap<String> map = new IntObjectConcurrentHashMap<>();
        map.put(1, "a");
        return map;
    }

    private static Object longInt() {
        final LongIntConcurrentHashMap map = new LongIntConcurrentHashMap();
        map.put(BEYOND_INT, 10);
        return map;
    }

    private static Object longLong() {
        final LongLongConcurrentHashMap map = new LongLongConcurrentHashMap();
        map.put(BEYOND_INT, BEYOND_INT);
        return map;
    }

    private static Object longDouble() {
        final LongDoubleConcurrentHashMap map = new LongDoubleConcurrentHashMap();
        map.put(BEYOND_INT, 1.5);
        return map;
    }

    private static Object longObject() {
        final LongObjectConcurrentHashMap<String> map = new LongObjectConcurrentHashMap<>();
        map.put(BEYOND_INT, "a");
        return map;
    }

    private static Object intSet() {
        final IntConcurrentHashSet set = new IntConcurrentHashSet();
        set.add(1);
        return set;
    }

    private static Object longSet() {
        final LongConcurrentHashSet set = new LongConcurrentHashSet();
        set.add(BEYOND_INT);
        return set;
    }

    private static Object eclipseIntInt() {
        final EclipseIntIntConcurrentHashMap map = new EclipseIntIntConcurrentHashMap();
        map.put(1, 10);
        return map;
    }

    private static Object eclipseIntLong() {
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap();
        map.put(1, BEYOND_INT);
        return map;
    }

    private static Object eclipseIntDouble() {
        final EclipseIntDoubleConcurrentHashMap map = new EclipseIntDoubleConcurrentHashMap();
        map.put(1, 1.5);
        return map;
    }

    private static Object eclipseIntObject() {
        final EclipseIntObjectConcurrentHashMap<String> map = new EclipseIntObjectConcurrentHashMap<>();
        map.put(1, "a");
        return map;
    }

    private static Object eclipseLongInt() {
        final EclipseLongIntConcurrentHashMap map = new EclipseLongIntConcurrentHashMap();
        map.put(BEYOND_INT, 10);
        return map;
    }

    private static Object eclipseLongLong() {
        final EclipseLongLongConcurrentHashMap map = new EclipseLongLongConcurrentHashMap();
        map.put(BEYOND_INT, BEYOND_INT);
        return map;
    }

    private static Object eclipseLongDouble() {
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap();
        map.put(BEYOND_INT, 1.5);
        return map;
    }

    private static Object eclipseLongObject() {
        final EclipseLongObjectConcurrentHashMap<String> map = new EclipseLongObjectConcurrentHashMap<>();
        map.put(BEYOND_INT, "a");
        return map;
    }

    private static Object eclipseIntSet() {
        final EclipseIntConcurrentHashSet set = new EclipseIntConcurrentHashSet();
        set.add(1);
        return set;
    }

    private static Object eclipseLongSet() {
        final EclipseLongConcurrentHashSet set = new EclipseLongConcurrentHashSet();
        set.add(BEYOND_INT);
        return set;
    }
}
