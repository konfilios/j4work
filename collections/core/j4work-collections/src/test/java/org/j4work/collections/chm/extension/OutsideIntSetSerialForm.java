package org.j4work.collections.chm.extension;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.j4work.collections.chm.TablePolicy;
import org.jspecify.annotations.Nullable;

/**
 * The serial form of {@link OutsideIntSet}, written the way the base asks of a subclass in another
 * module: the table policy, then the elements through the protected write method of the base. It builds the subclass
 * with the policy that it read and fills it with the protected read method. Both are reached through the public
 * bridges of the subclass.
 */
final class OutsideIntSetSerialForm implements Serializable {

    private static final long serialVersionUID = 1L;

    @Nullable
    private final transient OutsideIntSet written;

    @Nullable
    private transient OutsideIntSet restored;

    OutsideIntSetSerialForm(final OutsideIntSet written) {
        this.written = written;
    }

    private void writeObject(final ObjectOutputStream stream) throws IOException {
        if (written == null) {
            throw new InvalidObjectException("a proxy that was read cannot be written");
        }
        stream.defaultWriteObject();
        stream.writeObject(written.policy());
        written.writeSerialForm(stream);
    }

    private void readObject(final ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
        final OutsideIntSet collection = new OutsideIntSet(readPolicy(stream));
        collection.readSerialForm(stream);
        restored = collection;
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
            throw new InvalidObjectException("nothing was read");
        }
        return restored;
    }
}
