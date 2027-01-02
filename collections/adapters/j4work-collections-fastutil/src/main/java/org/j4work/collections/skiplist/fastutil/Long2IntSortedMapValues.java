// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.ints.AbstractIntCollection;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntSpliterator;
import it.unimi.dsi.fastutil.ints.IntSpliterators;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import java.util.ArrayList;
import java.util.Spliterator;

/**
 * The live collection of the values of a sorted map, of the whole map or of a range of it, in the order of the keys.
 * {@code rem(value)} removes one entry that has the value, in one atomic call that removes the entry only if its key
 * still has the value; it compares values as {@code containsValue} does, so a double by its bits, where fastutil's
 * own {@code rem} never finds a not-a-number and takes the two zeros for one. {@code add} is not supported. Its
 * iterators and its traversals are weakly consistent; {@code size()} of a range walks it.
 */
class Long2IntSortedMapValues extends AbstractIntCollection {

    private final Long2IntSortedMapView view;

    Long2IntSortedMapValues(Long2IntSortedMapView view) {
        super();
        this.view = view;
    }

    @Override
    public IntIterator iterator() {
        return view.valueIterator();
    }

    @Override
    public IntSpliterator spliterator() {
        return IntSpliterators.asSpliteratorUnknownSize(iterator(), Spliterator.ORDERED | Spliterator.NONNULL);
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
    public boolean contains(int value) {
        return view.containsValue(value);
    }

    @Override
    public boolean rem(int value) {
        final ObjectBidirectionalIterator<Long2IntMap.Entry> entries = view.fastEntries();
        while (entries.hasNext()) {
            final Long2IntMap.Entry entry = entries.next();
            if (FastutilLong2IntConcurrentSkipListMap.sameValue(entry.getIntValue(), value)
                    && view.remove(entry.getLongKey(), value)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void clear() {
        view.clear();
    }

    // The methods below replace those that fastutil builds from size() followed by that many steps of an iterator,
    // which fail or pad with zeros when the collection shrinks meanwhile.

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
    public String toString() {
        final StringBuilder text = new StringBuilder("{");
        final IntIterator values = iterator();
        while (values.hasNext()) {
            if (text.length() > 1) {
                text.append(", ");
            }
            text.append(values.nextInt());
        }
        return text.append('}').toString();
    }
}
