// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.LongAdder;
import org.j4work.collections.primitive.set.LongSet;
import org.jspecify.annotations.Nullable;

/**
 * The base of {@link LongConcurrentSkipListSet}: a lock-free skip list of {@code long} elements and the operations on
 * them, as protected methods named after the element. It is the algorithm of the JDK's {@code ConcurrentSkipListMap}
 * for a set: a sorted singly linked list of nodes (the base list) with towers of index nodes above it, which a search
 * descends to find a predecessor in logarithmic time.
 *
 * <p><b>Who calls it.</b> The set class of this library, its range view and an adapter in another module are three
 * callers of the same protected operations, so no one of them repeats a walk of the list. A subclass, also one in
 * another module, adds the methods of one collection interface by calling them. The names carry {@code Element} or
 * {@code Elements}, so that no name or signature of an interface can clash with them.
 *
 * <p><b>Ranges.</b> Every operation on a range takes two inclusive bounds and refuses a first bound that is greater
 * than the last. The whole list is the range from the least to the greatest value of the element type. Counting, the
 * emptiness test, clearing and the searches from one element or from an end also have a form without bounds.
 *
 * <p><b>Subclassing.</b> This class is public so that the collections of this library, which live in several
 * packages and modules, can extend it. Subclassing it is allowed and is at the subclasser's own risk: its
 * protected members and its behaviour under overriding are outside the stability promise. Nothing in it is
 * {@code final}. This class is not itself {@code Serializable}: a subclass that is to be serializable declares
 * that and brings its own serial form, which can write and read the elements with {@link #writeElements} and
 * {@link #readElements}.
 *
 * <p><b>How a node is deleted.</b> A node is deleted at the moment a marker ({@code LongSetMarker}) is appended to its
 * {@code next} by one compare-and-set; nothing can be inserted behind it afterwards, because an insertion is a
 * compare-and-set on the {@code next} that the inserter read, and the marker has replaced it. The node and its marker
 * are then unlinked from the predecessor, by whichever thread meets them first. A node that is deleted but not yet
 * unlinked is skipped by every traversal. The JDK deletes in two steps (the value is set to null, then a marker is
 * appended) because a map has a value to race with; a set has none, so the second step is the first.
 *
 * <p><b>Invariants.</b> The elements of live nodes of the base list ascend strictly. The head of the base list is a
 * {@code LongSetHead}, never deleted and never a marker. A marker's {@code next} is the node that followed the deleted
 * node. An index node never leads to a node that is not on the base list, but it may lead to a deleted one until a
 * search unlinks it; a search that meets an index of a deleted node unlinks it.
 *
 * <p>The count is a {@code LongAdder} created at the first update, so an empty set is the list head and nothing else.
 */
public abstract class AbstractLongConcurrentSkipListSet {

    /**
     * The result of a walk that found no node; any head node stands for it.
     */
    private static final LongSetNode NO_NODE = new LongSetHead();

    private static final VarHandle HEAD;
    private static final VarHandle ADDER;
    private static final VarHandle NEXT;
    private static final VarHandle RIGHT;

    static {
        try {
            final MethodHandles.Lookup lookup = MethodHandles.lookup();
            HEAD = lookup.findVarHandle(AbstractLongConcurrentSkipListSet.class, "head", LongSetIndex.class);
            ADDER = lookup.findVarHandle(AbstractLongConcurrentSkipListSet.class, "adder", LongAdder.class);
            NEXT = lookup.findVarHandle(LongSetNode.class, "next", LongSetNode.class);
            RIGHT = lookup.findVarHandle(LongSetIndex.class, "right", LongSetIndex.class);
        } catch (ReflectiveOperationException failure) {
            throw new ExceptionInInitializerError(failure);
        }
    }

    /**
     * The topmost head index, or null until the first insertion. Written only by compare-and-set; read after an
     * acquire fence.
     */
    @Nullable
    private LongSetIndex head;

    /**
     * The element count, created at the first update.
     */
    @Nullable
    private LongAdder adder;

    /**
     * Creates an empty list. Nothing is allocated for the list until its first update.
     */
    protected AbstractLongConcurrentSkipListSet() {
        super();
    }

    // ---- small predicates and the count ----

    /**
     * Returns whether the node has been deleted: a marker has been appended to it.
     */
    static boolean isDeleted(LongSetNode node) {
        return node.next instanceof LongSetMarker;
    }

    /**
     * Returns whether the node holds an element that has not been deleted.
     */
    static boolean isLive(LongSetNode node) {
        return !(node instanceof LongSetMarker) && !isDeleted(node);
    }

    /**
     * Returns the node itself, or null for the result that stands for no node.
     */
    @Nullable
    static LongSetNode dataNodeOrNull(@Nullable LongSetNode node) {
        if (node instanceof LongSetHead) {
            return null;
        }
        return node;
    }

