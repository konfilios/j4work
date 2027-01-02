// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Objects;
import java.util.Iterator;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.BiFunction;
import java.util.function.LongFunction;
import org.j4work.collections.primitive.map.LongObjectMap;
import org.j4work.function.LongObjectConsumer;
import org.j4work.function.LongObjectToObjectFunction;
import org.jspecify.annotations.Nullable;

/**
 * The base of {@link LongObjectConcurrentSkipListMap}: a skip list from {@code long} keys to
 * {@code V} values and the operations on its mappings, as protected methods named after the entry. It is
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
 * <p><b>The deletion mark</b> is the JDK's. The value of a node is volatile and nullable, and every write of it is a
 * compare-and-set from the value just read: a mapping is gone at the moment its value is set to null, and a node is
 * live exactly when its value is not null. The head and the markers hold null and are never live. The remover then
 * appends a marker ({@code LongObjectMapMarker}) to the node and unlinks both, and a thread that meets a node whose
 * value is null helps with those two steps, so nothing is inserted behind a dead node. A replacement and a removal of
 * one key are compare-and-sets from the same value, so they can never both succeed on it, and no monitor is taken
 * anywhere. A reader reads the value once: null means absent. The compound operations ({@code merge} and the compute
 * family) call their function on the value they read and compare-and-set the result; when another thread has written
 * the value meanwhile they read again and call the function again, and {@code computeIfAbsent} calls its function at
 * most once and drops the result when another thread entered the key first.
 *
 * <p><b>Linearization points.</b>
 * <ul>
 *   <li>Insertion of an absent key: the successful compare-and-set that links the new node into {@code before.next}.
 *       A call that finds the key already live linearizes at the read of its value.</li>
 *   <li>Lookup: the read of the value of the node; null, or no live node, is absence.</li>
 *   <li>Replacing a value, {@code merge} and the compute family on a present key: the compare-and-set of the new
 *       value.</li>
 *   <li>Deletion, by {@code remove} or a compute that returns null: the compare-and-set of the value to null. Of
 *       several threads deleting one key exactly one wins, and its result is the value its own compare-and-set took
 *       out. A poll deletes in the same way, but it is not linearizable in general, as the polls of the JDK's skip
 *       lists are not: an insertion of a smaller key and a later read of the polled key can both complete between the
 *       moment the mapping was the first (last) and its removal. What a poll guarantees is that the mapping handed
 *       over was the first (last) mapping of the map at some moment during the call, and that no other call is
 *       handed the same mapping: the value is read, the position is checked, and only then is the value set to null
 *       by compare-and-set from the value that was read.</li>
 *   <li>A conditional operation that finds the value not matching: the read of the value.</li>
 *   <li>Traversals and ranges: none; they are weakly consistent, as is {@code size}, which is an estimate.</li>
 * </ul>
 *
 * <p><b>Invariants.</b> The keys of live nodes of the base list ascend strictly. The head of the base list is a
 * {@code LongObjectMapHead}, never deleted and never a marker. A marker's {@code next} is the node that followed the
 * deleted node. A node that is deleted but not yet unlinked is skipped by every traversal. An index node never leads
 * to a node that is not on the base list, but it may lead to a deleted one until a search unlinks it.
 *
 * <p>The count is a {@code LongAdder} created at the first update, so an empty map is the list head and nothing else.
 *
 * @param <V> the type of the values
 */
public abstract class AbstractLongObjectConcurrentSkipListMap<V> {

    /**
     * The result of a walk that found no node; any head node stands for it.
     */
    private static final LongObjectMapNode<?> NO_NODE = new LongObjectMapHead<>();

    /**
     * The consumer {@code clearEntries} hands each removed mapping to: it does nothing with it.
     */
    private static final LongObjectConsumer<@Nullable Object> DISCARD = (key, value) -> { };

    private static final VarHandle HEAD;
    private static final VarHandle ADDER;
    private static final VarHandle NEXT;
    private static final VarHandle VALUE;
    private static final VarHandle RIGHT;

    static {
        try {
            final MethodHandles.Lookup lookup = MethodHandles.lookup();
            HEAD = lookup.findVarHandle(
                    AbstractLongObjectConcurrentSkipListMap.class, "head", LongObjectMapIndex.class);
            ADDER = lookup.findVarHandle(AbstractLongObjectConcurrentSkipListMap.class, "adder", LongAdder.class);
            NEXT = lookup.findVarHandle(LongObjectMapNode.class, "next", LongObjectMapNode.class);
            VALUE = lookup.findVarHandle(LongObjectMapNode.class, "value", Object.class);
            RIGHT = lookup.findVarHandle(LongObjectMapIndex.class, "right", LongObjectMapIndex.class);
        } catch (ReflectiveOperationException failure) {
            throw new ExceptionInInitializerError(failure);
        }
    }

    /**
     * The topmost head index, or null until the first insertion. Written only by compare-and-set; read after an
     * acquire fence.
     */
    @Nullable
    private LongObjectMapIndex<V> head;

    /**
     * The key count, created at the first update.
     */
    @Nullable
    private LongAdder adder;

    /**
     * Creates an empty list. Nothing is allocated for the list until its first update.
     */
    protected AbstractLongObjectConcurrentSkipListMap() {
        super();
    }

    // ---- small predicates and the count ----

    /**
     * Returns whether the node has been deleted: the value of its mapping has been set to null. The head holds no value
     * and is never deleted; a marker is not asked.
     */
    static <V> boolean isDeleted(LongObjectMapNode<V> node) {
        return node.value == null && !(node instanceof LongObjectMapHead);
    }

    /**
     * Returns whether the node holds a key that has not been deleted.
     */
    static <V> boolean isLive(LongObjectMapNode<V> node) {
        return !(node instanceof LongObjectMapMarker) && !isDeleted(node);
    }

