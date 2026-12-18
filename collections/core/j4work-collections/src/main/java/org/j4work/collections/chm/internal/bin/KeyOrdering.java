package org.j4work.collections.chm.internal.bin;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>The ordering rules a {@link TreeBin} applies to keys whose hashes tie.
 *
 * <p>A tree bin is ordered first by hash. Among equal hashes it uses {@code compareTo} when both keys
 * are instances of the same class that implements {@code Comparable} of itself; otherwise it falls back
 * to a stable tie-break on class name and identity hash code, which keeps insertions consistent across
 * rebalancings without requiring a total order.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> a tree search only reaches these rules when two keys share a hash, i.e. under
 *       heavy collisions; the common {@code String} key skips the reflective check.</li>
 *   <li><b>Write path:</b> the same rules decide where an insertion goes.</li>
 *   <li><b>Memory:</b> n/a (stateless).</li>
 *   <li><b>Ordering:</b> n/a (pure functions).</li>
 *   <li><b>Iteration consistency:</b> n/a.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> n/a.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>{@link #compareComparables} is only called with a class returned by {@link #comparableClassFor}
 *       for the same key, which is what makes its cast safe.</li>
 *   <li>The tie-break is a consistent insertion rule, not a total order: a search that cannot order two
 *       keys looks in both subtrees.</li>
 * </ul>
 */
public final class KeyOrdering {

    private KeyOrdering() {
    }

    /**
     * Returns the class of {@code candidate} if it is of the form {@code class C implements Comparable<C>},
     * else null.
     */
    @Nullable
    public static Class<?> comparableClassFor(Object candidate) {
        if (!(candidate instanceof Comparable)) {
            return null;
        }
        final Class<?> candidateClass = candidate.getClass();
        if (candidateClass == String.class) {
            return candidateClass; // by far the commonest key: bypass the generic-interface check
        }
        for (final Type implemented : candidateClass.getGenericInterfaces()) {
            if (isComparableOfItself(implemented, candidateClass)) {
                return candidateClass;
            }
        }
        return null;
    }

    private static boolean isComparableOfItself(Type implemented, Class<?> candidateClass) {
        if (!(implemented instanceof ParameterizedType parameterized)) {
            return false;
        }
        if (parameterized.getRawType() != Comparable.class) {
            return false;
        }
        final Type[] typeArguments = parameterized.getActualTypeArguments();
        return typeArguments.length == 1 && typeArguments[0] == candidateClass;
    }

    /**
     * Returns {@code key.compareTo(other)} if {@code other} has class {@code keyClass} (the screened
     * comparable class of {@code key}), else 0.
     */
    public static int compareComparables(Class<?> keyClass, Object key, Object other) {
        if (other == null || other.getClass() != keyClass) {
            return 0;
        }
        // generics cannot say "key is Comparable of its own class"; comparableClassFor verified it
        @SuppressWarnings("unchecked") final Comparable<Object> comparable = (Comparable<Object>) key;
        return comparable.compareTo(other);
    }

    /**
     * Orders two keys that tie on hash and cannot be compared: by class name, then by identity hash
     * code. Ties in identity hash code order arbitrarily but consistently ({@code a} first).
     */
    public static int tieBreakOrder(Object first, Object second) {
        if (first != null && second != null) {
            final int byClassName = first.getClass().getName().compareTo(second.getClass().getName());
            if (byClassName != 0) {
                return byClassName;
            }
        }
        return System.identityHashCode(first) <= System.identityHashCode(second) ? -1 : 1;
    }
}
