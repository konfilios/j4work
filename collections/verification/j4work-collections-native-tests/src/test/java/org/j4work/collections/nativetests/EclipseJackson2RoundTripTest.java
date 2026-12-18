package org.j4work.collections.nativetests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Reads every one of the ten Eclipse Collections adapter classes that the Jackson 2 module of the Eclipse adapters
 * covers from JSON, writes it back and reads it again, with a mapper that finds the module by discovery
 * ({@code findAndAddModules()}), on the JVM and as native code. The module and the jars of the library carry no
 * reachability metadata for it: a native image that finds the module and reads these classes proves that none is
 * needed. Object values are strings, so that the test needs no metadata of its own.
 */
class EclipseJackson2RoundTripTest {

    private final JsonMapper mapper = JsonMapper.builder().findAndAddModules().build();

    static Stream<Arguments> kinds() {
        return Stream.of(
                Arguments.of(EclipseIntIntConcurrentHashMap.class, "{\"1\":10,\"2\":20}"),
                Arguments.of(EclipseIntLongConcurrentHashMap.class, "{\"1\":10,\"2\":10000000000}"),
                Arguments.of(EclipseIntDoubleConcurrentHashMap.class, "{\"1\":1.5,\"2\":2.5}"),
                Arguments.of(EclipseIntObjectConcurrentHashMap.class, "{\"1\":\"a\",\"2\":\"b\"}"),
                Arguments.of(EclipseLongIntConcurrentHashMap.class, "{\"10000000000\":10,\"2\":20}"),
                Arguments.of(EclipseLongLongConcurrentHashMap.class, "{\"10000000000\":10000000000,\"2\":20}"),
                Arguments.of(EclipseLongDoubleConcurrentHashMap.class, "{\"10000000000\":1.5,\"2\":2.5}"),
                Arguments.of(EclipseLongObjectConcurrentHashMap.class, "{\"10000000000\":\"a\",\"2\":\"b\"}"),
                Arguments.of(EclipseIntConcurrentHashSet.class, "[1,2]"),
                Arguments.of(EclipseLongConcurrentHashSet.class, "[10000000000,2]"));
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
