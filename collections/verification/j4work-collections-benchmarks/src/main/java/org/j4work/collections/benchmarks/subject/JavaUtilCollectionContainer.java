package org.j4work.collections.benchmarks.subject;

import java.util.Collection;

/**
 * A {@code java.util.Collection} used as a set (or list) behind {@link TimedContainer}.
 */
final class JavaUtilCollectionContainer extends TimedContainer {

    private final Collection<Object> collection;

    JavaUtilCollectionContainer(Collection<Object> collection) {
        this.collection = collection;
    }

    @Override
    public boolean isMap() {
        return false;
    }

    @Override
    public boolean contains(Keys keys, int slot) {
        return collection.contains(keys.key(slot));
    }

    @Override
    public int get(Keys keys, int slot) {
        throw new UnsupportedOperationException("a set has no values");
    }

    @Override
    public boolean putAndRemove(Keys absent, int slot) {
        final Object key = absent.key(slot);
        return collection.add(key) && collection.remove(key);
    }

    @Override
    public int putExisting(Keys present, int slot) {
        return collection.add(present.key(slot)) ? ABSENT : slot;
    }

    @Override
    public boolean remove(Keys keys, int slot) {
        return collection.remove(keys.key(slot));
    }

    @Override
    public int size() {
        return collection.size();
    }

    @Override
    public boolean isEmpty() {
        return collection.isEmpty();
    }

    @Override
    public int iterateKeys() {
        return drain(collection.iterator());
    }

    @Override
    public int iterateValues() {
        throw new UnsupportedOperationException("a set has no values");
    }

    @Override
    public int fill(Keys present) {
        for (int slot = 0; slot < present.count(); slot++) {
            collection.add(present.key(slot));
        }
        return collection.size();
    }

    @Override
    public int clearAndRefill(Keys present) {
        collection.clear();
        return fill(present);
    }

    @Override
    public boolean supportsExtended() {
        return true;
    }

    @Override
    public boolean removeAndReAdd(Keys present, int slot) {
        final Object key = present.key(slot);
        final boolean removed = collection.remove(key);
        collection.add(key);
        return removed;
    }
}
