// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.AbstractIntSortedSet;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import it.unimi.dsi.fastutil.ints.IntComparator;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import it.unimi.dsi.fastutil.ints.IntSpliterator;
import it.unimi.dsi.fastutil.ints.IntSpliterators;
import java.util.ArrayList;
import java.util.Spliterator;
import org.jspecify.annotations.Nullable;

/**
 * The live set of the keys of a sorted map, of the whole map or of a range of it, in ascending order. It reads and
 * writes through its view of the map: {@code remove} removes the entry of the key, {@code add} is not supported, and
 * {@code removeFirst} and {@code removeLast} are one atomic poll of the map within the range. Its iterators and its
 * traversals are weakly consistent; {@code size()} of a range walks it.
 */
class Int2ObjectSortedMapKeySet extends AbstractIntSortedSet implements RemovableEnds<Integer> {

    private final Int2ObjectSortedMapView<?> view;

    Int2ObjectSortedMapKeySet(Int2ObjectSortedMapView<?> view) {
        super();
        this.view = view;
    }

    @Override
    public boolean contains(int key) {
        return view.containsKey(key);
    }

    @Override
    public boolean remove(int key) {
        return view.removeKeyIfPresent(key);
    }

    @Override
    public int size() {
        return view.size();
    }

    @Override
    public boolean isEmpty() {
        return view.isEmpty();
    }

    @Override
    public void clear() {
        view.clear();
    }

    @Override
    @Nullable
    public IntComparator comparator() {
        return null;
    }

    @Override
    public int firstInt() {
        return view.firstIntKey();
    }

    @Override
    public int lastInt() {
        return view.lastIntKey();
    }

    @Override
    public Integer removeFirst() {
        return Integer.valueOf(view.removeFirstEntry().getIntKey());
    }

    @Override
    public Integer removeLast() {
        return Integer.valueOf(view.removeLastEntry().getIntKey());
    }

    @Override
    public IntSortedSet subSet(int fromKey, int toKey) {
        return view.subMap(fromKey, toKey).keySet();
    }

    @Override
    public IntSortedSet headSet(int toKey) {
        return view.headMap(toKey).keySet();
    }

    @Override
    public IntSortedSet tailSet(int fromKey) {
        return view.tailMap(fromKey).keySet();
    }

    @Override
    public IntBidirectionalIterator iterator() {
        return view.keyIterator();
    }

    @Override
    public IntBidirectionalIterator iterator(int fromKey) {
        return view.keyIteratorAfter(fromKey);
    }

    @Override
    public IntSpliterator spliterator() {
        return IntSpliterators.asSpliteratorFromSortedUnknownSize(
                iterator(), Spliterator.DISTINCT | Spliterator.NONNULL, null);
    }

    // The methods below replace those that fastutil builds from size() followed by that many steps of an iterator,
    // which fail or pad with zeros when the set shrinks meanwhile.

    @Override
    public int[] toIntArray() {
        return new IntArrayList(iterator()).toIntArray();
    }

    @Override
    public int[] toArray(int[] target) {
        final int[] found = toIntArray();
        if (target == null || target.length < found.length) {
            return found;
        }
        System.arraycopy(found, 0, target, 0, found.length);
        return target;
    }

    @Override
    public Object[] toArray() {
        return new ArrayList<>(new IntArrayList(iterator())).toArray();
    }

    @Override
    public <T> T[] toArray(T[] target) {
        return new ArrayList<>(new IntArrayList(iterator())).toArray(target);
    }

    @Override
    public int hashCode() {
        int total = 0;
        final IntBidirectionalIterator keys = iterator();
        while (keys.hasNext()) {
            total += Integer.hashCode(keys.nextInt());
        }
        return total;
    }

    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder("{");
        final IntBidirectionalIterator keys = iterator();
        while (keys.hasNext()) {
            if (text.length() > 1) {
                text.append(", ");
            }
            text.append(keys.nextInt());
        }
        return text.append('}').toString();
    }
}
