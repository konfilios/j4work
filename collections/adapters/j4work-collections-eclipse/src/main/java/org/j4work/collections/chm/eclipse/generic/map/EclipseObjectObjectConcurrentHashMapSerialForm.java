package org.j4work.collections.chm.eclipse.generic.map;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.j4work.collections.chm.TablePolicy;
import org.jspecify.annotations.Nullable;

/**
 * The serial form of {@link EclipseObjectObjectConcurrentHashMap}, written the way the base asks of a subclass in
 * another module: the table policy, then the mappings through the protected writeMappings of the base. It builds the
 * adapter with the policy that it read and fills it with the protected readMappings. Both are reached through the
 * package-private bridges of the adapter. The policy is written as an object.
 */
final class EclipseObjectObjectConcurrentHashMapSerialForm implements Serializable {

    private static final long serialVersionUID = 1L;

    @Nullable
    private final transient EclipseObjectObjectConcurrentHashMap<?, ?> written;

    @Nullable
    private transient EclipseObjectObjectConcurrentHashMap<?, ?> restored;

    EclipseObjectObjectConcurrentHashMapSerialForm(EclipseObjectObjectConcurrentHashMap<?, ?> written) {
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
        final EclipseObjectObjectConcurrentHashMap<Object, Object> map =
                new EclipseObjectObjectConcurrentHashMap<>(policy);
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
