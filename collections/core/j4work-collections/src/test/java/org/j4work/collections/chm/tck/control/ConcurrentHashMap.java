/*
 * J4work negative control for the TCK port. SPDX-License-Identifier: GPL-2.0-only WITH
 * Classpath-exception-2.0
 */

package org.j4work.collections.chm.tck.control;

import java.util.Map;

/**
 * A deliberately wrong {@link java.util.concurrent.ConcurrentHashMap}: {@code putIfAbsent}
 * overwrites an existing mapping and always reports "absent". It exists to prove the TCK port can fail; the {@code
 * tck-negative-control} Maven profile points the TCK at it. It is never a valid implementation.
 */
public class ConcurrentHashMap<K, V> extends java.util.concurrent.ConcurrentHashMap<K, V> {
    private static final long serialVersionUID = 1L;

    public ConcurrentHashMap() {
        super();
    }

    public ConcurrentHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    public ConcurrentHashMap(Map<? extends K, ? extends V> m) {
        super(m);
    }

    public ConcurrentHashMap(int initialCapacity, float loadFactor) {
        super(initialCapacity, loadFactor);
    }

    public ConcurrentHashMap(int initialCapacity, float loadFactor, int concurrencyLevel) {
        super(initialCapacity, loadFactor, concurrencyLevel);
    }

    @Override
    public V putIfAbsent(K key, V value) {
        put(key, value);
        return null;
    }
}
