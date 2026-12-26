// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.PrimitiveIterator;
import java.util.Set;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import org.j4work.collections.primitive.set.IntSet;
import org.j4work.collections.primitive.stream.EnhancedIntStream;
import org.jspecify.annotations.Nullable;

/**
 * A second implementation of {@code IntSet}, for the tests of the contract: a single-threaded set over a
 * {@code java.util.HashSet} of boxes, written without any knowledge of the hash table of the concurrent class. It is
 * the oracle that the concurrent class is compared with, and the argument that the interface-typed parameters of the
 * concurrent class (the copy constructor, the four bulk operations, {@code equals}) are tried with.
 */
class BoxedIntSet implements IntSet {

    private final Set<Integer> elements = new HashSet<>();

    @Override
    public boolean contains(int element) {
        return elements.contains(element);
    }

    @Override
    public boolean containsAll(int[] others) {
        for (final int element : others) {
            if (!elements.contains(element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean containsAll(IntSet others) {
        return others.forEachWhile(element -> elements.contains(element));
    }

    @Override
    public boolean add(int element) {
        return elements.add(element);
    }

    @Override
    public boolean addAll(int[] others) {
        boolean changed = false;
        for (final int element : others) {
            if (elements.add(element)) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean addAll(IntSet others) {
        boolean changed = false;
        final PrimitiveIterator.OfInt iterator = others.iterator();
        while (iterator.hasNext()) {
            if (elements.add(iterator.nextInt())) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean addAll(Collection<? extends Integer> others) {
        Objects.requireNonNull(others, "elements");
        boolean changed = false;
        for (final Integer element : others) {
            if (elements.add(Objects.requireNonNull(element, "elements holds a null element"))) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean remove(int element) {
        return elements.remove(element);
    }

    @Override
    public boolean removeAll(int[] others) {
        boolean changed = false;
        for (final int element : others) {
            if (elements.remove(element)) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean removeAll(IntSet others) {
        return elements.removeIf(element -> others.contains(element));
    }

    @Override
    public boolean retainAll(int[] others) {
        return elements.removeIf(element -> !IntStream.of(others).anyMatch(other -> other == element));
    }

    @Override
    public boolean retainAll(IntSet others) {
        return elements.removeIf(element -> !others.contains(element));
    }

    @Override
    public boolean removeIf(IntPredicate filter) {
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
    public void forEach(IntConsumer action) {
        elements.forEach(element -> action.accept(element));
    }

    @Override
    public boolean forEachWhile(IntPredicate predicate) {
        for (final Integer element : elements) {
            if (!predicate.test(element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public PrimitiveIterator.OfInt iterator() {
        return elements.stream().mapToInt(Integer::intValue).iterator();
    }

    @Override
    public EnhancedIntStream stream() {
        return EnhancedIntStream.of(elements.stream().mapToInt(Integer::intValue));
    }

    @Override
    public int[] toArray() {
        return elements.stream().mapToInt(Integer::intValue).toArray();
    }

    @Override
    public int[] toArray(int[] into) {
        final int[] all = toArray();
        if (into.length < all.length) {
            return all;
        }
        System.arraycopy(all, 0, into, 0, all.length);
        return into;
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (!(other instanceof IntSet that) || that.size() != size()) {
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
