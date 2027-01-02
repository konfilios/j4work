// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * What the tests of the long sorted set adapter share: the elements and bounds they draw from, which collide often
 * and reach both ends of the type, the views they run on, and how they compare a call on two sets.
 */
class LongSortedSetData {

    private static final long[] VALUES = {Long.MIN_VALUE, Long.MIN_VALUE + 1, -20, -10, -2, -1, 0, 1, 2, 5,
        9, 10, 11, 15, 19, 20, 21, 30, Long.MAX_VALUE - 1, Long.MAX_VALUE};

    private LongSortedSetData() {
    }

    static long value(Random random) {
        return VALUES[random.nextInt(VALUES.length)];
    }

    /**
     * Returns about half of the values, in the order of the array.
     */
    static long[] someValues(Random random) {
        final List<Long> chosen = new ArrayList<>();
        for (final long value : VALUES) {
            if (random.nextBoolean()) {
                chosen.add(value);
            }
        }
        final long[] result = new long[chosen.size()];
        for (int index = 0; index < result.length; index++) {
            result[index] = chosen.get(index);
        }
        return result;
    }

    /**
     * The views that the same operations run on, the whole set among them, each made the same way on both sets.
     */
    static Map<String, UnaryOperator<LongSortedSet>> scopes() {
        final Map<String, UnaryOperator<LongSortedSet>> scopes = new LinkedHashMap<>();
        scopes.put("whole set", set -> set);
        scopes.put("sub set", set -> set.subSet((long) -10, (long) 20));
        scopes.put("head set", set -> set.headSet((long) 10));
        scopes.put("tail set", set -> set.tailSet((long) 0));
        scopes.put("view of a view", set -> set.subSet((long) -10, (long) 20).tailSet((long) 0)
                .headSet((long) 15));
        scopes.put("view of a tail view", set -> set.tailSet(Long.MIN_VALUE).headSet(Long.MAX_VALUE));
        scopes.put("tail from the largest", set -> set.tailSet(Long.MAX_VALUE));
        scopes.put("head below the smallest", set -> set.headSet(Long.MIN_VALUE));
        scopes.put("empty sub set", set -> set.subSet((long) 10, (long) 10));
        return scopes;
    }

    /**
     * The view of the given name.
     */
    static UnaryOperator<LongSortedSet> scope(String name) {
        final UnaryOperator<LongSortedSet> scope = scopes().get(name);
        if (scope == null) {
            throw new IllegalArgumentException("name must be that of a view, but was " + name);
        }
        return scope;
    }

    /**
     * The result of a call, or the class of the exception it threw, so that two sets are compared by either.
     */
    static Object attempt(Supplier<Object> call) {
        try {
            return call.get();
        } catch (RuntimeException thrown) {
            return thrown.getClass();
        }
    }

    /**
     * The elements of the iterator in the order it returns them.
     */
    static List<Long> drain(LongIterator iterator) {
        final List<Long> seen = new ArrayList<>();
        while (iterator.hasNext()) {
            seen.add(iterator.nextLong());
        }
        return seen;
    }

    static List<Long> contents(LongSortedSet set) {
        return drain(set.iterator());
    }
}
