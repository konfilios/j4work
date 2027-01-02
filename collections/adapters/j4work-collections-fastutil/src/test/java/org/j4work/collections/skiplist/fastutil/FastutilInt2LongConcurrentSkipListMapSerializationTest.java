// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.Int2LongRBTreeMap;
import it.unimi.dsi.fastutil.ints.Int2LongSortedMap;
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
import org.junit.jupiter.api.Test;

/**
 * The serial form of the int to long sorted map adapter and of its views: the entries, the bounds and the default
 * return value come back, a view that is read back is a live view of the map read with it, a subclass without a serial
 * form is refused on write, and a stream that holds the map's class itself is refused on read.
 */
class FastutilInt2LongConcurrentSkipListMapSerializationTest {

    private static final int SEEDS = 20;
    private static final int TEN = 10;
    private static final int ELEVEN = 11;
    private static final int TWENTY = 20;
    private static final long SEVEN = 7;
    private static final long OTHER_DEFAULT = -9;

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

    private static Int2LongSortedMap copyOf(Int2LongSortedMap map)
            throws IOException, ClassNotFoundException {
        return assertInstanceOf(Int2LongSortedMap.class, read(write(map)));
    }

    /**
     * The tree map that has been through a stream as well is the reference: a stream writes every not-a-number with the
     * same bits.
     */
    @Test
    void aMapComesBackWithItsEntriesAndItsDefaultReturnValue() throws Exception {
        for (int seed = 0; seed < SEEDS; seed++) {
            final Int2LongRBTreeMap reference = Int2LongSortedMapData.someEntries(new Random(seed));
            final FastutilInt2LongConcurrentSkipListMap map =
                    new FastutilInt2LongConcurrentSkipListMap(reference);
            map.defaultReturnValue(OTHER_DEFAULT);
            final Int2LongSortedMap restored = copyOf(map);
            assertEquals(FastutilInt2LongConcurrentSkipListMap.class, restored.getClass());
            assertEquals(Int2LongSortedMapData.contents(copyOf(reference)),
                    Int2LongSortedMapData.contents(restored));
            assertEquals(OTHER_DEFAULT, restored.defaultReturnValue());
        }
    }

    @Test
    void anEmptyMapComesBackEmptyAndCanBeWrittenTo() throws Exception {
        final Int2LongSortedMap restored = copyOf(new FastutilInt2LongConcurrentSkipListMap());
        assertTrue(restored.isEmpty());
        restored.put(TEN, SEVEN);
        assertEquals(SEVEN, restored.get(TEN));
    }

    @Test
    void aViewComesBackWithItsBoundsAndItsDefaultReturnValueAndStaysAView() throws Exception {
        final Int2LongSortedMap view =
                Int2LongSortedMapData.derivedMap(TEN, TWENTY).subMap(TEN, TWENTY);
        view.defaultReturnValue(OTHER_DEFAULT);
        final Int2LongSortedMap restored = copyOf(view);
        assertEquals(view, restored);
        assertEquals("{10}", restored.keySet().toString());
        assertEquals(OTHER_DEFAULT, restored.get(ELEVEN));
        assertThrows(IllegalArgumentException.class, () -> restored.put(TWENTY, SEVEN));
        restored.put(ELEVEN, SEVEN);
        assertEquals("{10, 11}", restored.keySet().toString());
        assertEquals("{10}", view.keySet().toString());
    }

    @Test
    void anEmptyViewAndAnUnboundedViewComeBack() throws Exception {
        final FastutilInt2LongConcurrentSkipListMap map =
                Int2LongSortedMapData.derivedMap(TEN, TWENTY, Integer.MAX_VALUE);
        assertTrue(copyOf(map.subMap(TEN, TEN)).isEmpty());
        final Int2LongSortedMap tail = copyOf(map.tailMap(ELEVEN));
        assertEquals(map.tailMap(ELEVEN), tail);
        assertTrue(tail.containsKey(Integer.MAX_VALUE));
    }

    @Test
    void aPlainSubclassAndAViewOfItAreRefusedOnWrite() {
        final PlainFastutilInt2LongSkipListMapSubclass subclass =
                new PlainFastutilInt2LongSkipListMapSubclass();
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
            out.writeUTF(FastutilInt2LongConcurrentSkipListMap.class.getName());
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
