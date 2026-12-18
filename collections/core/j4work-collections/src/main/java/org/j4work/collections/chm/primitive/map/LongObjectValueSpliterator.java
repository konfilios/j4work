// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.map;

import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.Traverser;
import java.util.Objects;
import java.util.Spliterator;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

/**
 * Splits the values of a {@code long}-keyed map into ranges of buckets that can be traversed in parallel; a
 * primitive value is not boxed.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free, as {@link Traverser}. The value met is the one the node held when the
 *       spliterator reached it.</li>
 *   <li><b>Write path:</b> none; the spliterator only reads.</li>
 *   <li><b>Memory:</b> one spliterator per split; no copy of the data and no array.</li>
 *   <li><b>Ordering:</b> as {@link Traverser}.</li>
 *   <li><b>Iteration consistency:</b> weakly consistent, reported as {@code CONCURRENT}: it reflects the map at some
 *       point at or after its creation; never throws {@code ConcurrentModificationException}.</li>
 *   <li><b>size():</b> {@link #estimateSize()} is only an estimate: the size when the root spliterator was created,
 *       halved at each split. It is never reported as {@code SIZED}, because a concurrent update can change the count
 *       of values the traversal will meet.</li>
 *   <li><b>Resize behaviour:</b> a split divides the buckets of the initial table; the traversal of each part follows
 *       forwarding nodes as {@link Traverser} does.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The ranges of a spliterator and the one it split off are disjoint and together cover the range the spliterator
 *       had before the split, so the value of every mapping present throughout the traversal is met exactly
 *       once.</li>
 * </ul>
 *
 * @param <V> the value type
 */
final class LongObjectValueSpliterator<V> extends Traverser implements Spliterator<V> {

    /**
     * What every spliterator of this kind reports; the flags are bits of one int, named here once.
     */
    private static final int CHARACTERISTICS = Spliterator.CONCURRENT | Spliterator.NONNULL;

    /**
     * The size estimate: the size at creation, halved at each split.
     */
    private long estimate;

    LongObjectValueSpliterator(@Nullable HashNode[] table, int size, int index, int limit, long estimate) {
        super(table, size, index, limit);
        this.estimate = estimate;
    }

    @Override
    @Nullable
    public LongObjectValueSpliterator<V> trySplit() {
        if (!canSplitRange()) {
            return null;
        }
        final int upperBound = splitRange();
        final int middle = rangeEnd();
        estimate = estimate / 2; // the estimate is a non-negative size
        return new LongObjectValueSpliterator<>(currentTable(), initialTableLength(), middle, upperBound, estimate);
    }

    @Override
    public boolean tryAdvance(Consumer<? super V> action) {
        Objects.requireNonNull(action, "action");
        final HashNode node = advance();
        if (node == null) {
            return false;
        }
        final LongObjectNode<V> valued = LongObjectNode.boundary(node);
        action.accept(valued.value);
        return true;
    }

    @Override
    public void forEachRemaining(Consumer<? super V> action) {
        Objects.requireNonNull(action, "action");
        HashNode node = advance();
        while (node != null) {
            final LongObjectNode<V> valued = LongObjectNode.boundary(node);
            action.accept(valued.value);
            node = advance();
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
