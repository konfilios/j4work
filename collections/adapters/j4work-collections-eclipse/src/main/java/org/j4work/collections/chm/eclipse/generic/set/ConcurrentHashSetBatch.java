package org.j4work.collections.chm.eclipse.generic.set;

import java.util.Iterator;
import java.util.Spliterator;
import java.util.Spliterators;
import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.block.predicate.Predicate;
import org.eclipse.collections.api.block.procedure.Procedure;
import org.eclipse.collections.impl.lazy.parallel.AbstractBatch;
import org.eclipse.collections.impl.lazy.parallel.bag.CollectUnsortedBagBatch;
import org.eclipse.collections.impl.lazy.parallel.bag.FlatCollectUnsortedBagBatch;
import org.eclipse.collections.impl.lazy.parallel.bag.UnsortedBagBatch;
import org.eclipse.collections.impl.lazy.parallel.set.RootUnsortedSetBatch;
import org.eclipse.collections.impl.lazy.parallel.set.SelectUnsortedSetBatch;
import org.eclipse.collections.impl.lazy.parallel.set.UnsortedSetBatch;
import org.j4work.collections.chm.eclipse.internal.ValueTraversals;
import org.jspecify.annotations.Nullable;

/**
 * One piece of the table of an {@link EclipseObjectConcurrentHashSet} for the parallel iterable of the set: the
 * elements of a spliterator that already hands out unmasked elements. A batch is weakly consistent, as the
 * traversals of the set are, and it is used once: the spliterator is consumed by the first operation. Each element is
 * in at most one batch of a split, and an element present for the whole call is in exactly one.
 *
 * <p>The operations that Eclipse's {@code AbstractBatch} implements through {@code forEach} are inherited; the
 * short-circuiting ones stop the spliterator at the first element that decides.
 *
 * <p>Kind: hand-written helper of the set adapter, not rendered from a template.
 *
 * @param <T> the element type
 */
class ConcurrentHashSetBatch<T extends @Nullable Object> extends AbstractBatch<T> implements RootUnsortedSetBatch<T> {

    private final Spliterator<T> elements;

    ConcurrentHashSetBatch(Spliterator<T> elements) {
        this.elements = elements;
    }

    @Override
    public void forEach(Procedure<? super T> procedure) {
        elements.forEachRemaining(procedure);
    }

    @Override
    public boolean anySatisfy(Predicate<? super T> predicate) {
        return ValueTraversals.anySatisfy(remainingElements(), predicate);
    }

    @Override
    public boolean allSatisfy(Predicate<? super T> predicate) {
        return ValueTraversals.allSatisfy(remainingElements(), predicate);
    }

    @Override
    @Nullable
    public T detect(Predicate<? super T> predicate) {
        return ValueTraversals.detect(remainingElements(), predicate);
    }

    @Override
    public UnsortedSetBatch<T> select(Predicate<? super T> predicate) {
        return new SelectUnsortedSetBatch<>(this, predicate);
    }

    @Override
    public <V> UnsortedBagBatch<V> collect(Function<? super T, ? extends V> function) {
        return new CollectUnsortedBagBatch<>(this, function);
    }

    @Override
    public <V> UnsortedBagBatch<V> flatCollect(Function<? super T, ? extends Iterable<V>> function) {
        return new FlatCollectUnsortedBagBatch<>(this, function);
    }

    private Iterator<T> remainingElements() {
        return Spliterators.iterator(elements);
    }
}
