package org.j4work.collections.benchmarks.subject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Uniform operations over the map, set and list rows of the facts test.
 */
final class ContainerOps {

    private ContainerOps() {
    }

    static boolean isMap(Object container) {
        return container instanceof Map;
    }

    /**
     * Adds the key (and value, for a map).
     */
    static void add(Object container, Object key, Object value) {
        if (container instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked") final Map<Object, Object> map = (Map<Object, Object>) container;
            map.put(key, value);
        } else {
            @SuppressWarnings("unchecked") final Collection<Object> collection = (Collection<Object>) container;
            collection.add(key);
        }
    }

    static void remove(Object container, Object key) {
        if (container instanceof Map<?, ?> map) {
            map.remove(key);
        } else {
            ((Collection<?>) container).remove(key);
        }
    }

    static int size(Object container) {
        if (container instanceof Map<?, ?> map) {
            return map.size();
        }
        return ((Collection<?>) container).size();
    }

    /**
     * An iterator over the keys of a map, or the elements of a set or list.
     */
    static Iterator<?> iterator(Object container) {
        if (container instanceof Map<?, ?> map) {
            return map.keySet().iterator();
        }
        return ((Collection<?>) container).iterator();
    }

    /**
     * The keys or elements in iteration order.
     */
    static List<Object> keysInOrder(Object container) {
        final List<Object> keys = new ArrayList<>();
        final Iterator<?> iterator = iterator(container);
        while (iterator.hasNext()) {
            keys.add(iterator.next());
        }
        return keys;
    }

    static void clear(Object container) {
        if (container instanceof Map<?, ?> map) {
            map.clear();
        } else {
            ((Collection<?>) container).clear();
        }
    }
}
