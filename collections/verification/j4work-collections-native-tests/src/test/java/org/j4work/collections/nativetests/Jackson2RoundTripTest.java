package org.j4work.collections.nativetests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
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
import org.j4work.collections.primitive.map.IntDoubleMap;
import org.j4work.collections.primitive.map.IntIntMap;
import org.j4work.collections.primitive.map.IntLongMap;
import org.j4work.collections.primitive.map.IntObjectMap;
import org.j4work.collections.primitive.map.LongDoubleMap;
import org.j4work.collections.primitive.map.LongIntMap;
import org.j4work.collections.primitive.map.LongLongMap;
import org.j4work.collections.primitive.map.LongObjectMap;
import org.j4work.collections.primitive.map.SortedIntDoubleMap;
import org.j4work.collections.primitive.map.SortedIntIntMap;
import org.j4work.collections.primitive.map.SortedIntLongMap;
import org.j4work.collections.primitive.map.SortedIntObjectMap;
import org.j4work.collections.primitive.map.SortedLongDoubleMap;
import org.j4work.collections.primitive.map.SortedLongIntMap;
import org.j4work.collections.primitive.map.SortedLongLongMap;
import org.j4work.collections.primitive.map.SortedLongObjectMap;
import org.j4work.collections.primitive.set.IntSet;
import org.j4work.collections.primitive.set.LongSet;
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

/**
 * Writes every kind that the Jackson 2 module covers (eight maps and two sets) as JSON and reads it back, with a
 * mapper that finds the module by discovery, on the JVM and as native code, once for the concurrent hash classes and
 * once for the skip list classes of the same ten kinds. The module and the jars of the library carry no reachability
 * metadata for it: a native image that finds the module and reads these classes proves that none is needed. The one
 * class of the application that is used as a value, {@link JacksonValue}, has its metadata in this module's test
 * resources.
 */
class Jackson2RoundTripTest {

    private static final long BEYOND_INT = 10_000_000_000L;

    private final JsonMapper mapper = JsonMapper.builder().findAndAddModules().build();

    @Test
    void anIntIntMapRoundTrips() throws IOException {
        final IntIntMap map = new IntIntConcurrentHashMap();
        map.put(1, 10);
        map.put(2, 20);
        assertEquals(map, mapper.readValue(mapper.writeValueAsString(map), IntIntMap.class));
    }

    @Test
    void anIntLongMapRoundTrips() throws IOException {
        final IntLongMap map = new IntLongConcurrentHashMap();
        map.put(1, 10L);
        map.put(2, BEYOND_INT);
        assertEquals(map, mapper.readValue(mapper.writeValueAsString(map), IntLongMap.class));
    }

    @Test
    void anIntDoubleMapRoundTrips() throws IOException {
        final IntDoubleMap map = new IntDoubleConcurrentHashMap();
        map.put(1, 1.5);
        map.put(2, Double.POSITIVE_INFINITY);
        assertEquals(map, mapper.readValue(mapper.writeValueAsString(map), IntDoubleMap.class));
    }

    @Test
    void aLongIntMapRoundTrips() throws IOException {
        final LongIntMap map = new LongIntConcurrentHashMap();
        map.put(BEYOND_INT, 1);
        map.put(2L, 2);
        assertEquals(map, mapper.readValue(mapper.writeValueAsString(map), LongIntMap.class));
    }

    @Test
    void aLongLongMapRoundTrips() throws IOException {
        final LongLongMap map = new LongLongConcurrentHashMap();
        map.put(BEYOND_INT, BEYOND_INT);
        map.put(2L, 20L);
        assertEquals(map, mapper.readValue(mapper.writeValueAsString(map), LongLongMap.class));
    }

    @Test
    void aLongDoubleMapRoundTrips() throws IOException {
        final LongDoubleMap map = new LongDoubleConcurrentHashMap();
        map.put(BEYOND_INT, 1.5);
        map.put(2L, -0.25);
        assertEquals(map, mapper.readValue(mapper.writeValueAsString(map), LongDoubleMap.class));
    }

    @Test
    void anIntObjectMapOfRecordsRoundTrips() throws IOException {
        final IntObjectMap<JacksonValue> map = new IntObjectConcurrentHashMap<>();
        map.put(1, new JacksonValue("one", 10));
        map.put(2, new JacksonValue("two", 20));
        final JavaType type = mapper.getTypeFactory().constructParametricType(IntObjectMap.class, JacksonValue.class);
        final IntObjectMap<JacksonValue> read = mapper.readValue(mapper.writeValueAsString(map), type);
        assertInstanceOf(IntObjectConcurrentHashMap.class, read);
        assertEquals(map, read);
    }

    @Test
    void aLongObjectMapOfRecordsRoundTrips() throws IOException {
        final LongObjectMap<JacksonValue> map = new LongObjectConcurrentHashMap<>();
        map.put(BEYOND_INT, new JacksonValue("one", 10));
        map.put(2L, new JacksonValue("two", 20));
        final JavaType type = mapper.getTypeFactory().constructParametricType(LongObjectMap.class, JacksonValue.class);
        final LongObjectMap<JacksonValue> read = mapper.readValue(mapper.writeValueAsString(map), type);
        assertInstanceOf(LongObjectConcurrentHashMap.class, read);
        assertEquals(map, read);
    }

    @Test
    void anIntSetRoundTrips() throws IOException {
        final IntSet set = new IntConcurrentHashSet();
        set.add(1);
        set.add(2);
        assertEquals(set, mapper.readValue(mapper.writeValueAsString(set), IntSet.class));
    }

