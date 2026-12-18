package org.j4work.collections.chm.generic.set;

import static org.j4work.collections.chm.internal.bin.NodeHash.isForwardingHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.isNormalHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.spreadHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.tableIndex;
import static org.j4work.collections.chm.internal.bin.TableAccess.compareAndSetNodeAt;
import static org.j4work.collections.chm.internal.bin.TableAccess.nodeAt;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.bin.KeyedNodes;
import org.j4work.collections.chm.internal.bin.TreeBin;
import org.j4work.collections.chm.internal.collection.KeySpliterator;
import org.j4work.collections.chm.internal.table.BinUpdate;
import org.j4work.collections.chm.internal.table.ElementNode;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.KeyedNode;
import org.j4work.collections.chm.internal.table.Traverser;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Iterator;
import java.util.Objects;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

/**
 * The base of {@link ObjectConcurrentHashSet}: it forwards the constructors to the table class of this package,
 * publishes the table policy and holds the operations on the elements, as protected methods named after the element.
 * It declares no instance field. It is not itself {@code Serializable}: a subclass that is to be serializable declares
 * that and brings its own serial form. The pattern: a private {@code writeReplace} returns a proxy of the subclass's
 * own; the proxy writes {@link #policy()} with {@code writeObject} and then the elements through
 * {@link #writeElements}; its {@code readResolve} builds the subclass with the policy that it read and fills it with
 * {@link #readElements}. Because the proxy is another class, the subclass gives it access to the two protected methods
 * through methods of its own package.
 *
 * <p>The class offers more operations than any one set interface has methods, on purpose: together they cover what
 * the set interfaces ask for, so that a binding to any set interface is a list of one-line methods and no binding
 * repeats an algorithm of the table. The set class of this library, the Eclipse Collections adapter and the fastutil
 * adapter are three such bindings. The operations on elements carry {@code Element} or {@code Elements} in their names
 * and every operation is {@code protected}, so that no name or signature of an interface can clash with them. Three
 * operations return the instance that the set holds ({@link #findElement}, {@link #addElementOrGet},
 * {@link #removeElementAndGet}): an interface that uses a set as a pool of canonical instances asks for that instance,
 * which equals the argument without having to be the same object.
 *
 * <p>This class is public so that the collections of this library, which live in several packages and modules, can
 * extend it. A subclass, also one in another module, adds the methods of one collection interface by calling the
 * protected operations below. Subclassing it is allowed and is at the subclasser's own risk: its protected members and
 * its behaviour under overriding are outside the stability promise. The table this class is built on is a class of a
 * package that the module does not export; the members inherited from it are not part of the published API, and a
 * subclass that uses them may break in any release.
 *
 * @param <E> the type of elements maintained by the set
 */
public abstract class AbstractObjectConcurrentHashSet<E> extends GenericSetTable {

    /**
     * What the bin operation of a removal returns when the head of the bin was replaced before the lock was taken: the
     * caller retries from the table. Compared by identity; no element of a set can be this object.
     */
    private static final Object HEAD_CHANGED = new Object();

    /**
     * The change of the element count that a removal of one instance makes.
     */
    private static final long SIZE_CHANGE_OF_A_REMOVAL = -1L;

    /**
     * Creates a base with the default initial table length (16), allocated on first insertion.
     */
    protected AbstractObjectConcurrentHashSet() {
    }

