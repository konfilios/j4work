package org.j4work.collections.chm.eclipse.generic.set;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.j4work.collections.chm.TablePolicy;
import org.jspecify.annotations.Nullable;

/**
 * What an {@link EclipseObjectConcurrentHashSet} is replaced by when it is written to a stream, and what is read back
 * into the set: the serial form is the table policy, then the elements. The set cannot read its own policy back (the
 * policy is a final field that the constructor sets), so the proxy reads the policy first, builds a new set with it and
 * returns that set in place of itself. The elements are written unmasked, a null element as a real null, through the
 * two package-private bridges of the set; the marker of a null element never reaches the stream.
 *
 * <p>Kind: hand-written helper of the set adapter, not rendered from a template.
 *
 * @param <T> the element type of the set
 */
final class EclipseObjectConcurrentHashSetSerialForm<T extends @Nullable Object> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * The set being written; null in a proxy that is being read.
     */
    @Nullable
    private final transient EclipseObjectConcurrentHashSet<T> written;

    /**
     * The set built from the stream; null in a proxy that is being written.
     */
    @Nullable
    private transient EclipseObjectConcurrentHashSet<T> restored;

    EclipseObjectConcurrentHashSetSerialForm(EclipseObjectConcurrentHashSet<T> written) {
        this.written = written;
    }

    /**
     * Writes the policy and the elements.
     *
     * @serialData the table policy (a {@code TablePolicy}), then the number of elements (long) as a hint, followed by
     *     each element as a boolean true and the element (an object; a null element is written as null), and a boolean
     *     false; the elements are in no particular order
     */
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
        final EclipseObjectConcurrentHashSet<T> set = new EclipseObjectConcurrentHashSet<>(readPolicy(stream));
        set.readSerialForm(stream);
        restored = set;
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
            throw new InvalidObjectException("no set was read");
        }
        return restored;
    }
}
