package org.j4work.collections.jackson2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.util.stream.Stream;
import org.j4work.collections.chm.primitive.map.IntIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
import org.j4work.collections.primitive.map.ConcurrentSortedIntDoubleMap;
import org.j4work.collections.primitive.map.ConcurrentSortedIntIntMap;
import org.j4work.collections.primitive.map.ConcurrentSortedIntLongMap;
import org.j4work.collections.primitive.map.ConcurrentSortedIntObjectMap;
import org.j4work.collections.primitive.map.ConcurrentSortedLongDoubleMap;
import org.j4work.collections.primitive.map.ConcurrentSortedLongIntMap;
import org.j4work.collections.primitive.map.ConcurrentSortedLongLongMap;
import org.j4work.collections.primitive.map.ConcurrentSortedLongObjectMap;
import org.j4work.collections.primitive.map.IntIntMap;
import org.j4work.collections.primitive.map.SortedIntDoubleMap;
import org.j4work.collections.primitive.map.SortedIntIntMap;
import org.j4work.collections.primitive.map.SortedIntLongMap;
import org.j4work.collections.primitive.map.SortedIntObjectMap;
import org.j4work.collections.primitive.map.SortedLongDoubleMap;
import org.j4work.collections.primitive.map.SortedLongIntMap;
import org.j4work.collections.primitive.map.SortedLongLongMap;
import org.j4work.collections.primitive.map.SortedLongObjectMap;
import org.j4work.collections.primitive.set.ConcurrentSortedIntSet;
import org.j4work.collections.primitive.set.ConcurrentSortedLongSet;
import org.j4work.collections.primitive.set.IntSet;
import org.j4work.collections.primitive.set.SortedIntSet;
import org.j4work.collections.primitive.set.SortedLongSet;
import org.j4work.collections.skiplist.primitive.map.IntDoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntIntConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntLongConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongDoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongIntConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongLongConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.set.IntConcurrentSkipListSet;
import org.j4work.collections.skiplist.primitive.set.LongConcurrentSkipListSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The behaviour of the sorted interfaces and the skip list classes, read from one description of each of the ten
 * kinds: its sorted interface, its concurrent sorted interface, its skip list class and two JSON texts of the same two
 * entries, the keys 10 and 2 in descending and in ascending order. The ascending text is what is written, because the
 * skip list iterates in ascending key order, and 2 before 10 shows that the order is numeric.
 */
class SortedKindsJsonTest {

    private static final String INT_VALUES_DESCENDING = "{\"10\":100,\"2\":20}";

    private static final String INT_VALUES_ASCENDING = "{\"2\":20,\"10\":100}";

    private static final String DOUBLE_VALUES_DESCENDING = "{\"10\":2.5,\"2\":1.5}";

    private static final String DOUBLE_VALUES_ASCENDING = "{\"2\":1.5,\"10\":2.5}";

    private static final String OBJECT_VALUES_DESCENDING = "{\"10\":\"b\",\"2\":\"a\"}";

    private static final String OBJECT_VALUES_ASCENDING = "{\"2\":\"a\",\"10\":\"b\"}";

    private static final String ELEMENTS_DESCENDING = "[10,2]";

    private static final String ELEMENTS_ASCENDING = "[2,10]";

    private final JsonMapper mapper = JsonMapper.builder().addModule(new J4workCollectionsModule()).build();

    record Point(int horizontal, int vertical) {
    }

    record Pointed(ConcurrentSortedLongObjectMap<Point> points) {
    }

