package org.j4work.collections.chm.fastutil.jackson2tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.json.JsonMapper;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
import org.j4work.collections.skiplist.fastutil.FastutilLong2DoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilLong2IntConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilLong2LongConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilLong2ObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.fastutil.FastutilIntConcurrentSkipListSet;
import org.j4work.collections.skiplist.fastutil.FastutilLongConcurrentSkipListSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Every public adapter class of the fastutil module (the eight primitive maps, the two primitive hash sets, the object
 * map, the object set, the two sorted sets and the eight sorted maps) is written and read by a plain Jackson 2 mapper,
 * with the same JSON as with Jackson 3: the adapters implement fastutil's interfaces, which extend the JDK's map and
 * set, so Jackson needs no module of ours for them. Jackson 2 has no fastutil module, so there is no second mapper. The
 * Jackson 2 line is the newest one that the build resolves for this module.
 */
class FastutilAdaptersJsonTest {

    private static final int NEWEST_MAJOR = 2;

    private static final int NEWEST_MINOR = 23;

    private static final List<JsonMapper> MAPPERS = List.of(JsonMapper.builder().build());

    /**
     * One row per map class: name, class, a key, and two values (as JSON text) that the key is given in turn.
     */
    static Stream<Arguments> mapKinds() {
        return Stream.of(
                Arguments.of("Int2Int", FastutilInt2IntConcurrentHashMap.class, "1", "10", "20"),
                Arguments.of("Int2Long", FastutilInt2LongConcurrentHashMap.class, "1", "10", "20"),
                Arguments.of("Int2Double", FastutilInt2DoubleConcurrentHashMap.class, "1", "1.5", "2.5"),
                Arguments.of("Int2Object", FastutilInt2ObjectConcurrentHashMap.class, "1", "\"a\"", "\"b\""),
                Arguments.of("Long2Int", FastutilLong2IntConcurrentHashMap.class, "1", "10", "20"),
                Arguments.of("Long2Long", FastutilLong2LongConcurrentHashMap.class, "1", "10", "20"),
                Arguments.of("Long2Double", FastutilLong2DoubleConcurrentHashMap.class, "1", "1.5", "2.5"),
                Arguments.of("Long2Object", FastutilLong2ObjectConcurrentHashMap.class, "1", "\"a\"", "\"b\""),
                Arguments.of("Int2IntSorted", FastutilInt2IntConcurrentSkipListMap.class, "1", "10", "20"),
                Arguments.of("Int2LongSorted", FastutilInt2LongConcurrentSkipListMap.class, "1", "10", "20"),
                Arguments.of("Int2DoubleSorted", FastutilInt2DoubleConcurrentSkipListMap.class, "1", "1.5", "2.5"),
                Arguments.of("Int2ObjectSorted", FastutilInt2ObjectConcurrentSkipListMap.class, "1", "\"a\"", "\"b\""),
                Arguments.of("Long2IntSorted", FastutilLong2IntConcurrentSkipListMap.class, "1", "10", "20"),
                Arguments.of("Long2LongSorted", FastutilLong2LongConcurrentSkipListMap.class, "1", "10", "20"),
                Arguments.of("Long2DoubleSorted", FastutilLong2DoubleConcurrentSkipListMap.class, "1", "1.5", "2.5"),
                Arguments.of("Long2ObjectSorted", FastutilLong2ObjectConcurrentSkipListMap.class, "1", "\"a\"",
                        "\"b\""),
                Arguments.of("Object2Object", FastutilObject2ObjectConcurrentHashMap.class, "k", "\"a\"", "\"b\""));
    }

    static Stream<Arguments> objectValuedMapKinds() {
        return mapKinds().filter(arguments -> arguments.get()[4].toString().startsWith("\""));
    }

    static Stream<Arguments> setKinds() {
        return Stream.of(
                Arguments.of("IntSet", FastutilIntConcurrentHashSet.class, "[1,2]"),
                Arguments.of("LongSet", FastutilLongConcurrentHashSet.class, "[1,2]"),
                Arguments.of("ObjectSet", FastutilObjectConcurrentHashSet.class, "[\"a\",\"b\"]"),
                Arguments.of("IntSortedSet", FastutilIntConcurrentSkipListSet.class, "[1,2]"),
                Arguments.of("LongSortedSet", FastutilLongConcurrentSkipListSet.class, "[1,2]"));
    }

