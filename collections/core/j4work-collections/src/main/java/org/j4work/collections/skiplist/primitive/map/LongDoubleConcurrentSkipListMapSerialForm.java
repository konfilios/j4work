// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.jspecify.annotations.Nullable;

/**
 * What a map of the class {@link LongDoubleConcurrentSkipListMap} is replaced by when it is written to a stream, and
 * what is read back into the map: the serial form is the mappings in ascending order of the keys. The proxy builds a
 * new map, fills it from the stream and returns that map in place of itself.
 */
final class LongDoubleConcurrentSkipListMapSerialForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * The map being written; null in a proxy that is being read.
     */
    @Nullable
    private final transient LongDoubleConcurrentSkipListMap written;

    /**
     * The map built from the stream; null in a proxy that is being written.
     */
    @Nullable
    private transient LongDoubleConcurrentSkipListMap restored;

    LongDoubleConcurrentSkipListMapSerialForm(LongDoubleConcurrentSkipListMap written) {
        this.written = written;
    }

    /**
     * Writes the mappings.
     *
     * @serialData each mapping as a boolean true, the key (long) and the value (double), in ascending order of the
     *     keys, and a boolean false
     */
    private void writeObject(ObjectOutputStream stream) throws IOException {
        if (written == null) {
            throw new InvalidObjectException("a proxy that was read cannot be written");
        }
        stream.defaultWriteObject();
        written.writeEntries(stream);
    }

    private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
        final LongDoubleConcurrentSkipListMap map = new LongDoubleConcurrentSkipListMap();
        map.readEntries(stream);
        restored = map;
    }

    private Object readResolve() throws InvalidObjectException {
        if (restored == null) {
            throw new InvalidObjectException("no map was read");
        }
        return restored;
    }
}
