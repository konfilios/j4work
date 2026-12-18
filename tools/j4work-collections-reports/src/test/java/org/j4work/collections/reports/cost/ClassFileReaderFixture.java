package org.j4work.collections.reports.cost;

/**
 * A class of known shape for the tests of the class file reader: one constructor, a static initialiser, two public
 * methods (one of them a lambda host), one protected, one package-private and one private method, and a bridge method
 * that the compiler adds for the {@code compareTo} of the generic interface.
 */
class ClassFileReaderFixture implements Comparable<ClassFileReaderFixture> {

    static final int[] TABLE;

    static {
        TABLE = new int[1];
    }

    private int counter;

    ClassFileReaderFixture() {
    }

    public Runnable incrementer() {
        return () -> counter++;
    }

    protected void hook() {
        secret();
    }

    void packagePrivateOperation() {
        hook();
    }

    private void secret() {
        counter = TABLE.length;
    }

    @Override
    public int compareTo(ClassFileReaderFixture other) {
        return Integer.compare(counter, other.counter);
    }
}
