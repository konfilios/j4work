// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.PrimitiveIterator;
import java.util.Set;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import java.util.stream.LongStream;
import org.j4work.collections.primitive.set.LongSet;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.jspecify.annotations.Nullable;

/**
 * A second implementation of {@code LongSet}, for the tests of the contract: a single-threaded set over a
 * {@code java.util.HashSet} of boxes, written without any knowledge of the hash table of the concurrent class. It is
 * the oracle that the concurrent class is compared with, and the argument that the interface-typed parameters of the
 * concurrent class (the copy constructor, the four bulk operations, {@code equals}) are tried with.
 */
class BoxedLongSet implements LongSet {

    private final Set<Long> elements = new HashSet<>();

    @Override
    public boolean contains(long element) {
        return elements.contains(element);
    }

    @Override
    public boolean containsAll(long[] others) {
        for (final long element : others) {
            if (!elements.contains(element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean containsAll(LongSet others) {
        return others.forEachWhile(element -> elements.contains(element));
    }

    @Override
    public boolean add(long element) {
        return elements.add(element);
    }

    @Override
    public boolean addAll(long[] others) {
        boolean changed = false;
        for (final long element : others) {
            if (elements.add(element)) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean addAll(LongSet others) {
        boolean changed = false;
        final PrimitiveIterator.OfLong iterator = others.iterator();
        while (iterator.hasNext()) {
            if (elements.add(iterator.nextLong())) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean addAll(Collection<? extends Long> others) {
        Objects.requireNonNull(others, "elements");
        boolean changed = false;
        for (final Long element : others) {
            if (elements.add(Objects.requireNonNull(element, "elements holds a null element"))) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean remove(long element) {
        return elements.remove(element);
    }

    @Override
    public boolean removeAll(long[] others) {
        boolean changed = false;
        for (final long element : others) {
            if (elements.remove(element)) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean removeAll(LongSet others) {
        return elements.removeIf(element -> others.contains(element));
    }

    @Override
    public boolean retainAll(long[] others) {
        return elements.removeIf(element -> !LongStream.of(others).anyMatch(other -> other == element));
    }

    @Override
    public boolean retainAll(LongSet others) {
        return elements.removeIf(element -> !others.contains(element));
    }

    @Override
    public boolean removeIf(LongPredicate filter) {
        return elements.removeIf(element -> filter.test(element));
    }

    @Override
    public void clear() {
        elements.clear();
    }

    @Override
    public int size() {
        return elements.size();
    }

    @Override
    public boolean isEmpty() {
        return elements.isEmpty();
    }

    @Override
    public void forEach(LongConsumer action) {
        elements.forEach(element -> action.accept(element));
    }

    @Override
    public boolean forEachWhile(LongPredicate predicate) {
        for (final Long element : elements) {
            if (!predicate.test(element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public PrimitiveIterator.OfLong iterator() {
        return elements.stream().mapToLong(Long::longValue).iterator();
    }

    @Override
    public EnhancedLongStream stream() {
        return EnhancedLongStream.of(elements.stream().mapToLong(Long::longValue));
    }

    @Override
    public long[] toArray() {
        return elements.stream().mapToLong(Long::longValue).toArray();
    }

    @Override
    public long[] toArray(long[] into) {
        final long[] all = toArray();
        if (into.length < all.length) {
            return all;
        }
        System.arraycopy(all, 0, into, 0, all.length);
        return into;
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (!(other instanceof LongSet that) || that.size() != size()) {
            return false;
        }
        return that.forEachWhile(element -> elements.contains(element));
    }

    @Override
    public int hashCode() {
        return elements.hashCode();
    }

    @Override
    public String toString() {
        return elements.toString();
    }
}
