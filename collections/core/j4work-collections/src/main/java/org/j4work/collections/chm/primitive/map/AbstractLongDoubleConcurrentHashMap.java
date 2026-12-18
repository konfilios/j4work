// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.map;

import static org.j4work.collections.chm.internal.bin.NodeHash.isForwardingHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.isNormalHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.spreadHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.tableIndex;
import static org.j4work.collections.chm.internal.bin.TableAccess.compareAndSetNodeAt;
import static org.j4work.collections.chm.internal.bin.TableAccess.nodeAt;
import static org.j4work.collections.chm.primitive.map.LongDoubleListBin.*;
import static org.j4work.collections.chm.primitive.map.LongDoubleNode.boundary;
import static org.j4work.collections.chm.primitive.map.LongDoubleNode.boundaryOrNull;

import org.j4work.collections.chm.internal.table.ElementNode;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.table.Traverser;
import org.j4work.collections.chm.internal.bin.ReservationNode;
import org.j4work.collections.chm.internal.primitive.LongKeyIterator;
import org.j4work.collections.chm.internal.primitive.LongKeySpliterator;
import org.j4work.function.LongDoubleConsumer;
import org.j4work.function.LongObjectToObjectFunction;
import org.j4work.function.LongDoublePredicate;
import org.j4work.function.LongDoubleToDoubleFunction;
import org.j4work.function.LongDoubleToObjectFunction;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.function.LongToDoubleFunction;
import java.util.function.DoubleBinaryOperator;
import org.jspecify.annotations.Nullable;

/**
 * The machinery of the concurrent hash maps from {@code long} keys to {@code double} values, on the shared core, and
 * nothing else: every operation is a {@code protected} method, and the class declares no public instance
 * method, so a binding (a subclass that adds the public methods of one interface) can declare any signature without a
 * clash. The binding of this library is {@link LongDoubleConcurrentHashMap}.
 *
 * <p>The interfaces differ in which of two facts a write returns, whether the key was present or what its value was,
 * so each write that tells them apart has two forms, and neither allocates: the plain name returns whether the key
 * was present ({@code putEntry}), and the {@code ...EntryValue} form returns the value and takes the caller's value
 * for an absent key ({@code putEntryValue}). The operations that always leave a mapping return the value.
 *
 * <p>The class offers more operations than any one map interface has methods, on purpose: together they cover what
 * the map interfaces ask for in one form or another, so that a binding to any map interface is a list of one-line
 * methods and no binding repeats an algorithm of the table. The map class of this library, the Eclipse Collections
 * adapter and the fastutil adapter are three such bindings. The operations on entries carry {@code Entry} or
 * {@code Entries} in their names and every operation is {@code protected}, so that no name or signature of an
 * interface can clash with them.
 * A primitive value has no null, so whether the key was there and what its value was cannot come back in one return
 * value; that is why each write exists in a form that returns a boolean and in a form that returns the value or the
 * caller's {@code absentValue} (fastutil's default return value, Eclipse's {@code getIfAbsent}, the {@code OrDefault}
 * methods of this library), and why the reads and the sentinel computes ({@code findEntryValue},
 * {@code computeEntryValue}) have a sibling that returns an optional ({@code findEntryOptional},
 * {@code computeEntryOptional}).
 *
 * <p>The layer is a {@code LongDoubleNode}, which holds the {@code long} key, and the bucket walks compare keys
 * with {@code ==}; a binding never sees a node, only values and the carrier. No operation is abstract and no class of
 * this library overrides one, so the JIT resolves a call from a binding to one target for as long as no loaded class
 * overrides it. Table, counting and resize are the core's. The contract of an operation, the locking and the weak
 * consistency of the traversals are those described on the binding; this class adds only the shapes of the outcomes.
 *
 * <p>It is not itself {@code Serializable}: a subclass that is to be serializable declares that and brings its own
 * serial form. The pattern: a private {@code writeReplace} returns a proxy of the subclass's own; the proxy writes
 * {@link #policy()} with {@code writeObject} and then the entries through {@link #writeEntries}; its
 * {@code readResolve} builds the subclass with the policy that it read and fills it with {@link #readEntries}.
 * Because the proxy is another class, the subclass gives it access to the two protected methods through methods of
 * its own package.
 *
 * <p>This class is public so that the collections of this library, which live in several packages and modules, can
 * extend it. A subclass, also one in another module, adds the methods of one collection interface by calling the
 * protected operations below. Subclassing it is allowed and is at the subclasser's own risk: its protected members and
 * its behaviour under overriding are outside the stability promise. The table this class is built on is a class of a
 * package that the module does not export; the members inherited from it are not part of the published API, and a
 * subclass that uses them may break in any release.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free; one cast to {@code LongDoubleNode} per node visited.</li>
 *   <li><b>Write path:</b> a bucket lock on the first node, as in the generic map.</li>
 *   <li><b>Memory:</b> one {@code LongDoubleNode} per entry, no boxed key; the base and the binding add no field.</li>
 *   <li><b>Ordering, iteration consistency:</b> as for the core; iterators are weakly consistent.</li>
 *   <li><b>size():</b> the core's striped count.</li>
 *   <li><b>Resize behaviour:</b> the core's cooperative transfer.</li>
 * </ul>
 *
 */
