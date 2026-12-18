package org.j4work.collections.benchmarks.subject;

import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
import org.j4work.collections.chm.primitive.set.LongConcurrentHashSet;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntSupplier;
import java.util.function.LongPredicate;
import org.eclipse.collections.impl.set.mutable.primitive.IntHashSet;
import org.jctools.maps.NonBlockingSetInt;

/**
 * One arm of the primitive set comparison, as four functions over a set it owns: {@code contains}, {@code add} and
 * {@code remove} (each returns whether the set changed or held the element) and {@code count}.
 *
 * <p>Every arm is driven with primitives; the JDK arms box the element at every call, which is what their user pays.
 * The arms: {@code jdk} ({@code ConcurrentHashMap.newKeySet()} of {@code Integer}), {@code j4work}
 * ({@link IntConcurrentHashSet}), {@code fastutil} ({@code IntOpenHashSet}) and {@code eclipse} ({@code IntHashSet}),
 * neither of which is thread-safe: one thread only, the floor; {@code jctools} ({@code NonBlockingSetInt}, concurrent,
 * a dense bit set: the elements of the benchmark are below two million, so it stays small); {@code jdkLong}
 * ({@code newKeySet()} of {@code Long}) and {@code j4workLong} ({@link LongConcurrentHashSet}) take the same
 * elements widened to long.
 */
public record PrimitiveSetArm(LongPredicate contains, LongPredicate add, LongPredicate remove, IntSupplier count,
        Object root) {

    public static PrimitiveSetArm create(String impl, int initialCapacity) {
        return switch (impl) {
            case "jdk" -> jdk(initialCapacity);
            case "j4work" -> j4work(initialCapacity);
            case "fastutil" -> fastutil(initialCapacity);
            case "eclipse" -> eclipse(initialCapacity);
            case "jctools" -> jctools();
            case "jdkLong" -> jdkLong(initialCapacity);
            case "j4workLong" -> j4workLong(initialCapacity);
            default -> throw new IllegalArgumentException("unknown impl: " + impl);
        };
    }

    private static PrimitiveSetArm jdk(int initialCapacity) {
        final Set<Integer> set = ConcurrentHashMap.newKeySet(initialCapacity);
        return new PrimitiveSetArm(element -> set.contains((int) element), element -> set.add((int) element),
                element -> set.remove((int) element), set::size, set);
    }

    private static PrimitiveSetArm j4work(int initialCapacity) {
        final IntConcurrentHashSet set = new IntConcurrentHashSet(initialCapacity);
        return new PrimitiveSetArm(element -> set.contains((int) element), element -> set.add((int) element),
                element -> set.remove((int) element), set::size, set);
    }

    private static PrimitiveSetArm fastutil(int initialCapacity) {
        final IntOpenHashSet set = new IntOpenHashSet(initialCapacity);
        return new PrimitiveSetArm(element -> set.contains((int) element), element -> set.add((int) element),
                element -> set.remove((int) element), set::size, set);
    }

    private static PrimitiveSetArm eclipse(int initialCapacity) {
        final IntHashSet set = new IntHashSet(initialCapacity);
        return new PrimitiveSetArm(element -> set.contains((int) element), element -> set.add((int) element),
                element -> set.remove((int) element), set::size, set);
    }

    private static PrimitiveSetArm jctools() {
        final NonBlockingSetInt set = new NonBlockingSetInt();
        return new PrimitiveSetArm(element -> set.contains((int) element), element -> set.add((int) element),
                element -> set.remove((int) element), set::size, set);
    }

    private static PrimitiveSetArm jdkLong(int initialCapacity) {
        final Set<Long> set = ConcurrentHashMap.newKeySet(initialCapacity);
        return new PrimitiveSetArm(set::contains, set::add, set::remove, set::size, set);
    }

    private static PrimitiveSetArm j4workLong(int initialCapacity) {
        final LongConcurrentHashSet set = new LongConcurrentHashSet(initialCapacity);
        return new PrimitiveSetArm(set::contains, set::add, set::remove, set::size, set);
    }
}
