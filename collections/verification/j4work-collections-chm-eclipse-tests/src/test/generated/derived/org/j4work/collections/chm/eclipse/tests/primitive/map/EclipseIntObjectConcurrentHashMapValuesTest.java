// Derived, do not edit: IntObjectHashMapValuesTest of Eclipse Collections, made by DeriveObjectValuesTests.
// Changed: the package, the name IntObjectHashMap to EclipseIntObjectConcurrentHashMap, one import added.
/*
 * Copyright (c) 2024 Goldman Sachs.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v. 1.0 which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */

package org.j4work.collections.chm.eclipse.tests.primitive.map;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;

import org.eclipse.collections.api.map.primitive.MutableIntObjectMap;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.impl.bag.mutable.HashBag;
import org.eclipse.collections.impl.list.mutable.FastList;
import org.eclipse.collections.impl.set.mutable.UnifiedSet;
import org.eclipse.collections.impl.test.Verify;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntObjectConcurrentHashMap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * JUnit test for {@link EclipseIntObjectConcurrentHashMap#values()}.
 *
 * This file was automatically generated from template file primitiveObjectHashMapValuesTest.stg.
 */
public class EclipseIntObjectConcurrentHashMapValuesTest
{
    private EclipseIntObjectConcurrentHashMap<String> newMapWithKeysValues(int key1, String value1, int key2, String value2)
    {
        return EclipseIntObjectConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2);
    }

    private EclipseIntObjectConcurrentHashMap<Integer> newMapWithKeysValues(int key1, Integer value1, int key2, Integer value2, int key3, Integer value3)
    {
        return EclipseIntObjectConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2, key3, value3);
    }

    private EclipseIntObjectConcurrentHashMap<Integer> newMapWithKeysValues(int key1, Integer value1, int key2, Integer value2, int key3, Integer value3, int key4, Integer value4)
    {
        return EclipseIntObjectConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2, key3, value3).withKeyValue(key4, value4);
    }

    @Test
    public void add()
    {
        assertThrows(UnsupportedOperationException.class, () ->
                this.newMapWithKeysValues(1, 1, 2, 2, 3, 3).values().add(4));
    }

    @Test
    public void addAll()
    {
        assertThrows(UnsupportedOperationException.class, () ->
                this.newMapWithKeysValues(1, 1, 2, 2, 3, 3)
                    .values().addAll(FastList.newListWith(4)));
    }

    @Test
    public void clear()
    {
        EclipseIntObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1, 1, 2, 2, 3, 3);
        map.values().clear();
        Verify.assertIterableEmpty(map);
        Verify.assertEmpty(map.values());
    }

    @Test
    public void contains()
    {
        EclipseIntObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1, 1, 2, 2, 3, null);
        Collection<Integer> values = map.values();
        assertTrue(values.contains(1));
        assertTrue(values.contains(2));
        assertTrue(values.contains(null));
        assertFalse(values.contains(4));
        values.remove(null);
        assertFalse(values.contains(null));
        map.removeKey(1);
        assertFalse(values.contains(1));
    }

    @Test
    public void containsAll()
    {
        EclipseIntObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1, 1, 2, 2, 3, null);
        Collection<Integer> values = map.values();
        assertTrue(values.containsAll(FastList.newListWith(1, 2)));
        assertTrue(values.containsAll(FastList.newListWith(1, 2, null)));
        assertTrue(values.containsAll(FastList.newListWith(null, null)));
        assertFalse(values.containsAll(FastList.newListWith(1, 4)));
        assertFalse(values.containsAll(FastList.newListWith(5, 4)));
        values.remove(null);
        assertFalse(values.containsAll(FastList.newListWith(1, 2, null)));
        assertTrue(values.containsAll(FastList.newListWith(1, 2)));
        map.removeKey(1);
        assertFalse(values.containsAll(FastList.newListWith(1, 2)));
        assertTrue(values.containsAll(FastList.newListWith(2)));
    }

    @Test
    public void isEmpty()
    {
        EclipseIntObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1, 1, 2, 2, 3, 3, 1, null);
        Collection<Integer> values = map.values();
        assertFalse(values.isEmpty());
        EclipseIntObjectConcurrentHashMap<Integer> map1 = EclipseIntObjectConcurrentHashMap.newMap();
        Collection<Integer> values1 = map1.values();
        assertTrue(values1.isEmpty());
        map1.put(1, 1);
        assertFalse(values1.isEmpty());
    }

    @Test
    public void size()
    {
        EclipseIntObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1, 1, 2, 2, 3, 3, 4, null);
        Collection<Integer> values = map.values();
        Verify.assertSize(4, values);
        map.remove(1);
        Verify.assertSize(3, values);
        map.put(5, 5);
        Verify.assertSize(4, values);

        EclipseIntObjectConcurrentHashMap<Integer> map1 = EclipseIntObjectConcurrentHashMap.newMap();
        Collection<Integer> keySet1 = map1.values();
        Verify.assertSize(0, keySet1);
        map1.put(1, null);
        Verify.assertSize(1, keySet1);
    }

    @Test
    public void iterator()
    {
        MutableSet<String> expected = UnifiedSet.newSetWith("zero", "thirtyOne", null);
        MutableSet<String> actual = UnifiedSet.newSet();

        Iterator<String> iterator = EclipseIntObjectConcurrentHashMap.newWithKeysValues(0, "zero", 31, "thirtyOne", 32, null).iterator();
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertFalse(iterator.hasNext());

        assertEquals(expected, actual);
        assertThrows(NoSuchElementException.class, iterator::next);

        MutableIntObjectMap<String> map1 = this.newMapWithKeysValues(0, "zero", 1, null);
        Iterator<String> iterator1 = map1.iterator();
        assertThrows(IllegalStateException.class, iterator1::remove);
        iterator1.next();
        iterator1.remove();
        assertTrue(EclipseIntObjectConcurrentHashMap.newWithKeysValues(0, "zero").equals(map1)
                || EclipseIntObjectConcurrentHashMap.newWithKeysValues(1, null).equals(map1), map1.toString());
        iterator1.next();
        iterator1.remove();
        assertEquals(EclipseIntObjectConcurrentHashMap.newMap(), map1);
        assertThrows(IllegalStateException.class, iterator1::remove);

        MutableIntObjectMap<String> map2 = this.newMapWithKeysValues(0, null, 9, "nine");
        Iterator<String> iterator2 = map2.iterator();
        assertThrows(IllegalStateException.class, iterator2::remove);
        iterator2.next();
        iterator2.remove();
        assertTrue(EclipseIntObjectConcurrentHashMap.newWithKeysValues(0, null).equals(map2)
                || EclipseIntObjectConcurrentHashMap.newWithKeysValues(9, "nine").equals(map2), map2.toString());
        iterator2.next();
        iterator2.remove();
        assertEquals(EclipseIntObjectConcurrentHashMap.newMap(), map2);

        MutableIntObjectMap<String> map3 = this.newMapWithKeysValues(8, "eight", 9, null);
        Iterator<String> iterator3 = map3.iterator();
        assertThrows(IllegalStateException.class, iterator3::remove);
        iterator3.next();
        iterator3.remove();
        assertTrue(EclipseIntObjectConcurrentHashMap.newWithKeysValues(8, "eight").equals(map3)
                || EclipseIntObjectConcurrentHashMap.newWithKeysValues(9, null).equals(map3), map3.toString());
        iterator3.next();
        iterator3.remove();
        assertEquals(EclipseIntObjectConcurrentHashMap.newMap(), map3);
    }

    @Test
    public void values()
    {
        EclipseIntObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1, 1, 2, 2, 3, 3);
        Verify.assertContainsAll(map.values(), 1, 2, 3);
    }

    @Test
    public void removeFromValues()
    {
        EclipseIntObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1, 1, 2, 2, 3, 3);
        assertFalse(map.values().remove(4));

        assertTrue(map.values().remove(2));
        assertEquals(EclipseIntObjectConcurrentHashMap.newWithKeysValues(1, 1, 3, 3), map);
    }

    @Test
    public void removeNullFromValues()
    {
        EclipseIntObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1, 1, 2, 2, 3, 3);
        assertFalse(map.values().remove(null));
        assertEquals(EclipseIntObjectConcurrentHashMap.newWithKeysValues(1, 1, 2, 2, 3, 3), map);
        map.put(4, null);
        assertTrue(map.values().remove(null));
        assertEquals(EclipseIntObjectConcurrentHashMap.newWithKeysValues(1, 1, 2, 2, 3, 3), map);
    }

    @Test
    public void removeAllFromValues()
    {
        EclipseIntObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1, 1, 2, 2, 3, 3);
        assertFalse(map.values().removeAll(FastList.newListWith(4)));

        assertTrue(map.values().removeAll(FastList.newListWith(2, 4)));
        assertEquals(EclipseIntObjectConcurrentHashMap.newWithKeysValues(1, 1, 3, 3), map);
    }

    @Test
    public void retainAllFromValues()
    {
        EclipseIntObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1, 1, 2, 2, 3, 3);
        assertFalse(map.values().retainAll(FastList.newListWith(1, 2, 3, 4)));

        assertTrue(map.values().retainAll(FastList.newListWith(1, 3)));
        assertEquals(EclipseIntObjectConcurrentHashMap.newWithKeysValues(1, 1, 3, 3), map);
    }

    @Test
    public void valuesToArray()
    {
        EclipseIntObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1, 1, 2, 2, 3, null);
        HashBag<Integer> expected = HashBag.newBagWith(1, 2, null);
        Collection<Integer> values = map.values();
        assertEquals(expected, HashBag.newBagWith(values.toArray()));
        assertEquals(expected, HashBag.newBagWith(values.toArray(new Integer[values.size()])));
        assertEquals(expected, HashBag.newBagWith(values.toArray(new Integer[0])));
        expected.add(null);
        assertEquals(expected, HashBag.newBagWith(values.toArray(new Integer[values.size() + 1])));
    }
}
