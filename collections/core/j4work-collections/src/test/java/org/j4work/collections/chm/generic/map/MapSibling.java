package org.j4work.collections.chm.generic.map;

import org.j4work.collections.chm.TablePolicy;
import java.util.Map;

/**
 * The viewless map of the library as a test parameter: a test about what a map does (and not about what one class
 * declares) builds its subject here. The plain map is tested in its own module. Every constructor of the maps has a
 * {@code create} of the same arguments.
 */
public enum MapSibling {

    /**
     * The map that builds a view on every call.
     */
    VIEWLESS(ViewlessConcurrentHashMap.class);

    private final Class<?> type;

    MapSibling(Class<?> type) {
        this.type = type;
    }

    /**
     * The class this sibling builds.
     */
    public Class<?> type() {
        return type;
    }

    /**
     * Whether this sibling builds a view on every call.
     */
    public boolean isViewless() {
        return this == VIEWLESS;
    }

    /**
     * A new, empty map with the default table.
     */
    public <K, V> AbstractJavaUtilConcurrentHashMap<K, V> create() {
        return new ViewlessConcurrentHashMap<>();
    }

    /**
     * A new, empty map sized for {@code initialCapacity} elements.
     */
    public <K, V> AbstractJavaUtilConcurrentHashMap<K, V> create(int initialCapacity) {
        return new ViewlessConcurrentHashMap<>(initialCapacity);
    }

    /**
     * A new map with the mappings of {@code mappings}.
     */
    public <K, V> AbstractJavaUtilConcurrentHashMap<K, V> create(Map<? extends K, ? extends V> mappings) {
        return new ViewlessConcurrentHashMap<>(mappings);
    }

    /**
     * A new, empty map sized for {@code initialCapacity} elements at {@code loadFactor}.
     */
    public <K, V> AbstractJavaUtilConcurrentHashMap<K, V> create(int initialCapacity, float loadFactor) {
        return new ViewlessConcurrentHashMap<>(initialCapacity, loadFactor);
    }

    /**
     * A new, empty map sized for {@code initialCapacity} elements at {@code loadFactor} for that many updaters.
     */
    public <K, V> AbstractJavaUtilConcurrentHashMap<K, V> create(
            int initialCapacity, float loadFactor, int concurrencyLevel) {
        return new ViewlessConcurrentHashMap<>(initialCapacity, loadFactor, concurrencyLevel);
    }

    /**
     * A new, empty map that decides by {@code policy}.
     */
    public <K, V> AbstractJavaUtilConcurrentHashMap<K, V> create(TablePolicy policy) {
        return new ViewlessConcurrentHashMap<>(policy);
    }

    /**
     * A new, empty map sized for {@code initialCapacity} elements that decides by {@code policy}.
     */
    public <K, V> AbstractJavaUtilConcurrentHashMap<K, V> create(int initialCapacity, TablePolicy policy) {
        return new ViewlessConcurrentHashMap<>(initialCapacity, policy);
    }

    /**
     * A new, empty map sized as the three-argument constructor does, that decides by {@code policy}.
     */
    public <K, V> AbstractJavaUtilConcurrentHashMap<K, V> create(
            int initialCapacity, float loadFactor, int concurrencyLevel, TablePolicy policy) {
        return new ViewlessConcurrentHashMap<>(initialCapacity, loadFactor, concurrencyLevel, policy);
    }
}
