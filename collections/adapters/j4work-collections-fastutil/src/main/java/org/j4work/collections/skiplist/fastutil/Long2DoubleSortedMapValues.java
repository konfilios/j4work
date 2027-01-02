// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.Long2DoubleMap;
import it.unimi.dsi.fastutil.doubles.AbstractDoubleCollection;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleIterator;
import it.unimi.dsi.fastutil.doubles.DoubleSpliterator;
import it.unimi.dsi.fastutil.doubles.DoubleSpliterators;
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
class Long2DoubleSortedMapValues extends AbstractDoubleCollection {

    private final Long2DoubleSortedMapView view;

    Long2DoubleSortedMapValues(Long2DoubleSortedMapView view) {
        super();
        this.view = view;
    }

    @Override
    public DoubleIterator iterator() {
        return view.valueIterator();
    }

    @Override
    public DoubleSpliterator spliterator() {
        return DoubleSpliterators.asSpliteratorUnknownSize(iterator(), Spliterator.ORDERED | Spliterator.NONNULL);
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
    public boolean contains(double value) {
        return view.containsValue(value);
    }

    @Override
    public boolean rem(double value) {
        final ObjectBidirectionalIterator<Long2DoubleMap.Entry> entries = view.fastEntries();
        while (entries.hasNext()) {
            final Long2DoubleMap.Entry entry = entries.next();
            if (FastutilLong2DoubleConcurrentSkipListMap.sameValue(entry.getDoubleValue(), value)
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
    public double[] toDoubleArray() {
        return new DoubleArrayList(iterator()).toDoubleArray();
    }

    @Override
    public double[] toArray(double[] target) {
        final double[] found = toDoubleArray();
        if (target == null || target.length < found.length) {
            return found;
        }
        System.arraycopy(found, 0, target, 0, found.length);
        return target;
    }

    @Override
    public Object[] toArray() {
        return new ArrayList<>(new DoubleArrayList(iterator())).toArray();
    }

    @Override
    public <T> T[] toArray(T[] target) {
        return new ArrayList<>(new DoubleArrayList(iterator())).toArray(target);
    }

    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder("{");
        final DoubleIterator values = iterator();
        while (values.hasNext()) {
            if (text.length() > 1) {
                text.append(", ");
            }
            text.append(values.nextDouble());
        }
        return text.append('}').toString();
    }
}
