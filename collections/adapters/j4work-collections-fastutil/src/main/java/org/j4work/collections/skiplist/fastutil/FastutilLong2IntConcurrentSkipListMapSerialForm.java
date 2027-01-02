// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.jspecify.annotations.Nullable;

/**
 * What a {@link FastutilLong2IntConcurrentSkipListMap} is replaced by when it is written to a stream, and what is
 * read back into the map: the serial form is the default return value, then the entries. The proxy builds an empty
 * map, gives it the default return value, reads the entries into it and returns that map in place of itself.
 */
class FastutilLong2IntConcurrentSkipListMapSerialForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * The map being written; null in a proxy that is being read.
     */
    @Nullable
    private final transient FastutilLong2IntConcurrentSkipListMap written;

    /**
     * The map built from the stream; null in a proxy that is being written.
     */
    @Nullable
    private transient FastutilLong2IntConcurrentSkipListMap restored;

    FastutilLong2IntConcurrentSkipListMapSerialForm(FastutilLong2IntConcurrentSkipListMap written) {
        this.written = written;
    }

    /**
     * Writes the default return value and the entries.
     *
     * @serialData the default return value (int), then each entry as a boolean true, the key (long) and the value
     *     (int), in ascending order of the keys, and then a boolean false
     */
    private void writeObject(ObjectOutputStream stream) throws IOException {
        if (written == null) {
            throw new InvalidObjectException("a proxy that was read cannot be written");
        }
        stream.defaultWriteObject();
        stream.writeInt(written.defaultReturnValue());
        written.writeSerialForm(stream);
    }

    private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
        final FastutilLong2IntConcurrentSkipListMap map = new FastutilLong2IntConcurrentSkipListMap();
        map.defaultReturnValue(stream.readInt());
        map.readSerialForm(stream);
        restored = map;
    }

    private Object readResolve() throws InvalidObjectException {
        if (restored == null) {
            throw new InvalidObjectException("no map was read");
        }
        return restored;
    }
}
