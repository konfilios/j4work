package org.j4work.collections.measurement.format;

/**
 * An item of a list together with the place it takes: right after the item whose key is {@code after}, or at the end
 * of the list when {@code after} is null.
 *
 * @param after the key of the item this one follows, or null
 * @param value the item
 * @param <T>   the item type
 */
public record Placed<T>(String after, T value) {

    /**
     * An item placed after the one with the key.
     */
    public static <T> Placed<T> after(String key, T value) {
        return new Placed<>(key, value);
    }
}
