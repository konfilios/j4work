package org.j4work.collections.benchmarks.subject;

import java.util.Iterator;

/**
 * One container of the time scorecard behind the operations the benchmark times, so the benchmark body is the same for
 * a {@code java.util} container and for a primitive-keyed one that has an API of its own. An operation names a key by
 * the {@link Keys} input data and the slot of the key in it, so a primitive-keyed container is driven with primitives
 * and a generic one with its reference keys, and no key is boxed or looked up on the way unless the container's own
 * user would have to.
 *
 * <p>The results are small ints derived from what the container returned: a map hit answers the slot its value names
 * ({@link Keys#slotOfValue}), a miss answers {@code -1}. That gives the lookup chain a data dependence on the result.
 * The operations beyond the core set ({@link #supportsExtended()}) exist for the {@code java.util} maps only.
 */
public abstract class TimedContainer {

    /**
     * What a lookup answers when the key is absent.
     */
    public static final int ABSENT = -1;

    /**
     * Whether the container is a map: the operations that read or write a value are for maps only.
     */
    public abstract boolean isMap();

    /**
     * Whether {@code containsKey} or {@code contains} finds the key of the slot.
     */
    public abstract boolean contains(Keys keys, int slot);

    /**
     * The slot named by the value of the key (maps only), or {@link #ABSENT}.
     */
    public abstract int get(Keys keys, int slot);

    /**
     * Adds a key the container does not hold and removes it again; true when the removal found it.
     */
    public abstract boolean putAndRemove(Keys absent, int slot);

    /**
     * Replaces the value of a present key (a map) or adds a present element (a set); the previous slot or absent.
     */
    public abstract int putExisting(Keys present, int slot);

    /**
     * Removes the key of the slot; true when it was there.
     */
    public abstract boolean remove(Keys keys, int slot);

    public abstract int size();

    public abstract boolean isEmpty();

    /**
     * Walks every key or element; the number visited.
     */
    public abstract int iterateKeys();

    /**
     * Walks every value (maps only); the number visited.
     */
    public abstract int iterateValues();

    /**
     * Adds every key of the input data (with its value for a map); the size afterwards.
     */
    public abstract int fill(Keys present);

    /**
     * Empties the container and fills it again; the size afterwards.
     */
    public abstract int clearAndRefill(Keys present);

    /**
     * Whether the extended operations below are implemented.
     */
    public boolean supportsExtended() {
        return false;
    }

    /**
     * Removes a present key and puts it back (maps and sets); true when the removal found it.
     */
    public boolean removeAndReAdd(Keys present, int slot) {
        throw new UnsupportedOperationException("removeAndReAdd");
    }

    /**
     * {@code putIfAbsent} of a present key (maps only); the slot of the existing value.
     */
    public int putIfAbsent(Keys present, int slot) {
        throw new UnsupportedOperationException("putIfAbsent");
    }

    /**
     * {@code merge} of a present key keeping the old value (maps only); the slot of the resulting value.
     */
    public int merge(Keys present, int slot) {
        throw new UnsupportedOperationException("merge");
    }

    /**
     * The compare-and-set form of {@code replace} with equal values (maps only).
     */
    public boolean replaceIfEqual(Keys present, int slot) {
        throw new UnsupportedOperationException("replaceIfEqual");
    }

    /**
     * Walks every entry (maps only); the number visited.
     */
    public int iterateEntries() {
        throw new UnsupportedOperationException("iterateEntries");
    }

    /**
     * Whether the structure can hand out an O(1) snapshot of itself (Scala's {@code TrieMap}).
     */
    public boolean supportsSnapshot() {
        return false;
    }

    /**
     * Takes a read-only snapshot of the container.
     */
    public Object snapshot() {
        throw new UnsupportedOperationException("snapshot");
    }

    /**
     * Walks every entry of a snapshot taken by {@link #snapshot()}; the number visited.
     */
    public int iterateSnapshot(Object snapshot) {
        throw new UnsupportedOperationException("iterateSnapshot");
    }

    /**
     * Counts what an iterator yields.
     */
    protected static int drain(Iterator<?> iterator) {
        int visited = 0;
        while (iterator.hasNext()) {
            iterator.next();
            visited++;
        }
        return visited;
    }
}