    /**
     * Returns the live node after the given one in a read-only walk of the base list, skipping deleted nodes and
     * markers, or null at the end. Nothing is unlinked, so a traversal costs its readers no writes.
     */
    @Nullable
    static LongSetNode nextLive(LongSetNode from) {
        LongSetNode node = from.next;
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
     * Returns the number of elements; an estimate while other threads update the list, never negative.
     *
     * <p>It sums the cells of a counter, at a cost that does not grow with the number of elements.
     */
    protected long longElementCount() {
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
    LongSetNode baseHead() {
        VarHandle.acquireFence();
        final LongSetIndex top = head;
        if (top == null) {
            return null;
        }
        return top.node;
    }

    /**
     * Returns a node of the base list whose element is strictly less than the given one (or the head of the list),
     * close to where the element is or would be, or null if the list has never been updated. Unlinks, on the way,
     * every index of a deleted node it meets; callers rely on that clean-up.
     */
    @Nullable
    LongSetNode findPredecessor(long element) {
        VarHandle.acquireFence();
        LongSetIndex level = head;
        if (level == null) {
            return null;
        }
        while (true) {
            level = advanceRight(level, element);
            final LongSetIndex lower = level.down;
            if (lower == null) {
                return level.node;
            }
            level = lower;
        }
    }

    /**
     * Moves right along one index level while the next index is of an element less than the given one. A
     * compare-and-set unlinks the index of a deleted node; if it fails another thread has changed the link, and the
     * next read of {@code right} sees the change.
     */
    private static LongSetIndex advanceRight(LongSetIndex start, long element) {
        LongSetIndex current = start;
        LongSetIndex right = current.right;
        while (right != null) {
            if (isDeleted(right.node)) {
                RIGHT.compareAndSet(current, right, right.right);
            } else if (Long.compare(element, right.node.key) > 0) {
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
     * is a node that was live when it was read, a marker ({@code LongSetMarker}) if the given node has itself been
     * deleted, or null at the end of the list. Retries until its own unlinking succeeds or another thread's has made it
     * unnecessary: the compare-and-set that fails has lost to a change of {@code before.next}, which the next read
     * sees.
     */
    @Nullable
    static LongSetNode successor(LongSetNode before) {
        LongSetNode next = before.next;
        while (next != null && !(next instanceof LongSetMarker) && isDeleted(next)) {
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
    static void unlinkNode(LongSetNode before, LongSetNode deleted) {
        final LongSetNode marker = deleted.next;
        if (marker instanceof LongSetMarker) {
            NEXT.compareAndSet(before, deleted, marker.next);
        }
    }

    // ---- lookup ----

    /**
     * Returns whether the element is in the list, without writing: the index levels are descended as by
     * {@code findPredecessor} (which unlinks the indexes of deleted nodes), and the base list is walked read-only.
     *
     * <p>The cost is logarithmic in the number of elements. It takes no lock and is atomic per element: an insertion
     * or a removal made at the same time is seen wholly or not at all.
     */
    protected boolean containsElement(long element) {
        final LongSetNode before = findPredecessor(element);
        if (before == null) {
            return false;
        }
        LongSetNode node = before.next;
        while (node != null) {
            if (isLive(node) && Long.compare(element, node.key) <= 0) {
                return node.key == element;
            }
            node = node.next;
        }
        return false;
    }

    // ---- insertion ----

    /**
     * Inserts the element if it is not present; returns whether it was inserted. Lock-free: the node is linked by one
     * compare-and-set on the {@code next} of its predecessor, and the attempt restarts from a fresh predecessor when
     * that predecessor has been deleted or the compare-and-set loses to another thread.
     *
     * <p>The cost is logarithmic in the number of elements, repeated for each attempt lost to another thread. Atomic
     * per element: of several threads adding the same element exactly one gets true.
     */
    protected boolean addElement(long element) {
        while (true) {
            VarHandle.acquireFence();
            final LongSetIndex top = head;
            if (top == null) {
                initializeHead();
                continue;
            }
            final LongSetNode start = findPredecessor(element);
            if (start == null) {
                continue;
            }
            final LongSkipListOutcome outcome = insertAfter(start, element, top);
            if (outcome != LongSkipListOutcome.RETRY) {
                return outcome == LongSkipListOutcome.CHANGED;
            }
        }
    }

    /**
     * Creates the head of the list if no thread has yet; a thread that loses the compare-and-set finds the winner's
     * head at its next read. (The JDK goes on to insert with the head it created; this goes round once more.)
     */
    private void initializeHead() {
        HEAD.compareAndSet(this, null, new LongSetIndex(new LongSetHead(), null, null));
    }

    /**
     * Walks the base list from a predecessor to the place of the element and inserts it there, unless it is present.
     * Retries the link after a lost compare-and-set (the loop reads {@code next} again) and gives up with
     * {@code RETRY} when the walk meets a marker, because then the node it stands on has been deleted and nothing can
     * be appended to it.
     */
    private LongSkipListOutcome insertAfter(LongSetNode start, long element, LongSetIndex top) {
        LongSetNode before = start;
        while (true) {
            final LongSetNode next = successor(before);
            if (next instanceof LongSetMarker) {
                return LongSkipListOutcome.RETRY;
            }
            if (next != null && Long.compare(element, next.key) > 0) {
                before = next;
            } else if (next != null && next.key == element) {
                return LongSkipListOutcome.UNCHANGED;
            } else if (tryLink(before, next, element, top)) {
                return LongSkipListOutcome.CHANGED;
            }
        }
    }

    /**
     * Links a new node between {@code before} and {@code next} by one compare-and-set on {@code before.next}, which
     * fails if anything was inserted, deleted or marked there since {@code next} was read. A node that is linked
     * may be given an index tower, and is counted.
     */
    private boolean tryLink(LongSetNode before, @Nullable LongSetNode next, long element, LongSetIndex top) {
        final LongSetNode created = new LongSetNode(element, next);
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
    private void addIndexTower(LongSetNode created, LongSetIndex top) {
        if (!TowerBits.isOneInEight(ThreadLocalRandom.current().nextInt())) {
            return;
        }
        long bits = ThreadLocalRandom.current().nextLong();
        int skips = levelsBelow(top);
        LongSetIndex tower = null;
        while (true) {
            tower = new LongSetIndex(created, tower, null);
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
    private static int levelsBelow(LongSetIndex top) {
        int levels = 0;
        LongSetIndex level = top.down;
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
    private void publishTower(LongSetIndex top, LongSetNode created, LongSetIndex tower, int skips) {
        final boolean linked = addIndices(top, skips, tower);
        if (linked && skips < 0 && head == top) {
            final LongSetIndex topIndex = new LongSetIndex(created, tower, null);
            HEAD.compareAndSet(this, top, new LongSetIndex(top.node, top, topIndex));
        }
        if (isDeleted(created)) {
            findPredecessor(created.key);
        }
    }

    /**
     * Links a tower into the index levels below {@code start}: descends {@code skips} levels, then links the tower's
     * indexes from the top down, recursing one level at a time. Returns false if the tower is stale (its element is
     * already indexed, or the tower is missing). Retries the link on this level when its compare-and-set loses, which
     * is why the recursion into the lower level is done only once.
     */
    private static boolean addIndices(@Nullable LongSetIndex start, int skips, @Nullable LongSetIndex tower) {
        if (start == null || tower == null) {
            return false;
        }
        return addIndicesFrom(start, skips, tower);
    }

    /**
     * The walk of {@code addIndices} for a start and a tower that exist: it returns false when the tower is stale.
     */
    private static boolean addIndicesFrom(LongSetIndex start, int skips, LongSetIndex tower) {
        LongSetIndex current = start;
        int remaining = skips;
        boolean retrying = false;
        while (true) {
            current = spliceBefore(current, tower.node.key);
            if (current == null) {
                return false;
            }
            final LongSetIndex lower = current.down;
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
     * Returns the index on this level, at or after {@code start}, whose right neighbour is of an element greater than
     * the given one (or none), unlinking indexes of deleted nodes on the way; returns null if the right neighbour is
     * of the element itself, which means the tower is stale.
     */
    @Nullable
    private static LongSetIndex spliceBefore(LongSetIndex start, long element) {
        LongSetIndex current = start;
        while (true) {
            final LongSetIndex right = current.right;
            if (right == null) {
                return current;
            }
            if (isDeleted(right.node)) {
                RIGHT.compareAndSet(current, right, right.right);
            } else if (Long.compare(element, right.node.key) < 0) {
                return current;
            } else if (right.node.key == element) {
                return null;
            } else {
                current = right;
            }
        }
    }

    /**
     * Links the tower's index on this level after {@code before} by one compare-and-set on {@code right}. The right
     * neighbour is read again here, and the link is refused if it is no longer greater than the tower's element, so
     * that a change since the search cannot put the tower out of order.
     */
    private static boolean linkTower(LongSetIndex before, LongSetIndex tower) {
        final LongSetIndex right = before.right;
        if (right != null && Long.compare(tower.node.key, right.node.key) >= 0) {
            return false;
        }
        tower.right = right;
        return RIGHT.compareAndSet(before, right, tower);
    }

    // ---- removal ----

    /**
     * Removes the element if it is present; returns whether this call removed it. Of several threads removing the
     * same element exactly one returns true: the removal is the one compare-and-set that appends the marker.
     *
     * <p>The cost is logarithmic in the number of elements, repeated for each attempt lost to another thread.
     */
    protected boolean removeElement(long element) {
        final boolean removed = removeFound(element);
        if (removed) {
            tryReduceLevel();
            addCount(-1L);
        }
        return removed;
    }

    /**
     * Repeats the attempt from a fresh predecessor for as long as it ends in {@code RETRY}.
     */
    private boolean removeFound(long element) {
        while (true) {
            final LongSetNode start = findPredecessor(element);
            if (start == null) {
                return false;
            }
            final LongSkipListOutcome outcome = removeAfter(start, element);
            if (outcome != LongSkipListOutcome.RETRY) {
                return outcome == LongSkipListOutcome.CHANGED;
            }
        }
    }

    /**
     * Walks the base list from a predecessor to the element and deletes its node. Retries the compare-and-set that
     * appends the marker for as long as the node is still live (the loop reads it again), and gives up with
     * {@code RETRY} when it meets a marker, because then the node it stands on has been deleted.
     */
    private LongSkipListOutcome removeAfter(LongSetNode start, long element) {
        LongSetNode before = start;
        while (true) {
            final LongSetNode node = successor(before);
            if (node == null) {
                return LongSkipListOutcome.UNCHANGED;
            }
            if (node instanceof LongSetMarker) {
                return LongSkipListOutcome.RETRY;
            }
            final int comparison = Long.compare(element, node.key);
            if (comparison > 0) {
                before = node;
            } else if (comparison < 0) {
                return LongSkipListOutcome.UNCHANGED;
            } else if (appendMarker(node)) {
                unlinkNode(before, node);
                return LongSkipListOutcome.CHANGED;
            }
        }
    }

    /**
     * Deletes the node by appending a marker behind it with one compare-and-set on its {@code next}; returns whether
     * this call did, which is false if the node is already deleted or something was inserted behind it since
     * {@code next} was read. The one place where an element stops being in the set.
     */
    private static boolean appendMarker(LongSetNode node) {
        final LongSetNode following = node.next;
        if (following instanceof LongSetMarker) {
            return false;
        }
        return NEXT.compareAndSet(node, following, new LongSetMarker(following));
    }

    /**
     * Tidies after a removal: the topmost index levels are dropped if they look empty, and the indexes of the removed
     * element are cleaned from the levels by a search. Counts the removal.
     */
    private void afterPoll(long element) {
        tryReduceLevel();
        findPredecessor(element);
        addCount(-1L);
    }

    /**
     * Drops the top index level if the three topmost levels all look empty. It can make a mistake when another thread
     * is adding an index at that moment, which costs search time and never correctness; so that a mistake costs
     * little, the level is put back at once if the dropped level is found to have gained an index. The JDK's reasoning
     * holds unchanged: without it a set that has seen many insertions and removals keeps many levels.
     */
    private void tryReduceLevel() {
        final LongSetIndex top = head;
        if (top == null || top.right != null) {
            return;
        }
        final LongSetIndex second = top.down;
        if (second == null || second.right != null) {
            return;
        }
        final LongSetIndex third = second.down;
        if (third == null || third.right != null) {
            return;
        }
        if (HEAD.compareAndSet(this, top, second) && top.right != null) {
            HEAD.compareAndSet(this, second, top);
        }
    }

    // ---- the ends and the polls ----

    /**
     * Returns the least live node, unlinking deleted nodes met at the front, or null if the set is empty.
     */
    @Nullable
    LongSetNode firstNode() {
        final LongSetNode base = baseHead();
        if (base == null) {
            return null;
        }
        return successor(base);
    }

    /**
     * Removes the least element and returns its node, or returns null if the set is empty. Of several threads polling
     * the same element exactly one gets it: the poll is the compare-and-set that appends the marker, retried against
     * the next element when it loses.
     */
    @Nullable
    LongSetNode removeFirstNode() {
        final LongSetNode base = baseHead();
        if (base == null) {
            return null;
        }
        while (true) {
            final LongSetNode first = successor(base);
            if (first == null) {
                return null;
            }
            if (appendMarker(first)) {
                unlinkNode(base, first);
                afterPoll(first.key);
                return first;
            }
        }
    }

    /**
     * Returns the greatest live node, or null if the set is empty. A node found may be deleted by the time the caller
     * looks at it; the walk is repeated until the node it returns was live when it was last looked at.
     */
    @Nullable
    LongSetNode lastNode() {
        while (true) {
            final LongSetNode start = rightmostBase(false);
            if (start == null) {
                return null;
            }
            final LongSetNode last = lastFrom(start);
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
    private static LongSetNode lastFrom(LongSetNode start) {
        LongSetNode before = start;
        while (true) {
            final LongSetNode next = successor(before);
            if (next == null) {
                return before;
            }
            if (next instanceof LongSetMarker) {
                return null;
            }
            before = next;
        }
    }

    /**
     * Removes the greatest element and returns its node, or returns null if the set is empty. Retries from a fresh
     * predecessor when the walk meets a marker or when the compare-and-set that deletes the node loses.
     */
    @Nullable
    LongSetNode removeLastNode() {
        while (true) {
            final LongSetNode start = rightmostBase(true);
            if (start == null) {
                return null;
            }
            final LongSetNode removed = removeLastFrom(start);
            if (removed != null) {
                return dataNodeOrNull(removed);
            }
        }
    }

    /**
     * Walks to the last node from a predecessor that is before it and deletes it; returns the node deleted, the head
     * if the list is empty, or null if the walk must start again (it met a marker, or the list grew behind it).
     */
    @Nullable
    private LongSetNode removeLastFrom(LongSetNode start) {
        LongSetNode before = start;
        while (true) {
            final LongSetNode node = successor(before);
            if (node == null) {
                if (before instanceof LongSetHead) {
                    return before;
                }
                return null;
            }
            if (node instanceof LongSetMarker) {
                return null;
            }
            if (node.next != null) {
                before = node;
            } else if (appendMarker(node)) {
                unlinkNode(before, node);
                afterPoll(node.key);
                return node;
            }
        }
    }

    /**
     * Descends the index levels along their right edge and returns the node of the base list where the descent ends.
     * With {@code stayBeforeLast} the descent does not step onto an index whose node is the last of the base list, so
     * that the node returned has a successor to remove; without it the descent goes as far right as it can.
     */
    @Nullable
    private LongSetNode rightmostBase(boolean stayBeforeLast) {
        VarHandle.acquireFence();
        LongSetIndex level = head;
        if (level == null) {
            return null;
        }
        while (true) {
            level = advanceToEnd(level, stayBeforeLast);
            final LongSetIndex lower = level.down;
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
    private static LongSetIndex advanceToEnd(LongSetIndex start, boolean stayBeforeLast) {
        LongSetIndex current = start;
        LongSetIndex right = current.right;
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
     * Returns the live node of the least element that is greater than the given one, or equal to it if
     * {@code inclusive}; null if there is none. Unlinks deleted nodes it meets.
     */
    @Nullable
    LongSetNode ceilingNode(long element, boolean inclusive) {
        while (true) {
            final LongSetNode start = findPredecessor(element);
            if (start == null) {
                return null;
            }
            final LongSetNode found = ceilingFrom(start, element, inclusive);
            if (found != null) {
                return dataNodeOrNull(found);
            }
        }
    }

    /**
     * Walks the base list from a predecessor to the first node past the element; returns that node, the result that
     * stands for no node at the end of the list, or null if the walk met a marker and must start again.
     */
    @Nullable
    private static LongSetNode ceilingFrom(LongSetNode start, long element, boolean inclusive) {
        LongSetNode before = start;
        while (true) {
            final LongSetNode next = successor(before);
            if (next == null) {
                return NO_NODE;
            }
            if (next instanceof LongSetMarker) {
                return null;
            }
            final int comparison = Long.compare(element, next.key);
            if (comparison < 0 || (comparison == 0 && inclusive)) {
                return next;
            }
            before = next;
        }
    }

    /**
     * Returns the live node of the greatest element that is less than the given one, or equal to it if
     * {@code inclusive}; null if there is none. Unlinks deleted nodes it meets.
     */
    @Nullable
    LongSetNode floorNode(long element, boolean inclusive) {
        while (true) {
            final LongSetNode start = findPredecessor(element);
            if (start == null) {
                return null;
            }
            final LongSetNode found = floorFrom(start, element, inclusive);
            if (found != null) {
                return dataNodeOrNull(found);
            }
        }
    }

    /**
     * Walks the base list from a predecessor to the last node before the element (or the node of the element if
     * {@code inclusive}); returns that node, the head if there is none, or null if the walk met a marker and must start
     * again.
     */
    @Nullable
    private static LongSetNode floorFrom(LongSetNode start, long element, boolean inclusive) {
        LongSetNode before = start;
        while (true) {
            final LongSetNode next = successor(before);
            if (next == null) {
                return before;
            }
            if (next instanceof LongSetMarker) {
                return null;
            }
            final int comparison = Long.compare(element, next.key);
            if (comparison == 0 && inclusive) {
                return next;
            }
            if (comparison <= 0) {
                return before;
            }
            before = next;
        }
    }

    // ---- the operations on the whole list ----

    /**
     * Returns whether the list holds no element, found by looking for the first one, not by the count. Constant time
     * apart from the deleted nodes at the front, which are unlinked.
     *
     * <p>An update that another thread makes at the same time may or may not be seen.
     */
    protected boolean hasNoElements() {
        return firstNode() == null;
    }

    /**
     * Removes the elements one at a time, from the least, so it is not atomic as a whole and an element
     * another thread adds meanwhile may remain. Each removal is followed by one search that is logarithmic in the
     * number of elements.
     */
    protected void clearElements() {
        LongSetNode removed = removeFirstNode();
        while (removed != null) {
            removed = removeFirstNode();
        }
    }

    /**
     * Returns the least element, or an empty optional if there is none. Constant time apart from the deleted nodes at
     * the front, which are unlinked.
     *
     * <p>The element returned was in the set at some moment during the call; an update made at the same time may or
     * may not be seen. It allocates one optional.
     */
    protected OptionalLong findFirstElement() {
        return optionalOf(firstNode());
    }

    /**
     * Returns the greatest element, or an empty optional if there is none. Logarithmic in the number of elements.
     *
     * <p>The element returned was in the set at some moment during the call; an update made at the same time may or
     * may not be seen. It allocates one optional.
     */
    protected OptionalLong findLastElement() {
        return optionalOf(lastNode());
    }

    /**
     * Returns the greatest element that is less than or equal to the given one, or an empty optional if there is none.
     * Logarithmic in the number of elements.
     *
     * <p>The element returned was in the set at some moment during the call; an update made at the same time may or
     * may not be seen. It allocates one optional.
     */
    protected OptionalLong findFloorElement(long element) {
        return optionalOf(floorNode(element, true));
    }

    /**
     * Returns the least element that is greater than or equal to the given one, or an empty optional if there is none.
     * Logarithmic in the number of elements.
     *
     * <p>The element returned was in the set at some moment during the call; an update made at the same time may or
     * may not be seen. It allocates one optional.
     */
    protected OptionalLong findCeilingElement(long element) {
        return optionalOf(ceilingNode(element, true));
    }

    /**
     * Returns the greatest element that is strictly less than the given one, or an empty optional if there is none.
     * Logarithmic in the number of elements.
     *
     * <p>The element returned was in the set at some moment during the call; an update made at the same time may or
     * may not be seen. It allocates one optional.
     */
    protected OptionalLong findLowerElement(long element) {
        return optionalOf(floorNode(element, false));
    }

    /**
     * Returns the least element that is strictly greater than the given one, or an empty optional if there is none.
     * Logarithmic in the number of elements.
     *
     * <p>The element returned was in the set at some moment during the call; an update made at the same time may or
     * may not be seen. It allocates one optional.
     */
    protected OptionalLong findHigherElement(long element) {
        return optionalOf(ceilingNode(element, false));
    }

    /**
     * Returns the element of the node, or an empty optional for no node.
     */
    static OptionalLong optionalOf(@Nullable LongSetNode node) {
        if (node == null) {
            return OptionalLong.empty();
        }
        return OptionalLong.of(node.key);
    }

    // ---- ranges ----

    /**
     * Refuses a range whose first bound is greater than its last.
     */
    static void requireOrderedBounds(long firstElement, long lastElement) {
        if (firstElement > lastElement) {
            throw new IllegalArgumentException("firstElement (" + firstElement + ") is greater than lastElement ("
                    + lastElement + ")");
        }
    }

    /**
     * Returns a cursor over the elements from the first element to the last element, both inclusive, which stands
     * before its lower bound. It steps in both directions and can be positioned at any element; see
     * {@link LongSkipListCursor} for what it does and what each step costs. It is for one thread and weakly
     * consistent.
     *
     * @throws IllegalArgumentException if the first bound is greater than the last
     */
    protected LongSkipListCursor newElementCursor(long firstElement, long lastElement) {
        requireOrderedBounds(firstElement, lastElement);
        return new LongSkipListCursor(this, firstElement, lastElement);
    }

    /**
     * Returns an ascending iterator over the elements from the first element to the last element, both inclusive,
     * positioned when this method is called; it supports {@code remove}. Finding the start is logarithmic in the number
     * of elements and each step is constant time. The walk is weakly consistent.
     *
     * @throws IllegalArgumentException if the first bound is greater than the last
     */
    protected PrimitiveIterator.OfLong newElementIterator(long firstElement, long lastElement) {
        requireOrderedBounds(firstElement, lastElement);
        return ascendingFrom(startNode(firstElement), lastElement);
    }

    /**
     * Returns the node an ascending walk starts at. The least value of the type bounds nothing, so the walk then starts
     * at the first node without a search and without a comparison.
     */
    @Nullable
    private LongSetNode startNode(long firstElement) {
        if (firstElement == Long.MIN_VALUE) {
            return firstNode();
        }
        return ceilingNode(firstElement, true);
    }

    /**
     * Returns an ascending iterator from the node. The greatest value of the type bounds nothing, so the iterator is
     * then the unbounded one, which makes no comparison per element.
     */
    private PrimitiveIterator.OfLong ascendingFrom(@Nullable LongSetNode first, long lastElement) {
        if (lastElement == Long.MAX_VALUE) {
            return new LongSkipListIterator(this, first);
        }
        return new LongSkipListIterator(this, first, lastElement);
    }

    /**
     * Returns a descending iterator over the elements from the last element down to the first element, both inclusive,
     * positioned when this method is called; it cannot remove. Each step is one search, logarithmic in the number of
     * elements. The walk is weakly consistent.
     *
     * @throws IllegalArgumentException if the first bound is greater than the last
     */
    protected PrimitiveIterator.OfLong newDescendingElementIterator(long firstElement, long lastElement) {
        requireOrderedBounds(firstElement, lastElement);
        return new LongSkipListDescendingIterator(this, floorNode(lastElement, true), firstElement);
    }

    /**
     * Returns a spliterator over the elements from the first element to the last element, both inclusive, in ascending
     * order. Finding the start is logarithmic in the number of elements and each step is constant time. The walk is
     * weakly consistent.
     *
     * @throws IllegalArgumentException if the first bound is greater than the last
     */
    protected Spliterator.OfLong newElementSpliterator(long firstElement, long lastElement) {
        return new LongSkipListSpliterator(newElementIterator(firstElement, lastElement));
    }

    /**
     * Removes the elements from the first element to the last element, both inclusive, one at a time, so the operation
     * is not atomic as a whole; returns whether this call removed any. Each removal is logarithmic in the number of
     * elements. The walk is weakly consistent.
     *
     * @throws IllegalArgumentException if the first bound is greater than the last
     */
    protected boolean removeElementRange(long firstElement, long lastElement) {
        final PrimitiveIterator.OfLong iterator = newElementIterator(firstElement, lastElement);
        boolean changed = false;
        while (iterator.hasNext()) {
            changed |= removeElement(iterator.nextLong());
        }
        return changed;
    }

    /**
     * Removes and returns the least element from the first element to the last element, both inclusive, or returns an
     * empty optional if the range holds none. The removed element was the least of the range at some moment during the
     * call. Logarithmic in the number of elements, repeated for each removal lost to another thread; the search for it
     * is weakly consistent.
     *
     * @throws IllegalArgumentException if the first bound is greater than the last
     */
    protected OptionalLong pollFirstElement(long firstElement, long lastElement) {
        requireOrderedBounds(firstElement, lastElement);
        // Another thread may remove the element found before this one does, so the search is made again. The loop
        // ends because each round either removes an element or finds nothing in the range.
        while (true) {
            final LongSetNode node = ceilingNode(firstElement, true);
            if (node == null || node.key > lastElement) {
                return OptionalLong.empty();
            }
            if (removeElement(node.key)) {
                return OptionalLong.of(node.key);
            }
        }
    }

    /**
     * Removes and returns the greatest element from the first element to the last element, both inclusive, or returns
     * an empty optional if the range holds none. The removed element was the greatest of the range at some moment
     * during the call. Logarithmic in the number of elements, repeated for each removal lost to another thread; the
     * search for it is weakly consistent.
     *
     * @throws IllegalArgumentException if the first bound is greater than the last
     */
    protected OptionalLong pollLastElement(long firstElement, long lastElement) {
        requireOrderedBounds(firstElement, lastElement);
        // Another thread may remove the element found before this one does, so the search is made again. The loop
        // ends because each round either removes an element or finds nothing in the range.
        while (true) {
            final LongSetNode node = floorNode(lastElement, true);
            if (node == null || node.key < firstElement) {
                return OptionalLong.empty();
            }
            if (removeElement(node.key)) {
                return OptionalLong.of(node.key);
            }
        }
    }

    /**
     * Returns the number of elements from the first element to the last element, both inclusive, counted by walking
     * them. Finding the start is logarithmic in the number of elements and the walk is linear in the number counted.
     * The walk is weakly consistent.
     *
     * @throws IllegalArgumentException if the first bound is greater than the last
     */
    protected long countElements(long firstElement, long lastElement) {
        final PrimitiveIterator.OfLong iterator = newElementIterator(firstElement, lastElement);
        long count = 0L;
        while (iterator.hasNext()) {
            iterator.nextLong();
            count++;
        }
        return count;
    }

    // ---- equality, hash code and text ----

    /**
     * Returns whether the elements from the first element to the last element, both inclusive, and the elements of
     * {@code other} are the same: every element of {@code other} lies within the bounds and is in the list, and
     * {@code other} contains every element of the range. Each element of either side is looked up in the other, one at
     * a time: one search, logarithmic in the number of elements, for each element of {@code other}, and one walk of the
     * range with one {@code contains} of {@code other} for each element of it. The result is misleading if either side
     * is updated during the call.
     *
     * @throws IllegalArgumentException if the first bound is greater than the last
     */
    protected boolean hasSameElementsAs(long firstElement, long lastElement, LongSet other) {
        requireOrderedBounds(firstElement, lastElement);
        Objects.requireNonNull(other, "other");
        return holdsEveryElementOf(firstElement, lastElement, other)
                && isHeldWhollyBy(firstElement, lastElement, other);
    }

    /**
     * Returns whether every element of {@code other} lies within the bounds and is in the list.
     */
    private boolean holdsEveryElementOf(long firstElement, long lastElement, LongSet other) {
        final PrimitiveIterator.OfLong iterator = other.iterator();
        while (iterator.hasNext()) {
            final long element = iterator.nextLong();
            if (element < firstElement || element > lastElement) {
                return false;
            }
            if (!containsElement(element)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns whether {@code other} contains every element of the range.
     */
    private boolean isHeldWhollyBy(long firstElement, long lastElement, LongSet other) {
        final PrimitiveIterator.OfLong iterator = newElementIterator(firstElement, lastElement);
        while (iterator.hasNext()) {
            if (!other.contains(iterator.nextLong())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the sum of the hash codes of the elements from the first element to the last element, both inclusive.
     * Linear in the number of those elements; the walk is weakly consistent.
     *
     * @throws IllegalArgumentException if the first bound is greater than the last
     */
    protected int elementsHashCode(long firstElement, long lastElement) {
        int total = 0;
        final PrimitiveIterator.OfLong iterator = newElementIterator(firstElement, lastElement);
        while (iterator.hasNext()) {
            total += Long.hashCode(iterator.nextLong());
        }
        return total;
    }

    /**
     * Returns the elements from the first element to the last element, both inclusive, in ascending order, separated by
     * commas, between square brackets. Linear in the number of those elements; the walk is weakly consistent.
     *
     * @throws IllegalArgumentException if the first bound is greater than the last
     */
    protected String elementsToString(long firstElement, long lastElement) {
        final StringBuilder text = new StringBuilder();
        text.append('[');
        final PrimitiveIterator.OfLong iterator = newElementIterator(firstElement, lastElement);
        while (iterator.hasNext()) {
            text.append(iterator.nextLong());
            if (iterator.hasNext()) {
                text.append(", ");
            }
        }
        return text.append(']').toString();
    }

    // ---- serial form ----

    /**
     * Writes for each element a {@code true} and the element, in ascending order, and a {@code false} that ends the
     * list. It is the serial form of this library's sorted sets: the proxy of a subclass calls this method, and
     * {@link #readElements} reads what this method wrote. There is no count, because a skip list has no table to
     * size. The walk is the weakly consistent walk of the iterators: every element that is in the set for the whole
     * write is written once, and a deleted node is not written. The {@code false} ends the list, because no element
     * of a primitive set could mark its end.
     *
     * <p>The cost is linear in the number of elements.
     *
     * @param stream the stream of the proxy of the subclass
     * @throws IOException if the stream cannot be written
     */
    protected void writeElements(ObjectOutputStream stream) throws IOException {
        LongSetNode node = firstNode();
        while (node != null) {
            stream.writeBoolean(true);
            stream.writeLong(node.key);
            node = nextLive(node);
        }
        stream.writeBoolean(false);
    }

    /**
     * Reads what {@code writeElements} wrote into this set, by the ordinary insertion. The set must be newly built
     * and empty; it must not yet be visible to another thread, and this method is called once. A stream whose elements
     * do not ascend strictly is refused, because the form promises the order and a reader that trusts it can later
     * build the list in one pass.
     *
     * <p>The cost is one insertion for each element.
     *
     * @param stream the stream of the proxy of the subclass
     * @throws IOException if the stream cannot be read or its elements do not ascend strictly
     * @throws IllegalStateException if this set is not empty
     */
    protected void readElements(ObjectInputStream stream) throws IOException {
        final long present = longElementCount();
        if (present != 0L) {
            throw new IllegalStateException(
                    "readElements needs a newly built, empty set, but this set holds " + present + " elements");
        }
        boolean first = true;
        long previous = 0L;
        while (stream.readBoolean()) {
            final long element = stream.readLong();
            if (!first && element <= previous) {
                throw new InvalidObjectException(
                        "elements must ascend strictly, but " + element + " follows " + previous);
            }
            addElement(element);
            previous = element;
            first = false;
        }
    }
}
