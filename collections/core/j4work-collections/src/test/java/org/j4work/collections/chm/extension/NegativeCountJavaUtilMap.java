package org.j4work.collections.chm.extension;

/**
 * A subclass of {@link OutsideJavaUtilMap} whose count is always minus one, as the count of the table can be for a
 * moment while writers are in flight: writing it must still produce a stream that can be read.
 */
public class NegativeCountJavaUtilMap extends OutsideJavaUtilMap {

    private static final long serialVersionUID = 1L;

    @Override
    protected long sumCount() {
        return -1L;
    }

    private Object writeReplace() {
        return new OutsideJavaUtilMapSerialForm(this);
    }
}
