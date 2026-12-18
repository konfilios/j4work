package org.j4work.collections.benchmarks.subject;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;
import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;

/**
 * One arm of the stored-instance comparison, as three functions over a set of boxed {@code Integer} that it owns, and
 * the set itself ({@code root}). Each function takes an element and answers the instance the set stores, which is not
 * always the argument: two equal {@code Integer} objects are different objects.
 *
 * <p>{@code find} answers the stored instance, or null when there is none; {@code addOrGet} adds the element when it is
 * absent and answers the instance now stored (the argument when it was added, the instance already present
 * otherwise); {@code removeAndGet} removes the element and answers the removed instance, or null when there was none.
 *
 * <p>The arms: {@code jdk} (a {@code ConcurrentHashMap<Integer, Integer>} used as a pool: {@code get},
 * {@code putIfAbsent} and {@code remove}, the way a user without the set gets a canonical instance), {@code set} (an
 * {@link ObjectConcurrentHashSet} through its boolean operations only, which can answer the argument or null but never
 * the stored instance: the incumbent, the cost the stored-instance operations are measured against) and {@code stored}
 * (a {@link StoredInstanceSet} through its three operations).
 */
public record StoredInstanceArm(UnaryOperator<Integer> find, UnaryOperator<Integer> addOrGet,
        UnaryOperator<Integer> removeAndGet, Object root) {

    public static StoredInstanceArm create(String impl, int initialCapacity) {
        return switch (impl) {
            case "jdk" -> jdk(initialCapacity);
            case "set" -> set(initialCapacity);
            case "stored" -> stored(initialCapacity);
            default -> throw new IllegalArgumentException("unknown impl: " + impl);
        };
    }

    private static StoredInstanceArm jdk(int initialCapacity) {
        final ConcurrentHashMap<Integer, Integer> pool = new ConcurrentHashMap<>(initialCapacity);
        return new StoredInstanceArm(
                pool::get,
                element -> {
                    final Integer present = pool.putIfAbsent(element, element);
                    return present == null ? element : present;
                },
                pool::remove, pool);
    }

    private static StoredInstanceArm set(int initialCapacity) {
        final ObjectConcurrentHashSet<Integer> set = new ObjectConcurrentHashSet<>(initialCapacity);
        return new StoredInstanceArm(
                element -> set.contains(element) ? element : null,
                element -> {
                    set.add(element);
                    return element;
                },
                element -> set.remove(element) ? element : null, set);
    }

    private static StoredInstanceArm stored(int initialCapacity) {
        final StoredInstanceSet<Integer> set = new StoredInstanceSet<>(initialCapacity);
        return new StoredInstanceArm(set::findElement, set::addElementOrGet, set::removeElementAndGet, set);
    }
}
