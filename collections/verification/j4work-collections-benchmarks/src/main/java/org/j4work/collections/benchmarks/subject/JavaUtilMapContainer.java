package org.j4work.collections.benchmarks.subject;

import java.util.Map;

/**
 * A {@code java.util.Map} (or anything that implements it with reference keys) behind {@link TimedContainer}.
 */
final class JavaUtilMapContainer extends TimedContainer {

    private final Map<Object, Object> map;

    JavaUtilMapContainer(Map<Object, Object> map) {
        this.map = map;
    }

    @Override
    public boolean isMap() {
        return true;
    }

    @Override
    public boolean contains(Keys keys, int slot) {
        return map.containsKey(keys.key(slot));
    }

    @Override
    public int get(Keys keys, int slot) {
        final Object found = map.get(keys.key(slot));
        return found == null ? ABSENT : Keys.slotOfValue(found);
    }

    @Override
    public boolean putAndRemove(Keys absent, int slot) {
        final Object key = absent.key(slot);
        map.put(key, absent.value(slot));
        return map.remove(key) != null;
    }

    @Override
    public int putExisting(Keys present, int slot) {
        final Object previous = map.put(present.key(slot), present.value(slot));
        return previous == null ? ABSENT : Keys.slotOfValue(previous);
    }

    @Override
    public boolean remove(Keys keys, int slot) {
        return map.remove(keys.key(slot)) != null;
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
        return drain(map.keySet().iterator());
    }

    @Override
    public int iterateValues() {
        return drain(map.values().iterator());
    }

    @Override
    public int fill(Keys present) {
        for (int slot = 0; slot < present.count(); slot++) {
            map.put(present.key(slot), present.value(slot));
        }
        return map.size();
    }

    @Override
    public int clearAndRefill(Keys present) {
        map.clear();
        return fill(present);
    }

    @Override
    public boolean supportsExtended() {
        return true;
    }

    @Override
    public boolean removeAndReAdd(Keys present, int slot) {
        final Object key = present.key(slot);
        final Object removed = map.remove(key);
        map.put(key, present.value(slot));
        return removed != null;
    }

    @Override
    public int putIfAbsent(Keys present, int slot) {
        final Object existing = map.putIfAbsent(present.key(slot), present.value(slot));
        return existing == null ? ABSENT : Keys.slotOfValue(existing);
    }

    @Override
    public int merge(Keys present, int slot) {
        final Object merged = map.merge(present.key(slot), present.value(slot), (old, added) -> old);
        return merged == null ? ABSENT : Keys.slotOfValue(merged);
    }

    @Override
    public boolean replaceIfEqual(Keys present, int slot) {
        final Object value = present.value(slot);
        return map.replace(present.key(slot), value, value);
    }

    @Override
    public int iterateEntries() {
        return drain(map.entrySet().iterator());
    }
}
