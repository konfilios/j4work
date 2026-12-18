// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.set;

import static org.j4work.collections.chm.internal.bin.NodeHash.isForwardingHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.isNormalHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.spreadHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.tableIndex;
import static org.j4work.collections.chm.internal.bin.TableAccess.compareAndSetNodeAt;
import static org.j4work.collections.chm.internal.bin.TableAccess.nodeAt;
import static org.j4work.collections.chm.primitive.set.LongSetListBin.*;
import static org.j4work.collections.chm.primitive.set.LongSetNode.boundary;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.primitive.LongKeyIterator;
import org.j4work.collections.chm.internal.primitive.LongKeySpliterator;
import org.j4work.collections.chm.internal.table.ElementNode;
import org.j4work.collections.chm.internal.table.HashNode;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.j4work.collections.chm.internal.table.Traverser;
import java.util.Objects;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import org.jspecify.annotations.Nullable;

/**
 * The base of {@link LongConcurrentHashSet}: it forwards the constructors to the table class of this package,
 * publishes the table policy and holds the operations on the elements, as protected methods named after the element.
 * It declares no field. It is not itself {@code Serializable}: a subclass that is to be serializable declares that
 * and brings its own serial form. The pattern: a private {@code writeReplace} returns a proxy of the subclass's own;
 * the proxy writes {@link #policy()} with {@code writeObject} and then the elements through {@link #writeElements};
 * its {@code readResolve} builds the subclass with the policy that it read and fills it with {@link #readElements}.
 * Because the proxy is another class, the subclass gives it access to the two protected methods through methods of
 * its own package.
 *
 * <p>The operations are the ones the set interfaces ask for in one form or another, so that a binding to any set
 * interface is a list of one-line methods and no binding repeats an algorithm of the table. The set class of this
 * library, the Eclipse Collections adapter and the fastutil adapter are three such bindings. The names carry
 * {@code Element} or {@code Elements} and every operation is {@code protected}, so that no name or signature of an
 * interface can clash with them.
 *
 * <p>This class is public so that the collections of this library, which live in several packages and modules, can
 * extend it. A subclass, also one in another module, adds the methods of one collection interface by calling the
 * protected operations below. Subclassing it is allowed and is at the subclasser's own risk: its protected members and
 * its behaviour under overriding are outside the stability promise. The table this class is built on is a class of a
 * package that the module does not export; the members inherited from it are not part of the published API, and a
 * subclass that uses them may break in any release.
 */
public abstract class AbstractLongConcurrentHashSet extends PrimitiveSetTable {

    /**
     * Creates a base with the default initial capacity.
     */
    protected AbstractLongConcurrentHashSet() {
        super();
    }

    /**
     * Creates a base that can take about {@code initialCapacity} elements without resizing.
     */
    protected AbstractLongConcurrentHashSet(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates a base with the initial table length of the given table policy.
     */
    protected AbstractLongConcurrentHashSet(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates a base that can take about {@code initialCapacity} elements without resizing and decides by the given
     * table policy. The first table is sized for the capacity at the growth load factor of the policy, so the
     * elements fit before the table first doubles.
     *
     * @param initialCapacity the number of elements to accommodate
     * @param policy the variation points of the table
     * @throws IllegalArgumentException if the capacity is negative
     */
    protected AbstractLongConcurrentHashSet(int initialCapacity, TablePolicy policy) {
        super(initialCapacity, policy.growthLoadFactor(), 1, policy);
    }

    /**
     * Returns the variation points this table was built with.
     */
    public TablePolicy policy() {
        return policy;
    }

    // ---- membership ----

    /**
     * Returns whether the element is in the set. Lock-free; allocates nothing.
     */
    protected boolean containsElement(long element) {
        final int hash = hashOf(element);
        @Nullable final HashNode[] currentTable = table; // volatile: read exactly once
        if (currentTable == null || currentTable.length == 0) {
            return false;
        }
        final HashNode first = nodeAt(currentTable, tableIndex(hash, currentTable.length));
        if (first == null) {
            return false;
        }
        if (!isNormalHash(first.hash)) {
            // a control head answers find itself; the element is boxed here, on the rare path of a table in transfer
            return first.find(hash, element) != null;
        }
        return LongSetListBin.contains(first, hash, element);
    }

    private int hashOf(long element) {
        return spreadHash(Long.hashCode(element));
    }

    // ---- insertion ----

    /**
     * Adds the element if it is not present; returns whether the set changed. Allocates one node when it adds.
     */
    protected boolean addElement(long element) {
        final int hash = hashOf(element);
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            currentTable = allocatedTable(currentTable);
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                if (fillEmptyBucket(currentTable, index, new LongSetNode(hash, element, null))) {
                    return true;
                }
                continue;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            if (first.hash == hash && boundary(first).hasKey(element)) {
                return false; // the first node is the element: no lock needed to say so
            }
            final LongSetNode found;
            final boolean added;
            synchronized (first) {
                if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                    continue; // the bucket changed before we locked it: read it again
                }
                found = findOrLast(chainHead(first), hash, element);
                added = appendIfAbsent(found, hash, element);
            }
            if (added) {
                addCount(1L, appendBinLength(!found.isSameNodeAs(first)));
            }
            return added;
        }
    }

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


