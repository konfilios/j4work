// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.jspecify.annotations.Nullable;

/**
 * What a {@link FastutilLongConcurrentSkipListSet} is replaced by when it is written to a stream, and what is read
 * back into the set: the serial form is the elements. The proxy builds an empty set, reads the elements into it and
 * returns that set in place of itself.
 */
class FastutilLongConcurrentSkipListSetSerialForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * The set being written; null in a proxy that is being read.
     */
    @Nullable
    private final transient FastutilLongConcurrentSkipListSet written;

    /**
     * The set built from the stream; null in a proxy that is being written.
     */
    @Nullable
    private transient FastutilLongConcurrentSkipListSet restored;

    FastutilLongConcurrentSkipListSetSerialForm(FastutilLongConcurrentSkipListSet written) {
        this.written = written;
    }

    /**
     * Writes the elements.
     *
     * @serialData each element as a boolean true and the element (long), in ascending order, and then a boolean false
     */
    private void writeObject(ObjectOutputStream stream) throws IOException {
        if (written == null) {
            throw new InvalidObjectException("a proxy that was read cannot be written");
        }
        stream.defaultWriteObject();
        written.writeSerialForm(stream);
    }

    private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
        final FastutilLongConcurrentSkipListSet set = new FastutilLongConcurrentSkipListSet();
        set.readSerialForm(stream);
        restored = set;
    }

    private Object readResolve() throws InvalidObjectException {
        if (restored == null) {
            throw new InvalidObjectException("no set was read");
        }
        return restored;
    }
}