    /**
     * Creates a base with an initial table size accommodating the specified number of elements without the need to
     * dynamically resize.
     *
     * @param initialCapacity the number of elements to accommodate
     * @throws IllegalArgumentException if the initial capacity is negative
     */
    protected AbstractObjectConcurrentHashSet(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates a base with an initial table size based on the given number of elements ({@code initialCapacity}),
     * initial table density ({@code loadFactor}), and number of concurrently updating threads
     * ({@code concurrencyLevel}).
     *
     * @param initialCapacity the number of elements to accommodate, given the load factor
     * @param loadFactor the load factor (table density) for establishing the initial table size
     * @param concurrencyLevel the estimated number of concurrently updating threads, a sizing hint
     * @throws IllegalArgumentException if the initial capacity is negative or the load factor or concurrency level is
     *     not positive
     */
    protected AbstractObjectConcurrentHashSet(int initialCapacity, float loadFactor, int concurrencyLevel) {
        super(initialCapacity, loadFactor, concurrencyLevel);
    }

    /**
     * Creates a base with the initial table length of the given table policy, allocated on first insertion.
     *
     * @param policy the variation points of the table, such as the growth load factor and the tree thresholds
     */
    protected AbstractObjectConcurrentHashSet(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates a base that can take about {@code initialCapacity} elements without resizing and decides by the given
     * table policy. The first table is sized for the capacity at the growth load factor of the policy, so the elements
     * fit before the table first doubles.
     *
     * @param initialCapacity the number of elements to accommodate
     * @param policy the variation points of the table
     * @throws IllegalArgumentException if the capacity is negative
     * @throws NullPointerException if the policy is null
     */
    protected AbstractObjectConcurrentHashSet(int initialCapacity, TablePolicy policy) {
        super(initialCapacity, Objects.requireNonNull(policy, "policy").growthLoadFactor(), 1, policy);
    }

    /**
     * Creates a base with an initial table size based on the given number of elements ({@code initialCapacity}),
     * initial table density ({@code loadFactor}), and number of concurrently updating threads
     * ({@code concurrencyLevel}), that decides by the given table policy.
     *
     * @param initialCapacity the number of elements to accommodate, given the load factor
     * @param loadFactor the load factor (table density) for establishing the initial table size
     * @param concurrencyLevel the estimated number of concurrently updating threads, a sizing hint
     * @param policy the variation points of the table, such as the growth load factor and the tree thresholds
     * @throws IllegalArgumentException if the initial capacity is negative or the load factor or concurrency level is
     *     not positive
     */
    protected AbstractObjectConcurrentHashSet(int initialCapacity, float loadFactor, int concurrencyLevel,
            TablePolicy policy) {
        super(initialCapacity, loadFactor, concurrencyLevel, policy);
    }

    /**
     * Returns the variation points this table was built with.
     */
    public TablePolicy policy() {
        return policy;
    }

    // ---- membership ----

    /**
     * Returns whether the set contains the element. Lock-free.
     *
     * @throws NullPointerException if the element is null
     */
    protected boolean containsElement(Object element) {
        Objects.requireNonNull(element, "element");
        final int hash = spreadHash(element.hashCode());
        @Nullable final HashNode[] currentTable = table; // volatile: read exactly once
        if (currentTable == null) {
            return false;
        }
        final int tableLength = currentTable.length;
        if (tableLength == 0) {
            return false;
        }
        final HashNode first = nodeAt(currentTable, tableIndex(hash, tableLength));
        if (first == null) {
            return false;
        }
        if (isNormalHash(first.hash)) {
            return isElementNode(first, hash, element)
                    || chainContains(SetNodes.boundaryOrNull(first.next), hash, element);
        }
        return first.find(hash, element) != null; // a control node knows where the element is
    }

    /**
     * Returns whether the bucket's head node holds the element. A spread hash is never negative and a control node's
     * hash always is, so a head with the lookup's hash is an element node and the cast cannot fail.
     */
    private static <E> boolean isElementNode(HashNode head, int hash, Object element) {
        return head.hash == hash && SetNodes.<E>boundary(head).hasKey(element);
    }

    private static <E> boolean chainContains(@Nullable SetNode<E> start, int hash, Object element) {
        SetNode<E> node = start;
        while (node != null) {
            if (node.matches(hash, element)) {
                return true;
            }
            node = SetNodes.boundaryOrNull(node.next);
        }
        return false;
    }

    // ---- insertion ----

    /**
     * Adds the element if it is not present; returns whether the set changed.
     *
     * @throws NullPointerException if the element is null
     */
    protected boolean addElement(E element) {
        Objects.requireNonNull(element, "element");
        final int hash = spreadHash(element.hashCode());
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            if (isUnallocated(currentTable)) {
                currentTable = initTable();
                continue;
            }
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                // CAS null -> node publishes the first node of an empty bin with no lock; losing means another thread
                // filled the bin meanwhile
                if (compareAndSetNodeAt(currentTable, index, null, new SetNode<>(hash, element))) {
                    addCount(1L, EMPTY_BIN_LENGTH); // no lock when adding to an empty bin
                    return true;
                }
                continue;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            if (isElementNode(first, hash, element)) {
                return false; // the first node is the element: no lock needed to say so
            }
            // loop exit: a non-null update was applied under the bin lock; null means the head changed before the lock
            // was taken
            final BinUpdate<Void> update = addInBin(currentTable, index, first, hash, element);
            if (update != null) {
                finishInsertion(currentTable, index, update);
                return update.sizeDelta() != 0;
            }
        }
    }

    @Nullable
    private BinUpdate<Void> addInBin(@Nullable HashNode[] currentTable, int index, HashNode first, int hash,
            E element) {
        // the head is the bin lock; a head replaced, removed or forwarded since it was read fails this check and the
        // caller retries
        synchronized (first) {
            if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                return null; // the bucket changed before we locked it
            }
            if (isNormalHash(first.hash)) {
                return SetListBin.add(first, hash, element);
            }
            if (first instanceof TreeBin<?>) {
                final TreeBin<E> treeBin = SetNodes.treeBin(first);
                return SetTreeBinOps.add(treeBin, hash, element);
            }
            rejectReservation(first);
            return null;
        }
    }

