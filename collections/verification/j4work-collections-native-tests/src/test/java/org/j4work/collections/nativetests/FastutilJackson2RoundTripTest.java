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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Reads every public adapter class of the fastutil module from JSON, writes it back and reads it again, with a plain
 * Jackson 2 mapper that has no module registered, on the JVM and as native code. The adapters implement fastutil's
 * interfaces, which extend the JDK's map and set, so Jackson reads and writes them as such. Object values are strings,
 * so that the test needs no metadata of its own.
 */
class FastutilJackson2RoundTripTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    static Stream<Arguments> kinds() {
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
}
