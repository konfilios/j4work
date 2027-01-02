package org.j4work.collections.benchmarks.jmh.sorted;

/**
 * One arm of {@link FastutilSortedAdapterBenchmark}: a sorted long-to-long map and a sorted long set, and the
 * operations the benchmark measures on them. One fork loads one implementation, so that every call through this
 * interface has one target.
 */
public interface SortedArm {

    /**
     * Maps the key to the value.
     *
     * @param key the key
     * @param value its value
     */
    void put(long key, long value);

    /**
     * Adds an element to the set.
     *
     * @param element the element
     */
    void add(long element);

    /**
     * Returns the number of mappings of the map.
     *
     * @return the size of the map
     */
    int mapSize();

    /**
     * Returns the number of elements of the set.
     *
     * @return the size of the set
     */
    int setSize();

    /**
     * Returns the value under a key, or zero where the map has no such key.
     *
     * @param key the key
     * @return the value or zero
     */
    long get(long key);

    /**
     * Removes a key that the map holds and puts it back.
     *
     * @param key the key
     * @param value the value to put
     * @return what the removal told, for the benchmark to keep alive
     */
    long removeThenPut(long key, long value);

    /**
     * Steps through the mappings of the keys from {@code firstKey} to {@code lastKey}, both inclusive.
     *
     * @param firstKey the first key of the range
     * @param lastKey the last key of the range
     * @return the sum of the keys and the values
     */
    long walkMap(long firstKey, long lastKey);

    /**
     * Steps through the elements from {@code firstElement} to {@code lastElement}, both inclusive.
     *
     * @param firstElement the first element of the range
     * @param lastElement the last element of the range
     * @return the sum of the elements
     */
    long walkSet(long firstElement, long lastElement);
}