    // ---- removal ----

    /**
     * Removes the element if it is present; returns whether the set changed.
     *
     * @throws NullPointerException if the element is null
     */
    protected boolean removeElement(Object element) {
        Objects.requireNonNull(element, "element");
        final int hash = spreadHash(element.hashCode());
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
            // loop exit: a non-null update was applied under the bin lock; null means the head changed before the lock
            // was taken
            final BinUpdate<Void> update = removeInBin(currentTable, index, first, hash, element);
            if (update != null) {
                if (update.sizeDelta() == 0) {
                    return false;
                }
                addCount(update.sizeDelta(), NO_RESIZE_CHECK);
                return true;
            }
        }
    }

    @Nullable
    private BinUpdate<Void> removeInBin(@Nullable HashNode[] currentTable, int index, HashNode first, int hash,
            Object element) {
        // the head is the bin lock; a head replaced, removed or forwarded since it was read fails this check and the
        // caller retries
        synchronized (first) {
            if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                return null;
            }
            if (isNormalHash(first.hash)) {
                return SetListBin.remove(currentTable, index, first, hash, element);
            }
            if (first instanceof TreeBin<?>) {
                final TreeBin<E> treeBin = SetNodes.treeBin(first);
                return SetTreeBinOps.remove(currentTable, index, treeBin, hash, element);
            }
            rejectReservation(first);
            return null;
        }
    }

    /**
     * Removes the elements that satisfy the predicate, one at a time (not atomically); returns whether any element was
     * removed.
     *
     * @throws NullPointerException if the predicate is null
     */
    protected boolean removeElementsIf(Predicate<? super E> filter) {
        Objects.requireNonNull(filter, "filter");
        boolean removed = false;
        final Traverser traverser = newTraverser();
        KeyedNode<E> node = KeyedNodes.boundaryOrNull(traverser.advance());
        while (node != null) {
            final E element = node.key;
            if (filter.test(element) && removeElement(element)) {
                removed = true;
            }
            node = KeyedNodes.boundaryOrNull(traverser.advance());
        }
        return removed;
    }

    /**
     * Removes every element; a concurrent reader may see some removed and some not.
     */
    protected void clearElements() {
        clearTable();
    }

    // ---- the stored instance ----

    /**
     * Returns the element of the set that equals the argument, or null if there is none. Two equal objects that are not
     * identical are told apart by the result: it is the instance the set stores, not the argument. Lock-free.
     *
     * @throws NullPointerException if the element is null
     */
    @Nullable
    protected E findElement(Object element) {
        Objects.requireNonNull(element, "element");
        final int hash = spreadHash(element.hashCode());
        @Nullable final HashNode[] currentTable = table; // volatile: read exactly once
        if (currentTable == null || currentTable.length == 0) {
            return null;
        }
        final HashNode first = nodeAt(currentTable, tableIndex(hash, currentTable.length));
        if (first == null) {
            return null;
        }
        return storedElementInBin(first, hash, element);
    }

    /**
     * Returns the element of the bucket that equals the lookup element, or null. A control node knows where the
     * element is; a chain is walked from its head, whose hash is never negative, so the cast of its nodes cannot fail.
     */
    @Nullable
    private static <E> E storedElementInBin(HashNode first, int hash, Object element) {
        if (!isNormalHash(first.hash)) {
            return storedKey(first.find(hash, element));
        }
        SetNode<E> node = SetNodes.boundary(first);
        while (node != null) {
            if (node.matches(hash, element)) {
                return node.key;
            }
            node = SetNodes.boundaryOrNull(node.next); // volatile: read exactly once
        }
        return null;
    }

    @Nullable
    private static <E> E storedKey(@Nullable ElementNode found) {
        final KeyedNode<E> node = KeyedNodes.boundaryOrNull(found);
        return node == null ? null : node.key;
    }

    /**
     * Adds the element if no equal element is present and returns it; otherwise returns the element that is present
     * and leaves the set as it was. The result is always the instance the set stores. Atomic for the element.
     *
     * <p>The retry loop below repeats the shape of {@link #addElement}, on purpose: the compiled code of that method
     * is held by gates and a benchmark, so the new operation is written beside it and shares only its helpers.
     *
     * @throws NullPointerException if the element is null
     */
    protected E addElementOrGet(E element) {
        Objects.requireNonNull(element, "element");
        final int hash = spreadHash(element.hashCode());
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            if (isUnallocated(currentTable)) {
                currentTable = initTable();
                continue;
            }
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                // CAS null -> node publishes the first node of an empty bin with no lock; losing means another thread
                // filled the bin meanwhile
                if (compareAndSetNodeAt(currentTable, index, null, new SetNode<>(hash, element))) {
                    addCount(1L, EMPTY_BIN_LENGTH); // no lock when adding to an empty bin
                    return element;
                }
                continue;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            if (isElementNode(first, hash, element)) {
                return SetNodes.<E>boundary(first).key; // the first node is the element: no lock needed to say so
            }
            // loop exit: a non-null update was applied under the bin lock; null means the head changed before the lock
            // was taken
            final BinUpdate<E> update = addOrGetInBin(currentTable, index, first, hash, element);
            if (update != null) {
                finishInsertion(currentTable, index, update);
                return storedInstance(update);
            }
        }
    }

    @Nullable
    private BinUpdate<E> addOrGetInBin(@Nullable HashNode[] currentTable, int index, HashNode first, int hash,
            E element) {
        // the head is the bin lock; a head replaced, removed or forwarded since it was read fails this check and the
        // caller retries
        synchronized (first) {
            if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                return null; // the bucket changed before we locked it
            }
            if (isNormalHash(first.hash)) {
                return SetListBin.addOrGet(first, hash, element);
            }
            if (first instanceof TreeBin<?>) {
                final TreeBin<E> treeBin = SetNodes.treeBin(first);
                return SetTreeBinOps.addOrGet(treeBin, hash, element);
            }
            rejectReservation(first);
            return null;
        }
    }

    /**
     * Returns the stored instance that a bin operation of an insertion reports. The bin operations of an insertion
     * always report it, whether they added the argument or found an equal element, so a missing one is a defect.
     */
    private static <E> E storedInstance(BinUpdate<E> update) {
        final E stored = update.result();
        if (stored == null) {
            throw new IllegalStateException("an insertion reported no stored instance, but its update was " + update);
        }
        return stored;
    }

    /**
     * Removes the element that equals the argument and returns it, or returns null if there is none. The result is the
     * instance the set stored, not the argument. Atomic for the element.
     *
     * <p>The retry loop below repeats the shape of {@link #removeElement}, on purpose, for the reason given at
     * {@link #addElementOrGet}.
     *
     * @throws NullPointerException if the element is null
     */
    @Nullable
    protected E removeElementAndGet(Object element) {
        Objects.requireNonNull(element, "element");
        final int hash = spreadHash(element.hashCode());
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
            // loop exit: anything but the marker was decided under the bin lock (null: no equal element was there,
            // otherwise the removed instance); the marker means the head changed before the lock was taken
            final Object outcome = removeAndGetInBin(currentTable, index, first, hash, element);
            if (outcome != HEAD_CHANGED) {
                if (outcome != null) {
                    addCount(SIZE_CHANGE_OF_A_REMOVAL, NO_RESIZE_CHECK);
                }
                return storedInstanceOrNull(outcome);
            }
        }
    }

    /**
     * Views the outcome of a removal, which is not the marker, as the removed instance of the set's element type. The
     * element type is not derivable from an Object; the caller of the removal knows it.
     */
    @Nullable
    private static <E> E storedInstanceOrNull(@Nullable Object outcome) {
        // the bin operations return an instance the set stored, which is an E
        @SuppressWarnings("unchecked") final E stored = (E) outcome;
        return stored;
    }

    /**
     * Removes the equal element from the bin under its lock. Returns {@link #HEAD_CHANGED} if the head was replaced
     * before the lock was taken, null if no equal element was there, otherwise the removed instance.
     */
    @Nullable
    private Object removeAndGetInBin(@Nullable HashNode[] currentTable, int index, HashNode first, int hash,
            Object element) {
        // the head is the bin lock; a head replaced, removed or forwarded since it was read fails this check and the
        // caller retries
        synchronized (first) {
            if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                return HEAD_CHANGED;
            }
            if (isNormalHash(first.hash)) {
                return SetListBin.removeAndGet(currentTable, index, first, hash, element);
            }
            if (first instanceof TreeBin<?>) {
                final TreeBin<E> treeBin = SetNodes.treeBin(first);
                return SetTreeBinOps.removeAndGet(currentTable, index, treeBin, hash, element);
            }
            rejectReservation(first);
            return null;
        }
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
     * Performs the action on each element, weakly consistently.
     *
     * @throws NullPointerException if the action is null
     */
    protected void forEachElement(Consumer<? super E> action) {
        Objects.requireNonNull(action, "action");
        final Traverser traverser = newTraverser();
        KeyedNode<E> node = KeyedNodes.boundaryOrNull(traverser.advance());
        while (node != null) {
            action.accept(node.key);
            node = KeyedNodes.boundaryOrNull(traverser.advance());
        }
    }

    /**
     * Returns a weakly consistent iterator over the elements, in no particular order; its {@code remove} removes the
     * element returned last, as {@link #removeElement} does.
     */
    protected Iterator<E> newElementIterator() {
        @Nullable final HashNode[] walkedTable = tableToWalk();
        final int tableLength = walkedTable.length;
        return new SetIterator<>(walkedTable, tableLength, 0, tableLength, this);
    }

    /**
     * Returns a spliterator that is CONCURRENT, DISTINCT and NONNULL, sized by the current estimate.
     */
    protected Spliterator<E> newElementSpliterator() {
        final long estimate = longElementCount();
        @Nullable final HashNode[] walkedTable = tableToWalk();
        final int tableLength = walkedTable.length;
        return new KeySpliterator<>(walkedTable, tableLength, 0, tableLength, estimate);
    }

    // ---- Object methods ----

    /**
     * Returns the sum of the hash codes of the elements, as every {@code Set}.
     */
    protected int elementsHashCode() {
        int hash = 0;
        final Traverser traverser = newTraverser();
        KeyedNode<E> node = KeyedNodes.boundaryOrNull(traverser.advance());
        while (node != null) {
            hash += node.key.hashCode();
            node = KeyedNodes.boundaryOrNull(traverser.advance());
        }
        return hash;
    }

    /**
     * Returns the elements as {@code [a, b, c]}, in no particular order, with {@code (this Collection)} for an element
     * that is the set itself.
     */
    protected String elementsToString() {
        final StringBuilder text = new StringBuilder();
        text.append('[');
        final Iterator<E> elements = newElementIterator();
        boolean first = true;
        while (elements.hasNext()) {
            if (!first) {
                text.append(',').append(' ');
            }
            first = false;
            final Object element = elements.next();
            text.append(element == this ? "(this Collection)" : element);
        }
        return text.append(']').toString();
    }

    /**
     * Returns whether the other set has exactly the elements of this one. Misleading if either set is updated during
     * the call.
     */
    protected boolean hasSameElementsAs(AbstractObjectConcurrentHashSet<?> that) {
        return containsEveryElementOf(that) && that.containsEveryElementOf(this);
    }

    private boolean containsEveryElementOf(AbstractObjectConcurrentHashSet<?> that) {
        final Iterator<?> iterator = that.newElementIterator();
        while (iterator.hasNext()) {
            if (!containsElement(iterator.next())) {
                return false;
            }
        }
        return true;
    }

    // ---- serialization ----

    /**
     * Writes the number of elements (never negative, and only a hint: the set may change while it is written), then
     * each element, and a null that ends the list. It is the serial form of this
     * library's sets: the proxy of a subclass writes the table policy first and calls this method after it, and
     * {@link #readElements} reads what this method wrote.
     *
     * @param stream the stream of the proxy of the subclass
     * @throws IOException if the stream cannot be written
     */
    protected void writeElements(ObjectOutputStream stream) throws IOException {
        stream.writeLong(longElementCount());
        final Traverser traverser = newTraverser();
        KeyedNode<E> node = KeyedNodes.boundaryOrNull(traverser.advance());
        while (node != null) {
            stream.writeObject(node.key);
            node = KeyedNodes.boundaryOrNull(traverser.advance());
        }
        stream.writeObject(null);
    }

    /**
     * Reads what {@link #writeElements} wrote into this set. The set must be newly built, with the table policy that
     * the proxy read, and empty; it must not yet be visible to another thread, and this method is called once. It is
     * the serial form of this library's sets.
     *
     * @param stream the stream of the proxy of the subclass
     * @throws IOException if the stream cannot be read or holds a negative size
     * @throws ClassNotFoundException if the class of an element cannot be found
     * @throws IllegalStateException if this set is not empty
     */
    protected void readElements(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        final long present = sumCount();
        if (present != 0L) {
            throw new IllegalStateException(
                    "readElements needs a newly built, empty set, but this set holds " + present + " elements");
        }
        final long serializedSize = stream.readLong();
        if (serializedSize < 0L) {
            throw new InvalidObjectException("serialized size must not be negative, but was " + serializedSize);
        }
        while (true) {
            // the stream's element type is the one this set was written with
            @SuppressWarnings("unchecked") final E element = (E) stream.readObject();
            // loop exit: writeObject ends the stream with a null element
            if (element == null) {
                return;
            }
            addElement(element);
        }
    }
}
