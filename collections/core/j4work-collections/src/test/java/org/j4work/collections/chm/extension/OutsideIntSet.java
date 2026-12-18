package org.j4work.collections.chm.extension;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.primitive.set.AbstractIntConcurrentHashSet;

/**
 * A subclass of {@link AbstractIntConcurrentHashSet} written outside its package: it proves that the base can be
 * extended from a package that is not its own, and that a subclass in another package can bring its own serial form.
 */
public class OutsideIntSet extends AbstractIntConcurrentHashSet implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideIntSet() {
        super();
    }

    /**
     * Creates an empty instance with the given table policy through the protected constructor of the base.
     *
     * @param policy the table policy
     */
    public OutsideIntSet(final TablePolicy policy) {
        super(policy);
    }

    /**
     * Calls {@code addElement} and then {@code containsElement} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public boolean probe() {
        addElement(1);
        return containsElement(1);
    }

    /**
     * Adds an element through {@code addElement} of the base.
     *
     * @param element the element
     * @return whether the set changed
     */
    public boolean add(final int element) {
        return addElement(element);
    }

    /**
     * Tests an element through {@code containsElement} of the base.
     *
     * @param element the element
     * @return whether the set holds it
     */
    public boolean contains(final int element) {
        return containsElement(element);
    }

    /**
     * Returns the number of elements through {@code longElementCount} of the base.
     *
     * @return the number of elements
     */
    public long elementTotal() {
        return longElementCount();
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
        return new OutsideIntSetSerialForm(this);
    }
}
