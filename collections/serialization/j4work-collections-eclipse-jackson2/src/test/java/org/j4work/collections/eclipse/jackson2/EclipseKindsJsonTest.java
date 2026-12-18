package org.j4work.collections.eclipse.jackson2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.util.HashSet;
import java.util.Set;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;

/**
 * The behaviour that all ten adapter classes share, read from the same description of each: its class, a JSON text of
 * two entries, whether its keys or elements are {@code long}, and a value that its value type cannot hold (an empty
 * text for a kind without such a value).
 */
class EclipseKindsJsonTest {

    private static final String BEYOND_INT = "3000000000";

    private static final String BEYOND_LONG = "9223372036854775808";

    private final JsonMapper mapper = JsonMapper.builder().addModule(new J4workCollectionsEclipseModule()).build();

    record Holder<T>(@JsonInclude(JsonInclude.Include.NON_EMPTY) T collection) {
    }

    record Tagged<T>(@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "@type") T collection) {
    }

    /**
     * One row per class: name, class, JSON of two entries, whether the keys are {@code long}, and a value that does
     * not fit the value type ("" for a kind without such a value).
     */
    static Stream<Arguments> kinds() {
        return Stream.of(
                Arguments.of("IntIntMap", EclipseIntIntConcurrentHashMap.class, "{\"1\":10,\"2\":20}", false,
                        "2147483648"),
                Arguments.of("IntLongMap", EclipseIntLongConcurrentHashMap.class, "{\"1\":10,\"2\":20}", false,
                        BEYOND_LONG),
                Arguments.of("IntDoubleMap", EclipseIntDoubleConcurrentHashMap.class, "{\"1\":1.5,\"2\":2.5}", false,
                        "\"x\""),
                Arguments.of("IntObjectMap", EclipseIntObjectConcurrentHashMap.class, "{\"1\":\"a\",\"2\":\"b\"}",
                        false, ""),
                Arguments.of("LongIntMap", EclipseLongIntConcurrentHashMap.class, "{\"1\":10,\"2\":20}", true,
                        "2147483648"),
                Arguments.of("LongLongMap", EclipseLongLongConcurrentHashMap.class, "{\"1\":10,\"2\":20}", true,
                        BEYOND_LONG),
                Arguments.of("LongDoubleMap", EclipseLongDoubleConcurrentHashMap.class, "{\"1\":1.5,\"2\":2.5}", true,
                        "\"x\""),
                Arguments.of("LongObjectMap", EclipseLongObjectConcurrentHashMap.class, "{\"1\":\"a\",\"2\":\"b\"}",
                        true, ""),
                Arguments.of("IntSet", EclipseIntConcurrentHashSet.class, "[1,2]", false, ""),
                Arguments.of("LongSet", EclipseLongConcurrentHashSet.class, "[1,2]", true, ""));
    }

    static Stream<Arguments> mapKinds() {
        return kinds().filter(arguments -> arguments.get()[2].toString().startsWith("{"));
    }

    static Stream<Arguments> setKinds() {
        return kinds().filter(arguments -> arguments.get()[2].toString().startsWith("["));
    }

    static Stream<Arguments> kindsWithPrimitiveValues() {
        return mapKinds().filter(arguments -> !arguments.get()[4].toString().isEmpty());
    }

    private JavaType holderOf(Class<?> kind) {
        return mapper.getTypeFactory().constructParametricType(Holder.class, kind);
    }

    private JavaType taggedOf(Class<?> kind) {
        return mapper.getTypeFactory().constructParametricType(Tagged.class, kind);
    }

    /**
     * The content of a JSON text without its order: the entries of an object as a tree and the elements of an array
     * as a set, so that two texts of the same hash collection compare equal.
     */
    private Object sameContentAs(String json) throws IOException {
        if (json.startsWith("[")) {
            return new HashSet<>(mapper.readValue(json, Set.class));
        }
        return mapper.readTree(json);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void theClassIsReadAndRoundTrips(
            String name, Class<?> kind, String json, boolean longKey, String unfitting) throws IOException {
        final Object read = mapper.readValue(json, kind);
        assertInstanceOf(kind, read, name);
        final String written = mapper.writeValueAsString(read);
        assertEquals(sameContentAs(json), sameContentAs(written), name);
        assertEquals(read, mapper.readValue(written, kind), name);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void aSmallCollectionIsWrittenAsExactJson(
            String name, Class<?> kind, String json, boolean longKey, String unfitting) throws IOException {
        final String single = json.startsWith("{") ? json.substring(0, json.indexOf(',')) + "}" : "[1]";
        assertEquals(single, mapper.writeValueAsString(mapper.readValue(single, kind)), name);
        final String empty = json.startsWith("{") ? "{}" : "[]";
        assertEquals(empty, mapper.writeValueAsString(mapper.readValue(empty, kind)), name);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void theCollectionIsAFieldOfARecord(
            String name, Class<?> kind, String json, boolean longKey, String unfitting) throws IOException {
        final Object collection = mapper.readValue(json, kind);
        final String written = mapper.writerFor(holderOf(kind)).writeValueAsString(new Holder<>(collection));
        assertEquals(mapper.readTree("{\"collection\":" + json + "}"), mapper.readTree(written), name);
        final Holder<?> back = mapper.readValue(written, holderOf(kind));
        assertEquals(collection, back.collection(), name);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void anEmptyCollectionIsLeftOutByNonEmpty(
            String name, Class<?> kind, String json, boolean longKey, String unfitting) throws IOException {
        final Object empty = mapper.readValue(json.startsWith("{") ? "{}" : "[]", kind);
        assertEquals("{}", mapper.writerFor(holderOf(kind)).writeValueAsString(new Holder<>(empty)), name);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void aTypeIdOnTheFieldRoundTrips(
            String name, Class<?> kind, String json, boolean longKey, String unfitting) throws IOException {
        final Object collection = mapper.readValue(json, kind);
        final String written = mapper.writerFor(taggedOf(kind)).writeValueAsString(new Tagged<>(collection));
        final JsonNode tree = mapper.readTree(written);
        final JsonNode typeId =
                json.startsWith("{") ? tree.get("collection").get("@type") : tree.get("collection").get(0);
        assertEquals(kind.getSimpleName(), typeId.asText(), name);
        final Tagged<?> back = mapper.readValue(written, taggedOf(kind));
        assertEquals(collection, back.collection(), name);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void anExistingCollectionIsUpdated(
            String name, Class<?> kind, String json, boolean longKey, String unfitting) throws IOException {
        final Object existing = mapper.readValue(json, kind);
        final String addition = json.startsWith("{") ? json.replace("\"1\"", "\"7\"").replace("\"2\"", "\"8\"")
                : "[7,8]";
        final Object result = mapper.readerForUpdating(existing).readValue(addition);
        assertEquals(existing, result);
        assertEquals(4, mapper.readTree(mapper.writeValueAsString(existing)).size(), name);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("mapKinds")
    void aDuplicateKeyKeepsTheLastValue(
            String name, Class<?> kind, String json, boolean longKey, String unfitting) throws IOException {
        final String first = json.substring(1, json.indexOf(','));
        final String secondValue = json.substring(json.lastIndexOf(':') + 1, json.length() - 1);
        final String expected = "{\"1\":" + secondValue + "}";
        for (final String duplicate : new String[] {
            "{" + first + ",\"1\":" + secondValue + "}", "{" + first + ",\"01\":" + secondValue + "}"}) {
            assertEquals(expected, mapper.writeValueAsString(mapper.readValue(duplicate, kind)), duplicate);
        }
        final Object updated = mapper.readerForUpdating(mapper.readValue("{" + first + "}", kind))
                .readValue("{\"1\":" + secondValue + "}");
        assertEquals(expected, mapper.writeValueAsString(updated), name);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void aSetAcceptsARepeatedElement(
            String name, Class<?> kind, String json, boolean longKey, String unfitting) throws IOException {
        if (json.startsWith("[")) {
            assertEquals(2, mapper.readTree(mapper.writeValueAsString(mapper.readValue("[1,2,1]", kind))).size());
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("mapKinds")
    void aKeyThatIsNotANumberIsRefused(
            String name, Class<?> kind, String json, boolean longKey, String unfitting) throws IOException {
        final String value = json.substring(json.indexOf(':') + 1, json.indexOf(','));
        for (final String key : new String[] {"x", "", "1.5"}) {
            final String bad = "{\"" + key + "\":" + value + "}";
            assertThrows(IOException.class, () -> mapper.readValue(bad, kind), bad);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void aKeyBeyondIntIsRefusedByAnIntKeyAndAcceptedByALongKey(
            String name, Class<?> kind, String json, boolean longKey, String unfitting) throws IOException {
        final String beyond = json.startsWith("{")
                ? json.replace("\"1\"", "\"" + BEYOND_INT + "\"")
                : json.replace("1", BEYOND_INT);
        if (longKey) {
            assertTrue(mapper.writeValueAsString(mapper.readValue(beyond, kind)).contains(BEYOND_INT), name);
        } else {
            assertThrows(IOException.class, () -> mapper.readValue(beyond, kind), name);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void theWrongTokenIsRefused(
            String name, Class<?> kind, String json, boolean longKey, String unfitting) throws IOException {
        final String wrong = json.startsWith("{") ? "[1]" : "{\"1\":1}";
        for (final String text : new String[] {wrong, "5", "\"a\""}) {
            assertThrows(IOException.class, () -> mapper.readValue(text, kind), text);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kindsWithPrimitiveValues")
    void aValueOutOfRangeIsRefused(
            String name, Class<?> kind, String json, boolean longKey, String unfitting) throws IOException {
        final String text = "{\"1\":" + unfitting + "}";
        assertThrows(IOException.class, () -> mapper.readValue(text, kind), text);
    }

    @Test
    void doubleValuesRoundTripNotANumberAndTheInfinities() throws IOException {
        final String json = "{\"1\":\"NaN\",\"2\":\"Infinity\",\"3\":\"-Infinity\"}";
        final EclipseIntDoubleConcurrentHashMap intKeyed =
                mapper.readValue(json, EclipseIntDoubleConcurrentHashMap.class);
        assertTrue(Double.isNaN(intKeyed.get(1)));
        assertEquals(Double.POSITIVE_INFINITY, intKeyed.get(2));
        assertEquals(Double.NEGATIVE_INFINITY, intKeyed.get(3));
        assertEquals(mapper.readTree(json), mapper.readTree(mapper.writeValueAsString(intKeyed)));
        final EclipseLongDoubleConcurrentHashMap longKeyed =
                mapper.readValue(json, EclipseLongDoubleConcurrentHashMap.class);
        assertTrue(Double.isNaN(longKeyed.get(1L)));
        assertEquals(Double.POSITIVE_INFINITY, longKeyed.get(2L));
        assertEquals(Double.NEGATIVE_INFINITY, longKeyed.get(3L));
        assertEquals(mapper.readTree(json), mapper.readTree(mapper.writeValueAsString(longKeyed)));
    }
}
