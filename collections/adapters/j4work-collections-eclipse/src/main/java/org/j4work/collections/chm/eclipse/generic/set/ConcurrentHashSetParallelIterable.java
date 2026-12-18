package org.j4work.collections.chm.eclipse.generic.set;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Spliterator;
import java.util.concurrent.ExecutorService;
import java.util.function.Supplier;
import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.block.predicate.Predicate;
import org.eclipse.collections.api.block.procedure.Procedure;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.impl.lazy.parallel.AbstractParallelIterable;
import org.eclipse.collections.impl.lazy.parallel.set.AbstractParallelUnsortedSetIterable;
import org.eclipse.collections.impl.lazy.parallel.set.RootUnsortedSetBatch;
import org.eclipse.collections.impl.utility.LazyIterate;
import org.j4work.collections.chm.eclipse.internal.UnmaskedSpliterator;
import org.jspecify.annotations.Nullable;

/**
 * The parallel iterable that {@code asParallel(ExecutorService, int)} of {@link EclipseObjectConcurrentHashSet}
 * returns: Eclipse's parallel iterable of an unsorted set, with the batches cut by splitting the spliterator of the
 * table instead of by slots of a table that this set does not expose. It holds no copy of the set: every call of
 * {@link #split()} asks the set for a new spliterator over its table of that moment.
 *
 * <p>The batches are weakly consistent pieces of the table, as the traversals of the set are. Each element is in at
 * most one batch, and an element present for the whole call is in exactly one. A spliterator is split until a piece
 * reports an estimate of at most the batch size or will not split further, so the batch size is a bound on the
 * estimate of a piece and not an exact number of elements; the estimate is that of the table, halved at each split.
 *
 * <p>{@code toArray} forwards to the set, as Eclipse's own set does, and so is not parallel. The other operations are
 * those of {@code AbstractParallelUnsortedSetIterable}, over the batches.
 *
 * <p>Kind: hand-written helper of the set adapter, not rendered from a template.
 *
 * @param <T> the element type
 */
class ConcurrentHashSetParallelIterable<T extends @Nullable Object>
        extends AbstractParallelUnsortedSetIterable<T, RootUnsortedSetBatch<T>> {

    private final ExecutorService executorService;
    private final int batchSize;
    private final Supplier<Spliterator<Object>> storedSpliterators;
    private final MutableSet<T> set;

    /**
     * Creates the iterable over a set.
     *
     * @param executorService the executor that runs the batches
     * @param batchSize the largest estimate of a piece that is not split further
     * @param storedSpliterators a new spliterator over the table of the set, with the stored form of each element, at
     *     each call
     * @param set the set, for {@code toArray}
     * @throws NullPointerException if the executor is null
     * @throws IllegalArgumentException if the batch size is below 1
     */
    ConcurrentHashSetParallelIterable(
            ExecutorService executorService, int batchSize, Supplier<Spliterator<Object>> storedSpliterators,
            MutableSet<T> set) {
        if (executorService == null) {
            throw new NullPointerException("executorService must not be null");
        }
        if (batchSize < 1) {
            throw new IllegalArgumentException("batchSize must be at least 1, but was " + batchSize);
        }
        this.executorService = executorService;
        this.batchSize = batchSize;
        this.storedSpliterators = storedSpliterators;
        this.set = set;
    }

    @Override
    public ExecutorService getExecutorService() {
        return executorService;
    }

    @Override
    public int getBatchSize() {
        return batchSize;
    }

    /**
     * Cuts the table of the moment into batches. The cutting is eager: it only splits ranges of the table and reads no
     * element, so it is cheap, and the batches that come back are not yet walked.
     */
    @Override
    public LazyIterable<RootUnsortedSetBatch<T>> split() {
        final MutableList<RootUnsortedSetBatch<T>> batches = Lists.mutable.empty();
        final Deque<Spliterator<T>> pieces = new ArrayDeque<>();
        pieces.push(new UnmaskedSpliterator<>(storedSpliterators.get()));
        while (!pieces.isEmpty()) {
            cut(pieces.pop(), pieces, batches);
        }
        return LazyIterate.adapt(batches);
    }

    /**
     * Makes the piece a batch if its estimate is within the batch size or it will not split; otherwise puts both
     * halves back, the split-off prefix on top so that the batches come out in the order of the table.
     */
    private void cut(
            Spliterator<T> piece, Deque<Spliterator<T>> pieces, MutableList<RootUnsortedSetBatch<T>> batches) {
        final Spliterator<T> prefix = piece.estimateSize() <= batchSize ? null : piece.trySplit();
        if (prefix == null) {
            batches.add(new ConcurrentHashSetBatch<>(piece));
            return;
        }
        pieces.push(piece);
        pieces.push(prefix);
    }

    @Override
    public void forEach(Procedure<? super T> procedure) {
        AbstractParallelIterable.forEach(this, procedure);
    }

    @Override
    public boolean anySatisfy(Predicate<? super T> predicate) {
        return AbstractParallelIterable.anySatisfy(this, predicate);
    }

    @Override
    public boolean allSatisfy(Predicate<? super T> predicate) {
        return AbstractParallelIterable.allSatisfy(this, predicate);
    }

    @Override
    public T detect(Predicate<? super T> predicate) {
        return AbstractParallelIterable.detect(this, predicate);
    }

    @Override
    public Object[] toArray() {
        return set.toArray();
    }

    @Override
    public <E> E[] toArray(E[] array) {
        return set.toArray(array);
    }
}