    private static Map<?, ?> asMap(Object value) {
        return assertInstanceOf(Map.class, value);
    }

    private static Set<?> asSet(Object value) {
        return assertInstanceOf(Set.class, value);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("mapKinds")
    void aMapIsWrittenAsAnObjectAndReadBackEqual(String name, Class<?> kind, String key, String first,
            String second) throws IOException {
        final String json = "{\"" + key + "\":" + first + "}";
        final JsonMapper plain = MAPPERS.get(0);
        final Object read = plain.readValue(json, kind);
        assertInstanceOf(kind, read, name);
        assertEquals(1, asMap(read).size(), name);
        final String written = plain.writeValueAsString(read);
        assertEquals(plain.readTree(json), plain.readTree(written), name);
        for (final JsonMapper mapper : MAPPERS) {
            assertEquals(plain.readTree(written), mapper.readTree(mapper.writeValueAsString(read)), name);
            final Object readBack = mapper.readValue(written, kind);
            assertInstanceOf(kind, readBack, name);
            assertEquals(read, readBack, name);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("setKinds")
    void aSetIsWrittenAsAnArrayAndReadBackEqual(String name, Class<?> kind, String json) throws IOException {
        final JsonMapper plain = MAPPERS.get(0);
        final Object read = plain.readValue(json, kind);
        assertInstanceOf(kind, read, name);
        assertEquals(2, asSet(read).size(), name);
        for (final JsonMapper mapper : MAPPERS) {
            final String written = mapper.writeValueAsString(read);
            assertEquals(plain.readTree(json).size(), plain.readTree(written).size(), name);
            final Object readBack = mapper.readValue(written, kind);
            assertInstanceOf(kind, readBack, name);
            assertEquals(read, readBack, name);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("mapKinds")
    void aDuplicateKeyKeepsTheLastValue(String name, Class<?> kind, String key, String first, String second)
            throws IOException {
        for (final JsonMapper mapper : MAPPERS) {
            final Object read = mapper.readValue(
                    "{\"" + key + "\":" + first + ",\"" + key + "\":" + second + "}", kind);
            assertEquals(1, asMap(read).size(), name);
            assertEquals(mapper.readValue("{\"" + key + "\":" + second + "}", kind), read, name);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("objectValuedMapKinds")
    void aNullValueIsStored(String name, Class<?> kind, String key, String first, String second) throws IOException {
        for (final JsonMapper mapper : MAPPERS) {
            final Map<?, ?> read = asMap(mapper.readValue("{\"" + key + "\":null}", kind));
            assertEquals(1, read.size(), name);
            assertTrue(read.containsValue(null), name);
        }
    }

    @Test
    void fastutilsOwnMapsKeepTheLastValueOfADuplicateKeyWithAPlainMapper() throws IOException {
        final JsonMapper plain = MAPPERS.get(0);
        final Int2LongOpenHashMap read = plain.readValue("{\"1\":10,\"1\":20}", Int2LongOpenHashMap.class);
        assertEquals(1, read.size());
        assertEquals(20L, read.get(1));
    }

    @Test
    void fastutilsOwnObjectMapStoresANullValueWithAPlainMapper() throws IOException {
        final JsonMapper plain = MAPPERS.get(0);
        final Int2ObjectOpenHashMap<String> read =
                plain.readValue("{\"1\":null}", new TypeReference<Int2ObjectOpenHashMap<String>>() { });
        assertEquals(1, read.size());
        assertTrue(read.containsKey(1));
        assertNull(read.get(1));
    }

    @Test
    void theNewestLineOfJackson2IsOnTheClassPath() {
        final Version databind = com.fasterxml.jackson.databind.cfg.PackageVersion.VERSION;
        final Version core = com.fasterxml.jackson.core.json.PackageVersion.VERSION;
        assertEquals(NEWEST_MAJOR, databind.getMajorVersion(), databind.toString());
        assertEquals(NEWEST_MINOR, databind.getMinorVersion(), databind.toString());
        assertEquals(NEWEST_MAJOR, core.getMajorVersion(), core.toString());
        assertEquals(NEWEST_MINOR, core.getMinorVersion(), core.toString());
    }
}
