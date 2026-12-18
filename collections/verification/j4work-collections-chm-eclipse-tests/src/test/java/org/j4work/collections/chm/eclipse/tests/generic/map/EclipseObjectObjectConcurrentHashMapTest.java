/*
 * Copyright (c) 2024 Goldman Sachs and others.
 * Copyright (c) 2026 the j4work-collections authors.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.j4work.collections.chm.eclipse.tests.generic.map;

import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.map.ConcurrentMutableMap;
import org.eclipse.collections.api.map.MapIterable;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.api.partition.PartitionIterable;
import org.eclipse.collections.impl.block.factory.IntegerPredicates;
import org.eclipse.collections.impl.block.factory.Predicates2;
import org.eclipse.collections.impl.list.mutable.FastList;
import org.eclipse.collections.impl.map.mutable.ConcurrentHashMapTestCase;
import org.eclipse.collections.impl.map.mutable.UnifiedMap;
import org.eclipse.collections.impl.set.mutable.UnifiedSet;
import org.eclipse.collections.impl.test.Verify;
import org.eclipse.collections.impl.tuple.ImmutableEntry;
import org.j4work.collections.chm.eclipse.generic.map.EclipseObjectObjectConcurrentHashMap;
import org.junit.jupiter.api.Test;

import static org.eclipse.collections.impl.factory.Iterables.iSet;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the abstract map test chain of Eclipse Collections, ending in {@code ConcurrentHashMapTestCase}, against
 * {@link EclipseObjectObjectConcurrentHashMap}.
 *
 * <p>The class stands in for Eclipse's own concrete {@code ConcurrentHashMapTest}, which tests Eclipse's
 * {@code ConcurrentHashMap} and is not copied. An override of an inherited test appears here only where Eclipse's
 * concrete class {@code ConcurrentHashMapTest} overrides it, or where Eclipse's {@code ConcurrentMutableHashMapTest}
 * does. The latter tests Eclipse's other concurrent map, the one built on
 * {@code java.util.concurrent.ConcurrentHashMap}, which like {@code EclipseObjectObjectConcurrentHashMap} rejects null
 * values, and its {@code equalsAndHashCode} is the one override taken from it. The body is unchanged apart from the
 * class under test; each override cites the class and the lines that it repeats.
 */
public class EclipseObjectObjectConcurrentHashMapTest extends ConcurrentHashMapTestCase
{
    @Override
    public <K, V> ConcurrentMutableMap<K, V> newMap()
    {
        return EclipseObjectObjectConcurrentHashMap.newMap();
    }

    @Override
    public <K, V> ConcurrentMutableMap<K, V> newMapWithKeyValue(K key, V value)
    {
        ConcurrentMutableMap<K, V> map = this.newMap();
        map.put(key, value);
        return map;
    }

    @Override
    public <K, V> ConcurrentMutableMap<K, V> newMapWithKeysValues(K key1, V value1, K key2, V value2)
    {
        ConcurrentMutableMap<K, V> map = this.newMapWithKeyValue(key1, value1);
        map.put(key2, value2);
        return map;
    }

    @Override
    public <K, V> ConcurrentMutableMap<K, V> newMapWithKeysValues(
            K key1, V value1, K key2, V value2, K key3, V value3)
    {
        ConcurrentMutableMap<K, V> map = this.newMapWithKeysValues(key1, value1, key2, value2);
        map.put(key3, value3);
        return map;
    }

    @Override
    public <K, V> ConcurrentMutableMap<K, V> newMapWithKeysValues(
            K key1, V value1, K key2, V value2, K key3, V value3, K key4, V value4)
    {
        ConcurrentMutableMap<K, V> map = this.newMapWithKeysValues(key1, value1, key2, value2, key3, value3);
        map.put(key4, value4);
        return map;
    }

