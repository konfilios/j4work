// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.DoubleBinaryOperator;
import java.util.function.LongToDoubleFunction;
import org.j4work.collections.primitive.map.LongDoubleMap;
import org.j4work.function.LongDoubleConsumer;
import org.j4work.function.LongDoubleToDoubleFunction;
import org.j4work.function.LongDoubleToObjectFunction;
import org.j4work.function.LongObjectToObjectFunction;
import org.jspecify.annotations.Nullable;

/**
 * The base of {@link LongDoubleConcurrentSkipListMap}: a skip list from {@code long} keys to
 * {@code double} values and the operations on its mappings, as protected methods named after the entry. It is
 * the algorithm of the JDK's {@code ConcurrentSkipListMap} for primitive keys and values: a sorted singly linked
 * list of nodes (the base list) with towers of index nodes above it, which a search descends to find a
 * predecessor in logarithmic time.
 *
 * <p><b>Who calls it.</b> The map class of this library, its range view and an adapter in another module are three
 * callers of the same protected operations, so no one of them repeats a walk of the list. A subclass, also one in
 * another module, adds the methods of one collection interface by calling them. The names carry {@code Entry},
 * {@code Entries}, {@code Key} or {@code Value}, so that no name or signature of an interface can clash with them.
 *
 * <p><b>Ranges.</b> Every operation on a range takes two inclusive bounds and refuses a first bound that is greater
 * than the last. The whole list is the range from the least to the greatest value of the key type. Counting, the
 * emptiness test, clearing and the searches from one key or from an end also have a form without bounds.
 *
 * <p><b>Subclassing.</b> This class is public so that the collections of this library, which live in several
 * packages and modules, can extend it. Subclassing it is allowed and is at the subclasser's own risk: its
 * protected members and its behaviour under overriding are outside the stability promise. Nothing in it is
 * {@code final}. This class is not itself {@code Serializable}: a subclass that is to be serializable declares
 * that and brings its own serial form, which can write and read the mappings with {@link #writeEntries} and
 * {@link #readEntries}.
 *
 * <p><b>The deletion mark.</b> A 64-bit value leaves no bit for a mark, so the JDK's first step of a deletion (the
 * value is set to null) does not exist. A node is deleted when a marker ({@code LongDoubleMapMarker}) is appended to
 * its {@code next}, and that is done only while holding the monitor of the node. The two writes that touch an existing
 * node, replacing its value and deleting it, both hold that monitor and check under it that the node is not deleted: so
 * no write of a value follows the appending of the marker, and the marker and a replacement of one key can never both
 * succeed. Everything else is lock-free: every read, every insertion of a new node, the index. A reader that has found
 * a node live reads its value without the monitor; that value is the last one if the marker comes meanwhile, because
 * nothing is written after it. The compound operations ({@code merge}, {@code addTo}, the compute family) run their
 * function on an existing key while holding the monitor of its node; one thread holds at most one such monitor, so
 * there is no lock order and no deadlock unless a function updates this map, which it must not. For an absent key they
 * compute before the link: a function that computed for a key another thread inserted meanwhile is discarded, and the
 * operation goes on with the node that is there.
 *
 * <p><b>Linearization points.</b>
 * <ul>
 *   <li>Insertion of an absent key: the successful compare-and-set that links the new node into {@code before.next}.
 *       A call that finds the key already live linearizes at the read of that node on the base list.</li>
 *   <li>Lookup: when the key has a live node, the read of its {@code value} (if the marker is appended between the
 *       finding and the read, at the compare-and-set of the marker, which comes after the last write of the value);
 *       when it has none, the read that ended the walk, of the end of the list or of a live node with a greater
 *       key.</li>
 *   <li>Replacing a value, {@code merge}, {@code addTo}, {@code updateValue} and the compute family on a present
 *       key: the volatile write of the new value under the monitor.</li>
 *   <li>Deletion, by {@code remove} or a compute that returns the absent value: the compare-and-set that appends the
 *       marker, under the monitor. Of several threads deleting one key exactly one wins. A poll deletes in the same
 *       way, but it is not linearizable in general, as the polls of the JDK's skip lists are not: an insertion of a
 *       smaller key and a later read of the polled key can both complete between the moment the mapping was the
 *       first (last) and its removal. What a poll guarantees is that the mapping handed over was the first (last)
 *       mapping of the map at some moment during the call, and that no other call is handed the same mapping: the
 *       deletion checks under the monitor, in the same critical section, that the node is live and is still the first
 *       (last) node, so the key and the value handed over, which cannot change under the monitor, were the first
 *       (last) mapping together at that check.</li>
 *   <li>A conditional operation that finds the value not matching: the read of the value under the monitor.</li>
 *   <li>Traversals and ranges: none; they are weakly consistent, as is {@code size}, which is an estimate.</li>
 * </ul>
 *
 * <p><b>Invariants.</b> The keys of live nodes of the base list ascend strictly. The head of the base list is a
 * {@code LongDoubleMapHead}, never deleted and never a marker. A marker's {@code next} is the node that followed the
 * deleted node, and a marker is appended only to a node whose monitor the appending thread holds and which it has
 * checked is not deleted. A node that is deleted but not yet unlinked is skipped by every traversal. An index node
 * never leads to a node that is not on the base list, but it may lead to a deleted one until a search unlinks it.
 *
 * <p>The count is a {@code LongAdder} created at the first update, so an empty map is the list head and nothing else.
 */
public abstract class AbstractLongDoubleConcurrentSkipListMap {

    /**
     * The result of a walk that found no node; any head node stands for it.
     */
    private static final LongDoubleMapNode NO_NODE = new LongDoubleMapHead();

    private static final VarHandle HEAD;
    private static final VarHandle ADDER;
    private static final VarHandle NEXT;
    private static final VarHandle RIGHT;

    static {
        try {
            final MethodHandles.Lookup lookup = MethodHandles.lookup();
            HEAD = lookup.findVarHandle(
                    AbstractLongDoubleConcurrentSkipListMap.class, "head", LongDoubleMapIndex.class);
            ADDER = lookup.findVarHandle(AbstractLongDoubleConcurrentSkipListMap.class, "adder", LongAdder.class);
            NEXT = lookup.findVarHandle(LongDoubleMapNode.class, "next", LongDoubleMapNode.class);
            RIGHT = lookup.findVarHandle(LongDoubleMapIndex.class, "right", LongDoubleMapIndex.class);
        } catch (ReflectiveOperationException failure) {
            throw new ExceptionInInitializerError(failure);
        }
    }

    /**
     * The topmost head index, or null until the first insertion. Written only by compare-and-set; read after an
     * acquire fence.
     */
    @Nullable
    private LongDoubleMapIndex head;

    /**
     * The key count, created at the first update.
     */
    @Nullable
    private LongAdder adder;

    /**
     * Creates an empty list. Nothing is allocated for the list until its first update.
     */
    protected AbstractLongDoubleConcurrentSkipListMap() {
        super();
    }

    // ---- small predicates and the count ----

    /**
     * Returns whether the node has been deleted: a marker has been appended to it.
     */
    static boolean isDeleted(LongDoubleMapNode node) {
        return node.next instanceof LongDoubleMapMarker;
    }

    /**
     * Returns whether the node holds a key that has not been deleted.
     */
    static boolean isLive(LongDoubleMapNode node) {
        return !(node instanceof LongDoubleMapMarker) && !isDeleted(node);
    }

    /**
     * Returns the node itself, or null for the result that stands for no node.
     */
    @Nullable
    static LongDoubleMapNode dataNodeOrNull(@Nullable LongDoubleMapNode node) {
        if (node instanceof LongDoubleMapHead) {
            return null;
        }
        return node;
    }

    /**
     * Returns the live node after the given one in a read-only walk of the base list, skipping deleted nodes and
     * markers, or null at the end. Nothing is unlinked, so a traversal costs its readers no writes.
     */
    @Nullable
    static LongDoubleMapNode nextLive(LongDoubleMapNode from) {
        LongDoubleMapNode node = from.next;
        while (node != null && !isLive(node)) {
            node = node.next;
        }
        return node;
    }

    private LongAdder counter() {
        LongAdder current = adder;
        while (current == null) {
            ADDER.compareAndSet(this, null, new LongAdder());
            current = adder;
        }
        return current;
    }

