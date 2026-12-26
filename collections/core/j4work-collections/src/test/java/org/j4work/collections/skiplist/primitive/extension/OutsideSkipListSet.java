package org.j4work.collections.skiplist.primitive.extension;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.j4work.collections.skiplist.primitive.set.LongConcurrentSkipListSet;

/**
 * A subclass of {@link LongConcurrentSkipListSet} written outside its package, with a serial form of its own: it
 * proves that the protected {@code writeElements} and {@code readElements} are enough to bring one.
 */
public class OutsideSkipListSet extends LongConcurrentSkipListSet {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty instance.
     */
    public OutsideSkipListSet() {
        super();
    }

    /**
     * Gives the serial form access to the protected writeElements of the base.
     *
     * @param stream the stream of the serial form
     * @throws IOException if the stream cannot be written
     */
    public void writeSerialForm(final ObjectOutputStream stream) throws IOException {
        writeElements(stream);
    }

    /**
     * Gives the serial form access to the protected readElements of the base.
     *
     * @param stream the stream of the serial form
     * @throws IOException if the stream cannot be read
     */
    public void readSerialForm(final ObjectInputStream stream) throws IOException {
        readElements(stream);
    }

    private Object writeReplace() {
        return new OutsideSkipListSetSerialForm(this);
    }
}