    // As Eclipse's ConcurrentHashMapTest, lines 169-179.
    @Override
    @Test
    public void removeFromEntrySet()
    {
        MutableMap<String, Integer> map = this.newMapWithKeysValues("One", 1, "Two", 2, "Three", 3);
        assertTrue(map.entrySet().remove(ImmutableEntry.of("Two", 2)));
        assertEquals(UnifiedMap.newWithKeysValues("One", 1, "Three", 3), map);

        assertFalse(map.entrySet().remove(ImmutableEntry.of("Four", 4)));
        Verify.assertEqualsAndHashCode(UnifiedMap.newWithKeysValues("One", 1, "Three", 3), map);
    }

    // As Eclipse's ConcurrentHashMapTest, lines 181-193.
    @Override
    @Test
    public void removeAllFromEntrySet()
    {
        MutableMap<String, Integer> map = this.newMapWithKeysValues("One", 1, "Two", 2, "Three", 3);
        assertTrue(map.entrySet().removeAll(FastList.newListWith(
                ImmutableEntry.of("One", 1),
                ImmutableEntry.of("Three", 3))));
        assertEquals(UnifiedMap.newWithKeysValues("Two", 2), map);

        assertFalse(map.entrySet().removeAll(FastList.newListWith(ImmutableEntry.of("Four", 4))));
        Verify.assertEqualsAndHashCode(UnifiedMap.newWithKeysValues("Two", 2), map);
    }

    // As Eclipse's ConcurrentHashMapTest, lines 195-201.
    @Override
    @Test
    public void keySetEqualsAndHashCode()
    {
        MutableMap<String, Integer> map = this.newMapWithKeysValues("One", 1, "Two", 2, "Three", 3);
        Verify.assertEqualsAndHashCode(UnifiedSet.newSetWith("One", "Two", "Three"), map.keySet());
    }

    // As Eclipse's ConcurrentHashMapTest, lines 216-228.
    @Override
    @Test
    public void partition_value()
    {
        MapIterable<String, Integer> map = this.newMapWithKeysValues(
                "A", 1,
                "B", 2,
                "C", 3,
                "D", 4);
        PartitionIterable<Integer> partition = map.partition(IntegerPredicates.isEven());
        assertEquals(iSet(2, 4), partition.getSelected().toSet());
        assertEquals(iSet(1, 3), partition.getRejected().toSet());
    }

    // As Eclipse's ConcurrentHashMapTest, lines 230-242.
    @Override
    @Test
    public void partitionWith_value()
    {
        MapIterable<String, Integer> map = this.newMapWithKeysValues(
                "A", 1,
                "B", 2,
                "C", 3,
                "D", 4);
        PartitionIterable<Integer> partition =
                map.partitionWith(Predicates2.in(), map.select(IntegerPredicates.isEven()));
        assertEquals(iSet(2, 4), partition.getSelected().toSet());
        assertEquals(iSet(1, 3), partition.getRejected().toSet());
    }

    // As Eclipse's ConcurrentHashMapTest, lines 244-249.
    @Override
    @Test
    public void withMapNull()
    {
        assertThrows(NullPointerException.class, () -> this.newMap().withMap(null));
    }

    // As Eclipse's ConcurrentMutableHashMapTest, lines 169-182.
    @Override
    @Test
    public void equalsAndHashCode()
    {
        // java.util.concurrent.ConcurrentHashMap doesn't support null keys OR values
        MapIterable<Integer, String> map = this.newMapWithKeysValues(1, "1", 2, "2", 3, "3");
        Verify.assertPostSerializedEqualsAndHashCode(map);
        Verify.assertEqualsAndHashCode(Maps.mutable.of(1, "1", 2, "2", 3, "3"), map);
        Verify.assertEqualsAndHashCode(Maps.immutable.of(1, "1", 2, "2", 3, "3"), map);

        assertNotEquals(map, this.newMapWithKeysValues(1, "1", 2, "2"));
        assertNotEquals(map, this.newMapWithKeysValues(1, "1", 2, "2", 3, "3", 4, "4"));
        assertNotEquals(map, this.newMapWithKeysValues(1, "1", 2, "2", 4, "4"));
    }
}