    private void addCount(long delta) {
        counter().add(delta);
    }

    /**
     * Returns the number of keys; an estimate while other threads update the list, never negative.
     *
     * <p>It sums the cells of a counter, at a cost that does not grow with the number of mappings.
     */
    protected long longEntryCount() {
        final long total = counter().sum();
        if (total < 0L) {
            return 0L;
        }
        return total;
    }

    // ---- the index and the predecessor ----

    /**
     * Returns the node of the base list that is the head, or null if the list has never been updated.
     */
    @Nullable
    LongDoubleMapNode baseHead() {
        VarHandle.acquireFence();
        final LongDoubleMapIndex top = head;
        if (top == null) {
            return null;
        }
        return top.node;
    }

    /**
     * Returns a node of the base list whose key is strictly less than the given one (or the head of the list),
     * close to where the key is or would be, or null if the list has never been updated. Unlinks, on the way,
     * every index of a deleted node it meets; callers rely on that clean-up.
     */
    @Nullable
    LongDoubleMapNode findPredecessor(long key) {
        VarHandle.acquireFence();
        LongDoubleMapIndex level = head;
        if (level == null) {
            return null;
        }
        while (true) {
            level = advanceRight(level, key);
            final LongDoubleMapIndex lower = level.down;
            if (lower == null) {
                return level.node;
            }
            level = lower;
        }
    }

    /**
     * Moves right along one index level while the next index is of a key less than the given one. A
     * compare-and-set unlinks the index of a deleted node; if it fails another thread has changed the link, and the
     * next read of {@code right} sees the change.
     */
    private static LongDoubleMapIndex advanceRight(LongDoubleMapIndex start, long key) {
        LongDoubleMapIndex current = start;
        LongDoubleMapIndex right = current.right;
        while (right != null) {
            if (isDeleted(right.node)) {
                RIGHT.compareAndSet(current, right, right.right);
            } else if (Long.compare(key, right.node.key) > 0) {
                current = right;
            } else {
                break;
            }
            right = current.right;
        }
        return current;
    }

    /**
     * Returns the node after the given one on the base list, first unlinking the deleted nodes in the way. The result
     * is a node that was live when it was read, a marker ({@code LongDoubleMapMarker}) if the given node has itself
     * been deleted, or null at the end of the list. Retries until its own unlinking succeeds or another thread's has
     * made it unnecessary: the compare-and-set that fails has lost to a change of {@code before.next}, which the next
     * read sees.
     */
    @Nullable
    static LongDoubleMapNode successor(LongDoubleMapNode before) {
        LongDoubleMapNode next = before.next;
        while (next != null && !(next instanceof LongDoubleMapMarker) && isDeleted(next)) {
            unlinkNode(before, next);
            next = before.next;
        }
        return next;
    }

    /**
     * Unlinks a deleted node, with its marker, from its predecessor by one compare-and-set. A deleted node always has
     * its marker as its {@code next}, because the marker is what deleted it, so unlike the JDK's version there is no
     * marker to add here. The compare-and-set fails harmlessly if the predecessor has changed or been deleted itself.
     */
    static void unlinkNode(LongDoubleMapNode before, LongDoubleMapNode deleted) {
        final LongDoubleMapNode marker = deleted.next;
        if (marker instanceof LongDoubleMapMarker) {
            NEXT.compareAndSet(before, deleted, marker.next);
        }
    }

    // ---- lookup ----

    /**
     * Returns the live node of the key, or null if the key has none, without writing: the index levels are descended
     * as by {@code findPredecessor} (which unlinks the indexes of deleted nodes), and the base list is walked
     * read-only. The node found may be deleted by the time the caller uses it; a caller that writes checks under the
     * monitor.
     */
    @Nullable
    LongDoubleMapNode findLiveNode(long key) {
        final LongDoubleMapNode before = findPredecessor(key);
        if (before == null) {
            return null;
        }
        LongDoubleMapNode node = before.next;
        while (node != null) {
            if (isLive(node) && Long.compare(key, node.key) <= 0) {
                return nodeOfKeyOrNull(node, key);
            }
            node = node.next;
        }
        return null;
    }

    @Nullable
    private static LongDoubleMapNode nodeOfKeyOrNull(LongDoubleMapNode node, long key) {
        if (node.key == key) {
            return node;
        }
        return null;
    }

    /**
     * Returns the value of the key, or {@code absentValue} if the key has no live node. The value is read from a node
     * that was live when found, so it is the last value the mapping had, as the class comment argues.
     *
     * <p>The cost is logarithmic in the number of mappings. It takes no lock and is atomic per key: a write made at
     * the same time is seen wholly or not at all.
     */
    protected double findEntryValue(long key, double absentValue) {
        final LongDoubleMapNode node = findLiveNode(key);
        if (node == null) {
            return absentValue;
        }
        return node.value;
    }

    /**
     * Returns whether the key has a live node.
     *
     * <p>The cost is logarithmic in the number of mappings. It takes no lock and is atomic per key: a write made at
     * the same time is seen wholly or not at all.
     */
    protected boolean containsEntry(long key) {
        return findLiveNode(key) != null;
    }

    /**
     * Returns the value of the key, or an empty optional if the key has no live node; allocates one optional.
     *
     * <p>The cost is logarithmic in the number of mappings. It takes no lock and is atomic per key: a write made at
     * the same time is seen wholly or not at all.
     */
    protected OptionalDouble findEntryOptional(long key) {
        final LongDoubleMapNode node = findLiveNode(key);
        if (node == null) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(node.value);
    }

    /**
     * The map's value equality, used by every comparison of a value with another value: {@code ==} for an
     * {@code int} or {@code long}, the bit pattern for a double, so that a NaN is the same as itself and 0.0 differs
     * from -0.0.
     */
    static boolean sameValue(double first, double second) {
        return Double.doubleToLongBits(first) == Double.doubleToLongBits(second);
    }

    /**
     * Returns whether some live node holds the value: a walk of the whole base list, which is weakly consistent.
     *
     * <p>The cost is linear in the number of mappings.
     */
    protected boolean containsEntryValue(double value) {
        LongDoubleMapNode node = firstNode();
        while (node != null) {
            if (sameValue(node.value, value)) {
                return true;
            }
            node = nextLive(node);
        }
        return false;
    }

    // ---- insertion ----

    /**
     * Links a new node of the key and the value if the key has no live node, and returns null; otherwise links nothing
     * and returns the live node of the key, which the caller may then lock. Lock-free: the node is linked by one
     * compare-and-set on the {@code next} of its predecessor, and the attempt restarts from a fresh predecessor when
     * that predecessor has been deleted or the compare-and-set loses to another thread.
     */
    @Nullable
    LongDoubleMapNode insertOrFind(long key, double value) {
        while (true) {
            VarHandle.acquireFence();
            final LongDoubleMapIndex top = head;
            if (top == null) {
                initializeHead();
                continue;
            }
            final LongDoubleMapNode start = findPredecessor(key);
            if (start == null) {
                continue;
            }
            final LongDoubleMapNode found = insertAfter(start, key, value, top);
            if (found != null) {
                return dataNodeOrNull(found);
            }
        }
    }

    /**
     * Creates the head of the list if no thread has yet; a thread that loses the compare-and-set finds the winner's
     * head at its next read.
     */
    private void initializeHead() {
        HEAD.compareAndSet(this, null, new LongDoubleMapIndex(new LongDoubleMapHead(), null, null));
    }

    /**
     * Walks the base list from a predecessor to the place of the key and links a new node there, unless the key is
     * live. Returns the live node of the key, {@code NO_NODE} if it linked, or null when the walk meets a marker (the
     * node it stands on has been deleted and nothing can be appended to it) and must start again. A lost
     * compare-and-set is retried by the loop, which reads {@code next} again.
     */
    @Nullable
    private LongDoubleMapNode insertAfter(LongDoubleMapNode start, long key, double value, LongDoubleMapIndex top) {
        LongDoubleMapNode before = start;
        while (true) {
            final LongDoubleMapNode next = successor(before);
            if (next instanceof LongDoubleMapMarker) {
                return null;
            }
            if (next != null && Long.compare(key, next.key) > 0) {
                before = next;
            } else if (next != null && next.key == key) {
                return next;
            } else if (tryLink(before, next, key, value, top)) {
                return NO_NODE;
            }
        }
    }

