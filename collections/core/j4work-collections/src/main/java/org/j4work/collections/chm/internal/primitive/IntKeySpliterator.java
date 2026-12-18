// Generated; do not edit by hand.

package org.j4work.collections.chm.internal.primitive;

import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.Traverser;
import java.util.Objects;
import java.util.Spliterator;
import java.util.function.IntConsumer;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>Splits the {@code int} keys of a {@code int}-keyed map into ranges of buckets that can be traversed in
 * parallel, without boxing them. It depends on the key type only, so every map keyed by {@code int}, and the set of
 * {@code int} elements, uses it whatever the value kind.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free, as {@link Traverser}.</li>
 *   <li><b>Write path:</b> none; the spliterator only reads.</li>
 *   <li><b>Memory:</b> one spliterator per split; no copy of the data and no array.</li>
 *   <li><b>Ordering:</b> as {@link Traverser}.</li>
 *   <li><b>Iteration consistency:</b> weakly consistent, reported as {@code CONCURRENT}: it reflects the map at some
 *       point at or after its creation; never throws {@code ConcurrentModificationException}.</li>
 *   <li><b>size():</b> {@link #estimateSize()} is only an estimate: the size when the root spliterator was created,
 *       halved at each split. It is never reported as {@code SIZED}, because a concurrent update can change the count
 *       of elements the traversal will meet.</li>
 *   <li><b>Resize behaviour:</b> a split divides the buckets of the initial table; the traversal of each part follows
 *       forwarding nodes as {@link Traverser} does.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The ranges of a spliterator and the one it split off are disjoint and together cover the range the spliterator
 *       had before the split, so every element present throughout the traversal is met exactly once.</li>
 * </ul>
 */
public final class IntKeySpliterator extends Traverser implements Spliterator.OfInt {

    /**
     * What every spliterator of this kind reports; the flags are bits of one int, named here once.
     */
    private static final int CHARACTERISTICS = Spliterator.DISTINCT | Spliterator.CONCURRENT | Spliterator.NONNULL;

    /**
     * The size estimate: the size at creation, halved at each split.
     */
    private long estimate;

    public IntKeySpliterator(@Nullable HashNode[] table, int size, int index, int limit, long estimate) {
        super(table, size, index, limit);
        this.estimate = estimate;
    }

    @Override
    @Nullable
    public IntKeySpliterator trySplit() {
        if (!canSplitRange()) {
            return null;
        }
        final int upperBound = splitRange();
        final int middle = rangeEnd();
        estimate = estimate / 2; // the estimate is a non-negative size
        return new IntKeySpliterator(currentTable(), initialTableLength(), middle, upperBound, estimate);
    }

    @Override
    public boolean tryAdvance(IntConsumer action) {
        Objects.requireNonNull(action, "action");
        // a chain of a int-keyed table links only int-keyed nodes
        final IntKeyedNode node = (IntKeyedNode) advance();
        if (node == null) {
            return false;
        }
        action.accept(node.key);
        return true;
    }

    @Override
    public void forEachRemaining(IntConsumer action) {
        Objects.requireNonNull(action, "action");
        IntKeyedNode node = (IntKeyedNode) advance();
        while (node != null) {
            action.accept(node.key);
            node = (IntKeyedNode) advance();
        }
    }

    @Override
    public long estimateSize() {
        return estimate;
    }

    @Override
    public int characteristics() {
        return CHARACTERISTICS;
    }
}