    /**
     * Returns the node itself, or null for the result that stands for no node.
     */
    @Nullable
    static <V> LongObjectMapNode<V> dataNodeOrNull(@Nullable LongObjectMapNode<V> node) {
        if (node instanceof LongObjectMapHead) {
            return null;
        }
        return node;
    }

    /**
     * Returns the result that stands for no node, typed for this map's values. The stand-in is one head shared by every
     * map; it holds no value, so its type argument is of no consequence.
     */
    private static <V> LongObjectMapNode<V> noNode() {
        @SuppressWarnings("unchecked") final LongObjectMapNode<V> result = (LongObjectMapNode<V>) NO_NODE;
        return result;
    }

    /**
     * Returns the live node after the given one in a read-only walk of the base list, skipping deleted nodes and
     * markers, or null at the end. Nothing is unlinked, so a traversal costs its readers no writes.
     */
    @Nullable
    static <V> LongObjectMapNode<V> nextLive(LongObjectMapNode<V> from) {
        LongObjectMapNode<V> node = from.next;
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
    LongObjectMapNode<V> baseHead() {
        VarHandle.acquireFence();
        final LongObjectMapIndex<V> top = head;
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
    LongObjectMapNode<V> findPredecessor(long key) {
        VarHandle.acquireFence();
        LongObjectMapIndex<V> level = head;
        if (level == null) {
            return null;
        }
        while (true) {
            level = advanceRight(level, key);
            final LongObjectMapIndex<V> lower = level.down;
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
    private static <V> LongObjectMapIndex<V> advanceRight(LongObjectMapIndex<V> start, long key) {
        LongObjectMapIndex<V> current = start;
        LongObjectMapIndex<V> right = current.right;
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
     * is a node that was live when it was read, a marker ({@code LongObjectMapMarker}) if the given node has itself
     * been deleted, or null at the end of the list. Retries until its own unlinking succeeds or another thread's has
     * made it unnecessary: the compare-and-set that fails has lost to a change of {@code before.next}, which the next
     * read sees.
     */
    @Nullable
    static <V> LongObjectMapNode<V> successor(LongObjectMapNode<V> before) {
        LongObjectMapNode<V> next = before.next;
        while (next != null && !(next instanceof LongObjectMapMarker) && isDeleted(next)) {
            unlinkNode(before, next);
            next = before.next;
        }
        return next;
    }

    /**
     * Unlinks a deleted node, with its marker, from its predecessor by one compare-and-set. The marker is appended
     * first if the node has none. The compare-and-set fails harmlessly if the predecessor has changed or been deleted
     * itself.
     */
    static <V> void unlinkNode(LongObjectMapNode<V> before, LongObjectMapNode<V> deleted) {
        NEXT.compareAndSet(before, deleted, markDeleted(deleted));
    }

    /**
     * Makes sure a marker follows the deleted node and returns the node behind the marker. The marker is appended by
     * one compare-and-set against the {@code next} that was read, so it fails, and the loop reads again, when
     * something was inserted behind the node or another thread appended the marker first; either way the node that
     * was behind the deleted one is kept, because the marker points to it.
     */
    @Nullable
    private static <V> LongObjectMapNode<V> markDeleted(LongObjectMapNode<V> deleted) {
        while (true) {
            final LongObjectMapNode<V> following = deleted.next;
            if (following instanceof LongObjectMapMarker) {
                return following.next;
            }
            if (NEXT.compareAndSet(deleted, following, new LongObjectMapMarker<>(following))) {
                return following;
            }
        }
    }

    // ---- lookup ----

    /**
     * Returns the live node of the key, or null if the key has none, without writing: the index levels are descended
     * as by {@code findPredecessor} (which unlinks the indexes of deleted nodes), and the base list is walked
     * read-only. The node found may be deleted by the time the caller uses it; a caller reads its value once, and null
     * means that it has been.
     */
    @Nullable
    LongObjectMapNode<V> findLiveNode(long key) {
        final LongObjectMapNode<V> before = findPredecessor(key);
        if (before == null) {
            return null;
        }
        LongObjectMapNode<V> node = before.next;
        while (node != null) {
            if (isLive(node) && Long.compare(key, node.key) <= 0) {
                return nodeOfKeyOrNull(node, key);
            }
            node = node.next;
        }
        return null;
    }

    @Nullable
    private static <V> LongObjectMapNode<V> nodeOfKeyOrNull(LongObjectMapNode<V> node, long key) {
        if (node.key == key) {
            return node;
        }
        return null;
    }

    /**
     * Returns the value of the key, or null if the key has no live node. The value is read once: null means that the
     * mapping was deleted after the node was found.
     *
     * <p>The cost is logarithmic in the number of mappings. It takes no lock and is atomic per key: a write made at
     * the same time is seen wholly or not at all.
     */
    @Nullable
    protected V findEntryValue(long key) {
        final LongObjectMapNode<V> node = findLiveNode(key);
        if (node == null) {
            return null;
        }
        return node.value;
    }

    /**
     * Returns the value of the key, or {@code defaultValue} if the key has no live node.
     *
     * <p>The cost is logarithmic in the number of mappings. It takes no lock and is atomic per key: a write made at
     * the same time is seen wholly or not at all.
     */
    @Nullable
    protected V findEntryValue(long key, @Nullable V defaultValue) {
        final V value = findEntryValue(key);
        if (value == null) {
            return defaultValue;
        }
        return value;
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
     * Returns whether some live node holds a value equal to the given one: a walk of the whole base list, which is
     * weakly consistent. The given value's {@code equals} is called on each stored value.
     *
     * <p>The cost is linear in the number of mappings.
     */
    protected boolean containsEntryValue(Object value) {
        Objects.requireNonNull(value, "value");
        LongObjectMapNode<V> node = firstNode();
        while (node != null) {
            if (value.equals(node.value)) {
                return true;
            }
            node = nextLive(node);
        }
        return false;
    }

    // ---- insertion ----

    /**
     * Links a new node of the key and the value if the key has no live node, and returns null; otherwise links nothing
     * and returns the live node of the key, whose value the caller may then write. Lock-free: the node is linked by one
     * compare-and-set on the {@code next} of its predecessor, and the attempt restarts from a fresh predecessor when
     * that predecessor has been deleted or the compare-and-set loses to another thread.
     */
    @Nullable
    LongObjectMapNode<V> insertOrFind(long key, V value) {
        while (true) {
            VarHandle.acquireFence();
            final LongObjectMapIndex<V> top = head;
            if (top == null) {
                initializeHead();
                continue;
            }
            final LongObjectMapNode<V> start = findPredecessor(key);
            if (start == null) {
                continue;
            }
            final LongObjectMapNode<V> found = insertAfter(start, key, value, top);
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
        HEAD.compareAndSet(this, null, new LongObjectMapIndex<>(new LongObjectMapHead<>(), null, null));
    }

    /**
     * Walks the base list from a predecessor to the place of the key and links a new node there, unless the key is
     * live. Returns the live node of the key, {@code NO_NODE} if it linked, or null when the walk meets a marker (the
     * node it stands on has been deleted and nothing can be appended to it) and must start again. A lost
     * compare-and-set is retried by the loop, which reads {@code next} again.
     */
    @Nullable
    private LongObjectMapNode<V> insertAfter(LongObjectMapNode<V> start, long key, V value, LongObjectMapIndex<V> top) {
        LongObjectMapNode<V> before = start;
        while (true) {
            final LongObjectMapNode<V> next = successor(before);
            if (next instanceof LongObjectMapMarker) {
                return null;
            }
            if (next != null && Long.compare(key, next.key) > 0) {
                before = next;
            } else if (next != null && next.key == key) {
                return next;
            } else if (tryLink(before, next, key, value, top)) {
                return noNode();
            }
        }
    }

    /**
     * Links a new node between {@code before} and {@code next} by one compare-and-set on {@code before.next}, which
     * fails if anything was inserted, deleted or marked there since {@code next} was read. A node that is linked may be
     * given an index tower, and is counted.
     */
    private boolean tryLink(
            LongObjectMapNode<V> before, @Nullable LongObjectMapNode<V> next, long key, V value,
            LongObjectMapIndex<V> top) {
        final LongObjectMapNode<V> created = new LongObjectMapNode<>(key, value, next);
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
    private void addIndexTower(LongObjectMapNode<V> created, LongObjectMapIndex<V> top) {
        if (!TowerBits.isOneInEight(ThreadLocalRandom.current().nextInt())) {
            return;
        }
        long bits = ThreadLocalRandom.current().nextLong();
        int skips = levelsBelow(top);
        LongObjectMapIndex<V> tower = null;
        while (true) {
            tower = new LongObjectMapIndex<>(created, tower, null);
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
    private static <V> int levelsBelow(LongObjectMapIndex<V> top) {
        int levels = 0;
        LongObjectMapIndex<V> level = top.down;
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
    private void publishTower(
            LongObjectMapIndex<V> top, LongObjectMapNode<V> created, LongObjectMapIndex<V> tower, int skips) {
        final boolean linked = addIndices(top, skips, tower);
        if (linked && skips < 0 && head == top) {
            final LongObjectMapIndex<V> topIndex = new LongObjectMapIndex<>(created, tower, null);
            HEAD.compareAndSet(this, top, new LongObjectMapIndex<>(top.node, top, topIndex));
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
    private static <V> boolean addIndices(
            @Nullable LongObjectMapIndex<V> start, int skips, @Nullable LongObjectMapIndex<V> tower) {
        if (start == null || tower == null) {
            return false;
        }
        return addIndicesFrom(start, skips, tower);
    }

    /**
     * The walk of {@code addIndices} for a start and a tower that exist: it returns false when the tower is stale.
     */
    private static <V> boolean addIndicesFrom(LongObjectMapIndex<V> start, int skips, LongObjectMapIndex<V> tower) {
        LongObjectMapIndex<V> current = start;
        int remaining = skips;
        boolean retrying = false;
        while (true) {
            current = spliceBefore(current, tower.node.key);
            if (current == null) {
                return false;
            }
            final LongObjectMapIndex<V> lower = current.down;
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
    private static <V> LongObjectMapIndex<V> spliceBefore(LongObjectMapIndex<V> start, long key) {
        LongObjectMapIndex<V> current = start;
        while (true) {
            final LongObjectMapIndex<V> right = current.right;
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
    private static <V> boolean linkTower(LongObjectMapIndex<V> before, LongObjectMapIndex<V> tower) {
        final LongObjectMapIndex<V> right = before.right;
        if (right != null && Long.compare(tower.node.key, right.node.key) >= 0) {
            return false;
        }
        tower.right = right;
        return RIGHT.compareAndSet(before, right, tower);
    }

    // ---- deletion ----

    /**
     * Tidies after a deletion: the topmost index levels are dropped if they look empty, the deleted node and its
     * indexes are unlinked by a walk to the key (which unlinks every deleted node it meets), and the removal is
     * counted. Takes no lock.
     */
    private void finishRemoval(long key) {
        tryReduceLevel();
        ceilingNode(key, true);
        addCount(-1L);
    }

    /**
     * Removes the key; returns the value it had, or null if it was not in the map.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    @Nullable
    protected V removeEntry(long key) {
        return replaceNode(key, null, null);
    }

    /**
     * Removes the key if its value equals {@code expectedValue}; returns the value it removed, or null if nothing was
     * removed.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    @Nullable
    protected V removeEntry(long key, Object expectedValue) {
        Objects.requireNonNull(expectedValue, "value");
        return replaceNode(key, expectedValue, null);
    }

    // ---- put and replace ----

    /**
     * Associates the value with the key; with {@code onlyIfAbsent}, a key that has a value keeps it. Returns the value
     * the key had, or null if it was not in the map. A node whose value is found null has been deleted and is left to
     * be unlinked, and the loop inserts afresh.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    @Nullable
    protected V putEntry(long key, V value, boolean onlyIfAbsent) {
        Objects.requireNonNull(value, "value");
        LongObjectMapNode<V> node = insertOrFind(key, value);
        while (node != null) {
            final V previous = swapValue(node, value, onlyIfAbsent);
            if (previous != null) {
                return previous;
            }
            node = insertOrFind(key, value);
        }
        return null;
    }

    /**
     * Sets the value of a node to {@code newValue}, or leaves it when {@code onlyIfAbsent}; returns the value the node
     * had, or null if it has been deleted. The compare-and-set is from the value that was read, so a removal, which
     * sets the value to null, and this write can never both succeed; when it loses to a write of the value, the value
     * is read again.
     */
    @Nullable
    V swapValue(LongObjectMapNode<V> node, V newValue, boolean onlyIfAbsent) {
        while (true) {
            final V current = node.value;
            if (current == null) {
                return null;
            }
            if (onlyIfAbsent || VALUE.compareAndSet(node, current, newValue)) {
                return current;
            }
        }
    }

    /**
     * Replaces the value of the key if it has one; returns the previous value, or null if the key was absent (nothing
     * is then entered).
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    @Nullable
    protected V replaceEntry(long key, V newValue) {
        Objects.requireNonNull(newValue, "value");
        return replaceNode(key, null, newValue);
    }

    /**
     * Replaces the value of the key by {@code newValue} if it equals {@code oldValue}; returns the previous value, or
     * null if nothing was replaced.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    @Nullable
    protected V replaceEntry(long key, V oldValue, V newValue) {
        Objects.requireNonNull(oldValue, "oldValue");
        Objects.requireNonNull(newValue, "newValue");
        return replaceNode(key, oldValue, newValue);
    }

    /**
     * The walk behind the removals and the replacements of one key: sets the value of the key to {@code newValue}, or
     * deletes the mapping when {@code newValue} is null, but only if the current value equals {@code expected} when
     * that is non-null. Returns the value that was replaced or removed, or null if nothing was changed. The
     * compare-and-set is from the reference that was compared, so it fails if another thread wrote the value
     * meanwhile, and the walk reads again; a node whose value is null has been deleted, and the key is searched for
     * again. The removal is tidied after its compare-and-set, which is the only place the count goes down.
     */
    @Nullable
    private V replaceNode(long key, @Nullable Object expected, @Nullable V newValue) {
        while (true) {
            final LongObjectMapNode<V> node = findLiveNode(key);
            if (node == null) {
                return null;
            }
            final V current = node.value;
            if (current == null) {
                continue;
            }
            if (expected != null && !expected.equals(current)) {
                return null;
            }
            if (VALUE.compareAndSet(node, current, newValue)) {
                if (newValue == null) {
                    finishRemoval(key);
                }
                return current;
            }
        }
    }

    // ---- compute family ----

    /**
     * If the key has no value, computes one with the function and enters it unless it is null; returns the value the
     * key has afterwards (null if the function returned null). The function runs at most once, outside any other
     * action on the map: if another thread entered the key meanwhile, the result is discarded and that thread's value
     * is returned.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    @Nullable
    protected V computeEntryIfAbsent(long key, LongFunction<? extends @Nullable V> mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        final V existing = findEntryValue(key);
        if (existing != null) {
            return existing;
        }
        final V computed = mappingFunction.apply(key);
        if (computed == null) {
            return null;
        }
        final V raced = putEntry(key, computed, true);
        if (raced == null) {
            return computed;
        }
        return raced;
    }

    /**
     * If the key has no value, associates it with {@code value}; otherwise replaces its value by the result of the
     * function applied to the old value and {@code value}, or removes the mapping if the result is null. Returns the
     * new value. When another thread writes the value between the read and the compare-and-set, the value is read
     * again and the function is called again.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    @Nullable
    protected V mergeEntry(
            long key, V value, BiFunction<? super V, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        while (true) {
            final V previous = putEntry(key, value, true);
            if (previous == null) {
                return value;
            }
            final V merged = remappingFunction.apply(previous, value);
            if (exchangeValue(key, previous, merged)) {
                return merged;
            }
        }
    }

    /**
     * If the key has a value, computes a new one from the key and the current value, or removes the mapping if the
     * function returns null. Returns the new value, or null if the key was absent (the function is then not called) or
     * was removed. When another thread writes the value meanwhile, the value is read again and the function is called
     * again.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    @Nullable
    protected V computeEntryIfPresent(
            long key, LongObjectToObjectFunction<? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        while (true) {
            final V current = findEntryValue(key);
            if (current == null) {
                return null;
            }
            final V computed = remappingFunction.apply(key, current);
            if (exchangeValue(key, current, computed)) {
                return computed;
            }
        }
    }

    /**
     * Computes a new value from the key and its current value, which is null if the key is absent; the mapping is
     * removed (or not made) if the function returns null. Returns the new value, or null if there is none. When
     * another thread changes the key between the read and the write, the value is read again and the function is
     * called again.
     *
     * <p>The cost is logarithmic in the number of mappings, repeated for each attempt lost to another thread; the
     * operation is atomic per key.
     */
    @Nullable
    protected V computeEntry(
            long key, LongObjectToObjectFunction<? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        // the declared type fixes the value type of the view; the call alone would infer the wildcard's capture
        final LongObjectToObjectFunction<@Nullable V, ? extends @Nullable V> function =
                acceptingAbsentValue(remappingFunction);
        while (true) {
            final V current = findEntryValue(key);
            final V computed = function.apply(key, current);
            if (settleComputation(key, current, computed)) {
                return computed;
            }
        }
    }

    /**
     * Returns the function typed as one that accepts null. A function that accepts any supertype of the value type
     * accepts the value type, and a function of a key that was absent receives null in place of the value; Java cannot
     * say that at a call through the wildcard {@code ? super @Nullable V}, so the function is viewed as the one it is.
     */
    private static <V> LongObjectToObjectFunction<@Nullable V, ? extends @Nullable V> acceptingAbsentValue(
            LongObjectToObjectFunction<? super @Nullable V, ? extends @Nullable V> function) {
        // the wildcard admits only functions whose first type argument is a supertype of the nullable value type
        @SuppressWarnings("unchecked") final LongObjectToObjectFunction<@Nullable V, ? extends @Nullable V> accepting =
                (LongObjectToObjectFunction<@Nullable V, ? extends @Nullable V>) function;
        return accepting;
    }

    /**
     * Writes the result of a computation, or deletes the mapping if it is null, provided that the key still has the
     * very object the result was computed from. The compare-and-set is from that object and not from an equal one:
     * another thread may have written an object that is equal and carries a different state, and that write would be
     * lost. Returns false if the value is another object by now or the key is gone; the caller then computes again.
     */
    private boolean exchangeValue(long key, V current, @Nullable V computed) {
        final LongObjectMapNode<V> node = findLiveNode(key);
        if (node == null || !VALUE.compareAndSet(node, current, computed)) {
            return false;
        }
        if (computed == null) {
            finishRemoval(key);
        }
        return true;
    }

    /**
     * Writes the result of a computation for a key whose value was {@code current} when it was read: a replacement or
     * a removal for a present key, an insertion for an absent one. Returns false if another thread got in between.
     */
    private boolean settleComputation(long key, @Nullable V current, @Nullable V computed) {
        if (current != null) {
            return exchangeValue(key, current, computed);
        }
        if (computed == null) {
            return true;
        }
        return putEntry(key, computed, true) == null;
    }

    /**
     * Replaces the value of a mapping by the result of the function applied to its key and value. A node whose value
     * is null has been deleted and is skipped. When another thread writes the value between the read and the
     * compare-and-set, the value is read again and the function is called again.
     */
    void replaceValueOf(LongObjectMapNode<V> node, LongObjectToObjectFunction<? super V, ? extends V> function) {
        while (true) {
            final V current = node.value;
            if (current == null) {
                return;
            }
            final V replacement = Objects.requireNonNull(function.apply(node.key, current), "replacement");
            if (VALUE.compareAndSet(node, current, replacement)) {
                return;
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
        final LongObjectMapIndex<V> top = head;
        if (top == null || top.right != null) {
            return;
        }
        final LongObjectMapIndex<V> second = top.down;
        if (second == null || second.right != null) {
            return;
        }
        final LongObjectMapIndex<V> third = second.down;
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
    LongObjectMapNode<V> firstNode() {
        final LongObjectMapNode<V> base = baseHead();
        if (base == null) {
            return null;
        }
        return successor(base);
    }

    /**
     * Removes the least mapping and hands its key and value to the consumer; returns false if the map is empty. The
     * first node is read and deleted by {@link #deleteFirst}, which reads the value, checks that the node is still the
     * first, and only then sets the value to null; if that fails the poll starts again from the head. So the value
     * handed over is the one the node's own compare-and-set took out, and no other call is handed the same mapping.
     */
    protected boolean removeFirstEntry(LongObjectConsumer<? super V> consumer) {
        final LongObjectMapNode<V> base = baseHead();
        if (base == null) {
            return false;
        }
        while (true) {
            final LongObjectMapNode<V> first = successor(base);
            if (first == null) {
                return false;
            }
            if (deleteFirst(base, first, consumer)) {
                return true;
            }
        }
    }

    /**
     * Deletes the node if it is live and still the first node after {@code base}; returns whether it did. The value is
     * read first, then the position is checked, then the value is set to null by compare-and-set from the value that
     * was read, in this order: a mapping that was replaced or removed in between makes the compare-and-set fail.
     * {@code successor} takes no lock and only unlinks deleted nodes by compare-and-set, so calling it here cannot
     * wait for another thread.
     */
    private boolean deleteFirst(
            LongObjectMapNode<V> base, LongObjectMapNode<V> node, LongObjectConsumer<? super V> consumer) {
        final V value = node.value;
        if (value == null || successor(base) != node) {
            return false;
        }
        if (!VALUE.compareAndSet(node, value, null)) {
            return false;
        }
        finishRemoval(node.key);
        consumer.accept(node.key, value);
        return true;
    }

    /**
     * Returns the greatest live node, or null if the map is empty. A node found may be deleted by the time the caller
     * looks at it; the walk is repeated until the node it returns was live when it was last looked at.
     */
    @Nullable
    LongObjectMapNode<V> lastNode() {
        while (true) {
            final LongObjectMapNode<V> start = rightmostBase(false);
            if (start == null) {
                return null;
            }
            final LongObjectMapNode<V> last = lastFrom(start);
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
    private static <V> LongObjectMapNode<V> lastFrom(LongObjectMapNode<V> start) {
        LongObjectMapNode<V> before = start;
        while (true) {
            final LongObjectMapNode<V> next = successor(before);
            if (next == null) {
                return before;
            }
            if (next instanceof LongObjectMapMarker) {
                return null;
            }
            before = next;
        }
    }

    /**
     * Removes the greatest mapping and hands its key and value to the consumer; returns false if the map is empty.
     * Retries from a fresh predecessor when the walk meets a marker. The deletion is made only if the node is still
     * last, so the mapping handed over was the last mapping of the map at some moment during the call, and no other
     * call is handed the same mapping.
     */
    protected boolean removeLastEntry(LongObjectConsumer<? super V> consumer) {
        while (true) {
            final LongObjectMapNode<V> start = rightmostBase(true);
            if (start == null) {
                return false;
            }
            final LongObjectMapNode<V> removed = removeLastFrom(start, consumer);
            if (removed != null) {
                return !(removed instanceof LongObjectMapHead);
            }
        }
    }

    /**
     * Walks to the last node from a predecessor that is before it and deletes it; returns the node deleted, the head
     * if the list is empty, or null if the walk must start again (it met a marker). The node is left as it is, and the
     * walk goes on, when it is deleted, when another node follows it, or when its value is no longer the one read just
     * before, because another thread has replaced or removed it.
     */
    @Nullable
    private LongObjectMapNode<V> removeLastFrom(LongObjectMapNode<V> start, LongObjectConsumer<? super V> consumer) {
        LongObjectMapNode<V> before = start;
        while (true) {
            final LongObjectMapNode<V> node = successor(before);
            if (node == null) {
                if (before instanceof LongObjectMapHead) {
                    return before;
                }
                return null;
            }
            if (node instanceof LongObjectMapMarker) {
                return null;
            }
            if (node.next != null) {
                before = node;
            } else if (deleteLast(node, consumer)) {
                return node;
            }
        }
    }

    /**
     * Deletes the node if it is live and still last; returns whether it did. The value is read first, then the
     * position is checked ({@code next} is null), then the value is set to null by compare-and-set from the value that
     * was read, in this order. Something inserted behind the node after the check is not seen by the compare-and-set:
     * the mapping was the last one at the check, which is what a poll promises.
     */
    private boolean deleteLast(LongObjectMapNode<V> node, LongObjectConsumer<? super V> consumer) {
        final V value = node.value;
        if (value == null || node.next != null) {
            return false;
        }
        if (!VALUE.compareAndSet(node, value, null)) {
            return false;
        }
        finishRemoval(node.key);
        consumer.accept(node.key, value);
        return true;
    }

    /**
     * Descends the index levels along their right edge and returns the node of the base list where the descent ends.
     * With {@code stayBeforeLast} the descent does not step onto an index whose node is the last of the base list, so
     * that the node returned has a successor to remove; without it the descent goes as far right as it can.
     */
    @Nullable
    private LongObjectMapNode<V> rightmostBase(boolean stayBeforeLast) {
        VarHandle.acquireFence();
        LongObjectMapIndex<V> level = head;
        if (level == null) {
            return null;
        }
        while (true) {
            level = advanceToEnd(level, stayBeforeLast);
            final LongObjectMapIndex<V> lower = level.down;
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
    private static <V> LongObjectMapIndex<V> advanceToEnd(LongObjectMapIndex<V> start, boolean stayBeforeLast) {
        LongObjectMapIndex<V> current = start;
        LongObjectMapIndex<V> right = current.right;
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
    LongObjectMapNode<V> ceilingNode(long key, boolean inclusive) {
        while (true) {
            final LongObjectMapNode<V> start = findPredecessor(key);
            if (start == null) {
                return null;
            }
            final LongObjectMapNode<V> found = ceilingFrom(start, key, inclusive);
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
    private static <V> LongObjectMapNode<V> ceilingFrom(LongObjectMapNode<V> start, long key, boolean inclusive) {
        LongObjectMapNode<V> before = start;
        while (true) {
            final LongObjectMapNode<V> next = successor(before);
            if (next == null) {
                return noNode();
            }
            if (next instanceof LongObjectMapMarker) {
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
    LongObjectMapNode<V> floorNode(long key, boolean inclusive) {
        while (true) {
            final LongObjectMapNode<V> start = findPredecessor(key);
            if (start == null) {
                return null;
            }
            final LongObjectMapNode<V> found = floorFrom(start, key, inclusive);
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
    private static <V> LongObjectMapNode<V> floorFrom(LongObjectMapNode<V> start, long key, boolean inclusive) {
        LongObjectMapNode<V> before = start;
        while (true) {
            final LongObjectMapNode<V> next = successor(before);
            if (next == null) {
                return before;
            }
            if (next instanceof LongObjectMapMarker) {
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
        boolean removed = removeFirstEntry(DISCARD);
        while (removed) {
            removed = removeFirstEntry(DISCARD);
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
    static <V> OptionalLong optionalOf(@Nullable LongObjectMapNode<V> node) {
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
        final LongObjectSkipListWalker<V> walker = newWalker(firstKey, lastKey);
        while (walker.hasNext()) {
            final long key = walker.nextNode().key;
            total += Long.hashCode(key) ^ walker.takenValue().hashCode();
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
        final LongObjectSkipListWalker<V> walker = newWalker(firstKey, lastKey);
        while (walker.hasNext()) {
            final long key = walker.nextNode().key;
            text.append(key).append('=').append(walker.takenValue());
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
     * compared by {@code equals}. Each mapping of either side is looked up in the other, one at a time: one search,
     * logarithmic in the number of mappings, for each mapping of {@code other}, and one walk of the range with one
     * lookup in {@code other} for each mapping of it. The result is misleading if either side is updated during the
     * call.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected boolean hasSameEntriesAs(long firstKey, long lastKey, LongObjectMap<?> other) {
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
     * Returns whether every mapping of {@code other} has its key within the bounds and is in the list with an equal
     * value.
     */
    private boolean holdsEveryEntryOf(long firstKey, long lastKey, LongObjectMap<?> other) {
        return other.forEachWhile((key, value) ->
                isWithin(key, firstKey, lastKey) && value.equals(findEntryValue(key)));
    }

    /**
     * Returns whether every mapping of the range is in {@code other} with an equal value.
     */
    private boolean isHeldWhollyBy(long firstKey, long lastKey, LongObjectMap<?> other) {
        final LongObjectSkipListWalker<V> walker = newWalker(firstKey, lastKey);
        while (walker.hasNext()) {
            final long key = walker.nextNode().key;
            if (!walker.takenValue().equals(other.get(key))) {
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
    LongObjectSkipListWalker<V> newWalker(long firstKey, long lastKey) {
        requireOrderedBounds(firstKey, lastKey);
        return walkerUpTo(startNode(firstKey), lastKey);
    }

    /**
     * Returns the node a walk from the given key starts at, or null when there is none.
     */
    @Nullable
    private LongObjectMapNode<V> startNode(long firstKey) {
        // Every key is at least the least one, so the front of the list is the start and no search is made for it
        if (firstKey == Long.MIN_VALUE) {
            return firstNode();
        }
        return ceilingNode(firstKey, true);
    }

    /**
     * Returns a walk from the given node to the keys up to {@code lastKey}.
     */
    private LongObjectSkipListWalker<V> walkerUpTo(
            @Nullable LongObjectMapNode<V> start, long lastKey) {
        // No key is past the greatest one, so the unbounded walk is taken: it makes no comparison per element
        if (lastKey == Long.MAX_VALUE) {
            return new LongObjectSkipListWalker<>(start);
        }
        return new LongObjectSkipListWalker<>(start, lastKey);
    }

    /**
     * Returns a descending walk over the mappings from {@code lastKey} down to {@code firstKey}, both inclusive,
     * positioned when this method is called; the walk is weakly consistent. Positioning it and each step cost
     * logarithmic time.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    LongObjectSkipListDescendingWalker<V> newDescendingWalker(long firstKey, long lastKey) {
        requireOrderedBounds(firstKey, lastKey);
        return new LongObjectSkipListDescendingWalker<>(this, floorNode(lastKey, true), firstKey);
    }

    /**
     * Returns a new cursor over the mappings of the keys from {@code firstKey} to {@code lastKey}, both inclusive,
     * that stands before {@code firstKey}. The cursor is for one thread and weakly consistent. Creating it searches
     * nothing; its steps cost what {@link LongObjectSkipListCursor} says.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected LongObjectSkipListCursor<V> newEntryCursor(long firstKey, long lastKey) {
        requireOrderedBounds(firstKey, lastKey);
        return new LongObjectSkipListCursor<>(this, firstKey, lastKey);
    }

    /**
     * Returns an ascending, weakly consistent iterator over the keys from {@code firstKey} to {@code lastKey}, both
     * inclusive, without boxing. Positioning it costs logarithmic time, constant from the least {@code long}, and each
     * step costs constant time but for the deleted nodes it passes.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected PrimitiveIterator.OfLong newKeyIterator(long firstKey, long lastKey) {
        return new LongObjectSkipListKeyIterator<>(newWalker(firstKey, lastKey));
    }

    /**
     * Returns a descending, weakly consistent iterator over the keys from {@code lastKey} down to {@code firstKey},
     * both inclusive, without boxing. Positioning it and each step cost logarithmic time.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected PrimitiveIterator.OfLong newDescendingKeyIterator(long firstKey, long lastKey) {
        return new LongObjectSkipListDescendingKeyIterator<>(newDescendingWalker(firstKey, lastKey));
    }

    /**
     * Returns a weakly consistent iterator over the values of the keys from {@code firstKey} to {@code lastKey}, both
     * inclusive, in the ascending order of the keys. Positioning it costs logarithmic time, constant from the least
     * {@code long}, and each step costs constant time but for the deleted nodes it passes.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected Iterator<V> newValueIterator(long firstKey, long lastKey) {
        return new LongObjectSkipListValueIterator<>(newWalker(firstKey, lastKey));
    }

    /**
     * Returns a spliterator over the keys that {@code newKeyIterator} shows for the same bounds, both inclusive; it
     * is weakly consistent. Creating it costs what creating that iterator costs.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected Spliterator.OfLong newKeySpliterator(long firstKey, long lastKey) {
        return new LongObjectSkipListKeySpliterator(newKeyIterator(firstKey, lastKey));
    }

    /**
     * Returns a spliterator over the values that {@code newValueIterator} shows for the same bounds, both inclusive;
     * it is weakly consistent. Creating it costs what creating that iterator costs.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected Spliterator<V> newValueSpliterator(long firstKey, long lastKey) {
        return new LongObjectSkipListValueSpliterator<>(newValueIterator(firstKey, lastKey));
    }

    /**
     * Returns a spliterator over what the mapper returns for each key from {@code firstKey} to {@code lastKey}, both
     * inclusive, with its value, in the ascending order of the keys; it is weakly consistent. Creating it costs what
     * positioning a walk costs: logarithmic time, constant from the least {@code long}.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected <T> Spliterator<T> newMappedSpliterator(
            long firstKey, long lastKey, LongObjectToObjectFunction<? super V, ? extends T> mapper) {
        return new LongObjectSkipListMappedSpliterator<>(newWalker(firstKey, lastKey), mapper);
    }

    /**
     * Removes the mappings of the keys from {@code firstKey} to {@code lastKey}, both inclusive, one at a time along
     * a weakly consistent walk, so the operation is not atomic as a whole; returns whether it removed any. The cost is
     * that of the walk and one removal for each mapping.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected boolean removeEntryRange(long firstKey, long lastKey) {
        final LongObjectSkipListWalker<V> walker = newWalker(firstKey, lastKey);
        boolean changed = false;
        while (walker.hasNext()) {
            changed |= removeEntry(walker.nextNode().key) != null;
        }
        return changed;
    }

    /**
     * Returns the node of the greatest key below the given one, or the head when there is none; null if the list has
     * never been updated.
     */
    @Nullable
    private LongObjectMapNode<V> nodeBelow(long key) {
        final LongObjectMapNode<V> base = baseHead();
        if (base == null) {
            return null;
        }
        final LongObjectMapNode<V> below = floorNode(key, false);
        if (below == null) {
            return base;
        }
        return below;
    }

    /**
     * Returns whether what follows a node shows the node to be the last one up to {@code lastKey}: nothing follows, or
     * a node of a greater key.
     */
    private static <V> boolean endsRange(
            @Nullable LongObjectMapNode<V> following, long lastKey) {
        if (following == null) {
            return true;
        }
        return !(following instanceof LongObjectMapMarker) && following.key > lastKey;
    }

    /**
     * Removes the mapping of the least key from {@code firstKey} to {@code lastKey}, both inclusive, hands its key and
     * value to the consumer and returns whether there was one. The mapping was the least of the range at some moment
     * during the call, it was removed by this call, and the consumer is called after the removal. One search and one
     * removal, logarithmic in the number of mappings; under contention both are repeated.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected boolean pollFirstEntry(long firstKey, long lastKey, LongObjectConsumer<? super V> consumer) {
        requireOrderedBounds(firstKey, lastKey);
        // The node deleted is the successor of a node below the range, so at the moment that link was read no key of
        // the range came before it. A predecessor that has been deleted and unlinked carries a marker, which successor
        // returns in place of a node, and then, as after an insertion or a lost deletion, the search is made again.
        // A predecessor that is deleted but not yet marked is still linked, and what follows it is still first.
        // The loop ends because a round fails only when another thread has changed the list.
        while (true) {
            final LongObjectMapNode<V> before = nodeBelow(firstKey);
            if (before == null) {
                return false;
            }
            final LongObjectMapNode<V> first = successor(before);
            if (first == null) {
                return false;
            }
            if (first instanceof LongObjectMapMarker || first.key < firstKey) {
                continue;
            }
            if (first.key > lastKey) {
                return false;
            }
            if (deleteFirst(before, first, consumer)) {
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
    protected boolean pollLastEntry(long firstKey, long lastKey, LongObjectConsumer<? super V> consumer) {
        requireOrderedBounds(firstKey, lastKey);
        // The node is deleted only while what follows it is nothing or lies above the range, so it was the greatest of
        // the range when that was checked; a marker in that place means the node itself has been deleted. The loop ends
        // because a round fails only when another thread has deleted the node, written its value or changed what
        // follows it.
        while (true) {
            final LongObjectMapNode<V> node = floorNode(lastKey, true);
            if (node == null || node.key < firstKey) {
                return false;
            }
            final LongObjectMapNode<V> following = successor(node);
            if (!endsRange(following, lastKey)) {
                continue;
            }
            if (deleteBefore(node, following, consumer)) {
                return true;
            }
        }
    }

    /**
     * Deletes the node if it is live and {@code following} still follows it, and hands its key and value to the
     * consumer; returns whether it did. The order is that of {@code deleteLast}: the value is read, then the link is
     * checked, then the value is set to null by compare-and-set from the value that was read.
     */
    private boolean deleteBefore(LongObjectMapNode<V> node,
            @Nullable LongObjectMapNode<V> following, LongObjectConsumer<? super V> consumer) {
        final V value = node.value;
        if (value == null || node.next != following) {
            return false;
        }
        if (!VALUE.compareAndSet(node, value, null)) {
            return false;
        }
        finishRemoval(node.key);
        consumer.accept(node.key, value);
        return true;
    }

    /**
     * Returns the number of mappings of the keys from {@code firstKey} to {@code lastKey}, both inclusive, counted by
     * walking them. Finding the start is logarithmic in the number of mappings and the walk is linear in the number
     * counted. The walk is weakly consistent.
     *
     * @throws IllegalArgumentException if {@code firstKey} is greater than {@code lastKey}
     */
    protected long countEntries(long firstKey, long lastKey) {
        final LongObjectSkipListWalker<V> walker = newWalker(firstKey, lastKey);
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
    protected boolean containsEntryValue(long firstKey, long lastKey, Object value) {
        Objects.requireNonNull(value, "value");
        final LongObjectSkipListWalker<V> walker = newWalker(firstKey, lastKey);
        while (walker.hasNext()) {
            walker.nextNode();
            if (value.equals(walker.takenValue())) {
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
     * Writes for each mapping a {@code true}, the key and the value (by {@code writeObject}), in ascending order of
     * the keys, and a {@code false} that ends the list. It is the serial form of this library's sorted maps: the
     * proxy of a subclass calls this method, and {@link #readEntries} reads what this method wrote. There is no count,
     * because a skip list has no table to size. The walk is the weakly consistent walk of the iterators: every mapping
     * that is in the map for the whole write is written once. The value of a node is read once, and a node whose
     * value is null has been deleted and is skipped. A value that is not serializable fails the write with
     * {@code NotSerializableException}.
     *
     * <p>The cost is linear in the number of mappings.
     *
     * @param stream the stream of the proxy of the subclass
     * @throws IOException if the stream cannot be written
     */
    protected void writeEntries(ObjectOutputStream stream) throws IOException {
        LongObjectMapNode<V> node = firstNode();
        while (node != null) {
            final V value = node.value;
            if (value != null) {
                stream.writeBoolean(true);
                stream.writeLong(node.key);
                stream.writeObject(value);
            }
            node = nextLive(node);
        }
        stream.writeBoolean(false);
    }

    /**
     * Reads what {@code writeEntries} wrote into this map, by the ordinary insertion. The map must be newly built
     * and empty; it must not yet be visible to another thread, and this method is called once. A stream whose keys do
     * not ascend strictly, or whose value is null, is refused.
     *
     * <p>The cost is one insertion for each mapping.
     *
     * @param stream the stream of the proxy of the subclass
     * @throws IOException if the stream cannot be read, its keys do not ascend strictly or a value is null
     * @throws ClassNotFoundException if the class of a value cannot be found
     * @throws IllegalStateException if this map is not empty
     */
    protected void readEntries(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        final long present = longEntryCount();
        if (present != 0L) {
            throw new IllegalStateException(
                    "readEntries needs a newly built, empty map, but this map holds " + present + " entries");
        }
        boolean first = true;
        long previous = 0L;
        while (stream.readBoolean()) {
            final long key = stream.readLong();
            // the stream's value type is the one this map was written with
            @SuppressWarnings("unchecked") final V value = (V) stream.readObject();
            if (value == null) {
                throw new InvalidObjectException(
                        "the value of the key " + key + " is null, but a map holds no null value");
            }
            if (!first && key <= previous) {
                throw new InvalidObjectException("keys must ascend strictly, but " + key + " follows " + previous);
            }
            putEntry(key, value, false);
            previous = key;
            first = false;
        }
    }
}