    /**
     * Links a new node between {@code before} and {@code next} by one compare-and-set on {@code before.next}, which
     * fails if anything was inserted, deleted or marked there since {@code next} was read. A node that is linked may be
     * given an index tower, and is counted.
     */
    private boolean tryLink(
            LongDoubleMapNode before, @Nullable LongDoubleMapNode next, long key, double value,
            LongDoubleMapIndex top) {
        final LongDoubleMapNode created = new LongDoubleMapNode(key, value, next);
        if (!NEXT.compareAndSet(before, next, created)) {
            return false;
        }
        addIndexTower(created, top);
        addCount(1L);
        return true;
    }

    /**
     * Gives a node that was just linked an index tower with probability one in eight, half as often as the JDK's skip
     * list does. As there, the height of the tower is the number of leading one bits of a random number, so each level
     * is half as likely as the one below. If the tower is taller than the levels that exist, a level is added on top.
     */
    private void addIndexTower(LongDoubleMapNode created, LongDoubleMapIndex top) {
        if (!TowerBits.isOneInEight(ThreadLocalRandom.current().nextInt())) {
            return;
        }
        long bits = ThreadLocalRandom.current().nextLong();
        int skips = levelsBelow(top);
        LongDoubleMapIndex tower = null;
        while (true) {
            tower = new LongDoubleMapIndex(created, tower, null);
            if (!TowerBits.isNextBitSet(bits)) {
                break;
            }
            skips--;
            if (skips < 0) {
                break;
            }
            bits = TowerBits.dropNextBit(bits);
        }
        publishTower(top, created, tower, skips);
    }

    /**
     * Returns the number of index levels below the top one.
     */
    private static int levelsBelow(LongDoubleMapIndex top) {
        int levels = 0;
        LongDoubleMapIndex level = top.down;
        while (level != null) {
            levels++;
            level = level.down;
        }
        return levels;
    }

    /**
     * Links the tower into the index levels and, if it is taller than all of them ({@code skips} below zero), adds a
     * level on top with a compare-and-set of the head; a lost compare-and-set means another thread added a level, and
     * the tower is simply not given that one. A node that was deleted while its tower was being linked has its indexes
     * cleaned up by a search.
     */
    private void publishTower(LongDoubleMapIndex top, LongDoubleMapNode created, LongDoubleMapIndex tower, int skips) {
        final boolean linked = addIndices(top, skips, tower);
        if (linked && skips < 0 && head == top) {
            final LongDoubleMapIndex topIndex = new LongDoubleMapIndex(created, tower, null);
            HEAD.compareAndSet(this, top, new LongDoubleMapIndex(top.node, top, topIndex));
        }
        if (isDeleted(created)) {
            findPredecessor(created.key);
        }
    }

    /**
     * Links a tower into the index levels below {@code start}: descends {@code skips} levels, then links the tower's
     * indexes from the top down, recursing one level at a time. Returns false if the tower is stale (its key is
     * already indexed, or the tower is missing). Retries the link on this level when its compare-and-set loses, which
     * is why the recursion into the lower level is done only once.
     */
    private static boolean addIndices(
            @Nullable LongDoubleMapIndex start, int skips, @Nullable LongDoubleMapIndex tower) {
        if (start == null || tower == null) {
            return false;
        }
        return addIndicesFrom(start, skips, tower);
    }

    /**
     * The walk of {@code addIndices} for a start and a tower that exist: it returns false when the tower is stale.
     */
    private static boolean addIndicesFrom(LongDoubleMapIndex start, int skips, LongDoubleMapIndex tower) {
        LongDoubleMapIndex current = start;
        int remaining = skips;
        boolean retrying = false;
        while (true) {
            current = spliceBefore(current, tower.node.key);
            if (current == null) {
                return false;
            }
            final LongDoubleMapIndex lower = current.down;
            if (lower != null && remaining > 0) {
                remaining--;
                current = lower;
            } else if (lower != null && !retrying && !addIndices(lower, 0, tower.down)) {
                return false;
            } else if (linkTower(current, tower)) {
                return true;
            } else {
                retrying = true;
            }
        }
    }

    /**
     * Returns the index on this level, at or after {@code start}, whose right neighbour is of a key greater than
     * the given one (or none), unlinking indexes of deleted nodes on the way; returns null if the right neighbour is
     * of the key itself, which means the tower is stale.
     */
    @Nullable
    private static LongDoubleMapIndex spliceBefore(LongDoubleMapIndex start, long key) {
        LongDoubleMapIndex current = start;
        while (true) {
            final LongDoubleMapIndex right = current.right;
            if (right == null) {
                return current;
            }
            if (isDeleted(right.node)) {
                RIGHT.compareAndSet(current, right, right.right);
            } else if (Long.compare(key, right.node.key) < 0) {
                return current;
            } else if (right.node.key == key) {
                return null;
            } else {
                current = right;
            }
        }
    }

    /**
     * Links the tower's index on this level after {@code before} by one compare-and-set on {@code right}. The right
     * neighbour is read again here, and the link is refused if it is no longer greater than the tower's key, so
     * that a change since the search cannot put the tower out of order.
     */
    private static boolean linkTower(LongDoubleMapIndex before, LongDoubleMapIndex tower) {
        final LongDoubleMapIndex right = before.right;
        if (right != null && Long.compare(tower.node.key, right.node.key) >= 0) {
            return false;
        }
        tower.right = right;
        return RIGHT.compareAndSet(before, right, tower);
    }

    // ---- the monitor of a node: deletion ----

    /**
     * Appends the marker to a node, which is its deletion. The caller holds the monitor of the node and has checked
     * under it that the node is not deleted. The compare-and-set is retried because it fails only when something
     * changed {@code next} since it was read, an insertion behind the node or the unlinking of a deleted successor;
     * a marker cannot be there, because every marker is appended under the monitor this thread holds.
     */
    private static void appendMarkerLocked(LongDoubleMapNode node) {
        while (true) {
            final LongDoubleMapNode following = node.next;
            if (NEXT.compareAndSet(node, following, new LongDoubleMapMarker(following))) {
                return;
            }
        }
    }

    /**
     * Tidies after a deletion: the topmost index levels are dropped if they look empty, the deleted node and its
     * indexes are unlinked by a walk to the key (which unlinks every deleted node it meets), and the removal is
     * counted. Takes no monitor, so a caller may hold the monitor of the deleted node.
     */
    private void finishRemoval(long key) {
        tryReduceLevel();
        ceilingNode(key, true);
        addCount(-1L);
    }

    /**
     * Removes the mapping of the key, if it has one and (when {@code conditional}) its value is {@code expected};
     * returns the deleted node, whose value is the last the mapping had, or null if nothing was removed. Of several
     * threads removing the same key exactly one gets the node: the deletion is the compare-and-set that appends the
     * marker under the monitor. A node found deleted under the monitor is searched for again.
     */
    @Nullable
    private LongDoubleMapNode removeNode(long key, boolean conditional, double expected) {
        while (true) {
            final LongDoubleMapNode node = findLiveNode(key);
            if (node == null) {
                return null;
            }
            synchronized (node) {
                if (isDeleted(node)) {
                    continue;
                }
                if (conditional && !sameValue(node.value, expected)) {
                    return null;
                }
                appendMarkerLocked(node);
            }
            finishRemoval(key);
            return node;
        }
    }

