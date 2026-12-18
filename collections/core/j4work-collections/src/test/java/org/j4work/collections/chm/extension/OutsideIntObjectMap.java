package org.j4work.collections.chm.extension;

import java.io.IOException;
import java.io.ObjectInputStream;
import org.j4work.collections.chm.primitive.map.AbstractIntObjectConcurrentHashMap;

/**
 * A subclass of {@link AbstractIntObjectConcurrentHashMap} written outside its package: it proves that the base can be
 * extended from a package that is not its own.
 */
public class OutsideIntObjectMap extends AbstractIntObjectConcurrentHashMap<String> {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideIntObjectMap() {
        super();
    }

    /**
     * Calls {@code putEntry} and then {@code findEntryValue} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public String probe() {
        putEntry(1, "one", false);
        return findEntryValue(1);
    }

    /**
     * Gives a test access to the protected readEntries of the base.
     *
     * @param stream the stream to read
     * @throws IOException if the stream cannot be read or holds a null value
     * @throws ClassNotFoundException if the class of a value cannot be found
     */
    public void readSerialForm(final ObjectInputStream stream) throws IOException, ClassNotFoundException {
        readEntries(stream);
    }
}
