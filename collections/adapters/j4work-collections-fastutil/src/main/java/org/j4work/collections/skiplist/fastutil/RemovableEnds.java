package org.j4work.collections.skiplist.fastutil;

/**
 * The two atomic removals of an end that the sorted set adapters and their views offer. From Java 21
 * {@code java.util.SortedSet} declares {@code removeFirst()} and {@code removeLast()} as default methods that read an
 * end and then remove it, so two threads can both be given the same element. This module compiles for Java 17, where
 * {@code SortedSet} has no such method: javac does not know that the methods of a set or a view override one, and
 * would write each only with its own return type, so that a call through {@code SortedSet} would still reach the
 * default. Because this interface declares the two methods with a type variable as their return type, javac also
 * writes the bridge methods with the return type {@code Object}, and those override the defaults.
 */
interface RemovableEnds<E> {

    /**
     * Removes and returns the first element.
     */
    E removeFirst();

    /**
     * Removes and returns the last element.
     */
    E removeLast();
}
