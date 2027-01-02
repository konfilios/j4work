package org.j4work.collections.nativetests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.util.stream.Stream;
import org.j4work.collections.chm.fastutil.FastutilInt2DoubleConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilInt2IntConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilInt2LongConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilInt2ObjectConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilIntConcurrentHashSet;
import org.j4work.collections.chm.fastutil.FastutilLong2DoubleConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilLong2IntConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilLong2LongConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilLong2ObjectConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilLongConcurrentHashSet;
import org.j4work.collections.chm.fastutil.FastutilObject2ObjectConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilObjectConcurrentHashSet;
import org.j4work.collections.skiplist.fastutil.FastutilInt2DoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilInt2IntConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilInt2LongConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilInt2ObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilIntConcurrentSkipListSet;
import org.j4work.collections.skiplist.fastutil.FastutilLong2DoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilLong2IntConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilLong2LongConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilLong2ObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilLongConcurrentSkipListSet;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Reads every public adapter class of the fastutil module from JSON, writes it back and reads it again, with a plain
 * Jackson 2 mapper that has no module registered, on the JVM and as native code. The adapters implement fastutil's
 * interfaces, which extend the JDK's map and set, so Jackson reads and writes them as such. Object values are strings,
 * so that the test needs no metadata of its own. A sorted class writes its keys in ascending order, whatever the order
 * they were read in.
 */
class FastutilJackson2RoundTripTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    static Stream<Arguments> kinds() {
        return Stream.concat(hashKinds(), sortedKinds().map(row -> Arguments.of(row.get()[0], row.get()[1])));
    }

    private static Stream<Arguments> hashKinds() {
        return Stream.of(
                Arguments.of(FastutilInt2IntConcurrentHashMap.class, "{\"1\":10,\"2\":20}"),
                Arguments.of(FastutilInt2LongConcurrentHashMap.class, "{\"1\":10,\"2\":10000000000}"),
                Arguments.of(FastutilInt2DoubleConcurrentHashMap.class, "{\"1\":1.5,\"2\":2.5}"),
                Arguments.of(FastutilInt2ObjectConcurrentHashMap.class, "{\"1\":\"a\",\"2\":\"b\"}"),
                Arguments.of(FastutilLong2IntConcurrentHashMap.class, "{\"10000000000\":10,\"2\":20}"),
                Arguments.of(FastutilLong2LongConcurrentHashMap.class, "{\"10000000000\":10000000000,\"2\":20}"),
                Arguments.of(FastutilLong2DoubleConcurrentHashMap.class, "{\"10000000000\":1.5,\"2\":2.5}"),
                Arguments.of(FastutilLong2ObjectConcurrentHashMap.class, "{\"10000000000\":\"a\",\"2\":\"b\"}"),
                Arguments.of(FastutilObject2ObjectConcurrentHashMap.class, "{\"k\":\"a\",\"l\":\"b\"}"),
                Arguments.of(FastutilIntConcurrentHashSet.class, "[1,2]"),
                Arguments.of(FastutilLongConcurrentHashSet.class, "[10000000000,2]"),
                Arguments.of(FastutilObjectConcurrentHashSet.class, "[\"a\",\"b\"]"));
    }

    /**
     * The sorted classes: each with a JSON text whose keys are not in order and the text the class writes for it.
     */
    static Stream<Arguments> sortedKinds() {
        return Stream.of(
                Arguments.of(
                        FastutilInt2IntConcurrentSkipListMap.class,
                        "{\"2\":20,\"1\":10}",
                        "{\"1\":10,\"2\":20}"),
                Arguments.of(
                        FastutilInt2LongConcurrentSkipListMap.class,
                        "{\"2\":10000000000,\"1\":10}",
                        "{\"1\":10,\"2\":10000000000}"),
                Arguments.of(
                        FastutilInt2DoubleConcurrentSkipListMap.class,
                        "{\"2\":2.5,\"1\":1.5}",
                        "{\"1\":1.5,\"2\":2.5}"),
                Arguments.of(
                        FastutilInt2ObjectConcurrentSkipListMap.class,
                        "{\"2\":\"b\",\"1\":\"a\"}",
                        "{\"1\":\"a\",\"2\":\"b\"}"),
                Arguments.of(
                        FastutilLong2IntConcurrentSkipListMap.class,
                        "{\"10000000000\":10,\"2\":20}",
                        "{\"2\":20,\"10000000000\":10}"),
                Arguments.of(
                        FastutilLong2LongConcurrentSkipListMap.class,
                        "{\"10000000000\":10000000000,\"2\":20}",
                        "{\"2\":20,\"10000000000\":10000000000}"),
                Arguments.of(
                        FastutilLong2DoubleConcurrentSkipListMap.class,
                        "{\"10000000000\":1.5,\"2\":2.5}",
                        "{\"2\":2.5,\"10000000000\":1.5}"),
                Arguments.of(
                        FastutilLong2ObjectConcurrentSkipListMap.class,
                        "{\"10000000000\":\"a\",\"2\":\"b\"}",
                        "{\"2\":\"b\",\"10000000000\":\"a\"}"),
                Arguments.of(
                        FastutilIntConcurrentSkipListSet.class,
                        "[2,1]",
                        "[1,2]"),
                Arguments.of(
                        FastutilLongConcurrentSkipListSet.class,
                        "[10000000000,2]",
                        "[2,10000000000]"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void everyKindRoundTrips(Class<?> kind, String json) throws IOException {
        final Object read = mapper.readValue(json, kind);
        assertInstanceOf(kind, read);
        assertEquals(read, mapper.readValue(mapper.writeValueAsString(read), kind));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void everyKindIsReadWithItsEntries(Class<?> kind, String json) throws IOException {
        final Object read = mapper.readValue(json, kind);
        assertEquals(mapper.readTree(json).size(), mapper.readTree(mapper.writeValueAsString(read)).size());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("sortedKinds")
    void everySortedKindWritesItsKeysInAscendingOrder(Class<?> kind, String json, String ordered) throws IOException {
        assertEquals(ordered, mapper.writeValueAsString(mapper.readValue(json, kind)));
    }
}
