// Derived, do not edit: LongObjectHashMapValuesTest of Eclipse Collections, made by DeriveObjectValuesTests.
// Changed: the package, the name LongObjectHashMap to EclipseLongObjectConcurrentHashMap, one import added.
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

import org.eclipse.collections.api.map.primitive.MutableLongObjectMap;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.impl.bag.mutable.HashBag;
import org.eclipse.collections.impl.list.mutable.FastList;
import org.eclipse.collections.impl.set.mutable.UnifiedSet;
import org.eclipse.collections.impl.test.Verify;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongObjectConcurrentHashMap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * JUnit test for {@link EclipseLongObjectConcurrentHashMap#values()}.
 *
 * This file was automatically generated from template file primitiveObjectHashMapValuesTest.stg.
 */
public class EclipseLongObjectConcurrentHashMapValuesTest
{
    private EclipseLongObjectConcurrentHashMap<String> newMapWithKeysValues(long key1, String value1, long key2, String value2)
    {
        return EclipseLongObjectConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2);
    }

    private EclipseLongObjectConcurrentHashMap<Integer> newMapWithKeysValues(long key1, Integer value1, long key2, Integer value2, long key3, Integer value3)
    {
        return EclipseLongObjectConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2, key3, value3);
    }

    private EclipseLongObjectConcurrentHashMap<Integer> newMapWithKeysValues(long key1, Integer value1, long key2, Integer value2, long key3, Integer value3, long key4, Integer value4)
    {
        return EclipseLongObjectConcurrentHashMap.newWithKeysValues(key1, value1, key2, value2, key3, value3).withKeyValue(key4, value4);
    }

    @Test
    public void add()
    {
        assertThrows(UnsupportedOperationException.class, () ->
                this.newMapWithKeysValues(1L, 1, 2L, 2, 3L, 3).values().add(4));
    }

    @Test
    public void addAll()
    {
        assertThrows(UnsupportedOperationException.class, () ->
                this.newMapWithKeysValues(1L, 1, 2L, 2, 3L, 3)
                    .values().addAll(FastList.newListWith(4)));
    }

    @Test
    public void clear()
    {
        EclipseLongObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1L, 1, 2L, 2, 3L, 3);
        map.values().clear();
        Verify.assertIterableEmpty(map);
        Verify.assertEmpty(map.values());
    }

    @Test
    public void contains()
    {
        EclipseLongObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1L, 1, 2L, 2, 3L, null);
        Collection<Integer> values = map.values();
        assertTrue(values.contains(1));
        assertTrue(values.contains(2));
        assertTrue(values.contains(null));
        assertFalse(values.contains(4));
        values.remove(null);
        assertFalse(values.contains(null));
        map.removeKey(1L);
        assertFalse(values.contains(1));
    }

    @Test
    public void containsAll()
    {
        EclipseLongObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1L, 1, 2L, 2, 3L, null);
        Collection<Integer> values = map.values();
        assertTrue(values.containsAll(FastList.newListWith(1, 2)));
        assertTrue(values.containsAll(FastList.newListWith(1, 2, null)));
        assertTrue(values.containsAll(FastList.newListWith(null, null)));
        assertFalse(values.containsAll(FastList.newListWith(1, 4)));
        assertFalse(values.containsAll(FastList.newListWith(5, 4)));
        values.remove(null);
        assertFalse(values.containsAll(FastList.newListWith(1, 2, null)));
        assertTrue(values.containsAll(FastList.newListWith(1, 2)));
        map.removeKey(1L);
        assertFalse(values.containsAll(FastList.newListWith(1, 2)));
        assertTrue(values.containsAll(FastList.newListWith(2)));
    }

    @Test
    public void isEmpty()
    {
        EclipseLongObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1L, 1, 2L, 2, 3L, 3, 1L, null);
        Collection<Integer> values = map.values();
        assertFalse(values.isEmpty());
        EclipseLongObjectConcurrentHashMap<Integer> map1 = EclipseLongObjectConcurrentHashMap.newMap();
        Collection<Integer> values1 = map1.values();
        assertTrue(values1.isEmpty());
        map1.put(1L, 1);
        assertFalse(values1.isEmpty());
    }

    @Test
    public void size()
    {
        EclipseLongObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1L, 1, 2L, 2, 3L, 3, 4L, null);
        Collection<Integer> values = map.values();
        Verify.assertSize(4, values);
        map.remove(1L);
        Verify.assertSize(3, values);
        map.put(5L, 5);
        Verify.assertSize(4, values);

        EclipseLongObjectConcurrentHashMap<Integer> map1 = EclipseLongObjectConcurrentHashMap.newMap();
        Collection<Integer> keySet1 = map1.values();
        Verify.assertSize(0, keySet1);
        map1.put(1L, null);
        Verify.assertSize(1, keySet1);
    }

    @Test
    public void iterator()
    {
        MutableSet<String> expected = UnifiedSet.newSetWith("zero", "thirtyOne", null);
        MutableSet<String> actual = UnifiedSet.newSet();

        Iterator<String> iterator = EclipseLongObjectConcurrentHashMap.newWithKeysValues(0L, "zero", 31L, "thirtyOne", 32L, null).iterator();
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertTrue(iterator.hasNext());
        actual.add(iterator.next());
        assertFalse(iterator.hasNext());

        assertEquals(expected, actual);
        assertThrows(NoSuchElementException.class, iterator::next);

        MutableLongObjectMap<String> map1 = this.newMapWithKeysValues(0L, "zero", 1L, null);
        Iterator<String> iterator1 = map1.iterator();
        assertThrows(IllegalStateException.class, iterator1::remove);
        iterator1.next();
        iterator1.remove();
        assertTrue(EclipseLongObjectConcurrentHashMap.newWithKeysValues(0L, "zero").equals(map1)
                || EclipseLongObjectConcurrentHashMap.newWithKeysValues(1L, null).equals(map1), map1.toString());
        iterator1.next();
        iterator1.remove();
        assertEquals(EclipseLongObjectConcurrentHashMap.newMap(), map1);
        assertThrows(IllegalStateException.class, iterator1::remove);

        MutableLongObjectMap<String> map2 = this.newMapWithKeysValues(0L, null, 9L, "nine");
        Iterator<String> iterator2 = map2.iterator();
        assertThrows(IllegalStateException.class, iterator2::remove);
        iterator2.next();
        iterator2.remove();
        assertTrue(EclipseLongObjectConcurrentHashMap.newWithKeysValues(0L, null).equals(map2)
                || EclipseLongObjectConcurrentHashMap.newWithKeysValues(9L, "nine").equals(map2), map2.toString());
        iterator2.next();
        iterator2.remove();
        assertEquals(EclipseLongObjectConcurrentHashMap.newMap(), map2);

        MutableLongObjectMap<String> map3 = this.newMapWithKeysValues(8L, "eight", 9L, null);
        Iterator<String> iterator3 = map3.iterator();
        assertThrows(IllegalStateException.class, iterator3::remove);
        iterator3.next();
        iterator3.remove();
        assertTrue(EclipseLongObjectConcurrentHashMap.newWithKeysValues(8L, "eight").equals(map3)
                || EclipseLongObjectConcurrentHashMap.newWithKeysValues(9L, null).equals(map3), map3.toString());
        iterator3.next();
        iterator3.remove();
        assertEquals(EclipseLongObjectConcurrentHashMap.newMap(), map3);
    }

    @Test
    public void values()
    {
        EclipseLongObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1L, 1, 2L, 2, 3L, 3);
        Verify.assertContainsAll(map.values(), 1, 2, 3);
    }

    @Test
    public void removeFromValues()
    {
        EclipseLongObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1L, 1, 2L, 2, 3L, 3);
        assertFalse(map.values().remove(4));

        assertTrue(map.values().remove(2));
        assertEquals(EclipseLongObjectConcurrentHashMap.newWithKeysValues(1L, 1, 3L, 3), map);
    }

    @Test
    public void removeNullFromValues()
    {
        EclipseLongObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1L, 1, 2L, 2, 3L, 3);
        assertFalse(map.values().remove(null));
        assertEquals(EclipseLongObjectConcurrentHashMap.newWithKeysValues(1L, 1, 2L, 2, 3L, 3), map);
        map.put(4L, null);
        assertTrue(map.values().remove(null));
        assertEquals(EclipseLongObjectConcurrentHashMap.newWithKeysValues(1L, 1, 2L, 2, 3L, 3), map);
    }

    @Test
    public void removeAllFromValues()
    {
        EclipseLongObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1L, 1, 2L, 2, 3L, 3);
        assertFalse(map.values().removeAll(FastList.newListWith(4)));

        assertTrue(map.values().removeAll(FastList.newListWith(2, 4)));
        assertEquals(EclipseLongObjectConcurrentHashMap.newWithKeysValues(1L, 1, 3L, 3), map);
    }

    @Test
    public void retainAllFromValues()
    {
        EclipseLongObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1L, 1, 2L, 2, 3L, 3);
        assertFalse(map.values().retainAll(FastList.newListWith(1, 2, 3, 4)));

        assertTrue(map.values().retainAll(FastList.newListWith(1, 3)));
        assertEquals(EclipseLongObjectConcurrentHashMap.newWithKeysValues(1L, 1, 3L, 3), map);
    }

    @Test
    public void valuesToArray()
    {
        EclipseLongObjectConcurrentHashMap<Integer> map = this.newMapWithKeysValues(1L, 1, 2L, 2, 3L, null);
        HashBag<Integer> expected = HashBag.newBagWith(1, 2, null);
        Collection<Integer> values = map.values();
        assertEquals(expected, HashBag.newBagWith(values.toArray()));
        assertEquals(expected, HashBag.newBagWith(values.toArray(new Integer[values.size()])));
        assertEquals(expected, HashBag.newBagWith(values.toArray(new Integer[0])));
        expected.add(null);
        assertEquals(expected, HashBag.newBagWith(values.toArray(new Integer[values.size() + 1])));
    }
}
