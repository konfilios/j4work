package org.j4work.collections.chm.extension;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.primitive.map.AbstractIntIntConcurrentHashMap;

/**
 * A subclass of {@link AbstractIntIntConcurrentHashMap} written outside its package: it proves that the base can be
 * extended from a package that is not its own, and that a subclass in another package can bring its own serial form.
 */
public class OutsideIntIntMap extends AbstractIntIntConcurrentHashMap implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideIntIntMap() {
        super();
    }

    /**
     * Creates an empty instance with the given table policy through the protected constructor of the base.
     *
     * @param policy the table policy
     */
    public OutsideIntIntMap(final TablePolicy policy) {
        super(policy);
    }

    /**
     * Calls {@code putEntry} and then {@code findEntryValue} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public int probe() {
        putEntry(1, 2, false);
        return findEntryValue(1, 0);
    }

    /**
     * Puts an entry through {@code putEntry} of the base.
     *
     * @param key the key
     * @param value the value
     */
    public void put(final int key, final int value) {
        putEntry(key, value, false);
    }

    /**
     * Reads a value through {@code findEntryValue} of the base.
     *
     * @param key the key
     * @param absentValue what to return when the key is absent
     * @return the value of the key, or the absent value
     */
    public int get(final int key, final int absentValue) {
        return findEntryValue(key, absentValue);
    }

    /**
     * Returns the number of entries through {@code longEntryCount} of the base.
     *
     * @return the number of entries
     */
    public long entryTotal() {
        return longEntryCount();
    }

    /**
     * Gives the serial form access to the protected writeEntries of the base.
     *
     * @param stream the stream of the serial form
     * @throws IOException if the stream cannot be written
     */
    public void writeSerialForm(final ObjectOutputStream stream) throws IOException {
        writeEntries(stream);
    }

    /**
     * Gives the serial form access to the protected readEntries of the base.
     *
     * @param stream the stream of the serial form
     * @throws IOException if the stream cannot be read
     */
    public void readSerialForm(final ObjectInputStream stream) throws IOException {
        readEntries(stream);
    }

    private Object writeReplace() {
        return new OutsideIntIntMapSerialForm(this);
    }
}