public abstract class AbstractLongDoubleConcurrentHashMap extends PrimitiveMapTable {

    /**
     * Creates an empty map with the default initial capacity.
     */
    protected AbstractLongDoubleConcurrentHashMap() {
        super();
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing.
     */
    protected AbstractLongDoubleConcurrentHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty map with the initial table length of the given table policy.
     */
    protected AbstractLongDoubleConcurrentHashMap(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing and decides by the
     * given table policy. The first table is sized for the capacity at the growth load factor of the policy, so the
     * entries fit before the table first doubles.
     *
     * @param initialCapacity the number of entries to accommodate
     * @param policy the variation points of the table
     * @throws IllegalArgumentException if the capacity is negative
     */
    protected AbstractLongDoubleConcurrentHashMap(int initialCapacity, TablePolicy policy) {
        super(initialCapacity, policy.growthLoadFactor(), 1, policy);
    }

    /**
     * Returns the variation points this table was built with.
     */
    public TablePolicy policy() {
        return policy;
    }

    // ---- lookups ----

    /**
     * Returns the value of the key, or {@code absentValue} if the key is not in the map; the lookup.
     */
    protected double findEntryValue(long key, double absentValue) {
        final LongDoubleNode node = nodeOf(key);
        return node == null ? absentValue : node.value;
    }

    /**
     * Returns whether the key is in the map.
     */
    protected boolean containsEntry(long key) {
        return nodeOf(key) != null;
    }

    /**
     * Returns the value of the key, or an empty optional if it is not in the map; allocates one optional per call.
     */
    protected OptionalDouble findEntryOptional(long key) {
        final LongDoubleNode node = nodeOf(key);
        return node == null ? OptionalDouble.empty() : OptionalDouble.of(node.value);
    }

    /**
     * Returns whether some key is mapped to {@code value} (by bit pattern); a scan of the whole table.
     */
    protected boolean containsEntryValue(double value) {
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            if (sameValue(value, boundary(node).value)) {
                return true;
            }
            node = traverser.advance();
        }
        return false;
    }

    /**
     * Returns the node of the key, or null if the key is not in the map; the one lock-free walk of the map.
     */
    @Nullable
    private LongDoubleNode nodeOf(long key) {
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable final HashNode[] currentTable = table; // volatile: read exactly once
        if (currentTable == null || currentTable.length == 0) {
            return null;
        }
        final HashNode first = nodeAt(currentTable, tableIndex(hash, currentTable.length));
        if (first == null) {
            return null;
        }
        if (!isNormalHash(first.hash)) {
            // a control head answers find itself; the key is boxed here, on the rare path of a table in transfer
            final ElementNode found = first.find(hash, key);
            return found == null ? null : boundary(found);
        }
        LongDoubleNode node = boundary(first);
        while (node != null) {
            if (node.matches(hash, key)) {
                return node;
            }
            node = boundaryOrNull(node.next);
        }
        return null;
    }

    // ---- the table protocol the writes share ----

    /**
     * Returns the table, allocating it first if it is not allocated yet.
     */
    @Nullable
    private HashNode[] allocatedTable(@Nullable HashNode @Nullable [] candidate) {
        if (isUnallocated(candidate)) {
            return initTable();
        }
        return candidate;
    }

    /**
     * Fills an empty bucket by compare-and-set and counts the new node; false if another thread filled it first.
     */
    private boolean fillEmptyBucket(@Nullable HashNode[] currentTable, int index, HashNode node) {
        if (!compareAndSetNodeAt(currentTable, index, null, node)) {
            return false;
        }
        addCount(1L, EMPTY_BIN_LENGTH);
        return true;
    }

    /**
     * Counts a node appended after {@code found}, the last node of a chain whose first node is {@code first}.
     */
    private void recordAppend(HashNode found, HashNode first) {
        addCount(1L, appendBinLength(!found.isSameNodeAs(first)));
    }

    /**
     * Counts what a remapping did, after the lock is released: a present key whose result is the sentinel was
     * removed, an absent key whose result is not the sentinel was appended after {@code found}.
     */
    private void recordRemap(boolean present, boolean sentinel, HashNode found, HashNode first) {
        if (present) {
            if (sentinel) {
                addCount(-1L, NO_RESIZE_CHECK);
            }
        } else if (!sentinel) {
            recordAppend(found, first);
        }
    }

    // ---- insertion ----

    /**
     * Associates the value with the key; with {@code onlyIfAbsent}, a key that has a value keeps it. Returns whether
     * the key was in the map before the call. Allocates nothing; the sibling that returns the previous value is
     * {@link #putEntryValue}.
     */
    protected boolean putEntry(long key, double value, boolean onlyIfAbsent) {
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            currentTable = allocatedTable(currentTable);
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                if (fillEmptyBucket(currentTable, index, new LongDoubleNode(hash, key, value, null))) {
                    return false;
                }
                continue;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final LongDoubleNode found;
            final boolean present;
            synchronized (first) {
                // the one call under the lock: re-checks the head, walks the chain; the rest is field access.
                // The JIT leaves a further call here out of line; see lockedNodeOrLast
                found = lockedNodeOrLast(currentTable, index, first, hash, key);
                if (found == null) {
                    continue; // the bucket changed before we locked it: read it again
                }
                present = found.hash == hash && found.key == key;
                if (present) {
                    if (!onlyIfAbsent) {
                        found.value = value;
                    }
                } else {
                    found.next = new LongDoubleNode(hash, key, value, null);
                }
            }
            if (!present) {
                recordAppend(found, first);
            }
            return present;
        }
    }

