// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.function.Predicate;
import org.eclipse.collections.api.tuple.primitive.LongObjectPair;
import org.jspecify.annotations.Nullable;

/**
 * The live values collection that {@code values()} of {@link EclipseLongObjectConcurrentHashMap} returns: a
 * collection of the values, with repeats and with null values, backed by the map. Reads walk the map and are weakly
 * consistent. It has the methods of Eclipse's own values collection of {@code LongObjectHashMap}: {@code add} and
 * {@code addAll} throw {@code UnsupportedOperationException}; {@code contains} asks the map whether some key has the
 * value; {@code remove(value)} removes the first entry found that has the value, and {@code removeAll} calls that for
 * each element of its argument; {@code retainAll} and {@code removeIf} remove the matching entries one by one; each
 * removal is atomic and conditional on the value that was seen, and each of these methods answers true exactly when
 * its own call removed an entry; {@code clear} is the map's, not atomic. The {@code remove} of the iterator removes
 * the entry, key and value, that {@code next()} returned last, atomically.
 *
 * <p>{@code equals}, {@code hashCode} and {@code toString} are not overridden, as in Eclipse's own values collection:
 * two collections are equal only when they are the same object.
 *
 * <p>Kind: key class. It depends on the key type through the map it is built on; its elements are objects.
 *
 * @param <V> the value type
 */
class LongObjectMapValues<V extends @Nullable Object> implements Collection<V> {

    private final EclipseLongObjectConcurrentHashMap<V> map;

    LongObjectMapValues(EclipseLongObjectConcurrentHashMap<V> map) {
        this.map = map;
    }

    @Override
    public boolean add(V value) {
        throw new UnsupportedOperationException("Cannot call add() on " + getClass().getSimpleName());
    }

    @Override
    public boolean addAll(Collection<? extends V> collection) {
        throw new UnsupportedOperationException("Cannot call addAll() on " + getClass().getSimpleName());
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public boolean contains(@Nullable Object object) {
        return map.containsValue(object);
    }

    @Override
    public boolean containsAll(Collection<?> collection) {
        for (final Object element : collection) {
            if (!contains(element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public Iterator<V> iterator() {
        return map.iterator();
    }

    /**
     * Removes the first entry that the traversal finds with a value equal to the argument, null included, and returns
     * true exactly when this call removed an entry. Each removal is atomic: the entry is removed only if it still has
     * the value that was seen, and when another caller removed or changed that entry first, this call goes on to the
     * next entry with an equal value instead of answering true for a removal that was not its own. A stored null is
     * skipped when the argument is not null, where Eclipse's own collection may throw a {@code NullPointerException}
     * for the same call.
     */
    @Override
    public boolean remove(@Nullable Object object) {
        // The conditional removal can lose to another thread, so a lost removal must not end the walk or count as ours.
        final Iterator<LongObjectPair<V>> entries = new LongObjectEntryIterator<>(map);
        while (entries.hasNext()) {
            final LongObjectPair<V> entry = entries.next();
            if (Objects.equals(entry.getTwo(), object) && map.removeKeyValue(entry.getOne(), entry.getTwo())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Removes, for each element of the collection, the first entry with an equal value; one entry per element, as
     * Eclipse's values collection does, and returns true exactly when some call of {@code remove} removed an entry. It
     * never throws for a stored null, where Eclipse's own collection may throw after it has removed some of the
     * entries.
     */
    @Override
    public boolean removeAll(Collection<?> collection) {
        boolean changed = false;
        for (final Object element : collection) {
            changed |= remove(element);
        }
        return changed;
    }

    /**
     * Removes every entry whose value the collection does not contain; each removal is atomic and conditional on the
     * value that was seen, and the answer is true exactly when this call removed an entry.
     */
    @Override
    public boolean retainAll(Collection<?> collection) {
        return removeMatching(value -> !collection.contains(value));
    }

    /**
     * Removes every entry whose value the predicate accepts; each removal is atomic and conditional on the value that
     * was seen, and the answer is true exactly when this call removed an entry. The predicate runs outside any lock.
     */
    @Override
    public boolean removeIf(Predicate<? super V> filter) {
        return removeMatching(filter);
    }

    private boolean removeMatching(Predicate<? super V> filter) {
        // A removal that lost to another thread is not counted: the answer rests on the result of each removal.
        boolean changed = false;
        final Iterator<LongObjectPair<V>> entries = new LongObjectEntryIterator<>(map);
        while (entries.hasNext()) {
            final LongObjectPair<V> entry = entries.next();
            if (filter.test(entry.getTwo()) && map.removeKeyValue(entry.getOne(), entry.getTwo())) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public Object[] toArray() {
        return map.toArray();
    }

    @Override
    public <T> T[] toArray(T[] target) {
        return map.toArray(target);
    }
}
