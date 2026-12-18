// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.map;

import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.Traverser;
import org.j4work.function.LongObjectToObjectFunction;
import java.util.Objects;
import java.util.Spliterator;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

/**
 * Splits the mappings of a {@code long}-keyed map into ranges of buckets that can be traversed in parallel, and
 * hands each mapping to a function as a key and a value, without an entry object and without boxing a primitive key
 * or value; the elements are what the function returns. The function may return null, which is an element like any
 * other, so the spliterator is reported neither as {@code NONNULL} nor as {@code DISTINCT}.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free, as {@link Traverser}. The value of a node is read once for each mapping, when the
 *       spliterator reaches the node; the function is called outside any lock.</li>
 *   <li><b>Write path:</b> none; the spliterator only reads.</li>
 *   <li><b>Memory:</b> one spliterator per split; no copy of the data and no array; nothing is allocated for a mapping
 *       but what the function returns.</li>
 *   <li><b>Ordering:</b> as {@link Traverser}.</li>
 *   <li><b>Iteration consistency:</b> weakly consistent, reported as {@code CONCURRENT}: it reflects the map at some
 *       point at or after its creation; never throws {@code ConcurrentModificationException}.</li>
 *   <li><b>size():</b> {@link #estimateSize()} is only an estimate: the size when the root spliterator was created,
 *       halved at each split. It is never reported as {@code SIZED}, because a concurrent update can change the count
 *       of mappings the traversal will meet.</li>
 *   <li><b>Resize behaviour:</b> a split divides the buckets of the initial table; the traversal of each part follows
 *       forwarding nodes as {@link Traverser} does.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The ranges of a spliterator and the one it split off are disjoint and together cover the range the spliterator
 *       had before the split, so the function is called exactly once for every mapping present throughout the
 *       traversal.</li>
 * </ul>
 *
 * @param <V> the value type
 * @param <T> the type of the elements, what the function returns
 */
final class LongObjectMappedSpliterator<V, T> extends Traverser implements Spliterator<T> {

    /**
     * What every spliterator of this kind reports; the flags are bits of one int, named here once.
     */
    private static final int CHARACTERISTICS = Spliterator.CONCURRENT;

    /**
     * The function applied to each key with its value.
     */
    private final LongObjectToObjectFunction<? super V, ? extends T> mapper;

    /**
     * The size estimate: the size at creation, halved at each split.
     */
    private long estimate;

    LongObjectMappedSpliterator(
            @Nullable HashNode[] table, int size, int index, int limit, long estimate,
            LongObjectToObjectFunction<? super V, ? extends T> mapper) {
        super(table, size, index, limit);
        this.estimate = estimate;
        this.mapper = mapper;
    }

    @Override
    @Nullable
    public LongObjectMappedSpliterator<V, T> trySplit() {
        if (!canSplitRange()) {
            return null;
        }
        final int upperBound = splitRange();
        final int middle = rangeEnd();
        estimate = estimate / 2; // the estimate is a non-negative size
        return new LongObjectMappedSpliterator<>(
                currentTable(), initialTableLength(), middle, upperBound, estimate, mapper);
    }

    @Override
    public boolean tryAdvance(Consumer<? super T> action) {
        Objects.requireNonNull(action, "action");
        final HashNode node = advance();
        if (node == null) {
            return false;
        }
        action.accept(mapped(node));
        return true;
    }

    @Override
    public void forEachRemaining(Consumer<? super T> action) {
        Objects.requireNonNull(action, "action");
        HashNode node = advance();
        while (node != null) {
            action.accept(mapped(node));
            node = advance();
        }
    }

    /**
     * Applies the function to the key and the value of a node; the value is read once.
     */
    private T mapped(HashNode node) {
        final LongObjectNode<V> valued = LongObjectNode.boundary(node);
        return mapper.apply(valued.key, valued.value);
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
