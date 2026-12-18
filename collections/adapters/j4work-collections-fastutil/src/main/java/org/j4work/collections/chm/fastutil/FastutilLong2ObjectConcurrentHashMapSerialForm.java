// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.j4work.collections.chm.TablePolicy;
import org.jspecify.annotations.Nullable;

/**
 * What a {@link FastutilLong2ObjectConcurrentHashMap} is replaced by when it is written to a stream, and what is read
 * back into the map: the serial form is the table policy, the default return value, then the entries. The map cannot
 * read its own policy back (the policy is a final field that the constructor sets), so the proxy reads the policy
 * first, builds a new map with it, gives it the default return value, reads the entries into it and returns that map in
 * place of itself. A null value, and a null default return value, are written as null.
 *
 * <p>Kind: key class. It depends on the key type through the map it writes and rebuilds.
 *
 * @param <V> the value type of the map
 */
final class FastutilLong2ObjectConcurrentHashMapSerialForm<V extends @Nullable Object> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * The map being written; null in a proxy that is being read.
     */
    @Nullable
    private final transient FastutilLong2ObjectConcurrentHashMap<V> written;

    /**
     * The map built from the stream; null in a proxy that is being written.
     */
    @Nullable
    private transient FastutilLong2ObjectConcurrentHashMap<V> restored;

    FastutilLong2ObjectConcurrentHashMapSerialForm(FastutilLong2ObjectConcurrentHashMap<V> written) {
        this.written = written;
    }

    /**
     * Writes the policy, the default return value and the entries.
     *
     * @serialData the table policy (a {@code TablePolicy}), the default return value (an object, null if it is null),
     *     then the number of entries (long), followed by each entry as a boolean true, the key (long) and the value
     *     (an object; a null value is written as null), and a boolean false; the entries are in no particular order
     */
    private void writeObject(ObjectOutputStream stream) throws IOException {
        if (written == null) {
            throw new InvalidObjectException("a proxy that was read cannot be written");
        }
        stream.defaultWriteObject();
        stream.writeObject(written.policy());
        stream.writeObject(written.defaultReturnValue());
        written.writeSerialForm(stream);
    }

    private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
        final FastutilLong2ObjectConcurrentHashMap<V> map =
                new FastutilLong2ObjectConcurrentHashMap<>(readPolicy(stream));
        map.restoreDefaultReturnValue(stream.readObject());
        map.readSerialForm(stream);
        restored = map;
    }

    private static TablePolicy readPolicy(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        final Object policy = stream.readObject();
        if (policy instanceof TablePolicy found) {
            return found;
        }
        final String foundClass = policy == null ? "null" : policy.getClass().getName();
        throw new InvalidObjectException("the table policy is missing: found " + foundClass);
    }

    private Object readResolve() throws InvalidObjectException {
        if (restored == null) {
            throw new InvalidObjectException("no map was read");
        }
        return restored;
    }
}