    /**
     * Removes the key; returns whether it was in the map.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    protected boolean removeEntry(long key) {
        return removeNode(key, false, 0.0d) != null;
    }

    /**
     * Removes the key if its value is {@code expectedValue}; returns whether it did.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    protected boolean removeEntry(long key, double expectedValue) {
        return removeNode(key, true, expectedValue) != null;
    }

    /**
     * Removes the key; returns the value it had, or {@code absentValue} if it was not in the map.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    protected double removeEntryValue(long key, double absentValue) {
        final LongDoubleMapNode removed = removeNode(key, false, 0.0d);
        if (removed == null) {
            return absentValue;
        }
        return removed.value;
    }

    // ---- put and replace ----

    /**
     * Associates the value with the key; with {@code onlyIfAbsent}, a key that has a value keeps it. Returns whether
     * the key was in the map before the call. A value is written only under the monitor of its node and only if the
     * node is not deleted there; a node found deleted is left for the next attempt to unlink, and the loop inserts
     * afresh.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    protected boolean putEntry(long key, double value, boolean onlyIfAbsent) {
        LongDoubleMapNode node = insertOrFind(key, value);
        while (node != null) {
            synchronized (node) {
                if (!isDeleted(node)) {
                    if (!onlyIfAbsent) {
                        node.value = value;
                    }
                    return true;
                }
            }
            node = insertOrFind(key, value);
        }
        return false;
    }

    /**
     * Associates the value with the key; with {@code onlyIfAbsent}, a key that has a value keeps it. Returns the value
     * the key had, or {@code absentValue} if it was not in the map. A previous value equal to {@code absentValue}
     * cannot be told from absence by this form; {@link #putEntry} tells.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    protected double putEntryValue(long key, double value, boolean onlyIfAbsent, double absentValue) {
        LongDoubleMapNode node = insertOrFind(key, value);
        while (node != null) {
            synchronized (node) {
                if (!isDeleted(node)) {
                    final double previous = node.value;
                    if (!onlyIfAbsent) {
                        node.value = value;
                    }
                    return previous;
                }
            }
            node = insertOrFind(key, value);
        }
        return absentValue;
    }

    /**
     * Replaces the value of the key; returns whether the key was in the map.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    protected boolean replaceEntry(long key, double newValue) {
        return replaceMatching(key, false, 0.0d, newValue);
    }

    /**
     * Replaces the value of the key if it is {@code expectedValue}; returns whether it did.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    protected boolean replaceEntry(long key, double expectedValue, double newValue) {
        return replaceMatching(key, true, expectedValue, newValue);
    }

    /**
     * Replaces the value of the key if the key is in the map and (when {@code conditional}) holds {@code expected}.
     * The value is compared and written under the monitor of the node, so a deletion cannot come between; a node found
     * deleted under the monitor is searched for again.
     */
    private boolean replaceMatching(long key, boolean conditional, double expected, double newValue) {
        LongDoubleMapNode node = findLiveNode(key);
        while (node != null) {
            final boolean live;
            final boolean replaced;
            synchronized (node) {
                live = !isDeleted(node);
                replaced = live && (!conditional || sameValue(node.value, expected));
                if (replaced) {
                    node.value = newValue;
                }
            }
            if (live) {
                return replaced;
            }
            node = findLiveNode(key);
        }
        return false;
    }

    /**
     * Replaces the value of the given node if the node is not deleted; returns whether it did. The value is written
     * under the monitor of the node, so a deletion cannot come between the check and the write.
     */
    boolean replaceLiveNodeValue(LongDoubleMapNode node, double newValue) {
        synchronized (node) {
            if (isDeleted(node)) {
                return false;
            }
            node.value = newValue;
            return true;
        }
    }

    /**
     * Replaces the value of the key; returns the value it had, or {@code absentValue} if the key was not in the map
     * (nothing is then entered).
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    protected double replaceEntryValue(long key, double newValue, double absentValue) {
        LongDoubleMapNode node = findLiveNode(key);
        while (node != null) {
            synchronized (node) {
                if (!isDeleted(node)) {
                    final double previous = node.value;
                    node.value = newValue;
                    return previous;
                }
            }
            node = findLiveNode(key);
        }
        return absentValue;
    }

    // ---- compute family, tier 1: always mapping ----

    /**
     * If the key has no value, computes one with the function and enters it; returns the value the key has afterwards.
     * The function runs at most once, outside any monitor: if another thread entered the key meanwhile, the result is
     * discarded and that thread's value is returned.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    protected double computeEntryIfAbsent(long key, LongToDoubleFunction mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        final LongDoubleMapNode found = findLiveNode(key);
        if (found != null) {
            return found.value;
        }
        final double computed = mappingFunction.applyAsDouble(key);
        final LongDoubleMapNode raced = insertOrFind(key, computed);
        if (raced == null) {
            return computed;
        }
        return raced.value;
    }

    /**
     * If the key has no value, associates it with {@code value}; otherwise replaces its value by the result of the
     * function applied to the old value and {@code value}. Returns the new value. The function runs once, under the
     * monitor of the node, so it must be short and must not update this map.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    protected double mergeEntry(long key, double value, DoubleBinaryOperator remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        LongDoubleMapNode node = insertOrFind(key, value);
        while (node != null) {
            synchronized (node) {
                if (!isDeleted(node)) {
                    final double merged = remappingFunction.applyAsDouble(node.value, value);
                    node.value = merged;
                    return merged;
                }
            }
            node = insertOrFind(key, value);
        }
        return value;
    }

    /**
     * Adds {@code delta} to the value of the key, an absent key counting as zero (the key is entered with the delta),
     * and returns the new value. Atomic per key: the addition is a read and a write under the monitor of the node, so
     * under contention the sum of the increments of any number of threads is exact.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    protected double addToEntry(long key, double delta) {
        return addEntry(key, delta, true, 0.0d);
    }

    /**
     * Adds {@code delta} to the value of the key, an absent key counting as zero (the key is entered with the delta),
     * and returns the value before the addition, or {@code absentValue} if the key was absent.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    protected double getAndAddToEntry(long key, double delta, double absentValue) {
        return addEntry(key, delta, false, absentValue);
    }

    /**
     * The one walk behind {@code addToEntry} and {@code getAndAddToEntry}: the new value if {@code returnNew}, else the
     * previous one, or {@code absentValue} if the key was absent.
     */
    private double addEntry(long key, double delta, boolean returnNew, double absentValue) {
        LongDoubleMapNode node = insertOrFind(key, delta);
        while (node != null) {
            synchronized (node) {
                if (!isDeleted(node)) {
                    final double previous = node.value;
                    node.value = previous + delta;
                    return addOutcome(returnNew, previous + delta, previous);
                }
            }
            node = insertOrFind(key, delta);
        }
        return addOutcome(returnNew, delta, absentValue);
    }

    private static double addOutcome(boolean returnNew, double newValue, double previous) {
        if (returnNew) {
            return newValue;
        }
        return previous;
    }

    /**
     * Replaces the value of the key by the result of the function applied to the key and its value, which is
     * {@code initialIfAbsent} if the key is absent, and stores the result; returns it. The function runs under the
     * monitor of the node for a present key, so it must be short and must not update this map; for an absent key it
     * runs before the link, and runs again if another thread entered the key meanwhile and the node it left is
     * present.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    protected double updateEntry(long key, double initialIfAbsent, LongDoubleToDoubleFunction remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return remapEntry(key, initialIfAbsent, true, false, remappingFunction);
    }

    // ---- compute family, tier 2: a caller-chosen sentinel ----

    /**
     * Computes a new value from the key and its current value, which is {@code absentValue} if the key is absent; the
     * mapping is removed (or not made) if the function returns {@code absentValue}. Returns the new value, or
     * {@code absentValue} if no mapping exists afterwards. The function runs under the monitor of the node for a
     * present key, so it must be short and must not update this map.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    protected double computeEntryValue(long key, double absentValue, LongDoubleToDoubleFunction remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return remapEntry(key, absentValue, true, true, remappingFunction);
    }

    /**
     * If the key has a value, computes a new one from the key and the current value; the mapping is removed if the
     * function returns {@code absentValue}. Returns the new value, or {@code absentValue} if the key was absent (the
     * function is then not called) or was removed. The function runs under the monitor of the node, so it must be
     * short and must not update this map.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    protected double computeEntryIfPresentValue(
            long key, double absentValue, LongDoubleToDoubleFunction remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return remapEntry(key, absentValue, false, true, remappingFunction);
    }

    /**
     * The walk behind the three functions of the key and its value. A present node is remapped under its monitor; a
     * node found deleted under the monitor is searched for again. An absent key gets the function's result linked as a
     * new node (when {@code insertsAbsent}, and the result is not the removal sentinel), computed before the link, so
     * that the result of a function that lost the race to another thread's insertion is discarded and the loop remaps
     * the node that is there. Removal is by result equal to {@code absentValue} when {@code removesOnAbsentValue}.
     */
    private double remapEntry(long key, double absentValue, boolean insertsAbsent, boolean removesOnAbsentValue,
            LongDoubleToDoubleFunction function) {
        LongDoubleMapNode node = findLiveNode(key);
        while (true) {
            if (node == null) {
                if (!insertsAbsent) {
                    return absentValue;
                }
                final double created = function.applyAsDouble(key, absentValue);
                if (removesOnAbsentValue && sameValue(created, absentValue)) {
                    return absentValue;
                }
                node = insertOrFind(key, created);
                if (node == null) {
                    return created;
                }
            }
            final boolean live;
            final double result;
            synchronized (node) {
                live = !isDeleted(node);
                result = live ? remapNode(node, key, absentValue, removesOnAbsentValue, function) : absentValue;
            }
            if (live) {
                return result;
            }
            node = findLiveNode(key);
        }
    }