    /**
     * Associates the value with the key; with {@code onlyIfAbsent}, a key that has a value keeps it. Returns the
     * value the key had, or {@code absentValue} if it was not in the map. Allocates nothing. A previous value equal
     * to {@code absentValue} cannot be told from absence by this form; {@link #putEntry} tells.
     */
    protected double putEntryValue(
            long key, double value, boolean onlyIfAbsent, double absentValue) {
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            currentTable = allocatedTable(currentTable);
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                if (fillEmptyBucket(currentTable, index, new LongDoubleNode(hash, key, value, null))) {
                    return absentValue;
                }
                continue;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final LongDoubleNode found;
            final boolean present;
            double previous = absentValue;
            synchronized (first) {
                // the one call under the lock: re-checks the head, walks the chain; the rest is field access.
                // The JIT leaves a further call here out of line; see lockedNodeOrLast
                found = lockedNodeOrLast(currentTable, index, first, hash, key);
                if (found == null) {
                    continue; // the bucket changed before we locked it: read it again
                }
                present = found.hash == hash && found.key == key;
                if (present) {
                    previous = found.value;
                    if (!onlyIfAbsent) {
                        found.value = value;
                    }
                } else {
                    found.next = new LongDoubleNode(hash, key, value, null);
                }
            }
            if (!present) {
                recordAppend(found, first);
            }
            return previous;
        }
    }

    // ---- removal and replacement ----

    /**
     * Removes the key; returns whether it was in the map. Allocates nothing.
     */
    protected boolean removeEntry(long key) {
        return replaceNode(key, true, 0.0d, false, 0.0d);
    }

    /**
     * Removes the key if it is mapped to {@code expectedValue} (by bit pattern); returns whether the mapping was
     * removed. Allocates nothing.
     */
    protected boolean removeEntry(long key, double expectedValue) {
        return replaceNode(key, true, 0.0d, true, expectedValue);
    }

    /**
     * Removes the key; returns the removed value, or {@code absentValue} if it was not in the map. Allocates
     * nothing.
     */
    protected double removeEntryValue(long key, double absentValue) {
        return replaceNodeValue(key, true, 0.0d, false, 0.0d, absentValue);
    }

    /**
     * Replaces the value of the key if it has one; returns whether it did. Allocates nothing.
     */
    protected boolean replaceEntry(long key, double newValue) {
        return replaceNode(key, false, newValue, false, 0.0d);
    }

    /**
     * Replaces the value of the key by {@code newValue} if it is {@code expectedValue} (by bit pattern); returns
     * whether the value was replaced. Allocates nothing.
     */
    protected boolean replaceEntry(long key, double expectedValue, double newValue) {
        return replaceNode(key, false, newValue, true, expectedValue);
    }

    /**
     * Replaces the value of the key if it has one; returns the previous value, or {@code absentValue} if the key was
     * not in the map. Allocates nothing.
     */
    protected double replaceEntryValue(long key, double newValue, double absentValue) {
        return replaceNodeValue(key, false, newValue, false, 0.0d, absentValue);
    }

    /**
     * The implementation of the removals and replacements: removes the mapping of the key if {@code removing},
     * otherwise sets its value to {@code newValue}, in both cases only if its value is {@code expected} when
     * {@code conditional}. Returns whether something was changed. The three {@code replaceNode...} methods share one
     * text and differ in what they return.
     */
    private boolean replaceNode(long key, boolean removing, double newValue, boolean conditional,
            double expected) {
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            if (isUnallocated(currentTable)) {
                return false;
            }
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                return false;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final boolean present;
            synchronized (first) {
                if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                    continue; // the bucket changed before we locked it: read the bucket again
                }
                final LongDoubleNode node = find(chainHead(first), hash, key);
                present = accepts(node, conditional, expected);
                settleReplace(currentTable, index, first, node, present, removing, newValue);
            }
            // only a removal changes the size; an in-place replacement leaves the count alone
            if (present && removing) {
                addCount(-1L, NO_RESIZE_CHECK);
            }
            return present;
        }
    }

    /**
     * As {@link #replaceNode}; returns the previous value, or {@code absentValue} if nothing was changed.
     */
    private double replaceNodeValue(long key, boolean removing, double newValue, boolean conditional,
            double expected, double absentValue) {
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            if (isUnallocated(currentTable)) {
                return absentValue;
            }
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                return absentValue;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final boolean present;
            final double previous;
            synchronized (first) {
                if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                    continue; // the bucket changed before we locked it: read the bucket again
                }
                final LongDoubleNode node = find(chainHead(first), hash, key);
                present = accepts(node, conditional, expected);
                previous = settleReplace(currentTable, index, first, node, present, removing, newValue);
            }
            // only a removal changes the size; an in-place replacement leaves the count alone
            if (present && removing) {
                addCount(-1L, NO_RESIZE_CHECK);
            }
            return present ? previous : absentValue;
        }
    }

    // ---- compute family, tier 1: always mapping ----

    /**
     * If the key has no value, computes one with the function and enters it; returns the value the key has
     * afterwards. The function runs once, under the bucket lock, so it must be short and must not update this map.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    protected double computeEntryIfAbsent(long key, LongToDoubleFunction mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            currentTable = allocatedTable(currentTable);
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                // an empty bucket has no node to lock, so a reservation is installed to lock it while the function
                // runs; the value is the function's result, never a read of the node another thread may update
                final ReservationNode reservation = new ReservationNode();
                final double result;
                synchronized (reservation) {
                    if (!compareAndSetNodeAt(currentTable, index, null, reservation)) {
                        continue;
                    }
                    result = installComputed(currentTable, index, hash, key, mappingFunction);
                }
                addCount(1L, ONE_NODE_BIN_LENGTH);
                return result;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            // a present key is answered without the lock
            final LongDoubleNode existing = nodeOf(key);
            if (existing != null) {
                return existing.value;
            }
            final LongDoubleNode found;
            final boolean present;
            final double result;
            synchronized (first) {
                if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                    continue; // the bucket changed before we locked it: read it again
                }
                found = findOrLast(chainHead(first), hash, key);
                present = found.matches(hash, key);
                result = present
                        ? found.value
                        : computeAndAppend(found, hash, key, mappingFunction);
            }
            recordRemap(present, false, found, first);
            return result;
        }
    }

    /**
     * If the key has no value, associates it with {@code value}; otherwise replaces its value by the result of the
     * function applied to the old value and {@code value}. Returns the new value. The function runs once, under the
     * bucket lock, so it must be short and must not update this map.
     */
    protected double mergeEntry(long key, double value, DoubleBinaryOperator remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            currentTable = allocatedTable(currentTable);
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                if (fillEmptyBucket(currentTable, index, new LongDoubleNode(hash, key, value, null))) {
                    return value;
                }
                continue;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final LongDoubleNode found;
            final boolean present;
            final double result;
            synchronized (first) {
                if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                    continue; // the bucket changed before we locked it: read it again
                }
                found = findOrLast(chainHead(first), hash, key);
                present = found.matches(hash, key);
                result = present
                        ? mergeValue(found, value, remappingFunction)
                        : appendValue(found, hash, key, value);
            }
            recordRemap(present, false, found, first);
            return result;
        }
    }

    /**
     * Adds {@code delta} to the value of the key, an absent key counting as zero (the key is entered with the delta),
     * and returns the new value. Atomic per key: under contention the sum of the increments of any number of threads
     * is exact. The operation that returns the value before the addition is {@link #getAndAddToEntry}.
     */
    protected double addToEntry(long key, double delta) {
        return addEntry(key, delta, true, 0.0d);
    }

    /**
     * Adds {@code delta} to the value of the key, an absent key counting as zero (the key is entered with the delta),
     * and returns the value before the addition, or {@code absentValue} if the key was absent. Atomic per key, with
     * one walk of the bucket whether or not the key was there. The operation that returns the new value is
     * {@link #addToEntry}.
     */
    protected double getAndAddToEntry(long key, double delta, double absentValue) {
        return addEntry(key, delta, false, absentValue);
    }

    /**
     * The one walk behind {@code addToEntry} and {@code getAndAddToEntry}: the new value if {@code returnNew}, else the
     * previous one, or {@code absentValue} if the key was absent.
     */
    private double addEntry(long key, double delta, boolean returnNew, double absentValue) {
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            currentTable = allocatedTable(currentTable);
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                if (fillEmptyBucket(currentTable, index, new LongDoubleNode(hash, key, 0.0d + delta, null))) {
                    return addOutcome(returnNew, 0.0d + delta, absentValue);
                }
                continue;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final LongDoubleNode found;
            final boolean present;
            final double previous;
            final double sum;
            synchronized (first) {
                // the one call under the lock: re-checks the head, walks the chain; the rest is field access.
                // The JIT leaves a further call here out of line; see lockedNodeOrLast
                found = lockedNodeOrLast(currentTable, index, first, hash, key);
                if (found == null) {
                    continue; // the bucket changed before we locked it: read it again
                }
                present = found.hash == hash && found.key == key;
                if (present) {
                    previous = found.value; // volatile: read exactly once
                    sum = previous + delta;
                    found.value = sum;
                } else {
                    previous = absentValue;
                    sum = 0.0d + delta;
                    found.next = new LongDoubleNode(hash, key, sum, null);
                }
            }
            if (!present) {
                recordAppend(found, first);
            }
            return addOutcome(returnNew, sum, previous);
        }
    }

    /**
     * Replaces the value of the key by the result of the function applied to the key and its value, which is {@code
     * initialIfAbsent} if the key is absent, and stores the result; returns it. The general read-modify-write that
     * always leaves a mapping. Its name and its first two parameters are those of Eclipse's {@code updateValue}, whose
     * function takes the value alone, where this function takes the key and the value. The function runs once, under
     * the bucket lock, so it must be short and must not update this map.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    protected double updateEntry(
            long key, double initialIfAbsent, LongDoubleToDoubleFunction remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            currentTable = allocatedTable(currentTable);
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                final ReservationNode reservation = new ReservationNode();
                final double result;
                synchronized (reservation) {
                    if (!compareAndSetNodeAt(currentTable, index, null, reservation)) {
                        continue;
                    }
                    result = installRemapped(currentTable, index, hash, key, initialIfAbsent, remappingFunction, false);
                }
                addCount(1L, ONE_NODE_BIN_LENGTH);
                return result;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final LongDoubleNode found;
            final boolean present;
            final double result;
            synchronized (first) {
                if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                    continue; // the bucket changed before we locked it: read it again
                }
                found = findOrLast(chainHead(first), hash, key);
                present = found.matches(hash, key);
                result = present
                        ? storeRemapped(found, key, remappingFunction)
                        : appendRemapped(found, hash, key, initialIfAbsent, remappingFunction);
            }
            recordRemap(present, false, found, first);
            return result;
        }
    }

    // ---- compute family, tier 2: a caller-chosen sentinel ----

    /**
     * Computes a new value from the key and its current value, which is {@code absentValue} if the key is absent;
     * the mapping is removed (or not made) if the function returns {@code absentValue} (compared by bit pattern).
     * Returns the new value, or {@code absentValue} if no mapping exists afterwards, which is also what a binding
     * tells "a mapping exists afterwards" from: a stored value never equals {@code absentValue} by bit pattern.
     * A mapping that holds {@code absentValue} is indistinguishable from absence inside the function. The function
     * runs once, under the bucket lock, so it must be short and must not update this map. The call allocates no
     * optional; the operation that tells absence from a value is {@link #computeEntryOptional}.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    protected double computeEntryValue(
            long key, double absentValue, LongDoubleToDoubleFunction remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            currentTable = allocatedTable(currentTable);
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                final ReservationNode reservation = new ReservationNode();
                final double result;
                synchronized (reservation) {
                    if (!compareAndSetNodeAt(currentTable, index, null, reservation)) {
                        continue;
                    }
                    result = installRemapped(currentTable, index, hash, key, absentValue, remappingFunction, true);
                }
                if (!sameValue(result, absentValue)) {
                    addCount(1L, ONE_NODE_BIN_LENGTH);
                }
                return result;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final LongDoubleNode found;
            final boolean present;
            final double result;
            synchronized (first) {
                if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                    continue; // the bucket changed before we locked it: read it again
                }
                found = findOrLast(chainHead(first), hash, key);
                present = found.matches(hash, key);
                result = present
                        ? remapPresent(currentTable, index, first, found, key, absentValue, remappingFunction)
                        : remapAbsent(found, hash, key, absentValue, remappingFunction);
            }
            recordRemap(present, sameValue(result, absentValue), found, first);
            return result;
        }
    }

    /**
     * If the key has a value, computes a new one from the key and the current value; the mapping is removed if the
     * function returns {@code absentValue} (compared by bit pattern). Returns the new value, or {@code absentValue}
     * if the key was absent (the function is then not called) or was removed. The function runs once, under the
     * bucket lock, so it must be short and must not update this map.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    protected double computeEntryIfPresentValue(
            long key, double absentValue, LongDoubleToDoubleFunction remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            if (isUnallocated(currentTable)) {
                return absentValue;
            }
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                return absentValue;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final LongDoubleNode found;
            final boolean present;
            final double result;
            synchronized (first) {
                if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                    continue; // the bucket changed before we locked it: read it again
                }
                found = findOrLast(chainHead(first), hash, key);
                present = found.matches(hash, key);
                result = present
                        ? remapPresent(currentTable, index, first, found, key, absentValue, remappingFunction)
                        : absentValue;
            }
            recordRemap(present, sameValue(result, absentValue), found, first);
            return result;
        }
    }

    // ---- compute family, tier 3: complete information, allocates ----

    /**
     * Computes a new value from the key and its current value, an empty optional if the key is absent; an empty
     * optional from the function removes the mapping (or makes none). Returns the new value, or an empty optional if
     * there is none. The call allocates optionals, at least one per call; the allocation-free sibling is
     * {@link #computeEntryValue(long, double, LongDoubleToDoubleFunction)}. The function runs once, under the
     * bucket lock, so it must be short and must not update this map.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    protected OptionalDouble computeEntryOptional(
            long key, LongObjectToObjectFunction<OptionalDouble, OptionalDouble> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            currentTable = allocatedTable(currentTable);
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                final ReservationNode reservation = new ReservationNode();
                final OptionalDouble result;
                synchronized (reservation) {
                    if (!compareAndSetNodeAt(currentTable, index, null, reservation)) {
                        continue;
                    }
                    result = installOptional(currentTable, index, hash, key, remappingFunction);
                }
                if (result.isPresent()) {
                    addCount(1L, ONE_NODE_BIN_LENGTH);
                }
                return result;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final LongDoubleNode found;
            final boolean present;
            final OptionalDouble result;
            synchronized (first) {
                if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                    continue; // the bucket changed before we locked it: read it again
                }
                found = findOrLast(chainHead(first), hash, key);
                present = found.matches(hash, key);
                result = present
                        ? optionalPresent(currentTable, index, first, found, key, remappingFunction)
                        : optionalAbsent(found, hash, key, remappingFunction);
            }
            recordRemap(present, result.isEmpty(), found, first);
            return result;
        }
    }

    /**
     * Views the head of a locked bucket as the first node of this map's chain. The head of a bucket this thread has
     * locked and found unchanged is a chain node, with one exception: a reservation held by this very thread, a
     * function that updates the map it is running in, which {@code rejectReservation} turns into an exception. A tree
     * bin cannot be there, because this map never treeifies.
     */
    private static HashNode chainHead(HashNode first) {
        rejectReservation(first);
        return first;
    }
    // ---- size, iteration, whole-map operations ----

    /**
     * Returns the number of entries; an estimate while other threads update the map.
     */
    protected int entryCount() {
        return countAsInt(sumCount());
    }

    /**
     * Returns the number of entries as a long; an estimate while other threads update the map. Both counts exist
     * because the collection interfaces differ in which of the two they ask for.
     */
    protected long longEntryCount() {
        return Math.max(sumCount(), 0L); // ignore transient negative values
    }

    /**
     * Returns whether the map has no entries; an estimate while other threads update the map.
     */
    protected boolean hasNoEntries() {
        return sumCount() <= 0L; // ignore transient negative values
    }

    /**
     * Removes every entry; a concurrent reader may see some removed and some not.
     */
    protected void clearEntries() {
        clearTable();
    }

    /**
     * Performs the action on every entry, in no particular order; weakly consistent, as the iterators are. The action
     * runs outside any bucket lock, once per entry seen.
     */
    protected void forEachEntry(LongDoubleConsumer action) {
        Objects.requireNonNull(action, "action");
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            final LongDoubleNode valued = boundary(node);
            action.accept(valued.key, valued.value);
            node = traverser.advance();
        }
    }

    /**
     * Tests every entry, in no particular order, until the predicate returns false; weakly consistent, as the
     * iterators are. Returns true if the predicate accepted every entry seen (the walk ran to the end), false if it
     * stopped the walk. The predicate runs outside any bucket lock, once per entry seen.
     */
    protected boolean forEachEntryWhile(LongDoublePredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            final LongDoubleNode valued = boundary(node);
            if (!predicate.test(valued.key, valued.value)) {
                return false;
            }
            node = traverser.advance();
        }
        return true;
    }

    /**
     * Removes every entry the predicate accepts; returns whether any was removed. The predicate runs outside any
     * bucket lock, once per entry seen, and the entry is removed through the conditional
     * {@link #removeEntry(long, double)}, so an entry another thread changed in the meantime stays.
     */
    protected boolean removeEntriesIf(LongDoublePredicate filter) {
        Objects.requireNonNull(filter, "filter");
        boolean changed = false;
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            final LongDoubleNode valued = boundary(node);
            final long key = valued.key;
            final double value = valued.value; // volatile: read exactly once, so the test and the removal agree
            if (filter.test(key, value) && removeEntry(key, value)) {
                changed = true;
            }
            node = traverser.advance();
        }
        return changed;
    }

    /**
     * Replaces the value of every entry by the result of the function applied to its key and value. The function
     * runs outside any bucket lock, once per entry seen; the new value is entered through the conditional
     * {@link #replaceEntry(long, double, double)}, and if another thread changed the value meanwhile the function is
     * applied again to the fresh value, as the JDK's {@code replaceAll} does, so it may run more than once for a
     * contended key.
     */
    protected void replaceAllEntries(LongDoubleToDoubleFunction function) {
        Objects.requireNonNull(function, "function");
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            final LongDoubleNode valued = boundary(node);
            replaceByFunction(valued.key, valued.value, function);
            node = traverser.advance();
        }
    }

    private void replaceByFunction(long key, double seen, LongDoubleToDoubleFunction function) {
        double old = seen;
        while (true) {
            if (replaceEntry(key, old, function.applyAsDouble(key, old))) {
                return;
            }
            final LongDoubleNode current = nodeOf(key);
            if (current == null) {
                return;
            }
            old = current.value;
        }
    }

    /**
     * Returns an iterator over the keys, in no particular order, without boxing them; it cannot remove.
     */
    protected PrimitiveIterator.OfLong newKeyIterator() {
        @Nullable final HashNode[] walkedTable = tableToWalk();
        return new LongKeyIterator(walkedTable, walkedTable.length, 0, walkedTable.length);
    }

    /**
     * Returns an iterator over the values, in no particular order, without boxing them; it cannot remove.
     */
    protected PrimitiveIterator.OfDouble newValueIterator() {
        @Nullable final HashNode[] walkedTable = tableToWalk();
        return new LongDoubleValueIterator(walkedTable, walkedTable.length, 0, walkedTable.length);
    }

    /**
     * Returns a spliterator over the keys, in no particular order, without boxing them; weakly consistent, it never
     * throws {@code ConcurrentModificationException}. Its size estimate is the size of the map at this call.
     */
    protected Spliterator.OfLong newKeySpliterator() {
        @Nullable final HashNode[] walkedTable = tableToWalk();
        return new LongKeySpliterator(
                walkedTable, walkedTable.length, 0, walkedTable.length, Math.max(sumCount(), 0L));
    }

    /**
     * Returns a spliterator over the values, in no particular order, without boxing them; weakly consistent, it never
     * throws {@code ConcurrentModificationException}. Its size estimate is the size of the map at this call.
     */
    protected Spliterator.OfDouble newValueSpliterator() {
        @Nullable final HashNode[] walkedTable = tableToWalk();
        return new LongDoubleValueSpliterator(
                walkedTable, walkedTable.length, 0, walkedTable.length, Math.max(sumCount(), 0L));
    }

    /**
     * Returns a spliterator over what {@code mapper} returns for each key with its value, in no particular order,
     * without boxing them and without an entry object; weakly consistent, it never throws
     * {@code ConcurrentModificationException}. Its size estimate is the size of the map at this call. The function is
     * called during the traversal, once for each mapping met, outside any lock.
     */
    protected <T> Spliterator<T> newMappedSpliterator(LongDoubleToObjectFunction<? extends T> mapper) {
        @Nullable final HashNode[] walkedTable = tableToWalk();
        return new LongDoubleMappedSpliterator<>(
                walkedTable, walkedTable.length, 0, walkedTable.length, Math.max(sumCount(), 0L), mapper);
    }

    /**
     * Returns the hash code of the map: the sum, over its entries, of the key's {@code Long.hashCode} XOR the
     * value's {@code Double.hashCode}, which is what a {@code Map<Long, Double>} with the same entries
     * returns. The hash code and the text ({@link #entriesToString}) are operations of the base because they are
     * computed from the entries and belong to no single interface.
     */
    protected int entriesHashCode() {
        int total = 0;
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            final LongDoubleNode valued = boundary(node);
            total += Long.hashCode(valued.key) ^ Double.hashCode(valued.value);
            node = traverser.advance();
        }
        return total;
    }

    /**
     * Returns the entries as {@code {key=value, key=value}}, in no particular order, as a {@code Map} does.
     */
    protected String entriesToString() {
        final StringBuilder text = new StringBuilder();
        text.append('{');
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            final LongDoubleNode valued = boundary(node);
            text.append(valued.key).append('=').append(valued.value);
            node = traverser.advance();
            if (node != null) {
                text.append(", ");
            }
        }
        return text.append('}').toString();
    }

    /**
     * Returns whether {@code that} has the same entries as this map (values equal by bit pattern), in both
     * directions. Misleading if either map is updated during the call. Which other objects a map is equal to is the
     * decision of the binding; this is the comparison of entries it builds on.
     */
    protected boolean hasSameEntriesAs(AbstractLongDoubleConcurrentHashMap that) {
        return hasAllEntriesOf(that) && that.hasAllEntriesOf(this);
    }

    /**
     * Returns whether every entry of {@code that} is in this map with the same value.
     */
    private boolean hasAllEntriesOf(AbstractLongDoubleConcurrentHashMap that) {
        final Traverser traverser = that.newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            final LongDoubleNode theirs = boundary(node);
            final LongDoubleNode mine = nodeOf(theirs.key);
            if (mine == null || !sameValue(mine.value, theirs.value)) {
                return false;
            }
            node = traverser.advance();
        }
        return true;
    }

    // ---- serialization ----

    /**
     * Writes the number of entries, then for each entry a {@code true}, the key and the value, and a {@code false}
     * that ends the list. It is the serial form of this library's maps: the proxy of a subclass writes the table
     * policy first and calls this method after it, and {@link #readEntries} reads what this method wrote. The number
     * is a hint that may be stale when other threads update the map during the write; the {@code false} ends the
     * list, because no key or value of a primitive map could mark its end.
     *
     * @param stream the stream of the proxy of the subclass
     * @throws IOException if the stream cannot be written
     */
    protected void writeEntries(ObjectOutputStream stream) throws IOException {
        stream.writeLong(longEntryCount());
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            final LongDoubleNode valued = boundary(node);
            stream.writeBoolean(true);
            stream.writeLong(valued.key);
            stream.writeDouble(valued.value);
            node = traverser.advance();
        }
        stream.writeBoolean(false);
    }

    /**
     * Reads what {@link #writeEntries} wrote into this map. The map must be newly built, with the table policy that
     * the proxy read, and empty; it must not yet be visible to another thread, and this method is called once. It is
     * the serial form of this library's maps.
     *
     * @param stream the stream of the proxy of the subclass
     * @throws IOException if the stream cannot be read or holds a negative size
     * @throws IllegalStateException if this map is not empty
     */
    protected void readEntries(ObjectInputStream stream) throws IOException {
        final long present = sumCount();
        if (present != 0L) {
            throw new IllegalStateException(
                    "readEntries needs a newly built, empty map, but this map holds " + present + " entries");
        }
        final long serializedSize = stream.readLong();
        if (serializedSize < 0L) {
            throw new InvalidObjectException("serialized size must not be negative, but was " + serializedSize);
        }
        while (stream.readBoolean()) {
            final long key = stream.readLong();
            final double value = stream.readDouble();
            putEntry(key, value, false);
        }
    }
}
