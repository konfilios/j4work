/*
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */

/*
 * This file is available under and governed by the GNU General Public
 * License version 2 only, as published by the Free Software Foundation.
 * However, the following notice accompanied the original version of this
 * file:
 *
 * Written by Doug Lea with assistance from members of JCP JSR-166
 * Expert Group and released to the public domain, as explained at
 * http://creativecommons.org/publicdomain/zero/1.0/
 */

// J4WORK: un-nested from java.util.concurrent.ConcurrentHashMap (jdk-21.0.12.1+1) — see UPSTREAM.md

package org.j4work.collections.chm.generic.map;

import org.j4work.collections.chm.internal.table.KeyedNode;
import org.j4work.collections.chm.internal.bin.NodeHash;
import java.util.Map;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>The entry that {@link EntryIterator} hands to callers: a snapshot of one mapping whose
 * {@link #setValue} writes through to the map.
 *
 * <p>The key and value are copied from the node when the iterator reaches it, so the entry does not
 * change if the map does; only {@code setValue} changes the entry's own value.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> plain fields, no synchronization: the entry belongs to the thread that iterates
 *       (iterators are for use by one thread at a time).</li>
 *   <li><b>Write path:</b> {@code setValue} is a plain {@code put} on the map; it does not check that the
 *       mapping still exists, so it can re-create a mapping another thread removed.</li>
 *   <li><b>Memory:</b> one small object per entry returned.</li>
 *   <li><b>Ordering:</b> none of its own; the {@code put} has the map's ordering.</li>
 *   <li><b>Iteration consistency:</b> it reflects the mapping as of the moment the iterator read the node.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> n/a.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The key and value are never null.</li>
 * </ul>
 *
 * @param <K> the key type
 * @param <V> the value type
 */
final class MapEntry<K, V> implements Map.Entry<K, V> {

    final K key;
    V value;
    final AbstractJavaUtilConcurrentHashMap<K, V> map;

    public MapEntry(K key, V value, AbstractJavaUtilConcurrentHashMap<K, V> map) {
        this.key = key;
        this.value = value;
        this.map = map;
    }

    @Override
    public K getKey() {
        return key;
    }

    @Override
    public V getValue() {
        return value;
    }

    @Override
    public int hashCode() {
        return NodeHash.entryHash(key, value);
    }

    @Override
    public String toString() {
        return key + "=" + value;
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (!(other instanceof Map.Entry<?, ?> entry)) {
            return false;
        }
        // Map.Entry.equals contract: equal key and value, both non-null; compares this entry's snapshot, not the map's
        // current value
        final Object otherKey = entry.getKey();
        if (otherKey == null) {
            return false;
        }
        final Object otherValue = entry.getValue();
        if (otherValue == null) {
            return false;
        }
        if (!Objects.equals(otherKey, key)) {
            return false;
        }
        return Objects.equals(otherValue, value); // the compared entry's side is the receiver, as in KeyedNode.hasKey
    }

    /**
     * Sets this entry's value and writes it through to the map. The value returned is somewhat arbitrary:
     * the map may have changed asynchronously, so the most recent "previous" value could differ from the
     * one returned (or the mapping could even have been removed, in which case the put re-establishes it).
     * No more than that can be guaranteed.
     */
    @Override
    public V setValue(V newValue) {
        Objects.requireNonNull(newValue, "newValue");
        final V previousValue = value;
        value = newValue;
        map.put(key, newValue);
        return previousValue;
    }
}