    /**
     * Applies the function to a node whose monitor the caller holds and which it has found not deleted: the result is
     * written, or, when it is the removal sentinel and {@code removesOnAbsentValue}, the node is deleted. The deletion
     * is tidied here, with the monitor held, because the tidying takes no monitor and so cannot deadlock, and the
     * caller then needs no second flag to know it must tidy.
     */
    private double remapNode(LongDoubleMapNode node, long key, double absentValue, boolean removesOnAbsentValue,
            LongDoubleToDoubleFunction function) {
        final double result = function.applyAsDouble(key, node.value);
        if (removesOnAbsentValue && sameValue(result, absentValue)) {
            appendMarkerLocked(node);
            finishRemoval(key);
        } else {
            node.value = result;
        }
        return result;
    }

    // ---- compute family, tier 3: complete information, allocates ----

    /**
     * Computes a new value from the key and its current value, an empty optional if the key is absent; an empty
     * optional from the function removes the mapping (or makes none). Returns the new value, or an empty optional if
     * there is none. The function runs under the monitor of the node for a present key, so it must be short and must
     * not update this map; for an absent key it runs before the link, as in {@code remapEntry}.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    protected OptionalDouble computeEntryOptional(
            long key, LongObjectToObjectFunction<OptionalDouble, OptionalDouble> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        LongDoubleMapNode node = findLiveNode(key);
        while (true) {
            if (node == null) {
                final OptionalDouble created = remappingFunction.apply(key, OptionalDouble.empty());
                if (created.isEmpty()) {
                    return created;
                }
                node = insertOrFind(key, created.getAsDouble());
                if (node == null) {
                    return created;
                }
            }
            final boolean live;
            final OptionalDouble result;
            synchronized (node) {
                live = !isDeleted(node);
                result = live ? remapOptionalNode(node, key, remappingFunction) : OptionalDouble.empty();
            }
            if (live) {
                return result;
            }
            node = findLiveNode(key);
        }
    }

    /**
     * As {@code remapNode}, for the function that sees the value as an optional and removes by returning an empty one.
     */
    private OptionalDouble remapOptionalNode(
            LongDoubleMapNode node, long key, LongObjectToObjectFunction<OptionalDouble, OptionalDouble> function) {
        final OptionalDouble result = function.apply(key, OptionalDouble.of(node.value));
        if (result.isPresent()) {
            node.value = result.getAsDouble();
        } else {
            appendMarkerLocked(node);
            finishRemoval(key);
        }
        return result;
    }

    /**
     * Replaces the value of a mapping by the result of the function applied to its key and value, under the monitor of
     * its node; a node found deleted under the monitor is skipped. The function runs once per node, so it must be
     * short and must not update this map.
     */
    void replaceValueOf(LongDoubleMapNode node, LongDoubleToDoubleFunction function) {
        synchronized (node) {
            if (!isDeleted(node)) {
                node.value = function.applyAsDouble(node.key, node.value);
            }
        }
    }

    /**
     * Drops the top index level if the three topmost levels all look empty. It can make a mistake when another thread
     * is adding an index at that moment, which costs search time and never correctness; so that a mistake costs
     * little, the level is put back at once if the dropped level is found to have gained an index. The JDK's reasoning
     * holds unchanged: without it a map that has seen many insertions and removals keeps many levels.
     */
    private void tryReduceLevel() {
        final LongDoubleMapIndex top = head;
        if (top == null || top.right != null) {
            return;
        }
        final LongDoubleMapIndex second = top.down;
        if (second == null || second.right != null) {
            return;
        }
        final LongDoubleMapIndex third = second.down;
        if (third == null || third.right != null) {
            return;
        }
        if (HEAD.compareAndSet(this, top, second) && top.right != null) {
            HEAD.compareAndSet(this, second, top);
        }
    }

    // ---- the ends and the polls ----

    /**
     * Returns the least live node, unlinking deleted nodes met at the front, or null if the map is empty.
     */
    @Nullable
    LongDoubleMapNode firstNode() {
        final LongDoubleMapNode base = baseHead();
        if (base == null) {
            return null;
        }
        return successor(base);
    }

    /**
     * Removes the least mapping and returns its node, or returns null if the map is empty. The first node is read and
     * deleted by {@link #deleteFirst}, which checks under the monitor of the node that it is still the first; if that
     * fails the poll starts again from the head. So the value in the returned node, which is the last the mapping
     * had, is the value it held under the monitor at the check: the mapping handed over was the first mapping of the
     * map at some moment during the call, and no other call is handed the same mapping.
     */
    @Nullable
    LongDoubleMapNode removeFirstNode() {
        final LongDoubleMapNode base = baseHead();
        if (base == null) {
            return null;
        }
        while (true) {
            final LongDoubleMapNode first = successor(base);
            if (first == null) {
                return null;
            }
            if (deleteFirst(base, first)) {
                finishRemoval(first.key);
                return first;
            }
        }
    }

    /**
     * Deletes the node under its monitor if it is live and still the first node after {@code base}; returns whether
     * it did. The check and the deletion are one critical section, so that the key and the value, which are written
     * only under this monitor, were the first mapping together when the check was made and are the last the mapping
     * has. {@code successor} takes no monitor and only unlinks deleted nodes by compare-and-set, so calling it here
     * cannot wait for another thread; the marker is appended with the same locked form as every other deletion.
     */
    private static boolean deleteFirst(LongDoubleMapNode base, LongDoubleMapNode node) {
        synchronized (node) {
            if (isDeleted(node) || successor(base) != node) {
                return false;
            }
            appendMarkerLocked(node);
            return true;
        }
    }

    /**
     * Returns the greatest live node, or null if the map is empty. A node found may be deleted by the time the caller
     * looks at it; the walk is repeated until the node it returns was live when it was last looked at.
     */
    @Nullable
    LongDoubleMapNode lastNode() {
        while (true) {
            final LongDoubleMapNode start = rightmostBase(false);
            if (start == null) {
                return null;
            }
            final LongDoubleMapNode last = lastFrom(start);
            if (last == null) {
                continue;
            }
            if (isLive(last)) {
                return dataNodeOrNull(last);
            }
        }
    }

    /**
     * Walks the base list to its end from a node near it; returns the last node (the head if the list is empty), or
     * null if the walk met a marker and must start again.
     */
    @Nullable
    private static LongDoubleMapNode lastFrom(LongDoubleMapNode start) {
        LongDoubleMapNode before = start;
        while (true) {
            final LongDoubleMapNode next = successor(before);
            if (next == null) {
                return before;
            }
            if (next instanceof LongDoubleMapMarker) {
                return null;
            }
            before = next;
        }
    }

    /**
     * Removes the greatest mapping and returns its node, or returns null if the map is empty. Retries from a fresh
     * predecessor when the walk meets a marker. The deletion is made only if the node is still last and still holds
     * the value read when it was found, so the mapping handed over was the last mapping of the map at some moment
     * during the call, and no other call is handed the same mapping.
     */
    @Nullable
    LongDoubleMapNode removeLastNode() {
        while (true) {
            final LongDoubleMapNode start = rightmostBase(true);
            if (start == null) {
                return null;
            }
            final LongDoubleMapNode removed = removeLastFrom(start);
            if (removed != null) {
                return dataNodeOrNull(removed);
            }
        }
    }

