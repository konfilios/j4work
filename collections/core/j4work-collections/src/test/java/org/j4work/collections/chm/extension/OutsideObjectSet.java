package org.j4work.collections.chm.extension;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.generic.set.AbstractObjectConcurrentHashSet;

/**
 * A subclass of {@link AbstractObjectConcurrentHashSet} written outside its package: it proves that the base can be
 * extended from a package that is not its own.
 */
public class OutsideObjectSet extends AbstractObjectConcurrentHashSet<String>
        implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideObjectSet() {
        super();
    }

    /**
     * Creates an empty instance with the given table policy through the protected constructor of the base.
     *
     * @param policy the table policy
     */
    public OutsideObjectSet(final TablePolicy policy) {
        super(policy);
    }

    /**
     * Adds an element through {@code addElement} of the base.
     *
     * @param element the element
     * @return whether the set changed
     */
    public boolean add(final String element) {
        return addElement(element);
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof AbstractObjectConcurrentHashSet<?> that && hasSameElementsAs(that);
    }

    @Override
    public int hashCode() {
        return elementsHashCode();
    }

    /**
     * Calls {@code addElement} and then {@code containsElement} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public boolean probe() {
        addElement("one");
        return containsElement("one");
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
     * @throws ClassNotFoundException if the class of a element cannot be found
     */
    public void readSerialForm(final ObjectInputStream stream) throws IOException, ClassNotFoundException {
        readElements(stream);
    }

    private Object writeReplace() {
        return new OutsideObjectSetSerialForm(this);
    }
}
