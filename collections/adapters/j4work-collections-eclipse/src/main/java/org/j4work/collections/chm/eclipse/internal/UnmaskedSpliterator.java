package org.j4work.collections.chm.eclipse.internal;

import java.util.Spliterator;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

/**
 * The spliterator over the elements of an object-valued set that the stream and the parallel iterable of the set use:
 * it walks the spliterator of the table and hands out each stored form as the element it stands for, the marker of a
 * null element as null. A piece that {@code trySplit} hands out is wrapped in the same way, so the marker is never
 * seen by the caller of any piece.
 *
 * <p>The characteristics are those of the spliterator of the table without {@code NONNULL}, because an element may be
 * null; the estimate of the size is that of the wrapped spliterator, which is an estimate while other threads update
 * the set.
 *
 * <p>Kind: type-free helper, written by hand, not rendered from a template.
 *
 * @param <T> the element type
 */
public class UnmaskedSpliterator<T extends @Nullable Object> implements Spliterator<T> {

    private final Spliterator<Object> stored;

    public UnmaskedSpliterator(Spliterator<Object> stored) {
        this.stored = stored;
    }

    @Override
    public boolean tryAdvance(Consumer<? super T> action) {
        return stored.tryAdvance(unmasking(action));
    }

    @Override
    public void forEachRemaining(Consumer<? super T> action) {
        stored.forEachRemaining(unmasking(action));
    }

    @Override
    @Nullable
    public Spliterator<T> trySplit() {
        final Spliterator<Object> split = stored.trySplit();
        if (split == null) {
            return null;
        }
        return new UnmaskedSpliterator<>(split);
    }

    @Override
    public long estimateSize() {
        return stored.estimateSize();
    }

    @Override
    public int characteristics() {
        return stored.characteristics() & ~Spliterator.NONNULL;
    }

    private Consumer<Object> unmasking(Consumer<? super T> action) {
        return element -> {
            final T unmasked = StoredNull.value(element);
            action.accept(unmasked);
        };
    }
}