    /**
     * Walks to the last node from a predecessor that is before it and deletes it; returns the node deleted, the head
     * if the list is empty, or null if the walk must start again (it met a marker). The node is left as it is, and the
     * walk goes on, when it has been deleted, when another node follows it, or when its value is no longer the one the
     * walk read just before the deletion.
     */
    @Nullable
    private LongDoubleMapNode removeLastFrom(LongDoubleMapNode start) {
        LongDoubleMapNode before = start;
        while (true) {
            final LongDoubleMapNode node = successor(before);
            if (node == null) {
                if (before instanceof LongDoubleMapHead) {
                    return before;
                }
                return null;
            }
            if (node instanceof LongDoubleMapMarker) {
                return null;
            }
            if (node.next != null) {
                before = node;
            } else if (deleteLast(node, node.value)) {
                finishRemoval(node.key);
                return node;
            }
        }
    }

    /**
     * Deletes the node under its monitor if it is still live, still last and still holds {@code expectedValue};
     * returns whether it did. The marker is
     * appended by one compare-and-set against a {@code next} of null, which is what makes the node the last: it fails
     * if something was inserted behind the node since, and then the caller's walk finds that successor.
     */
    private static boolean deleteLast(LongDoubleMapNode node, double expectedValue) {
        synchronized (node) {
            if (isDeleted(node) || node.next != null || !sameValue(node.value, expectedValue)) {
                return false;
            }
            return NEXT.compareAndSet(node, null, new LongDoubleMapMarker(null));
        }
    }

    /**
     * Descends the index levels along their right edge and returns the node of the base list where the descent ends.
     * With {@code stayBeforeLast} the descent does not step onto an index whose node is the last of the base list, so
     * that the node returned has a successor to remove; without it the descent goes as far right as it can.
     */
    @Nullable
    private LongDoubleMapNode rightmostBase(boolean stayBeforeLast) {
        VarHandle.acquireFence();
        LongDoubleMapIndex level = head;
        if (level == null) {
            return null;
        }
        while (true) {
            level = advanceToEnd(level, stayBeforeLast);
            final LongDoubleMapIndex lower = level.down;
            if (lower == null) {
                return level.node;
            }
            level = lower;
        }
    }

    /**
     * Moves right along one index level to its last index (or the one before the last node of the base list), unlinking
     * indexes of deleted nodes on the way by compare-and-set; a lost compare-and-set is seen by the next read.
     */
    private static LongDoubleMapIndex advanceToEnd(LongDoubleMapIndex start, boolean stayBeforeLast) {
        LongDoubleMapIndex current = start;
        LongDoubleMapIndex right = current.right;
        while (right != null) {
            if (isDeleted(right.node)) {
                RIGHT.compareAndSet(current, right, right.right);
            } else if (stayBeforeLast && right.node.next == null) {
                break;
            } else {
                current = right;
            }
            right = current.right;
        }
        return current;
    }

    // ---- navigation ----

    /**
     * Returns the live node of the least key that is greater than the given one, or equal to it if
     * {@code inclusive}; null if there is none. Unlinks deleted nodes it meets.
     */
    @Nullable
    LongDoubleMapNode ceilingNode(long key, boolean inclusive) {
        while (true) {
            final LongDoubleMapNode start = findPredecessor(key);
            if (start == null) {
                return null;
            }
            final LongDoubleMapNode found = ceilingFrom(start, key, inclusive);
            if (found != null) {
                return dataNodeOrNull(found);
            }
        }
    }

    /**
     * Walks the base list from a predecessor to the first node past the key; returns that node, the result that
     * stands for no node at the end of the list, or null if the walk met a marker and must start again.
     */
    @Nullable
    private static LongDoubleMapNode ceilingFrom(LongDoubleMapNode start, long key, boolean inclusive) {
        LongDoubleMapNode before = start;
        while (true) {
            final LongDoubleMapNode next = successor(before);
            if (next == null) {
                return NO_NODE;
            }
            if (next instanceof LongDoubleMapMarker) {
                return null;
            }
            final int comparison = Long.compare(key, next.key);
            if (comparison < 0 || (comparison == 0 && inclusive)) {
                return next;
            }
            before = next;
        }
    }

    /**
     * Returns the live node of the greatest key that is less than the given one, or equal to it if
     * {@code inclusive}; null if there is none. Unlinks deleted nodes it meets.
     */
    @Nullable
    LongDoubleMapNode floorNode(long key, boolean inclusive) {
        while (true) {
            final LongDoubleMapNode start = findPredecessor(key);
            if (start == null) {
                return null;
            }
            final LongDoubleMapNode found = floorFrom(start, key, inclusive);
            if (found != null) {
                return dataNodeOrNull(found);
            }
        }
    }

    /**
     * Walks the base list from a predecessor to the last node before the key (or the node of the key if
     * {@code inclusive}); returns that node, the head if there is none, or null if the walk met a marker and must start
     * again.
     */
    @Nullable
    private static LongDoubleMapNode floorFrom(LongDoubleMapNode start, long key, boolean inclusive) {
        LongDoubleMapNode before = start;
        while (true) {
            final LongDoubleMapNode next = successor(before);
            if (next == null) {
                return before;
            }
            if (next instanceof LongDoubleMapMarker) {
                return null;
            }
            final int comparison = Long.compare(key, next.key);
            if (comparison == 0 && inclusive) {
                return next;
            }
            if (comparison <= 0) {
                return before;
            }
            before = next;
        }
    }

    // ---- the whole list, for the public class ----

    /**
     * Returns whether the list holds no live node: one look at the front, which unlinks the deleted nodes it meets
     * there.
     *
     * <p>An update that another thread makes at the same time may or may not be seen.
     */
    protected boolean hasNoEntries() {
        return firstNode() == null;
    }

    /**
     * Removes the mappings one at a time, from the least, so a mapping another thread adds meanwhile may remain. The
     * cost is one removal of the first mapping for each mapping.
     */
    protected void clearEntries() {
        LongDoubleMapNode removed = removeFirstNode();
        while (removed != null) {
            removed = removeFirstNode();
        }
    }

    /**
     * Returns the least key, or an empty optional if the list is empty. The cost is
     * constant but for the deleted nodes met at the front; allocates one optional.
     *
     * <p>The key returned was in the map at some moment during the call; an update made at the same time may or may
     * not be seen.
     */
    protected OptionalLong findFirstEntryKey() {
        return optionalOf(firstNode());
    }

    /**
     * Returns the greatest key, or an empty optional if the list is empty. The cost is
     * logarithmic; allocates one optional.
     *
     * <p>The key returned was in the map at some moment during the call; an update made at the same time may or may
     * not be seen.
     */
    protected OptionalLong findLastEntryKey() {
        return optionalOf(lastNode());
    }

    /**
     * Returns the greatest key that is at most the given one, or an empty optional. The cost is
     * logarithmic; allocates one optional.
     *
     * <p>The key returned was in the map at some moment during the call; an update made at the same time may or may
     * not be seen.
     */
    protected OptionalLong findFloorEntryKey(long key) {
        return optionalOf(floorNode(key, true));
    }

    /**
     * Returns the least key that is at least the given one, or an empty optional. The cost is
     * logarithmic; allocates one optional.
     *
     * <p>The key returned was in the map at some moment during the call; an update made at the same time may or may
     * not be seen.
     */
    protected OptionalLong findCeilingEntryKey(long key) {
        return optionalOf(ceilingNode(key, true));
    }

    /**
     * Returns the greatest key that is less than the given one, or an empty optional. The cost is
     * logarithmic; allocates one optional.
     *
     * <p>The key returned was in the map at some moment during the call; an update made at the same time may or may
     * not be seen.
     */
    protected OptionalLong findLowerEntryKey(long key) {
        return optionalOf(floorNode(key, false));
    }

    /**
     * Returns the least key that is greater than the given one, or an empty optional. The cost is
     * logarithmic; allocates one optional.
     *
     * <p>The key returned was in the map at some moment during the call; an update made at the same time may or may
     * not be seen.
     */
    protected OptionalLong findHigherEntryKey(long key) {
        return optionalOf(ceilingNode(key, false));
    }

    /**
     * Returns the key of the node, or an empty optional for no node.
     */
    static OptionalLong optionalOf(@Nullable LongDoubleMapNode node) {
        if (node == null) {
            return OptionalLong.empty();
        }
        return OptionalLong.of(node.key);
    }

