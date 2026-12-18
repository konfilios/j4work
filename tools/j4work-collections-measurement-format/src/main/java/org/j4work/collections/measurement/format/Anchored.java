package org.j4work.collections.measurement.format;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Inserts placed items into a list at their anchors, deterministically.
 */
public final class Anchored {

    private Anchored() {
    }

    /**
     * The base list with every addition inserted right after the item whose key is its anchor (at the end when the
     * anchor is null). Additions with one anchor keep the order they are given in. An anchor that names no item is an
     * error: it is never replaced by appending.
     */
    public static <T> List<T> merge(List<T> base, List<Placed<T>> additions, Function<T, String> keyOf, String what) {
        if (additions.isEmpty()) {
            return base;
        }
        final List<T> result = new ArrayList<>(base);
        final Map<String, Integer> insertedAfter = new HashMap<>();
        for (final Placed<T> addition : additions) {
            if (addition.after() == null) {
                result.add(addition.value());
                continue;
            }
            int anchor = -1;
            for (int index = 0; index < result.size(); index++) {
                if (keyOf.apply(result.get(index)).equals(addition.after())) {
                    anchor = index;
                    break;
                }
            }
            if (anchor < 0) {
                throw new IllegalStateException("the " + what + " " + keyOf.apply(addition.value())
                        + " is placed after \"" + addition.after() + "\", which is not in the list");
            }
            final int already = insertedAfter.merge(addition.after(), 1, Integer::sum) - 1;
            result.add(anchor + 1 + already, addition.value());
        }
        return List.copyOf(result);
    }
}
