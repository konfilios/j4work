// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.LongSortedSet;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamConstants;
import org.junit.jupiter.api.Test;

/**
 * The serial form of the long sorted set adapter and of its views: the elements and the bounds come back, a view
 * that is read back is a live view of the set read with it, a subclass without a serial form is refused on write, and
 * a stream that holds the set's class itself is refused on read.
 */
class FastutilLongConcurrentSkipListSetSerializationTest {

    private static final long[] ELEMENTS = {Long.MIN_VALUE, -7, 3, 10, 15, 20, Long.MAX_VALUE};
    private static final long TEN = 10;
    private static final long TWENTY = 20;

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

    private static LongSortedSet copyOf(LongSortedSet set) throws IOException, ClassNotFoundException {
        return assertInstanceOf(LongSortedSet.class, read(write(set)));
    }

    @Test
    void aSetComesBackWithItsElements() throws Exception {
        final FastutilLongConcurrentSkipListSet set = new FastutilLongConcurrentSkipListSet(ELEMENTS);
        final LongSortedSet restored = copyOf(set);
        assertEquals(FastutilLongConcurrentSkipListSet.class, restored.getClass());
        assertEquals(LongSortedSetData.contents(set), LongSortedSetData.contents(restored));
        assertTrue(restored.add((long) 4));
        assertEquals(restored, copyOf(restored));
        assertEquals(ELEMENTS.length, set.size());
    }

    @Test
    void anEmptySetComesBackEmpty() throws Exception {
        final LongSortedSet restored = copyOf(new FastutilLongConcurrentSkipListSet());
        assertTrue(restored.isEmpty());
    }

    @Test
    void aViewComesBackWithItsBoundsAndStaysAView() throws Exception {
        final LongSortedSet view = new FastutilLongConcurrentSkipListSet(ELEMENTS).subSet(TEN, TWENTY);
        final LongSortedSet restored = copyOf(view);
        assertEquals("{10, 15}", restored.toString());
        assertThrows(IllegalArgumentException.class, () -> restored.add(TWENTY));
        assertTrue(restored.add((long) 11));
        assertEquals("{10, 11, 15}", restored.toString());
        assertEquals("{10, 15}", view.toString());
    }

    @Test
    void anEmptyViewAndAnUnboundedViewComeBack() throws Exception {
        final FastutilLongConcurrentSkipListSet set = new FastutilLongConcurrentSkipListSet(ELEMENTS);
        assertTrue(copyOf(set.subSet(TEN, TEN)).isEmpty());
        final LongSortedSet tail = copyOf(set.tailSet(TEN));
        assertEquals(set.tailSet(TEN), tail);
        assertTrue(tail.contains(Long.MAX_VALUE));
    }

    @Test
    void aPlainSubclassAndAViewOfItAreRefusedOnWrite() {
        final PlainFastutilLongSkipListSetSubclass subclass = new PlainFastutilLongSkipListSetSubclass();
        subclass.add(TEN);
        assertThrows(NotSerializableException.class, () -> write(subclass));
        assertThrows(NotSerializableException.class, () -> write(subclass.headSet(TWENTY)));
    }

    @Test
    void aStreamThatHoldsTheSetItselfIsRefused() throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeShort(ObjectStreamConstants.STREAM_MAGIC);
            out.writeShort(ObjectStreamConstants.STREAM_VERSION);
            out.writeByte(ObjectStreamConstants.TC_OBJECT);
            out.writeByte(ObjectStreamConstants.TC_CLASSDESC);
            out.writeUTF(FastutilLongConcurrentSkipListSet.class.getName());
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
