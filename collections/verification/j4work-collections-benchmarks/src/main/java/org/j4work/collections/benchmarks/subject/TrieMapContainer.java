package org.j4work.collections.benchmarks.subject;

import scala.Option;
import scala.collection.concurrent.TrieMap;

/**
 * Scala's {@code TrieMap} behind {@link TimedContainer}. Its methods answer {@code Option}s, which the adapter turns
 * into the same slots and booleans as every other row; it is also the one structure with an O(1) snapshot, so it
 * supports the snapshot operations: taking a read-only snapshot, and walking one.
 */
final class TrieMapContainer extends TimedContainer {

    private final TrieMap<Object, Object> map;

    TrieMapContainer(TrieMap<Object, Object> map) {
        this.map = map;
    }

    @Override
    public boolean isMap() {
        return true;
    }

    @Override
    public boolean contains(Keys keys, int slot) {
        return map.contains(keys.key(slot));
    }

    @Override
    public int get(Keys keys, int slot) {
        final Option<Object> found = map.get(keys.key(slot));
        return found.isDefined() ? Keys.slotOfValue(found.get()) : ABSENT;
    }

    @Override
    public boolean putAndRemove(Keys absent, int slot) {
        final Object key = absent.key(slot);
        map.update(key, absent.value(slot));
        return map.remove(key).isDefined();
    }

    @Override
    public int putExisting(Keys present, int slot) {
        final Option<Object> previous = map.put(present.key(slot), present.value(slot));
        return previous.isDefined() ? Keys.slotOfValue(previous.get()) : ABSENT;
    }

    @Override
    public boolean remove(Keys keys, int slot) {
        return map.remove(keys.key(slot)).isDefined();
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public int iterateKeys() {
        return walk(map.keysIterator());
    }

    @Override
    public int iterateValues() {
        return walk(map.valuesIterator());
    }

    @Override
    public int fill(Keys present) {
        for (int slot = 0; slot < present.count(); slot++) {
            map.update(present.key(slot), present.value(slot));
        }
        return map.size();
    }

    @Override
    public int clearAndRefill(Keys present) {
        map.clear();
        return fill(present);
    }

    @Override
    public boolean supportsSnapshot() {
        return true;
    }

    @Override
    public Object snapshot() {
        return map.readOnlySnapshot();
    }

    @Override
    public int iterateSnapshot(Object snapshot) {
        return walk(((scala.collection.Map<?, ?>) snapshot).iterator());
    }

    private static int walk(scala.collection.Iterator<?> iterator) {
        int visited = 0;
        while (iterator.hasNext()) {
            iterator.next();
            visited++;
        }
        return visited;
    }
}
