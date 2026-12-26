package org.j4work.collections.skiplist.primitive.extension;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.jspecify.annotations.Nullable;

/**
 * The serial form of {@link OutsideSkipListSet}, written the way the base asks of a subclass in another package: the
 * elements through the protected write method of the base, and the protected read method to fill a new subclass. Both
 * are reached through the public bridges of the subclass.
 */
final class OutsideSkipListSetSerialForm implements Serializable {

    private static final long serialVersionUID = 1L;

    @Nullable
    private final transient OutsideSkipListSet written;

    @Nullable
    private transient OutsideSkipListSet restored;

    OutsideSkipListSetSerialForm(final OutsideSkipListSet written) {
        this.written = written;
    }

    private void writeObject(final ObjectOutputStream stream) throws IOException {
        if (written == null) {
            throw new InvalidObjectException("a proxy that was read cannot be written");
        }
        stream.defaultWriteObject();
        written.writeSerialForm(stream);
    }

    private void readObject(final ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
        final OutsideSkipListSet collection = new OutsideSkipListSet();
        collection.readSerialForm(stream);
        restored = collection;
    }

    private Object readResolve() throws InvalidObjectException {
        if (restored == null) {
            throw new InvalidObjectException("nothing was read");
        }
        return restored;
    }
}
