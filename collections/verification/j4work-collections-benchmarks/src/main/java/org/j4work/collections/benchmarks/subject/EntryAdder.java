package org.j4work.collections.benchmarks.subject;

/**
 * Puts the entry of one index of the input data into a map whose key and value types the caller knows, so that a row of
 * a primitive-keyed map is built without a cast at the call site.
 *
 * @param <M> the type of the map
 */
@FunctionalInterface
public interface EntryAdder<M> {

    /**
     * Puts the entry with the key of this index of the input data into the map.
     */
    void add(M map, Keys keys, int index);
}
