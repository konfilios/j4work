// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.Long2ObjectRBTreeMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectSortedMap;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamConstants;
import java.util.Random;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The serial form of the long to object sorted map adapter and of its views: the entries, null values among them,
 * the bounds and the default return value come back, a view that is read back is a live view of the map read with it, a
 * subclass without a serial form is refused on write, and a stream that holds the map's class itself is refused on
 * read.
 */
class FastutilLong2ObjectConcurrentSkipListMapSerializationTest {

    private static final int SEEDS = 20;
    private static final long TEN = 10;
    private static final long ELEVEN = 11;
    private static final long TWENTY = 20;
    private static final String SEVEN = "seven";
    private static final String OTHER_DEFAULT = "the default";

    private static byte[] write(Object value) throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(value);
        }
        return bytes.toByteArray();
    }

    private static Object read(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return in.readObject();
        }
    }

    private static Long2ObjectSortedMap<@Nullable String> copyOf(Long2ObjectSortedMap<@Nullable String> map)
            throws IOException, ClassNotFoundException {
        return asSortedMap(read(write(map)));
    }

    /**
     * What was read, as a map with the value type it was written with; the type system cannot express it.
     */
    private static Long2ObjectSortedMap<@Nullable String> asSortedMap(Object restored) {
        assertInstanceOf(Long2ObjectSortedMap.class, restored);
        // the stream holds the values of the map that was written
        @SuppressWarnings("unchecked") final Long2ObjectSortedMap<@Nullable String> map =
                (Long2ObjectSortedMap<@Nullable String>) restored;
        return map;
    }

    @Test
    void aMapComesBackWithItsEntriesAndItsDefaultReturnValue() throws Exception {
        for (int seed = 0; seed < SEEDS; seed++) {
            final Long2ObjectRBTreeMap<@Nullable String> reference =
                    Long2ObjectSortedMapData.someEntries(new Random(seed));
            final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map =
                    new FastutilLong2ObjectConcurrentSkipListMap<>(reference);
            map.defaultReturnValue(OTHER_DEFAULT);
            final Long2ObjectSortedMap<@Nullable String> restored = copyOf(map);
            assertEquals(FastutilLong2ObjectConcurrentSkipListMap.class, restored.getClass());
            assertEquals(Long2ObjectSortedMapData.contents(reference),
                    Long2ObjectSortedMapData.contents(restored));
            assertEquals(OTHER_DEFAULT, restored.defaultReturnValue());
        }
    }

    @Test
    void anEmptyMapComesBackEmptyAndCanBeWrittenTo() throws Exception {
        final Long2ObjectSortedMap<@Nullable String> restored =
                copyOf(new FastutilLong2ObjectConcurrentSkipListMap<@Nullable String>());
        assertTrue(restored.isEmpty());
        restored.put(TEN, SEVEN);
        assertEquals(SEVEN, restored.get(TEN));
    }

    @Test
    void aViewComesBackWithItsBoundsAndItsDefaultReturnValueAndStaysAView() throws Exception {
        final Long2ObjectSortedMap<@Nullable String> view =
                Long2ObjectSortedMapData.derivedMap(TEN, TWENTY).subMap(TEN, TWENTY);
        view.defaultReturnValue(OTHER_DEFAULT);
        final Long2ObjectSortedMap<@Nullable String> restored = copyOf(view);
        assertEquals(view, restored);
        assertEquals("{10}", restored.keySet().toString());
        assertEquals(OTHER_DEFAULT, restored.get(ELEVEN));
        assertThrows(IllegalArgumentException.class, () -> restored.put(TWENTY, SEVEN));
        restored.put(ELEVEN, SEVEN);
        assertEquals("{10, 11}", restored.keySet().toString());
        assertEquals("{10}", view.keySet().toString());
    }

    @Test
    void nullValuesAndANullDefaultReturnValueComeBack() throws Exception {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map =
                Long2ObjectSortedMapData.derivedMap(TEN, TWENTY);
        map.put(ELEVEN, null);
        final Long2ObjectSortedMap<@Nullable String> restored = copyOf(map);
        assertEquals(map, restored);
        assertTrue(restored.containsKey(ELEVEN));
        assertNull(restored.get(ELEVEN));
        assertNull(restored.defaultReturnValue());
    }

    @Test
    void anEmptyViewAndAnUnboundedViewComeBack() throws Exception {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map =
                Long2ObjectSortedMapData.derivedMap(TEN, TWENTY, Long.MAX_VALUE);
        assertTrue(copyOf(map.subMap(TEN, TEN)).isEmpty());
        final Long2ObjectSortedMap<@Nullable String> tail = copyOf(map.tailMap(ELEVEN));
        assertEquals(map.tailMap(ELEVEN), tail);
        assertTrue(tail.containsKey(Long.MAX_VALUE));
    }

    @Test
    void aPlainSubclassAndAViewOfItAreRefusedOnWrite() {
        final PlainFastutilLong2ObjectSkipListMapSubclass<@Nullable String> subclass =
                new PlainFastutilLong2ObjectSkipListMapSubclass<>();
        subclass.put(TEN, SEVEN);
        assertThrows(NotSerializableException.class, () -> write(subclass));
        assertThrows(NotSerializableException.class, () -> write(subclass.headMap(TWENTY)));
    }

    @Test
    void aStreamThatHoldsTheMapItselfIsRefused() throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeShort(ObjectStreamConstants.STREAM_MAGIC);
            out.writeShort(ObjectStreamConstants.STREAM_VERSION);
            out.writeByte(ObjectStreamConstants.TC_OBJECT);
            out.writeByte(ObjectStreamConstants.TC_CLASSDESC);
            out.writeUTF(FastutilLong2ObjectConcurrentSkipListMap.class.getName());
            out.writeLong(1L);
            out.writeByte(ObjectStreamConstants.SC_SERIALIZABLE | ObjectStreamConstants.SC_WRITE_METHOD);
            out.writeShort(0);
            out.writeByte(ObjectStreamConstants.TC_ENDBLOCKDATA);
            out.writeByte(ObjectStreamConstants.TC_NULL);
            out.writeByte(ObjectStreamConstants.TC_ENDBLOCKDATA);
        }
        assertThrows(InvalidObjectException.class, () -> read(bytes.toByteArray()));
    }
}