    /**
     * Returns the sum, over one weakly consistent walk of the keys from {@code firstKey} to {@code lastKey}, both
     * inclusive, of the key's hash code xor the value's hash code. The cost is linear in the number of those mappings.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected int entriesHashCode(long firstKey, long lastKey) {
        int total = 0;
        final LongDoubleSkipListWalker walker = newWalker(firstKey, lastKey);
        while (walker.hasNext()) {
            final LongDoubleMapNode node = walker.nextNode();
            total += Long.hashCode(node.key) ^ Double.hashCode(node.value);
        }
        return total;
    }

    /**
     * Returns the mappings of one weakly consistent walk of the keys from {@code firstKey} to {@code lastKey}, both
     * inclusive, in ascending order of their keys, in the form {@code {key=value, key=value}}. The cost is linear in
     * the number of those mappings.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected String entriesToString(long firstKey, long lastKey) {
        final StringBuilder text = new StringBuilder();
        text.append('{');
        final LongDoubleSkipListWalker walker = newWalker(firstKey, lastKey);
        while (walker.hasNext()) {
            final LongDoubleMapNode node = walker.nextNode();
            text.append(node.key).append('=').append(node.value);
            if (walker.hasNext()) {
                text.append(", ");
            }
        }
        return text.append('}').toString();
    }

    // ---- equality ----

    /**
     * Returns whether the mappings of the keys from {@code firstKey} to {@code lastKey}, both inclusive, and the
     * mappings of {@code other} are the same: every mapping of {@code other} has its key within the bounds and is in
     * the list with an equal value, and every mapping of the range is in {@code other} with an equal value. Values are
     * compared as the map's {@code equals} compares them: by {@code ==}, and a {@code double} by its bit pattern. Each
     * mapping of either side is looked up in the other, one at a time: one search,
     * logarithmic in the number of mappings, for each mapping of {@code other}, and one walk of the range with one
     * lookup in {@code other} for each mapping of it. The result is misleading if either side is updated during the
     * call.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected boolean hasSameEntriesAs(long firstKey, long lastKey, LongDoubleMap other) {
        requireOrderedBounds(firstKey, lastKey);
        Objects.requireNonNull(other, "other");
        return holdsEveryEntryOf(firstKey, lastKey, other) && isHeldWhollyBy(firstKey, lastKey, other);
    }

    /**
     * Returns whether the key lies within the bounds.
     */
    private static boolean isWithin(long key, long firstKey, long lastKey) {
        return key >= firstKey && key <= lastKey;
    }

    /**
     * Returns whether every mapping of {@code other} has its key within the bounds and is in the list with the same
     * value.
     */
    private boolean holdsEveryEntryOf(long firstKey, long lastKey, LongDoubleMap other) {
        return other.forEachWhile((key, value) -> isWithin(key, firstKey, lastKey) && holdsMapping(key, value));
    }

    /**
     * Returns whether the key has a live node with the same value.
     */
    private boolean holdsMapping(long key, double value) {
        return containsEntry(key) && sameValue(findEntryValue(key, value), value);
    }

    /**
     * Returns whether every mapping of the range is in {@code other} with the same value.
     */
    private boolean isHeldWhollyBy(long firstKey, long lastKey, LongDoubleMap other) {
        final LongDoubleSkipListWalker walker = newWalker(firstKey, lastKey);
        while (walker.hasNext()) {
            final LongDoubleMapNode node = walker.nextNode();
            final double value = node.value;
            if (!other.containsKey(node.key) || !sameValue(other.getOrDefault(node.key, value), value)) {
                return false;
            }
        }
        return true;
    }

    // ---- ranges, for the public class ----

    /**
     * Returns an ascending walk over the mappings from {@code firstKey} to {@code lastKey}, both inclusive,
     * positioned when this method is called; the walk is weakly consistent. Positioning it costs logarithmic time,
     * constant from the least {@code long}, and each step costs constant time but for the deleted nodes it passes.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    LongDoubleSkipListWalker newWalker(long firstKey, long lastKey) {
        requireOrderedBounds(firstKey, lastKey);
        return walkerUpTo(startNode(firstKey), lastKey);
    }

    /**
     * Returns the node a walk from the given key starts at, or null when there is none.
     */
    @Nullable
    private LongDoubleMapNode startNode(long firstKey) {
        // Every key is at least the least one, so the front of the list is the start and no search is made for it
        if (firstKey == Long.MIN_VALUE) {
            return firstNode();
        }
        return ceilingNode(firstKey, true);
    }

    /**
     * Returns a walk from the given node to the keys up to {@code lastKey}.
     */
    private LongDoubleSkipListWalker walkerUpTo(
            @Nullable LongDoubleMapNode start, long lastKey) {
        // No key is past the greatest one, so the unbounded walk is taken: it makes no comparison per element
        if (lastKey == Long.MAX_VALUE) {
            return new LongDoubleSkipListWalker(start);
        }
        return new LongDoubleSkipListWalker(start, lastKey);
    }

    /**
     * Returns a descending walk over the mappings from {@code lastKey} down to {@code firstKey}, both inclusive,
     * positioned when this method is called; the walk is weakly consistent. Positioning it and each step cost
     * logarithmic time.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    LongDoubleSkipListDescendingWalker newDescendingWalker(long firstKey, long lastKey) {
        requireOrderedBounds(firstKey, lastKey);
        return new LongDoubleSkipListDescendingWalker(this, floorNode(lastKey, true), firstKey);
    }

    /**
     * Returns a new cursor over the mappings of the keys from {@code firstKey} to {@code lastKey}, both inclusive,
     * that stands before {@code firstKey}. The cursor is for one thread and weakly consistent. Creating it searches
     * nothing; its steps cost what {@link LongDoubleSkipListCursor} says.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected LongDoubleSkipListCursor newEntryCursor(long firstKey, long lastKey) {
        requireOrderedBounds(firstKey, lastKey);
        return new LongDoubleSkipListCursor(this, firstKey, lastKey);
    }

    /**
     * Returns an ascending, weakly consistent iterator over the keys from {@code firstKey} to {@code lastKey}, both
     * inclusive, without boxing. Positioning it costs logarithmic time, constant from the least {@code long}, and each
     * step costs constant time but for the deleted nodes it passes.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected PrimitiveIterator.OfLong newKeyIterator(long firstKey, long lastKey) {
        return new LongDoubleSkipListKeyIterator(newWalker(firstKey, lastKey));
    }

    /**
     * Returns a descending, weakly consistent iterator over the keys from {@code lastKey} down to {@code firstKey},
     * both inclusive, without boxing. Positioning it and each step cost logarithmic time.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected PrimitiveIterator.OfLong newDescendingKeyIterator(long firstKey, long lastKey) {
        return new LongDoubleSkipListDescendingKeyIterator(newDescendingWalker(firstKey, lastKey));
    }

    /**
     * Returns a weakly consistent iterator over the values of the keys from {@code firstKey} to {@code lastKey}, both
     * inclusive, in the ascending order of the keys. Positioning it costs logarithmic time, constant from the least
     * {@code long}, and each step costs constant time but for the deleted nodes it passes.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected PrimitiveIterator.OfDouble newValueIterator(long firstKey, long lastKey) {
        return new LongDoubleSkipListValueIterator(newWalker(firstKey, lastKey));
    }

    /**
     * Returns a spliterator over the keys that {@code newKeyIterator} shows for the same bounds, both inclusive; it
     * is weakly consistent. Creating it costs what creating that iterator costs.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected Spliterator.OfLong newKeySpliterator(long firstKey, long lastKey) {
        return new LongDoubleSkipListKeySpliterator(newKeyIterator(firstKey, lastKey));
    }

    /**
     * Returns a spliterator over the values that {@code newValueIterator} shows for the same bounds, both inclusive;
     * it is weakly consistent. Creating it costs what creating that iterator costs.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected Spliterator.OfDouble newValueSpliterator(long firstKey, long lastKey) {
        return new LongDoubleSkipListValueSpliterator(newValueIterator(firstKey, lastKey));
    }

    /**
     * Returns a spliterator over what the mapper returns for each key from {@code firstKey} to {@code lastKey}, both
     * inclusive, with its value, in the ascending order of the keys; it is weakly consistent. Creating it costs what
     * positioning a walk costs: logarithmic time, constant from the least {@code long}.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected <T> Spliterator<T> newMappedSpliterator(
            long firstKey, long lastKey, LongDoubleToObjectFunction<? extends T> mapper) {
        return new LongDoubleSkipListMappedSpliterator<>(newWalker(firstKey, lastKey), mapper);
    }

    /**
     * Removes the mappings of the keys from {@code firstKey} to {@code lastKey}, both inclusive, one at a time along
     * a weakly consistent walk, so the operation is not atomic as a whole; returns whether it removed any. The cost is
     * that of the walk and one removal for each mapping.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected boolean removeEntryRange(long firstKey, long lastKey) {
        final LongDoubleSkipListWalker walker = newWalker(firstKey, lastKey);
        boolean changed = false;
        while (walker.hasNext()) {
            changed |= removeEntry(walker.nextNode().key);
        }
        return changed;
    }

    /**
     * Returns the node of the greatest key below the given one, or the head when there is none; null if the list has
     * never been updated.
     */
    @Nullable
    private LongDoubleMapNode nodeBelow(long key) {
        final LongDoubleMapNode base = baseHead();
        if (base == null) {
            return null;
        }
        final LongDoubleMapNode below = floorNode(key, false);
        if (below == null) {
            return base;
        }
        return below;
    }

