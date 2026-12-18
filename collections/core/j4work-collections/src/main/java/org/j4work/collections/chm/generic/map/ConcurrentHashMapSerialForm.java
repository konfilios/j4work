package org.j4work.collections.chm.generic.map;

import org.j4work.collections.chm.TablePolicy;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.jspecify.annotations.Nullable;

/**
 * What a {@link ViewlessConcurrentHashMap} is replaced by when it is written to a stream, and what is read back into
 * the map: the serial form is the table policy, then the mappings. The map cannot read its own policy back, because the
 * policy is a final field that the constructor sets and a deserialized object is made by a constructor that knows no
 * stream; the proxy reads the policy first, builds a new map with it and returns that map in place of itself.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a (a proxy exists only while a stream is written or read).</li>
 *   <li><b>Write path:</b> n/a.</li>
 *   <li><b>Memory:</b> one short-lived object per written or read map.</li>
 *   <li><b>Ordering:</b> the restored map is published by the stream, after it is built.</li>
 *   <li><b>Iteration consistency:</b> the mappings are written by a weakly consistent traversal, as the map's own.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> the restored table is built at the length its policy asks for.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The policy is the first thing in the stream; a stream without it is refused.</li>
 *   <li>A map is read back as a {@code ViewlessConcurrentHashMap}.</li>
 * </ul>
 *
 * @param <K> the key type
 * @param <V> the value type
 */
final class ConcurrentHashMapSerialForm<K, V> implements Serializable {

    private static final long serialVersionUID = 6317046914255198103L;

    /**
     * The map being written; null in a proxy that is being read.
     */
    @Nullable
    private final transient AbstractJavaUtilConcurrentHashMap<K, V> written;

    /**
     * The map built from the stream; null in a proxy that is being written.
     */
    @Nullable
    private transient AbstractJavaUtilConcurrentHashMap<K, V> restored;

    ConcurrentHashMapSerialForm(AbstractJavaUtilConcurrentHashMap<K, V> written) {
        this.written = written;
    }

    /**
     * Writes the policy and the mappings.
     *
     * @serialData the table policy (a {@code TablePolicy}), then the number of mappings (long), followed by the key
     *     (Object) and value (Object) of each mapping and a null pair; the mappings are in no particular order
     */
    private void writeObject(ObjectOutputStream stream) throws IOException {
        if (written == null) {
            throw new InvalidObjectException("a proxy that was read cannot be written");
        }
        stream.defaultWriteObject();
        stream.writeObject(written.policy());
        written.writeMappings(stream);
    }

    private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
        final TablePolicy policy = readPolicy(stream);
        final AbstractJavaUtilConcurrentHashMap<K, V> map = new ViewlessConcurrentHashMap<>(policy);
        map.readMappings(stream);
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
