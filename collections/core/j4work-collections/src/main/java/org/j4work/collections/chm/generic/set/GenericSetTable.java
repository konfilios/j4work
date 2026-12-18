package org.j4work.collections.chm.generic.set;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.table.ConcurrentHashTable;

/**
 * The table class of this package: it sits between {@code ConcurrentHashTable} and the public abstract bases of the
 * package, so that those bases do not extend a class of a package the module does not export, which the compiler's
 * {@code exports} lint rejects. It adds nothing to the table: it declares the constructors its subclasses call and
 * no field and no method. The class is package-private and is not part of the published API.
 */
abstract class GenericSetTable extends ConcurrentHashTable {

    /**
     * Creates a table with the default initial capacity.
     */
    protected GenericSetTable() {
        super();
    }

    /**
     * Creates a table that can take about {@code initialCapacity} elements without resizing.
     *
     * @param initialCapacity the number of elements to accommodate
     */
    protected GenericSetTable(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates a table with the initial table length of the given table policy.
     *
     * @param policy the variation points of the table
     */
    protected GenericSetTable(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates a table that can take about {@code initialCapacity} elements without resizing, sized at the given load
     * factor for {@code concurrencyLevel} concurrently updating threads.
     *
     * @param initialCapacity the number of elements to accommodate
     * @param loadFactor the load factor (table density) for establishing the initial table size
     * @param concurrencyLevel the estimated number of concurrently updating threads, a sizing hint
     */
    protected GenericSetTable(int initialCapacity, float loadFactor, int concurrencyLevel) {
        super(initialCapacity, loadFactor, concurrencyLevel);
    }

    /**
     * Creates a table that can take about {@code initialCapacity} elements without resizing, sized at the given load
     * factor for {@code concurrencyLevel} concurrently updating threads, and decides by the given table policy.
     *
     * @param initialCapacity the number of elements to accommodate
     * @param loadFactor the load factor (table density) for establishing the initial table size
     * @param concurrencyLevel the estimated number of concurrently updating threads, a sizing hint
     * @param policy the variation points of the table
     */
    protected GenericSetTable(int initialCapacity, float loadFactor, int concurrencyLevel, TablePolicy policy) {
        super(initialCapacity, loadFactor, concurrencyLevel, policy);
    }
}
