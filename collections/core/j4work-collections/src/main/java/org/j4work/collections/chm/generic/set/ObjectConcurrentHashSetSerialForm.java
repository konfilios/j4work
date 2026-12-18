package org.j4work.collections.chm.generic.set;

import org.j4work.collections.chm.TablePolicy;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.jspecify.annotations.Nullable;

/**
 * What an {@link ObjectConcurrentHashSet} is replaced by when it is written to a stream, and what is read back into the
 * set: the serial form is the table policy, then the elements. The set cannot read its own policy back (the policy is a
 * final field that the constructor sets), so the proxy reads the policy first, builds a new set with it and returns
 * that set in place of itself.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a (a proxy exists only while a stream is written or read).</li>
 *   <li><b>Write path:</b> n/a.</li>
 *   <li><b>Memory:</b> one short-lived object per written or read set.</li>
 *   <li><b>Ordering:</b> the restored set is published by the stream, after it is built.</li>
 *   <li><b>Iteration consistency:</b> the elements are written by a weakly consistent traversal, as the set's
 *       own.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> the restored set grows by its policy, as the written one did.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The policy is the first thing in the stream; a stream without it is refused.</li>
 * </ul>
 *
 * @param <E> the element type
 */
final class ObjectConcurrentHashSetSerialForm<E> implements Serializable {

    private static final long serialVersionUID = 6803112951267715501L;

    /**
     * The set being written; null in a proxy that is being read.
     */
    @Nullable
    private final transient ObjectConcurrentHashSet<E> written;

    /**
     * The set built from the stream; null in a proxy that is being written.
     */
    @Nullable
    private transient ObjectConcurrentHashSet<E> restored;

    ObjectConcurrentHashSetSerialForm(ObjectConcurrentHashSet<E> written) {
        this.written = written;
    }

    /**
     * Writes the policy and the elements.
     *
     * @serialData the table policy (a {@code TablePolicy}), then the number of elements
     *     (long), followed by each element (Object) and a null; the elements are in no particular order
     */
    private void writeObject(ObjectOutputStream stream) throws IOException {
        if (written == null) {
            throw new InvalidObjectException("a proxy that was read cannot be written");
        }
        stream.defaultWriteObject();
        stream.writeObject(written.policy());
        written.writeElements(stream);
    }

    private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
        final ObjectConcurrentHashSet<E> set = new ObjectConcurrentHashSet<>(readPolicy(stream));
        set.readElements(stream);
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
