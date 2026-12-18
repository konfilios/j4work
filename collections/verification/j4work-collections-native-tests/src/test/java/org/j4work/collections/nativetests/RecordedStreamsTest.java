package org.j4work.collections.nativetests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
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
import org.junit.jupiter.api.Test;

/**
 * Reads the streams recorded with release 1.0, which the {@code chm} module keeps as test resources (this module reads
 * them from there, it holds no copy), and checks the class and the content of what comes back. A stream written by an
 * earlier release separates reading from writing: a read that fails here while the round trip of
 * {@link SerializationRoundTripTest} passes is a failure of reading alone. It runs on the JVM and as native code.
 */
class RecordedStreamsTest {

    private static final String DIRECTORY = "/serial-streams/1.0/";
    private static final int ENTRY_COUNT = 3;
    private static final Map<String, Integer> CONTENT = Map.of("one", 1, "two", 2, "three", 3);
    private static final Set<String> KEYS = Set.of("one", "two", "three");

    @Test
    void theGenericCollectionsAreRead() throws IOException, ClassNotFoundException {
        assertEquals(ViewlessConcurrentHashMap.class, read("viewless-map").getClass());
        assertEquals(CONTENT, read("viewless-map"));
        assertEquals(ObjectConcurrentHashSet.class, read("object-set").getClass());
        assertEquals(KEYS, read("object-set"));
        assertEquals(TablePolicy.class, read("table-policy").getClass());
        assertEquals(KEYS, read("key-set-view-new"));
        assertEquals(KEYS, read("key-set-view-mapped-value"));
    }

    @Test
    void theViewsAreRead() throws IOException, ClassNotFoundException {
        assertEquals(Set.of(1, 2, 3), new HashSet<>((Collection<?>) read("values-view")));
        assertEquals(CONTENT.entrySet(), new HashSet<>((Collection<?>) read("entry-set-view")));
    }

    @Test
    void thePrimitiveMapsAreRead() throws IOException, ClassNotFoundException {
        final IntIntConcurrentHashMap intInt = (IntIntConcurrentHashMap) read("int-int-map");
        assertEquals(ENTRY_COUNT, intInt.size());
        assertEquals(20, intInt.getOrDefault(2, -1));
        final IntLongConcurrentHashMap intLong = (IntLongConcurrentHashMap) read("int-long-map");
        assertEquals(ENTRY_COUNT, intLong.size());
        assertEquals(20L, intLong.getOrDefault(2, -1L));
        final IntDoubleConcurrentHashMap intDouble = (IntDoubleConcurrentHashMap) read("int-double-map");
        assertEquals(ENTRY_COUNT, intDouble.size());
        assertEquals(20.5, intDouble.getOrDefault(2, -1.0));
        final IntObjectConcurrentHashMap<?> intObject = (IntObjectConcurrentHashMap<?>) read("int-object-map");
        assertEquals(ENTRY_COUNT, intObject.size());
        assertEquals("two", intObject.get(2));
        final LongIntConcurrentHashMap longInt = (LongIntConcurrentHashMap) read("long-int-map");
        assertEquals(ENTRY_COUNT, longInt.size());
        assertEquals(20, longInt.getOrDefault(2L, -1));
        final LongLongConcurrentHashMap longLong = (LongLongConcurrentHashMap) read("long-long-map");
        assertEquals(ENTRY_COUNT, longLong.size());
        assertEquals(20L, longLong.getOrDefault(2L, -1L));
        final LongDoubleConcurrentHashMap longDouble = (LongDoubleConcurrentHashMap) read("long-double-map");
        assertEquals(ENTRY_COUNT, longDouble.size());
        assertEquals(20.5, longDouble.getOrDefault(2L, -1.0));
        final LongObjectConcurrentHashMap<?> longObject = (LongObjectConcurrentHashMap<?>) read("long-object-map");
        assertEquals(ENTRY_COUNT, longObject.size());
        assertEquals("two", longObject.get(2L));
    }

    @Test
    void thePrimitiveSetsAreRead() throws IOException, ClassNotFoundException {
        final IntConcurrentHashSet intSet = (IntConcurrentHashSet) read("int-set");
        assertEquals(ENTRY_COUNT, intSet.size());
        assertTrue(intSet.contains(1) && intSet.contains(2) && intSet.contains(ENTRY_COUNT));
        final LongConcurrentHashSet longSet = (LongConcurrentHashSet) read("long-set");
        assertEquals(ENTRY_COUNT, longSet.size());
        assertTrue(longSet.contains(1L) && longSet.contains(2L) && longSet.contains((long) ENTRY_COUNT));
    }

    private static Object read(final String name) throws IOException, ClassNotFoundException {
        try (InputStream resource = RecordedStreamsTest.class.getResourceAsStream(DIRECTORY + name + ".hex")) {
            assertNotNull(resource, "the recorded stream " + name + " is not on the class path");
            final String digits = new String(resource.readAllBytes(), StandardCharsets.US_ASCII).replaceAll("\\s", "");
            try (ObjectInputStream in = new ObjectInputStream(
                    new ByteArrayInputStream(HexFormat.of().parseHex(digits)))) {
                return in.readObject();
            }
        }
    }
}
