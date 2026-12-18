package org.j4work.collections.chm.readable;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.j4work.collections.chm.TablePolicy;
import org.jspecify.annotations.Nullable;

/**
 * The serial form of {@link ObjectObjectConcurrentHashMap}, written the way the base asks of a subclass in another
 * module: the table policy, then the mappings through the protected writeMappings of the base. It builds the map with
 * the policy that it read and fills it with the protected readMappings. Both are reached through the package-private
 * bridges of the map. The policy is written as an object.
 *
 * @param <K> the key type
 * @param <V> the value type
 */
final class ObjectObjectConcurrentHashMapSerialForm<K, V> implements Serializable {

    private static final long serialVersionUID = 4821906357410285619L;

    /**
     * The map being written; null in a proxy that is being read.
     */
    @Nullable
    private final transient ObjectObjectConcurrentHashMap<K, V> written;

    /**
     * The map built from the stream; null in a proxy that is being written.
     */
    @Nullable
    private transient ObjectObjectConcurrentHashMap<K, V> restored;

    ObjectObjectConcurrentHashMapSerialForm(ObjectObjectConcurrentHashMap<K, V> written) {
        this.written = written;
    }

    private void writeObject(ObjectOutputStream stream) throws IOException {
        if (written == null) {
            throw new InvalidObjectException("a proxy that was read cannot be written");
        }
        stream.defaultWriteObject();
        stream.writeObject(written.policy());
        written.writeSerialForm(stream);
    }

    private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
        final TablePolicy policy = readPolicy(stream);
        final ObjectObjectConcurrentHashMap<K, V> map = new ObjectObjectConcurrentHashMap<>(policy);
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
