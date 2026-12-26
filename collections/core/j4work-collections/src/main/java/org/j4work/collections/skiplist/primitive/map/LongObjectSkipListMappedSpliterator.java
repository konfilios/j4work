// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Consumer;
import org.j4work.function.LongObjectToObjectFunction;

/**
 * A spliterator over what a function returns for each key with its value, in the ascending order of the keys, without
 * an entry object. It reports {@code ORDERED} and {@code CONCURRENT} and no size; a result may be null and may repeat,
 * so it reports neither {@code NONNULL} nor {@code DISTINCT}. It splits as {@code Spliterators.AbstractSpliterator}
 * does, by taking a batch of the results ahead into an array, which keeps the order.
 *
 * @param <V> the value type
 * @param <T> the type of the results
 */
class LongObjectSkipListMappedSpliterator<V, T> extends Spliterators.AbstractSpliterator<T> {

    private final LongObjectSkipListWalker<V> walker;

    private final LongObjectToObjectFunction<? super V, ? extends T> mapper;

    /**
     * Creates a spliterator that applies the mapper to each mapping the walk shows, when the stream is consumed.
     */
    LongObjectSkipListMappedSpliterator(
            LongObjectSkipListWalker<V> walker, LongObjectToObjectFunction<? super V, ? extends T> mapper) {
        super(Long.MAX_VALUE, Spliterator.ORDERED | Spliterator.CONCURRENT);
        this.walker = walker;
        this.mapper = mapper;
    }

    @Override
    public boolean tryAdvance(Consumer<? super T> action) {
        if (!walker.hasNext()) {
            return false;
        }
        final LongObjectMapNode<V> node = walker.nextNode();
        action.accept(mapper.apply(node.key, walker.takenValue()));
        return true;
    }
}
