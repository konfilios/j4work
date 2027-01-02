package org.j4work.collections.skiplist.fastutil;

import org.jspecify.annotations.Nullable;

/**
 * The marker that stands for a null value inside the skip list of an object-valued map. The skip list of this library
 * never holds a null value, because an absent key and a key with a null value could not be told apart by one lookup;
 * fastutil's own object-valued maps do hold null values, so the adapters of this module enter {@code null} as the one
 * instance of this class and turn the instance back into {@code null} on every way out. The instance never leaves the
 * module: no result, no argument of a user function, no entry, no element of an iterator or a stream and no byte of a
 * serial form is the marker.
 *
 * <p>Its hash code is 0 because fastutil's maps count a null value as 0 in their hash code, so the hash code that the
 * skip list computes over the stored values is the hash code of fastutil's map. Its text is {@code null} for the same
 * reason in {@code toString()}. Equality is identity: two markers do not exist, and a value is never equal to it.
 *
 * <p>Kind: type-free helper, written by hand, not rendered from a template.
 */
final class StoredNull {

    /**
     * The one marker.
     */
    private static final StoredNull MARKER = new StoredNull();

    private StoredNull() {
    }

    /**
     * Returns the form of the value that the skip list holds: the value itself, or the marker for null.
     */
    static Object stored(@Nullable Object value) {
        return value == null ? MARKER : value;
    }

    /**
     * Returns the value that a stored form stands for: null for the marker and for no entry, otherwise the stored
     * object itself. This is the one place where the skip list's {@code Object} becomes the caller's {@code V}, in
     * every class of the package. The checker is told to trust it because null comes back only for the marker, which
     * entered only for a null that the caller's own {@code V} admitted, or for no entry, where the callers declare
     * {@code @Nullable V}. The cast is unchecked for the same reason: the skip list holds only what entered through
     * {@link #stored(Object)}, which took a {@code V}.
     */
    @SuppressWarnings("NullAway") // A stored null is returned as the caller's V
    static <V extends @Nullable Object> V value(@Nullable Object stored) {
        final Object value = stored == MARKER ? null : stored;
        // the skip list holds only what entered through stored(), which took a V
        @SuppressWarnings("unchecked") final V unmasked = (V) value;
        return unmasked;
    }

    @Override
    public int hashCode() {
        return 0;
    }

    @Override
    public String toString() {
        return "null";
    }
}