    /**
     * One row per kind: name, sorted interface, concurrent sorted interface, skip list class, JSON in descending key
     * order and the same JSON in ascending key order.
     */
    static Stream<Arguments> kinds() {
        return Stream.of(
                Arguments.of("IntIntMap", SortedIntIntMap.class, ConcurrentSortedIntIntMap.class,
                        IntIntConcurrentSkipListMap.class, INT_VALUES_DESCENDING, INT_VALUES_ASCENDING),
                Arguments.of("IntLongMap", SortedIntLongMap.class, ConcurrentSortedIntLongMap.class,
                        IntLongConcurrentSkipListMap.class, INT_VALUES_DESCENDING, INT_VALUES_ASCENDING),
                Arguments.of("IntDoubleMap", SortedIntDoubleMap.class, ConcurrentSortedIntDoubleMap.class,
                        IntDoubleConcurrentSkipListMap.class, DOUBLE_VALUES_DESCENDING, DOUBLE_VALUES_ASCENDING),
                Arguments.of("IntObjectMap", SortedIntObjectMap.class, ConcurrentSortedIntObjectMap.class,
                        IntObjectConcurrentSkipListMap.class, OBJECT_VALUES_DESCENDING, OBJECT_VALUES_ASCENDING),
                Arguments.of("LongIntMap", SortedLongIntMap.class, ConcurrentSortedLongIntMap.class,
                        LongIntConcurrentSkipListMap.class, INT_VALUES_DESCENDING, INT_VALUES_ASCENDING),
                Arguments.of("LongLongMap", SortedLongLongMap.class, ConcurrentSortedLongLongMap.class,
                        LongLongConcurrentSkipListMap.class, INT_VALUES_DESCENDING, INT_VALUES_ASCENDING),
                Arguments.of("LongDoubleMap", SortedLongDoubleMap.class, ConcurrentSortedLongDoubleMap.class,
                        LongDoubleConcurrentSkipListMap.class, DOUBLE_VALUES_DESCENDING, DOUBLE_VALUES_ASCENDING),
                Arguments.of("LongObjectMap", SortedLongObjectMap.class, ConcurrentSortedLongObjectMap.class,
                        LongObjectConcurrentSkipListMap.class, OBJECT_VALUES_DESCENDING, OBJECT_VALUES_ASCENDING),
                Arguments.of("IntSet", SortedIntSet.class, ConcurrentSortedIntSet.class,
                        IntConcurrentSkipListSet.class, ELEMENTS_DESCENDING, ELEMENTS_ASCENDING),
                Arguments.of("LongSet", SortedLongSet.class, ConcurrentSortedLongSet.class,
                        LongConcurrentSkipListSet.class, ELEMENTS_DESCENDING, ELEMENTS_ASCENDING));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void everyNamedTypeIsReadIntoTheSkipListClass(
            String name, Class<?> sortedType, Class<?> concurrentSortedType, Class<?> skipListClass,
            String descendingJson, String ascendingJson) throws IOException {
        for (final Class<?> named : new Class<?>[] {sortedType, concurrentSortedType, skipListClass}) {
            final Object read = mapper.readValue(ascendingJson, named);
            assertInstanceOf(skipListClass, read, named.getName());
            assertEquals(ascendingJson, mapper.writeValueAsString(read), named.getName());
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void aSkipListFilledInDescendingOrderIsWrittenInAscendingKeyOrder(
            String name, Class<?> sortedType, Class<?> concurrentSortedType, Class<?> skipListClass,
            String descendingJson, String ascendingJson) throws IOException {
        final Object read = mapper.readValue(descendingJson, skipListClass);
        assertInstanceOf(skipListClass, read, name);
        assertEquals(ascendingJson, mapper.writeValueAsString(read), name);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void anEmptySortedCollectionRoundTrips(
            String name, Class<?> sortedType, Class<?> concurrentSortedType, Class<?> skipListClass,
            String descendingJson, String ascendingJson) throws IOException {
        final String empty = ascendingJson.startsWith("{") ? "{}" : "[]";
        final Object read = mapper.readValue(empty, sortedType);
        assertInstanceOf(skipListClass, read, name);
        assertEquals(empty, mapper.writeValueAsString(read), name);
    }

    @Test
    void thePlainMapInterfaceIsStillReadIntoTheHashClass() throws IOException {
        final Object read = mapper.readValue(INT_VALUES_DESCENDING, IntIntMap.class);
        assertInstanceOf(IntIntConcurrentHashMap.class, read);
    }

    @Test
    void thePlainSetInterfaceIsStillReadIntoTheHashClass() throws IOException {
        final Object read = mapper.readValue(ELEMENTS_DESCENDING, IntSet.class);
        assertInstanceOf(IntConcurrentHashSet.class, read);
    }

    @Test
    void anExistingSkipListMapIsUpdated() throws IOException {
        final IntIntConcurrentSkipListMap existing = new IntIntConcurrentSkipListMap();
        existing.put(5, 50);
        final Object result = mapper.readerForUpdating(existing).readValue("{\"7\":70,\"1\":10}");
        assertEquals(existing, result);
        assertEquals("{\"1\":10,\"5\":50,\"7\":70}", mapper.writeValueAsString(existing));
    }

    @Test
    void anExistingSkipListSetIsUpdated() throws IOException {
        final IntConcurrentSkipListSet existing = new IntConcurrentSkipListSet();
        existing.add(5);
        final Object result = mapper.readerForUpdating(existing).readValue("[7,1]");
        assertEquals(existing, result);
        assertEquals("[1,5,7]", mapper.writeValueAsString(existing));
    }

    @Test
    void aLongObjectMapReadsATypedValue() throws IOException {
        final Pointed pointed = mapper.readValue(
                "{\"points\":{\"2\":{\"horizontal\":20,\"vertical\":21},\"1\":{\"horizontal\":10,\"vertical\":11}}}",
                Pointed.class);
        assertInstanceOf(LongObjectConcurrentSkipListMap.class, pointed.points());
        assertEquals(new Point(10, 11), pointed.points().get(1L));
        assertEquals(new Point(20, 21), pointed.points().get(2L));
        assertEquals("{\"points\":{\"1\":{\"horizontal\":10,\"vertical\":11},"
                + "\"2\":{\"horizontal\":20,\"vertical\":21}}}", mapper.writeValueAsString(pointed));
    }
}