    // ---- removal ----

    /**
     * Removes the element if it is present; returns whether the set changed.
     */
    protected boolean removeElement(long element) {
        final int hash = hashOf(element);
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
            final boolean removed;
            synchronized (first) {
                if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                    continue; // the bucket changed before we locked it: read the bucket again
                }
                removed = removeIfPresent(currentTable, index, chainHead(first), hash, element);
            }
            // a removal cannot make the table too small a count, so it asks for no resize check
            if (removed) {
                addCount(-1L, NO_RESIZE_CHECK);
            }
            return removed;
        }
    }

    /**
     * Removes the elements that satisfy the predicate, one at a time (not atomically); returns whether any element
     * was removed. The predicate runs outside any bucket lock, once per element seen.
     */
    protected boolean removeElementsIf(LongPredicate filter) {
        Objects.requireNonNull(filter, "filter");
        boolean changed = false;
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            final long element = boundary(node).key;
            if (filter.test(element) && removeElement(element)) {
                changed = true;
            }
            node = traverser.advance();
        }
        return changed;
    }

    /**
     * Removes every element; a concurrent reader may see some removed and some not.
     */
    protected void clearElements() {
        clearTable();
    }

    // ---- size ----

    /**
     * Returns the number of elements as a long; an estimate while other threads update the set.
     */
    protected long longElementCount() {
        return Math.max(sumCount(), 0L); // ignore transient negative values
    }

    /**
     * Returns whether the set has no elements; an estimate while other threads update the set.
     */
    protected boolean hasNoElements() {
        return sumCount() <= 0L; // ignore transient negative values
    }

    // ---- traversal ----

    /**
     * Performs the action on every element, in no particular order; weakly consistent, as the iterator is. The action
     * runs outside any bucket lock, once per element seen.
     */
    protected void forEachElement(LongConsumer action) {
        Objects.requireNonNull(action, "action");
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            action.accept(boundary(node).key);
            node = traverser.advance();
        }
    }

    /**
     * Tests every element, in no particular order, until the predicate returns false; weakly consistent, as the
     * iterator is. Returns true if the predicate accepted every element seen (the walk ran to the end), false if it
     * stopped the walk. The predicate runs outside any bucket lock, once per element seen.
     */
    protected boolean forEachElementWhile(LongPredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            if (!predicate.test(boundary(node).key)) {
                return false;
            }
            node = traverser.advance();
        }
        return true;
    }

    /**
     * Returns an iterator over the elements, in no particular order, without boxing them; weakly consistent, it
     * never throws {@code ConcurrentModificationException}, and it cannot remove.
     */
    protected PrimitiveIterator.OfLong newElementIterator() {
        @Nullable final HashNode[] walkedTable = tableToWalk();
        return new LongKeyIterator(walkedTable, walkedTable.length, 0, walkedTable.length);
    }

    /**
     * Returns a spliterator over the elements, in no particular order, without boxing them; weakly consistent, it never
     * throws {@code ConcurrentModificationException}. Its size estimate is the size of the set at this call.
     */
    protected Spliterator.OfLong newElementSpliterator() {
        @Nullable final HashNode[] walkedTable = tableToWalk();
        return new LongKeySpliterator(
                walkedTable, walkedTable.length, 0, walkedTable.length, Math.max(sumCount(), 0L));
    }

    // ---- Object methods ----

    /**
     * Returns the sum of {@code Long.hashCode} of the elements, which is what a {@code Set<Long>} with the same
     * elements returns.
     */
    protected int elementsHashCode() {
        int total = 0;
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            total += Long.hashCode(boundary(node).key);
            node = traverser.advance();
        }
        return total;
    }

    /**
     * Returns the elements as {@code [e1, e2]}, in no particular order, as a {@code Set} does.
     */
    protected String elementsToString() {
        final StringBuilder text = new StringBuilder();
        text.append('[');
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            text.append(boundary(node).key);
            node = traverser.advance();
            if (node != null) {
                text.append(", ");
            }
        }
        return text.append(']').toString();
    }

    /**
     * Returns whether the other set has exactly the elements of this one. Misleading if either set is updated during
     * the call.
     */
    protected boolean hasSameElementsAs(AbstractLongConcurrentHashSet that) {
        return containsEveryElementOf(that) && that.containsEveryElementOf(this);
    }

    private boolean containsEveryElementOf(AbstractLongConcurrentHashSet that) {
        final PrimitiveIterator.OfLong iterator = that.newElementIterator();
        while (iterator.hasNext()) {
            if (!containsElement(iterator.nextLong())) {
                return false;
            }
        }
        return true;
    }

    // ---- internals ----

    /**
     * Views the head of a locked bucket as the first node of this set's chain. The head of a bucket this thread has
     * locked and found unchanged is a chain node; a reservation cannot be there, because a set runs no function under
     * the lock, and {@code rejectReservation} says so if the core ever disagrees. A tree bin cannot be there, because
     * this set never treeifies.
     */
    private static HashNode chainHead(HashNode first) {
        rejectReservation(first);
        return first;
    }

    // ---- serialization ----

    /**
     * Writes the number of elements, then for each element a {@code true} and the element, and a {@code false} that
     * ends the list. It is the serial form of this library's sets: the proxy of a subclass writes the table policy
     * first and calls this method after it, and {@link #readElements} reads what this method wrote. The number is a
     * hint that may be stale when other threads update the set during the write; the {@code false} ends the list,
     * because no element of a primitive set could mark its end.
     *
     * @param stream the stream of the proxy of the subclass
     * @throws IOException if the stream cannot be written
     */
    protected void writeElements(ObjectOutputStream stream) throws IOException {
        stream.writeLong(longElementCount());
        final Traverser traverser = newTraverser();
        ElementNode node = traverser.advance();
        while (node != null) {
            stream.writeBoolean(true);
            stream.writeLong(boundary(node).key);
            node = traverser.advance();
        }
        stream.writeBoolean(false);
    }

    /**
     * Reads what {@link #writeElements} wrote into this set. The set must be newly built, with the table policy that
     * the proxy read, and empty; it must not yet be visible to another thread, and this method is called once. It is
     * the serial form of this library's sets.
     *
     * @param stream the stream of the proxy of the subclass
     * @throws IOException if the stream cannot be read or holds a negative size
     * @throws IllegalStateException if this set is not empty
     */
    protected void readElements(ObjectInputStream stream) throws IOException {
        final long present = sumCount();
        if (present != 0L) {
            throw new IllegalStateException(
                    "readElements needs a newly built, empty set, but this set holds " + present + " elements");
        }
        final long serializedSize = stream.readLong();
        if (serializedSize < 0L) {
            throw new InvalidObjectException("serialized size must not be negative, but was " + serializedSize);
        }
        while (stream.readBoolean()) {
            addElement(stream.readLong());
        }
    }
}
