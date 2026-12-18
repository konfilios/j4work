package org.j4work.collections.chm.internal.collection;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>The parts of the {@link Collection} contract that can be written with an iterator, a size estimate and
 * {@code contains}, shared by the views of the hash map and the hash set, so that the array copy, the
 * text form, the bulk membership tests and the removals exist once.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> every method iterates once without a snapshot; the size is only an estimate used to
 *       size an array, and an array grows if the collection did.</li>
 *   <li><b>Write path:</b> {@code retainAll} and the removals go through the iterator's {@code remove}, so each
 *       removal is a single-element removal, not an atomic operation.</li>
 *   <li><b>Memory:</b> n/a (no state); the array methods allocate the result and, if the collection grew while
 *       copying, a larger one.</li>
 *   <li><b>Ordering:</b> as the iterators they use.</li>
 *   <li><b>Iteration consistency:</b> weakly consistent, as the collection's iterator.</li>
 *   <li><b>size():</b> the caller's estimate; never trusted beyond sizing the first array.</li>
 *   <li><b>Resize behaviour:</b> n/a.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The array methods never return an array larger than {@link #MAX_ARRAY_SIZE}.</li>
 *   <li>Collections never hold null, so a null in the other collection of a bulk test is simply not contained.</li>
 * </ul>
 */
public final class CollectionOps {

    /**
     * The largest array a collection can produce: a few slots below {@code Integer.MAX_VALUE}, which VMs reserve.
     */
    public static final int MAX_ARRAY_SIZE = Integer.MAX_VALUE - 8;

    private static final String ARRAY_TOO_LARGE = "Required array size too large";

    private CollectionOps() {
    }

    /**
     * Copies the elements into a new array, sized by {@code count} and grown if the collection grew meanwhile.
     */
    public static <E> Object[] toArray(Iterable<E> elements, long count) {
        // the collection may have grown or shrunk since count was read: grow when full, and copy down at the end when
        // short
        Object[] result = new Object[arrayLengthFor(count)];
        int copied = 0;
        for (final E element : elements) {
            if (copied == result.length) {
                result = Arrays.copyOf(result, grownLength(result.length));
            }
            result[copied] = element;
            copied++;
        }
        return copied == result.length ? result : Arrays.copyOf(result, copied);
    }

    /**
     * As {@link Collection#toArray(Object[])}: fills {@code array} if it is large enough, else a new array.
     */
    public static <E, T> T[] toArray(Iterable<E> elements, long count, T[] array) {
        final int wanted = arrayLengthFor(count);
        // the collection may have grown or shrunk since count was read: grow when full, and copy down at the end when
        // short
        T[] result = array.length >= wanted ? array : newArrayLike(array, wanted);
        int copied = 0;
        for (final E element : elements) {
            if (copied == result.length) {
                result = Arrays.copyOf(result, grownLength(result.length));
            }
            // the caller chose T; the elements are what the caller expects, as for any Collection
            @SuppressWarnings("unchecked") final T typed = (T) element;
            result[copied] = typed;
            copied++;
        }
        if (array == result && copied < result.length) {
            // Collection.toArray specifies a null after the last element when the caller's array is longer; viewed as
            // an array of nullable elements, the array can say so
            @Nullable final Object[] terminated = result;
            terminated[copied] = null;
            return result;
        }
        return copied == result.length ? result : Arrays.copyOf(result, copied);
    }

    private static int arrayLengthFor(long count) {
        if (count > MAX_ARRAY_SIZE) {
            throw new OutOfMemoryError(ARRAY_TOO_LARGE);
        }
        return (int) count;
    }

    /**
     * Returns the next capacity for a growing array: 1.5 times plus one, capped at {@link #MAX_ARRAY_SIZE}.
     */
    public static int grownLength(int length) {
        if (length >= MAX_ARRAY_SIZE) {
            throw new OutOfMemoryError(ARRAY_TOO_LARGE);
        }
        if (length >= MAX_ARRAY_SIZE - MAX_ARRAY_SIZE / 2 - 1) {
            return MAX_ARRAY_SIZE;
        }
        return length + length / 2 + 1; // length is non-negative here: the guard above rejected the large ones
    }

    private static <T> T[] newArrayLike(T[] array, int length) {
        // Array.newInstance returns Object; the component type is the argument's, so the array is a T[]
        @SuppressWarnings("unchecked") final T[] created =
                (T[]) Array.newInstance(array.getClass().getComponentType(), length);
        return created;
    }

    /**
     * Returns {@code [a, b, c]}, with {@code (this Collection)} for an element that is the collection itself.
     */
    public static String toString(Collection<?> collection) {
        final StringBuilder text = new StringBuilder();
        text.append('[');
        final Iterator<?> elements = collection.iterator();
        boolean first = true;
        while (elements.hasNext()) {
            if (!first) {
                text.append(',').append(' ');
            }
            first = false;
            final Object element = elements.next();
            text.append(element == collection ? "(this Collection)" : element);
        }
        return text.append(']').toString();
    }

    /**
     * Returns whether {@code self} contains every element of {@code other}; a null element is not contained.
     */
    public static boolean containsAll(Collection<?> self, Collection<?> other) {
        if (other == self) {
            return true;
        }
        for (final Object element : other) {
            if (element == null || !self.contains(element)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Removes from {@code self}, through its iterator, every element that {@code other} contains.
     */
    public static boolean removeEachContainedIn(Collection<?> self, Collection<?> other) {
        boolean modified = false;
        final Iterator<?> elements = self.iterator();
        while (elements.hasNext()) {
            if (other.contains(elements.next())) {
                elements.remove();
                modified = true;
            }
        }
        return modified;
    }

    /**
     * Removes from {@code self}, through its iterator, every element that {@code other} does not contain.
     */
    public static boolean retainAll(Collection<?> self, Collection<?> other) {
        Objects.requireNonNull(other, "other");
        boolean modified = false;
        final Iterator<?> elements = self.iterator();
        while (elements.hasNext()) {
            if (!other.contains(elements.next())) {
                elements.remove();
                modified = true;
            }
        }
        return modified;
    }
}
