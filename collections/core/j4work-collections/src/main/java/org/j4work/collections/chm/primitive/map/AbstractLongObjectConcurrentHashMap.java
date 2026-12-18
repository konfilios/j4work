// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.map;

import static org.j4work.collections.chm.internal.bin.NodeHash.isForwardingHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.isNormalHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.spreadHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.tableIndex;
import static org.j4work.collections.chm.internal.bin.TableAccess.compareAndSetNodeAt;
import static org.j4work.collections.chm.internal.bin.TableAccess.nodeAt;
import static org.j4work.collections.chm.primitive.map.LongObjectListBin.*;
import static org.j4work.collections.chm.primitive.map.LongObjectNode.boundary;
import static org.j4work.collections.chm.primitive.map.LongObjectNode.boundaryOrNull;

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
import org.j4work.function.LongObjectConsumer;
import org.j4work.function.LongObjectToObjectFunction;
import org.j4work.function.LongObjectPredicate;
import java.util.Iterator;
import java.util.Objects;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.function.BiFunction;
import java.util.function.LongFunction;
import org.jspecify.annotations.Nullable;

/**
 * The machinery of the concurrent hash maps from {@code long} keys to object values, on the shared core, and nothing
 * else: every operation is a {@code protected} method, and the only public instance method the class declares is {@code
 * policy()}, which no collection interface names, so a binding (a subclass that adds the public methods of one
 * interface) can declare any signature of that interface without a clash. The binding of this library is {@link
 * LongObjectConcurrentHashMap}.
 *
 * <p>Values are never null, and that is what lets one call report both whether a key was present and what its value
 * was: an operation that returns a value returns null for an absent key, so a binding converts the outcome to the
 * return type of its interface without a second lookup.
 *
 * <p>The class offers more operations than any one map interface has methods, on purpose: together they cover what
 * the map interfaces ask for in one form or another, so that a binding to any map interface is a list of one-line
 * methods and no binding repeats an algorithm of the table. The map class of this library, the Eclipse Collections
 * adapter and the fastutil adapter are three such bindings. The operations on entries carry {@code Entry} or
 * {@code Entries} in their names and every operation is {@code protected}, so that no name or signature of an
 * interface can clash with them.
 *
 * <p>The layer is a {@code LongObjectNode}, which holds the {@code long} key, and the bucket walks compare keys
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
 *   <li><b>Read path:</b> lock-free; one cast to {@code LongObjectNode} per node visited.</li>
 *   <li><b>Write path:</b> a bucket lock on the first node, as in the generic map.</li>
 *   <li><b>Memory:</b> one {@code LongObjectNode} per entry, no boxed key; the base and the binding add no field.</li>
 *   <li><b>Ordering, iteration consistency:</b> as for the core; iterators are weakly consistent.</li>
 *   <li><b>size():</b> the core's striped count.</li>
 *   <li><b>Resize behaviour:</b> the core's cooperative transfer.</li>
 * </ul>
 *
 * @param <V> the value type; values are never null
 */
public abstract class AbstractLongObjectConcurrentHashMap<V> extends PrimitiveMapTable {