    /**
     * Returns whether what follows a node shows the node to be the last one up to {@code lastKey}: nothing follows, or
     * a node of a greater key.
     */
    private static boolean endsRange(
            @Nullable LongDoubleMapNode following, long lastKey) {
        if (following == null) {
            return true;
        }
        return !(following instanceof LongDoubleMapMarker) && following.key > lastKey;
    }

    /**
     * Removes the mapping of the least key from {@code firstKey} to {@code lastKey}, both inclusive, hands its key and
     * value to the consumer and returns whether there was one. The mapping was the least of the range at some moment
     * during the call, it was removed by this call, and the consumer is called after the removal. One search and one
     * removal, logarithmic in the number of mappings; under contention both are repeated.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected boolean pollFirstEntry(long firstKey, long lastKey, LongDoubleConsumer consumer) {
        requireOrderedBounds(firstKey, lastKey);
        // The node deleted is the successor of a node below the range, so at the moment that link was read no key of
        // the range came before it. A predecessor that has been deleted and unlinked carries a marker, which successor
        // returns in place of a node, and then, as after an insertion or a lost deletion, the search is made again.
        // The loop ends because a round fails only when another thread has changed the list.
        while (true) {
            final LongDoubleMapNode before = nodeBelow(firstKey);
            if (before == null) {
                return false;
            }
            final LongDoubleMapNode first = successor(before);
            if (first == null) {
                return false;
            }
            if (first instanceof LongDoubleMapMarker || first.key < firstKey) {
                continue;
            }
            if (first.key > lastKey) {
                return false;
            }
            if (deleteFirst(before, first)) {
                finishRemoval(first.key);
                consumer.accept(first.key, first.value);
                return true;
            }
        }
    }

    /**
     * Removes the mapping of the greatest key from {@code firstKey} to {@code lastKey}, both inclusive, hands its key
     * and value to the consumer and returns whether there was one. The mapping was the greatest of the range at some
     * moment during the call, it was removed by this call, and the consumer is called after the removal. One search
     * and one removal, logarithmic in the number of mappings; under contention both are repeated.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected boolean pollLastEntry(long firstKey, long lastKey, LongDoubleConsumer consumer) {
        requireOrderedBounds(firstKey, lastKey);
        // The node is deleted only while what follows it is nothing or lies above the range, so it was the greatest of
        // the range when that was checked; a marker in that place means the node itself has been deleted. The loop ends
        // because a round fails only when another thread has deleted the node, written its value or changed what
        // follows it.
        while (true) {
            final LongDoubleMapNode node = floorNode(lastKey, true);
            if (node == null || node.key < firstKey) {
                return false;
            }
            final LongDoubleMapNode following = successor(node);
            if (!endsRange(following, lastKey)) {
                continue;
            }
            if (deleteBefore(node, following, node.value)) {
                finishRemoval(node.key);
                consumer.accept(node.key, node.value);
                return true;
            }
        }
    }

    /**
     * Deletes the node under its monitor if it is still live, still holds {@code expectedValue} and {@code following}
     * still follows it; returns whether it did. The marker is appended by one compare-and-set against that node, so it
     * fails if something was inserted behind the node since.
     */
    private static boolean deleteBefore(
            LongDoubleMapNode node, @Nullable LongDoubleMapNode following, double expectedValue) {
        synchronized (node) {
            if (isDeleted(node) || !sameValue(node.value, expectedValue)) {
                return false;
            }
            return NEXT.compareAndSet(node, following, new LongDoubleMapMarker(following));
        }
    }

    /**
     * Returns the number of mappings of the keys from {@code firstKey} to {@code lastKey}, both inclusive, counted by
     * walking them. Finding the start is logarithmic in the number of mappings and the walk is linear in the number
     * counted. The walk is weakly consistent.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected long countEntries(long firstKey, long lastKey) {
        final LongDoubleSkipListWalker walker = newWalker(firstKey, lastKey);
        long count = 0L;
        while (walker.hasNext()) {
            walker.nextNode();
            count++;
        }
        return count;
    }

    /**
     * Returns whether some mapping of a key from {@code firstKey} to {@code lastKey}, both inclusive, holds a value
     * equal to the given one. Finding the start is logarithmic in the number of mappings and the walk is linear in the
     * number of mappings of the range. The walk is weakly consistent.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected boolean containsEntryValue(long firstKey, long lastKey, double value) {
        final LongDoubleSkipListWalker walker = newWalker(firstKey, lastKey);
        while (walker.hasNext()) {
            if (sameValue(walker.nextNode().value, value)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Refuses bounds that are out of order.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    static void requireOrderedBounds(long firstKey, long lastKey) {
        if (firstKey > lastKey) {
            throw new IllegalArgumentException("firstKey (" + firstKey + ") is greater than lastKey (" + lastKey + ")");
        }
    }

    /**
     * Writes for each mapping a {@code true}, the key and the value, in ascending order of the keys, and a
     * {@code false} that ends the list. It is the serial form of this library's sorted maps: the proxy of a subclass
     * calls this method, and {@link #readEntries} reads what this method wrote. There is no count, because a skip
     * list has no table to size. The walk is the weakly consistent walk of the iterators: every mapping that is in the
     * map for the whole write is written once. The value of a node is read once, as a lookup reads it, and the node
     * is skipped if it is deleted after that read. The {@code false} ends the list, because no key or value of a
     * primitive map could mark its end.
     *
     * <p>The cost is linear in the number of mappings.
     *
     * @param stream the stream of the proxy of the subclass
     * @throws IOException if the stream cannot be written
     */
    protected void writeEntries(ObjectOutputStream stream) throws IOException {
        LongDoubleMapNode node = firstNode();
        while (node != null) {
            final double value = node.value;
            if (!isDeleted(node)) {
                stream.writeBoolean(true);
                stream.writeLong(node.key);
                stream.writeDouble(value);
            }
            node = nextLive(node);
        }
        stream.writeBoolean(false);
    }

    /**
     * Reads what {@code writeEntries} wrote into this map, by the ordinary insertion. The map must be newly built
     * and empty; it must not yet be visible to another thread, and this method is called once. A stream whose keys do
     * not ascend strictly is refused, because the form promises the order and a reader that trusts it can later build
     * the list in one pass.
     *
     * <p>The cost is one insertion for each mapping.
     *
     * @param stream the stream of the proxy of the subclass
     * @throws IOException if the stream cannot be read or its keys do not ascend strictly
     * @throws IllegalStateException if this map is not empty
     */
    protected void readEntries(ObjectInputStream stream) throws IOException {
        final long present = longEntryCount();
        if (present != 0L) {
            throw new IllegalStateException(
                    "readEntries needs a newly built, empty map, but this map holds " + present + " entries");
        }
        boolean first = true;
        long previous = 0L;
        while (stream.readBoolean()) {
            final long key = stream.readLong();
            final double value = stream.readDouble();
            if (!first && key <= previous) {
                throw new InvalidObjectException("keys must ascend strictly, but " + key + " follows " + previous);
            }
            putEntry(key, value, false);
            previous = key;
            first = false;
        }
    }
}
