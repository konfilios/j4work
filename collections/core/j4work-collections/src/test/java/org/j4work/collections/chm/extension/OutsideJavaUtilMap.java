package org.j4work.collections.chm.extension;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.generic.map.AbstractJavaUtilConcurrentHashMap;
import org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView;

/**
 * A subclass of {@link AbstractJavaUtilConcurrentHashMap} written outside its package: it provides the three view
 * methods with the three protected operations of the base, which is what a subclass in another package can do.
 */
public class OutsideJavaUtilMap extends AbstractJavaUtilConcurrentHashMap<String, Integer>
        implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideJavaUtilMap() {
        super();
    }

    /**
     * Creates an empty instance with the given table policy through the protected constructor of the base.
     *
     * @param policy the table policy
     */
    public OutsideJavaUtilMap(final TablePolicy policy) {
        super(policy);
    }

    @Override
    public ConcurrentHashMapKeySetView<String, Integer> keySet() {
        return newKeySetView();
    }

    @Override
    public Collection<Integer> values() {
        return newValuesView();
    }

    @Override
    public Set<Map.Entry<String, Integer>> entrySet() {
        return newEntrySetView();
    }

    /**
     * Calls {@code putEntry} and then {@code findEntryValue} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public Integer probe() {
        putEntry("one", 1, false);
        return findEntryValue("one");
    }

    /**
     * Gives the serial form access to the protected writeMappings of the base.
     *
     * @param stream the stream of the serial form
     * @throws IOException if the stream cannot be written
     */
    public void writeSerialForm(final ObjectOutputStream stream) throws IOException {
        writeMappings(stream);
    }

    /**
     * Gives the serial form access to the protected readMappings of the base.
     *
     * @param stream the stream of the serial form
     * @throws IOException if the stream cannot be read
     * @throws ClassNotFoundException if the class of a key or a value cannot be found
     */
    public void readSerialForm(final ObjectInputStream stream) throws IOException, ClassNotFoundException {
        readMappings(stream);
    }

    private Object writeReplace() {
        return new OutsideJavaUtilMapSerialForm(this);
    }
}