    @Test
    void aLongSetRoundTrips() throws IOException {
        final LongSet set = new LongConcurrentHashSet();
        set.add(BEYOND_INT);
        set.add(2L);
        assertEquals(set, mapper.readValue(mapper.writeValueAsString(set), LongSet.class));
    }

    @Test
    void aIntIntSkipListMapRoundTripsInAscendingKeyOrder() throws IOException {
        final SortedIntIntMap map = new IntIntConcurrentSkipListMap();
        map.put(2, 20);
        map.put(1, 10);
        final SortedIntIntMap read = mapper.readValue(mapper.writeValueAsString(map), SortedIntIntMap.class);
        assertInstanceOf(IntIntConcurrentSkipListMap.class, read);
        assertEquals(map, read);
    }

    @Test
    void aIntLongSkipListMapRoundTripsInAscendingKeyOrder() throws IOException {
        final SortedIntLongMap map = new IntLongConcurrentSkipListMap();
        map.put(2, BEYOND_INT);
        map.put(1, 10L);
        final SortedIntLongMap read = mapper.readValue(mapper.writeValueAsString(map), SortedIntLongMap.class);
        assertInstanceOf(IntLongConcurrentSkipListMap.class, read);
        assertEquals(map, read);
    }

    @Test
    void aIntDoubleSkipListMapRoundTripsInAscendingKeyOrder() throws IOException {
        final SortedIntDoubleMap map = new IntDoubleConcurrentSkipListMap();
        map.put(2, Double.POSITIVE_INFINITY);
        map.put(1, 1.5);
        final SortedIntDoubleMap read = mapper.readValue(mapper.writeValueAsString(map), SortedIntDoubleMap.class);
        assertInstanceOf(IntDoubleConcurrentSkipListMap.class, read);
        assertEquals(map, read);
    }

    @Test
    void aLongIntSkipListMapRoundTripsInAscendingKeyOrder() throws IOException {
        final SortedLongIntMap map = new LongIntConcurrentSkipListMap();
        map.put(2L, 2);
        map.put(BEYOND_INT, 1);
        final SortedLongIntMap read = mapper.readValue(mapper.writeValueAsString(map), SortedLongIntMap.class);
        assertInstanceOf(LongIntConcurrentSkipListMap.class, read);
        assertEquals(map, read);
    }

    @Test
    void aLongLongSkipListMapRoundTripsInAscendingKeyOrder() throws IOException {
        final SortedLongLongMap map = new LongLongConcurrentSkipListMap();
        map.put(2L, 20L);
        map.put(BEYOND_INT, BEYOND_INT);
        final SortedLongLongMap read = mapper.readValue(mapper.writeValueAsString(map), SortedLongLongMap.class);
        assertInstanceOf(LongLongConcurrentSkipListMap.class, read);
        assertEquals(map, read);
    }

    @Test
    void aLongDoubleSkipListMapRoundTripsInAscendingKeyOrder() throws IOException {
        final SortedLongDoubleMap map = new LongDoubleConcurrentSkipListMap();
        map.put(2L, -0.25);
        map.put(BEYOND_INT, 1.5);
        final SortedLongDoubleMap read = mapper.readValue(mapper.writeValueAsString(map), SortedLongDoubleMap.class);
        assertInstanceOf(LongDoubleConcurrentSkipListMap.class, read);
        assertEquals(map, read);
    }

    @Test
    void aIntObjectSkipListMapOfRecordsRoundTrips() throws IOException {
        final SortedIntObjectMap<JacksonValue> map = new IntObjectConcurrentSkipListMap<>();
        map.put(2, new JacksonValue("two", 20));
        map.put(1, new JacksonValue("one", 10));
        final JavaType type =
                mapper.getTypeFactory().constructParametricType(SortedIntObjectMap.class, JacksonValue.class);
        final SortedIntObjectMap<JacksonValue> read = mapper.readValue(mapper.writeValueAsString(map), type);
        assertInstanceOf(IntObjectConcurrentSkipListMap.class, read);
        assertEquals(map, read);
    }

    @Test
    void aLongObjectSkipListMapOfRecordsRoundTrips() throws IOException {
        final SortedLongObjectMap<JacksonValue> map = new LongObjectConcurrentSkipListMap<>();
        map.put(2L, new JacksonValue("two", 20));
        map.put(BEYOND_INT, new JacksonValue("one", 10));
        final JavaType type =
                mapper.getTypeFactory().constructParametricType(SortedLongObjectMap.class, JacksonValue.class);
        final SortedLongObjectMap<JacksonValue> read = mapper.readValue(mapper.writeValueAsString(map), type);
        assertInstanceOf(LongObjectConcurrentSkipListMap.class, read);
        assertEquals(map, read);
    }

    @Test
    void aIntSkipListSetRoundTripsInAscendingOrder() throws IOException {
        final SortedIntSet set = new IntConcurrentSkipListSet();
        set.add(2);
        set.add(1);
        final SortedIntSet read = mapper.readValue(mapper.writeValueAsString(set), SortedIntSet.class);
        assertInstanceOf(IntConcurrentSkipListSet.class, read);
        assertEquals(set, read);
    }

    @Test
    void aLongSkipListSetRoundTripsInAscendingOrder() throws IOException {
        final SortedLongSet set = new LongConcurrentSkipListSet();
        set.add(2L);
        set.add(BEYOND_INT);
        final SortedLongSet read = mapper.readValue(mapper.writeValueAsString(set), SortedLongSet.class);
        assertInstanceOf(LongConcurrentSkipListSet.class, read);
        assertEquals(set, read);
    }
}
