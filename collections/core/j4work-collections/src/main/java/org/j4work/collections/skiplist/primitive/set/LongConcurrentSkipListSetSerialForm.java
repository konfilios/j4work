// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.jspecify.annotations.Nullable;

/**
 * What a set of the class {@link LongConcurrentSkipListSet} is replaced by when it is written to a stream, and what is
 * read back into the set: the serial form is the elements in ascending order. The proxy builds a new set, fills it from
 * the stream and returns that set in place of itself.
 */
final class LongConcurrentSkipListSetSerialForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * The set being written; null in a proxy that is being read.
     */
    @Nullable
    private final transient LongConcurrentSkipListSet written;

    /**
     * The set built from the stream; null in a proxy that is being written.
     */
    @Nullable
    private transient LongConcurrentSkipListSet restored;

    LongConcurrentSkipListSetSerialForm(LongConcurrentSkipListSet written) {
        this.written = written;
    }

    /**
     * Writes the elements.
     *
     * @serialData each element as a boolean true and the element (long), in ascending order, and a boolean false
     */
    private void writeObject(ObjectOutputStream stream) throws IOException {
        if (written == null) {
            throw new InvalidObjectException("a proxy that was read cannot be written");
        }
        stream.defaultWriteObject();
        written.writeElements(stream);
    }

    private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
        final LongConcurrentSkipListSet set = new LongConcurrentSkipListSet();
        set.readElements(stream);
        restored = set;
    }

    private Object readResolve() throws InvalidObjectException {
        if (restored == null) {
            throw new InvalidObjectException("no set was read");
        }
        return restored;
    }
}