    /**
     * Creates an empty map with the default initial capacity.
     */
    protected AbstractLongObjectConcurrentHashMap() {
        super();
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing.
     */
    protected AbstractLongObjectConcurrentHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty map with the initial table length of the given table policy.
     */
    protected AbstractLongObjectConcurrentHashMap(TablePolicy policy) {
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
    protected AbstractLongObjectConcurrentHashMap(int initialCapacity, TablePolicy policy) {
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
     * Returns the value of the key, or null if the key is not in the map; the lookup.
     */
    @Nullable
    protected V findEntryValue(long key) {
        final LongObjectNode<V> node = nodeOf(key);
        return node == null ? null : node.value;
    }

    /**
     * Returns the value of the key, or {@code defaultValue} if the key is not in the map.
     */
    @Nullable
    protected V findEntryValue(long key, @Nullable V defaultValue) {
        final LongObjectNode<V> node = nodeOf(key);
        return node == null ? defaultValue : node.value;
    }

    /**
     * Returns whether the key is in the map.
     */
    protected boolean containsEntry(long key) {
        return nodeOf(key) != null;
    }

    /**
     * Returns whether some key is mapped to a value equal to {@code value}; a scan of the whole table.
     */
    protected boolean containsEntryValue(Object value) {
        Objects.requireNonNull(value, "value");
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            final LongObjectNode<V> valued = boundary(node);
            if (Objects.equals(value, valued.value)) {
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
    private LongObjectNode<V> nodeOf(long key) {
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
        LongObjectNode<V> node = boundary(first);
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
     * Counts what a remapping did, after the lock is released: a present key whose result is the sentinel (null) was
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
     * Associates the value with the key, or with the existing key's value only if {@code onlyIfAbsent} is false;
     * returns the previous value, or null if the key had none (and the value was entered).
     */
    @Nullable
    protected V putEntry(long key, V value, boolean onlyIfAbsent) {
        Objects.requireNonNull(value, "value");
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            currentTable = allocatedTable(currentTable);
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                if (fillEmptyBucket(currentTable, index, new LongObjectNode<>(hash, key, value, null))) {
                    return null;
                }
                continue;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final LongObjectNode<V> found;
            final boolean present;
            final V previous;
            synchronized (first) {
                if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                    continue; // the bucket changed before we locked it: read it again
                }
                found = findOrLast(chainHead(first), hash, key);
                present = found.matches(hash, key);
                previous = settlePut(found, present, hash, key, value, onlyIfAbsent);
            }
            if (!present) {
                recordAppend(found, first);
            }
            return previous;
        }
    }

    // ---- removal and replacement ----

    /**
     * Removes the key; returns its value, or null if the key was not in the map.
     */
    @Nullable
    protected V removeEntry(long key) {
        return replaceNode(key, null, null);
    }

    /**
     * Removes the key if it is mapped to a value equal to {@code expectedValue}; returns the removed value, or null
     * if nothing was removed.
     */
    @Nullable
    protected V removeEntry(long key, Object expectedValue) {
        Objects.requireNonNull(expectedValue, "value");
        return replaceNode(key, null, expectedValue);
    }

    /**
     * Replaces the value of the key if it has one; returns the previous value, or null if the key was absent.
     */
    @Nullable
    protected V replaceEntry(long key, V newValue) {
        Objects.requireNonNull(newValue, "value");
        return replaceNode(key, newValue, null);
    }

    /**
     * Replaces the value of the key by {@code newValue} if it is {@code oldValue}; returns the previous value, or
     * null if nothing was replaced.
     */
    @Nullable
    protected V replaceEntry(long key, V oldValue, V newValue) {
        Objects.requireNonNull(oldValue, "oldValue");
        Objects.requireNonNull(newValue, "newValue");
        return replaceNode(key, newValue, oldValue);
    }

    /**
     * The implementation of the four operations above: replaces the value of the key by {@code value}, only if its
     * current value is {@code expected} when that is non-null; removes the mapping if {@code value} is null.
     *
     * @return the previous value, or null if nothing was changed
     */
    @Nullable
    private V replaceNode(long key, @Nullable V value, @Nullable Object expected) {
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            if (isUnallocated(currentTable)) {
                return null;
            }
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                return null;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final boolean present;
            final V previous;
            synchronized (first) {
                if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                    continue; // the bucket changed before we locked it: read the bucket again
                }
                final LongObjectNode<V> node = find(chainHead(first), hash, key);
                present = accepts(node, expected);
                previous = settleReplace(currentTable, index, first, node, present, value);
            }
            // only a removal changes the size; an in-place replacement leaves the count alone
            if (present && value == null) {
                addCount(-1L, NO_RESIZE_CHECK);
            }
            return previous;
        }
    }

    // ---- compute family ----

    /**
     * If the key has no value, computes one with the function and enters it unless it is null; returns the value the
     * key has afterwards (null if the function returned null). The function runs once, under the bucket lock, so it
     * must be short and must not update this map.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    @Nullable
    protected V computeEntryIfAbsent(long key, LongFunction<? extends @Nullable V> mappingFunction) {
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
                final V result;
                synchronized (reservation) {
                    if (!compareAndSetNodeAt(currentTable, index, null, reservation)) {
                        continue;
                    }
                    result = installComputed(currentTable, index, hash, key, mappingFunction);
                }
                if (result != null) {
                    addCount(1L, ONE_NODE_BIN_LENGTH);
                }
                return result;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            // a present key is answered without the lock
            final LongObjectNode<V> existing = nodeOf(key);
            if (existing != null) {
                return existing.value;
            }
            final LongObjectNode<V> found;
            final boolean present;
            final V result;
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
            recordRemap(present, result == null, found, first);
            return result;
        }
    }

    /**
     * If the key has a value, computes a new one from the key and the current value; the mapping is removed if the
     * function returns null. Returns the new value, or null if the key was absent or was removed. The function runs
     * once, under the bucket lock, so it must be short and must not update this map.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    @Nullable
    protected V computeEntryIfPresent(
            long key, LongObjectToObjectFunction<? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            if (isUnallocated(currentTable)) {
                return null;
            }
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                return null;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final LongObjectNode<V> found;
            final boolean present;
            final V result;
            synchronized (first) {
                if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                    continue; // the bucket changed before we locked it: read it again
                }
                found = findOrLast(chainHead(first), hash, key);
                present = found.matches(hash, key);
                result = present
                        ? remapPresent(currentTable, index, first, found, key, remappingFunction)
                        : null;
            }
            recordRemap(present, result == null, found, first);
            return result;
        }
    }

    /**
     * Computes a new value from the key and its current value, which is null if the key is absent; the mapping is
     * removed (or not made) if the function returns null. Returns the new value, or null if there is none. The
     * function runs once, under the bucket lock, so it must be short and must not update this map.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    @Nullable
    protected V computeEntry(
            long key, LongObjectToObjectFunction<? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            currentTable = allocatedTable(currentTable);
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                final ReservationNode reservation = new ReservationNode();
                final V result;
                synchronized (reservation) {
                    if (!compareAndSetNodeAt(currentTable, index, null, reservation)) {
                        continue;
                    }
                    result = installRemapped(currentTable, index, hash, key, remappingFunction);
                }
                if (result != null) {
                    addCount(1L, ONE_NODE_BIN_LENGTH);
                }
                return result;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final LongObjectNode<V> found;
            final boolean present;
            final V result;
            synchronized (first) {
                if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                    continue; // the bucket changed before we locked it: read it again
                }
                found = findOrLast(chainHead(first), hash, key);
                present = found.matches(hash, key);
                result = present
                        ? remapPresent(currentTable, index, first, found, key, remappingFunction)
                        : remapAbsent(found, hash, key, remappingFunction);
            }
            recordRemap(present, result == null, found, first);
            return result;
        }
    }

    /**
     * If the key has no value, associates it with {@code value}; otherwise replaces its value by the result of the
     * function applied to the old value and {@code value}, or removes the mapping if that is null. Returns the new
     * value, or null if the mapping was removed. The function runs once, under the bucket lock, so it must be short
     * and must not update this map.
     */
    @Nullable
    protected V mergeEntry(long key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        final int hash = spreadHash(Long.hashCode(key));
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            currentTable = allocatedTable(currentTable);
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                if (fillEmptyBucket(currentTable, index, new LongObjectNode<>(hash, key, value, null))) {
                    return value;
                }
                continue;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final LongObjectNode<V> found;
            final boolean present;
            final V result;
            synchronized (first) {
                if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                    continue; // the bucket changed before we locked it: read it again
                }
                found = findOrLast(chainHead(first), hash, key);
                present = found.matches(hash, key);
                result = present
                        ? mergePresent(currentTable, index, first, found, value, remappingFunction)
                        : appendValue(found, hash, key, value);
            }
            recordRemap(present, result == null, found, first);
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
     * Performs the action on every entry, in no particular order; weakly consistent, as the iterators are.
     */
    protected void forEachEntry(LongObjectConsumer<? super V> action) {
        Objects.requireNonNull(action, "action");
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            final LongObjectNode<V> valued = boundary(node);
            action.accept(valued.key, valued.value);
            node = traverser.advance();
        }
    }

    /**
     * Tests every entry, in no particular order, until the predicate returns false; weakly consistent, as the
     * iterators are. Returns true if the predicate accepted every entry seen (the walk ran to the end), false if it
     * stopped the walk. The predicate runs outside any bucket lock, once per entry seen.
     */
    protected boolean forEachEntryWhile(LongObjectPredicate<? super V> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            final LongObjectNode<V> valued = boundary(node);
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
     * {@link #removeEntry(long, Object)}, so an entry another thread changed in the meantime stays.
     */
    protected boolean removeEntriesIf(LongObjectPredicate<? super V> filter) {
        Objects.requireNonNull(filter, "filter");
        boolean changed = false;
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            final LongObjectNode<V> valued = boundary(node);
            final long key = valued.key;
            final V value = valued.value; // volatile: read exactly once, so the test and the removal see the same value
            if (filter.test(key, value) && removeEntry(key, value) != null) {
                changed = true;
            }
            node = traverser.advance();
        }
        return changed;
    }

    /**
     * Replaces the value of every entry by the result of the function applied to its key and value. The function
     * runs outside any bucket lock, once per entry seen; the new value is entered through the conditional
     * {@link #replaceEntry(long, Object, Object)}, and if another thread changed the value meanwhile the function is
     * applied again to the fresh value, as the JDK's {@code replaceAll} does, so it may run more than once for a
     * contended key.
     */
    protected void replaceAllEntries(LongObjectToObjectFunction<? super V, ? extends V> function) {
        Objects.requireNonNull(function, "function");
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            final LongObjectNode<V> valued = boundary(node);
            replaceByFunction(valued.key, valued.value, function);
            node = traverser.advance();
        }
    }

    private void replaceByFunction(long key, V seen, LongObjectToObjectFunction<? super V, ? extends V> function) {
        V old = seen;
        while (true) {
            if (replaceEntry(key, old, function.apply(key, old)) != null) {
                return;
            }
            final LongObjectNode<V> current = nodeOf(key);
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
     * Returns an iterator over the values, in no particular order; it cannot remove.
     */
    protected Iterator<V> newValueIterator() {
        @Nullable final HashNode[] walkedTable = tableToWalk();
        return new LongObjectValueIterator<>(walkedTable, walkedTable.length, 0, walkedTable.length);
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
     * Returns a spliterator over the values, in no particular order; weakly consistent, it never throws
     * {@code ConcurrentModificationException}. Its size estimate is the size of the map at this call.
     */
    protected Spliterator<V> newValueSpliterator() {
        @Nullable final HashNode[] walkedTable = tableToWalk();
        return new LongObjectValueSpliterator<>(
                walkedTable, walkedTable.length, 0, walkedTable.length, Math.max(sumCount(), 0L));
    }

    /**
     * Returns a spliterator over what {@code mapper} returns for each key with its value, in no particular order,
     * without an entry object; weakly consistent, it never throws {@code ConcurrentModificationException}. Its size
     * estimate is the size of the map at this call. The function is called during the traversal, once for each
     * mapping met, outside any lock.
     */
    protected <T> Spliterator<T> newMappedSpliterator(LongObjectToObjectFunction<? super V, ? extends T> mapper) {
        @Nullable final HashNode[] walkedTable = tableToWalk();
        return new LongObjectMappedSpliterator<>(
                walkedTable, walkedTable.length, 0, walkedTable.length, Math.max(sumCount(), 0L), mapper);
    }

    /**
     * Returns the hash code of the map: the sum, over its entries, of the key's {@code Long.hashCode} XOR the
     * value's {@code hashCode}, which is what a {@code Map<Long, V>} with the same entries returns. The hash code
     * and the text ({@link #entriesToString}) are operations of the base because they are computed from the entries
     * and belong to no single interface.
     */
    protected int entriesHashCode() {
        int total = 0;
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            final LongObjectNode<V> valued = boundary(node);
            total += Long.hashCode(valued.key) ^ valued.value.hashCode();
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
            final LongObjectNode<V> valued = boundary(node);
            final V value = valued.value; // volatile: read exactly once
            text.append(valued.key).append('=').append(value == this ? "(this Map)" : value);
            node = traverser.advance();
            if (node != null) {
                text.append(", ");
            }
        }
        return text.append('}').toString();
    }

    /**
     * Returns whether {@code that} has the same entries as this map, in both directions. Misleading if either map is
     * updated during the call. Which other objects a map is equal to is the decision of the binding; this is the
     * comparison of entries it builds on.
     */
    protected boolean hasSameEntriesAs(AbstractLongObjectConcurrentHashMap<?> that) {
        return hasAllEntriesOf(that) && that.hasAllEntriesOf(this);
    }

    /**
     * Returns whether every entry of {@code that} is in this map with an equal value.
     */
    private boolean hasAllEntriesOf(AbstractLongObjectConcurrentHashMap<?> that) {
        final Traverser traverser = that.newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            final LongObjectNode<?> theirs = LongObjectNode.boundary(node);
            final V mine = findEntryValue(theirs.key);
            if (mine == null || !Objects.equals(mine, theirs.value)) {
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
            final LongObjectNode<V> valued = boundary(node);
            stream.writeBoolean(true);
            stream.writeLong(valued.key);
            stream.writeObject(valued.value);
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
     * @throws IOException if the stream cannot be read, holds a negative size or a null value
     * @throws ClassNotFoundException if the class of a value cannot be found
     * @throws IllegalStateException if this map is not empty
     */
    protected void readEntries(ObjectInputStream stream) throws IOException, ClassNotFoundException {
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
            // the stream's value type is the one this map was written with
            @SuppressWarnings("unchecked") final V value = (V) stream.readObject();
            if (value == null) {
                throw new InvalidObjectException(
                        "the value of the key " + key + " is null, but a map holds no null value");
            }
            putEntry(key, value, false);
        }
    }
}
