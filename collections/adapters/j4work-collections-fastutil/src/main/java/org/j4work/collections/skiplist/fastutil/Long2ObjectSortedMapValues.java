// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.objects.AbstractObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSpliterator;
import it.unimi.dsi.fastutil.objects.ObjectSpliterators;
import java.util.ArrayList;
import java.util.Spliterator;
import org.jspecify.annotations.Nullable;

/**
 * The live collection of the values of a sorted map, of the whole map or of a range of it, in the order of the keys.
 * {@code contains} finds a null value. {@code remove(value)} removes one entry that has an equal value, in one atomic
 * call that removes the entry only if its key still has the value, and tries the next entry with the value if another
 * thread changed that one first. {@code add} is not supported. Its iterators and its traversals are weakly consistent;
 * {@code size()} of a range walks it.
 *
 * @param <V> the value type of the map
 */
class Long2ObjectSortedMapValues<V extends @Nullable Object> extends AbstractObjectCollection<V> {

    /**
     * The values may repeat and may be null, so they are only declared to be in order.
     */
    private static final int CHARACTERISTICS = Spliterator.ORDERED;

    private final Long2ObjectSortedMapView<V> view;

    Long2ObjectSortedMapValues(Long2ObjectSortedMapView<V> view) {
        super();
        this.view = view;
    }

    @Override
    public ObjectIterator<V> iterator() {
        return view.valueIterator();
    }

    @Override
    public ObjectSpliterator<V> spliterator() {
        return ObjectSpliterators.asSpliteratorUnknownSize(iterator(), CHARACTERISTICS);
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
    public boolean contains(@Nullable Object value) {
        return view.containsValue(value);
    }

    @Override
    public boolean remove(@Nullable Object value) {
        return view.removeOneValue(StoredNull.stored(value));
    }

    @Override
    public void clear() {
        view.clear();
    }

    // The methods below replace those that fastutil builds from size() followed by that many steps of an iterator,
    // which fail when the collection shrinks meanwhile.

    @Override
    public Object[] toArray() {
        return new ArrayList<>(new ObjectArrayList<>(iterator())).toArray();
    }

    @Override
    public <T> T[] toArray(T[] target) {
        return new ArrayList<>(new ObjectArrayList<>(iterator())).toArray(target);
    }

    /**
     * Returns {@code {value, value}}, the format of fastutil's collections, by one weakly consistent traversal.
     */
    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder("{");
        final ObjectIterator<V> values = iterator();
        while (values.hasNext()) {
            final Object value = values.next();
            text.append(value == this ? "(this collection)" : String.valueOf(value));
            if (values.hasNext()) {
                text.append(", ");
            }
        }
        return text.append('}').toString();
    }
}
