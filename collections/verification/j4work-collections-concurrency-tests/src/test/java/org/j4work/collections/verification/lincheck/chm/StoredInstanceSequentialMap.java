package org.j4work.collections.verification.lincheck.chm;

import java.util.HashMap;
import java.util.Map;
import org.j4work.collections.verification.jcstress.chm.TaggedKey;

/**
 * The sequential specification of {@code ObjectConcurrentHashSetStoredInstanceLincheckTest}: a plain {@link HashMap}
 * from a key to the tag of the instance the set stores for it. An operation that returns an instance returns its tag,
 * and {@link TaggedKey#NO_TAG} for none.
 */
public class StoredInstanceSequentialMap {

    private final Map<Integer, Integer> tagByKey = new HashMap<>();

    public boolean add(int key, int tag) {
        return tagByKey.putIfAbsent(key, tag) == null;
    }

    public boolean remove(int key) {
        return tagByKey.remove(key) != null;
    }

    public int addElementOrGet(int key, int tag) {
        final Integer stored = tagByKey.putIfAbsent(key, tag);
        if (stored == null) {
            return tag;
        }
        return stored;
    }

    public int findElement(int key) {
        return tagByKey.getOrDefault(key, TaggedKey.NO_TAG);
    }

    public int removeElementAndGet(int key) {
        final Integer removed = tagByKey.remove(key);
        if (removed == null) {
            return TaggedKey.NO_TAG;
        }
        return removed;
    }
}
