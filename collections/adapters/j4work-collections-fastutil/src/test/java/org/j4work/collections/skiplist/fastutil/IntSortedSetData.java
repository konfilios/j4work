// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * What the tests of the int sorted set adapter share: the elements and bounds they draw from, which collide often
 * and reach both ends of the type, the views they run on, and how they compare a call on two sets.
 */
class IntSortedSetData {

    private static final int[] VALUES = {Integer.MIN_VALUE, Integer.MIN_VALUE + 1, -20, -10, -2, -1, 0, 1, 2, 5,
        9, 10, 11, 15, 19, 20, 21, 30, Integer.MAX_VALUE - 1, Integer.MAX_VALUE};

    private IntSortedSetData() {
    }

    static int value(Random random) {
        return VALUES[random.nextInt(VALUES.length)];
    }

    /**
     * Returns about half of the values, in the order of the array.
     */
    static int[] someValues(Random random) {
        final List<Integer> chosen = new ArrayList<>();
        for (final int value : VALUES) {
            if (random.nextBoolean()) {
                chosen.add(value);
            }
        }
        final int[] result = new int[chosen.size()];
        for (int index = 0; index < result.length; index++) {
            result[index] = chosen.get(index);
        }
        return result;
    }

    /**
     * The views that the same operations run on, the whole set among them, each made the same way on both sets.
     */
    static Map<String, UnaryOperator<IntSortedSet>> scopes() {
        final Map<String, UnaryOperator<IntSortedSet>> scopes = new LinkedHashMap<>();
        scopes.put("whole set", set -> set);
        scopes.put("sub set", set -> set.subSet((int) -10, (int) 20));
        scopes.put("head set", set -> set.headSet((int) 10));
        scopes.put("tail set", set -> set.tailSet((int) 0));
        scopes.put("view of a view", set -> set.subSet((int) -10, (int) 20).tailSet((int) 0)
                .headSet((int) 15));
        scopes.put("view of a tail view", set -> set.tailSet(Integer.MIN_VALUE).headSet(Integer.MAX_VALUE));
        scopes.put("tail from the largest", set -> set.tailSet(Integer.MAX_VALUE));
        scopes.put("head below the smallest", set -> set.headSet(Integer.MIN_VALUE));
        scopes.put("empty sub set", set -> set.subSet((int) 10, (int) 10));
        return scopes;
    }

    /**
     * The view of the given name.
     */
    static UnaryOperator<IntSortedSet> scope(String name) {
        final UnaryOperator<IntSortedSet> scope = scopes().get(name);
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
    static List<Integer> drain(IntIterator iterator) {
        final List<Integer> seen = new ArrayList<>();
        while (iterator.hasNext()) {
            seen.add(iterator.nextInt());
        }
        return seen;
    }

    static List<Integer> contents(IntSortedSet set) {
        return drain(set.iterator());
    }
}
