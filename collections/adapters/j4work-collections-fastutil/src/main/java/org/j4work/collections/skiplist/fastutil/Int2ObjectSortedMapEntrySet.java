// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import it.unimi.dsi.fastutil.objects.AbstractObjectSortedSet;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import it.unimi.dsi.fastutil.objects.ObjectSpliterator;
import it.unimi.dsi.fastutil.objects.ObjectSpliterators;
import java.util.Comparator;
import java.util.Map;
import java.util.Spliterator;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

/**
 * The live entry set of a sorted map, of the whole map or of a range of it, in the order of the keys. {@code contains}
 * is one lock-free lookup and {@code remove} removes the entry of a key only if the key still has the value, in one
 * atomic call; {@code add} is not supported. {@code removeFirst} and {@code removeLast} are one atomic poll of the map
 * within the range and return a detached entry. {@code first()} and {@code last()} of an empty set throw
 * {@code NoSuchElementException}, as {@code SortedSet} asks; fastutil's tree map returns null there. The entries they
 * return write the map by {@code setValue}, as those of the iterators. Its iterators and
 * its traversals are weakly consistent; {@code size()} of a range walks it.
 *
 * @param <V> the value type of the map
 */
class Int2ObjectSortedMapEntrySet<V extends @Nullable Object>
        extends AbstractObjectSortedSet<Int2ObjectMap.Entry<V>>
        implements Int2ObjectSortedMap.FastSortedEntrySet<V>, RemovableEnds<Int2ObjectMap.Entry<V>> {

    private final Int2ObjectSortedMapView<V> view;

    Int2ObjectSortedMapEntrySet(Int2ObjectSortedMapView<V> view) {
        super();
        this.view = view;
    }

    @Override
    public ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> iterator() {
        return view.entries();
    }

    @Override
    public ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> iterator(Int2ObjectMap.Entry<V> fromEntry) {
        return view.entriesAfter(fromEntry.getIntKey());
    }

    @Override
    public ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> fastIterator() {
        return view.fastEntries();
    }

    @Override
    public ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> fastIterator(Int2ObjectMap.Entry<V> fromEntry) {
        return view.fastEntriesAfter(fromEntry.getIntKey());
    }

    @Override
    public void fastForEach(Consumer<? super Int2ObjectMap.Entry<V>> consumer) {
        final ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> entries = fastIterator();
        while (entries.hasNext()) {
            consumer.accept(entries.next());
        }
    }

    @Override
    public ObjectSpliterator<Int2ObjectMap.Entry<V>> spliterator() {
        return ObjectSpliterators.asSpliteratorFromSortedUnknownSize(
                iterator(), Spliterator.DISTINCT | Spliterator.NONNULL, comparator());
    }

    /**
     * Returns the order of the entries, which is the natural order of their keys; not null, as in fastutil.
     */
    @Override
    public Comparator<? super Int2ObjectMap.Entry<V>> comparator() {
        return Comparator.comparingLong(Int2ObjectMap.Entry<V>::getIntKey);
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
    public boolean contains(@Nullable Object object) {
        if (!(object instanceof Map.Entry<?, ?> entry) || !(entry.getKey() instanceof Integer key)) {
            return false;
        }
        return view.containsKeyWithStored(key, StoredNull.stored(entry.getValue()));
    }

    /**
     * Removes the entry of the key of the given entry if the key still has an equal value, in one atomic call.
     */
    @Override
    public boolean remove(@Nullable Object object) {
        if (!(object instanceof Map.Entry<?, ?> entry) || !(entry.getKey() instanceof Integer key)) {
            return false;
        }
        return view.remove(key.intValue(), entry.getValue());
    }

    @Override
    public Int2ObjectMap.Entry<V> first() {
        return view.requiredFirstEntry();
    }

    @Override
    public Int2ObjectMap.Entry<V> last() {
        return view.requiredLastEntry();
    }

    @Override
    public Int2ObjectMap.Entry<V> removeFirst() {
        return view.removeFirstEntry();
    }

    @Override
    public Int2ObjectMap.Entry<V> removeLast() {
        return view.removeLastEntry();
    }

    @Override
    public ObjectSortedSet<Int2ObjectMap.Entry<V>> subSet(
            Int2ObjectMap.Entry<V> fromEntry, Int2ObjectMap.Entry<V> toEntry) {
        return view.subMap(fromEntry.getIntKey(), toEntry.getIntKey()).int2ObjectEntrySet();
    }

    @Override
    public ObjectSortedSet<Int2ObjectMap.Entry<V>> headSet(Int2ObjectMap.Entry<V> toEntry) {
        return view.headMap(toEntry.getIntKey()).int2ObjectEntrySet();
    }

    @Override
    public ObjectSortedSet<Int2ObjectMap.Entry<V>> tailSet(Int2ObjectMap.Entry<V> fromEntry) {
        return view.tailMap(fromEntry.getIntKey()).int2ObjectEntrySet();
    }

    /**
     * Returns the sum of the hash codes of the entries, by one weakly consistent traversal; the version of the abstract
     * set counts the entries first and fails if the map shrinks meanwhile.
     */
    @Override
    public int hashCode() {
        int total = 0;
        final ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> entries = fastIterator();
        while (entries.hasNext()) {
            total += entries.next().hashCode();
        }
        return total;
    }

    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder("{");
        final ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> entries = fastIterator();
        while (entries.hasNext()) {
            if (text.length() > 1) {
                text.append(", ");
            }
            text.append(entries.next());
        }
        return text.append('}').toString();
    }
}
