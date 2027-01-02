// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongSortedMap;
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
 */
class Long2LongSortedMapEntrySet extends AbstractObjectSortedSet<Long2LongMap.Entry>
        implements Long2LongSortedMap.FastSortedEntrySet, RemovableEnds<Long2LongMap.Entry> {

    private final Long2LongSortedMapView view;

    Long2LongSortedMapEntrySet(Long2LongSortedMapView view) {
        super();
        this.view = view;
    }

    @Override
    public ObjectBidirectionalIterator<Long2LongMap.Entry> iterator() {
        return view.entries();
    }

    @Override
    public ObjectBidirectionalIterator<Long2LongMap.Entry> iterator(Long2LongMap.Entry fromEntry) {
        return view.entriesAfter(fromEntry.getLongKey());
    }

    @Override
    public ObjectBidirectionalIterator<Long2LongMap.Entry> fastIterator() {
        return view.fastEntries();
    }

    @Override
    public ObjectBidirectionalIterator<Long2LongMap.Entry> fastIterator(Long2LongMap.Entry fromEntry) {
        return view.fastEntriesAfter(fromEntry.getLongKey());
    }

    @Override
    public void fastForEach(Consumer<? super Long2LongMap.Entry> consumer) {
        final ObjectBidirectionalIterator<Long2LongMap.Entry> entries = fastIterator();
        while (entries.hasNext()) {
            consumer.accept(entries.next());
        }
    }

    @Override
    public ObjectSpliterator<Long2LongMap.Entry> spliterator() {
        return ObjectSpliterators.asSpliteratorFromSortedUnknownSize(
                iterator(), Spliterator.DISTINCT | Spliterator.NONNULL, comparator());
    }

    /**
     * Returns the order of the entries, which is the natural order of their keys; not null, as in fastutil.
     */
    @Override
    public Comparator<? super Long2LongMap.Entry> comparator() {
        return Comparator.comparingLong(Long2LongMap.Entry::getLongKey);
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
        if (!(object instanceof Map.Entry<?, ?> entry)) {
            return false;
        }
        final Object key = entry.getKey();
        final Object value = entry.getValue();
        return key instanceof Long typedKey && value instanceof Long typedValue
                && view.containsKeyWithValue(typedKey, typedValue);
    }

    @Override
    public boolean remove(@Nullable Object object) {
        if (!(object instanceof Map.Entry<?, ?> entry)) {
            return false;
        }
        final Object key = entry.getKey();
        final Object value = entry.getValue();
        return key instanceof Long typedKey && value instanceof Long typedValue
                && view.remove(typedKey.longValue(), typedValue.longValue());
    }

    @Override
    public Long2LongMap.Entry first() {
        return view.requiredFirstEntry();
    }

    @Override
    public Long2LongMap.Entry last() {
        return view.requiredLastEntry();
    }

    @Override
    public Long2LongMap.Entry removeFirst() {
        return view.removeFirstEntry();
    }

    @Override
    public Long2LongMap.Entry removeLast() {
        return view.removeLastEntry();
    }

    @Override
    public ObjectSortedSet<Long2LongMap.Entry> subSet(
            Long2LongMap.Entry fromEntry, Long2LongMap.Entry toEntry) {
        return view.subMap(fromEntry.getLongKey(), toEntry.getLongKey()).long2LongEntrySet();
    }

    @Override
    public ObjectSortedSet<Long2LongMap.Entry> headSet(Long2LongMap.Entry toEntry) {
        return view.headMap(toEntry.getLongKey()).long2LongEntrySet();
    }

    @Override
    public ObjectSortedSet<Long2LongMap.Entry> tailSet(Long2LongMap.Entry fromEntry) {
        return view.tailMap(fromEntry.getLongKey()).long2LongEntrySet();
    }

    /**
     * Returns the sum of the hash codes of the entries, by one weakly consistent traversal; the version of the abstract
     * set counts the entries first and fails if the map shrinks meanwhile.
     */
    @Override
    public int hashCode() {
        int total = 0;
        final ObjectBidirectionalIterator<Long2LongMap.Entry> entries = fastIterator();
        while (entries.hasNext()) {
            total += entries.next().hashCode();
        }
        return total;
    }

    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder("{");
        final ObjectBidirectionalIterator<Long2LongMap.Entry> entries = fastIterator();
        while (entries.hasNext()) {
            if (text.length() > 1) {
                text.append(", ");
            }
            text.append(entries.next());
        }
        return text.append('}').toString();
    }
}
